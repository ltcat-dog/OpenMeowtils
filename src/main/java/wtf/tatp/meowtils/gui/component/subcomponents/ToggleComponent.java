package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class ToggleComponent extends Component {
   private static final ResourceLocation BOOLEAN_DISABLED = TextureManager.get("textures/gui/boolean_disabled.png");
   private static final ResourceLocation BOOLEAN_DISABLED_HOVER = TextureManager.get("textures/gui/boolean_disabled_hover.png");
   private static final ResourceLocation BOOLEAN_ENABLED = TextureManager.get("textures/gui/boolean_enabled.png");
   private static final ResourceLocation BOOLEAN_ENABLED_HOVER = TextureManager.get("textures/gui/boolean_enabled_hover.png");
   private static final ResourceLocation BOOLEAN_ENABLED_BUTTON = TextureManager.get("textures/gui/boolean_enabled_button.png");
   private static final ResourceLocation BOOLEAN_ENABLED_BUTTON_HOVER = TextureManager.get("textures/gui/boolean_enabled_button_hover.png");
   private static final int BUTTON_X = 68;
   private static final int BUTTON_SIZE = 12;
   private boolean hovered;
   private final ToggleValue toggleValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public ToggleComponent(ToggleValue toggleValue, ModuleComponent moduleComponent, int offset) {
      this.toggleValue = toggleValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      float switchX = (float)(this.moduleComponent.frame.getX() + 68);
      float switchY = (float)GuiUtil.backgroundY(this.moduleComponent, this.offset);
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawTexture(this.hovered ? BOOLEAN_DISABLED_HOVER : BOOLEAN_DISABLED, switchX, switchY, 12.0F, 12.0F, false);
      if (this.toggleValue.getState()) {
         GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
         GuiUtil.drawTexture(this.hovered ? BOOLEAN_ENABLED_HOVER : BOOLEAN_ENABLED, switchX, switchY, 12.0F, 12.0F, true);
         GuiUtil.resetColor();
         GuiUtil.drawTexture(this.hovered ? BOOLEAN_ENABLED_BUTTON_HOVER : BOOLEAN_ENABLED_BUTTON, switchX, switchY, 12.0F, 12.0F, true);
      }

      GuiUtil.drawComponentText(this.moduleComponent, this.offset, this.toggleValue.getName(), 5.0F);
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
         this.toggleValue.toggle();
      }

      return false;
   }
}
