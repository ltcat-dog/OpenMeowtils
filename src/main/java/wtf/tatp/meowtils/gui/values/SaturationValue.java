package wtf.tatp.meowtils.gui.values;

import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.SaturationComponent;

public class SaturationValue {
   private static final double MIN = 0.0D;
   private static final double MAX = 100.0D;
   private final ColorLink link;

   public SaturationValue(ColorLink link) {
      this.link = link;
   }

   public double get() {
      return (double)this.link.getSaturation() * 100.0D;
   }

   public void set(double newSaturation) {
      double clamped = this.clamp(newSaturation);
      float s = (float)(clamped / 100.0D);
      this.link.apply(this.link.getHue(), s, this.link.getBrightness());
   }

   public ColorLink getLink() {
      return this.link;
   }

   private double clamp(double v) {
      return Math.max(0.0D, Math.min(100.0D, v));
   }

   public SaturationComponent createComponent(ModuleComponent parent, int y) {
      return new SaturationComponent(this, parent, y);
   }
}
