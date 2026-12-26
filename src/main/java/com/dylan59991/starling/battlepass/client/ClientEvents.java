package com.dylan59991.starling.battlepass.client;

import com.dylan59991.starling.Starling;
import com.dylan59991.starling.battlepass.Content;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Starling.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
  @SubscribeEvent
  public static void tooltip(ItemTooltipEvent e) {
    int index = Content.ITEMS.indexOf(e.getItemStack().getItem());
    if (index < 0) return;
    e.getToolTip()
        .add(
            Component.literal("Starling BattlePass • " + (index + 1) + "/50")
                .withStyle(s -> s.withColor(0xe4b65d)));
    e.getToolTip()
        .add(
            Component.translatable(
                    "bp."
                        + (index < 10
                            ? "combat"
                            : index < 22
                                ? "suit"
                                : index < 28
                                    ? "block"
                                    : index < 30 ? "chest" : index < 40 ? "potion" : "resource"))
                .withStyle(s -> s.withColor(0xc791ff)));
  }
}
