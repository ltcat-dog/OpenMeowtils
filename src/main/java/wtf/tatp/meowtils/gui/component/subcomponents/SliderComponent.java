package wtf.tatp.meowtils.gui.component.subcomponents;

import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.component.Component;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.manager.TextureManager;

public class SliderComponent extends Component {
   private static final ResourceLocation SLIDER_TRACK = TextureManager.get("textures/gui/sliderpart/slider_track.png");
   private static final ResourceLocation SLIDER_END = TextureManager.get("textures/gui/sliderpart/slider_end.png");
   private static final ResourceLocation SLIDER_BUTTON = TextureManager.get("textures/gui/sliderpart/slider_button.png");
   private static final ResourceLocation SLIDER_BUTTON_LARGE = TextureManager.get("textures/gui/sliderpart/slider_button_large.png");
   private static final int SLIDER_X = 4;
   private static final int SLIDER_WIDTH = 74;
   private static final float FILL_TOP = 11.25F;
   private static final float FILL_BOTTOM = 14.0F;
   private static final int BUTTON_Y = 10;
   private static final int BUTTON_SIZE = 5;
   private static final int HITBOX_X = 3;
   private static final int HITBOX_WIDTH = 75;
   private static final int TEXT_Y = 9;
   private static final int VALUE_X = 78;
   private boolean hovered;
   private boolean dragging = false;
   private final SliderValue sliderValue;
   private final ModuleComponent moduleComponent;
   private int offset;

   public SliderComponent(SliderValue sliderValue, ModuleComponent moduleComponent, int offset) {
      this.sliderValue = sliderValue;
      this.moduleComponent = moduleComponent;
      this.offset = offset;
   }

   public void render() {
      int x = GuiUtil.backgroundX(this.moduleComponent);
      int y = GuiUtil.backgroundY(this.moduleComponent, this.offset);
      int frameX = this.moduleComponent.frame.getX();
      int baseY = this.moduleComponent.frame.getScrolledY() + this.offset;
      float percent = (float)((this.sliderValue.get() - this.sliderValue.getMin()) / (this.sliderValue.getMax() - this.sliderValue.getMin()));
      float buttonCenterX = (float)(frameX + 4) + percent * 74.0F;
      float r = GuiUtil.getRed();
      float g = GuiUtil.getGreen();
      float b = GuiUtil.getBlue();
      String valueSuffix = this.sliderValue.getValueType() != null ? " " + this.sliderValue.getValueType() : "";
      String valueText = this.sliderValue.getFormattedValue() + valueSuffix;
      int valueWidth = (int)GuiUtil.getStringWidth(valueText, 5.0F);
      GuiUtil.drawComponentBackground(this.moduleComponent, this, this.offset);
      GuiUtil.drawAsset(SLIDER_TRACK, (float)x, (float)y);
      GlStateManager.color(r, g, b, 1.0F);
      GuiUtil.drawAsset(SLIDER_END, (float)x, (float)y);
      GuiUtil.resetColor();
      GuiUtil.drawRect((float)(frameX + 4), (float)baseY + 11.25F, buttonCenterX, (float)baseY + 14.0F, (new Color(r, g, b)).getRGB());
      GuiUtil.drawTexture(this.hovered ? SLIDER_BUTTON_LARGE : SLIDER_BUTTON, buttonCenterX - 2.5F, (float)(baseY + 10), 5.0F, 5.0F, true);
      GuiUtil.drawStringWithShadow(this.sliderValue.getName(), (float)(frameX + 2), (float)(baseY + 9), -1, 5.0F);
      GuiUtil.drawStringWithShadow(valueText, (float)(frameX + 78 - valueWidth), (float)(baseY + 9), -1, 5.0F);
      GuiUtil.resetColor();
   }

   public void setOff(int newOff) {
      this.offset = newOff;
   }

   public void updateComponent(int mouseX, int mouseY) {
      this.hovered = this.isMouseOnSlider(mouseX, mouseY);
      if (this.dragging && Mouse.isButtonDown(0)) {
         this.setFromMouse(mouseX);
      } else if (!Mouse.isButtonDown(0)) {
         this.dragging = false;
      }

   }

   public boolean mouseClicked(int mouseX, int mouseY, int button) {
      if (button == 0 && this.moduleComponent.open) {
         if (this.isMouseOnSlider(mouseX, mouseY)) {
            this.setFromMouse(mouseX);
            this.dragging = true;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void setFromMouse(int mouseX) {
      double percent = GuiUtil.sliderPercent(mouseX, (float)(this.moduleComponent.frame.getX() + 4), 74.0F);
      double range = this.sliderValue.getMax() - this.sliderValue.getMin();
      this.sliderValue.set(this.sliderValue.getMin() + percent * range);
   }

   private boolean isMouseOnSlider(int mouseX, int mouseY) {
      return GuiUtil.isInside(mouseX, mouseY, (float)(this.moduleComponent.frame.getX() + 3), (float)GuiUtil.backgroundY(this.moduleComponent, this.offset), 76.0F, 12.0F);
   }
}
