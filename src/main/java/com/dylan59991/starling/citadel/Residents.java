package com.dylan59991.starling.citadel;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = "starling", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Residents {
  public static final List<EntityType<Resident>> TYPES = new ArrayList<>();

  @SubscribeEvent
  public static void register(RegisterEvent e) {
    e.register(
        Registries.ENTITY_TYPE,
        h -> {
          for (int i = 1; i <= 30; i++) {
            int role = i <= 12 ? -i : i - 12;
            String id = "void_" + (role < 0 ? "npc_" + i : "enemy_" + role);
            float scale = scale(role);
            var type =
                EntityType.Builder.<Resident>of(
                        (t, l) -> new Resident(t, l, role),
                        role < 0 ? MobCategory.MISC : MobCategory.MONSTER)
                    .sized(.65f * scale, 1.9f * scale)
                    .clientTrackingRange(9)
                    .build("starling:" + id);
            TYPES.add(type);
            h.register(Citadel.key(id), type);
          }
        });
  }

  public static float scale(int role) {
    return role < 0 ? 1 : role == 6 ? 2.8f : role <= 6 ? 2.1f : role <= 14 ? 1.45f : 1;
  }

  @SubscribeEvent
  public static void attributes(EntityAttributeCreationEvent e) {
    for (var type : TYPES) e.put(type, Resident.stats().build());
  }
}
