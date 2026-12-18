package wtf.tatp.meowtils.core;

import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldSettings.GameType;
import org.lwjgl.opengl.GL11;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.icons.impl.BadgeIcon;
import wtf.tatp.meowtils.module.utility.Tweaks;

public final class BadgeRenderer {
   private static final int FONT_SIZE = 8;
   private static final float NAMETAG_SCALE = 0.02666667F;
   private static final int HEAD_WIDTH = 9;
   private static ResourceLocation texture;
   private static boolean loaded;
   private static boolean inTab;
   private static boolean rect;
   private static int rectX;
   private static int rectY;
   private static boolean entry;
   private static int entryColor;
   private static float entryAlpha;
   private static boolean textPath;
   private static Entity labelEntity;
   private static boolean inSneakName;

   public static void beginNametag(Entity entity) {
      labelEntity = entity;
   }

   public static String nametagText(String s) {
      Entity entity = labelEntity;
      labelEntity = null;
      if (entity instanceof EntityPlayer && hasBadgeSlot(s)) {
         EntityPlayer player = (EntityPlayer)entity;
         return BadgeIcon.hiddenInNametag(player) && BadgeIcon.getColor(player.getGameProfile()) != -2 ? removeSlot(s) : s;
      } else {
         return s;
      }
   }

   public static void beginSneakName(Entity entity) {
      inSneakName = entity instanceof EntityPlayer && entity.isSneaking() && BadgeIcon.getColor(((EntityPlayer)entity).getGameProfile()) != -2;
   }

   public static void endSneakName() {
      inSneakName = false;
   }

   public static String sneakNameText(String text) {
      return inSneakName && hasBadgeSlot(text) ? removeSlot(text) : text;
   }

   private static String removeSlot(String s) {
      int end = -1;

      for(int i = 0; i < s.length(); ++i) {
         char c = s.charAt(i);
         if (c == 167) {
            ++i;
         } else {
            if (c != ' ') {
               break;
            }

            end = i;
         }
      }

      StringBuilder result = new StringBuilder(s);
      int removed = 0;

      for(int i = end; i >= 0 && removed < "   ".length(); --i) {
         if (result.charAt(i) == ' ' && (i == 0 || result.charAt(i - 1) != 167)) {
            result.deleteCharAt(i);
            ++removed;
         }
      }

      return result.toString();
   }

   public static void renderNametag(Entity entity, String str, double x, double y, double z, int maxDistance) {
      if (entity instanceof EntityPlayer && !BadgeIcon.hiddenInNametag((EntityPlayer)entity)) {
         Minecraft mc = Minecraft.getMinecraft();
         RenderManager rm = mc.getRenderManager();
         EntityPlayer player = (EntityPlayer)entity;
         if (!hasBadgeSlot(str)) {
            return;
         }

         int color = BadgeIcon.getColor(player.getGameProfile());
         if (color == -2) {
            return;
         }

         if (rm.livingPlayer == null || entity.getDistanceSqToEntity(rm.livingPlayer) > (double)(maxDistance * maxDistance)) {
            return;
         }

         int left = -mc.fontRendererObj.getStringWidth(str) / 2 + slotOffset(str);
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)x, (float)y + entity.height + 0.5F, (float)z);
         GlStateManager.rotate(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(fixedNametagRotation(mc) ? -rm.playerViewX : rm.playerViewX, 1.0F, 0.0F, 0.0F);
         GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
         GlStateManager.disableLighting();
         GlStateManager.depthMask(false);
         GlStateManager.disableDepth();
         drawBadge(left, 0, color, 0.1254902F);
         GlStateManager.enableDepth();
         GlStateManager.depthMask(true);
         drawBadge(left, 0, color, 1.0F);
         GlStateManager.enableLighting();
         GlStateManager.popMatrix();
      }

   }

   private static boolean fixedNametagRotation(Minecraft mc) {
      if (mc.gameSettings.thirdPersonView == 2 && MappingEnvironment.isBadlion()) {
         Tweaks t = (Tweaks)Module.get(Tweaks.class);
         return !t.enabled || !t.fixNametagRotation;
      } else {
         return false;
      }
   }

   public static void beginTab() {
      inTab = true;
      rect = false;
      entry = false;
   }

   public static void endTab() {
      inTab = false;
      rect = false;
      entry = false;
   }

   public static void onRect(int left, int top) {
      if (inTab) {
         rectX = left;
         rectY = top;
         rect = true;
      }
   }

   public static void onTabName(NetworkPlayerInfo info, String name) {
      if (inTab && rect) {
         rect = false;
         entry = false;
         if (hasBadgeSlot(name)) {
            int color = BadgeIcon.getColor(info.getGameProfile());
            if (color != -2) {
               float alpha = info.getGameType() == GameType.SPECTATOR ? 0.5647059F : 1.0F;
               entryColor = color;
               entryAlpha = alpha;
               entry = true;
               if (!textPath) {
                  Minecraft mc = Minecraft.getMinecraft();
                  boolean heads = mc.isIntegratedServerRunning() || mc.getNetHandler().getNetworkManager().getIsencrypted();
                  drawBadge(rectX + (heads ? 9 : 0) + slotOffset(name), rectY, color, alpha);
               }

            }
         }
      }
   }

   public static void onTabText(String text, float x, float y, boolean shadow) {
      if (inTab && entry && !shadow) {
         if (hasBadgeSlot(text)) {
            entry = false;
            textPath = true;
            drawBadge((int)x + slotOffset(text), (int)y, entryColor, entryAlpha);
         }
      }
   }

   private static int slotOffset(String text) {
      String withoutFormatting = EnumChatFormatting.getTextWithoutFormattingCodes(text);

      int spaces;
      for(spaces = 0; spaces < withoutFormatting.length() && withoutFormatting.charAt(spaces) == ' '; ++spaces) {
      }

      int extra = spaces - "   ".length();
      return extra > 0 ? extra * Minecraft.getMinecraft().fontRendererObj.getCharWidth(' ') : 0;
   }

   private static boolean hasBadgeSlot(String text) {
      return text != null && EnumChatFormatting.getTextWithoutFormattingCodes(text).startsWith("   ");
   }

   private static void drawBadge(int x, int y, int rgb, float alpha) {
      ResourceLocation resourceLocation = texture();
      if (resourceLocation != null) {
         boolean blend = GL11.glIsEnabled(3042);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.color((float)(rgb >> 16 & 255) / 255.0F, (float)(rgb >> 8 & 255) / 255.0F, (float)(rgb & 255) / 255.0F, alpha);
         Minecraft.getMinecraft().getTextureManager().bindTexture(resourceLocation);
         Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F, 8, 8, 8.0F, 8.0F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (!blend) {
            GlStateManager.disableBlend();
         }

      }
   }

   private static ResourceLocation texture() {
      if (loaded) {
         return texture;
      } else {
         loaded = true;

         try (InputStream in = BadgeRenderer.class.getResourceAsStream("/meowtils/badge/meowtils.png")) {
            if (in != null) {
               DynamicTexture dynamicTexture = new DynamicTexture(ImageIO.read(in));
               GlStateManager.bindTexture(dynamicTexture.getGlTextureId());
               GL11.glTexParameteri(3553, 10241, 9729);
               GL11.glTexParameteri(3553, 10240, 9729);
               texture = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("meowtils_badge", dynamicTexture);
               return texture;
            }
            return null;
         } catch (Exception var15) {
            Meowtils.error("Failed to load badge texture: " + var15);
            return texture;
         }
      }
   }
}
