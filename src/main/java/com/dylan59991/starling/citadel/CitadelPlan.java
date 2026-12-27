package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.citadel.Atlas.*;

import java.util.*;

/**
 * Immutable after construction. Each chunk replays only the strokes touching it, in order. Zero is
 * air, 1..52 are the building palette. No world access from the planner.
 */
public final class CitadelPlan {
  public static final CitadelPlan INSTANCE = new CitadelPlan();

  private record Box(int x, int y, int z, int u, int v, int w, int material) {}

  private final List<List<Box>> buckets = new ArrayList<>(1024);

  private void box(int x, int y, int z, int u, int v, int w, int m) {
    Box b = new Box(x, y, z, u, Math.min(v, 255), w, m);
    for (int a = Math.max(-16, x >> 4); a <= Math.min(15, u >> 4); a++)
      for (int c = Math.max(-16, z >> 4); c <= Math.min(15, w >> 4); c++)
        buckets.get((a + 16) * 32 + c + 16).add(b);
  }

  private void column(int x, int z, int bottom, int top, int m) {
    box(x, bottom, z, x, top, z, m);
  }

  private void disk(int x, int z, int r, int y, int top, int m) {
    for (int a = -r; a <= r; a++) {
      int b = (int) Math.sqrt(r * r - a * a);
      box(x + a, y, z - b, x + a, top, z + b, m);
    }
  }

  private void ring(int x, int z, int r, int y, int top, int m) {
    for (int a = -r; a <= r; a++) {
      int b = (int) Math.round(Math.sqrt(r * r - a * a));
      for (int s = -1; s <= 1; s += 2) {
        column(x + a, z + s * b, y, top, m);
        column(x + s * b, z + a, y, top, m);
      }
    }
  }

  private void spire(int x, int z, int y, int h, int r, int m) {
    disk(x, z, r + 1, y - 2, y + 2, 52);
    disk(x, z, r, y + 3, y + h, 3);
    for (int j = 6; j < h; j += 10) ring(x, z, r + 1, y + j, y + j + 1, 47);
    for (int i = -1; i <= 1; i += 2) {
      column(x + i * r, z, y + 4, y + h, m);
      column(x, z + i * r, y + 4, y + h, m);
    }
    for (int n = r + 2; n > 0; n--)
      disk(x, z, n, y + h + (r + 2 - n) * 2, y + h + (r + 2 - n) * 2 + 1, n <= 2 ? m : 7);
    column(x, z, y + h + 2 * r + 4, y + h + 2 * r + 9, m);
  }

  private void path(int x, int z, int u, int w, int y) {
    int l = Math.max(Math.abs(x - u), Math.abs(z - w));
    for (int i = 0; i <= l; i++) {
      int a = x + (u - x) * i / Math.max(1, l), b = z + (w - z) * i / Math.max(1, l);
      box(a - 3, y - 1, b - 3, a + 3, y, b + 3, 2);
      if (i % 9 == 0)
        for (int s = -1; s <= 1; s += 2) {
          int ax = a + (Math.abs(x - u) < Math.abs(z - w) ? 3 * s : 0),
              az = b + (Math.abs(x - u) >= Math.abs(z - w) ? 3 * s : 0);
          column(ax, az, y + 1, y + 2, 23);
          column(ax, az, y + 3, y + 3, 31);
        }
    }
  }

