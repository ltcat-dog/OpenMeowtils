package wtf.tatp.meowtils.gui.values;

import java.lang.reflect.Field;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.ConfigReflection;
import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.OpacityComponent;

public class OpacityValue {
   private final String name;
   private static final double MIN = 0.0D;
   private static final double MAX = 100.0D;
   private final double increment;
   private final String valueType;
   private double value;
   private final Field configField;
   private final String fieldName;
   private final Object owner;
   private final Class<?> targetType;

   public OpacityValue(String name, String fieldName, Object owner) {
      this.name = name;
      this.increment = 5.0D;
      this.valueType = "%";
      this.targetType = Float.TYPE;
      this.owner = owner;
      this.fieldName = fieldName;
      this.configField = ConfigReflection.bindField(owner, fieldName, Float.TYPE);
      this.syncFromConfig();
   }

   public String getName() {
      return this.name;
   }

   public double get() {
      Number n = (Number)ConfigReflection.get(this.configField, this.owner, (Object)null);
      if (n != null) {
         this.value = this.snap(n.doubleValue());
      }

      return this.value;
   }

   public double getMin() {
      return 0.0D;
   }

   public double getMax() {
      return 100.0D;
   }

   public String getValueType() {
      return this.valueType;
   }

   public void set(double newValue) {
      this.value = this.snap(this.clamp(newValue, 0.0D, 100.0D));
      Field field = ConfigReflection.bindField(this.owner, this.fieldName, Float.TYPE);
      ConfigReflection.set(field, this.owner, (float)this.value);
      ConfigManager.save();
   }

   public void syncFromConfig() {
      Number n = (Number)ConfigReflection.get(this.configField, this.owner, (Object)null);
      if (n != null) {
         this.value = this.snap(n.doubleValue());
      }

   }

   private double clamp(double v, double min, double max) {
      return Math.max(min, Math.min(max, v));
   }

   private double snap(double v) {
      double steps = (double)Math.round((v - 0.0D) / this.increment);
      double snapped = 0.0D + steps * this.increment;
      int decimals = Math.max(0, this.getDecimalPlaces(this.increment));
      double scale = Math.pow(10.0D, (double)decimals);
      return (double)Math.round(snapped * scale) / scale;
   }

   private int getDecimalPlaces(double value) {
      String text = Double.toString(value);
      int index = text.indexOf(46);
      return index < 0 ? 0 : text.length() - index - 1;
   }

   public String getFormattedValue() {
      if (this.targetType != Integer.TYPE && this.targetType != Integer.class && this.value != Math.floor(this.value)) {
         int decimals = 0;

         for(double inc = this.increment; inc < 1.0D && decimals < 6; ++decimals) {
            inc *= 10.0D;
         }

         String raw = String.format("%.1" + decimals + "f", this.value);
         raw = raw.replaceAll("0*$", "").replaceAll("\\.$", "");
         return raw;
      } else {
         return String.valueOf((int)this.value);
      }
   }

   public OpacityComponent createComponent(ModuleComponent parent, int y) {
      return new OpacityComponent(this, parent, y);
   }
}
