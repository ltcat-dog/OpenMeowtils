package wtf.tatp.meowtils.gui;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.Frame;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.ExpandComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.ModeComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.TextComponent;
import wtf.tatp.meowtils.gui.hudeditor.HudEditor;
import wtf.tatp.meowtils.manager.TextureManager;
import wtf.tatp.meowtils.module.meowtils.GUI;
import wtf.tatp.meowtils.reflect.reflections.ReflectEntityRenderer;
import wtf.tatp.meowtils.util.ColorUtil;

public class ClickGUI extends GuiScreen {
   private static final String VERSION_TAG;
   private static final ResourceLocation HUD_BUTTON;
   private static final ResourceLocation BLUR_SHADER;
   private static final int TOOLTIP_COLOR;
   private static final float VERSION_TAG_SCALE = 0.65F;
   private static final int HUD_BUTTON_X = 6;
   private static final int HUD_TEXT_X = 19;
   private static final int HUD_TEXT_Y = 10;
   private static final float HUD_TEXT_SCALE = 7.0F;
   private static final int HUD_HIT_WIDTH = 73;
   private static final int HUD_HIT_HEIGHT = 14;
   private final List<String> tooltipLines = new ArrayList();
   private final List<ModeComponent> expandedModes = new ArrayList();
   public ArrayList<Frame> frames = new ArrayList();
   private Object lastHoveredModule = null;
   private long hoverStartTime = 0L;
   private boolean blurActive = false;
   private final Minecraft mc = Minecraft.getMinecraft();

   public ClickGUI() {
      Module.Category[] var1 = Module.Category.values();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         Module.Category category = var1[var3];
         this.frames.add(new Frame(category));
      }

   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      Minecraft mc = Minecraft.getMinecraft();
      GUI gui = (GUI)Module.get(GUI.class);
      ScaledResolution sr = new ScaledResolution(mc);
      float scale = GuiUtil.getScale();
      int scaledMouseX = (int)((float)mouseX / scale);
      int scaledMouseY = (int)((float)mouseY / scale);
      int versionTagWidth = mc.fontRendererObj.getStringWidth(VERSION_TAG);
      int versionTagHeight = mc.fontRendererObj.FONT_HEIGHT;
      float versionTagX = (float)sr.getScaledWidth() - (float)versionTagWidth * 0.65F - 2.0F;
      float versionTagY = (float)sr.getScaledHeight() - (float)versionTagHeight * 0.65F - 2.0F;
      GuiUtil.drawStringWithShadow(VERSION_TAG, versionTagX - 4.0F, versionTagY + 4.0F, ColorUtil.rgb(gui.red, gui.green, gui.blue), 7.0F);
      GuiUtil.beginGuiRender();
      GuiUtil.renderLayer(this::renderHudButton);
      ModuleComponent hovered = null;
      this.expandedModes.clear();
      Frame topFrame = this.getTopFrame(scaledMouseX, scaledMouseY);
      Iterator var16 = this.frames.iterator();

      while(var16.hasNext()) {
         Frame f = (Frame)var16.next();
         f.updatePosition(scaledMouseX, scaledMouseY);
         f.updateScroll();
         f.updateComponents(scaledMouseX, componentMouseY(f, topFrame, scaledMouseX, scaledMouseY));
         if (f.isVisible()) {
            GuiUtil.renderLayer(f::renderFrame);
         }

         Iterator var18 = f.getComponents().iterator();

         while(var18.hasNext()) {
            Component c = (Component)var18.next();
            if (c instanceof ModuleComponent) {
               ModuleComponent part = (ModuleComponent)c;
               if (part.isHovered()) {
                  hovered = part;
               }

               this.addExpandedModes(part.getSubcomponents(), this.expandedModes);
            }
         }
      }

      if (!this.expandedModes.isEmpty()) {
         GuiUtil.renderLayer(() -> {
            Iterator var3 = this.expandedModes.iterator();

            while(var3.hasNext()) {
               ModeComponent overlay = (ModeComponent)var3.next();
               overlay.renderExpanded(scaledMouseX, scaledMouseY);
            }

         });
      }

