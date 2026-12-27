package com.dylan59991.starling.citadel;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

/** Morvanna's enchantments can only be obtained through her service. */
@Mod.EventBusSubscriber(modid = "starling", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class VoidEnchantments extends Enchantment {
  static final VoidEnchantments EDGE =
      new VoidEnchantments(EnchantmentCategory.WEAPON, EquipmentSlot.MAINHAND);
  static final VoidEnchantments WARD =
      new VoidEnchantments(EnchantmentCategory.ARMOR_CHEST, EquipmentSlot.CHEST);

  private VoidEnchantments(EnchantmentCategory category, EquipmentSlot slot) {
    super(Rarity.VERY_RARE, category, new EquipmentSlot[] {slot});
  }

  @SubscribeEvent
  public static void register(RegisterEvent e) {
    e.register(
        Registries.ENCHANTMENT,
        h -> {
          h.register(Citadel.key("rift_edge"), EDGE);
          h.register(Citadel.key("void_ward"), WARD);
        });
  }

  @Override
  public int getMaxLevel() {
    return 3;
  }

  @Override
  public boolean isDiscoverable() {
    return false;
  }

  @Override
  public boolean isTradeable() {
    return false;
  }

  @Override
  public boolean isTreasureOnly() {
    return true;
  }

  @Override
  public boolean isAllowedOnBooks() {
    return false;
  }

  /** Upgrade the actual stored level without duplicating NBT entries or dropping unrelated tags. */
  static void upgrade(ItemStack gear, Enchantment enchantment) {
    var tags = gear.getEnchantmentTags();
    var key = EnchantmentHelper.getEnchantmentId(enchantment);
    int level = gear.getEnchantmentLevel(enchantment) + 1;
    boolean found = false;
    for (int i = tags.size() - 1; i >= 0; i--) {
      var tag = tags.getCompound(i);
      if (!key.equals(EnchantmentHelper.getEnchantmentId(tag))) continue;
      if (found) tags.remove(i);
      else EnchantmentHelper.setEnchantmentLevel(tag, level);
      found = true;
    }
    if (!found) gear.enchant(enchantment, level);
  }
}
