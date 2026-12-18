package wtf.tatp.meowtils.gui.component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.component.subcomponents.ExpandComponent;
import wtf.tatp.meowtils.handler.BindHandler;
import wtf.tatp.meowtils.manager.TextureManager;
import wtf.tatp.meowtils.module.meowtils.GUI;
import wtf.tatp.meowtils.util.ColorUtil;

public class ModuleComponent extends Component {
   private static final ResourceLocation MODULE_DISABLED = TextureManager.get("textures/gui/module_disabled.png");
   private static final ResourceLocation MODULE_DISABLED_BOTTOM = TextureManager.get("textures/gui/module_disabled_bottom.png");
   private static final ResourceLocation MODULE_CONNECTED_BOTH = TextureManager.get("textures/gui/module_connected_both.png");
   private static final ResourceLocation MODULE_CONNECTED_TOP = TextureManager.get("textures/gui/module_connected_top.png");
   private static final ResourceLocation MODULE_CONNECTED_BOTTOM = TextureManager.get("textures/gui/module_connected_bottom.png");
   private static final ResourceLocation MODULE_NOT_CONNECTED = TextureManager.get("textures/gui/module_not_connected.png");
   private static final ResourceLocation MODULE_ARROW_UP = TextureManager.get("textures/gui/module_arrow_up.png");
   private static final ResourceLocation MODULE_ARROW_DOWN = TextureManager.get("textures/gui/module_arrow_down.png");
   private static final ResourceLocation MODULE_ARROW_UP_HOVER = TextureManager.get("textures/gui/module_arrow_up_hover.png");
   private static final ResourceLocation MODULE_ARROW_DOWN_HOVER = TextureManager.get("textures/gui/module_arrow_down_hover.png");
   private static final ResourceLocation DOTS = TextureManager.get("textures/gui/dots.png");
   private static final ResourceLocation DOTS_HOVER = TextureManager.get("textures/gui/dots_hover.png");
   private static final int brightTextColor = (new Color(255, 255, 255)).getRGB();
   private static final int darkTextColor = (new Color(40, 40, 40)).getRGB();
   private static final int ASSET_Y = 1;
   private static final int TEXT_X = 3;
   private static final int TEXT_Y = 10;
   private static final float TEXT_SCALE = 6.0F;
   private static final int ARROW_X = 70;
   private static final int ARROW_Y = 6;
   private static final int ARROW_SIZE = 5;
   private static final int HIT_WIDTH = 81;
   private static final int HIT_HEIGHT = 15;
   private static final int FIRST_COMPONENT_OFFSET = 12;
   public Module mod;
   public Frame frame;
   public int offset;
   private boolean binding;
   private boolean isHovered;
   private final ArrayList<Component> subcomponents;
   public boolean open;

   public List<Component> getSubcomponents() {
      return this.subcomponents;
   }

   public boolean isHovered() {
      return this.isHovered;
   }

   public ModuleComponent(Module mod, Frame frame, int offset) {
      this.mod = mod;
      this.frame = frame;
      this.offset = offset;
      this.subcomponents = new ArrayList();
      this.open = false;
      int optionY = offset + 12;
      Iterator var5 = mod.getOrderedValues().iterator();

      while(var5.hasNext()) {
         Object value = var5.next();
         Component component = GuiUtil.createComponent(value, this, optionY);
         if (component != null) {
            this.subcomponents.add(component);
            optionY += 12;
         }
      }

   }

   public void setOff(int newOff) {
      this.offset = newOff;
      int optionY = this.offset + 12;

      Component c;
      for(Iterator var3 = this.subcomponents.iterator(); var3.hasNext(); optionY += c.getHeight()) {
         c = (Component)var3.next();
         c.setOff(optionY);
      }

   }