  private void chamber(Room r, boolean secret) {
    int x = r.x(),
        z = r.z(),
        y = r.y(),
        u = x - r.w() / 2,
        w = z - r.d() / 2,
        v = x + r.w() / 2 - 1,
        t = z + r.d() / 2 - 1,
        h = y + r.h() - 1;
    int id = r.id(),
        accent =
            secret
                ? 13 + id % 8
                : switch (id) {
                  case 3 -> 53;
                  case 7 -> 54;
                  case 8 -> 56;
                  case 11 -> 55;
                  default -> 14;
                };
    int wall = secret ? new int[] {8, 9, 10, 11, 12, 48, 51}[id % 7] : 3;
    boolean open = !secret && (id == 2 || id == 7 || id == 12 || id == 11);
    box(u, y, w, v, h, t, 0);
    box(u, y, w, v, y, t, id == 7 && !secret ? 41 : 2);
    int high = open ? y + 3 : h;
    for (int a : new int[] {u, v}) box(a, y, w, a, high, t, wall);
    for (int b : new int[] {w, t}) box(u, y, b, v, high, b, wall);
    if (!open) box(u, h, w, v, h, t, 7);
    for (int b : new int[] {w, t}) {
      if (!secret) {
        box(x - 4, y + 1, b, x + 4, y + 9, b, 0);
        for (int a = u + 4; a < v - 1; a += 8) {
          if (Math.abs(x - a) < 6) continue;
          box(a, y + 1, b, a + 1, high, b, 23);
          if (!open) box(a + 2, y + 5, b, a + 4, high - 5, b, 21);
          column(a, b, high + 1, high + 3, 48);
        }
      }
    }
    if (!secret) {
      for (int a : new int[] {u, v}) {
        box(a, y + 1, z - 3, a, y + 7, z + 3, 0);
        for (int b = w + 4; b < t - 2; b += 8) {
          if (Math.abs(z - b) < 6) continue;
          box(a, y + 1, b, a, high, b + 1, 24);
          if (!open) box(a, y + 4, b + 2, a, high - 5, b + 4, 21);
        }
      }
      for (int a : new int[] {u + 3, v - 3})
        for (int b : new int[] {w + 3, t - 3})
          spire(a, b, y, Math.min(255 - y - 16, high - y + 6), 3, accent);
      for (int b = w + 8; b < t - 4; b += 9)
        for (int s : new int[] {-1, 1}) {
          int a = x + s * (r.w() / 2 - 8);
          box(a - 1, y + 1, b - 1, a + 1, open ? y + 6 : h - 2, b + 1, 23);
          column(a - s * 2, b, y + 3, y + 3, 31);
          if (id == 5) box(a + 2 * s, y + 1, b + 1, a + 2 * s, y + 5, b + 6, 57);
          if (id == 4) box(a - 3, y + 1, b, a + 3, y + 6, b, 29);
          if (id == 7) {
            column(a, b, y + 1, y + 7, 43);
            disk(a, b, 4, y + 6, y + 9, 44);
            column(a - s * 3, b + 2, y + 1, y + 1, 45);
          }
          if (id == 6) box(a - 2, y + 1, b + 1, a + 2, y + 2, b + 3, 58);
          if (id == 9) box(a - 2, y + 1, b + 1, a + 2, y + 2, b + 3, 51);
          if (id == 10) box(a - 3, y + 4, b - 2, a + 3, y + 4, b + 2, 55);
        }
      // Recessed arches, banners, rose windows and tiered illuminated ribs.
      if (!open) {
        for (int level = y + 11; level < h; level += 12) {
          for (int a : new int[] {u, v}) box(a, level, w, a, level, t, 47);
          for (int b : new int[] {w, t}) box(u, level, b, v, level, b, 47);
        }
        for (int b : new int[] {w, t})
          for (int a = u + 4; a < v - 1; a += 8) {
            if (Math.abs(x - a) < 6) continue;
            for (int k = 0; k < 4; k++) box(a + k, h - 1 - k * 2, b, a + k, h - 2 * k, b, 8);
            column(a, b, y + 5, h - 3, 8);
            for (int k = y + 7; k < h - 4; k += 9) column(a, b, k, k + 1, 14);
            if ((a - u) % 16 == 4) {
              box(a + 2, y + 10, b, a + 4, Math.min(h - 3, y + 19), b, 8);
              column(a + 3, b, y + 11, y + 17, 13);
              box(a + 2, y + 15, b, a + 4, y + 15, b, 14);
            }
            if (h < 236) spire(a, b, h - 2, 7, 2, 14);
          }
        for (int a : new int[] {u, v})
          for (int b = z - 9; b <= z + 9; b += 18) {
            column(a, b, y + 3, h - 2, 16);
            if (h < 230) spire(a, b, h - 5, 11, 3, 13);
          }
        for (int k = 0; k < 5; k++)
          box(u + k * 2, h + k, w + k * 2, v - k * 2, h + k, t - k * 2, k % 2 == 0 ? 7 : 3);
        if (id != 14 && h <= 206) spire(x, z, h + 4, 18, 6, 13);
      }
      // Guide lighting and walkways leave the arrival square clear.
      for (int dx : new int[] {-1, 1}) {
        for (int b = w + 2; b < t - 1; b++) {
          column(x + dx * 4, b, y, y, 8);
          if ((b - z) % 7 == 0) column(x + dx * 4, b, y, y, 14);
        }
        for (int a = u + 2; a < v - 1; a++) column(a, z + dx * 4, y, y, (a - x) % 7 == 0 ? 14 : 8);
      }
      if (id == 2) {
        for (int s : new int[] {-1, 1})
          for (int q : new int[] {-1, 1}) {
            int a = x + 22 * s, b = z + 22 * q;
            disk(a, b, 10, y + 1, y + 1, 7);
            ring(a, b, 9, y + 2, y + 2, 24);
            disk(a, b, 8, y + 2, y + 2, 16);
            spire(a, b, y + 1, 14, 3, 14);
            for (int c = 0; c < 4; c++)
              spire(
                  a + (int) (9 * Math.cos(c * Math.PI / 2)),
                  b + (int) (9 * Math.sin(c * Math.PI / 2)),
                  y + 1,
                  9,
                  2,
                  13);
          }
      }
      if (id == 1 || id == 14) {
        for (int s : new int[] {-1, 1}) {
          int a = x + s * 13;
          box(a - 2, y + 1, z - 4, a + 2, y + 15, z, 47);
          box(a - 3, y + 9, z - 5, a + 3, y + 14, z, 8);
          box(a - 2, y + 16, z - 4, a + 2, y + 20, z, 51);
          for (int k : new int[] {-1, 1}) column(a + k, z, y + 18, y + 18, 14);
          column(a + s * 4, z, y + 6, y + 18, 15);
        }
      }
      if (id == 12 || id == 11 || id == 15 || id == 13)
        for (int rad : new int[] {9, 15, 20}) ring(x, z, rad, y, y, accent);
      if (id == 13)
        for (int s : new int[] {-1, 1})
          for (int q : new int[] {-1, 1})
            column(x + s * 9, z + q * 9, y + 1, y + 3, 53 + (s + 1) + (q + 1) / 2);
      box(x - 2, y, z - r.d() / 2, x + 2, y, t, 8);
    } else {
      ring(x, z, 5, y, y, accent);
      column(x, z - 3, y + 1, y + 1, 39);
      column(x, z + 4, y + 1, y + 1, 34);
      for (int i = 0; i < id % 6 + 3; i++) {
        double theta = i * 2 * Math.PI / (id % 6 + 3);
        int a = x + (int) (6 * Math.cos(theta)), b = z + (int) (6 * Math.sin(theta));
        column(a, b, y + 1, y + 2 + id % 5, 23);
        column(a, b, y + 3 + id % 5, y + 3 + id % 5, accent);
      }
    }
  }

