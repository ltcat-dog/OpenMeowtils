package wtf.tatp.meowtils.util;

import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockSlab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import org.lwjgl.opengl.GL11;
import wtf.tatp.meowtils.reflect.reflections.ReflectMinecraft;

public class Render {
   private static boolean blockState = false;

   public static void drawSlotBackground(int x, int y, int color) {
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableLighting();
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldrenderer = tessellator.getWorldRenderer();
      worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
      worldrenderer.pos((double)x, (double)(y + 16), 0.0D).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255).endVertex();
      worldrenderer.pos((double)(x + 16), (double)(y + 16), 0.0D).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255).endVertex();
      worldrenderer.pos((double)(x + 16), (double)y, 0.0D).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255).endVertex();
      worldrenderer.pos((double)x, (double)y, 0.0D).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
   }

   public static void drawBlockBox(AxisAlignedBB box, BlockPos pos, boolean fill, Color fillColor, boolean outline, Color outlineColor, double expandX, double expandY, double expandZ) {
      Minecraft mc = Minecraft.getMinecraft();
      if (pos != null) {
         Block block = mc.theWorld.getBlockState(pos).getBlock();
         if (block instanceof BlockChest) {
            box = box.expand(-0.05D, -0.05D, -0.05D);
         }

         if (block instanceof BlockBed) {
            box = box.expand(0.0D, -0.4D, 0.0D);
         }

         if (block instanceof BlockSlab) {
            box = box.expand(0.0D, -0.25D, 0.0D);
         }
      }

      double x = mc.getRenderManager().viewerPosX;
      double y = mc.getRenderManager().viewerPosY;
      double z = mc.getRenderManager().viewerPosZ;
      AxisAlignedBB bb = box.expand(expandX, expandY, expandZ).offset(-x, -y, -z);
      GlStateManager.pushMatrix();
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableDepth();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      float r;
      float g;
      float b;
      float a;
      if (fill) {
         r = (float)fillColor.getRed() / 255.0F;
         g = (float)fillColor.getGreen() / 255.0F;
         b = (float)fillColor.getBlue() / 255.0F;
         a = (float)fillColor.getAlpha() / 255.0F;
         Tessellator tess = Tessellator.getInstance();
         WorldRenderer wr = tess.getWorldRenderer();
         GlStateManager.color(r, g, b, a);
         wr.begin(7, DefaultVertexFormats.POSITION);
         wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
         wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
         wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
         wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
         wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
         wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
         wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
         wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
         wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
         wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
         wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
         tess.draw();
      }

      if (outline) {
         r = (float)outlineColor.getRed() / 255.0F;
         g = (float)outlineColor.getGreen() / 255.0F;
         b = (float)outlineColor.getBlue() / 255.0F;
         a = (float)outlineColor.getAlpha() / 255.0F;
         GlStateManager.color(r, g, b, a);
         RenderGlobal.drawSelectionBoundingBox(bb);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }

      GlStateManager.enableDepth();
      GlStateManager.disableBlend();
      GlStateManager.enableTexture2D();
      GlStateManager.popMatrix();
   }

   public static void drawEntityBox(Entity entity, boolean is3D, boolean fill, Color fillColor, boolean outline, Color outlineColor, double expandX, double expandY, double expandZ, boolean depth) {
      Minecraft mc = Minecraft.getMinecraft();
      float partialTicks = ReflectMinecraft.INSTANCE.getTimer(mc).renderPartialTicks;
      double dx = mc.getRenderManager().viewerPosX;
      double dy = mc.getRenderManager().viewerPosY;
      double dz = mc.getRenderManager().viewerPosZ;
      double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)partialTicks;
      double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)partialTicks;
      double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)partialTicks;
      AxisAlignedBB bb = entity.getEntityBoundingBox().offset(-entity.posX, -entity.posY, -entity.posZ).offset(x - dx, y - dy, z - dz).expand(expandX, expandY, expandZ);
      float fillRed = (float)fillColor.getRed() / 255.0F;
      float fillGreen = (float)fillColor.getGreen() / 255.0F;
      float fillBlue = (float)fillColor.getBlue() / 255.0F;
      float fillAlpha = (float)fillColor.getAlpha() / 255.0F;
      float outlineRed = (float)outlineColor.getRed() / 255.0F;
      float outlineGreen = (float)outlineColor.getGreen() / 255.0F;
      float outlineBlue = (float)outlineColor.getBlue() / 255.0F;
      float outlineAlpha = (float)outlineColor.getAlpha() / 255.0F;
      GlStateManager.pushMatrix();
      GlStateManager.disableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.disableCull();
      GlStateManager.disableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.depthMask(false);
      if (!depth) {
         GlStateManager.disableDepth();
      }

      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      if (is3D) {
         Tessellator tess = Tessellator.getInstance();
         WorldRenderer wr = tess.getWorldRenderer();
         if (fill) {
            GlStateManager.color(fillRed, fillGreen, fillBlue, fillAlpha);
            wr.begin(7, DefaultVertexFormats.POSITION);
            wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
            tess.draw();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }

         if (outline) {
            GlStateManager.color(outlineRed, outlineGreen, outlineBlue, outlineAlpha);
            GL11.glLineWidth(1.5F);
            wr.begin(1, DefaultVertexFormats.POSITION);
            wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
            wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
            wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
            tess.draw();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }
      } else {
         float width = (float)((bb.maxX - bb.minX) / 2.0D);
         float height = (float)((bb.maxY - bb.minY) / 2.0D);
         GlStateManager.translate(x - dx, y - dy + (double)height, z - dz);
         GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
         if (fill) {
            GlStateManager.color(fillRed, fillGreen, fillBlue, fillAlpha * 0.5F);
            GL11.glBegin(7);
            GL11.glVertex3f(-width, height, 0.0F);
            GL11.glVertex3f(width, height, 0.0F);
            GL11.glVertex3f(width, -height, 0.0F);
            GL11.glVertex3f(-width, -height, 0.0F);
            GL11.glEnd();
         }

         GlStateManager.color(outlineRed, outlineGreen, outlineBlue, 1.0F);
         GL11.glLineWidth(1.5F);
         GL11.glBegin(2);
         GL11.glVertex3f(-width, height, 0.0F);
         GL11.glVertex3f(width, height, 0.0F);
         GL11.glVertex3f(width, -height, 0.0F);
         GL11.glVertex3f(-width, -height, 0.0F);
         GL11.glEnd();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (!depth) {
         GlStateManager.enableDepth();
      }

      GlStateManager.depthMask(true);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableCull();
      GlStateManager.enableTexture2D();
      GL11.glLineWidth(1.0F);
      GlStateManager.popMatrix();
   }

   public static void drawRectFloat(float x1, float y1, float x2, float y2, int color) {
      float a = (float)(color >> 24 & 255) / 255.0F;
      float r = (float)(color >> 16 & 255) / 255.0F;
      float g = (float)(color >> 8 & 255) / 255.0F;
      float b = (float)(color & 255) / 255.0F;
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer wr = tessellator.getWorldRenderer();
      GlStateManager.color(r, g, b, a);
      wr.begin(7, DefaultVertexFormats.POSITION);
      wr.pos((double)x1, (double)y2, 0.0D).endVertex();
      wr.pos((double)x2, (double)y2, 0.0D).endVertex();
      wr.pos((double)x2, (double)y1, 0.0D).endVertex();
      wr.pos((double)x1, (double)y1, 0.0D).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void drawItemIcon(ItemStack stack, float x, float y, float scale) {
      Minecraft mc = Minecraft.getMinecraft();
      if (stack != null) {
         GlStateManager.pushMatrix();
         GlStateManager.translate(x, y, 0.0F);
         GlStateManager.scale(scale, scale, scale);
         GlStateManager.enableRescaleNormal();
         RenderHelper.enableGUIStandardItemLighting();
         mc.getRenderItem().renderItemAndEffectIntoGUI(stack, 0, 0);
         mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, stack, 0, 0, (String)null);
         RenderHelper.disableStandardItemLighting();
         GlStateManager.disableRescaleNormal();
         GlStateManager.popMatrix();
      }
   }

   public static void drawArrow(float x, float y, float angle, float scale, int color) {
      float a = (float)(color >> 24 & 255) / 255.0F;
      float r = (float)(color >> 16 & 255) / 255.0F;
      float g = (float)(color >> 8 & 255) / 255.0F;
      float b = (float)(color & 255) / 255.0F;
      float halfWidth = scale * 0.45F;
      GlStateManager.pushMatrix();
      GlStateManager.translate(x, y, 0.0F);
      GlStateManager.rotate(angle, 0.0F, 0.0F, 1.0F);
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.color(r, g, b, a);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer wr = tessellator.getWorldRenderer();
      wr.begin(4, DefaultVertexFormats.POSITION);
      wr.pos(0.0D, (double)(-scale / 2.0F), 0.0D).endVertex();
      wr.pos((double)(-halfWidth), (double)(scale / 2.0F), 0.0D).endVertex();
      wr.pos((double)halfWidth, (double)(scale / 2.0F), 0.0D).endVertex();
      tessellator.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public static boolean isBlocking() {
      return blockState;
   }

   public static void setBlocking(boolean state) {
      blockState = state;
   }

   /** @deprecated */
   @Deprecated
   public static void renderItemIcon(ItemStack stack, float x, float y, float scale) {
      drawItemIcon(stack, x, y, scale);
   }

   /** @deprecated */
   @Deprecated
   public static void drawEntityBox(Entity entity, boolean is3D, boolean fill, Color fillColor, boolean outline, Color outlineColor, double expandX, double expandY, double expandZ) {
      drawEntityBox(entity, is3D, fill, fillColor, outline, outlineColor, expandX, expandY, expandZ, false);
   }
}
