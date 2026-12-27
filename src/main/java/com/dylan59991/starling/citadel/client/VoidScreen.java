package com.dylan59991.starling.citadel.client;

import static com.dylan59991.starling.citadel.Citadel.*;

import com.dylan59991.starling.battlepass.client.PassArt;
import com.dylan59991.starling.citadel.*;
import java.util.*;
import net.minecraft.Util;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class VoidScreen extends Screen {
  public static int amount = -1;
  private static final int WHITE = 0xfffff5ff,
      LILAC = 0xffe6adff,
      GOLD = 0xffffcb7f,
      GREEN = 0xff82ffa6;
  private CitadelView v;
  private Journey j;
  private int page = 1,
      bank,
      npc = 1,
      mx,
      my,
      filter,
      grade,
      focus = 1,
      floor = -3,
      panX,
      panY,
      zoom = 1,
      sort = 1,
      marker;
  private String query = "", hint = "", notice = "", confirm = "";
  private Runnable pending;
  private float scale, ox, oy;
  private GuiGraphics g;
  private final long opened = Util.getMillis();
  private long updated;

  private record Hit(int x, int y, int w, int h, Runnable fn) {}

  private final List<Hit> hits = new ArrayList<>();

  private VoidScreen() {
    super(Component.translatable("itemGroup.starling.void"));
  }

  public static void show(CitadelView snapshot) {
    var mc = Minecraft.getInstance();
    if (mc.player == null || snapshot.refreshOnly && !(mc.screen instanceof VoidScreen)) return;
    var s = mc.screen instanceof VoidScreen c ? c : new VoidScreen();
    s.v = snapshot;
    s.j = snapshot.player;
    s.updated = Util.getMillis();
    s.notice = snapshot.notice;
    if (snapshot.npc > 0) {
      s.npc = snapshot.npc;
      s.select(9);
    }
    if (mc.screen != s) mc.setScreen(s);
  }

  public boolean isPauseScreen() {
    return false;
  }

  private String t(String id) {
    return tr(id).getString();
  }

  private String name(int id) {
    return item(id).getDescription().getString();
  }

  private void art(String id, int x, int y, int w, int h) {
    PassArt.image(g, key("textures/gui/void/" + id + ".png"), x, y, w, h);
  }

  private void txt(String s, int x, int y, int w, int size, int color) {
    PassArt.text(g, font, s, x, y, w, size, color, false);
  }

  private void mid(String s, int x, int y, int w, int size, int color) {
    PassArt.text(g, font, s, x, y, w, size, color, true);
  }

  private boolean hover(int x, int y, int w, int h) {
    return mx >= x && my >= y && mx < x + w && my < y + h;
  }

  private boolean hit(int x, int y, int w, int h, String tip, Runnable fn) {
    if (fn != null) hits.add(new Hit(x, y, w, h, fn));
    boolean over = hover(x, y, w, h);
    if (over && !tip.isEmpty()) hint = tip;
    return over;
  }

  private void btn(int x, int y, int w, int h, String s, boolean active, Runnable fn) {
    boolean over = hit(x, y, w, h, s.length() * 6 > w ? s : "", fn);
    art(active || over && fn != null ? "active" : "tab", x, y, w, h);
    if (over && fn != null)
      g.fill(
          x + 4,
          y + 3,
          x + w - 4,
          y + h - 3,
          ((int) (30 + 10 * Math.sin(Util.getMillis() * .009)) << 24) | 0xd47dff);
    mid(s, x + 7, y + (h - 13) / 2, w - 14, 13, fn == null ? 0xffa693b6 : WHITE);
  }

  private void panel(int x, int y, int w, int h, String s, int icon) {
    art("edge", x, y, w, h);
    if (!s.isEmpty()) {
      art("icon" + icon, x + 12, y + 7, 17, 17);
      txt(s, x + 35, y + 6, w - 48, 16, WHITE);
      g.fill(x + 8, y + 28, x + w - 8, y + 29, 0xff8840a3);
    }
  }

  private void send(String k, int id) {
    VoidWire.send(k, id, 0);
  }

  private void ask(String s, Runnable fn) {
    confirm = s;
    pending = fn;
  }

  private void select(int n) {
    page = n;
    bank = n > 8 ? 8 : 0;
    query = "";
    if (n == 7) send("ranking", sort);
  }

  private int percent() {
    return (j.zones.size() + j.rooms.size() + j.bosses.size() + j.items.size()) * 100 / 104;
  }

  private void bar(int x, int y, int w, int pct) {
    g.fill(x, y, x + w, y + 13, 0xffa95ac9);
    g.fill(x + 1, y + 1, x + w - 1, y + 12, 0xff20112c);
    int end = x + 2 + (w - 4) * pct / 100;
    g.fillGradient(x + 2, y + 2, end, y + 11, 0xffec6bff, 0xff7303c9);
    g.fill(end - 1, y + 2, end + 1, y + 11, WHITE);
    mid(pct + " %", x + w + 3, y - 2, 39, 14, WHITE);
  }

  private void overview() {
    panel(5, 96, 257, 342, "", 0);
    art("citadel", 17, 107, 233, 163);
    for (int i = 0; i < 3; i++) mid(t("intro" + i), 18, 275 + i * 13, 230, 12, WHITE);
    String[] fields = {"512 × 512", "256", "12", "15", "25", t("extreme")};
    for (int i = 0; i < 6; i++) {
      int y = 319 + i * 17;
      g.fill(19, y, 248, y + 16, 0xff281339);
      art("icon" + i, 23, y + 1, 14, 14);
      txt(t("size" + i), 42, y + 1, 123, 12, WHITE);
      mid(fields[i], 174, y + 1, 70, 12, i == 5 ? 0xffff5379 : WHITE);
    }
    panel(265, 96, 292, 138, t("progress"), 0);
    bar(278, 134, 221, percent());
    int[] counts = {
      (int) j.bosses.stream().filter(k -> k <= 6).count(),
      j.zones.size(),
      j.items.size(),
      j.rooms.size()
    };
    int[] pages = {3, 2, 5, 8};
    for (int i = 0; i < 4; i++) {
      int x = 275 + i * 68, n = pages[i];
      boolean over = hit(x, 159, 66, 63, t("page" + n), () -> select(n));
      art(over ? "active" : "tab", x, 159, 66, 63);
      art("icon" + (n - 1), x + 23, 166, 20, 20);
      mid(t("count" + i), x + 3, 189, 60, 10, LILAC);
      mid(counts[i] + " / " + new int[] {6, 15, 50, 25}[i], x + 4, 201, 58, 14, WHITE);
    }
    panel(265, 235, 292, 99, t("main"), 3);
    art("tab", 277, 268, 268, 54);
    txt(t("stage" + j.stage()), 287, 275, 218, 14, WHITE);
    txt(t("step" + j.stage()), 287, 295, 219, 12, LILAC);
    btn(510, 279, 26, 28, ">", true, () -> select(4));
    panel(265, 335, 292, 103, t("exclusive"), 0);
    for (int i = 0; i < 6; i++) {
      int x = 277 + i * 45, n = new int[] {1, 15, 20, 25, 43, 50}[i];
      g.fill(x, 371, x + 42, 416, 0xffec9c39);
      g.fill(x + 1, 372, x + 41, 415, 0xff210b2c);
      art("i" + n, x + 2, 373, 38, 38);
      hit(
          x,
          371,
          42,
          45,
          name(n),
          () -> {
            focus = n;
            select(5);
          });
    }
    panel(560, 96, 234, 248, t("map"), 1);
    art("map", 573, 128, 182, 162);
    for (int i = 0; i < 3; i++) {
      int a = i;
      btn(
          755,
          136 + i * 22,
          25,
          22,
          new String[] {"+", "-", "O"}[i],
          false,
          () -> {
            select(2);
            zoom = a == 0 ? 2 : 1;
            panX = panY = 0;
          });
    }
    hit(575, 128, 180, 160, t("page2"), () -> select(2));
    mid(v.zone > 0 ? t("zone" + v.zone) : t("outside"), 575, 295, 201, 14, GOLD);
    mid(
        t("corruption") + " " + j.corruption + " %   •   " + t("rank" + (j.rank() + 1)),
        575,
        315,
        201,
        12,
        LILAC);
    art("trim", 565, 350, 224, 55);
    btn(579, 384, 197, 36, t("travel"), true, () -> select(2));
  }

  private void map() {
    panel(6, 96, 490, 341, t("map"), 1);
    int cx = 248 + panX, cy = 276 + panY;
    g.enableScissor(21, 127, 478, 419);
    art("map", cx - 158 * zoom, cy - 145 * zoom, 316 * zoom, 290 * zoom);
    for (var r : Atlas.ROOMS) {
      int i = r.id();
      if (floor != -3 && r.floor() != floor) continue;
      int x = cx + r.x() * zoom * 2 / 3, y = cy + r.z() * zoom * 3 / 5;
      boolean unlocked = j.allowed(i);
      if (marker == i)
        for (int k = 0; k < 32; k++) {
          int a = cx + (v.x + (r.x() - v.x) * k / 32) * zoom * 2 / 3,
              b = cy + (v.z + (r.z() - v.z) * k / 32) * zoom * 3 / 5;
          g.fill(a, b, a + 2, b + 2, GOLD);
        }
      if (x < 29 || x > 467 || y < 137 || y > 410) continue;
      g.fill(x - 9, y - 9, x + 9, y + 9, unlocked ? 0xff7c2d97 : 0xff21132f);
      mid("" + i, x - 8, y - 7, 16, 12, j.zones.contains(i) ? GREEN : unlocked ? GOLD : LILAC);
      hit(x - 10, y - 10, 20, 20, t("zone" + i), () -> marker = i);
      for (int q : j.met)
        if (Atlas.NPC_ROOM[q - 1] == i) art("npc" + q, x + 9 + (q % 3) * 9, y - 12, 10, 10);
    }
    if (v.inside) {
      int x = cx + v.x * zoom * 2 / 3, y = cy + v.z * zoom * 3 / 5;
      g.fill(x - 2, y - 2, x + 3, y + 3, GREEN);
    }
    g.disableScissor();
    btn(32, 134, 26, 23, "+", false, () -> zoom = Math.min(3, zoom + 1));
    btn(32, 159, 26, 23, "-", false, () -> zoom = Math.max(1, zoom - 1));
    btn(
        65,
        134,
        100,
        23,
        t("floor") + " " + (floor == -3 ? "*" : floor),
        false,
        () -> floor = floor == 9 ? -3 : floor + 1);
    panel(499, 96, 295, 341, t("travel"), 0);
    for (int i = 1; i <= 15; i++) {
      int n = i;
      btn(
          513,
          126 + i * 18,
          265,
          18,
          i + "   " + t("zone" + i) + (j.zones.contains(i) ? "  +" : ""),
          marker == i,
          j.allowed(n) && v.inside ? () -> ask(t("zone" + n), () -> send("travel", n)) : null);
    }
    btn(516, 122, 258, 21, t("return"), false, v.inside ? () -> send("return", 0) : null);
  }

  private boolean done(int i) {
    return i == 7
        ? j.clocks.getOrDefault("daily", -1L) == v.now / 86400
        : i == 8 ? j.clocks.getOrDefault("weekly", -1L) == v.now / 604800 : j.quests.contains(i);
  }

  private String quest(int i) {
    return t("quest" + i)
        + (i == 7
            ? "  " + (v.now / 86400 == j.day ? j.dailyKills : 0) + " / 5"
            : i == 8 ? "  " + (v.now / 604800 == j.week ? j.weeklyKills : 0) + " / 30" : "");
  }

  private String serviceLabel(int n, int i) {
    int cost = n == 11 ? v.price * (j.pet + 1) : v.price;
    return t("service" + n + "_" + i).replace("{price}", cost + " " + name(30));
  }

  private void people() {
    panel(5, 96, 176, 342, "", 0);
    art("citadel", 16, 108, 154, 109);
    bar(18, 230, 106, percent());
    for (int i = 0; i < 4; i++) {
      int y = 256 + i * 19;
      art("icon" + i, 19, y, 15, 15);
      txt(t("count" + i), 39, y, 83, 12, WHITE);
      txt(
          ""
              + new int[] {
                    (int) j.bosses.stream().filter(n -> n <= 6).count(),
                    j.zones.size(),
                    j.items.size(),
                    j.rooms.size()
                  }
                  [i],
          134,
          y,
          33,
          13,
          LILAC);
    }
    btn(17, 349, 151, 31, t("map"), false, () -> select(2));
    btn(17, 387, 151, 31, t("travel"), true, () -> select(2));
    panel(181, 96, 291, 342, "", 0);
    art(npc == 1 ? "guardian" : "npc" + npc, 194, 109, 265, 133);
    art("tab", 243, 220, 165, 33);
    mid(t("npc" + npc), 251, 222, 149, 15, WHITE);
    mid(t("role" + npc), 251, 238, 149, 10, LILAC);
    mid(t("talk" + npc), 196, 259, 262, 13, WHITE);
    mid(t("zone" + Atlas.NPC_ROOM[npc - 1]), 196, 277, 262, 12, GOLD);
    int count = new int[] {0, 1, 3, 4, 2, 8, 5, 3, 1, 1, 3, 1, 4}[npc];
    int h = Math.min(24, 128 / count);
    for (int k = 1; k <= count; k++) {
      int i = k, n = npc;
      String label =
          switch (n) {
            case 2, 7 ->
                name(Adventure.offer(n, i, v.now))
                    + "   •   "
                    + (v.price + (n == 7 && v.timers[2] <= 0 ? 3 : 0))
                    + " "
                    + name(30);
            case 5 -> quest(i) + (done(i) ? " +" : "");
            case 6 -> i * 10 + " / 50   " + t("page5") + (j.quests.contains(i + 100) ? " +" : "");
            case 12 -> "" + i;
            default -> serviceLabel(n, i);
          };
      btn(
          199,
          296 + (i - 1) * h,
          254,
          h,
          label,
          i == 1,
          j.met.contains(n) && v.zone == Atlas.NPC_ROOM[n - 1]
              ? () -> ask(label, () -> VoidWire.send("service", n, i))
              : null);
    }
    if (npc == 1) {
      btn(199, 323, 254, 22, t("page13"), false, () -> select(13));
      btn(199, 348, 254, 22, t("map"), false, () -> select(2));
      btn(199, 373, 254, 22, t("page14"), false, () -> select(14));
    }
    if (count < 5) btn(199, 398, 254, 21, t("main"), false, () -> select(4));
    panel(473, 96, 322, 342, t("residents") + "  (" + j.met.size() + " / 12)", 0);
    for (int i = 0; i < 12; i++) {
      int x = 488 + i % 4 * 74, y = 135 + i / 4 * 95, n = i + 1;
      boolean known = n != 12 || j.met.contains(12);
      boolean hot =
          hit(
              x,
              y,
              72,
              89,
              known ? t("zone" + Atlas.NPC_ROOM[i]) : "???",
              known ? () -> npc = n : null);
      art(npc == n || hot ? "active" : "tab", x, y, 72, 89);
      if (known) {
        art("npc" + n, x + 7, y + 6, 58, 54);
        mid(t("npc" + n), x + 4, y + 61, 64, 12, j.met.contains(n) ? GREEN : WHITE);
        mid(t("role" + n), x + 5, y + 74, 62, 9, LILAC);
      } else mid("?", x, y + 30, 70, 24, LILAC);
    }
  }

  private void catalogue() {
    panel(5, 96, 789, 342, t("page" + page) + "   " + j.items.size() + " / 50", 4);
    btn(194, 101, 175, 23, (query.isEmpty() ? t("search") : query) + " _", false, () -> query = "");
    btn(374, 101, 122, 23, t("cat" + filter), filter != 0, () -> filter = (filter + 1) % 10);
    btn(501, 101, 110, 23, t("rare" + grade), grade != 0, () -> grade = (grade + 1) % 9);
    bar(630, 106, 108, j.items.size() * 2);
    int pos = 0;
    for (int n = 1; n <= 50; n++) {
      int c = category(n), r = rarity(n), i = n;
      if (filter != 0 && filter != c
          || grade != 0 && r != grade
          || !name(n).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
      int x = 22 + pos % 10 * 76, y = 131 + pos / 10 * 53;
      pos++;
      var over = hit(x, y, 74, 52, name(n) + " • " + t("detail" + n), () -> focus = i);
      art(n == focus || over ? "active" : "tab", x, y, 74, 52);
      art("i" + n, x + 19, y + 2, 36, 36);
      mid(name(n), x + 4, y + 38, 66, 10, j.items.contains(n) ? GREEN : WHITE);
    }
    mid(
        name(focus)
            + "   •   "
            + t("rare" + rarity(focus))
            + "   •   "
            + t("use" + category(focus))
            + "   •   BattlePass   •   "
            + t("value")
            + " "
            + price(focus),
        25,
        404,
        607,
        13,
        GOLD);
    btn(
        648,
        400,
        124,
        23,
        t("npc6"),
        true,
        () -> {
          npc = 6;
          select(9);
        });
  }

  private void rows() {
    panel(5, 96, 789, 342, t("page" + page), Math.min(7, page - 1));
    switch (page) {
      case 3 -> {
        for (int i = 1; i <= 14; i++) {
          int n = i,
              x = 24 + (i - 1) / 7 * 379,
              y = 135 + (i - 1) % 7 * 41,
              id = Atlas.BOSS_ROOM[n - 1];
          if (i == 6 && !j.riddle) {
            mid("???", x, y, 360, 16, LILAC);
            continue;
          }
          art("i" + Atlas.LOOT[n - 1], x, y, 34, 34);
          txt(
              t("boss" + i) + "  •  " + v.hp[i - 1] + " HP  × " + j.victories.getOrDefault(i, 0),
              x + 40,
              y,
              205,
              15,
              j.bosses.contains(i) ? GREEN : WHITE);
          txt(t("zone" + id) + "   •   " + name(Atlas.LOOT[i - 1]), x + 40, y + 17, 205, 12, LILAC);
          long wait = Math.max(0, j.clocks.getOrDefault("boss" + n, 0L) - v.now);
          btn(
              x + 250,
              y,
              117,
              30,
              wait > 0 ? wait + " s" : t("summon"),
              false,
              v.zone == id && wait == 0 ? () -> ask(t("boss" + n), () -> send("boss", n)) : null);
        }
      }
      case 4 -> {
        mid(t("stage" + j.stage()) + "   •   " + t("step" + j.stage()), 27, 136, 573, 17, GOLD);
        btn(
            613,
            130,
            155,
            28,
            t("altar"),
            true,
            v.zone == 13 && j.seals() && !j.altar ? () -> send("altar", 0) : null);
        for (int i = 1; i <= 8; i++) {
          int n = i, y = 165 + (i - 1) * 32;
          txt(quest(i), 36, y, 348, 15, WHITE);
          txt("500 XP  •  15 StarTokens", 395, y, 173, 13, LILAC);
          btn(
              590,
              y - 4,
              178,
              26,
              done(i) ? t("done") : t("npc5") + "  •  " + t("zone2"),
              false,
              done(i)
                  ? null
                  : () -> {
                    npc = 5;
                    select(9);
                  });
        }
      }
      case 6, 12 -> {
        for (int i = 1; i <= 10; i++) {
          int n = i, y = 133 + (i - 1) * 29;
          boolean rank = page == 6, used = rank ? j.quests.contains(200 + i) : j.awards.contains(i);
          txt(t((rank ? "rank" : "achievement") + i), 30, y, 308, 15, WHITE);
          txt(
              rank
                  ? j.reputation
                      + " / "
                      + (100 * (i - 1))
                      + "   •   "
                      + name(i == 10 ? 48 : 30)
                      + " × "
                      + i
                  : "500 XP   •   25 StarTokens   •   +25",
              345,
              y,
              240,
              13,
              LILAC);
          btn(
              603,
              y - 3,
              162,
              25,
              used ? t("done") : t("claim"),
              false,
              !used && (rank ? i <= j.rank() + 1 : j.earned(n))
                  ? () -> send(rank ? "rank" : "award", n)
                  : null);
        }
      }
      case 7 -> {
        for (int i = 1; i <= 7; i++) {
          int n = i;
          btn(
              25,
              134 + (i - 1) * 40,
              235,
              32,
              t("score" + n),
              sort == i,
              () -> {
                sort = n;
                send("ranking", n);
              });
        }
        if (v.scores.isEmpty()) mid(t("empty"), 285, 237, 450, 17, LILAC);
        int i = 0;
        for (var s : v.scores) {
          i++;
          txt("#" + i + "       " + s, 300, 108 + i * 28, 430, 17, i < 4 ? GOLD : WHITE);
        }
      }
      case 8 -> {
        mid(j.rooms.size() + " / 25    •    " + t("riddle"), 26, 138, 507, 15, GOLD);
        for (int i = 1; i <= 4; i++) {
          int n = i;
          btn(535 + i * 45, 132, 39, 26, "" + i, false, () -> send("rune", n));
        }
        for (int i = 1; i <= 25; i++) {
          int n = i, x = 23 + (i - 1) % 5 * 151, y = 170 + (i - 1) / 5 * 50;
          boolean local = v.zone == (i - 1) % 15 + 1;
          btn(
              x,
              y,
              147,
              44,
              j.rooms.contains(i) ? t("hidden" + i) : local ? t("hint" + i % 5) : "???",
              local,
              local ? () -> send("secret", n) : null);
        }
      }
      case 10 -> {
        for (int i = 1; i <= 7; i++) {
          int n = i, y = 140 + (i - 1) * 40;
          long time = v.timers[i - 1];
          txt(t("event" + n), 33, y, 244, 16, WHITE);
          long left = Math.max(0, Math.abs(time) - v.now - (Util.getMillis() - updated) / 1000);
          txt(
              time == 0 ? "—" : t(time > 0 ? "active" : "next") + "   " + left + " s",
              290,
              y,
              230,
              14,
              time > 0 ? GREEN : LILAC);
          btn(
              552,
              y - 3,
              207,
              30,
              t("claim") + "   •   " + name(29 + i),
              false,
              time > 0 ? () -> send("event", n) : null);
        }
      }
      case 11 -> {
        for (int i = 0; i < 4; i++) {
          int n = i;
          btn(
              52,
              147 + i * 62,
              281,
              49,
              t("mode" + i),
              j.difficulty == i,
              () -> send("difficulty", n));
          txt(t("modeHint" + i), 357, 159 + i * 62, 370, 15, WHITE);
        }
      }
      case 13 -> {
        for (int i = 1; i <= 15; i++) {
          int n = i;
          btn(
              24,
              128 + (i - 1) * 19,
              235,
              19,
              j.zones.contains(i) ? t("zone" + i) : "???",
              marker == i,
              j.zones.contains(n) ? () -> marker = n : null);
        }
        if (marker > 0 && j.zones.contains(marker)) {
          art("citadel", 287, 140, 196, 142);
          var r = Atlas.room(marker);
          txt(t("zone" + marker), 504, 149, 250, 18, GOLD);
          txt(
              t("floor") + " " + r.floor() + "   •   " + r.w() + " × " + r.d() + " × " + r.h(),
              504,
              178,
              250,
              15,
              WHITE);
          int y = 201;
          for (int i = 0; i < Atlas.NPC_ROOM.length; i++)
            if (Atlas.NPC_ROOM[i] == marker && j.met.contains(i + 1)) {
              txt(t("npc" + (i + 1)), 504, y, 245, 14, LILAC);
              y += 18;
            }
          mid(t("lore" + marker), 291, 307, 466, 16, WHITE);
          btn(307, 366, 212, 33, t("map"), false, () -> select(2));
          btn(
              535,
              366,
              207,
              33,
              "+10 " + t("page6"),
              true,
              j.quests.contains(300 + marker) ? null : () -> send("lore", marker));
        } else mid(t("pickZone"), 292, 238, 440, 17, GOLD);
      }
      case 14 -> {
        for (int i = 1; i <= 5; i++) {
          int n = i * 10, y = 139 + (i - 1) * 55;
          art("i" + (i == 5 ? 50 : i + 10), 43, y, 42, 42);
          txt(name(i == 5 ? 50 : i + 10), 105, y + 8, 236, 16, WHITE);
          bar(357, y + 12, 170, Math.min(100, j.items.size() * 100 / n));
          btn(
              580,
              y + 4,
              178,
              30,
              j.quests.contains(100 + i) ? t("done") : t("npc6") + "   " + n + " / 50",
              false,
              j.quests.contains(100 + i)
                  ? null
                  : () -> {
                    npc = 6;
                    select(9);
                  });
        }
      }
      case 15 -> {
        btn(
            40,
            153,
            320,
            36,
            t("reduced") + "  " + (j.reduced ? "+" : "–"),
            j.reduced,
            () -> send("settings", 0));
        btn(392, 153, 320, 36, t("refresh"), false, () -> send("open", 0));
        for (int i = 0; i < 6; i++)
          txt(t("help" + i), 48, 215 + i * 31, 699, 16, i == 0 ? GOLD : WHITE);
      }
    }
  }

  public void render(GuiGraphics graphics, int x, int y, float dt) {
    g = graphics;
    hits.clear();
    hint = "";
    scale = Math.min(width / 800f, height / 450f);
    ox = (width - 800 * scale) / 2;
    oy = (height - 450 * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    g.fill(0, 0, width, height, 0xed08040e);
    var pose = g.pose();
    pose.pushPose();
    pose.translate(
        ox, oy + (j.reduced ? 0 : Math.max(0, 140 - (Util.getMillis() - opened)) * .06), 0);
    pose.scale(scale, scale, 1);
    g.fill(0, 0, 800, 450, 0xff0a0613);
    art("header", 0, 0, 800, 59);
    hit(723, 24, 32, 31, t("page15"), () -> select(15));
    hit(759, 24, 33, 31, t("close"), this::onClose);
    btn(6, 61, 30, 29, "<", false, () -> bank = 8 - bank);
    for (int i = 0; i < 8; i++) {
      int n = bank + i + 1, px = 40 + i * 90;
      if (n > 15) break;
      boolean over = hit(px, 61, 88, 30, t("page" + n), () -> select(n));
      art(n == page || over ? "active" : "tab", px, 61, 88, 30);
      art("icon" + i, px + 6, 66, 19, 19);
      mid(t("page" + n), px + 26, 69, 55, 12, WHITE);
    }
    btn(764, 61, 30, 29, ">", false, () -> bank = 8 - bank);
    switch (page) {
      case 1 -> overview();
      case 2 -> map();
      case 9 -> people();
      case 5 -> catalogue();
      default -> rows();
    }
    if (pending != null) {
      hits.clear();
      hint = "";
      g.fill(0, 0, 800, 450, 0xb0000011);
      panel(212, 154, 376, 138, t("confirm"), 5);
      mid(confirm, 231, 200, 338, 16, WHITE);
      btn(
          235,
          240,
          155,
          29,
          t("confirm"),
          true,
          () -> {
            var r = pending;
            pending = null;
            r.run();
          });
      btn(410, 240, 155, 29, t("cancel"), false, () -> pending = null);
    }
    if (!notice.isEmpty() && Util.getMillis() - updated < 3500) {
      art("tab", 157, 419, 486, 26);
      mid(t(notice), 168, 425, 464, 13, GOLD);
    } else if (!hint.isBlank() && hint.length() > 10) {
      int w = Math.min(480, hint.length() * 7 + 16),
          a = Math.max(2, Math.min(mx, 798 - w)),
          b = my > 402 ? my - 26 : my + 13;
      g.fill(a, b, a + w, b + 21, 0xf322102f);
      mid(hint, a + 4, b + 4, w - 8, 13, WHITE);
    }
    pose.popPose();
  }

  public boolean mouseClicked(double x, double y, int button) {
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    for (int i = hits.size() - 1; i >= 0; i--) {
      var h = hits.get(i);
      if (hover(h.x, h.y, h.w, h.h)) {
        minecraft
            .getSoundManager()
            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.15f));
        h.fn.run();
        hits.clear();
        return true;
      }
    }
    return false;
  }

  public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
    if (page != 2 || pending != null) return false;
    panX = Math.min(320, Math.max(-320, panX + (int) (dx / scale)));
    panY = Math.min(320, Math.max(-320, panY + (int) (dy / scale)));
    return true;
  }

  public boolean mouseScrolled(double x, double y, double d) {
    if (pending == null) {
      if (page == 2) zoom = Math.max(1, Math.min(3, zoom + (d > 0 ? 1 : -1)));
      else select(1 + Math.floorMod(page - 1 + (d > 0 ? -1 : 1), 15));
    }
    return true;
  }

  public boolean charTyped(char c, int mods) {
    if (page == 5 && query.length() < 32 && !Character.isISOControl(c)) {
      query += c;
      return true;
    }
    return false;
  }

  public boolean keyPressed(int k, int scan, int mods) {
    if (k == 256 && pending != null) {
      pending = null;
      return true;
    }
    if (k == 259 && !query.isEmpty()) {
      query = query.substring(0, query.length() - 1);
      return true;
    }
    return super.keyPressed(k, scan, mods);
  }
}
