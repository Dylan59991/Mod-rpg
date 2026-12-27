package com.dylan59991.starling.citadel.client;

import com.dylan59991.starling.citadel.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.*;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
    modid = "starling",
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.MOD)
public final class VoidClient {
  static final KeyMapping KEY =
      new KeyMapping("key.starling.void", GLFW.GLFW_KEY_K, "key.categories.misc");

  @SubscribeEvent
  public static void keys(RegisterKeyMappingsEvent e) {
    e.register(KEY);
  }

  @SubscribeEvent
  public static void hud(RegisterGuiOverlaysEvent e) {
    e.registerAboveAll(
        "void_corruption",
        (gui, g, dt, w, h) -> {
          int n = VoidScreen.amount;
          if (n < 0 || Minecraft.getInstance().options.hideGui) return;
          int x = w - 116;
          g.fill(x, 7, x + 110, 26, 0xcc170921);
          g.fill(x + 5, 20, x + 105, 23, 0xff412352);
          g.fill(x + 5, 20, x + 5 + n, 23, n >= 80 ? 0xfff14265 : 0xffc55aff);
          g.drawString(
              Minecraft.getInstance().font,
              Citadel.tr("corruption").append(" " + n + " %"),
              x + 5,
              10,
              0xffefb5ff);
        });
  }

  @Mod.EventBusSubscriber(modid = "starling", value = Dist.CLIENT)
  public static class Input {
    @SubscribeEvent
    public static void tooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent e) {
      int n = Citadel.items.indexOf(e.getItemStack().getItem()) + 1;
      if (n == 0) return;
      e.getToolTip()
          .add(
              Citadel.tr("rare" + Citadel.rarity(n))
                  .append("   •   " + n + " / 50   •   BattlePass")
                  .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
      e.getToolTip().add(Citadel.tr("detail" + n).withStyle(net.minecraft.ChatFormatting.GRAY));
      e.getToolTip()
          .add(
              Citadel.tr("use" + Citadel.category(n))
                  .append("   •   ")
                  .append(Citadel.tr("value"))
                  .append(" " + Citadel.price(n)));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
      if (e.phase != TickEvent.Phase.END) return;
      if (Minecraft.getInstance().level == null) VoidScreen.amount = -1;
      else if (KEY.consumeClick() && Minecraft.getInstance().screen == null)
        VoidWire.send("open", 0, 0);
    }
  }

  @SubscribeEvent
  public static void render(EntityRenderersEvent.RegisterRenderers e) {
    for (int i = 0; i < Residents.TYPES.size(); i++) {
      int n = i + 1;
      e.registerEntityRenderer(Residents.TYPES.get(i), ctx -> new Figure(ctx, n));
    }
  }

  private static class Figure extends MobRenderer<Resident, HumanoidModel<Resident>> {
    final ResourceLocation texture;

    Figure(EntityRendererProvider.Context ctx, int n) {
      super(ctx, new HumanoidModel<>(mesh(n)), .45f);
      texture = Citadel.key("textures/entity/void/r" + n + ".png");
    }

    public ResourceLocation getTextureLocation(Resident r) {
      return texture;
    }

    protected void scale(Resident r, PoseStack pose, float dt) {
      float s = Residents.scale(r.role);
      pose.scale(s, s, s);
    }

    static ModelPart mesh(int n) {
      var m = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
      var head = m.getRoot().getChild("head");
      var body = m.getRoot().getChild("body");
      for (int s : new int[] {-1, 1}) {
        if (n > 12 || n == 1 || n == 6 || n == 9)
          head.addOrReplaceChild(
              "horn" + s,
              CubeListBuilder.create().texOffs(18, 19).addBox(-1, -3 - n % 4, -1, 2, 4 + n % 4, 2),
              PartPose.offsetAndRotation(3 * s, -7, 0, .2f, 0, s * .38f));
        if (n == 15 || n == 18 || n == 25 || n == 4)
          body.addOrReplaceChild(
              "wing" + s,
              CubeListBuilder.create().texOffs(16, 18).addBox(s < 0 ? -10 : 0, -6, 0, 10, 12, 1),
              PartPose.offsetAndRotation(3 * s, 4, 2, .1f, -s * .55f, -s * .45f));
        if (n == 20 || n == 25)
          for (int i = 0; i < 4; i++)
            body.addOrReplaceChild(
                "limb" + s + i,
                CubeListBuilder.create().texOffs(0, 20).addBox(s < 0 ? -12 : 0, 0, 0, 12, 2, 2),
                PartPose.offsetAndRotation(s * 3, 3 + i * 2, 0, 0, s * (i - 2) * .6f, s * .38f));
      }
      if (n == 10 || n == 7)
        head.addOrReplaceChild(
            "brim",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-7, -8, -7, 14, 1, 14)
                .addBox(-3, -13, -3, 6, 5, 6),
            PartPose.ZERO);
      if (n <= 12 || n == 17)
        body.addOrReplaceChild(
            "mantle",
            CubeListBuilder.create().texOffs(18, 17).addBox(-5, 0, 2, 10, 18, 1),
            PartPose.rotation(.16f, 0, 0));
      return LayerDefinition.create(m, 64, 64).bakeRoot();
    }
  }
}
