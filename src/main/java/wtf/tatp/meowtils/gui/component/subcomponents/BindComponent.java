package wtf.tatp.meowtils.gui.component.subcomponents;

import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.BindValue;
import wtf.tatp.meowtils.handler.BindHandler;
import wtf.tatp.meowtils.module.meowtils.GUI;

public class BindComponent extends Component {
   private boolean binding;
   private final BindValue bindValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public BindComponent(BindValue bindValue, ModuleComponent moduleComponent, int offset) {
      this.bindValue = bindValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      String text = this.binding ? "..." : BindHandler.getName(this.bindValue.getBind());
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawComponentText(this.moduleComponent, this.offset, this.bindValue.getName() + ": " + text, 5.0F);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      boolean onComponent = GuiUtil.isMouseOnComponent(this.moduleComponent, this.offset, mouseX, mouseY);
      if (this.binding) {
         if (!onComponent) {
            this.binding = false;
            return false;
         } else if (!BindHandler.isBindableMouseButton(button)) {
            return true;
         } else {
            this.bindValue.setBind(BindHandler.fromMouseButton(button));
            this.binding = false;
            return true;
         }
      } else if (onComponent && button == 0 && this.moduleComponent.open) {
         this.binding = true;
         return true;
      } else {
         return false;
      }
   }

   public void keyTyped(char typedChar, int key) {
      if (this.binding) {
         if (!BindHandler.isUnbindKey(key) && key != ((GUI)Module.get(GUI.class)).key) {
            this.bindValue.setBind(key);
         } else {
            this.bindValue.setBind(0);
         }

         this.binding = false;
      }

   }
}
