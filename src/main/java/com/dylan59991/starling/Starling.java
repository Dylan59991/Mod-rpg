package com.dylan59991.starling;

import com.dylan59991.starling.registry.ModCreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Starling.MOD_ID)
public final class Starling {
    public static final String MOD_ID = "starling";

    public Starling(FMLJavaModLoadingContext context) {
        ModCreativeTabs.register(context.getModEventBus());
    }
}
