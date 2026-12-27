package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.citadel.Adventure.*;
import static com.dylan59991.starling.citadel.Citadel.*;
import static com.mojang.brigadier.arguments.IntegerArgumentType.*;
import static net.minecraft.commands.Commands.*;

import com.dylan59991.starling.battlepass.BattleData;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling")
public final class VoidCommands {
  @SubscribeEvent
  public static void register(RegisterCommandsEvent e) {
    var root =
        literal("citadel")
            .executes(
                c -> {
                  VoidWire.show(c.getSource().getPlayerOrException(), 0, 0);
                  return 1;
                });
    for (String k :
        new String[] {"tp", "generate", "locate", "inspect", "structure", "check", "reload"}) {
      var cmd =
          literal(k)
              .requires(s -> s.hasPermission(2))
              .executes(c -> handle(c.getSource().getPlayerOrException(), k, 0));
      cmd.then(
          argument("player", EntityArgument.player())
              .executes(c -> handle(EntityArgument.getPlayer(c, "player"), k, 0)));
      root.then(cmd);
    }
    for (String k :
        new String[] {"boss", "resetboss", "event", "zone", "secret", "corruption", "reputation"}) {
      int max =
          switch (k) {
            case "event" -> 7;
            case "zone" -> 15;
            case "secret" -> 25;
            case "corruption" -> 100;
            case "reputation" -> 10000000;
            default -> 14;
          };
      root.then(
          literal(k)
              .requires(s -> s.hasPermission(2))
              .then(
                  argument("id", integer(max >= 100 ? 0 : 1, max))
                      .executes(
                          c -> handle(c.getSource().getPlayerOrException(), k, getInteger(c, "id")))
                      .then(
                          argument("player", EntityArgument.player())
                              .executes(
                                  c ->
                                      handle(
                                          EntityArgument.getPlayer(c, "player"),
                                          k,
                                          getInteger(c, "id"))))));
    }
    root.then(
        literal("reset")
            .requires(s -> s.hasPermission(2))
            .then(
                argument("player", EntityArgument.player())
                    .then(
                        literal("confirm")
                            .executes(
                                c -> handle(EntityArgument.getPlayer(c, "player"), "reset", 0)))));
    e.getDispatcher().register(root);
  }

  private static int handle(ServerPlayer p, String k, int n) {
    var j = state(p);
    var world = p.getServer().getLevel(VOID);
    String msg = "starlingrpg:void  0 81 224";
    if (world == null) {
      message(p, "missing");
      return 0;
    }
    switch (k) {
      case "tp" -> {
        if (!inside(p)) enter(p, true);
        else travel(p, 1);
      }
      case "generate" -> world.getChunk(0, 14);
      case "inspect" ->
          msg =
              "Stage "
                  + j.stage()
                  + " | "
                  + j.zones
                  + " | "
                  + j.rooms
                  + " | "
                  + j.bosses
                  + " | "
                  + j.reputation
                  + " | "
                  + j.corruption
                  + "%";
      case "structure" ->
          msg =
              world.getChunkSource().getGenerator().getClass().getSimpleName()
                  + " / "
                  + world.getBlockState(new net.minecraft.core.BlockPos(0, 81, 228))
                  + " / "
                  + zone(p);
      case "check" -> msg = BattleData.get(p).inspect(p);
      case "reload" -> {
        try {
          BattleData.get(p).reload(p.getServer());
          msg = "BattlePass";
        } catch (IllegalArgumentException ex) {
          p.sendSystemMessage(Component.literal(ex.getMessage()));
          return 0;
        }
      }
      case "corruption" -> corrupt(p, n - j.corruption);
      case "reputation" -> j.reputation = n;
      case "event" -> data(p).events.put("start" + n, now());
      case "reset" -> {
        if (inside(p)) leave(p);
        data(p).players.remove(p.getUUID());
      }
      case "boss" -> {
        if (!summon(p, n, true)) {
          message(p, "locked");
          return 0;
        }
      }
      case "resetboss" -> {
        j.clocks.remove("boss" + n);
        if (zone(p) > 0) for (var m : enemies(p, zone(p))) if (m.role == n) m.discard();
      }
      case "secret" -> j.rooms.add(n);
      case "zone" -> {
        if (!inside(p)) enter(p, true);
        j.met.add(1);
        if (n >= 14) {
          j.bosses.addAll(java.util.List.of(1, 2, 3, 4));
          j.altar = true;
        }
        if (n == 15) {
          j.bosses.add(5);
          j.riddle = true;
        }
        travel(p, n);
      }
    }
    data(p).setDirty();
    p.sendSystemMessage(Component.literal("Citadel / " + k + " " + n + " • " + msg));
    return 1;
  }
}