  private CitadelPlan() {
    for (int i = 0; i < 1024; i++) buckets.add(new ArrayList<>());
    for (int y = 12; y <= 80; y += 4) disk(0, 0, 45 + (y - 12) * 2, y, y + 3, y % 8 == 0 ? 9 : 11);
    disk(0, 0, 184, 77, 80, 2);
    for (int r : new int[] {46, 86, 142, 180}) {
      ring(0, 0, r, 80, 80, 16);
      if (r == 180) {
        ring(0, 0, r, 81, 91, 52);
        ring(0, 0, r + 1, 90, 92, 47);
      }
    }
    for (int i = 0; i < 16; i++) {
      double a = i * Math.PI / 8, dx = Math.sin(a), dz = Math.cos(a);
      int x = (int) Math.round(dx * 178), z = (int) Math.round(dz * 178);
      spire(x, z, 76, i % 2 == 0 ? 54 : 24, 6, 14);
      if (i % 2 == 0) {
        int u = (int) Math.round(237 * dx), w = (int) Math.round(237 * dz);
        for (int n = 1; n <= 19; n++) disk(u, w, n, 42 + n * 2, 43 + n * 2, 9);
        spire(u, w, 81, 23, 4, 13);
        for (int l = 0; l <= 62; l++) {
          int cx = (int) (dx * (l + 177)),
              cz = (int) (dz * (l + 177)),
              y = 78 - (int) (19 * Math.sin(Math.PI * l / 62));
          box(cx - 1, y, cz - 1, cx + 1, y + (l % 6 < 3 ? 1 : 3), cz + 1, 47);
        }
        path(x, z, u, w, 80);
      }
      if (i % 4 == 2) spire((int) (dx * 115), (int) (dz * 115), 81, 86, 9, 53 + i / 4);
      if (i % 2 == 1) column(x, z, 14, 76, 15);
    }
    disk(0, 0, 58, 81, 126, 3);
    for (int n = 0; n < 12; n++) {
      double a = Math.PI * n / 6;
      spire((int) (58 * Math.sin(a)), (int) (58 * Math.cos(a)), 77, 65 + n % 3 * 9, 4, 16);
    }
    path(0, 165, 0, 252, 80);
    box(-5, 81, 170, 5, 96, 206, 0);
    for (Room r : ROOMS) {
      if (r.y() > 80) disk(r.x(), r.z(), Math.min(r.w(), r.d()) / 2, r.y() - 6, r.y() - 1, 9);
    }
    // Supporting colonnades precede carving so they never fill a playable chamber.
    for (var r : ROOMS)
      if (r.y() > 86) {
        int x = r.x(), z = r.z(), y = r.y();
        for (int sx : new int[] {-1, 1})
          for (int sz : new int[] {-1, 1}) {
            int a = x + sx * (r.w() / 2 - 6), b = z + sz * (r.d() / 2 - 6);
            disk(a, b, 5, 69, y, 3);
            ring(a, b, 6, 78, y, 7);
            for (int k = 82; k < y; k += 12) disk(a, b, 7, k, k + 1, 47);
            column(a + sx * 5, b + sz * 3, 84, y, 16);
          }
        for (int k = 0; k < 8; k++)
          box(
              x - r.w() / 2 + k * 2,
              y - 2 * k - 1,
              z - r.d() / 2 + k * 2,
              x + r.w() / 2 - k * 2 - 1,
              y - 2 * k,
              z + r.d() / 2 - k * 2 - 1,
              k % 3 == 0 ? 47 : 3);
      }
    for (int a : new int[] {-1, 1}) {
      for (int z : new int[] {-55, 2, 65}) {
        int x = a * (z == 2 ? 38 : 50);
        spire(x, z, 76, z == 2 ? 142 : 114, 7, 13);
        for (int k = 0; k < 4; k++) {
          int cx = x + (int) (10 * Math.cos(k * Math.PI / 2)),
              cz = z + (int) (10 * Math.sin(k * Math.PI / 2));
          spire(cx, cz, 78, z == 2 ? 121 : 93, 3, 14);
        }
      }
      for (int i = 0; i < 5; i++) {
        int x = a * (19 + i * 7);
        spire(x, -94, 77, 132 - i * 10, 4, 14);
        column(x, -99, 48, 205 - i * 10, 16);
      }
    }
    for (Room r : ROOMS) chamber(r, false);
    for (Room r : HIDDEN) chamber(r, true);
    // Crown of the observatory. Rings remain inside the 256-block envelope.
    for (int i = 0; i < 8; i++) {
      double angle = i * Math.PI / 4;
      spire(
          (int) (21 * Math.sin(angle)),
          38 + (int) (21 * Math.cos(angle)),
          192,
          i % 2 == 0 ? 31 : 20,
          3,
          14);
    }
    for (var r : ROOMS) {
      int x = r.x(), y = r.y(), z = r.z();
      box(x - 11, y + 1, z - 15, x + 11, y + 7, z + 10, 0);
      column(x, z + 4, y + 1, y + 1, r.id() == 1 ? 33 : 37);
      column(x - 4, z, y + 1, y + 1, 36);
      column(x + 4, z, y + 1, y + 1, 34);
      column(x - 6, z - 6, y + 1, y + 1, 38);
      column(x + 6, z - 6, y + 1, y + 1, 40);
      column(x + 6, z + 6, y + 1, y + 1, 35);
      column(x - 8, z + 8, y + 1, y + 1, 48);
    }
    for (int i = 0; i < 3; i++) ring(0, 38, 19 + i * 9, 224 + i * 12, 224 + i * 12, 14);
    column(0, 30, 193, 255, 13);
    // Cardinal landing bridges terminate exactly at the outer boundary.
    box(-256, 80, -2, -235, 80, 2, 2);
    box(235, 80, -2, 255, 80, 2, 2);
    box(-2, 80, -256, 2, 80, -235, 2);
    box(-2, 80, 235, 2, 80, 255, 2);
  }

  public byte[] chunk(int cx, int cz, long seed) {
    if (cx < -16 || cz < -16 || cx > 15 || cz > 15) return null;
    byte[] out = new byte[65536];
    int x = cx * 16, z = cz * 16;
    for (Box b : buckets.get((cx + 16) * 32 + cz + 16)) {
      for (int a = Math.max(x, b.x); a <= Math.min(x + 15, b.u); a++)
        for (int c = Math.max(z, b.z); c <= Math.min(z + 15, b.w); c++) {
          int i = ((a - x) * 16 + (c - z)) * 256;
          if (b.y > b.v) continue;
          Arrays.fill(out, i + b.y, i + b.v + 1, (byte) b.material);
        }
    }
    var random = new Random(seed ^ cx * 341873128712L ^ cz * 132897987541L);
    for (int i = 0; i < out.length; i++) if (out[i] == 2 && random.nextInt(21) == 0) out[i] = 6;
    return out;
  }
}
