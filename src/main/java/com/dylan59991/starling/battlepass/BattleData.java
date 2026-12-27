package com.dylan59991.starling.battlepass;

import static com.dylan59991.starling.battlepass.core.Rules.*;

import com.dylan59991.starling.battlepass.core.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.registries.ForgeRegistries;

public final class BattleData extends SavedData {
  Rules rules = new Rules();
  final Map<UUID, Account> accounts = new HashMap<>();

  public static long now() {
    return System.currentTimeMillis() / 1000;
  }

  public static boolean active(Rules r) {
    long n = now();
    return !r.paused && r.start <= n && n < r.end();
  }

  public static BattleData get(ServerPlayer sp) {
    return get(sp.getServer());
  }

  static BattleData get(MinecraftServer server) {
    return server
        .overworld()
        .getDataStorage()
        .computeIfAbsent(BattleData::load, BattleData::new, "starling_battlepass");
  }

  public BattleData() {
    rules.start = now();
    setDirty();
  }

  public Account account(ServerPlayer p) {
    return accounts.computeIfAbsent(
        p.getUUID(),
        k -> {
          setDirty();
          return new Account();
        });
  }

  List<Rules> active() {
    var list = new ArrayList<Rules>();
    if (active(rules)) list.add(rules);
    for (var r : rules.events) if (active(r)) list.add(r);
    return list;
  }

  // Byte arrays avoid the 65535-byte NBT string limit for large histories.
  static BattleData load(CompoundTag root) {
    var d = new BattleData();
    d.rules =
        JSON.fromJson(new String(root.getByteArray("rules"), StandardCharsets.UTF_8), Rules.class);
    var players = root.getCompound("players");
    for (String key : players.getAllKeys())
      d.accounts.put(
          UUID.fromString(key),
          JSON.fromJson(
              new String(players.getByteArray(key), StandardCharsets.UTF_8), Account.class));
    return d;
  }

  @Override
  public CompoundTag save(CompoundTag root) {
    var players = new CompoundTag();
    accounts.forEach(
        (id, a) ->
            players.putByteArray(id.toString(), JSON.toJson(a).getBytes(StandardCharsets.UTF_8)));
    root.put("players", players);
    root.putByteArray("rules", JSON.toJson(rules).getBytes(StandardCharsets.UTF_8));
    return root;
  }

  static Path path(MinecraftServer s) {
    return s.getWorldPath(LevelResource.ROOT).resolve("starling-battlepass.json");
  }

  static void validatePrize(Prize p) {
    if (p.kind().equals("item") || p.kind().equals("choice"))
      for (String id : p.value().split(",")) {
        var key = new ResourceLocation(id);
        require(
            ForgeRegistries.ITEMS.containsKey(key)
                && ForgeRegistries.ITEMS.getValue(key) != Items.AIR,
            "item " + id);
      }
  }

  void apply(MinecraftServer server, Rules candidate, boolean write) {
    try {
      candidate.check();
      var all = new ArrayList<>(candidate.events);
      all.add(candidate);
      for (var r : all) {
        r.rewards.values().forEach(list -> expand(list).forEach(BattleData::validatePrize));
        r.nodes.forEach(node -> validatePrize(node.reward()));
        require(Missions.LIBRARY.keySet().containsAll(r.disabled), "disabled");
        require(
            Missions.LIBRARY.values().stream()
                .map(Missions.Task::category)
                .collect(java.util.stream.Collectors.toSet())
                .containsAll(r.disabledCategories),
            "category");
        var trial = new ArrayList<Missions.Slot>();
        Missions.refresh(trial, r, r.start, "validation", new HashSet<>());
        require(trial.size() == r.daily + r.weekly + r.seasonal, "mission pool");
      }
      if (write) {
        Path file = path(server),
            tmp = Files.createTempFile(file.getParent(), "battlepass", ".tmp");
        Files.writeString(
            tmp, new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(candidate));
        Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      }
      rules = candidate;
      setDirty();
    } catch (Exception e) {
      throw new IllegalArgumentException("config: " + e.getMessage(), e);
    }
  }

  public void reload(MinecraftServer server) {
    Path file = path(server);
    try {
      boolean exists = Files.exists(file);
      var next = exists ? JSON.fromJson(Files.readString(file), Rules.class) : rules;
      apply(server, next, !exists);
    } catch (Exception e) {
      throw new IllegalArgumentException("config: " + e.getMessage(), e);
    }
  }

  List<Rules> eligible(Account a) {
    int level = Optional.ofNullable(a.seasons.get(rules.id)).map(p -> p.level(rules)).orElse(0);
    return active().stream().filter(r -> r == rules || level >= r.minimumLevel).toList();
  }

  public void awardCitadel(ServerPlayer sp, int xp, int tokens) {
    if (!Content.ENABLED.get()) return;
    var a = account(sp);
    if (active(rules) && xp > 0) a.progress(rules, now()).gain(rules, xp, now());
    a.tokens += tokens;
    setDirty();
  }

  public String inspect(ServerPlayer sp) {
    var a = account(sp);
    return rules.id
        + " / "
        + a.tokens
        + " ST / "
        + a.mail.size()
        + " mail / "
        + a.seasons.size()
        + " seasons";
  }

  public void deliver(ServerPlayer sp) {
    var queue = account(sp).mail;
    while (!queue.isEmpty()) {
      var prize = queue.peek();
      if (prize.kind().equals("xp")) sp.giveExperiencePoints(prize.amount());
      else {
        var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(prize.value()));
        if (item == null || item == Items.AIR) break;
        var stack = new ItemStack(item, Math.min(prize.amount(), item.getMaxStackSize()));
        int requested = stack.getCount();
        if (sp.getInventory().getFreeSlot() < 0
            && sp.getInventory().getSlotWithRemainingSpace(stack) < 0) break;
        // Award only what fits, including for creative players whose Inventory.add may void excess.
        if (sp.getInventory().getFreeSlot() < 0) {
          var existing =
              sp.getInventory().getItem(sp.getInventory().getSlotWithRemainingSpace(stack));
          int room =
              Math.min(existing.getMaxStackSize(), sp.getInventory().getMaxStackSize())
                  - existing.getCount();
          if (room < 1) break;
          requested = Math.min(requested, room);
          stack.setCount(requested);
        }
        sp.getInventory().add(stack);
        int moved = requested - stack.getCount();
        if (moved == 0) break;
        com.dylan59991.starling.citadel.Adventure.received(sp, item);
        if (Content.ITEMS.contains(item)) {
          var key = ForgeRegistries.ITEMS.getKey(item).getPath();
          var a = account(sp);
          for (var r : eligible(a)) {
            var progress = a.seasons.computeIfAbsent(r.id, id -> new Account.Progress());
            progress.found.putIfAbsent(key, now());
            progress.reveal(r);
          }
        }
        if (moved < prize.amount()) {
          queue.remove();
          queue.addFirst(new Prize("item", prize.value(), prize.amount() - moved));
          setDirty();
          continue;
        }
      }
      queue.remove();
      setDirty();
    }
  }
}
