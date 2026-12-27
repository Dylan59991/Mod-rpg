package com.dylan59991.starling.battlepass.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/** Independent pieces of the BattlePass skin, in the screen's virtual coordinates. */
public final class PassArt {
  private static final Style COURT =
      Style.EMPTY.withFont(ResourceLocation.tryParse("starling:court"));
  private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

  private PassArt() {}

  public static void sprite(GuiGraphics g, String name, int x, int y, int w, int h) {
    image(
        g,
        TEXTURES.computeIfAbsent(
            name, n -> ResourceLocation.tryParse("starling:textures/gui/pass/" + n + ".png")),
        x,
        y,
        w,
        h);
  }

  public static void image(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h) {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    g.blit(id, x, y, w, h, 0, 0, 1, 1, 1, 1);
    RenderSystem.disableBlend();
  }

  // The bitmap face has a 43 px em. Align the baseline, then constrain long translations.
  public static void text(
      GuiGraphics g,
      Font font,
      String value,
      int x,
      int y,
      int width,
      int size,
      int tint,
      boolean centered) {
    if (value.isEmpty() || width <= 0) return;
    var line = Component.literal(value).setStyle(COURT);
    int advance = font.width(line);
    float s = Math.min(size / 43f, width / (float) Math.max(1, advance));
    var pose = g.pose();
    pose.pushPose();
    pose.translate(x + (centered ? (width - advance * s) / 2 : 0), y + size * .5f + 8 * s, 0);
    pose.scale(s, Math.max(s, size / 52f), 1);
    g.drawString(font, line, 2, 3, 0xff0c0408, false);
    g.drawString(font, line, 0, 0, tint, false);
    pose.popPose();
  }
}
