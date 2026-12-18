package wtf.tatp.meowtils.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.ExpandComponent;
import wtf.tatp.meowtils.gui.hudeditor.HudEditor;
import wtf.tatp.meowtils.gui.values.BindValue;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.TextureManager;
import wtf.tatp.meowtils.module.meowtils.GUI;
import wtf.tatp.meowtils.util.ColorUtil;

public class GuiUtil {
   private static final ResourceLocation SUB_COMPONENT_BACKGROUND = TextureManager.get("textures/gui/sub_component_background.png");
   private static final ResourceLocation SUB_COMPONENT_BACKGROUND_BOTTOM = TextureManager.get("textures/gui/sub_component_background_bottom.png");
   private static final ResourceLocation SUB_COMPONENT_BACKGROUND_LAST = TextureManager.get("textures/gui/sub_component_background_last.png");
   private static final ResourceLocation SUB_COMPONENT_BACKGROUND_TOP = TextureManager.get("textures/gui/sub_component_background_top.png");
   private static final ResourceLocation SUB_COMPONENT_BACKGROUND_ONLY = TextureManager.get("textures/gui/sub_component_background_only.png");
   private static final ResourceLocation SUB_COMPONENT_BACKGROUND_ONLY_LAST = TextureManager.get("textures/gui/sub_component_background_only_last.png");
   private static final ResourceLocation EXPANDED_BACKGROUND = TextureManager.get("textures/gui/expandpart/expand_background.png");
   private static final ResourceLocation EXPANDED_BACKGROUND_LAST = TextureManager.get("textures/gui/expandpart/expand_background_last.png");
   private static final ResourceLocation COLOR_KNOB = TextureManager.get("textures/gui/colorpart/color_button.png");
   public static final float BASE_PIXELS = 3.0F;
   public static final int ASSET_WIDTH = 90;
   public static final int ASSET_HEIGHT = 20;
   public static final int FRAME_WIDTH = 100;
   public static final int CONTENT_OFFSET = 11;
   public static final int MODULE_HEIGHT = 15;
   public static final int COMPONENT_HEIGHT = 12;
   public static final int MAX_VISIBLE_MODULES = 16;
   public static final int VIEWPORT_HEIGHT = 240;
   public static final int COMPONENT_CLIP_BOTTOM = 6;
   public static final int CONTENT_HIT_WIDTH = 86;
   public static final int COMPONENT_X = -1;
   public static final int COMPONENT_Y = 4;
   public static final int COMPONENT_WIDTH = 83;
   public static final int COMPONENT_TEXT_X = 2;
   public static final int COMPONENT_TEXT_Y = 12;
   public static final float COMPONENT_TEXT_SCALE = 5.0F;
   public static final int COLOR_TRACK_X = 3;
   public static final int COLOR_TRACK_WIDTH = 75;
   public static final int COLOR_BUTTON_Y = 8;
   public static final int COLOR_BUTTON_SIZE = 8;
   public static final float MODULE_LAST_BOTTOM = 15.0F;
   public static final float COMPONENT_LAST_BOTTOM = 14.333333F;
   public static final float CUTOFF_HEIGHT = 2.3333333F;
   public static final int SCROLLBAR_X = 81;
   public static final int SCROLLBAR_WIDTH = 1;
   public static final int SCROLLBAR_MIN_LENGTH = 8;
   public static final int SCROLLBAR_INSET = 2;
   private static Framebuffer guiBuffer;
   private static boolean buffered;
   private static int bufferMultiple = 1;
   private static float pixelsPerUnit = 3.0F;
   private static float targetPixelsPerUnit = 3.0F;
   private static int targetWidth;
   private static int targetHeight;
   private static final int PASS_ALL = 0;
   private static final int PASS_GEOMETRY = 1;
   private static final int PASS_TEXT = 2;
   private static int pass = 0;

