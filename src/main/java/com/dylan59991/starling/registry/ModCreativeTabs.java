package com.dylan59991.starling.registry;

import com.dylan59991.starling.Starling;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Starling.MOD_ID);

    public static final RegistryObject<CreativeModeTab> STARLING = TABS.register("starling",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.starling.starling"))
                    .icon(() -> new ItemStack(Items.NETHER_STAR))
                    .displayItems((parameters, output) -> {
                        // Une catégorie vide est masquée. Retirer cette entrée au premier contenu Starling.
                        output.accept(Items.NETHER_STAR, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                    })
                    .build());

    private ModCreativeTabs() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