   public void render() {
      GUI gui = (GUI)Module.get(GUI.class);
      boolean moduleAbove = this.isModuleAbove();
      boolean moduleBelow = this.isModuleBelow();
      int x = this.frame.getX() - 1;
      int y = this.frame.getScrolledY() + this.offset + 1;
      ResourceLocation background;
      if (moduleAbove && moduleBelow) {
         background = MODULE_DISABLED;
      } else if (moduleAbove && !this.open) {
         background = MODULE_DISABLED_BOTTOM;
      } else if (!moduleAbove && !moduleBelow && !this.open) {
         background = MODULE_DISABLED_BOTTOM;
      } else {
         background = MODULE_DISABLED;
      }

      GuiUtil.resetColor();
      GuiUtil.drawAsset(background, (float)x, (float)y);
      if (this.mod.getState()) {
         boolean enabledAbove = this.isAboveEnabled();
         boolean enabledBelow = this.isBelowEnabled();
         ResourceLocation connected = enabledAbove && enabledBelow ? MODULE_CONNECTED_BOTH : (enabledAbove ? MODULE_CONNECTED_TOP : (enabledBelow ? MODULE_CONNECTED_BOTTOM : MODULE_NOT_CONNECTED));
         GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
         GuiUtil.drawAsset(connected, (float)x, (float)y);
         GuiUtil.resetColor();
      }

      String text = this.binding ? "Bind.. " + BindHandler.getName(this.mod.getKey()) : this.mod.getName();
      int textX = this.frame.getX() + 3;
      int textY = this.frame.getScrolledY() + this.offset + 10;
      if (ColorUtil.isColorTooBright(gui.red, gui.green, gui.blue) && this.mod.getState()) {
         GuiUtil.drawString(text, (float)textX, (float)textY, darkTextColor, 6.0F);
      } else {
         GuiUtil.drawStringWithShadow(text, (float)textX, (float)textY, brightTextColor, 6.0F);
      }

      ResourceLocation arrow;
      if (!this.subcomponents.isEmpty()) {
         arrow = this.open && this.isHovered ? MODULE_ARROW_DOWN_HOVER : (this.open ? MODULE_ARROW_DOWN : (this.isHovered ? MODULE_ARROW_UP_HOVER : MODULE_ARROW_UP));
      } else {
         arrow = this.isHovered ? DOTS_HOVER : DOTS;
      }

      float shade = this.mod.getState() ? 1.0F : 0.5882353F;
      GlStateManager.color(shade, shade, shade, 1.0F);
      GuiUtil.drawTexture(arrow, (float)(this.frame.getX() + 70), (float)(this.frame.getScrolledY() + this.offset + 6), 5.0F, 5.0F, true);
      GuiUtil.resetColor();
      if (this.open && !this.subcomponents.isEmpty()) {
         Iterator var12 = this.subcomponents.iterator();

         while(var12.hasNext()) {
            Component c = (Component)var12.next();
            c.render();
         }
      }

   }

   public int getHeight() {
      int total = 15;
      Component c;
      if (this.open) {
         for(Iterator var2 = this.subcomponents.iterator(); var2.hasNext(); total += c.getHeight()) {
            c = (Component)var2.next();
         }
      }

      return total;
   }

   public float getLastBottom() {
      if (this.open && !this.subcomponents.isEmpty()) {
         float lastComponentTop = (float)(this.offset + this.getHeight() + 1 - 12);
         return lastComponentTop + 14.333333F;
      } else {
         return (float)(this.offset + 1) + 15.0F;
      }
   }

