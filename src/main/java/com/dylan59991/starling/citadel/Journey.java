package com.dylan59991.starling.citadel;

import java.util.*;

/** Persistent per-player ledger. Receiving a seal never counts as defeating its guardian. */
public final class Journey {
  public String name = "", origin = "minecraft:overworld";
  public double x, y, z;
  public int corruption,
      reputation,
      checkpoint = 1,
      difficulty,
      deaths,
      peak,
      arena,
      highest,
      kills,
      waves,
      pet;
  public int dailyKills, weeklyKills;
  public long day, week;
  public long started, finished, possessedUntil, arenaStart;
  public int waveRemaining;
  public boolean cleanRun, pureRun;
  public boolean attuned, altar, riddle, reduced, entered;
  public Set<Integer> zones = new TreeSet<>(),
      rooms = new TreeSet<>(),
      met = new TreeSet<>(),
      bosses = new TreeSet<>(),
      items = new TreeSet<>(),
      awards = new TreeSet<>(),
      quests = new TreeSet<>();
  public Map<String, Long> clocks = new HashMap<>();
  public Map<Integer, Integer> victories = new TreeMap<>();

  public boolean seals() {
    return bosses.containsAll(List.of(1, 2, 3, 4));
  }

  public boolean allowed(int id) {
    return id >= 1
        && id <= 15
        && entered
        && (id <= 2 || met.contains(1))
        && (id != 14 || altar && seals())
        && (id != 15 || altar && seals() && riddle && bosses.contains(5));
  }

  public int rank() {
    return Math.min(9, reputation / 100);
  }

  public void corrupt(int delta) {
    corruption = Math.max(0, Math.min(100, corruption + delta));
    peak = Math.max(peak, corruption);
  }

  public int stage() {
    if (!entered) return 0;
    if (!met.contains(1)) return 1;
    if (!seals()) return 2;
    if (!altar) return 3;
    if (!bosses.contains(5)) return 4;
    if (!riddle) return 5;
    if (!bosses.contains(6)) return 6;
    if (rooms.size() < 25) return 7;
    if (items.size() < 50) return 8;
    return 9;
  }

  public boolean earned(int n) {
    return switch (n) {
      case 1 -> entered;
      case 2 -> zones.size() == 15;
      case 3 -> rooms.size() == 25;
      case 4 -> bosses.stream().filter(k -> k >= 7).count() == 8;
      case 5 -> bosses.contains(5);
      case 6 -> bosses.contains(6);
      case 7 -> items.size() == 50;
      case 8 -> finished > 0 && cleanRun;
      case 9 -> finished > 0 && pureRun;
      case 10 -> awards.size() == 9;
      default -> false;
    };
  }
}
