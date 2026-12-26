package com.dylan59991.starling.battlepass;

import com.dylan59991.starling.Starling;
import com.dylan59991.starling.battlepass.core.Rules;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.*;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid = Starling.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Content {
  static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
  public static final List<Item> ITEMS = new ArrayList<>();
  public static final ForgeConfigSpec.IntValue OP;
  public static final ForgeConfigSpec.BooleanValue ENABLED;
  private static final ForgeConfigSpec SPEC;

  static {
    var b = new ForgeConfigSpec.Builder();
    OP = b.defineInRange("adminLevel", 2, 2, 4);
    ENABLED = b.define("enabled", true);
    SPEC = b.build();
  }

  public static ResourceLocation id(String key) {
    return new ResourceLocation(Starling.MOD_ID, key);
  }

  @SubscribeEvent
  public static void configure(FMLConstructModEvent e) {
    ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "starling-battlepass.toml");
  }

  @SubscribeEvent
  public static void setup(FMLCommonSetupEvent e) {
    e.enqueueWork(Packets::register);
  }

  @SubscribeEvent
  public static void register(RegisterEvent e) {
    e.register(
        Registries.BLOCK,
        h -> {
          for (String key : Rules.ITEMS.subList(22, 30)) {
            var props = BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3, 6);
            Block block =
                key.endsWith("chest")
                    ? new RewardChest(props, key.startsWith("legendary"))
                    : new Block(props);
            BLOCKS.put(key, block);
            h.register(id(key), block);
          }
        });
    e.register(
        Registries.ITEM,
        h -> {
          for (String key : Rules.ITEMS) {
            Item item = create(key, ITEMS.size() + 1);
            ITEMS.add(item);
            h.register(id(key), item);
          }
        });
    e.register(
        Registries.CREATIVE_MODE_TAB,
        h ->
            h.register(
                id("battlepass"),
                CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.starling.battlepass"))
                    .icon(() -> new ItemStack(ITEMS.get(0)))
                    .displayItems((params, out) -> ITEMS.forEach(item -> out.accept(item)))
                    .build()));
  }

  private static Item create(String key, int n) {
    var p =
        new Item.Properties()
            .rarity(n <= 22 ? Rarity.EPIC : n <= 40 ? Rarity.RARE : Rarity.UNCOMMON);
    if (BLOCKS.containsKey(key)) return new BlockItem(BLOCKS.get(key), p);
    if (n >= 11 && n <= 22)
      return new Suit(key, ArmorItem.Type.valueOf(key.split("_")[1].toUpperCase(Locale.ROOT)), p);
    if (n >= 31 && n <= 40) return new Elixir(n, p);
    return switch (n) {
      case 1 -> new SwordItem(Tiers.NETHERITE, 4, -2.4f, p);
      case 2 -> new AxeItem(Tiers.NETHERITE, 5, -3, p);
      case 3 -> new PickaxeItem(Tiers.NETHERITE, 1, -2.8f, p);
      case 4 -> new ShovelItem(Tiers.NETHERITE, 1.5f, -3, p);
      case 5 -> new HoeItem(Tiers.NETHERITE, -4, 0, p);
      case 6 -> new BowItem(p.durability(520));
      case 7 -> new CrossbowItem(p.durability(600));
      case 8 -> new TridentItem(p.durability(400));
      case 9 -> new Staff(p.durability(360));
      case 10 -> new SwordItem(Tiers.DIAMOND, 1, -1.4f, p);
      default -> new Item(p);
    };
  }

  static class Suit extends ArmorItem {
    final String family;

    Suit(String key, Type type, Item.Properties p) {
      super(ArmorMaterials.NETHERITE, type, p);
      family = key.split("_")[0];
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
      return "starling:textures/models/armor/"
          + family
          + "_layer_"
          + (slot == EquipmentSlot.LEGS ? 2 : 1)
          + ".png";
    }
  }

  static class Staff extends Item {
    Staff(Properties p) {
      super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
        Level level, Player player, InteractionHand hand) {
      var stack = player.getItemInHand(hand);
      if (player instanceof ServerPlayer sp) {
        var hit =
            net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                level,
                sp,
                sp.getEyePosition(),
                sp.getEyePosition().add(sp.getLookAngle().scale(14)),
                sp.getBoundingBox().expandTowards(sp.getLookAngle().scale(14)).inflate(1),
                e ->
                    e instanceof net.minecraft.world.entity.monster.Monster
                        && sp.hasLineOfSight(e));
        if (hit == null) return InteractionResultHolder.fail(stack);
        hit.getEntity()
            .hurt(
                sp.damageSources().indirectMagic(sp, sp),
                sp.hasEffect(MobEffects.NIGHT_VISION) ? 12 : 8);
        player.getCooldowns().addCooldown(this, 24);
        stack.hurtAndBreak(1, sp, v -> v.broadcastBreakEvent(hand));
      }
      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
  }

  static class RewardChest extends Block {
    final boolean legendary;

    RewardChest(Properties p, boolean legendary) {
      super(p);
      this.legendary = legendary;
    }

    @Override
    public InteractionResult use(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hit) {
      if (level.isClientSide) return InteractionResult.SUCCESS;
      if (!(player instanceof ServerPlayer sp)
          || !player.mayBuild()
          || !level.mayInteract(player, pos)
          || !level.getBlockState(pos).is(this)
          || !Content.ENABLED.get()) return InteractionResult.FAIL;
      var data = BattleData.get(sp);
      var account = data.account(sp);
      if (account.mail.size() >= 8192 || !level.removeBlock(pos, false))
        return InteractionResult.FAIL;
      account.mail.add(
          Rules.item(
              Rules.ITEMS.get(
                  legendary ? level.random.nextInt(22) : 30 + level.random.nextInt(20))));
      data.setDirty();
      data.deliver(sp);
      return InteractionResult.CONSUME;
    }
  }

  static class Elixir extends Item {
    final int n;

    Elixir(int n, Properties p) {
      super(
          p.stacksTo(16)
              .food(
                  new FoodProperties.Builder().nutrition(0).saturationMod(0).alwaysEat().build()));
      this.n = n;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      if (entity instanceof ServerPlayer sp && ENABLED.get()) {
        var data = BattleData.get(sp);
        var r = data.rules;
        if (sp.getCooldowns().isOnCooldown(this) || !BattleData.active(r)) return stack;
        if (n == 31) {
          data.account(sp)
              .progress(r, BattleData.now())
              .boost(r, r.boostPotionPercent, r.boostPotionSeconds, BattleData.now());
          data.setDirty();
        } else {
          MobEffect[] effects = {
            MobEffects.DAMAGE_BOOST,
            MobEffects.MOVEMENT_SPEED,
            MobEffects.DAMAGE_RESISTANCE,
            MobEffects.REGENERATION,
            MobEffects.LUCK,
            MobEffects.JUMP,
            MobEffects.DIG_SPEED,
            MobEffects.NIGHT_VISION
          };
          if (n == 40) {
            for (int i : r.masterEffects)
              sp.addEffect(
                  new MobEffectInstance(effects[i], 20 * r.effectDuration(n), r.effectPower(n)));
          } else
            sp.addEffect(
                new MobEffectInstance(effects[n - 32], 20 * r.effectDuration(n), r.effectPower(n)));
        }
        sp.getCooldowns().addCooldown(this, r.effectCooldown(n) * 20);
        if (!sp.getAbilities().instabuild) stack.shrink(1);
      }
      return stack;
    }
  }
}
