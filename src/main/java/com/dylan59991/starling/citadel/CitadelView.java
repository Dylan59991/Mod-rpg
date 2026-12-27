package com.dylan59991.starling.citadel;

import java.util.*;

/** Server projection sent only on request, on interaction and on screen refresh. */
public final class CitadelView {
  public Journey player;
  public String notice = "";
  public int x, z;
  public int zone, npc, price;
  public boolean inside, refreshOnly;
  public long now;
  public int[] hp;
  public long[] timers;
  public List<String> scores = new ArrayList<>();
  public int ranking;
}
