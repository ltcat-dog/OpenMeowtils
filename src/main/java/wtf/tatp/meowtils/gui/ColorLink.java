package wtf.tatp.meowtils.gui;

import java.awt.Color;
import java.lang.reflect.Field;
import wtf.tatp.meowtils.config.ConfigManager;

public class ColorLink {
   private final Field redField;
   private final Field greenField;
   private final Field blueField;
   private final Object owner;
   private float hue;
   private float saturation;
   private float brightness;
   private int lastRed = -1;
   private int lastGreen = -1;
   private int lastBlue = -1;

   public ColorLink(String red, String green, String blue, Object owner) {
      this.owner = owner;
      this.redField = ConfigReflection.bindField(owner, red, Integer.class);
      this.greenField = ConfigReflection.bindField(owner, green, Integer.class);
      this.blueField = ConfigReflection.bindField(owner, blue, Integer.class);
      this.syncFromConfig();
   }

   private void syncFromConfig() {
      Integer r = (Integer)ConfigReflection.get(this.redField, this.owner, (Object)null);
      Integer g = (Integer)ConfigReflection.get(this.greenField, this.owner, (Object)null);
      Integer b = (Integer)ConfigReflection.get(this.blueField, this.owner, (Object)null);
      if (r != null && g != null && b != null) {
         float[] hsb = Color.RGBtoHSB(r, g, b, (float[])null);
         this.hue = hsb[0];
         this.saturation = hsb[1];
         this.brightness = hsb[2];
         this.lastRed = r;
         this.lastGreen = g;
         this.lastBlue = b;
      }
   }

   private void checkSync() {
      Integer r = (Integer)ConfigReflection.get(this.redField, this.owner, (Object)null);
      Integer g = (Integer)ConfigReflection.get(this.greenField, this.owner, (Object)null);
      Integer b = (Integer)ConfigReflection.get(this.blueField, this.owner, (Object)null);
      if (r != null && g != null && b != null) {
         if (r != this.lastRed || g != this.lastGreen || b != this.lastBlue) {
            this.syncFromConfig();
         }

      }
   }

   public void apply(float hue, float sat, float bri) {
      this.hue = hue;
      this.saturation = sat;
      this.brightness = bri;
      int rgb = Color.HSBtoRGB(hue, sat, bri) & 16777215;
      int r = rgb >> 16 & 255;
      int g = rgb >> 8 & 255;
      int b = rgb & 255;
      this.lastRed = r;
      this.lastGreen = g;
      this.lastBlue = b;
      ConfigReflection.set(this.redField, this.owner, r);
      ConfigReflection.set(this.greenField, this.owner, g);
      ConfigReflection.set(this.blueField, this.owner, b);
      ConfigManager.save();
   }

   public float getHue() {
      this.checkSync();
      return this.hue;
   }

   public float getSaturation() {
      this.checkSync();
      return this.saturation;
   }

   public float getBrightness() {
      this.checkSync();
      return this.brightness;
   }

   public int getPureHueRGB() {
      this.checkSync();
      return Color.HSBtoRGB(this.getHue(), 1.0F, 1.0F) & 16777215;
   }

   public int getRGB() {
      this.checkSync();
      return Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 16777215;
   }
}
