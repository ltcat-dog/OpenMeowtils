package wtf.tatp.meowtils.gui.hudeditor;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.ModuleManager;

public class HudEditor extends GuiScreen {
   private static final int OUTLINE_COLOR = (new Color(0, 0, 0, 90)).getRGB();
   private static final int FILL_COLOR = (new Color(80, 80, 80, 30)).getRGB();
   private final ArrayList<HudEditor.HudElement> elements = new ArrayList();
   private HudEditor.HudElement dragging = null;
   private int dragOffsetX;
   private int dragOffsetY;

   public HudEditor() {
      Iterator var1 = ModuleManager.getModules().iterator();

      while(true) {
         Module m;
         do {
            if (!var1.hasNext()) {
               return;
            }

            m = (Module)var1.next();
         } while(!m.getState());

         Iterator var3 = m.hudEditor().iterator();

         while(var3.hasNext()) {
            HudEntry entry = (HudEntry)var3.next();
            this.elements.add(new HudEditor.HudElement(entry));
         }
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.dragging != null) {
         this.dragging.entry.setX(mouseX - this.dragOffsetX);
         this.dragging.entry.setY(mouseY - this.dragOffsetY);
         this.dragging.sync();
      }

      Iterator var4 = this.elements.iterator();

      HudEditor.HudElement showName;
      while(var4.hasNext()) {
         showName = (HudEditor.HudElement)var4.next();
         if (showName != this.dragging) {
            showName.sync();
         }
      }

      HudEditor.HudElement hovered = null;
      Iterator var8 = this.elements.iterator();

      while(var8.hasNext()) {
         HudEditor.HudElement e = (HudEditor.HudElement)var8.next();
         if (e.isMouseOver(mouseX, mouseY)) {
            hovered = e;
         }
      }

      if (this.dragging != null) {
         this.dragging.drawBox();
      } else if (hovered != null) {
         hovered.drawBox();
      }

      showName = this.dragging != null ? this.dragging : hovered;
      if (showName != null) {
         int offset = 6;
         Meowtils.fontRenderer.drawScaledStringWithShadow(showName.entry.getName(), (float)(mouseX + 6), (float)(mouseY + 6), -1, 6.0F);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (mouseButton == 0) {
         Iterator var4 = this.elements.iterator();

         while(var4.hasNext()) {
            HudEditor.HudElement e = (HudEditor.HudElement)var4.next();
            if (e.isMouseOver(mouseX, mouseY)) {
               this.dragging = e;
               this.dragOffsetX = mouseX - e.x;
               this.dragOffsetY = mouseY - e.y;
               break;
            }
         }
      }

   }

   protected void mouseReleased(int mouseX, int mouseY, int state) {
      super.mouseReleased(mouseX, mouseY, state);
      if (state == 0 && this.dragging != null) {
         ConfigManager.save();
         this.dragging = null;
      }

   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private static class HudElement {
      final HudEntry entry;
      int x;
      int y;
      int w;
      int h;

      HudElement(HudEntry entry) {
         this.entry = entry;
      }

      void sync() {
         this.x = this.entry.getX();
         this.y = this.entry.getY();
         int[] bounds = this.entry.getBounds();
         if (bounds != null) {
            this.w = bounds[0];
            this.h = bounds[1];
         }

      }

      void drawBox() {
         Gui.drawRect(this.x - 1, this.y - 1, this.x + this.w + 1, this.y + this.h + 1, HudEditor.OUTLINE_COLOR);
         Gui.drawRect(this.x, this.y, this.x + this.w, this.y + this.h, HudEditor.FILL_COLOR);
      }

      boolean isMouseOver(int mouseX, int mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.w && mouseY >= this.y && mouseY <= this.y + this.h;
      }
   }
}
