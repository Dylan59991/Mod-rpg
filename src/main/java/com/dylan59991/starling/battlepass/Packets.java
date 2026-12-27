package com.dylan59991.starling.battlepass;

import static com.dylan59991.starling.battlepass.core.Rules.*;

import com.dylan59991.starling.battlepass.client.PassScreen;
import com.dylan59991.starling.battlepass.core.*;
import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Packets {
  private static final SimpleChannel NET =
      NetworkRegistry.newSimpleChannel(
          Content.id("battlepass"), () -> "1", "1"::equals, "1"::equals);
  private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();

  private record Action(String request) {}

  private record Snapshot(String json) {}

  public static void request(String s) {
    NET.sendToServer(new Action(s));
  }

  static void register() {
    NET.messageBuilder(Action.class, 0, NetworkDirection.PLAY_TO_SERVER)
        .encoder((a, b) -> b.writeUtf(a.request, 180))
        .decoder(b -> new Action(b.readUtf(180)))
        .consumerMainThread(
            (a, ctx) -> {
              var p = ctx.get().getSender();
              if (p == null) return;
              Integer old = LAST.get(p);
              if (old == null || p.tickCount - old >= 2) {
                LAST.put(p, p.tickCount);
                handle(p, a.request);
              }
            })
        .add();
    NET.messageBuilder(Snapshot.class, 1, NetworkDirection.PLAY_TO_CLIENT)
        .encoder((a, b) -> b.writeUtf(a.json, 100000))
        .decoder(b -> new Snapshot(b.readUtf(100000)))
        .consumerMainThread(
            (a, ctx) ->
                DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> PassScreen.show(JSON.fromJson(a.json, View.class))))
        .add();
  }

  static final List<String> FIELDS =
      List.of(
          "levels",
          "prestiges",
          "extra",
          "days",
          "minXp",
          "maxXp",
          "mode",
          "daily",
          "weekly",
          "seasonal",
          "premium",
          "legendary",
          "premiumBonus",
          "includesPremium",
          "stacking",
          "boostLimit",
          "offlineExpiry",
          "shared",
          "potionSeconds",
          "potionPower",
          "cooldown",
          "armorPower",
          "boostPotionPercent",
          "boostPotionSeconds",
          "conditionAny",
          "paused");

  static Rules select(BattleData data, String id) {
    if (data.rules.id.equals(id)) return data.rules;
    return data.rules.events.stream()
        .filter(r -> r.id.equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("season"));
  }

  static void handle(ServerPlayer sp, String request) {
    if (!Content.ENABLED.get()) return;
    var data = BattleData.get(sp);
    var account = data.account(sp);
    long now = BattleData.now();
    boolean op = sp.hasPermissions(Content.OP.get());
    String[] a = request.split(" ", -1);
    Rules r = data.rules;
    int page = -1;
    String message = "";
    try {
      if (a.length < 3 && !a[0].equals("open") && !a[0].equals("admin"))
        throw new IllegalArgumentException("request");
      if (a.length >= 3) {
        r = select(data, a[1]);
        page = Integer.parseInt(a[2]);
      }
      if (!op && r != data.rules && !data.eligible(account).contains(r)) {
        r = data.rules;
        throw new IllegalArgumentException("locked");
      }
      if (BattleData.active(r)) {
        account.progress(r, now).rotate(r, sp.getStringUUID(), now, false);
        data.setDirty();
      }
      switch (a[0]) {
        case "open", "admin" -> {}
        case "buy" -> account.buy(r, Track.valueOf(a[3]), Integer.parseInt(a[4]), now);
        case "part" ->
            account.claimOne(
                r,
                Track.valueOf(a[3]),
                Integer.parseInt(a[4]),
                Integer.parseInt(a[5]),
                Integer.parseInt(a[6]),
                now);
        case "claim" ->
            account.claim(
                r, Track.valueOf(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]), now);
        case "all" -> account.all(r, now);
        case "set" -> account.collection(r, a[3], Integer.parseInt(a[4]), now);
        case "node" -> account.node(r, a[3], now);
        case "mail" -> {}
        default -> {
          require(op, "permission");
          switch (a[0]) {
            case "reload" -> {
              data.reload(sp.getServer());
              r = data.rules;
            }
            case "duplicate" -> {
              var next = JSON.fromJson(JSON.toJson(data.rules), Rules.class);
              require(
                  a[3].matches("[a-z0-9_]{1,30}")
                      && data.accounts.values().stream()
                          .noneMatch(entry -> entry.seasons.containsKey(a[3])),
                  "id");
              var copy = JSON.fromJson(JSON.toJson(r), Rules.class);
              copy.events.clear();
              copy.start = now;
              copy.id = a[3];
              copy.name = a[3];
              copy.paused = false;
              next.events.add(copy);
              data.apply(sp.getServer(), next, true);
              r = next;
            }
            case "config", "disable" -> {
              var next = JSON.fromJson(JSON.toJson(data.rules), Rules.class);
              var editing =
                  r == data.rules
                      ? next
                      : next.events.stream()
                          .filter(event -> event.id.equals(a[1]))
                          .findFirst()
                          .orElseThrow();
              if (a[0].equals("disable")) {
                require(Missions.LIBRARY.containsKey(a[3]), "task");
                editing.disabled.add(a[3]);
              } else {
                require(FIELDS.contains(a[3]) && a[4].matches("[A-Za-z0-9_]{1,16}"), "config");
                var json = JSON.toJsonTree(editing).getAsJsonObject();
                if (json.get(a[3]).getAsJsonPrimitive().isBoolean())
                  require(Set.of("true", "false").contains(a[4]), "boolean");
                json.addProperty(a[3], a[4]);
                if (editing == next) next = JSON.fromJson(json, Rules.class);
                else
                  next.events.set(next.events.indexOf(editing), JSON.fromJson(json, Rules.class));
              }
              data.apply(sp.getServer(), next, true);
              r = select(data, a[1]);
            }
            case "grant" -> {
              var target = sp.getServer().getPlayerList().getPlayerByName(a[3]);
              require(target != null, "player");
              var other = data.account(target);
              var p = other.progress(r, now);
              int amount = Integer.parseInt(a[5]);
              require(amount > 0 && amount <= 100000000, "amount");
              switch (a[4]) {
                case "xp" -> p.gain(r, amount, now);
                case "level" -> {
                  require(amount <= r.cap(), "level");
                  p.xp = r.total(amount);
                  p.reveal(r);
                }
                case "tokens" -> other.tokens = Math.addExact(other.tokens, amount);
                case "boost" -> {
                  require(amount <= 500, "boost");
                  p.boost(r, amount, 3600, now);
                }
                case "pass" -> {
                  require(amount <= 2, "pass");
                  p.passes.add(Track.values()[amount]);
                }
                case "replace" -> {
                  require(amount <= p.slots.size(), "slot");
                  p.avoid.add(p.slots.remove(amount - 1).id);
                  p.rotate(r, target.getStringUUID(), now, false);
                }
                default -> throw new IllegalArgumentException("action");
              }
            }
            default -> throw new IllegalArgumentException("action");
          }
        }
      }
      if (!Set.of("open", "admin").contains(a[0])) {
        data.setDirty();
        message = "OK";
      }
      data.deliver(sp);
    } catch (RuntimeException e) {
      message =
          e instanceof IllegalArgumentException && e.getMessage() != null
              ? e.getMessage()
              : "invalid";
      message = message.substring(0, Math.min(96, message.length()));
    }
    var v = build(data, account, r, now, page, op);
    v.message = message;
    v.adminOpen = op && a[0].equals("admin");
    var json = JSON.toJson(v);
    if (json.length() <= 100000)
      NET.send(PacketDistributor.PLAYER.with(() -> sp), new Snapshot(json));
    else sp.sendSystemMessage(Component.literal("Starling: snapshot > 100000"));
  }

  static View build(BattleData d, Account account, Rules r, long now, int page, boolean op) {
    var v = new View();
    v.admin = op;
    v.season = r.id;
    v.name = r.name;
    v.texture = r.texture;
    v.now = now;
    v.end = r.end();
    v.active = BattleData.active(r);
    v.seasons.add(d.rules.id);
    for (var event : op ? d.rules.events : d.eligible(account))
      if (event != d.rules) v.seasons.add(event.id);
    v.tokens = account.tokens;
    v.mail = account.mail.size();
    v.cap = r.cap();
    v.base = r.levels;
    v.extra = r.extra;
    v.premium = r.premium;
    v.legendary = r.legendary;
    var p = account.seasons.getOrDefault(r.id, new Account.Progress());
    v.level = p.level(r);
    v.prestige = p.prestige(r);
    v.xp = p.xp - r.total(v.level);
    v.goal = v.level >= r.cap() ? 0 : r.threshold(v.level + 1);
    v.earned = p.earned;
    v.points = v.level - p.spent;
    v.nodes = r.nodes;
    v.found = p.found.keySet();
    v.colors = r.colors;
    v.rarities = r.rarities;
    v.includes = r.includesPremium;
    v.participants = d.accounts.size();
    for (var key : p.history.keySet())
      if (key.startsWith("node:") || key.startsWith("set:")) v.history.add(key);
    v.bonus = p.bonus(r, now);
    for (var b : p.boosts) v.boosts.add("+" + b.percent() + "% " + (b.until() - now) + "s");
    v.slots = p.slots;
    v.page = Math.max(0, Math.min(r.cap() - 1, page < 0 ? Math.max(0, v.level - 2) : page));
    for (Track t : Track.values()) {
      if (t == Track.SECRET && !p.secret) continue;
      if (p.owns(r, t)) v.owned.add(t.name());
      for (int i = v.page + 1; i <= Math.min(v.page + 6, r.cap()); i++)
        v.cells.add(
            new View.Cell(
                t.name(),
                i,
                p.history.containsKey(t + ":" + i),
                Account.mask(p, t, i),
                r.prizes(t, i)));
    }
    account.seasons.forEach(
        (key, s) ->
            v.archives.add(
                key + "   " + s.earned + " XP   " + s.missions + " ▪ " + s.history.size()));
    d.accounts.values().stream()
        .filter(a -> a.seasons.containsKey(r.id))
        .sorted(Comparator.comparingLong((Account a) -> a.seasons.get(r.id).xp).reversed())
        .limit(100)
        .forEach(a -> v.scores.add(a.name + "    " + a.seasons.get(r.id).xp + " XP"));
    p.history.entrySet().stream()
        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
        .limit(80)
        .forEach(
            e -> v.log.add(e.getKey() + "   " + java.time.Instant.ofEpochSecond(e.getValue())));
    if (op) {
      for (Account a : d.accounts.values()) {
        var season = a.seasons.get(r.id);
        if (season == null) continue;
        v.completed += season.missions;
        v.distributed += season.history.size();
        v.totalXp += season.earned;
      }
      d.accounts.values().stream()
          .limit(100)
          .forEach(a -> v.players.add(a.name + "    " + a.tokens + " ST"));
      var config = JSON.toJsonTree(r).getAsJsonObject();
      for (String key : FIELDS) v.settings.put(key, config.get(key).getAsString());
    }
    return v;
  }
}