   public boolean renderCutoffBottom(float originY, float lineY, float cutoffY) {
      float moduleTop = originY + (float)this.offset + 1.0F;
      if (!(lineY < moduleTop) && !(lineY >= moduleTop + (float)this.getHeight())) {
         if (this.open) {
            float componentTop = originY + (float)this.offset + 12.0F + 4.0F;
            if (lineY >= componentTop) {
               Iterator var6 = this.subcomponents.iterator();

               label51:
               while(true) {
                  Component c;
                  do {
                     do {
                        if (!var6.hasNext()) {
                           break label51;
                        }

                        c = (Component)var6.next();
                        if (lineY < componentTop + 12.0F) {
                           GuiUtil.drawComponentCutoff(this, false, cutoffY);
                           return true;
                        }

                        componentTop += 12.0F;
                     } while(!(c instanceof ExpandComponent));
                  } while(!((ExpandComponent)c).expandValue.getState());

                  Component nested;
                  for(Iterator var8 = ((ExpandComponent)c).getComponents().iterator(); var8.hasNext(); componentTop += (float)nested.getHeight()) {
                     nested = (Component)var8.next();
                     if (lineY < componentTop + (float)nested.getHeight()) {
                        GuiUtil.drawComponentCutoff(this, true, cutoffY);
                        return true;
                     }
                  }
               }
            }
         }

         int x = this.frame.getX() - 1;
         float y = cutoffY - 15.0F;
         GuiUtil.resetColor();
         GuiUtil.drawAsset(MODULE_DISABLED_BOTTOM, (float)x, y);
         if (this.mod.getState()) {
            GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
            GuiUtil.drawAsset(this.isAboveEnabled() ? MODULE_CONNECTED_TOP : MODULE_NOT_CONNECTED, (float)x, y);
            GuiUtil.resetColor();
         }

         return true;
      } else {
         return false;
      }
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.isHovered = this.isMouseOnButton(mouseX, mouseY);
      Iterator var3 = this.subcomponents.iterator();

      while(var3.hasNext()) {
         Component c = (Component)var3.next();
         c.updateComponent(mouseX, mouseY);
      }

   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (this.binding) {
         if (!BindHandler.isBindableMouseButton(button)) {
            return true;
         } else {
            this.mod.setKey(BindHandler.fromMouseButton(button));
            this.binding = false;
            return true;
         }
      } else {
         if (this.isMouseOnButton(mouseX, mouseY) && button == 2 && this.frame.open && !this.mod.alwaysEnabled) {
            this.binding = !this.binding;
         }

         if (this.isMouseOnButton(mouseX, mouseY) && button == 0) {
            this.mod.setState(!this.mod.getState());
         }

         if (this.isMouseOnButton(mouseX, mouseY) && button == 1 && !this.subcomponents.isEmpty()) {
            this.open = !this.open;
            this.frame.refresh();
         }

         Iterator var4 = this.subcomponents.iterator();

         while(var4.hasNext()) {
            Component c = (Component)var4.next();
            c.mouseClicked(mouseX, mouseY, button);
         }

         return false;
      }
   }

   public boolean isMouseOnButton(int mouseX, int mouseY) {
      return GuiUtil.isInside(mouseX, mouseY, (float)(this.frame.getX() + 1), (float)(this.frame.getScrolledY() + this.offset + 1), 81.0F, 15.0F);
   }

   public void keyTyped(char typedChar, int key) {
      if (this.binding) {
         if (BindHandler.isUnbindKey(key)) {
            this.mod.setKey(0);
            this.binding = false;
         } else {
            this.mod.setKey(key);
            this.binding = false;
         }
      } else {
         if (this.open && !this.subcomponents.isEmpty()) {
            Iterator var3 = this.subcomponents.iterator();

            while(var3.hasNext()) {
               Component c = (Component)var3.next();
               c.keyTyped(typedChar, key);
            }
         }

      }
   }

   private ModuleComponent getConnected(int direction) {
      int index = this.frame.getComponents().indexOf(this);
      int connectedIndex = index + direction;
      if (connectedIndex >= 0 && connectedIndex < this.frame.getComponents().size()) {
         Component neighbor = (Component)this.frame.getComponents().get(connectedIndex);
         if (neighbor instanceof ModuleComponent) {
            return (ModuleComponent)neighbor;
         }
      }

      return null;
   }

   private boolean isAboveEnabled() {
      ModuleComponent above = this.getConnected(-1);
      return above != null && above.mod.getState();
   }

   private boolean isBelowEnabled() {
      ModuleComponent below = this.getConnected(1);
      return below != null && below.mod.getState();
   }

   public boolean isModuleAbove() {
      ModuleComponent above = this.getConnected(-1);
      return above != null;
   }

   public boolean isModuleBelow() {
      ModuleComponent below = this.getConnected(1);
      return below != null;
   }

   private Component getConnectedComponent(Component current, int direction) {
      int index = this.subcomponents.indexOf(current);
      int neighborIndex = index + direction;
      return neighborIndex >= 0 && neighborIndex < this.subcomponents.size() ? (Component)this.subcomponents.get(neighborIndex) : null;
   }

   public boolean isComponentAbove(Component comp) {
      return this.getConnectedComponent(comp, -1) != null;
   }

   public boolean isComponentBelow(Component comp) {
      return this.getConnectedComponent(comp, 1) != null;
   }
}
