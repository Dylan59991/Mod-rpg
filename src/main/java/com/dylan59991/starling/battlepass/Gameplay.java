package com.dylan59991.starling.battlepass;

import com.dylan59991.starling.Starling;
import com.dylan59991.starling.battlepass.core.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.block.*;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Starling.MOD_ID)
public final class Gameplay {
  private static final Map<ServerPlayer, Long> lastChunk = new WeakHashMap<>();

  @SubscribeEvent
  public static void start(ServerStartedEvent e) {
    try {
      BattleData.get(e.getServer()).reload(e.getServer());
    } catch (IllegalArgumentException ex) {
      com.mojang.logging.LogUtils.getLogger().error("Starling BattlePass configuration", ex);
    }
  }

  @SubscribeEvent
  public static void commands(RegisterCommandsEvent e) {
    e.getDispatcher()
        .register(
            Commands.literal("battlepass")
                .executes(
                    c -> {
                      Packets.handle(c.getSource().getPlayerOrException(), "open");
                      return 1;
                    })
                .then(
                    Commands.literal("admin")
                        .requires(s -> s.hasPermission(2))
                        .executes(
                            c -> {
                              Packets.handle(c.getSource().getPlayerOrException(), "admin");
                              return 1;
                            })));
  }

  @SubscribeEvent
  public static void login(PlayerEvent.PlayerLoggedInEvent e) {
    if (e.getEntity() instanceof ServerPlayer sp && Content.ENABLED.get()) {
      var d = BattleData.get(sp);
      var a = d.account(sp);
      a.name = sp.getGameProfile().getName();
      long now = BattleData.now();
      for (var r : d.eligible(a)) a.progress(r, now).rotate(r, sp.getStringUUID(), now, true);
      d.deliver(sp);
      d.setDirty();
    }
  }

