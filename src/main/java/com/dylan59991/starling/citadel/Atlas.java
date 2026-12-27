package com.dylan59991.starling.citadel;

import java.util.*;

/** One-based IDs follow the design document. Coordinates name the central floor block. */
public final class Atlas {
  public record Room(int id, int floor, int x, int y, int z, int w, int d, int h) {
    public boolean contains(int a, int b, int c) {
      return a >= x - w / 2
          && a < x + w / 2
          && c >= z - d / 2
          && c < z + d / 2
          && b >= y
          && b < y + h;
    }
  }

  public static final List<Room> ROOMS =
      List.of(
          new Room(1, 0, 0, 80, 224, 48, 32, 45),
          new Room(2, 0, 0, 80, 120, 96, 96, 24),
          new Room(3, 2, -116, 96, 106, 64, 48, 32),
          new Room(4, -1, 88, 48, 38, 64, 64, 40),
          new Room(5, 4, -96, 120, -78, 80, 64, 48),
          new Room(6, 3, -135, 108, 8, 64, 64, 36),
          new Room(7, 2, 164, 96, 116, 96, 80, 40),
          new Room(8, 5, 114, 132, -80, 64, 48, 32),
          new Room(9, -1, -83, 46, 16, 96, 64, 32),
          new Room(10, 1, 80, 88, 102, 64, 48, 24),
          new Room(11, 9, 0, 192, 38, 48, 48, 64),
          new Room(12, 6, 0, 144, -142, 96, 96, 48),
          new Room(13, 7, 0, 166, 102, 64, 64, 48),
          new Room(14, 8, 0, 180, -38, 96, 96, 64),
          new Room(15, -2, 0, 0, -58, 80, 80, 80));
  public static final int[] NPC_ROOM = {1, 2, 6, 2, 2, 9, 10, 5, 12, 8, 7, 13};
  public static final int[] BOSS_ROOM = {3, 7, 11, 8, 14, 15, 3, 7, 4, 10, 9, 5, 13, 11};
  public static final int[] HEALTH = {
    2500, 4000, 5500, 8000, 15000, 30000, 600, 750, 900, 1000, 1200, 1400, 1800, 2000
  };
  public static final int[] LOOT = {21, 22, 23, 24, 48, 43, 1, 4, 6, 41, 8, 19, 10, 29};
  public static final List<Room> HIDDEN = hidden();

  private static List<Room> hidden() {
    var rooms = new ArrayList<Room>();
    for (int i = 0; i < 25; i++) {
      double angle = (i + .5) * Math.PI * 2 / 25;
      rooms.add(
          new Room(
              i + 1,
              -1,
              (int) Math.round(182 * Math.sin(angle)),
              42,
              (int) Math.round(182 * Math.cos(angle)),
              16,
              16,
              12));
    }
    return List.copyOf(rooms);
  }

  public static Room room(int id) {
    return ROOMS.get(id - 1);
  }

  public static int here(int x, int y, int z) {
    for (var r : ROOMS) if (r.contains(x, y, z)) return r.id;
    return 0;
  }

  private Atlas() {}
}
