package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.battlepass.core.Rules.JSON;
import static com.dylan59991.starling.citadel.Adventure.*;
import static com.dylan59991.starling.citadel.Citadel.*;

import com.dylan59991.starling.citadel.client.VoidScreen;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid = "starling", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class VoidWire {
  private static final SimpleChannel NET =
      NetworkRegistry.newSimpleChannel(key("citadel"), () -> "1", "1"::equals, "1"::equals);
  private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>();
  private static final Map<ServerPlayer, String> MESSAGES = new WeakHashMap<>();

  private record Action(String key, int id, int arg) {}

  private record Snapshot(String json) {}

  private record Hud(int amount) {}

  static void notice(ServerPlayer p, String s) {
    MESSAGES.put(p, s);
  }

  public static void send(String key, int id, int arg) {
    NET.sendToServer(new Action(key, id, arg));
  }

  static void hud(ServerPlayer p, int n) {
    NET.send(PacketDistributor.PLAYER.with(() -> p), new Hud(n));
  }

  @SubscribeEvent
  public static void setup(FMLCommonSetupEvent event) {
    NET.messageBuilder(Action.class, 0, NetworkDirection.PLAY_TO_SERVER)
        .encoder((a, b) -> b.writeUtf(a.key, 16).writeInt(a.id).writeInt(a.arg))
        .decoder(b -> new Action(b.readUtf(16), b.readInt(), b.readInt()))
        .consumerMainThread(
            (a, ctx) -> {
              var p = ctx.get().getSender();
              if (p == null || !p.isAlive() || p.tickCount - LAST.getOrDefault(p, -3) < 3) return;
              LAST.put(p, p.tickCount);
              MESSAGES.remove(p);
              if (!p.isSpectator()) action(p, a.key, a.id, a.arg);
              show(p, 0, a.key.equals("ranking") ? a.id : 0, !a.key.equals("open"));
            })
        .add();
    NET.messageBuilder(Snapshot.class, 1, NetworkDirection.PLAY_TO_CLIENT)
        .encoder((a, b) -> b.writeUtf(a.json, 32767))
        .decoder(b -> new Snapshot(b.readUtf(32767)))
        .consumerMainThread(
            (a, ctx) ->
                DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> () -> VoidScreen.show(JSON.fromJson(a.json, CitadelView.class))))
        .add();
    NET.messageBuilder(Hud.class, 2, NetworkDirection.PLAY_TO_CLIENT)
        .encoder((a, b) -> b.writeByte(a.amount))
        .decoder(b -> new Hud(b.readByte()))
        .consumerMainThread(
            (a, ctx) ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> VoidScreen.amount = a.amount))
        .add();
  }

  private static long score(Journey j, int n) {
    return switch (n) {
      case 2 -> j.finished == 0 ? 0 : j.finished - j.started;
      case 3 -> j.rooms.size();
      case 4 -> j.items.size();
      case 5 -> j.reputation;
      case 6 -> j.arena;
      case 7 -> j.highest;
      default -> j.victories.values().stream().mapToLong(i -> i).sum();
    };
  }

  static void show(ServerPlayer p, int npc, int ranking) {
    show(p, npc, ranking, false);
  }

  private static void show(ServerPlayer p, int npc, int ranking, boolean refreshOnly) {
    var v = new CitadelView();
    v.refreshOnly = refreshOnly;
    v.player = state(p);
    v.npc = npc;
    v.zone = zone(p);
    v.inside = inside(p);
    v.now = now();
    v.x = p.getBlockX();
    v.z = p.getBlockZ();
    v.notice = refreshOnly ? MESSAGES.getOrDefault(p, "") : "";
    MESSAGES.remove(p);
    v.price = Math.max(1, PRICE.get() - v.player.rank() / 3);
    v.hp = HEALTH.stream().mapToInt(i -> i.get()).toArray();
    v.timers = new long[7];
    for (int n = 1; n <= 7; n++)
      v.timers[n - 1] =
          event(p, n)
              ? start(p, n) + (n == 6 ? 3600 : 300)
              : n == 7 ? 0 : -(start(p, n) + PERIOD.get(n - 1).get());
    if (ranking >= 1 && ranking <= 7) {
      v.ranking = ranking;
      data(p).players.values().stream()
          .filter(j -> score(j, ranking) > 0)
          .sorted(Comparator.comparingLong(j -> score(j, ranking) * (ranking == 2 ? 1 : -1)))
          .limit(10)
          .forEach(
              j -> v.scores.add(j.name + "    " + score(j, ranking) + (ranking == 2 ? " s" : "")));
    }
    NET.send(PacketDistributor.PLAYER.with(() -> p), new Snapshot(JSON.toJson(v)));
  }
}
