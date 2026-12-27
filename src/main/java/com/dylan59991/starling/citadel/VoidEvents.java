package com.dylan59991.starling.citadel;

import static com.dylan59991.starling.citadel.Adventure.*;
import static com.dylan59991.starling.citadel.Citadel.*;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "starling")
public final class VoidEvents {
  private static final Map<ServerPlayer, Integer> LAST = new WeakHashMap<>(),
      HUD = new WeakHashMap<>();

  private static void collect(ServerPlayer p) {
    var inv = p.getInventory();
    if (Objects.equals(LAST.put(p, inv.getTimesChanged()), inv.getTimesChanged())
        && p.tickCount % 100 != 0) return;
    for (int i = 0; i < inv.getContainerSize(); i++) {
      var s = inv.getItem(i);
      if (s.isEmpty()) continue;
      received(p, s.getItem());
    }
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || !p.isAlive()
        || p.tickCount % 20 != 0) return;
    if (!p.isSpectator()) collect(p);
    int value = inside(p) ? state(p).corruption : -1;
    if (!Objects.equals(HUD.put(p, value), value)) VoidWire.hud(p, value);
    if (value < 0 || p.isSpectator()) return;
    int id = zone(p);
    var j = state(p);
    if (!j.entered) {
      leave(p);
      return;
    }
    if (p.getY() < -2
        || id > 0 && !j.allowed(id)
        || hidden(p) > 0 && !j.rooms.contains(hidden(p))) {
      travel(p, j.checkpoint);
      return;
    }
    if (j.possessedUntil != 0 && j.possessedUntil <= now()) {
      j.possessedUntil = 0;
      corrupt(p, -40);
    }
    if (id == 0) return;
    discover(p, id);
    if (p.tickCount % 100 == 0) {
      ensureNpcs(p.serverLevel(), id);
      for (int i = 1; i <= 7; i++)
        if (event(p, i) && j.clocks.getOrDefault("seen" + i, 0L) < start(p, i)) {
          j.clocks.put("seen" + i, start(p, i));
          p.sendSystemMessage(tr("event" + i));
          data(p).setDirty();
        }
    }
    if (id <= 2) return;
    if (ready(j, "exposure")) {
      corrupt(
          p,
          1
              + j.difficulty
              + (event(p, 2) ? 4 : 0)
              + (event(p, 5) ? 2 : 0)
              + (p.getItemBySlot(EquipmentSlot.CHEST).is(item(16)) ? 2 : 0));
      timer(p, "exposure", CORRUPTION.get());
    }
    if (value >= 20 && !j.reduced)
      p.serverLevel()
          .sendParticles(
              p, ParticleTypes.PORTAL, false, p.getX(), p.getY() + 1, p.getZ(), 4, .4, .6, .4, .1);
    if (value >= 60 && !j.reduced && p.tickCount % 300 == 0) effect(p, MobEffects.DARKNESS, 70, 0);
    if (value >= 80) effect(p, MobEffects.WEAKNESS, 50, 0);
    int accessory = items.indexOf(p.getOffhandItem().getItem()) + 1;
    if (accessory >= 19 && accessory <= 29)
      effect(
          p,
          List.of(
                  MobEffects.REGENERATION,
                  MobEffects.NIGHT_VISION,
                  MobEffects.DAMAGE_BOOST,
                  MobEffects.HEALTH_BOOST,
                  MobEffects.DIG_SPEED,
                  MobEffects.MOVEMENT_SPEED,
                  MobEffects.LUCK,
                  MobEffects.DAMAGE_RESISTANCE,
                  MobEffects.JUMP,
                  MobEffects.DAMAGE_BOOST,
                  MobEffects.DIG_SPEED)
              .get(accessory - 19),
          240,
          accessory == 28 ? 1 : 0);
    int chest = items.indexOf(p.getItemBySlot(EquipmentSlot.CHEST).getItem()) + 1;
    if (chest >= 15 && chest <= 18)
      effect(
          p,
          List.of(
                  MobEffects.DAMAGE_RESISTANCE,
                  MobEffects.DAMAGE_BOOST,
                  MobEffects.REGENERATION,
                  MobEffects.LUCK)
              .get(chest - 15),
          65,
          0);
    if (chest == 12
        && p.getItemBySlot(EquipmentSlot.HEAD).is(item(11))
        && p.getItemBySlot(EquipmentSlot.LEGS).is(item(13))
        && p.getItemBySlot(EquipmentSlot.FEET).is(item(14)))
      effect(p, MobEffects.MOVEMENT_SPEED, 65, 1);
    if (j.pet > 0 && p.tickCount % 200 == 0) p.heal(j.pet);
    if (id == 12 || p.tickCount % 200 != 0 || p.isCreative()) return;
    var mobs = enemies(p, id);
    if (mobs.size() >= (event(p, 1) ? 6 : value >= 60 ? 4 : 2)
        || mobs.stream().anyMatch(m -> m.role <= 14)) return;
    var r = Atlas.room(id);
    var participants =
        p.serverLevel().players().stream()
            .filter(a -> !a.isSpectator() && zone(a) == id && state(a).allowed(id))
            .toList();
    Resident.spawn(
        p.serverLevel(),
        15 + (id + mobs.size()) % 4,
        id,
        r.x() + 9,
        r.y() + 1,
        r.z() - 9,
        j.difficulty,
        participants);
  }

  @SubscribeEvent
  public static void craft(net.minecraftforge.event.entity.player.PlayerEvent.ItemCraftedEvent e) {
    if (e.getEntity() instanceof ServerPlayer p && e.getCrafting().is(item(1))) signal(p, "forge");
  }

  @SubscribeEvent
  public static void hurt(LivingHurtEvent e) {
    if (e.getEntity() instanceof ServerPlayer p
        && inside(p)
        && e.getSource().getEntity() instanceof Resident r) {
      if (state(p).corruption >= 40) e.setAmount(e.getAmount() * 1.25f);
      int ward = p.getItemBySlot(EquipmentSlot.CHEST).getEnchantmentLevel(VoidEnchantments.WARD);
      e.setAmount(e.getAmount() * (1 - .05f * Math.min(ward, 3)));
      if (r.role % 3 == 0) corrupt(p, 2);
    }
    if (e.getSource().getEntity() instanceof ServerPlayer p
        && e.getEntity() instanceof Resident r
        && r.role > 0) {
      if (e.getSource().getDirectEntity() == p) {
        int edge = p.getMainHandItem().getEnchantmentLevel(VoidEnchantments.EDGE);
        e.setAmount(e.getAmount() * (1 + .1f * Math.min(edge, 3)));
      }
      int n = items.indexOf(p.getMainHandItem().getItem()) + 1;
      if (n >= 1 && n <= 10) {
        e.setAmount(e.getAmount() * (1.15f + .05f * n));
        if (n == 3) p.heal(1);
        if (n == 8) r.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
      }
    }
  }

  @SubscribeEvent
  public static void death(LivingDeathEvent e) {
    if (e.getEntity() instanceof ServerPlayer p && inside(p)) {
      state(p).deaths++;
      data(p).setDirty();
    }
  }

  @SubscribeEvent
  public static void blockUse(PlayerInteractEvent.RightClickBlock e) {
    if (e.getHand() != InteractionHand.MAIN_HAND || e.getEntity().isSpectator()) return;
    var pos = e.getPos();
    var b = e.getLevel().getBlockState(pos).getBlock();
    int n =
        BLOCKS.indexOf(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(b).getPath())
            + 1;
    if ((n < 33 || n > 40) && n != 48
        || b != block(n)
        || n != 33 && e.getLevel().dimension() != VOID) return;
    e.setCanceled(true);
    e.setCancellationResult(InteractionResult.SUCCESS);
    if (!(e.getEntity() instanceof ServerPlayer p)
        || p.distanceToSqr(pos.getCenter()) > 49
        || !p.isAlive()) return;
    var j = state(p);
    int id = zone(p);
    switch (n) {
      case 33 -> enter(p, false);
      case 34 -> VoidWire.show(p, 0, 0);
      case 35 -> effect(p, MobEffects.LEVITATION, 50, 1);
      case 36 -> {
        if (id > 0 && ready(j, "travel")) travel(p, id == 15 ? 1 : id + 1);
      }
      case 37 -> {
        if (j.allowed(id)) {
          j.checkpoint = id;
          data(p).setDirty();
          message(p, "done");
        }
      }
      case 38, 39 -> chest(p, n == 39);
      case 40 -> {
        if (ready(j, "cleanse")) {
          corrupt(p, -25);
          timer(p, "cleanse", 60);
        } else message(p, "wait");
      }
      case 48 -> secret(p, id + (p.isShiftKeyDown() ? 15 : 0));
    }
  }

  @SubscribeEvent
  public static void itemUse(PlayerInteractEvent.RightClickItem e) {
    int n = items.indexOf(e.getItemStack().getItem()) + 1;
    if (n != 39 && n != 42 && n != 9 && (n < 44 || n > 47)
        || e.getEntity().isSpectator()
        || e.getLevel().dimension() != VOID) return;
    e.setCanceled(true);
    e.setCancellationResult(InteractionResult.SUCCESS);
    if (!(e.getEntity() instanceof ServerPlayer p)
        || !p.isAlive()
        || p.getCooldowns().isOnCooldown(item(n))) return;
    switch (n) {
      case 39 -> {
        if (ready(state(p), "travel")) travel(p, state(p).checkpoint);
      }
      case 42 -> {
        if (!summon(p, 6, false)) message(p, "locked");
      }
      case 9 -> {
        if (zone(p) > 0)
          for (var mob : enemies(p, zone(p)))
            if (mob.distanceToSqr(p) < 100) mob.hurt(p.damageSources().indirectMagic(p, p), 16);
      }
      case 44 -> corrupt(p, -40);
      case 45 -> {
        corrupt(p, 20);
        effect(p, MobEffects.DAMAGE_BOOST, 800, 2);
      }
      case 46 -> effect(p, MobEffects.DAMAGE_BOOST, 1800, 1);
      case 47 -> effect(p, MobEffects.DAMAGE_RESISTANCE, 1800, 1);
    }
    if (n >= 44 && !p.isCreative()) e.getItemStack().shrink(1);
    p.getCooldowns().addCooldown(item(n), 100);
  }

  @SubscribeEvent
  public static void bucket(net.minecraftforge.event.entity.player.FillBucketEvent e) {
    if (e.getLevel().dimension() == VOID && PROTECT.get()) e.setCanceled(true);
  }

  @SubscribeEvent
  public static void destroy(BlockEvent.BreakEvent e) {
    if (e.getLevel() instanceof Level l && l.dimension() == VOID && PROTECT.get())
      e.setCanceled(true);
  }

  @SubscribeEvent
  public static void place(BlockEvent.EntityPlaceEvent e) {
    if (e.getLevel() instanceof Level l && l.dimension() == VOID && PROTECT.get())
      e.setCanceled(true);
  }

  @SubscribeEvent
  public static void explosion(ExplosionEvent.Detonate e) {
    if (e.getLevel().dimension() == VOID && PROTECT.get()) e.getAffectedBlocks().clear();
  }
}