   public static float customGuiScale() {
      Minecraft mc = Minecraft.getMinecraft();
      String var1 = ((GUI)Module.get(GUI.class)).scale;
      byte var2 = -1;
      switch(var1.hashCode()) {
      case -1955878649:
         if (var1.equals("Normal")) {
            var2 = 3;
         }
         break;
      case 2052559:
         if (var1.equals("Auto")) {
            var2 = 0;
         }
         break;
      case 2260683:
         if (var1.equals("Huge")) {
            var2 = 5;
         }
         break;
      case 2606880:
         if (var1.equals("Tiny")) {
            var2 = 1;
         }
         break;
      case 73190171:
         if (var1.equals("Large")) {
            var2 = 4;
         }
         break;
      case 79996135:
         if (var1.equals("Small")) {
            var2 = 2;
         }
      }

      switch(var2) {
      case 0:
         return (float)mc.displayWidth / 1920.0F;
      case 1:
         return 0.8F;
      case 2:
         return 0.9F;
      case 3:
         return 1.0F;
      case 4:
         return 1.1F;
      case 5:
         return 1.2F;
      default:
         return 1.0F;
      }
   }

   public static float displayPixelsPerUnit() {
      return 3.0F * customGuiScale();
   }

   public static float pixelsPerUnit() {
      return pixelsPerUnit;
   }

   public static float getScale() {
      ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
      return displayPixelsPerUnit() / (float)sr.getScaleFactor();
   }

   public static float snap(float units) {
      float pixels = pixelsPerUnit();
      return (float)Math.round(units * pixels) / pixels;
   }

   public static float snapLength(float units) {
      float pixels = pixelsPerUnit();
      return (float)Math.max(1, Math.round(units * pixels)) / pixels;
   }

   public static void beginGuiRender() {
      Minecraft mc = Minecraft.getMinecraft();
      float scale = customGuiScale();
      buffered = scale != 1.0F && OpenGlHelper.isFramebufferEnabled();
      pass = 0;
      GlStateManager.pushMatrix();
      if (!buffered) {
         bufferMultiple = 1;
         pixelsPerUnit = displayPixelsPerUnit();
         setScreenTarget();
         GlStateManager.scale(getScale(), getScale(), 1.0F);
      } else {
         bufferMultiple = Math.max(1, (int)Math.floor((double)(scale + 0.001F)));
         pixelsPerUnit = 3.0F * (float)bufferMultiple;
         int width = (int)Math.ceil((double)((float)(mc.displayWidth * bufferMultiple) / scale));
         int height = (int)Math.ceil((double)((float)(mc.displayHeight * bufferMultiple) / scale));
         if (guiBuffer == null) {
            guiBuffer = new Framebuffer(width, height, false);
            guiBuffer.setFramebufferFilter(9729);
         } else if (guiBuffer.framebufferWidth != width || guiBuffer.framebufferHeight != height) {
            guiBuffer.createBindFramebuffer(width, height);
            guiBuffer.setFramebufferFilter(9729);
         }

         guiBuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   public static void renderLayer(Runnable layer) {
      Minecraft mc = Minecraft.getMinecraft();
      if (!buffered) {
         layer.run();
      } else {
         guiBuffer.framebufferClear();
         guiBuffer.bindFramebuffer(true);
         targetPixelsPerUnit = pixelsPerUnit;
         targetWidth = guiBuffer.framebufferWidth;
         targetHeight = guiBuffer.framebufferHeight;
         GL11.glMatrixMode(5889);
         GlStateManager.pushMatrix();
         GlStateManager.loadIdentity();
         GlStateManager.ortho(0.0D, (double)((float)targetWidth / targetPixelsPerUnit), (double)((float)targetHeight / targetPixelsPerUnit), 0.0D, 1000.0D, 3000.0D);
         GL11.glMatrixMode(5888);
         pass = 1;
         layer.run();
         pass = 0;
         GL11.glMatrixMode(5889);
         GlStateManager.popMatrix();
         GL11.glMatrixMode(5888);
         mc.getFramebuffer().bindFramebuffer(true);
         drawBuffer();
         setScreenTarget();
         GlStateManager.pushMatrix();
         GlStateManager.scale(getScale(), getScale(), 1.0F);
         pass = 2;
         layer.run();
         pass = 0;
         GlStateManager.popMatrix();
      }
   }

   public static void endGuiRender() {
      GlStateManager.popMatrix();
      pass = 0;
   }

   private static void setScreenTarget() {
      Minecraft mc = Minecraft.getMinecraft();
      targetPixelsPerUnit = displayPixelsPerUnit();
      targetWidth = mc.displayWidth;
      targetHeight = mc.displayHeight;
   }

   private static void drawBuffer() {
      float width = (float)guiBuffer.framebufferWidth / pixelsPerUnit * getScale();
      float height = (float)guiBuffer.framebufferHeight / pixelsPerUnit * getScale();
      float maxU = (float)guiBuffer.framebufferWidth / (float)guiBuffer.framebufferTextureWidth;
      float maxV = (float)guiBuffer.framebufferHeight / (float)guiBuffer.framebufferTextureHeight;
      guiBuffer.bindFramebufferTexture();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.tryBlendFuncSeparate(1, 771, 1, 771);
      resetColor();
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer wr = tessellator.getWorldRenderer();
      wr.begin(7, DefaultVertexFormats.POSITION_TEX);
      wr.pos(0.0D, (double)height, 0.0D).tex(0.0D, 0.0D).endVertex();
      wr.pos((double)width, (double)height, 0.0D).tex((double)maxU, 0.0D).endVertex();
      wr.pos((double)width, 0.0D, 0.0D).tex((double)maxU, (double)maxV).endVertex();
      wr.pos(0.0D, 0.0D, 0.0D).tex(0.0D, (double)maxV).endVertex();
      tessellator.draw();
      guiBuffer.unbindFramebufferTexture();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
   }

   public static void drawAsset(ResourceLocation texture, float x, float y) {
      drawTexture(texture, x, y, 90.0F, 20.0F, false);
   }

   public static void drawTexture(ResourceLocation texture, float x, float y, float width, float height, boolean smooth) {
      Minecraft mc = Minecraft.getMinecraft();
      if (pass != 2) {
         mc.getTextureManager().bindTexture(texture);
         int filter = smooth && bufferMultiple == 1 ? 9729 : 9728;
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, filter);
         float pixels = pixelsPerUnit();
         float xSnap = snap(x);
         float ySnap = snap(y);
         float x2 = xSnap + (float)Math.round(width * pixels) / pixels;
         float y2 = ySnap + (float)Math.round(height * pixels) / pixels;
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 771);
         GlStateManager.enableAlpha();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer wr = tessellator.getWorldRenderer();
         wr.begin(7, DefaultVertexFormats.POSITION_TEX);
         wr.pos((double)xSnap, (double)y2, 0.0D).tex(0.0D, 1.0D).endVertex();
         wr.pos((double)x2, (double)y2, 0.0D).tex(1.0D, 1.0D).endVertex();
         wr.pos((double)x2, (double)ySnap, 0.0D).tex(1.0D, 0.0D).endVertex();
         wr.pos((double)xSnap, (double)ySnap, 0.0D).tex(0.0D, 0.0D).endVertex();
         tessellator.draw();
         GlStateManager.disableAlpha();
         GlStateManager.disableBlend();
      }
   }

