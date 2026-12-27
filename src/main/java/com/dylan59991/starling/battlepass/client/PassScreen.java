package com.dylan59991.starling.battlepass.client;

import static com.dylan59991.starling.battlepass.core.Rules.*;

import com.dylan59991.starling.battlepass.Packets;
import com.dylan59991.starling.battlepass.core.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class PassScreen extends Screen {
  private static final int GOLD = 0xffefbf68,
      WHITE = 0xfffff1dd,
      PURPLE = 0xffe393ff,
      DARK = 0xff15111f,
      GREEN = 0xff93ef86;
  private static final String[] SHIELD = {"silver", "crown", "legend", "token"};
  private static final String[] SLOT = {"slot", "paid", "rare", "rare"};
  private static final int[] TRACK_COLOR = {0xffe6e5f7, GOLD, PURPLE, 0xff54e7dd};
  private static final String[] STAT_ICONS = {"swords", "gift", "star", "chart"};
  private int canvasHeight = 338;

  private record Hit(int x, int y, int w, int h, Runnable fn) {
    boolean contains(double a, double b) {
      return a >= x && a < x + w && b >= y && b < y + h;
    }
  }

  private final List<Hit> hits = new ArrayList<>();
  private View v;
  private View.Cell detail;
  private int lotFilter;
  private long collectedAt;
  private ResourceLocation seasonTexture;
  private GuiGraphics g;
  private int collectionPage;
  private int mx, my, scroll, limit, filter = -1, panX, panY;
  private float scale, ox, oy, zoom = 1, progress;
  private String menu = "rewards",
      query = "",
      editing = "",
      hint = "",
      prompt = "",
      notice = "",
      pending = "";
  private boolean focus, dropdown;
  private long opened = System.currentTimeMillis(), closing, lastSync, noticeUntil;
  private List<String> options = List.of();

  private PassScreen(View view) {
    super(Component.literal("Starling BattlePass"));
    update(view);
  }

  public static void show(View view) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.screen instanceof PassScreen current) current.update(view);
    else if (mc.player != null) mc.setScreen(new PassScreen(view));
  }

  private void update(View view) {
    if (detail != null) {
      var next =
          view.cells.stream()
              .filter(c -> c.level() == detail.level() && c.track().equals(detail.track()))
              .findFirst()
              .orElse(null);
      if (next != null && next.mask() != detail.mask()) collectedAt = System.currentTimeMillis();
      detail = next;
    }
    v = view;
    seasonTexture = ResourceLocation.tryParse(view.texture);
    lastSync = System.currentTimeMillis();
    if (view.adminOpen) select("admin");
    if (!view.message.isEmpty()) notifyPlayer(view.message);
    if (!v.admin && Set.of("admin", "config", "players", "commands").contains(menu))
      select("rewards");
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  static String tr(String s) {
    return Component.translatable("bp." + s).getString();
  }

  private void select(String s) {
    menu = s;
    scroll = 0;
    limit = 0;
    query = "";
    editing = "";
    focus = false;
    dropdown = false;
    notice = "";
  }

  private void send(String command) {
    String[] parts = command.split(" ", 2);
    Packets.request(
        parts[0] + " " + v.season + " " + v.page + (parts.length == 2 ? " " + parts[1] : ""));
  }

  private void page(int delta) {
    Packets.request("open " + v.season + " " + Math.max(0, Math.min(v.cap - 1, v.page + delta)));
  }

  private void notifyPlayer(String message) {
    notice = message;
    noticeUntil = System.currentTimeMillis() + 4500;
  }

  private void ask(String msg, String action) {
    prompt = msg;
    pending = action;
    options = List.of();
  }

  private void label(String text, int x, int y, int max, int color) {
    if (text.isEmpty()) return;
    if (text.chars().anyMatch(c -> "✓↻−▪".indexOf(c) >= 0)) {
      g.drawString(font, font.plainSubstrByWidth(text, max), x, y, color);
    } else title(text, x, y - 1, max, 10, color);
  }

  private void panel(int x, int y, int w, int h, int border, int fill) {
    g.fill(x + 2, y, x + w - 2, y + h, border);
    g.fill(x, y + 2, x + w, y + h - 2, border);
    g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    g.fill(x + 3, y + 2, x + w - 3, y + 3, 0x24ffffff);
    for (int i : new int[] {x + 1, x + w - 3})
      for (int j : new int[] {y + 1, y + h - 3}) g.fill(i, j, i + 2, j + 2, border);
  }

  private boolean button(int x, int y, int w, int h, String text, int color, Runnable fn) {
    var hit = new Hit(x, y, w, h, fn);
    boolean over = hit.contains(mx, my);
    if (fn != null) hits.add(hit);
    int glow =
        over && fn != null ? (int) (22 + 10 * Math.sin(System.currentTimeMillis() / 140.0)) : 0;
    art(
        fn == null ? "card" : color == GOLD ? "gold" : color == PURPLE ? "violet" : "action",
        x,
        y,
        w,
        h);
    if (glow > 0) g.fill(x + 2, y + 2, x + w - 2, y + h - 2, (glow << 24) | 0xffffff);
    if (text.equals("✓")) art("check", x + w / 2 - 6, y + h / 2 - 6, 12, 12);
    else
      center(
          text.replace('−', '-'),
          x + 5,
          y + (h - 10) / 2,
          w - 10,
          10,
          fn == null ? 0xffc5bacc : WHITE);
    return over;
  }

  private void item(String id, int x, int y) {
    var key = ResourceLocation.tryParse(id);
    if (key == null) return;
    var it = ForgeRegistries.ITEMS.getValue(key);
    if (it == null) return;
    var stack = new ItemStack(it);
    g.renderItem(stack, x, y);
    if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hint = stack.getHoverName().getString();
  }

  private void art(String name, int x, int y, int w, int h) {
    PassArt.sprite(g, name, x, y, w, h);
  }

  private void title(String value, int x, int y, int w, int size, int color) {
    PassArt.text(g, font, value, x, y, w, size, color, false);
  }

  private void center(String value, int x, int y, int w, int size, int color) {
    PassArt.text(g, font, value, x, y, w, size, color, true);
  }

  private boolean region(int x, int y, int w, int h, String tip, Runnable action) {
    Hit hit = new Hit(x, y, w, h, action);
    if (action != null) hits.add(hit);
    boolean over = hit.contains(mx, my);
    if (over) {
      if (!tip.isEmpty()) hint = tip;
      if (action != null) g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0x24ffdc97);
    }
    return over;
  }

  private void iconButton(String icon, int x, int y, int size, String tip, Runnable action) {
    art("badge", x, y, size, size);
    art(icon, x + 3, y + 3, size - 6, size - 6);
    region(x, y, size, size, tip, action);
    if (action == null) g.fill(x, y, x + size, y + size, 0x85080010);
  }

  private String days() {
    return Math.max(0, (v.end - v.now + 86399) / 86400) + " " + tr("days");
  }

  private String seasonLabel() {
    return v.seasons.indexOf(v.season) == 0 ? tr("season") : v.season;
  }

  private void navigation(String key, String icon, int y, boolean admin) {
    int w = admin ? 103 : 96;
    boolean active = menu.equals(key);
    art(active ? (admin ? "selected_admin" : "selected") : "tab", 5, y, w, 23);
    art(icon, 11, y + 3, 17, 17);
    title(
        tr(admin && key.equals("admin") ? "general" : key),
        34,
        y + 5,
        w - 34,
        11,
        active ? 0xffffedb0 : WHITE);
    region(5, y, w, 23, "", () -> select(key));
  }

  private void drawHeader() {
    g.fill(0, 0, 600, canvasHeight, 0xff0e0a13);
    if (menu.equals("catalog")) {
      catalog();
      return;
    }
    if (menu.equals("admin")) {
      admin();
      return;
    }
    PassArt.image(g, seasonTexture, 0, 0, 600, 99);
    g.fillGradient(0, 53, 600, 101, 0x000e0a13, 0xff0e0a13);
    art("black", 5, 20, 220, 61);
    title(seasonLabel() + "  >", 39, 31, 134, 10, GOLD);
    title(v.name, 37, 41, 143, 15, 0xffffda8b);
    art("hourglass", 39, 57, 10, 10);
    title(v.active ? tr("timeLeft") + " " + days() : tr("closed"), 52, 57, 120, 9, WHITE);
    region(8, 24, 164, 50, tr("events"), () -> select("events"));
    art("crest", 209, -2, 195, 62);
    art("bar", 204, 65, 215, 18);
    progress += ((v.goal == 0 ? 1f : (float) v.xp / v.goal) - progress) * .15f;
    int filled = Math.round(194 * Math.min(1, progress));
    if (filled > 0) art("progress", 220, 69, filled, 10);
    center(v.goal == 0 ? "MAX" : v.xp + " / " + v.goal + " XP", 220, 69, 194, 9, WHITE);
    if (v.bonus > 0 || !v.boosts.isEmpty())
      center("+" + v.bonus + "%  " + String.join("  ", v.boosts), 220, 82, 196, 8, PURPLE);
    art("level", 173, 50, 50, 46);
    center(tr("level"), 184, 62, 28, 7, WHITE);
    center("" + v.level, 183, 69, 30, 14, 0xffffdb87);
    region(177, 53, 43, 40, tr("level") + " " + v.level, () -> page(v.level - 3 - v.page));
    art("badge", 420, 64, 19, 18);
    center("+", 420, 65, 19, 16, GOLD);
    region(420, 64, 19, 18, tr("missions"), () -> select("missions"));
    art("bar", 471, 61, 95, 22);
    art("token", 477, 64, 16, 16);
    title("StarTokens : " + v.tokens, 495, 67, 65, 9, WHITE);
    region(471, 61, 95, 22, tr("shop"), () -> select("shop"));
    art("badge", 571, 62, 18, 19);
    center("×", 571, 64, 18, 14, GOLD);
    region(571, 62, 18, 19, tr("close"), this::onClose);
    art("sidebar", 0, 76, 106, 261);
    navigation("rewards", "gift", 84, false);
    navigation("missions", "scroll", 109, false);
    navigation("sets", "swords", 134, false);
    navigation("shop", "cart", 159, false);
    navigation("prestige", "crown_icon", 184, false);
    navigation("ranking", "trophy", 209, false);
    navigation("archive", "book", 234, false);
    navigation("catalog", "bag", 259, false);
    iconButton("tree", 8, 288, 19, tr("tree"), () -> select("tree"));
    iconButton("calendar", 31, 288, 19, tr("events"), () -> select("events"));
    iconButton("arrows", 54, 288, 19, tr("reload"), () -> send("open"));
    if (v.admin) iconButton("gear", 77, 288, 19, tr("admin"), () -> select("admin"));
    button(8, 311, 88, 18, tr("mail") + "  " + v.mail, PURPLE, () -> send("mail"));
    if (!menu.equals("rewards")) art("frame", 107, 86, 491, 249);
  }

  private void rewards() {
    button(112, 98, 59, 17, tr("collect"), GOLD, v.active ? () -> send("all") : null);
    if (mx >= 112 && mx < 171 && my >= 98 && my < 115) hint = tr("all");
    iconButton("left", 175, 97, 20, tr("previous"), v.page > 0 ? () -> page(-6) : null);
    iconButton("right", 567, 97, 20, tr("next"), v.page + 6 < v.cap ? () -> page(6) : null);
    g.fill(201, 106, 562, 109, 0xff70462c);
    g.fill(201, 106, 562, 107, GOLD);
    int row = v.owned.contains("SECRET") ? 30 : 40;
    for (int col = 0; col < 6 && v.page + col < v.cap; col++) {
      int level = v.page + col + 1, x = 230 + 61 * col;
      boolean current = level == v.level;
      art(current ? "bright" : "badge", x - 14, 99, 28, 16);
      center("" + level, x - 12, 101, 24, 11, current ? 0xffffdf91 : WHITE);
    }
    for (var c : v.cells) {
      int col = c.level() - 1 - v.page, index = Track.valueOf(c.track()).ordinal();
      int x = 202 + 61 * col, y = 118 + row * index;
      int tint = TRACK_COLOR[index];
      if (col == 0) {
        g.fillGradient(112, y, 564, y + row - 1, 0x29000000 | (tint & 0xffffff), 0xff100c14);
        g.fill(112, y, 564, y + 1, 0x55000000 | (tint & 0xffffff));
        g.fill(199, y, 200, y + row, 0xff100a13);
        int size = row - 7;
        art(SHIELD[index], 130 - size / 2, y + 3, size, size);
        title(tr("pass"), 146, y + row / 2 - 12, 51, 10, WHITE);
        title(tr(c.track()), 146, y + row / 2 - 1, 51, 10, tint);
      }
      boolean current = c.level() == v.level;
      boolean ready =
          v.active && v.owned.contains(c.track()) && v.level >= c.level() && !c.claimed();
      if (current) {
        g.fill(x + 1, y, x + 56, y + row, 0x5ae58923);
        g.fill(x + 1, y, x + 2, y + row, 0xffffd66b);
        g.fill(x + 55, y, x + 56, y + row, 0xffffd66b);
      }
      art(current ? "focus" : SLOT[index], x + 6, y + 3, 45, row - 6);
      var first = c.prizes().get(0);
      int size = row - 14;
      prizeIcon(first, x + 28 - size / 2, y + 6, size);
      g.pose().pushPose();
      g.pose().translate(0, 0, 160);
      title("" + c.prizes().size(), x + 9, y + 5, 9, 9, GOLD);
      title("×" + first.amount(), x + 30, y + row - 15, 13, 8, WHITE);
      if (c.claimed()) art("check", x + 39, y + row - 16, 13, 13);
      else if (!ready) art("lock", x + 40, y + 3, 10, 10);
      g.fill(x + 14, y + row - 5, x + 40, y + row - 4, 0xff000000 | v.colors[rarity(first)]);
      if (region(
          x + 3,
          y + 1,
          51,
          row - 2,
          "",
          () -> {
            detail = c;
            lotFilter = 0;
          }))
        hint = c.prizes().stream().map(this::describe).reduce((a, b) -> a + " • " + b).orElse("");
      g.pose().popPose();
    }
    promo(108, "PREMIUM", v.premium, false);
    promo(347, "LEGENDARY", v.legendary, true);
  }

  private void prizeIcon(Prize prize, int x, int y, int size) {
    if (prize.kind().equals("item")) {
      String id = prize.value();
      if (id.startsWith("starling:") && ITEMS.contains(id.substring(9))) {
        art("catalog/" + id.substring(9), x, y, size, size);
      } else {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16f, size / 16f, 1);
        item(id, 0, 0);
        g.pose().popPose();
      }
    } else
      art(
          switch (prize.kind()) {
            case "key" -> "key";
            case "tokens" -> "token";
            case "boost" -> "bottle";
            case "xp" -> "star";
            default -> "gift";
          },
          x,
          y,
          size,
          size);
  }

  private void lot() {
    hits.clear();
    var c = detail;
    boolean ready = v.active && v.owned.contains(c.track()) && v.level >= c.level() && !c.claimed();
    g.pose().pushPose();
    g.pose().translate(0, 0, 210);
    g.fill(0, 0, 600, 338, 0xbd080313);
    int footer = 82 + 34 * ((c.prizes().size() + 1) / 2) + 8;
    panel(80, 40, 440, footer, GOLD, DARK);
    title(
        tr(c.track())
            + "  •  "
            + c.level()
            + "     "
            + Integer.bitCount(c.mask() & ((1 << c.prizes().size()) - 1))
            + " / "
            + c.prizes().size(),
        98,
        51,
        170,
        14,
        GOLD);
    button(277, 49, 172, 20, tr("lot" + lotFilter), PURPLE, () -> lotFilter = (lotFilter + 1) % 3);
    button(463, 49, 40, 20, "X", GOLD, () -> detail = null);
    int pos = 0;
    for (int i = 0; i < c.prizes().size(); i++) {
      int index = i;
      var p = c.prizes().get(i);
      boolean used = (c.mask() & (1 << i)) != 0;
      if (lotFilter == 1 && !VOID_ITEMS.contains(p.value().replace("starling:", ""))
          || lotFilter == 2 && used) continue;
      int x = 95 + pos % 2 * 207, y = 78 + pos / 2 * 34;
      pos++;
      int color = 0xff000000 | v.colors[rarity(p)];
      panel(x, y, 202, 31, color, used ? 0xff15271d : DARK);
      if (p.kind().equals("item") && VOID_ITEMS.contains(p.value().replace("starling:", "")))
        PassArt.image(
            g,
            ResourceLocation.tryParse(
                "starling:textures/gui/void/i"
                    + (VOID_ITEMS.indexOf(p.value().substring(9)) + 1)
                    + ".png"),
            x + 4,
            y + 3,
            24,
            24);
      else prizeIcon(p, x + 4, y + 3, 24);
      title(describe(p), x + 32, y + 9, 138, 10, WHITE);
      if (used) art("check", x + 176, y + 6, 18, 18);
      else if (!ready) art("lock", x + 176, y + 6, 17, 17);
      else
        button(
            x + 171,
            y + 4,
            27,
            23,
            "+",
            GOLD,
            () -> {
              String cmd = "part " + c.track() + " " + c.level() + " " + index + " ";
              if (p.kind().equals("choice")) {
                ask(tr("choose"), cmd);
                options = Arrays.asList(p.value().split(","));
              } else send(cmd + "0");
            });
    }
    if (ready) button(260, footer, 240, 26, tr("lotAll"), GOLD, () -> claim(c));
    long elapsed = System.currentTimeMillis() - collectedAt;
    if (elapsed < 900) art("check", 105, footer + 2 - (int) (elapsed / 60), 22, 22);
    else if (System.currentTimeMillis() < noticeUntil)
      title(notice, 99, footer + 6, 155, 10, WHITE);
    g.pose().popPose();
  }

  private void claim(View.Cell c) {
    String cmd = "claim " + c.track() + " " + c.level() + " ";
    var choice =
        c.prizes().stream()
            .filter(
                p -> p.kind().equals("choice") && (c.mask() & (1 << c.prizes().indexOf(p))) == 0)
            .findFirst();
    if (choice.isPresent()) {
      ask(tr("choose"), cmd);
      options = Arrays.asList(choice.get().value().split(","));
    } else send(cmd + "0");
  }

  private void promo(int x, String pass, int price, boolean legendary) {
    boolean owned = v.owned.contains(pass);
    int tint = legendary ? PURPLE : GOLD;
    art(legendary ? "dragon" : "knight", x, 243, 243, 90);
    g.fillGradient(x + 94, 248, x + 236, 327, 0xab120a19, 0xc80c0810);
    String name = tr("pass") + " " + tr(pass);
    title(name, x + 101, 248, 129, 13, tint);
    String[] benefits = {
      legendary ? tr(v.includes ? "withPremium" : "separate") : tr("additional"),
      tr("retro"),
      tr("levelsTo") + " " + v.cap,
      price + " StarTokens"
    };
    for (int i = 0; i < benefits.length; i++) {
      art("check", x + 101, 264 + 10 * i, 8, 8);
      title(benefits[i], x + 112, 262 + 10 * i, 119, 9, WHITE);
    }
    art(legendary ? "violet" : "gold", x + 95, 301, 141, 30);
    center(owned ? tr("owned") : tr("get") + " " + name, x + 106, 310, 119, 10, WHITE);
    region(
        x + 96,
        304,
        139,
        23,
        name + " • " + price + " ST",
        owned || !v.active
            ? null
            : () -> ask(name + "   " + price + " ST ?", "buy " + pass + " " + price));
  }

  private void catalog() {
    PassArt.image(g, seasonTexture, 0, 0, 600, 76);
    art("crest", 216, -4, 168, 53);
    art("black", 142, 39, 316, 32);
    center(ITEMS.size() + " " + tr("exclusive"), 160, 46, 280, 15, 0xffffda85);
    iconButton("left", 12, 12, 22, tr("rewards"), () -> select("rewards"));
    iconButton("swords", 566, 12, 22, tr("sets"), () -> select("sets"));
    int row = (canvasHeight - 73) / 5;
    for (int i = 0; i < ITEMS.size(); i++) {
      String id = ITEMS.get(i);
      int x = 9 + 58 * (i % 10), y = 70 + row * (i / 10);
      int size = Math.min(36, row - 26);
      art("tile", x, y, 56, row - 1);
      art("catalog/" + id, x + 28 - size / 2, y + 2, size, size);
      String name = display("starling:" + id);
      center((i < 9 ? "0" : "") + (i + 1), x + 2, y + row - 26, 52, 7, GOLD);
      int split = name.indexOf(' ', name.length() / 2 - 2);
      if (split < 0) split = name.lastIndexOf(' ');
      if (split > 0 && name.length() > 13) {
        center(name.substring(0, split), x + 3, y + row - 19, 50, 8, WHITE);
        center(name.substring(split + 1), x + 3, y + row - 11, 50, 8, WHITE);
      } else center(name, x + 3, y + row - 15, 50, 8, WHITE);
      if (v.found.contains(id)) art("check", x + 44, y + 2, 9, 9);
      if (region(
          x,
          y,
          56,
          row - 1,
          "",
          () -> {
            select("sets");
            collectionPage = ITEMS.indexOf(id) / 10;
            scroll = Math.max(0, SETS.size() - 6);
          }))
        hint =
            name
                + " • "
                + tr("rarity" + v.rarities[i])
                + " • "
                + tr(v.found.contains(id) ? "found" : "missing");
    }
  }

  private void section(int x, int y, int w, int h, String icon, String heading) {
    art("frame", x, y, w, h);
    art(icon, x + 8, y + 3, 12, 12);
    title(tr(heading), x + 23, y + 2, w - 36, 11, 0xffffd47b);
    g.fill(x + 6, y + 16, x + w - 6, y + 17, 0x776b4730);
  }

  private void admin() {
    art("king", 0, 0, 600, 71);
    art("crest", 214, -6, 172, 54);
    art("red", 187, 36, 226, 32);
    art("gear", 222, 45, 13, 13);
    title(tr("panel"), 239, 45, 151, 12, WHITE);
    art("sidebar", 0, 70, 114, 266);
    navigation("admin", "crown_icon", 83, true);
    navigation("events", "calendar", 109, true);
    navigation("missions", "scroll", 135, true);
    navigation("rewards", "gift", 161, true);
    navigation("players", "users", 187, true);
    navigation("commands", "quill", 213, true);
    navigation("catalog", "bag", 239, true);
    navigation("config", "gear", 265, true);
    button(10, 302, 94, 21, tr("return"), GOLD, () -> select("rewards"));

    section(118, 71, 473, 51, "chart", "overview");
    String[] captions = {"registered", "missionsDone", "season", "remaining"};
    String[] icons = {"users", "chart", "star", "hourglass"};
    String[] values = {
      "" + v.participants, "" + v.completed, v.name, v.active ? days() : tr("closed")
    };
    for (int i = 0; i < 4; i++) {
      int x = 126 + i * 115;
      art("card", x, 88, 111, 28);
      art(icons[i], x + 6, 94, 17, 17);
      title(tr(captions[i]), x + 27, 90, 81, 8, WHITE);
      title(values[i], x + 27, 99, 81, 12, i == 2 ? GOLD : WHITE);
    }
    section(118, 126, 230, 78, "gear", "quick");
    String[] actions = {"xp", "level", "pass", "tokens"};
    for (int i = 0; i < actions.length; i++) {
      String action = actions[i];
      int x = 127 + i % 2 * 108, y = 146 + i / 2 * 25;
      art("action", x, y, 104, 21);
      art(
          switch (i) {
            case 0 -> "star";
            case 1 -> "chart";
            case 2 -> "crown_icon";
            default -> "token";
          },
          x + 6,
          y + 4,
          13,
          13);
      center(tr("grant_" + action), x + 21, y + 5, 77, 9, WHITE);
      region(x, y, 104, 21, tr("syntax"), () -> openGrant(action));
    }
    section(352, 126, 239, 78, "calendar", "manage");
    // Focus the thumbnail on the dragon on the right of the panoramic season art.
    g.blit(seasonTexture, 360, 148, 65, 47, 1050, 0, 354, 256, 1536, 256);
    title(seasonLabel(), 429, 150, 71, 10, WHITE);
    title(v.name, 429, 163, 70, 9, GOLD);
    panel(429, 178, 65, 13, v.active ? GREEN : GOLD, 0xff142317);
    center(tr(v.active ? "active" : "closed"), 430, 180, 63, 8, v.active ? GREEN : GOLD);
    boolean paused = Boolean.parseBoolean(v.settings.get("paused"));
    button(507, 145, 76, 15, tr("edit"), WHITE, () -> select("config"));
    button(
        507,
        162,
        76,
        15,
        tr("copy"),
        WHITE,
        () -> {
          select("events");
          focus = true;
        });
    button(
        507,
        179,
        76,
        15,
        tr(paused ? "resume" : "pause"),
        WHITE,
        () -> ask(tr(paused ? "resume" : "pause") + " • " + v.name, "config paused " + !paused));

    section(118, 207, 230, 97, "crown_icon", "players");
    art("card", 126, 225, 214, 16);
    title(
        (query.isEmpty() && !focus ? tr("findPlayer") : query) + (focus ? "_" : ""),
        132,
        228,
        199,
        9,
        WHITE);
    region(126, 225, 214, 16, "", () -> focus = true);
    int index = 0;
    for (String player : v.players) {
      if (!match(player)) continue;
      int y = 243 + (index++ - scroll) * 18;
      if (y < 243 || y > 280) continue;
      String[] parts = player.split(" +", 2);
      art("card", 126, y, 214, 17);
      art("users", 130, y + 2, 13, 13);
      title(parts[0], 148, y + 3, 104, 9, WHITE);
      if (parts.length == 2) center(parts[1], 254, y + 3, 77, 9, GOLD);
      region(
          126,
          y,
          214,
          17,
          tr("commands"),
          () -> {
            openGrant("");
            query = parts[0] + " ";
          });
    }
    limit = Math.max(0, index - 3);
    section(352, 207, 239, 97, "chart", "stats");
    String[] stats = {"missionsDone", "records", "earned", "levels"};
    long[] totals = {v.completed, v.distributed, v.totalXp, v.cap};
    for (int i = 0; i < stats.length; i++) {
      int y = 226 + 18 * i;
      art(STAT_ICONS[i], 362, y + 1, 13, 13);
      title(tr(stats[i]), 379, y + 3, 133, 9, WHITE);
      center("" + totals[i], 514, y + 2, 67, 10, GOLD);
      if (i != 3) g.fill(361, y + 16, 582, y + 17, 0x77524142);
    }
    art("bar", 119, 308, 329, 22);
    art(v.active ? "check" : "hourglass", 128, 312, 13, 13);
    title(tr(v.active ? "active" : "closed") + "  •  " + v.name, 146, 314, 285, 10, WHITE);
    art("red", 451, 306, 141, 27);
    center(tr("reloadPass"), 456, 314, 131, 9, WHITE);
    region(451, 307, 140, 26, "", () -> ask(tr("reload"), "reload"));
  }

  private void openGrant(String action) {
    String player = query.trim();
    select("commands");
    editing = action;
    if (v.players.stream().anyMatch(p -> p.startsWith(player + " "))) query = player + " ";
    focus = true;
  }

  private int rarity(Prize p) {
    int voidId = VOID_ITEMS.indexOf(p.value().replace("starling:", "")) + 1;
    if (voidId > 0) return com.dylan59991.starling.citadel.Citadel.rarity(voidId) - 1;
    int i = ITEMS.indexOf(p.value().replace("starling:", ""));
    return i < 0 ? 0 : v.rarities[i];
  }

  private String describe(Prize p) {
    return p.amount()
        + " × "
        + (p.kind().equals("item")
            ? tr("rarity" + rarity(p)) + " " + display(p.value())
            : switch (p.kind()) {
              case "tokens" -> "StarTokens";
              case "xp" -> "XP";
              case "choice" -> tr("choose");
              case "boost" -> "s • +" + p.value() + "% XP";
              default -> p.kind() + " " + p.value();
            });
  }

  private String display(String value) {
    var item = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(value));
    return item == null ? value : new ItemStack(item).getHoverName().getString();
  }

  private void purchase(int x, int y, String pass, int price, int color) {
    String text = tr(pass) + "   " + price + " ST";
    boolean owned = v.owned.contains(pass);
    button(
        x,
        y,
        232,
        29,
        owned ? tr(pass) + " ✓" : text,
        color,
        owned || !v.active ? null : () -> ask(text + " ?", "buy " + pass + " " + price));
  }

  private void field() {
    button(
        117,
        90,
        286,
        19,
        (query.isEmpty() && !focus ? tr("search") : query) + (focus ? "_" : ""),
        focus ? GOLD : WHITE,
        () -> focus = true);
  }

  private boolean match(String s) {
    return s.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
  }

  private void missions() {
    field();
    button(
        409,
        90,
        176,
        19,
        filter < 0 ? tr("filter") : tr("period" + filter),
        GOLD,
        () -> dropdown = !dropdown);
    int i = 0;
    for (var s : v.slots) {
      var task = s.task();
      if (task == null || filter >= 0 && filter != s.period) continue;
      var goal = task.goals().get(Math.min(s.step, task.goals().size() - 1));
      String target = goal.target().replace('_', ' ');
      var location = ResourceLocation.tryParse("minecraft:" + goal.target());
      if (ForgeRegistries.ITEMS.containsKey(location)) target = display(location.toString());
      else if (ForgeRegistries.ENTITY_TYPES.containsKey(location))
        target = ForgeRegistries.ENTITY_TYPES.getValue(location).getDescription().getString();
      if (goal.action().equals("citadel")) target = tr("void." + goal.target());
      String text =
          tr(goal.action())
              + "  "
              + target
              + "   "
              + (s.done() ? "✓" : s.count + "/" + goal.count());
      if (!match(text + " " + s.id)) continue;
      int y = 114 + (i++ - scroll) * 32;
      if (y < 114 || y > 277) continue;
      panel(117, y, 468, 29, 0xff000000 | v.colors[task.rank()], DARK);
      String icon =
          switch (goal.action()) {
            case "fish" -> "fishing_rod";
            case "drink" -> "potion";
            case "kill", "raid" -> "iron_sword";
            case "visit" -> "compass";
            case "trade" -> "emerald";
            case "harvest" -> "iron_hoe";
            default -> ForgeRegistries.ITEMS.containsKey(location) ? goal.target() : "book";
          };
      item("minecraft:" + icon, 122, y + 5);
      label(text, 144, y + 5, 215, s.done() ? GREEN : WHITE);
      label(
          tr("period" + s.period)
              + " • "
              + task.category()
              + " • "
              + (s.reset - v.now) / 3600
              + " h",
          144,
          y + 16,
          240,
          GOLD);
      label("+" + goal.xp() * s.multiplier() + " XP", 374, y + 8, 80, PURPLE);
      for (int t = 0; t < task.goals().size(); t++)
        label(t < s.step ? "✓" : t == s.step ? ">" : "×", 460 + 12 * t, y + 8, 10, WHITE);
      if (v.admin)
        button(500, y + 4, 78, 20, tr("disable"), WHITE, () -> ask(s.id, "disable " + s.id));
      if (my >= y && my < y + 29) hint = task.id();
    }
    limit = Math.max(0, i - 6);
    if (dropdown)
      for (int j = -1; j < 3; j++) {
        int f = j;
        button(
            409,
            110 + (j + 1) * 20,
            176,
            20,
            j < 0 ? tr("filter") : tr("period" + j),
            GOLD,
            () -> {
              filter = f;
              dropdown = false;
              scroll = 0;
            });
      }
  }

  private void sets() {
    int i = 0;
    for (var entry : SETS.entrySet()) {
      String key = entry.getKey();
      var ids = entry.getValue();
      int y = 90 + 36 * (i++ - scroll);
      if (y < 90 || y > 275) continue;
      int pct = 100 * (int) ids.stream().filter(v.found::contains).count() / ids.size();
      label(tr(key) + "  " + pct + "%", 119, y + 4, 112, GOLD);
      if (ids.size() > 10)
        button(
            118,
            y + 13,
            94,
            11,
            "<  " + (collectionPage + 1) + " / 5  >",
            WHITE,
            () -> collectionPage = (collectionPage + 1) % 5);
      for (int k = 0; k < ids.size(); k++) {
        String id = ids.get(ids.size() > 10 ? (k + collectionPage * 10) % ids.size() : k);
        int x = 235 + 21 * (k % 10);
        if (k >= 10) break;
        item("starling:" + id, x, y + 3);
        if (!v.found.contains(id)) {
          g.pose().pushPose();
          g.pose().translate(0, 0, 160);
          g.fill(x, y + 3, x + 16, y + 19, 0xad100e19);
          g.pose().popPose();
        }
      }
      for (int mark : new int[] {50, 100})
        button(
            mark == 50 ? 453 : 519,
            y,
            61,
            21,
            v.history.contains("set:" + key + mark) ? "✓" : mark + "%",
            GOLD,
            pct >= mark && !v.history.contains("set:" + key + mark)
                ? () -> send("set " + key + " " + mark)
                : null);
      g.fill(119, y + 25, 119 + 4 * pct, y + 27, PURPLE);
    }
    limit = i - 6;
  }

  private void tree() {
    label(tr("points") + " " + v.points, 118, 92, 155, GOLD);
    button(475, 88, 49, 18, "−", WHITE, () -> zoom = Math.max(.6f, zoom - .2f));
    button(531, 88, 49, 18, "+", WHITE, () -> zoom = Math.min(2, zoom + .2f));
    for (var n : v.nodes) {
      int x = 120 + panX + Math.round(66 * n.x() * zoom),
          y = 113 + panY + Math.round(63 * n.y() * zoom);
      if (x < 112 || x > 530 || y < 110 || y > 281) continue;
      for (String pre : n.needs())
        for (var other : v.nodes)
          if (other.id().equals(pre)) {
            int ax = 120 + panX + Math.round(66 * other.x() * zoom),
                ay = 113 + panY + Math.round(63 * other.y() * zoom);
            if (ax < 112 || ax > 530 || ay < 110 || ay > 281) continue;
            for (int k = 0; k <= 100; k++) {
              int px = x + 29 + (ax - x) * k / 100, py = y + 15 + (ay - y) * k / 100;
              g.fill(px, py, px + 2, py + 2, GOLD);
            }
          }
    }
    for (var n : v.nodes) {
      int x = 120 + panX + Math.round(66 * n.x() * zoom),
          y = 113 + panY + Math.round(63 * n.y() * zoom);
      if (x < 112 || x > 530 || y < 110 || y > 281) continue;
      boolean have = v.history.contains("node:" + n.id());
      if (button(
          x,
          y,
          59,
          30,
          "",
          have ? GREEN : PURPLE,
          have ? null : () -> ask(n.id() + "  " + n.cost(), "node " + n.id())))
        hint = describe(n.reward());
      label(n.branch() + " " + (have ? "✓" : n.cost()), x + 3, y + 3, 52, WHITE);
      if (n.reward().kind().equals("item")) item(n.reward().value(), x + 20, y + 12);
    }
  }

  private void lists() {
    var rows = new ArrayList<String>();
    int start = 92;
    switch (menu) {
      case "shop" -> {
        for (int i = 0; i < 3; i++) {
          String track = Track.values()[i].name();
          int y = 96 + i * 50;
          panel(120, y, 460, 43, i == 2 ? PURPLE : GOLD, DARK);
          label(tr(track), 128, y + 14, 105, WHITE);
          int j = 0;
          for (var cell : v.cells)
            if (cell.track().equals(track)) {
              var prize = cell.prizes().get(0);
              if (prize.kind().equals("item")) item(prize.value(), 254 + j * 51, y + 12);
              j++;
            }
        }
        label(tr(v.includes ? "included" : "separate"), 120, 249, 453, GOLD);
        purchase(116, 267, "PREMIUM", v.premium, GOLD);
        purchase(354, 267, "LEGENDARY", v.legendary, PURPLE);
        return;
      }
      case "prestige" -> {
        for (int i = v.base; i < v.cap; i += v.extra)
          rows.add(
              "Prestige "
                  + (1 + (i - v.base) / v.extra)
                  + "    "
                  + (i + 1)
                  + " – "
                  + (i + v.extra)
                  + "    "
                  + (v.level >= i ? "✓" : "×"));
      }
      case "events" -> {
        rows.addAll(v.seasons);
        if (v.admin) {
          field();
          start = 115;
          button(
              410,
              90,
              176,
              19,
              tr("duplicate"),
              GOLD,
              query.isBlank()
                  ? null
                  : () -> ask(tr("duplicate") + " " + query, "duplicate " + query));
        }
      }
      case "ranking", "archive" -> {
        field();
        start = 115;
        rows.addAll(menu.equals("ranking") ? v.scores : v.archives);
        if (menu.equals("archive")) rows.addAll(v.log);
        rows.removeIf(s -> !match(s));
      }
      case "config" -> {
        field();
        start = 115;
        button(
            410,
            90,
            90,
            20,
            tr("apply"),
            GOLD,
            editing.isEmpty()
                ? null
                : () -> ask(editing + " = " + query, "config " + editing + " " + query));
        button(505, 90, 81, 20, tr("reload"), PURPLE, () -> ask(tr("reload"), "reload"));
        v.settings.forEach((k, val) -> rows.add(k + "   " + val));
      }
      case "players", "commands" -> {
        field();
        start = 179;
        panel(118, 148, 466, 26, GOLD, DARK);
        label(
            tr("players")
                + " "
                + v.participants
                + "    "
                + tr("missions")
                + " "
                + v.completed
                + "    "
                + tr("records")
                + " "
                + v.distributed
                + "    XP "
                + v.totalXp,
            127,
            157,
            445,
            WHITE);
        label(tr("syntax"), 118, 114, 466, GOLD);
        int k = 0;
        for (String action : new String[] {"xp", "level", "tokens", "pass", "boost", "replace"}) {
          button(
              118 + 78 * k++,
              126,
              75,
              18,
              tr(action),
              editing.equals(action) ? GOLD : PURPLE,
              () -> {
                var s = query.trim().split(" +");
                if (s.length == 2)
                  ask(action + " " + query, "grant " + s[0] + " " + action + " " + s[1]);
                else notifyPlayer(tr("syntax"));
              });
        }
        v.players.stream().filter(p -> match(p) || query.contains(" ")).forEach(rows::add);
      }
    }
    int visible = (312 - start) / 24;
    limit = Math.max(0, rows.size() - visible);
    for (int i = scroll; i < Math.min(rows.size(), scroll + visible); i++) {
      String text = rows.get(i);
      int index = i;
      Runnable click =
          switch (menu) {
            case "config" ->
                () -> {
                  editing = text.split(" ")[0];
                  query = v.settings.get(editing);
                  focus = true;
                };
            case "players", "commands" ->
                () -> {
                  query = text.split(" ")[0] + " ";
                  focus = true;
                };
            case "events" ->
                () -> {
                  Packets.request("open " + text + " -1");
                  select("rewards");
                };
            case "prestige" ->
                () -> {
                  page(v.base + index * v.extra - v.page);
                  select("rewards");
                };
            default -> null;
          };
      button(
          117,
          start + 24 * (i - scroll),
          469,
          21,
          text,
          text.startsWith(editing + " ") ? GOLD : WHITE,
          click);
    }
  }

  @Override
  public void render(GuiGraphics gg, int x, int y, float partial) {
    long now = System.currentTimeMillis();
    if (closing > 0 && now - closing >= 130) {
      super.onClose();
      return;
    }
    if (now - lastSync > 10000 && closing == 0 && prompt.isEmpty()) {
      send("open");
      lastSync = now;
    }
    canvasHeight =
        menu.equals("catalog")
            ? Math.max(338, Math.min(400, Math.round(600f * height / width)))
            : 338;
    scale =
        Math.min(width / 600f, height / (float) canvasHeight)
            * (float)
                (.92
                    + .08
                        * Math.min(
                            1, closing > 0 ? 1 - (now - closing) / 130.0 : (now - opened) / 180.0));
    ox = (width - 600 * scale) / 2;
    oy = (height - canvasHeight * scale) / 2;
    mx = (int) ((x - ox) / scale);
    my = (int) ((y - oy) / scale);
    hits.clear();
    hint = "";
    limit = 0;
    g = gg;
    g.fill(0, 0, width, height, 0xcf080510);
    g.pose().pushPose();
    g.pose().translate(ox, oy, 0);
    g.pose().scale(scale, scale, 1);
    drawHeader();
    switch (menu) {
      case "rewards" -> rewards();
      case "catalog", "admin" -> {}
      case "missions" -> missions();
      case "sets" -> sets();
      case "tree" -> tree();
      default -> lists();
    }
    scroll = Math.min(scroll, Math.max(0, limit));
    if (limit > 0 && !menu.equals("admin"))
      g.fill(590, 90 + 190 * scroll / limit, 593, 109 + 190 * scroll / limit, GOLD);
    g.pose().translate(0, 0, 250);
    if (now < noticeUntil && !notice.isEmpty() && prompt.isEmpty()) {
      art("bar", 174, 1, 252, 19);
      center(
          notice.equals("OK") ? tr("ok") : tr("error") + " " + notice,
          182,
          5,
          236,
          10,
          notice.equals("OK") ? GREEN : WHITE);
    }
    if (!prompt.isEmpty()) {
      hits.clear();
      g.fill(0, 0, 600, 338, 0xbc080610);
      panel(133, 105, 334, 120, GOLD, DARK);
      label(prompt, 154, 121, 300, WHITE);
      if (options.isEmpty())
        button(
            157,
            157,
            130,
            26,
            tr("confirm"),
            GOLD,
            () -> {
              send(pending);
              prompt = "";
            });
      else
        for (int i = 0; i < options.size(); i++) {
          int index = i;
          int w = 284 / options.size();
          button(
              155 + i * w,
              139,
              w - 2,
              27,
              display(options.get(i)),
              GOLD,
              () -> {
                send(pending + index);
                prompt = "";
              });
        }
      button(313, 186, 128, 24, tr("cancel"), PURPLE, () -> prompt = "");
    } else if (detail != null) {
      lot();
    } else if (!hint.isEmpty()) {
      int w = Math.min(396, font.width(hint) + 12),
          tx = Math.min(mx + 6, 599 - w),
          ty = Math.max(0, my - 21);
      panel(tx, ty, w, 17, GOLD, DARK);
      label(hint, tx + 5, ty + 5, w - 10, WHITE);
    }
    g.pose().popPose();
  }

  @Override
  public boolean mouseClicked(double x, double y, int button) {
    if (button != 0) return false;
    focus = false;
    for (int i = hits.size() - 1; i >= 0; i--) {
      var h = hits.get(i);
      if (!h.contains((x - ox) / scale, (y - oy) / scale)) continue;
      minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
      h.fn.run();
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
    if (menu.equals("tree") && prompt.isEmpty()) {
      panX += Math.round(dx / scale);
      panY += Math.round(dy / scale);
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseScrolled(double x, double y, double delta) {
    if (!prompt.isEmpty() || detail != null) return true;
    if (menu.equals("rewards")) page(delta > 0 ? -1 : 1);
    else if (menu.equals("tree")) zoom = Math.max(.6f, Math.min(2f, zoom + (float) delta * .1f));
    else scroll = Math.max(0, Math.min(limit, scroll + (delta > 0 ? -1 : 1)));
    return true;
  }

  @Override
  public boolean charTyped(char c, int modifiers) {
    if (!focus || !prompt.isEmpty() || query.length() >= 48 || Character.isISOControl(c))
      return false;
    query += c;
    if (!menu.equals("config")) scroll = 0;
    return true;
  }

  @Override
  public boolean keyPressed(int key, int scan, int mods) {
    if (key == 256 && prompt.isEmpty() && detail != null) {
      detail = null;
      return true;
    }
    if (key == 256 && !prompt.isEmpty()) {
      prompt = "";
      return true;
    }
    if (key == 256 && menu.equals("catalog")) {
      select("rewards");
      return true;
    }
    if (focus && key == 259 && !query.isEmpty()) {
      query = query.substring(0, query.length() - 1);
      return true;
    }
    return super.keyPressed(key, scan, mods);
  }

  @Override
  public void onClose() {
    if (closing == 0) closing = System.currentTimeMillis();
  }
}