  @SubscribeEvent
  public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
    if (e.getEntity() instanceof ServerPlayer sp && Content.ENABLED.get()) {
      var d = BattleData.get(sp);
      d.account(sp).seasons.values().forEach(p -> p.lastSeen = BattleData.now());
      d.setDirty();
    }
  }

  public static void signal(Player player, String action, String target, int count) {
    if (!(player instanceof ServerPlayer sp) || !Content.ENABLED.get() || count <= 0) return;
    var d = BattleData.get(sp);
    var account = d.account(sp);
    long now = BattleData.now();
    for (var r : d.eligible(account)) {
      if (!account.seasons.containsKey(r.id))
        account.progress(r, now).rotate(r, sp.getStringUUID(), now, false);
      var p = account.seasons.get(r.id);
      long old = p.xp;
      if (account.signal(r, action, target, count, now)) {
        d.setDirty();
        if (old != p.xp)
          sp.displayClientMessage(
              Component.literal(r.name + "  +" + (p.xp - old) + " XP  •  " + p.level(r)), true);
      }
    }
  }

  static String key(ItemStack stack) {
    return ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath();
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void death(LivingDeathEvent e) {
    if (e.getSource().getEntity() instanceof ServerPlayer sp) {
      var id = ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType());
      if (id.getNamespace().equals("minecraft")) {
        signal(sp, "kill", id.getPath(), 1);
        if (inside(sp)) signal(sp, "raid", id.getPath(), 1);
      }
    }
  }

  private static boolean inside(ServerPlayer sp) {
    return !sp.serverLevel().structureManager().getAllStructuresAt(sp.blockPosition()).isEmpty();
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void mine(BlockEvent.BreakEvent e) {
    if (!(e.getPlayer() instanceof ServerPlayer sp) || sp.isCreative()) return;
    var state = e.getState();
    var id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
    if (!id.getNamespace().equals("minecraft")) return;
    signal(sp, "mine", id.getPath(), 1);
    if (state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state)) return;
    if (state.is(Blocks.NETHER_WART) && state.getValue(NetherWartBlock.AGE) < 3) return;
    signal(sp, "harvest", id.getPath(), 1);
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void place(BlockEvent.EntityPlaceEvent e) {
    if (e.getEntity() instanceof ServerPlayer sp && !sp.isCreative())
      signal(
          sp, "place", ForgeRegistries.BLOCKS.getKey(e.getPlacedBlock().getBlock()).getPath(), 1);
  }

  @SubscribeEvent
  public static void craft(PlayerEvent.ItemCraftedEvent e) {
    if (Content.ITEMS.contains(e.getCrafting().getItem()))
      signal(e.getEntity(), "collect", key(e.getCrafting()), 1);
    else if (ForgeRegistries.ITEMS
        .getKey(e.getCrafting().getItem())
        .getNamespace()
        .equals("minecraft"))
      signal(e.getEntity(), "craft", key(e.getCrafting()), e.getCrafting().getCount());
  }

  @SubscribeEvent
  public static void trade(TradeWithVillagerEvent e) {
    var stack = e.getMerchantOffer().getResult();
    signal(e.getEntity(), "trade", key(stack), stack.getCount());
  }

  @SubscribeEvent
  public static void fish(ItemFishedEvent e) {
    for (var s : e.getDrops()) signal(e.getEntity(), "fish", key(s), s.getCount());
  }

  @SubscribeEvent
  public static void drink(LivingEntityUseItemEvent.Finish e) {
    if (e.getEntity() instanceof ServerPlayer sp && e.getItem().is(Items.POTION))
      signal(
          sp,
          "drink",
          BuiltInRegistries.POTION.getKey(PotionUtils.getPotion(e.getItem())).getPath(),
          1);
  }

  @SubscribeEvent
  public static void pickup(PlayerEvent.ItemPickupEvent e) {
    var stack = e.getStack();
    if (ForgeRegistries.ITEMS.getKey(stack.getItem()).getNamespace().equals("minecraft")
        || Content.ITEMS.contains(stack.getItem()))
      signal(e.getEntity(), "collect", key(stack), stack.getCount());
  }

  // Observe the actual table output rather than guessing from inventory changes.
  @SubscribeEvent
  public static void onTable(PlayerContainerEvent.Open event) {
    if (!(event.getEntity() instanceof ServerPlayer sp)
        || !(event.getContainer() instanceof EnchantmentMenu menu)) return;
    menu.addSlotListener(
        new ContainerListener() {
          private int last = enchants(sp);

          @Override
          public void slotChanged(AbstractContainerMenu container, int slot, ItemStack stack) {
            if (slot != 0) return;
            int now = enchants(sp);
            if (now > last && (stack.isEnchanted() || stack.is(Items.ENCHANTED_BOOK))) {
              signal(sp, "enchanted", key(stack), 1);
              last = now;
            }
          }

          @Override
          public void dataChanged(AbstractContainerMenu container, int data, int value) {}
        });
  }

  static int enchants(ServerPlayer sp) {
    return sp.getStats().getValue(Stats.CUSTOM.get(Stats.ENCHANT_ITEM));
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent e) {
    if (e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer sp)
        || sp.tickCount % 40 != 0
        || !Content.ENABLED.get()) return;
    var data = BattleData.get(sp);
    var player = data.account(sp);
    long now = BattleData.now();
    var active = data.eligible(player);
    for (var r : active) {
      var p = player.progress(r, now);
      if ((p.slots.isEmpty() && r.daily + r.weekly + r.seasonal > 0)
          || p.slots.stream().anyMatch(s -> s.reset <= now)) {
        p.rotate(r, sp.getStringUUID(), now, false);
        data.setDirty();
      }
    }
    var armor = sp.getInventory().armor;
    if (armor.get(0).getItem() instanceof Content.Suit boots
        && armor.stream()
            .allMatch(
                s ->
                    s.getItem() instanceof Content.Suit suit && suit.family.equals(boots.family))) {
      var effect =
          switch (boots.family) {
            case "draconic" -> MobEffects.DAMAGE_BOOST;
            case "eternal" -> MobEffects.DAMAGE_RESISTANCE;
            default -> MobEffects.MOVEMENT_SPEED;
          };
      sp.addEffect(
          new MobEffectInstance(
              effect,
              90,
              data.rules.armorBonuses.length == 0
                  ? data.rules.armorPower
                  : data.rules
                      .armorBonuses[
                      boots.family.equals("seasonal")
                          ? 0
                          : boots.family.equals("draconic") ? 1 : 2],
              true,
              false));
    }
    if (active.isEmpty()) return;
    long chunk = sp.chunkPosition().toLong();
    if (!Objects.equals(lastChunk.put(sp, chunk), chunk)) {
      sp.serverLevel()
          .getBiome(sp.blockPosition())
          .unwrapKey()
          .ifPresent(b -> signal(sp, "visit", b.location().getPath(), 1));
      var registry = sp.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
      for (var s :
          sp.serverLevel().structureManager().getAllStructuresAt(sp.blockPosition()).keySet())
        signal(sp, "structure", registry.getKey(s).getPath(), 1);
    }
    Set<String> seen = new HashSet<>();
    for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
      var stack = sp.getInventory().getItem(i);
      if (stack.isEmpty()) continue;
      if (Content.ITEMS.contains(stack.getItem())) seen.add(key(stack));
    }
    for (String id : seen)
      if (active.stream().anyMatch(r -> !player.seasons.get(r.id).found.containsKey(id)))
        signal(sp, "collect", id, 1);
  }
}