      GuiUtil.endGuiRender();
      if (hovered != null && ((GUI)Module.get(GUI.class)).tooltips) {
         Frame parentFrame = hovered.frame;
         if (!parentFrame.isOpen()) {
            return;
         }

         if (hovered.mod != this.lastHoveredModule) {
            this.lastHoveredModule = hovered.mod;
            this.hoverStartTime = System.currentTimeMillis();
         }

         if (System.currentTimeMillis() - this.hoverStartTime < 250L) {
            return;
         }

         String tooltip = hovered.mod.getTooltip();
         if (tooltip != null && !tooltip.isEmpty()) {
            int mouseXScaled = Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
            int mouseYScaled = sr.getScaledHeight() - Mouse.getY() * sr.getScaledHeight() / mc.displayHeight - 1;
            float guiTooltipScale = GuiUtil.getScale() / 2.0F;
            int drawX = (int)((float)(mouseXScaled + 6) / guiTooltipScale);
            int drawY = (int)((float)mouseYScaled / guiTooltipScale);
            int screenWidth = (int)((float)sr.getScaledWidth() / guiTooltipScale);
            int screenHeight = (int)((float)sr.getScaledHeight() / guiTooltipScale);
            int availableWidth = screenWidth - drawX - 8;
            this.tooltipLines.clear();
            StringBuilder sb = new StringBuilder(64);
            GlStateManager.pushMatrix();
            GlStateManager.scale(guiTooltipScale, guiTooltipScale, 1.0F);
            float fontScale = 10.5F;
            String[] var28 = tooltip.split("\n");
            int maxWidth = var28.length;

            int totalHeight;
            String manualLine;
            int wordStart;
            for(totalHeight = 0; totalHeight < maxWidth; ++totalHeight) {
               manualLine = var28[totalHeight];
               sb.setLength(0);
               wordStart = 0;
               int length = manualLine.length();

               for(int idx = 0; idx <= length; ++idx) {
                  if (idx == length || manualLine.charAt(idx) == ' ') {
                     String word = manualLine.substring(wordStart, idx);
                     wordStart = idx + 1;
                     int oldLength = sb.length();
                     if (oldLength != 0) {
                        sb.append(' ');
                     }

                     sb.append(word);
                     if (Meowtils.fontRenderer.getStringWidth(sb.toString(), 10.5F) > (float)availableWidth) {
                        sb.setLength(oldLength);
                        this.tooltipLines.add(sb.toString());
                        sb.setLength(0);
                        sb.append(word);
                     }
                  }
               }

               if (sb.length() > 0) {
                  this.tooltipLines.add(sb.toString());
               }
            }

            int lineHeight = mc.fontRendererObj.FONT_HEIGHT + 2;
            maxWidth = 0;

            for(Iterator var43 = this.tooltipLines.iterator(); var43.hasNext(); maxWidth = (int)Math.max((float)maxWidth, Meowtils.fontRenderer.getStringWidth(manualLine, 10.5F))) {
               manualLine = (String)var43.next();
            }

            totalHeight = this.tooltipLines.size() * lineHeight;
            if (drawX + maxWidth > screenWidth) {
               drawX = screenWidth - maxWidth - 8;
            }

            if (drawY + totalHeight > screenHeight) {
               drawY = screenHeight - totalHeight - 8;
            }

            if (drawX < 0) {
               drawX = 0;
            }

            if (drawY < 0) {
               drawY = 0;
            }

            int padding = 3;
            Gui.drawRect(drawX - 3, drawY - 3, drawX + maxWidth + 3, drawY + totalHeight - 2 + 3, TOOLTIP_COLOR);

            for(int i = 0; i < this.tooltipLines.size(); ++i) {
               GuiUtil.drawString((String)this.tooltipLines.get(i), (float)drawX, (float)(drawY + i * lineHeight + 7), -1, 10.5F);
            }

            GlStateManager.popMatrix();
         }
      }

   }

   private Frame getTopFrame(int mouseX, int mouseY) {
      for(int i = this.frames.size() - 1; i >= 0; --i) {
         Frame frame = (Frame)this.frames.get(i);
         if (frame.isMouseOverFrame(mouseX, mouseY)) {
            return frame;
         }
      }

      return null;
   }

   private static int componentMouseY(Frame frame, Frame topFrame, int mouseX, int mouseY) {
      return frame == topFrame && frame.isMouseOnContent(mouseX, mouseY) ? mouseY : -1073741824;
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int scroll = Mouse.getEventDWheel();
      if (scroll != 0) {
         int mouseX = (int)((float)(Mouse.getX() * this.width) / (float)this.mc.displayWidth / GuiUtil.getScale());
         int mouseY = (int)(((float)this.height - (float)(Mouse.getY() * this.height) / (float)this.mc.displayHeight - 1.0F) / GuiUtil.getScale());
         int scrollAmount = ((GUI)Module.get(GUI.class)).scrollSpeed;
         Frame frame = this.getTopFrame(mouseX, mouseY);
         if (frame != null && frame.isScrollable()) {
            frame.scroll(scroll > 0 ? -scrollAmount : scrollAmount);
            ModeComponent expanded = ModeComponent.expandedPart;
            if (expanded != null && expanded.moduleComponent.frame == frame) {
               expanded.collapse();
            }

         }
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      float scale = GuiUtil.getScale();
      int scaledMouseX = (int)((float)mouseX / scale);
      int scaledMouseY = (int)((float)mouseY / scale);
      this.hudEditorClicked(scaledMouseX, scaledMouseY, mouseButton);
      List<ModeComponent> overlays = new ArrayList();
      Iterator var8 = this.frames.iterator();

      Frame topFrame;
      while(var8.hasNext()) {
         topFrame = (Frame)var8.next();
         Iterator var10 = topFrame.getComponents().iterator();

         while(var10.hasNext()) {
            Component c = (Component)var10.next();
            if (c instanceof ModuleComponent) {
               this.addExpandedModes(((ModuleComponent)c).getSubcomponents(), overlays);
            }
         }
      }

      var8 = overlays.iterator();

      while(var8.hasNext()) {
         ModeComponent overlay = (ModeComponent)var8.next();
         if (overlay.mouseClicked(scaledMouseX, scaledMouseY, mouseButton)) {
            return;
         }
      }

      ModeComponent expanded = ModeComponent.expandedPart;
      if (expanded != null && !expanded.isMouseOverDropdown(scaledMouseX, scaledMouseY)) {
         expanded.collapse();
      }

      topFrame = this.getTopFrame(scaledMouseX, scaledMouseY);
      boolean headerClicked = topFrame != null && topFrame.isMouseOnHeader(scaledMouseX, scaledMouseY);
      if (headerClicked && mouseButton == 0) {
         topFrame.setDrag(true);
         topFrame.dragX = scaledMouseX - topFrame.getX();
         topFrame.dragY = scaledMouseY - topFrame.getY();
      }

      if (headerClicked && mouseButton == 1) {
         topFrame.setOpen(!topFrame.isOpen());
      }

      Iterator var19 = this.frames.iterator();

      while(true) {
         Frame frame;
         do {
            do {
               if (!var19.hasNext()) {
                  if (headerClicked) {
                     this.frames.remove(topFrame);
                     this.frames.add(topFrame);
                  }

                  return;
               }

               frame = (Frame)var19.next();
            } while(!frame.isOpen());
         } while(frame.getComponents().isEmpty());

         int componentMouseY = componentMouseY(frame, topFrame, scaledMouseX, scaledMouseY);
         Iterator var14 = frame.getComponents().iterator();

         while(var14.hasNext()) {
            Component c = (Component)var14.next();
            c.mouseClicked(scaledMouseX, componentMouseY, mouseButton);
         }
      }
   }

   private void renderHudButton() {
      int y = this.getHudButtonY();
      GuiUtil.resetColor();
      GuiUtil.drawAsset(HUD_BUTTON, 6.0F, (float)y);
      GuiUtil.drawStringWithShadow("HUD Editor", 25.0F, (float)(y + 10), -1, 7.0F);
   }

   private int getHudButtonY() {
      return (int)((float)this.mc.displayHeight / GuiUtil.displayPixelsPerUnit()) - 20;
   }

   private void hudEditorClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && GuiUtil.isInside(mouseX, mouseY, 6.0F, (float)this.getHudButtonY(), 73.0F, 14.0F)) {
         this.mc.displayGuiScreen(new HudEditor());
      }

   }

   private void addExpandedModes(List<Component> components, List<ModeComponent> result) {
      Iterator var3 = (new ArrayList(components)).iterator();

      while(var3.hasNext()) {
         Component c = (Component)var3.next();
         if (c instanceof ModeComponent) {
            ModeComponent mode = (ModeComponent)c;
            if (mode.modeExpanded()) {
               result.add(mode);
            }
         } else if (c instanceof ExpandComponent) {
            ExpandComponent expand = (ExpandComponent)c;
            if (expand.expandValue.getState()) {
               this.addExpandedModes(new ArrayList(expand.getComponents()), result);
            }
         }
      }

   }

   protected void keyTyped(char typedChar, int keyCode) {
      Iterator var3 = this.frames.iterator();

      while(true) {
         Frame frame;
         do {
            do {
               do {
                  if (!var3.hasNext()) {
                     if (keyCode == 1) {
                        this.mc.displayGuiScreen((GuiScreen)null);
                     }

                     return;
                  }

                  frame = (Frame)var3.next();
               } while(!frame.isOpen());
            } while(keyCode == 1 && !TextComponent.isTyping());
         } while(frame.getComponents().isEmpty());

         Iterator var5 = frame.getComponents().iterator();

         while(var5.hasNext()) {
            Component component = (Component)var5.next();
            component.keyTyped(typedChar, keyCode);
         }
      }
   }

   protected void mouseReleased(int mouseX, int mouseY, int state) {
      Iterator var4 = this.frames.iterator();

      while(var4.hasNext()) {
         Frame frame = (Frame)var4.next();
         frame.setDrag(false);
      }

   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.applyBlur();
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
      this.clearBlur();
      Iterator var1 = this.frames.iterator();

      while(var1.hasNext()) {
         Frame frame = (Frame)var1.next();
         frame.resetScroll();
      }

   }

   private void applyBlur() {
      if (((GUI)Module.get(GUI.class)).blurGui && !this.blurActive) {
         this.clearBlur();
         ReflectEntityRenderer.INSTANCE.loadShader(this.mc.entityRenderer, BLUR_SHADER);
         this.blurActive = true;
      }

   }

   private void clearBlur() {
      if (this.blurActive && this.mc.entityRenderer.getShaderGroup() != null) {
         this.mc.entityRenderer.getShaderGroup().deleteShaderGroup();
         this.blurActive = false;
      }

   }

   public void rebuildExtensionsFrame() {
      Iterator var1 = this.frames.iterator();

      Frame frame;
      do {
         if (!var1.hasNext()) {
            return;
         }

         frame = (Frame)var1.next();
      } while(frame.category != Module.Category.Extensions);

      frame.rebuild();
   }

   public void rebuildFrames() {
      Iterator var1 = this.frames.iterator();

      while(var1.hasNext()) {
         Frame frame = (Frame)var1.next();
         frame.rebuild();
      }

   }

   static {
      VERSION_TAG = "Meowtils " + Meowtils.VERSION + (Meowtils.DEV ? "-DEV" : (Meowtils.BETA ? "-" + Meowtils.BETA_VERSION : ""));
      HUD_BUTTON = TextureManager.get("textures/gui/hud_button.png");
      BLUR_SHADER = new ResourceLocation("minecraft", "shaders/post/blur.json");
      TOOLTIP_COLOR = (new Color(14, 14, 14)).getRGB();
   }
}
