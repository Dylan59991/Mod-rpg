package com.dylan59991.starling.battlepass.core;

import java.util.*;

// A projection only. Never accept any of these values as authority from the client.
public final class View {
  public String season, name, texture, message = "";
  public boolean admin, adminOpen, active;
  public long tokens, now, end, xp, goal, earned;
  public int level, cap, prestige, bonus, mail, premium, legendary, points, base, extra;
  public List<String> seasons = new ArrayList<>(),
      players = new ArrayList<>(),
      archives = new ArrayList<>(),
      scores = new ArrayList<>(),
      boosts = new ArrayList<>();
  public Set<String> owned = new HashSet<>(), found = new HashSet<>(), history = new HashSet<>();
  public List<Missions.Slot> slots = new ArrayList<>();
  public List<Rules.Node> nodes = new ArrayList<>();
  public List<Cell> cells = new ArrayList<>();
  public Map<String, String> settings = new LinkedHashMap<>();
  public List<String> log = new ArrayList<>();
  public int participants, completed, distributed;
  public long totalXp;
  public boolean includes;
  public int[] colors, rarities;
  public int page;

  public record Cell(
      String track, int level, boolean claimed, int mask, List<Rules.Prize> prizes) {}
}
