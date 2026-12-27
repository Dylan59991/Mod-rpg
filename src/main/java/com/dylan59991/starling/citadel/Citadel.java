package com.dylan59991.starling.citadel;

import com.dylan59991.starling.Starling;
import com.google.gson.reflect.TypeToken;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = Starling.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Citadel {
  public static final ResourceLocation ID = ResourceLocation.tryParse("starlingrpg:void_citadel");
  public static final ResourceKey<Level> VOID =
      ResourceKey.create(Registries.DIMENSION, ResourceLocation.tryParse("starlingrpg:void"));
  public static final List<String> BLOCKS = resourceFile("blocks"), ITEMS = resourceFile("items");

  private static List<String> resourceFile(String name) {
    try (var input =
        new java.io.InputStreamReader(
            Objects.requireNonNull(Citadel.class.getResourceAsStream("/citadel/" + name + ".json")),
            java.nio.charset.StandardCharsets.UTF_8)) {
      return List.copyOf(
          com.dylan59991.starling.battlepass.core.Rules.JSON.fromJson(
              input, new TypeToken<List<String>>() {}));
    } catch (java.io.IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private static final List<Block> blocks = new ArrayList<>();
  public static final List<Item> items = new ArrayList<>();
  public static final List<SoundEvent> sounds = new ArrayList<>();

  public static Block block(int id) {
    return blocks.get(id - 1);
  }

  public static int category(int n) {
    int i = 1;
    for (int limit : new int[] {10, 18, 24, 29, 35, 39, 43, 47}) if (n > limit) i++;
    return i;
  }

  public static int rarity(int n) {
    return n == 50
        ? 8
        : n == 43 || n == 49
            ? 7
            : n == 48 || n == 17 || n == 18 || n == 9
                ? 6
                : n <= 10 || n >= 19 && n <= 24
                    ? 5
                    : n == 30 ? 1 : n == 31 || n == 32 ? 2 : n >= 30 && n <= 38 || n >= 44 ? 3 : 4;
  }

  public static int price(int n) {
    return rarity(n) * rarity(n) * 2;
  }

  public static Item item(int id) {
    return items.get(id - 1);
  }

  public static ResourceLocation key(String name) {
    return ResourceLocation.tryParse("starling:" + name);
  }

  public static net.minecraft.network.chat.MutableComponent tr(String id, Object... args) {
    return Component.translatable("vc." + id, args);
  }

  public static final ForgeConfigSpec.IntValue CORRUPTION,
      COOLDOWN,
      CAP,
      PRICE,
      ACCESS,
      LOOT,
      RESPAWN;
  public static final List<ForgeConfigSpec.IntValue> HEALTH = new ArrayList<>(),
      PERIOD = new ArrayList<>();
  public static final ForgeConfigSpec.DoubleValue DAMAGE, REWARD;
  public static final ForgeConfigSpec.BooleanValue PROTECT;
  private static final ForgeConfigSpec SPEC;

  static {
    var b = new ForgeConfigSpec.Builder();
    CORRUPTION = b.defineInRange("corruptionSeconds", 30, 2, 3600);
    COOLDOWN = b.defineInRange("travelSeconds", 3, 1, 120);
    CAP = b.defineInRange("participants", 8, 1, 8);
    PRICE = b.defineInRange("merchantCost", 3, 1, 64);
    ACCESS = b.defineInRange("minimumExperienceLevel", 0, 0, 100);
    LOOT = b.defineInRange("extraLootPercent", 25, 0, 100);
    RESPAWN = b.defineInRange("bossCooldownSeconds", 300, 10, 86400);
    DAMAGE = b.defineInRange("damageScale", 1d, .1, 10);
    REWARD = b.defineInRange("rewardScale", 1d, .1, 10);
    PROTECT = b.define("protect", true);
    for (int hp : Atlas.HEALTH)
      HEALTH.add(b.defineInRange("health" + (HEALTH.size() + 1), hp, 20, 500000));
    for (int n : new int[] {1800, 7200, 21600, 43200, 86400, 604800})
      PERIOD.add(b.defineInRange("eventSeconds" + (PERIOD.size() + 1), n, 60, 2592000));
    SPEC = b.build();
  }

  @SubscribeEvent
  public static void config(FMLConstructModEvent e) {
    ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "starling-citadel.toml");
  }

  @SubscribeEvent
  public static void register(RegisterEvent e) {
    e.register(Registries.CHUNK_GENERATOR, h -> h.register(ID, VoidGenerator.CODEC));
    e.register(
        Registries.SOUND_EVENT,
        h -> {
          for (String n : List.of("void_ambient", "void_battle", "void_chime")) {
            var event = SoundEvent.createVariableRangeEvent(key(n));
            sounds.add(event);
            h.register(key(n), event);
          }
        });
    e.register(
        Registries.BLOCK,
        h -> {
          for (int i = 1; i <= BLOCKS.size(); i++) {
            var b = makeBlock(i);
            blocks.add(b);
            h.register(key(BLOCKS.get(i - 1)), b);
          }
        });
    e.register(
        Registries.ITEM,
        h -> {
          for (int i = 1; i <= BLOCKS.size(); i++)
            h.register(key(BLOCKS.get(i - 1)), new BlockItem(block(i), new Item.Properties()));
          for (int i = 1; i <= ITEMS.size(); i++) {
            var item = makeItem(i);
            items.add(item);
            h.register(key(ITEMS.get(i - 1)), item);
          }
        });
    e.register(
        Registries.CREATIVE_MODE_TAB,
        h ->
            h.register(
                key("void_citadel"),
                CreativeModeTab.builder()
                    .icon(() -> new ItemStack(item(40)))
                    .title(Component.translatable("itemGroup.starling.void"))
                    .displayItems(
                        (ctx, out) -> {
                          items.forEach(out::accept);
                          blocks.forEach(out::accept);
                        })
                    .build()));
  }

  private static Block makeBlock(int n) {
    var p =
        BlockBehaviour.Properties.copy(
                n == 43 ? Blocks.OAK_PLANKS : n == 41 ? Blocks.DIRT : Blocks.DEEPSLATE)
            .strength(n == 52 ? 25 : 4, n == 52 ? 1200 : 9);
    if (n >= 13 && n <= 20 || n >= 31 && n <= 37 || n == 40 || n == 50)
      p.lightLevel(s -> n == 14 || n == 31 ? 15 : 10);
    if (n == 4) return new SlabBlock(p);
    if (n == 5) return new StairBlock(() -> block(2).defaultBlockState(), p);
    if (n == 21 || n == 22 || n == 49) return new GlassBlock(p.noOcclusion());
    if (n >= 23 && n <= 34 || n == 38 || n == 39 || n == 45 || n == 46) {
      if (n == 45 || n == 46) p.noCollission();
      return new Ornament(n, p.noOcclusion());
    }
    return new Block(p);
  }

  private static class Ornament extends Block {
    private final VoxelShape outline;

    Ornament(int n, Properties p) {
      super(p);
      outline =
          switch (n) {
            case 23, 24, 25, 31, 45 -> box(2, 0, 2, 14, 16, 14);
            case 26 ->
                Shapes.or(
                    box(0, 0, 4, 3, 16, 12), box(13, 0, 4, 16, 16, 12), box(3, 12, 4, 13, 16, 12));
            case 27 -> box(0, 8, 0, 16, 16, 16);
            case 28, 29, 30, 46 -> box(0, 0, 5, 16, 16, 11);
            case 32, 34, 38 -> box(0, 0, 0, 16, 12, 16);
            default -> Shapes.block();
          };
    }

    public VoxelShape getShape(
        BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
      return outline == null ? Shapes.block() : outline;
    }
  }

  private static class VoidArmor extends ArmorItem {
    private final int id;

    VoidArmor(int n, ArmorItem.Type type, Item.Properties p) {
      super(ArmorMaterials.NETHERITE, type, p);
      id = n;
    }

    public String getArmorTexture(
        ItemStack stack,
        net.minecraft.world.entity.Entity entity,
        net.minecraft.world.entity.EquipmentSlot slot,
        String type) {
      return "starling:textures/models/armor/void_" + id + ".png";
    }
  }

  private static Item makeItem(int n) {
    var p = new Item.Properties().rarity(n >= 30 && n <= 35 ? Rarity.RARE : Rarity.EPIC);
    if (n >= 11 && n <= 18)
      return new VoidArmor(
          n,
          switch (n) {
            case 11 -> ArmorItem.Type.HELMET;
            case 13 -> ArmorItem.Type.LEGGINGS;
            case 14 -> ArmorItem.Type.BOOTS;
            default -> ArmorItem.Type.CHESTPLATE;
          },
          p);
    return switch (n) {
      case 1, 2, 3, 6, 8, 9, 10 ->
          new SwordItem(
              Tiers.NETHERITE,
              n == 6 ? 10 : n == 8 ? 3 : 4 + n % 4,
              n == 6 ? -3.2f : n == 8 ? -1.5f : -2.3f,
              p);
      case 4 -> new BowItem(p.durability(1200));
      case 5 -> new TridentItem(p.durability(1200));
      case 7, 37 -> new AxeItem(Tiers.NETHERITE, n == 7 ? 8 : 6, -3, p);
      case 36 -> new PickaxeItem(Tiers.NETHERITE, 3, -2.8f, p);
      case 38 -> new ShovelItem(Tiers.NETHERITE, 3, -2.9f, p);
      default -> new Item(n >= 30 && n <= 35 || n >= 44 && n <= 47 ? p : p.stacksTo(1));
    };
  }
}
