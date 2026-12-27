package com.dylan59991.starling.battlepass.core;

import static com.dylan59991.starling.battlepass.core.Rules.*;

import java.util.*;

// Mutations are serialized on the server thread. Each season owns its claim keys.
public final class Account {
  public String name = "";
  public long tokens;
  public Map<String, Progress> seasons = new LinkedHashMap<>();
  public Deque<Prize> mail = new ArrayDeque<>();
  public Map<String, Integer> unlocks = new HashMap<>();

  public record Boost(int percent, long until) {}

  public static final class Progress {
    public long xp, earned, lastSeen;
    public int missions, bosses, spent;
    public boolean secret;
    public Set<Track> passes = EnumSet.of(Track.FREE);
    public Map<String, Long> history = new LinkedHashMap<>(), found = new HashMap<>();
    public List<Missions.Slot> slots = new ArrayList<>();
    public Set<String> avoid = new HashSet<>(), structures = new HashSet<>();
    public List<Boost> boosts = new ArrayList<>();

    public int level(Rules r) {
      long left = xp;
      int n = 0;
      while (n < r.cap() && left >= r.threshold(n + 1)) left -= r.threshold(++n);
      return n;
    }

    public int prestige(Rules r) {
      return Math.min(r.prestiges, Math.max(0, 1 + Math.floorDiv(level(r) - r.levels, r.extra)));
    }

    public boolean owns(Rules r, Track t) {
      return t == Track.SECRET
          ? secret
          : passes.contains(t)
              || t == Track.PREMIUM && r.includesPremium && passes.contains(Track.LEGENDARY);
    }

    public int collected(String group) {
      return (int) SETS.get(group).stream().filter(found::containsKey).count();
    }

    public void reveal(Rules r) {
      if (secret) return;
      long matches =
          r.secret.entrySet().stream()
              .filter(
                  e -> {
                    String k = e.getKey();
                    int n = e.getValue();
                    return switch (k) {
                      case "level" -> level(r) >= n;
                      case "prestige" -> prestige(r) >= n;
                      case "boss" -> bosses >= n;
                      case "mission" -> missions >= n;
                      default ->
                          k.startsWith("item:")
                              ? found.containsKey(k.substring(5))
                              : k.startsWith("structure:")
                                  ? structures.contains(k.substring(10))
                                  : SETS.containsKey(k.substring(4))
                                      && collected(k.substring(4))
                                          == SETS.get(k.substring(4)).size();
                    };
                  })
              .count();
      secret = r.conditionAny ? matches > 0 : matches == r.secret.size();
    }

    public int bonus(Rules r, long now) {
      boosts.removeIf(b -> b.until <= now);
      int amount =
          switch (r.stacking) {
            case ADD -> boosts.stream().mapToInt(Boost::percent).sum();
            case MAX -> boosts.stream().mapToInt(Boost::percent).max().orElse(0);
            case LATEST -> boosts.isEmpty() ? 0 : boosts.get(boosts.size() - 1).percent;
          };
      return Math.min(1000, amount + (owns(r, Track.PREMIUM) ? r.premiumBonus : 0));
    }

    public void boost(Rules r, int percent, int seconds, long now) {
      bonus(r, now);
      if (boosts.size() >= 32) boosts.remove(0);
      boosts.add(new Boost(percent, now + Math.min(seconds, r.boostLimit)));
    }

    public void gain(Rules r, int base, long now) {
      require(base > 0 && base <= 100000000, "xp");
      long delta = base * (100L + bonus(r, now)) / 100;
      earned += delta;
      xp = Math.min(r.total(r.cap()), xp + delta);
      reveal(r);
    }

    public void rotate(Rules r, String player, long now, boolean login) {
      if (login && !r.offlineExpiry && lastSeen > 0 && now > lastSeen) {
        boosts.replaceAll(b -> new Boost(b.percent, b.until + now - lastSeen));
      }
      lastSeen = now;
      Missions.refresh(slots, r, now, player, avoid);
      reveal(r);
    }
  }

  public Progress progress(Rules r, long now) {
    require(now >= r.start && now < r.end() && !r.paused, "closed");
    return seasons.computeIfAbsent(r.id, k -> new Progress());
  }

  public void buy(Rules r, Track track, int quoted, long now) {
    var p = progress(r, now);
    require(track == Track.PREMIUM || track == Track.LEGENDARY, "pass");
    int price = track == Track.PREMIUM ? r.premium : r.legendary;
    require(price == quoted && !p.owns(r, track), "changed");
    require(tokens >= price, "balance");
    tokens -= price;
    p.passes.add(track);
    p.history.put("buy:" + track, now);
  }

