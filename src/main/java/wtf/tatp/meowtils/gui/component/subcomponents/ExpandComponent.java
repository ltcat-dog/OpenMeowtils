package wtf.tatp.meowtils.gui.component.subcomponents;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class ExpandComponent extends Component {
   private static final ResourceLocation EXPANDED = TextureManager.get("textures/gui/expandpart/expand_down.png");
   private static final ResourceLocation NOT_EXPANDED = TextureManager.get("textures/gui/expandpart/expand_side.png");
   private static final ResourceLocation EXPANDED_HOVER = TextureManager.get("textures/gui/expandpart/expand_down_hover.png");
   private static final ResourceLocation NOT_EXPANDED_HOVER = TextureManager.get("textures/gui/expandpart/expand_side_hover.png");
   private static final int ARROW_X = 74;
   private static final int ARROW_Y = 8;
   private static final int ARROW_SIZE = 5;
   private final List<Component> components = new ArrayList();
   private boolean hovered;
   public final ExpandValue expandValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public ExpandComponent(ExpandValue expandValue, ModuleComponent moduleComponent, int offset) {
      this.expandValue = expandValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
      this.buildComponents(offset + 12);
   }

   public void render() {
      ResourceLocation arrow = this.expandValue.getState() ? (this.hovered ? EXPANDED_HOVER : EXPANDED) : (this.hovered ? NOT_EXPANDED_HOVER : NOT_EXPANDED);
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawTexture(arrow, (float)(this.moduleComponent.frame.getX() + 74), (float)(this.moduleComponent.frame.getScrolledY() + this.offset + 8), 5.0F, 5.0F, false);
      GuiUtil.drawComponentText(this.moduleComponent, this.offset, this.expandValue.getName(), 5.0F);
      GuiUtil.resetColor();
      if (this.expandValue.getState()) {
         Iterator var2 = this.components.iterator();

         while(var2.hasNext()) {
            Component c = (Component)var2.next();
            c.render();
         }
      }

   }

   public int getHeight() {
      int total = 12;
      Component c;
      if (this.expandValue.getState()) {
         for(Iterator var2 = this.components.iterator(); var2.hasNext(); total += c.getHeight()) {
            c = (Component)var2.next();
         }
      }

      return total;
   }

   public void setOff(int newOff) {
      this.offset = newOff;
      int componentY = newOff + 12;

      Component c;
      for(Iterator var3 = this.components.iterator(); var3.hasNext(); componentY += c.getHeight()) {
         c = (Component)var3.next();
         c.setOff(componentY);
      }

   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = GuiUtil.isMouseOnComponent(this.moduleComponent, this.offset, mouseX, mouseY);
      if (this.expandValue.getState()) {
         Iterator var3 = this.components.iterator();

         while(var3.hasNext()) {
            Component c = (Component)var3.next();
            c.updateComponent(mouseX, mouseY);
         }
      }

   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (GuiUtil.isMouseOnComponent(this.moduleComponent, this.offset, mouseX, mouseY) && button == 0 && this.moduleComponent.open) {
         this.expandValue.toggle();
         this.moduleComponent.frame.refresh();
      }

      if (this.expandValue.getState()) {
         Iterator var4 = this.components.iterator();

         while(var4.hasNext()) {
            Component c = (Component)var4.next();
            c.mouseClicked(mouseX, mouseY, button);
         }
      }

      return false;
   }

   public void keyTyped(char typedChar, int key) {
      if (this.expandValue.getState()) {
         Iterator var3 = this.components.iterator();

         while(var3.hasNext()) {
            Component c = (Component)var3.next();
            c.keyTyped(typedChar, key);
         }
      }

   }

   public boolean isLastComponent(Component expand) {
      return this.components.indexOf(expand) == this.components.size() - 1;
   }

   public List<Component> getComponents() {
      return this.components;
   }

   private void buildComponents(int y) {
      Iterator var2 = this.expandValue.getSubValues().iterator();

      while(var2.hasNext()) {
         Object v = var2.next();
         if (!(v instanceof ExpandValue)) {
            Component c = GuiUtil.createComponent(v, this.moduleComponent, y);
            if (c != null) {
               c.nested = true;
               c.expandParent = this;
               this.components.add(c);
               y += 12;
            }
         }
      }

   }
}
