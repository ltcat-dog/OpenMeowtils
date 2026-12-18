package wtf.tatp.meowtils.gui.values;

import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.ColorComponent;

public class ColorValue {
   private static final double MIN = 0.0D;
   private static final double MAX = 360.0D;
   private final String name;
   private final ColorLink link;

   public ColorValue(String name, ColorLink link) {
      this.name = name;
      this.link = link;
   }

   public double get() {
      return (double)this.link.getHue() * 360.0D;
   }

   public String getName() {
      return this.name;
   }

   public void set(double newHue) {
      double clamped = this.clamp(newHue);
      float h = (float)(clamped / 360.0D);
      this.link.apply(h, this.link.getSaturation(), this.link.getBrightness());
   }

   public ColorLink getLink() {
      return this.link;
   }

   private double clamp(double v) {
      return Math.max(0.0D, Math.min(360.0D, v));
   }

   public ColorComponent createComponent(ModuleComponent parent, int y) {
      return new ColorComponent(this, parent, y);
   }
}
