package wtf.tatp.meowtils.gui.values;

import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.BrightnessComponent;

public class BrightnessValue {
   private static final double MIN = 0.0D;
   private static final double MAX = 100.0D;
   private final ColorLink link;

   public BrightnessValue(ColorLink link) {
      this.link = link;
   }

   public double get() {
      return (double)this.link.getBrightness() * 100.0D;
   }

   public void set(double newBrightness) {
      double clamped = this.clamp(newBrightness);
      float b = (float)(clamped / 100.0D);
      this.link.apply(this.link.getHue(), this.link.getSaturation(), b);
   }

   public ColorLink getLink() {
      return this.link;
   }

   private double clamp(double v) {
      return Math.max(0.0D, Math.min(100.0D, v));
   }

   public BrightnessComponent createComponent(ModuleComponent parent, int y) {
      return new BrightnessComponent(this, parent, y);
   }
}
