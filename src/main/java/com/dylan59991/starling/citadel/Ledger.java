package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.battlepass.core.Rules.JSON;

import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public final class Ledger extends SavedData {
  final Map<UUID, Journey> players = new HashMap<>();
  final Map<String, Long> events = new HashMap<>();

  static Ledger get(MinecraftServer s) {
    return s.overworld()
        .getDataStorage()
        .computeIfAbsent(Ledger::load, Ledger::new, "starling_void_citadel");
  }

  static Journey player(ServerPlayer sp) {
    Ledger l = get(sp.getServer());
    return l.players.computeIfAbsent(
        sp.getUUID(),
        id -> {
          var j = new Journey();
          j.name = sp.getGameProfile().getName();
          l.setDirty();
          return j;
        });
  }

  static Ledger load(CompoundTag root) {
    if (root.getInt("version") > 1) throw new IllegalStateException("Unsupported Citadel save");
    Ledger l = new Ledger();
    var players = root.getCompound("players");
    for (String id : players.getAllKeys())
      l.players.put(
          UUID.fromString(id),
          JSON.fromJson(
              new String(players.getByteArray(id), StandardCharsets.UTF_8), Journey.class));
    var timers = root.getCompound("events");
    timers.getAllKeys().forEach(k -> l.events.put(k, timers.getLong(k)));
    return l;
  }

  public CompoundTag save(CompoundTag root) {
    var p = new CompoundTag();
    players.forEach(
        (id, j) -> p.putByteArray(id.toString(), JSON.toJson(j).getBytes(StandardCharsets.UTF_8)));
    var t = new CompoundTag();
    events.forEach(t::putLong);
    root.putInt("version", 1);
    root.put("players", p);
    root.put("events", t);
    return root;
  }
}