  private void grant(Progress p, Rules r, String key, List<Prize> prizes, int choice, long now) {
    require(!p.history.containsKey(key), "claimed");
    List<Prize> resolved = new ArrayList<>();
    for (Prize item : prizes) {
      if (item.kind().equals("choice")) {
        String[] ids = item.value().split(",");
        require(choice >= 0 && choice < ids.length, "choice");
        item = new Prize("item", ids[choice], item.amount());
      }
      resolved.add(item);
    }
    require(mail.size() + resolved.size() <= 8192, "mail");
    p.history.put(key, now);
    for (Prize item : resolved)
      switch (item.kind()) {
        case "item", "xp" -> mail.add(item);
        case "tokens" -> tokens += item.amount();
        case "boost" -> p.boost(r, Integer.parseInt(item.value()), item.amount(), now);
        default -> unlocks.merge(item.kind() + ":" + item.value(), item.amount(), Integer::sum);
      }
  }

  public void claim(Rules r, Track track, int level, int choice, long now) {
    var p = progress(r, now);
    require(level > 0 && level <= p.level(r) && p.owns(r, track), "locked");
    String key = track + ":" + level;
    var list = r.prizes(track, level);
    List<Prize> remaining = new ArrayList<>();
    for (int i = 0; i < list.size(); i++)
      if (!p.history.containsKey(key + "#" + i)) remaining.add(list.get(i));
    grant(p, r, key, remaining, choice, now);
  }

  public static int mask(Progress p, Track t, int n) {
    String key = t + ":" + n;
    if (p.history.containsKey(key)) return 1023;
    int mask = 0;
    for (int i = 0; i < 10; i++) if (p.history.containsKey(key + "#" + i)) mask |= 1 << i;
    return mask;
  }

  public void claimOne(Rules r, Track t, int n, int index, int choice, long now) {
    var p = progress(r, now);
    require(n > 0 && n <= p.level(r) && p.owns(r, t), "locked");
    var list = r.prizes(t, n);
    String key = t + ":" + n;
    require(index >= 0 && index < list.size() && !p.history.containsKey(key), "claimed");
    grant(p, r, key + "#" + index, List.of(list.get(index)), choice, now);
    int full = (1 << list.size()) - 1;
    if ((mask(p, t, n) & full) == full) p.history.put(key, now);
  }

  public void all(Rules r, long now) {
    var p = progress(r, now);
    int max = p.level(r);
    for (Track track : Track.values())
      if (p.owns(r, track))
        for (int n = 1; n <= max; n++) {
          if (p.history.containsKey(track + ":" + n)) continue;
          var prizes = r.prizes(track, n);
          boolean needsChoice = false;
          for (int i = 0; i < prizes.size(); i++)
            if (prizes.get(i).kind().equals("choice")
                && !p.history.containsKey(track + ":" + n + "#" + i)) needsChoice = true;
          if (needsChoice) continue;
          claim(r, track, n, -1, now);
        }
  }

  public void collection(Rules r, String group, int percent, long now) {
    var p = progress(r, now);
    require(
        SETS.containsKey(group)
            && (percent == 50 || percent == 100)
            && p.collected(group) * 100 >= percent * SETS.get(group).size(),
        "locked");
    grant(p, r, "set:" + group + percent, List.of(new Prize("tokens", "", percent * 2)), 0, now);
  }

  public void node(Rules r, String id, long now) {
    var p = progress(r, now);
    var n =
        r.nodes.stream()
            .filter(a -> a.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("node"));
    require(
        n.needs().stream().allMatch(k -> p.history.containsKey("node:" + k))
            && p.level(r) - p.spent >= n.cost(),
        "locked");
    grant(p, r, "node:" + id, List.of(n.reward()), 0, now);
    p.spent += n.cost();
  }

  public boolean signal(Rules r, String action, String target, int count, long now) {
    var p = progress(r, now);
    boolean changed = false;
    if (action.equals("collect") && ITEMS.contains(target))
      changed = p.found.putIfAbsent(target, now) == null;
    if (action.equals("structure")) changed = p.structures.add(target);
    if (action.equals("kill")
        && Set.of(
                "wither",
                "ender_dragon",
                "elder_guardian",
                "evoker",
                "ravager",
                "warden",
                "piglin_brute")
            .contains(target)) {
      p.bosses++;
      changed = true;
    }
    for (var slot : p.slots) {
      if (slot.done() || slot.reset <= now || r.disabled.contains(slot.id)) continue;
      var goal = slot.goal();
      if (!action.equals(goal.action()) || !target.equals(goal.target())) continue;
      changed = true;
      slot.count += count;
      if (slot.count >= goal.count()) {
        slot.count = 0;
        slot.step++;
        p.gain(r, goal.xp() * slot.multiplier(), now);
        if (slot.done()) {
          tokens += 5 * (1 + slot.task().rank());
          p.missions++;
        }
      }
    }
    if (changed) p.reveal(r);
    return changed;
  }
}
