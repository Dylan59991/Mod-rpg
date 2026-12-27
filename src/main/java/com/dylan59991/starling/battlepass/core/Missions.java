package com.dylan59991.starling.battlepass.core;

import static com.dylan59991.starling.battlepass.core.Rules.*;

import com.google.gson.reflect.TypeToken;
import java.util.*;

public final class Missions {
  public record Template(String category, String action, List<String> targets) {}

  public record Goal(String action, String target, int count, int xp) {}

  public record Task(String id, String category, int rank, int weight, List<Goal> goals) {}

  public static final Map<String, Task> LIBRARY = build();

  private static Map<String, Task> build() {
    Map<String, Task> tasks = new LinkedHashMap<>();
    for (Template t : resource("templates", new TypeToken<List<Template>>() {})) {
      for (String target : t.targets)
        for (int rank = 0; rank < 5; rank++)
          for (int variant = 0; variant < 2; variant++) {
            String id = t.category + "_" + target + "_" + rank + "_" + variant;
            var goals = new ArrayList<Goal>();
            int scale =
                switch (t.action) {
                  case "mine", "place", "harvest" -> 10;
                  case "visit", "raid", "enchanted", "fish", "drink" -> 1;
                  default -> t.category.equals("boss") ? 1 : 3;
                };
            goals.add(new Goal(t.action, target, scale * (rank + 1), 150 * (rank + 1)));
            if (variant == 1)
              goals.add(
                  new Goal(
                      "craft",
                      List.of("torch", "bread", "book", "iron_sword", "golden_apple").get(rank),
                      1 + rank,
                      100 * (rank + 1)));
            require(
                tasks.put(id, new Task(id, t.category, rank, 16 >> rank, goals)) == null,
                "duplicate");
          }
    }
    for (String name :
        "creature zone secret forge mini boss invasion wave purify relic reputation riddle hard collection oblivion"
            .split(" ")) {
      int rank =
          switch (name) {
            case "hard", "oblivion" -> 4;
            case "boss", "mini", "invasion" -> 3;
            case "zone", "purify", "reputation" -> 0;
            default -> 2;
          };
      String id = "citadel_" + name;
      tasks.put(
          id,
          new Task(
              id,
              "citadel",
              rank,
              16 >> rank,
              List.of(
                  new Goal("citadel", name, name.equals("creature") ? 3 : 1, 150 * (1 + rank)))));
    }
    return Collections.unmodifiableMap(tasks);
  }

  public static final class Slot {
    public String id;
    public int period, step, count, amount, xp;
    public long reset;

    public Slot(String id, int period, long reset) {
      this.id = id;
      this.period = period;
      this.reset = reset;
    }

    public Task task() {
      return LIBRARY.get(id);
    }

    public boolean done() {
      return step == task().goals.size();
    }

    public Goal goal() {
      var g = task().goals.get(step);
      return step == 0 && amount > 0 ? new Goal(g.action, g.target, amount, xp) : g;
    }

    public int multiplier() {
      return period == 0 ? 1 : period == 1 ? 4 : 10;
    }
  }

  // UTC resets. Keep assignments, including completed ones, until their own deadline.
  public static void refresh(List<Slot> slots, Rules r, long now, String owner, Set<String> avoid) {
    var used = new HashSet<String>();
    int[] limits = {r.daily, r.weekly, r.seasonal};
    slots.removeIf(
        s -> {
          if (s.reset <= now
              || s.task() == null
              || r.disabledCategories.contains(s.task().category)
              || r.disabled.contains(s.id)
              || limits[s.period] == 0) {
            avoid.add(s.id);
            return true;
          }
          limits[s.period]--;
          used.add(subject(s.task()));
          return false;
        });
    if (avoid.size() > 300) avoid.clear();
    long[] ends = {
      (now / 86400 + 1) * 86400, ((now + 259200) / 604800 + 1) * 604800 - 259200, r.end()
    };
    for (int i = 2; i >= 0; i--) {
      if (limits[i] == 0) continue;
      Random rng = new Random(Objects.hash(r.id, r.shared ? "" : owner, i, ends[i]));
      Map<String, Queue<Task>> pools = new TreeMap<>();
      for (Task t : LIBRARY.values())
        if (!r.disabledCategories.contains(t.category)
            && !r.disabled.contains(t.id)
            && (!avoid.contains(t.id) || r.shared)
            && !used.contains(subject(t))
            && (i != 2 || !t.category.equals("citadel"))
            && (i != 0 || t.rank <= 2)
            && (!t.category.equals("boss") || i > 0)) {
          pools.computeIfAbsent(t.category, k -> new ArrayDeque<>()).add(t);
        }
      var categories = new ArrayList<>(pools.keySet());
      Collections.shuffle(categories, rng);
      while (limits[i] > 0 && !categories.isEmpty()) {
        for (var it = categories.iterator(); it.hasNext() && limits[i] > 0; ) {
          var candidates = pools.get(it.next());
          candidates.removeIf(t -> used.contains(subject(t)));
          if (candidates.isEmpty()) {
            it.remove();
            continue;
          }
          int roll =
              rng.nextInt(candidates.stream().mapToInt(t -> r.difficultyWeights[t.rank]).sum());
          for (Task task : candidates)
            if ((roll -= r.difficultyWeights[task.rank]) < 0) {
              var next = new Slot(task.id, i, Math.min(r.end(), ends[i]));
              next.amount = r.goals.getOrDefault(task.id, task.goals.get(0).count);
              next.xp = r.xpByRank[task.rank];
              slots.add(next);
              used.add(subject(task));
              limits[i]--;
              break;
            }
        }
      }
    }
  }

  private static String subject(Task task) {
    var g = task.goals.get(0);
    return g.action + ":" + g.target;
  }
}
