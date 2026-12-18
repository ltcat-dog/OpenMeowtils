package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class CheckComponent extends Component {
   private static final ResourceLocation CHECK_ENABLED = TextureManager.get("textures/gui/check_enabled.png");
   private static final ResourceLocation CHECK_DISABLED = TextureManager.get("textures/gui/check_disabled.png");
   private static final ResourceLocation CHECK_ENABLED_HOVER = TextureManager.get("textures/gui/check_enabled_hover.png");
   private static final ResourceLocation CHECK_DISABLED_HOVER = TextureManager.get("textures/gui/check_disabled_hover.png");
   private static final int TEXTURE_SIZE = 12;
   private static final int TEXT_OFFSET = 12;
   private boolean hovered;
   private final CheckValue option;
   private final ModuleComponent component;
   private int offset;

   public CheckComponent(CheckValue option, ModuleComponent moduleComponent, int offset) {
      this.option = option;
      this.component = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      float boxX = (float)this.component.frame.getX();
      float boxY = (float)GuiUtil.backgroundY(this.component, this.offset);
      GuiUtil.drawComponentBackground(this.component, this, this.offset);
      GuiUtil.drawTexture(this.hovered ? CHECK_DISABLED_HOVER : CHECK_DISABLED, boxX, boxY, 12.0F, 12.0F, false);
      if (this.option.getState()) {
         GlStateManager.color(GuiUtil.getRed(), GuiUtil.getGreen(), GuiUtil.getBlue(), 1.0F);
         GuiUtil.drawTexture(this.hovered ? CHECK_ENABLED_HOVER : CHECK_ENABLED, boxX, boxY, 12.0F, 12.0F, false);
         GuiUtil.resetColor();
      }

      GuiUtil.drawStringWithShadow(this.option.getName(), (float)(this.component.frame.getX() + 12), (float)(this.component.frame.getScrolledY() + this.offset + 12), -1, 5.0F);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = GuiUtil.isMouseOnComponent(this.component, this.offset, mouseX, mouseY);
   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (GuiUtil.isMouseOnComponent(this.component, this.offset, mouseX, mouseY) && button == 0 && this.component.open) {
         this.option.toggle();
      }

      return false;
   }
}
