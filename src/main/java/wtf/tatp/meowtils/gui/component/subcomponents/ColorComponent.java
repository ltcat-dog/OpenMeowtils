package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class ColorComponent extends Component {
   private static final ResourceLocation COLOR_TRACK = TextureManager.get("textures/gui/colorpart/color_track.png");
   private static final ResourceLocation COLOR_TRACK_HOVER = TextureManager.get("textures/gui/colorpart/color_track_hover.png");
   private static final double HUE_RANGE = 360.0D;
   private static final int TEXT_X = 4;
   private static final int TEXT_Y = 5;
   private static final float TEXT_SCALE = 4.5F;
   private boolean hovered;
   private boolean dragging = false;
   private final ColorValue option;
   private final ModuleComponent component;
   private int offset;

   public ColorComponent(ColorValue option, ModuleComponent moduleComponent, int offset) {
      this.option = option;
      this.component = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.component);
      int y = GuiUtil.backgroundY(this.component, this.offset);
      GuiUtil.drawComponentBackground(this.component, this, this.offset);
      GuiUtil.drawAsset(this.hovered ? COLOR_TRACK_HOVER : COLOR_TRACK, (float)x, (float)y);
      GuiUtil.drawColorButton(this.component, this.offset, (float)(this.option.get() / 360.0D));
      GuiUtil.drawStringWithShadow(this.option.getName(), (float)(x + 4), (float)(y + 5), -1, 4.5F);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = GuiUtil.isMouseOnColorTrack(this.component, this.offset, mouseX, mouseY);
      if (this.dragging && Mouse.isButtonDown(0)) {
         this.option.set(GuiUtil.colorTrackPercent(this.component, mouseX) * 360.0D);
      } else if (!Mouse.isButtonDown(0)) {
         this.dragging = false;
      }

   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (button == 0 && this.component.open) {
         if (GuiUtil.isMouseOnColorTrack(this.component, this.offset, mouseX, mouseY)) {
            this.option.set(GuiUtil.colorTrackPercent(this.component, mouseX) * 360.0D);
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
