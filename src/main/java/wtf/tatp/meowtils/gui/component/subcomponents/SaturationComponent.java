package wtf.tatp.meowtils.gui.component.subcomponents;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class SaturationComponent extends Component {
   private static final ResourceLocation BLANK_TRACK = TextureManager.get("textures/gui/colorpart/blank_track.png");
   private static final ResourceLocation BLANK_TRACK_HOVER = TextureManager.get("textures/gui/colorpart/blank_track_hover.png");
   private static final ResourceLocation SATURATION_FADE = TextureManager.get("textures/gui/colorpart/saturation_fade.png");
   private static final ResourceLocation SATURATION_FADE_HOVER = TextureManager.get("textures/gui/colorpart/saturation_fade_hover.png");
   private static final ResourceLocation TRACK_OVERLAY = TextureManager.get("textures/gui/colorpart/track_overlay.png");
   private static final ResourceLocation TRACK_OVERLAY_HOVER = TextureManager.get("textures/gui/colorpart/track_overlay_hover.png");
   private static final double RANGE = 100.0D;
   private boolean hovered;
   private boolean dragging = false;
   private final SaturationValue saturationValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public SaturationComponent(SaturationValue saturationValue, ModuleComponent moduleComponent, int offset) {
      this.saturationValue = saturationValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.moduleComponent);
      int y = GuiUtil.backgroundY(this.moduleComponent, this.offset);
      int rgb = this.saturationValue.getLink().getPureHueRGB();
      int r = rgb >> 16 & 255;
      int g = rgb >> 8 & 255;
      int b = rgb & 255;
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GlStateManager.color((float)r / 255.0F, (float)g / 255.0F, (float)b / 255.0F, 1.0F);
      GuiUtil.drawAsset(this.hovered ? BLANK_TRACK_HOVER : BLANK_TRACK, (float)x, (float)y);
      GuiUtil.resetColor();
      GuiUtil.drawAsset(this.hovered ? SATURATION_FADE_HOVER : SATURATION_FADE, (float)x, (float)y);
      GuiUtil.drawAsset(this.hovered ? TRACK_OVERLAY_HOVER : TRACK_OVERLAY, (float)x, (float)y);
      GuiUtil.drawColorButton(this.moduleComponent, this.offset, (float)(this.saturationValue.get() / 100.0D));
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = GuiUtil.isMouseOnColorTrack(this.moduleComponent, this.offset, mouseX, mouseY);
      if (this.dragging && Mouse.isButtonDown(0)) {
         this.saturationValue.set(GuiUtil.colorTrackPercent(this.moduleComponent, mouseX) * 100.0D);
      } else if (!Mouse.isButtonDown(0)) {
         this.dragging = false;
      }

   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (button == 0 && this.moduleComponent.open) {
         if (GuiUtil.isMouseOnColorTrack(this.moduleComponent, this.offset, mouseX, mouseY)) {
            this.saturationValue.set(GuiUtil.colorTrackPercent(this.moduleComponent, mouseX) * 100.0D);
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
