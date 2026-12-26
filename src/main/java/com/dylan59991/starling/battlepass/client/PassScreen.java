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
  private static final String[] MENU = {
    "rewards",
    "missions",
    "shop",
    "prestige",
    "sets",
    "tree",
    "ranking",
    "archive",
    "events",
    "admin",
    "config"
  };

  private record Hit(int x, int y, int w, int h, Runnable fn) {
    boolean contains(double a, double b) {
      return a >= x && a < x + w && b >= y && b < y + h;
    }
  }

  private final List<Hit> hits = new ArrayList<>();
  private View v;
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
  private long opened = System.currentTimeMillis(), closing, lastSync;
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
    v = view;
    lastSync = System.currentTimeMillis();
    if (view.adminOpen) select("admin");
    if (!view.message.isEmpty()) notice = view.message;
    if (!v.admin && (menu.equals("admin") || menu.equals("config"))) select("rewards");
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

  private void ask(String msg, String action) {
    prompt = msg;
    pending = action;
    options = List.of();
  }

  private void label(String text, int x, int y, int max, int color) {
    if (text.isEmpty()) return;
    float s = Math.min(1f, (float) max / Math.max(1, font.width(text)));
    g.pose().pushPose();
    g.pose().translate(x, y + (1 - s) * 4, 0);
    g.pose().scale(s, s, 1);
    g.drawString(font, text, 0, 0, color);
    g.pose().popPose();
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
    panel(
        x,
        y,
        w,
        h,
        fn == null ? 0xff554658 : over ? WHITE : color,
        fn == null
            ? 0xff16141d
            : color == PURPLE
                ? 0xff431750 + glow * 0x010101
                : color == GOLD ? 0xff573411 + glow * 0x010101 : 0xff231e32 + glow * 0x010101);
    label(
        text,
        x + Math.max(4, (w - font.width(text)) / 2),
        y + (h - 8) / 2,
        w - 8,
        fn == null ? 0xffa098ae : WHITE);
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

  private void drawHeader() {
    g.fill(0, 0, 600, 338, 0xff0d0a15);
    g.blit(new ResourceLocation(v.texture), 0, 0, 600, 116, 0, 0, 2172, 724, 2172, 724);
    g.fillGradient(0, 0, 600, 116, 0x11000000, 0xff100c18);
    panel(214, 4, 172, 40, GOLD, 0xe0120c1a);
    g.pose().pushPose();
    g.pose().scale(2, 2, 1);
    label("STARLING", 125, 5, 60, GOLD);
    g.pose().popPose();
    label(
        menu.equals("admin") || menu.equals("config") ? tr("admin") : "B A T T L E P A S S",
        249,
        31,
        104,
        PURPLE);
    panel(6, 23, 172, 48, GOLD, 0xdd110f18);
    label(v.name, 14, 31, 156, GOLD);
    label(
        v.active
            ? tr("left") + " " + Math.max(0, (v.end - v.now + 86399) / 86400) + " " + tr("days")
            : tr("closed"),
        14,
        50,
        154,
        WHITE);
    panel(184, 46, 46, 29, GOLD, DARK);
    label(tr("level"), 188, 49, 38, GOLD);
    label("" + v.level, 199, 61, 24, WHITE);
    panel(231, 52, 198, 16, GOLD, DARK);
    progress += ((v.goal == 0 ? 1f : (float) v.xp / v.goal) - progress) * .15f;
    g.fillGradient(
        234, 55, 234 + Math.round(192 * Math.min(1, progress)), 65, 0xfff16cfe, 0xff7c1bd4);
    label(v.goal == 0 ? "MAX" : v.xp + " / " + v.goal + " XP", 275, 56, 141, WHITE);
    label("+" + v.bonus + "%  " + String.join("  ", v.boosts), 238, 70, 185, PURPLE);
    panel(436, 49, 132, 22, GOLD, DARK);
    item("starling:star_shard", 441, 52);
    label("StarTokens  " + v.tokens, 462, 56, 101, WHITE);
    button(573, 49, 21, 22, "×", WHITE, this::onClose);
    int y = 84;
    for (String key : MENU) {
      if (!v.admin && (key.equals("admin") || key.equals("config"))) continue;
      button(5, y, 97, 20, tr(key), menu.equals(key) ? GOLD : 0xff745636, () -> select(key));
      y += 21;
    }
    button(5, 317, 97, 17, tr("mail") + " " + v.mail, PURPLE, () -> send("mail"));
    panel(108, 83, 487, 232, 0xffb07a37, 0xf414101e);
    label(
        notice.equals("OK")
            ? "✓  " + tr("ok")
            : notice.isEmpty() ? "Starling   /   " + tr(menu) : tr("error") + " " + notice,
        114,
        322,
        420,
        notice.equals("OK") ? GREEN : WHITE);
    button(547, 318, 47, 17, "↻", GOLD, () -> send("open"));
  }

  private void rewards() {
    button(116, 89, 29, 18, "<", GOLD, v.page > 0 ? () -> page(-6) : null);
    button(150, 89, 29, 18, ">", GOLD, v.page + 6 < v.cap ? () -> page(6) : null);
    for (int i = 1; i <= 6 && v.page + i <= v.cap; i++)
      label("" + (v.page + i), 213 + 65 * (i - 1), 95, 40, v.level == v.page + i ? GOLD : WHITE);
    int row = v.owned.contains("SECRET") ? 35 : 45;
    for (var c : v.cells) {
      int col = c.level() - 1 - v.page,
          index = Track.valueOf(c.track()).ordinal(),
          x = 192 + 65 * col,
          y = 111 + row * index;
      int color = new int[] {0xffc7c7df, GOLD, PURPLE, 0xff54e7dd}[index];
      if (col == 0) {
        panel(115, y, 73, row - 3, color, DARK);
        label(tr(c.track()), 120, y + row / 2 - 5, 64, color);
      }
      boolean ready =
          v.active && v.owned.contains(c.track()) && v.level >= c.level() && !c.claimed();
      var first = c.prizes().get(0);
      String cmd = "claim " + c.track() + " " + c.level() + " ";
      String description =
          c.prizes().stream().map(this::describe).reduce((a, b) -> a + " • " + b).orElse("");
      boolean hover =
          button(
              x,
              y,
              60,
              row - 3,
              "",
              color,
              ready
                  ? () -> {
                    var choice =
                        c.prizes().stream().filter(p -> p.kind().equals("choice")).findFirst();
                    if (choice.isPresent()) {
                      ask(tr("choose"), cmd);
                      options = Arrays.asList(choice.get().value().split(","));
                    } else send(cmd + "0");
                  }
                  : null);
      item(
          first.kind().equals("item") ? first.value() : "starling:star_shard",
          x + 21,
          y + row / 2 - 10);
      label(
          c.claimed() ? "✓" : ready ? "!" : "×",
          x + 48,
          y + 4,
          10,
          c.claimed() ? GREEN : ready ? GOLD : WHITE);
      g.fill(x + 4, y + row - 6, x + 55, y + row - 5, 0xff000000 | v.colors[rarity(first)]);
      if (hover) hint = description;
      if (!ready && !c.claimed()) {
        g.fill(x + 47, y + 7, x + 54, y + 13, 0xffa38c77);
        g.fill(x + 49, y + 4, x + 52, y + 7, 0xffa38c77);
      }
    }
    button(116, 253, 471, 20, tr("all"), GOLD, v.active ? () -> send("all") : null);
    purchase(116, 278, "PREMIUM", v.premium, GOLD);
    purchase(354, 278, "LEGENDARY", v.legendary, PURPLE);
  }

  private int rarity(Prize p) {
    int i = ITEMS.indexOf(p.value().replace("starling:", ""));
    return i < 0 ? 0 : v.rarities[i];
  }

  private String describe(Prize p) {
    return p.amount()
        + " × "
        + (p.kind().equals("item")
            ? tr("rarity" + rarity(p)) + " " + display(p.value())
            : p.kind() + " " + p.value());
  }

  private String display(String value) {
    var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(value));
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
      var location = new ResourceLocation("minecraft", goal.target());
      if (ForgeRegistries.ITEMS.containsKey(location)) target = display(location.toString());
      else if (ForgeRegistries.ENTITY_TYPES.containsKey(location))
        target = ForgeRegistries.ENTITY_TYPES.getValue(location).getDescription().getString();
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
        if (!v.found.contains(id)) g.fill(x, y + 3, x + 16, y + 19, 0xbf100e19);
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
      case "admin" -> {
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
              PURPLE,
              () -> {
                var s = query.trim().split(" +");
                if (s.length == 2)
                  ask(action + " " + query, "grant " + s[0] + " " + action + " " + s[1]);
                else notice = tr("syntax");
              });
        }
        rows.addAll(v.players);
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
            case "admin" ->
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
    scale =
        Math.min(width / 600f, height / 338f)
            * (float)
                (.92
                    + .08
                        * Math.min(
                            1, closing > 0 ? 1 - (now - closing) / 130.0 : (now - opened) / 180.0));
    ox = (width - 600 * scale) / 2;
    oy = (height - 338 * scale) / 2;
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
      case "missions" -> missions();
      case "sets" -> sets();
      case "tree" -> tree();
      default -> lists();
    }
    scroll = Math.min(scroll, Math.max(0, limit));
    if (limit > 0) g.fill(590, 90 + 190 * scroll / limit, 593, 109 + 190 * scroll / limit, GOLD);
    g.pose().translate(0, 0, 200);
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
    if (!prompt.isEmpty()) return true;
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
    if (key == 256 && !prompt.isEmpty()) {
      prompt = "";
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