   public static void drawRect(float left, float top, float right, float bottom, int color) {
      if (pass != 2) {
         float a = (float)(color >> 24 & 255) / 255.0F;
         float r = (float)(color >> 16 & 255) / 255.0F;
         float g = (float)(color >> 8 & 255) / 255.0F;
         float b = (float)(color & 255) / 255.0F;
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 771);
         GlStateManager.disableTexture2D();
         GlStateManager.color(r, g, b, a);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer wr = tessellator.getWorldRenderer();
         wr.begin(7, DefaultVertexFormats.POSITION);
         wr.pos((double)snap(left), (double)snap(bottom), 0.0D).endVertex();
         wr.pos((double)snap(right), (double)snap(bottom), 0.0D).endVertex();
         wr.pos((double)snap(right), (double)snap(top), 0.0D).endVertex();
         wr.pos((double)snap(left), (double)snap(top), 0.0D).endVertex();
         tessellator.draw();
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
         resetColor();
      }
   }

   public static void drawStringWithShadow(String text, float x, float y, int color, float size) {
      drawText(text, x, y, color, size, true);
   }

   public static void drawString(String text, float x, float y, int color, float size) {
      drawText(text, x, y, color, size, false);
   }

   public static float getStringWidth(String text, float size) {
      return Meowtils.fontRenderer.getStringWidth(text, nativeTextSize(size)) / getScale();
   }

   private static void drawText(String text, float x, float y, int color, float size, boolean shadow) {
      if (pass != 1) {
         float scale = getScale();
         float nativeSize = nativeTextSize(size);
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F / scale, 1.0F / scale, 1.0F);
         if (shadow) {
            Meowtils.fontRenderer.drawStringWithShadow(text, x * scale, y * scale, color, nativeSize);
         } else {
            Meowtils.fontRenderer.drawString(text, x * scale, y * scale, color, nativeSize);
         }

         GlStateManager.popMatrix();
      }
   }

   private static float nativeTextSize(float size) {
      float scaleFactor = (float)(new ScaledResolution(Minecraft.getMinecraft())).getScaleFactor();
      return (float)Math.max(1, Math.round(size * displayPixelsPerUnit())) / scaleFactor;
   }

   public static void enableClip(float top, float bottom) {
      float pixels = targetPixelsPerUnit;
      int topPixels = Math.round(top * pixels);
      int bottomPixels = Math.round(bottom * pixels);
      GL11.glEnable(3089);
      GL11.glScissor(0, targetHeight - bottomPixels, targetWidth, Math.max(0, bottomPixels - topPixels));
   }

   public static void disableClip() {
      GL11.glDisable(3089);
   }

   public static int backgroundX(ModuleComponent component) {
      return component.frame.getX() + -1;
   }

   public static int backgroundY(ModuleComponent component, int offset) {
      return component.frame.getScrolledY() + offset + 4;
   }

   public static boolean isInside(int mouseX, int mouseY, float x, float y, float width, float height) {
      return (float)mouseX >= x && (float)mouseX < x + width && (float)mouseY >= y && (float)mouseY < y + height;
   }

   public static boolean isMouseOnComponent(ModuleComponent component, int offset, int mouseX, int mouseY) {
      return isInside(mouseX, mouseY, (float)backgroundX(component), (float)backgroundY(component, offset), 83.0F, 12.0F);
   }

   public static void drawComponentBackground(ModuleComponent component, Component owner, int offset) {
      resetColor();
      drawAsset(getComponentBackground(component, owner), (float)backgroundX(component), (float)backgroundY(component, offset));
   }

   public static void drawComponentText(ModuleComponent component, int offset, String text, float scale) {
      drawStringWithShadow(text, (float)(component.frame.getX() + 2), (float)(component.frame.getScrolledY() + offset + 12), -1, scale);
   }

   public static double sliderPercent(int mouseX, float trackX, float trackWidth) {
      double percent = (double)(((float)mouseX - trackX) / trackWidth);
      return Math.max(0.0D, Math.min(percent, 1.0D));
   }

   public static void drawComponentCutoff(ModuleComponent component, boolean nested, float cutoffY) {
      resetColor();
      drawAsset(nested ? EXPANDED_BACKGROUND_LAST : SUB_COMPONENT_BACKGROUND_LAST, (float)backgroundX(component), cutoffY - 14.333333F);
   }

   public static boolean isMouseOnColorTrack(ModuleComponent component, int offset, int mouseX, int mouseY) {
      int trackX = component.frame.getX() + 3;
      return isInside(mouseX, mouseY, (float)trackX, (float)backgroundY(component, offset), 76.0F, 12.0F);
   }

   public static double colorTrackPercent(ModuleComponent component, int mouseX) {
      return sliderPercent(mouseX, (float)(component.frame.getX() + 3), 75.0F);
   }

   public static void drawColorButton(ModuleComponent component, int offset, float percent) {
      float centerX = (float)(component.frame.getX() + 3) + percent * 75.0F;
      resetColor();
      drawTexture(COLOR_KNOB, centerX - 4.0F, (float)(component.frame.getScrolledY() + offset + 8), 8.0F, 8.0F, false);
   }

   public static Component createComponent(Object value, ModuleComponent parent, int y) {
      if (value instanceof ColorValue) {
         return ((ColorValue)value).createComponent(parent, y);
      } else if (value instanceof SaturationValue) {
         return ((SaturationValue)value).createComponent(parent, y);
      } else if (value instanceof BrightnessValue) {
         return ((BrightnessValue)value).createComponent(parent, y);
      } else if (value instanceof OpacityValue) {
         return ((OpacityValue)value).createComponent(parent, y);
      } else if (value instanceof ToggleValue) {
         return ((ToggleValue)value).createComponent(parent, y);
      } else if (value instanceof SliderValue) {
         return ((SliderValue)value).createComponent(parent, y);
      } else if (value instanceof ModeValue) {
         return ((ModeValue)value).createComponent(parent, y);
      } else if (value instanceof TextValue) {
         return ((TextValue)value).createComponent(parent, y);
      } else if (value instanceof CheckValue) {
         return ((CheckValue)value).createComponent(parent, y);
      } else if (value instanceof ButtonValue) {
         return ((ButtonValue)value).createComponent(parent, y);
      } else if (value instanceof BindValue) {
         return ((BindValue)value).createComponent(parent, y);
      } else if (value instanceof ExpandValue) {
         return ((ExpandValue)value).createComponent(parent, y);
      } else {
         return value instanceof NoteValue ? ((NoteValue)value).createComponent(parent, y) : null;
      }
   }

   public static ResourceLocation getComponentBackground(ModuleComponent component, Component owner) {
      boolean above = component.isComponentAbove(owner);
      boolean below = component.isComponentBelow(owner);
      boolean lastModule = !component.isModuleBelow();
      boolean last = lastModule && !component.isComponentBelow(owner);
      ExpandComponent e;
      if (!owner.nested) {
         if (owner instanceof ExpandComponent) {
            e = (ExpandComponent)owner;
            if (e.expandValue.getState() && last) {
               return SUB_COMPONENT_BACKGROUND;
            }
         }

         if (above && below) {
            return SUB_COMPONENT_BACKGROUND;
         } else if (above && component.isModuleBelow()) {
            return SUB_COMPONENT_BACKGROUND_BOTTOM;
         } else if (above && last) {
            return SUB_COMPONENT_BACKGROUND_LAST;
         } else if (below) {
            return SUB_COMPONENT_BACKGROUND_TOP;
         } else {
            return last ? SUB_COMPONENT_BACKGROUND_ONLY_LAST : SUB_COMPONENT_BACKGROUND_ONLY;
         }
      } else {
         e = owner.expandParent;
         boolean isLast = e != null && e.isLastComponent(owner) && lastModule && !component.isComponentBelow(e);
         return isLast ? EXPANDED_BACKGROUND_LAST : EXPANDED_BACKGROUND;
      }
   }

   public static int getScrollbarColor() {
      GUI gui = (GUI)Module.get(GUI.class);
      int target = ColorUtil.isColorTooBright(gui.red, gui.green, gui.blue) ? 0 : 255;
      float scrollbarShadowing = 0.35F;
      int r = (int)((float)gui.red + (float)(target - gui.red) * 0.35F);
      int g = (int)((float)gui.green + (float)(target - gui.green) * 0.35F);
      int b = (int)((float)gui.blue + (float)(target - gui.blue) * 0.35F);
      return -16777216 | r << 16 | g << 8 | b;
   }

   public static boolean inEditor() {
      return Minecraft.getMinecraft().currentScreen instanceof HudEditor;
   }

   public static int[] getHudBounds(String longestText, int lineCount, float scale) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.fontRendererObj == null) {
         return new int[]{1, 1};
      } else {
         if (scale == 0.0F) {
            scale = 1.0F;
         }

         float lineHeight = (float)mc.fontRendererObj.FONT_HEIGHT * scale;
         float lineGap = 3.0F * scale;
         int height = (int)((float)lineCount * lineHeight + (float)(lineCount - 1) * lineGap);
         int width = (int)((float)mc.fontRendererObj.getStringWidth(longestText) * scale);
         return new int[]{width, height};
      }
   }

   public static float getRed() {
      return (float)((GUI)Module.get(GUI.class)).red / 255.0F;
   }

   public static float getGreen() {
      return (float)((GUI)Module.get(GUI.class)).green / 255.0F;
   }

   public static float getBlue() {
      return (float)((GUI)Module.get(GUI.class)).blue / 255.0F;
   }

   public static void resetColor() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static float snapToTarget(float units) {
      return (float)Math.round(units * targetPixelsPerUnit) / targetPixelsPerUnit;
   }
}
