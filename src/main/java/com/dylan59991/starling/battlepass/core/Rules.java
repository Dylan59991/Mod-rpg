package com.dylan59991.starling.battlepass.core;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.util.*;

public final class Rules {
  public static final Gson JSON = new Gson();
  public static final List<String> ITEMS =
      List.copyOf(resource("items", new TypeToken<List<String>>() {}));
  public static final List<String> VOID_ITEMS =
      List.copyOf(resource("citadel/items", new TypeToken<List<String>>() {}));
  // One-based Citadel catalogue numbers. Keep the existing reward in the first position.
  private static final int[][] VOID_TRACKS = {
    {30, 31, 32, 33, 34, 35, 44, 45, 46, 47, 36, 37, 38, 40, 41, 11, 12, 13, 14, 39},
    {25, 26, 27, 28, 29, 1, 2, 3, 4, 5, 8, 10, 15, 16, 19, 20},
    {6, 7, 9, 17, 18, 21, 22, 23, 24, 42},
    {43, 48, 49, 50}
  };
  public static final Map<String, List<String>> SETS =
      resource("collections", new TypeToken<Map<String, List<String>>>() {});

  public static <T> T resource(String name, TypeToken<T> type) {
    try (var reader =
        new InputStreamReader(
            Objects.requireNonNull(
                Rules.class.getResourceAsStream(
                    (name.equals("citadel/items") ? "/" : "/battlepass/") + name + ".json")),
            java.nio.charset.StandardCharsets.UTF_8)) {
      return JSON.fromJson(reader, type.getType());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public enum Mode {
    FIXED,
    LINEAR,
    PROGRESSIVE,
    CUSTOM
  }

  public enum Track {
    FREE,
    PREMIUM,
    LEGENDARY,
    SECRET
  }

  public enum Stack {
    MAX,
    ADD,
    LATEST
  }

  public int levels = 100, prestiges = 5, extra = 50, minXp = 1000, maxXp = 10000, days = 90;
  public int daily = 5,
      weekly = 10,
      seasonal = 25,
      premium = 1000,
      legendary = 2500,
      premiumBonus = 50;
  public int boostLimit = 86400,
      potionSeconds = 120,
      potionPower = 1,
      cooldown = 30,
      armorPower = 0;
  public boolean includesPremium = true, shared = false, offlineExpiry = true, paused = false;
  public Mode mode = Mode.FIXED;
  public Stack stacking = Stack.MAX;
  public int[] custom = {};
  public int boostPotionPercent = 50, boostPotionSeconds = 7200;
  public int[] potionDurations = {}, potionPowers = {}, potionCooldowns = {};
  public int[] armorBonuses = {};
  public int[] masterEffects = {0, 1, 2, 3};
  public int[] rarities = {
    4, 4, 3, 3, 3, 4, 4, 5, 4, 3, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 2, 3, 4, 3, 2, 4, 4, 5, 2, 2,
    2, 2, 2, 2, 2, 2, 3, 6, 2, 3, 4, 2, 3, 4, 3, 4, 6, 7
  };
  public int[] xpByRank = {150, 300, 450, 600, 750};
  public int[] difficultyWeights = {16, 8, 4, 2, 1};
  public Set<String> disabledCategories = new HashSet<>();
  public boolean conditionAny = false;
  public int minimumLevel = 0;
  public Map<String, Integer> goals = new HashMap<>();

  private static void vector(int[] values, int size, int min, int max) {
    require(
        values.length == size && Arrays.stream(values).allMatch(n -> n >= min && n <= max),
        "array " + size);
  }

  public int effectDuration(int n) {
    return potionDurations.length == 0 ? potionSeconds : potionDurations[n - 31];
  }

  public int effectPower(int n) {
    return potionPowers.length == 0 ? potionPower : potionPowers[n - 31];
  }

  public int effectCooldown(int n) {
    return potionCooldowns.length == 0 ? cooldown : potionCooldowns[n - 31];
  }

  public long start;
  public String id = "dragons",
      name = "L’Éveil des Dragons",
      texture = "starling:textures/gui/battlepass.png";
  public Set<String> disabled = new HashSet<>();
  public Map<String, Integer> secret = new LinkedHashMap<>(Map.of("level", 50));
  public Map<String, List<Prize>> rewards = new LinkedHashMap<>();
  public List<Node> nodes = new ArrayList<>();
  public List<Rules> events = new ArrayList<>();
  public int[] colors = {
    0xb0a9b5, 0x52d969, 0x489aff, 0xbc6aff, 0xffc448, 0xff4242, 0xfffaff, 0x49efff
  };

  public record Prize(String kind, String value, int amount) {}

  public record Node(
      String id, String branch, int x, int y, int cost, List<String> needs, Prize reward) {}

  public Rules() {
    int x = 0;
    for (String b : "combat mining exploration alchemy craft collection prestige".split(" ")) {
      for (int j = 0; j < 3; j++)
        nodes.add(
            new Node(
                b + j,
                b,
                x,
                2 - j,
                1 + j,
                j == 0 ? List.of() : List.of(b + (j - 1)),
                item(ITEMS.get((x + 7 * j) % 50))));
      x++;
    }
  }

  public static Prize item(String id) {
    return new Prize("item", "starling:" + id, 1);
  }

  public int cap() {
    return levels + prestiges * extra;
  }

  public long end() {
    return start + days * 86400L;
  }

  public int threshold(int level) {
    double ratio = (level - 1.0) / Math.max(1, levels - 1);
    ratio = Math.min(1, ratio);
    return switch (mode) {
      case FIXED -> minXp;
      case CUSTOM -> custom[level - 1];
      case LINEAR, PROGRESSIVE ->
          minXp + (int) Math.round((maxXp - minXp) * (mode == Mode.LINEAR ? ratio : ratio * ratio));
    };
  }

  public long total(int level) {
    long result = 0;
    for (int i = 1; i <= level; i++) result += threshold(i);
    return result;
  }

  public void check() {
    require(
        id.matches("[a-z0-9_]{1,30}")
            && !name.isBlank()
            && name.length() <= 64
            && start >= 0
            && start < 100000000000L,
        "season");
    require(
        texture.matches("[a-z0-9_]+:textures/[a-z0-9_/]+[.]png") && !texture.contains(".."),
        "texture");
    require(
        levels > 0
            && levels <= 1000
            && extra > 0
            && extra <= 1000
            && prestiges >= 0
            && prestiges <= 32
            && cap() <= 2000,
        "levels");
    require(
        days >= 1
            && days <= 3650
            && minXp > 0
            && maxXp >= minXp
            && maxXp <= 1000000
            && mode != null
            && stacking != null,
        "xp");
    require(
        daily >= 0
            && weekly >= 0
            && seasonal >= 0
            && daily <= 40
            && weekly <= 40
            && seasonal <= 60
            && daily + weekly + seasonal <= 80,
        "missions");
    require(
        premium >= 0
            && legendary >= 0
            && premiumBonus >= 0
            && premiumBonus <= 500
            && boostLimit > 0
            && boostLimit <= 2592000,
        "prices");
    require(
        potionSeconds > 0
            && potionSeconds <= 3600
            && potionPower >= 0
            && potionPower <= 4
            && armorPower >= 0
            && armorPower <= 4
            && cooldown >= 0
            && cooldown <= 3600,
        "effects");
    require(
        minimumLevel >= 0
            && minimumLevel <= 2000
            && boostPotionPercent > 0
            && boostPotionPercent <= 500
            && boostPotionSeconds > 0
            && boostPotionSeconds <= 2592000,
        "minimumLevel/boost");
    if (potionDurations.length != 0) vector(potionDurations, 10, 1, 3600);
    if (potionPowers.length != 0) vector(potionPowers, 10, 0, 4);
    if (potionCooldowns.length != 0) vector(potionCooldowns, 10, 0, 3600);
    if (armorBonuses.length != 0) vector(armorBonuses, 3, 0, 4);
    require(masterEffects.length > 0 && masterEffects.length <= 8, "masterEffects");
    vector(masterEffects, masterEffects.length, 0, 7);
    vector(rarities, 50, 0, 7);
    vector(xpByRank, 5, 1, 100000);
    vector(difficultyWeights, 5, 1, 1000);
    require(
        disabledCategories != null
            && goals.entrySet().stream()
                .allMatch(
                    e ->
                        Missions.LIBRARY.containsKey(e.getKey())
                            && e.getValue() > 0
                            && e.getValue() <= 1000000),
        "goals");
    require(
        secret.keySet().stream()
            .allMatch(
                k ->
                    (!k.startsWith("item:") || ITEMS.contains(k.substring(5)))
                        && (!k.startsWith("set:") || SETS.containsKey(k.substring(4)))),
        "unknown condition");
    require(
        Arrays.stream(colors).allMatch(c -> c >= 0 && c <= 0xffffff)
            && colors.length == 8
            && disabled != null
            && !secret.isEmpty()
            && secret.entrySet().stream()
                .allMatch(
                    e ->
                        e.getValue() > 0
                            && e.getKey()
                                .matches(
                                    "(level|prestige|boss|mission|item:[a-z_]+|structure:[a-z_]+|set:[a-z_]+)")),
        "secret");
    if (mode == Mode.CUSTOM)
      require(
          custom.length == cap() && Arrays.stream(custom).allMatch(i -> i >= minXp && i <= maxXp),
          "custom");
    var seen = new HashSet<String>();
    require(nodes.size() <= 64, "nodes");
    for (Node n : nodes) {
      require(
          n.needs.size() <= 8
              && n.x >= 0
              && n.x <= 100
              && n.y >= 0
              && n.y <= 100
              && n.cost >= 0
              && n.cost <= cap()
              && n.id.matches("[a-z0-9_]{1,25}")
              && n.branch.matches("[a-z_]{1,20}")
              && seen.containsAll(n.needs)
              && seen.add(n.id),
          "tree");
      checkPrize(n.reward);
      require(!n.reward.kind.equals("choice") && !n.reward.kind.equals("bundle"), "tree choice");
    }
    rewards.forEach(
        (key, list) -> {
          String[] pair = key.split(":");
          require(
              pair.length == 2
                  && Track.valueOf(pair[0]) != null
                  && Integer.parseInt(pair[1]) > 0
                  && Integer.parseInt(pair[1]) <= cap()
                  && !list.isEmpty()
                  && list.size() <= 10,
              "rewards");
          list.forEach(Rules::checkPrize);
          expand(list);
          require(list.stream().filter(p -> p.kind.equals("choice")).count() <= 1, "choice");
        });
    var ids = new HashSet<>(List.of(id));
    require(events.size() <= 8, "events");
    for (var event : events) {
      require(event.events.isEmpty() && ids.add(event.id) && event.start > 0, "event");
      event.check();
    }
  }

  private static void checkPrize(Prize p) {
    require(
        Set.of(
                    "bundle",
                    "item",
                    "tokens",
                    "xp",
                    "boost",
                    "title",
                    "cosmetic",
                    "pet",
                    "mount",
                    "key",
                    "unlock",
                    "choice")
                .contains(p.kind)
            && p.amount > 0
            && p.amount <= 10000
            && p.value.length() <= 128,
        "prize");
    if (p.kind.equals("choice")) require(p.value.split(",").length <= 5, "choices");
    if (p.kind.equals("boost"))
      require(Integer.parseInt(p.value) > 0 && Integer.parseInt(p.value) <= 500, "boost");
    if (p.kind.equals("item") || p.kind.equals("choice"))
      require(
          p.amount <= 64
              && p.value.matches("[a-z0-9_./-]+:[a-z0-9_./-]+(,[a-z0-9_./-]+:[a-z0-9_./-]+)*")
              && (p.kind.equals("choice") || !p.value.contains(",")),
          "item");
  }

  public static void require(boolean valid, String message) {
    if (!valid) throw new IllegalArgumentException(message);
  }

  // Add-ons can define named bundles at startup. JSON can only select registered, immutable grants.
  private static final Map<String, List<Prize>> EXTENSIONS =
      new java.util.concurrent.ConcurrentHashMap<>();

  public static void registerReward(String id, List<Prize> bundle) {
    require(
        id.matches("[a-z0-9_]+:[a-z0-9_]+") && !bundle.isEmpty() && bundle.size() <= 8, "bundle");
    for (var p : bundle) {
      require(!p.kind.equals("bundle") && !p.kind.equals("choice"), "nested bundle");
      checkPrize(p);
    }
    require(EXTENSIONS.putIfAbsent(id, List.copyOf(bundle)) == null, "duplicate bundle");
  }

  public static List<Prize> expand(List<Prize> prizes) {
    var result = new ArrayList<Prize>();
    for (var p : prizes)
      if (p.kind.equals("bundle")) {
        require(EXTENSIONS.containsKey(p.value) && p.amount == 1, "bundle");
        result.addAll(EXTENSIONS.get(p.value));
      } else result.add(p);
    require(result.size() <= 10, "bundle size");
    return result;
  }

  public List<Prize> prizes(Track track, int level) {
    var override = rewards.get(track + ":" + level);
    if (override != null) return expand(override);
    // One-based catalogue numbers. Resources and elixirs on Free, sets on the upper tracks.
    int[] pool =
        switch (track) {
          case FREE ->
              new int[] {
                41, 31, 23, 3, 44, 32, 27, 4, 33, 5, 34, 11, 35, 12, 36, 13, 37, 14, 47, 29
              };
          case PREMIUM -> new int[] {42, 2, 24, 38, 25, 6, 39, 15, 16, 17, 18, 45, 48, 7};
          case LEGENDARY -> new int[] {43, 26, 9, 46, 19, 20, 21, 22, 8, 28, 30, 1};
          case SECRET -> new int[] {10, 40, 49, 50};
        };
    int index = pool[(level - 1) % pool.length] - 1;
    if (level > levels && (level - levels) % extra == 0)
      index = level == cap() ? 49 : track == Track.FREE ? 28 : 29;
    var prizes = new ArrayList<Prize>();
    prizes.add(item(ITEMS.get(index)));
    prizes.add(new Prize("tokens", "", level % extra == 0 ? 100 : 10 + track.ordinal() * 5));
    if (level % 10 == 0) prizes.add(new Prize("boost", "25", 3600));
    if (level % 25 == 0)
      prizes.add(
          new Prize("choice", "starling:legendary_battlepass_chest,starling:master_plus", 1));
    if (level <= 100 && level % 5 == 0) {
      int[] ids = VOID_TRACKS[track.ordinal()];
      int pos = level / 5 - 1 - (20 - ids.length);
      prizes.add(item(VOID_ITEMS.get(pos < 0 ? 29 + track.ordinal() : ids[pos] - 1)));
      int count =
          switch (level) {
            case 75 -> 6;
            case 100 -> 9;
            default -> prizes.size();
          };
      while (prizes.size() < count)
        prizes.add(item(VOID_ITEMS.get(29 + (prizes.size() + track.ordinal()) % 6)));
    }
    return prizes;
  }
}
