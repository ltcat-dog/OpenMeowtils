package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class OpacityComponent extends Component {
   private static final ResourceLocation OPACITY_TRACK = TextureManager.get("textures/gui/colorpart/opacity_track.png");
   private static final ResourceLocation OPACITY_TRACK_HOVER = TextureManager.get("textures/gui/colorpart/opacity_track_hover.png");
   private static final double RANGE = 100.0D;
   private static final int TEXT_Y = 9;
   private static final int VALUE_X = 78;
   private boolean hovered;
   private boolean dragging = false;
   private final OpacityValue opacityValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public OpacityComponent(OpacityValue opacityValue, ModuleComponent moduleComponent, int offset) {
      this.opacityValue = opacityValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.moduleComponent);
      int y = GuiUtil.backgroundY(this.moduleComponent, this.offset);
      int frameX = this.moduleComponent.frame.getX();
      int textY = this.moduleComponent.frame.getScrolledY() + this.offset + 9;
      String valueSuffix = this.opacityValue.getValueType() != null ? " " + this.opacityValue.getValueType() : "";
      String valueText = this.opacityValue.getFormattedValue() + valueSuffix;
      int valueWidth = (int)GuiUtil.getStringWidth(valueText, 5.0F);
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawAsset(this.hovered ? OPACITY_TRACK_HOVER : OPACITY_TRACK, (float)x, (float)y);
      GuiUtil.drawColorButton(this.moduleComponent, this.offset, (float)(this.opacityValue.get() / 100.0D));
      GuiUtil.drawStringWithShadow(this.opacityValue.getName(), (float)(frameX + 2), (float)textY, -1, 5.0F);
      GuiUtil.drawStringWithShadow(valueText, (float)(frameX + 78 - valueWidth), (float)textY, -1, 5.0F);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = GuiUtil.isMouseOnColorTrack(this.moduleComponent, this.offset, mouseX, mouseY);
      if (this.dragging && Mouse.isButtonDown(0)) {
         this.opacityValue.set(GuiUtil.colorTrackPercent(this.moduleComponent, mouseX) * 100.0D);
      } else if (!Mouse.isButtonDown(0)) {
         this.dragging = false;
      }

   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (button == 0 && this.moduleComponent.open) {
         if (GuiUtil.isMouseOnColorTrack(this.moduleComponent, this.offset, mouseX, mouseY)) {
            this.opacityValue.set(GuiUtil.colorTrackPercent(this.moduleComponent, mouseX) * 100.0D);
            this.dragging = true;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
