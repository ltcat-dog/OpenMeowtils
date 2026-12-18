package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class ButtonComponent extends Component {
   private static final ResourceLocation BUTTON_PART = TextureManager.get("textures/gui/button_part.png");
   private static final ResourceLocation BUTTON_PART_HOVER = TextureManager.get("textures/gui/button_part_hover.png");
   private static final ResourceLocation BUTTON_PART_BORDER = TextureManager.get("textures/gui/button_part_border.png");
   private static final float TEXT_CENTER = 40.0F;
   private boolean hovered;
   private final ButtonValue buttonValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public ButtonComponent(ButtonValue buttonValue, ModuleComponent moduleComponent, int offset) {
      this.buttonValue = buttonValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.moduleComponent);
      int y = GuiUtil.backgroundY(this.moduleComponent, this.offset);
      float textScale = this.buttonValue.getScale();
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawAsset(BUTTON_PART, (float)x, (float)y);
      GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
      GuiUtil.drawAsset(BUTTON_PART_BORDER, (float)x, (float)y);
      GuiUtil.resetColor();
      if (this.hovered) {
         GuiUtil.drawAsset(BUTTON_PART_HOVER, (float)x, (float)y);
      }

      GuiUtil.drawStringWithShadow(this.buttonValue.getName(), (float)this.moduleComponent.frame.getX() + 40.0F - GuiUtil.getStringWidth(this.buttonValue.getName(), textScale) / 2.0F, (float)(this.moduleComponent.frame.getScrolledY() + this.offset + 12), -1, textScale);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = GuiUtil.isMouseOnComponent(this.moduleComponent, this.offset, mouseX, mouseY);
   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (GuiUtil.isMouseOnComponent(this.moduleComponent, this.offset, mouseX, mouseY) && button == 0 && this.moduleComponent.open) {
         this.buttonValue.click();
         return true;
      } else {
         return false;
      }
   }
}
