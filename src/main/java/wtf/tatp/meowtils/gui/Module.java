package wtf.tatp.meowtils.gui;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.gui.hudeditor.HudEntry;
import wtf.tatp.meowtils.gui.values.BindValue;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.module.meowtils.GUI;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.Util;

public abstract class Module {
   private static final String ENABLED_MESSAGE;
   private static final String DISABLED_MESSAGE;
   protected Minecraft mc;
   private String name;
   private boolean keyHeld;
   private int key;
   private boolean enabled;
   private final Module.Category category;
   private final ArrayList<ColorValue> rgb;
   private final ArrayList<SaturationValue> saturation;
   private final ArrayList<BrightnessValue> brightness;
   private final ArrayList<ToggleValue> booleans;
   private final ArrayList<CheckValue> checks;
   private final ArrayList<ModeValue> arrays;
   private final ArrayList<TextValue> strings;
   private final ArrayList<SliderValue> values;
   private final ArrayList<OpacityValue> opacity;
   private final ArrayList<ButtonValue> button;
   private final ArrayList<BindValue> bind;
   private final ArrayList<ExpandValue> expand;
   private final ArrayList<NoteValue> note;
   private String tooltip;
   private Module.ModuleTag tag;
   private int sortingIndex;
   protected String moduleName;
   public boolean alwaysEnabled;
   private final List<Object> orderedValues;
   private final Field keyField;
   private final Field stateField;
   private final Object owner;

   public Module(String name, Module.Category category) {
      this.sortingIndex = Integer.MAX_VALUE;
      this.alwaysEnabled = false;
      this.orderedValues = new ArrayList();
      this.mc = Minecraft.getMinecraft();
      this.booleans = new ArrayList();
      this.checks = new ArrayList();
      this.values = new ArrayList();
      this.arrays = new ArrayList();
      this.strings = new ArrayList();
      this.rgb = new ArrayList();
      this.saturation = new ArrayList();
      this.brightness = new ArrayList();
      this.opacity = new ArrayList();
      this.button = new ArrayList();
      this.bind = new ArrayList();
      this.expand = new ArrayList();
      this.note = new ArrayList();
      this.name = name;
      this.category = category;
      this.tooltip = null;
      this.moduleName = name;
      this.owner = this;
      this.keyField = ConfigReflection.bindField(this.owner, "key", Integer.class);
      this.stateField = ConfigReflection.bindField(this.owner, "enabled", Boolean.class);
      this.key = this.getKey();
      this.enabled = this.getState();
   }

   public Module(String name, Module.Category category, boolean alwaysEnabled, int sortingIndex) {
      this(name, category);
      this.alwaysEnabled = alwaysEnabled;
      this.sortingIndex = sortingIndex;
      if (alwaysEnabled) {
         this.enabled = true;
         EventManager.register(this);
      }

   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onReset() {
   }

   public void setState(boolean enabled) {
      Settings s = (Settings)get(Settings.class);
      if (!this.alwaysEnabled || enabled) {
         if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) {
               EventManager.register(this);
               this.onEnable();
            } else {
               EventManager.unregister(this);
               this.onDisable();
            }

            if (!this.alwaysEnabled && this.stateField != null) {
               ConfigReflection.set(this.stateField, this.owner, enabled);
               ConfigManager.save();
            }

            if (!this.alwaysEnabled && this.mc.thePlayer != null) {
               if (s.toggleMessage) {
                  if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
                     String message = enabled ? this.moduleName + ENABLED_MESSAGE : this.moduleName + DISABLED_MESSAGE;
                     Meowtils.addMessage(message);
                  }

                  if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
                     NotificationManager.show(this.moduleName, enabled ? EnumChatFormatting.GREEN + "Enabled" : EnumChatFormatting.RED + "Disabled", NotificationManager.Type.INFO, 1500L);
                  }
               }

               if (s.toggleSound) {
                  Util.playSound(Util.Sound.CLICK, 100);
               }
            }

         }
      }
   }

   public void addToggle(ToggleValue booleans) {
      this.booleans.add(booleans);
      this.orderedValues.add(booleans);
   }

   public void addCheck(CheckValue checks) {
      this.checks.add(checks);
      this.orderedValues.add(checks);
   }

   public void addMode(ModeValue array) {
      this.arrays.add(array);
      this.orderedValues.add(array);
   }

   public void addText(TextValue textValue) {
      this.strings.add(textValue);
      this.orderedValues.add(textValue);
   }

   public void addSlider(SliderValue values) {
      this.values.add(values);
      this.orderedValues.add(values);
   }

   public void addButton(ButtonValue buttons) {
      this.button.add(buttons);
      this.orderedValues.add(buttons);
   }

   public void addBind(BindValue bind) {
      this.bind.add(bind);
      this.orderedValues.add(bind);
   }

   public void addExpand(ExpandValue expand) {
      this.expand.add(expand);
      this.orderedValues.add(expand);
   }

   public void addNote(NoteValue note) {
      this.note.add(note);
      this.orderedValues.add(note);
   }

   public void addColor(ColorValue colorValue) {
      this.rgb.add(colorValue);
      this.orderedValues.add(colorValue);
   }

   public void addSaturation(SaturationValue saturationValue) {
      this.saturation.add(saturationValue);
      this.orderedValues.add(saturationValue);
   }

   public void addBrightness(BrightnessValue brightnessValue) {
      this.brightness.add(brightnessValue);
      this.orderedValues.add(brightnessValue);
   }

   public void addOpacity(OpacityValue opacityValue) {
      this.opacity.add(opacityValue);
      this.orderedValues.add(opacityValue);
   }

   public List<HudEntry> hudEditor() {
      return Collections.emptyList();
   }

   public Module tooltip(String tooltip) {
      this.tooltip = tooltip;
      return this;
   }

   public Module tag(Module.ModuleTag tag) {
      this.tag = tag;
      return this;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public boolean isKeyHeld() {
      return this.keyHeld;
   }

   public void setKeyHeld(boolean keyHeld) {
      this.keyHeld = keyHeld;
   }

   public void setKey(int key) {
      this.key = key;
      if (this.keyField != null) {
         ConfigReflection.set(this.keyField, this.owner, key);
         ConfigManager.save();
      }

   }

   public boolean getState() {
      return (Boolean)ConfigReflection.get(this.stateField, this.owner, false);
   }

   public int getKey() {
      return (Integer)ConfigReflection.get(this.keyField, this.owner, 0);
   }

   public Module.Category getCategory() {
      return this.category;
   }

   public ArrayList<ToggleValue> getBooleans() {
      return this.booleans;
   }

   public ArrayList<CheckValue> getChecks() {
      return this.checks;
   }

   public ArrayList<ModeValue> getArrays() {
      return this.arrays;
   }

   public ArrayList<TextValue> getStrings() {
      return this.strings;
   }

   public ArrayList<SliderValue> getValues() {
      return this.values;
   }

   public ArrayList<ColorValue> getRgb() {
      return this.rgb;
   }

   public ArrayList<SaturationValue> getSaturation() {
      return this.saturation;
   }

   public ArrayList<BrightnessValue> getBrightness() {
      return this.brightness;
   }

   public ArrayList<OpacityValue> getOpacity() {
      return this.opacity;
   }

   public ArrayList<ButtonValue> getButton() {
      return this.button;
   }

   public ArrayList<BindValue> getBind() {
      return this.bind;
   }

   public ArrayList<ExpandValue> getExpand() {
      return this.expand;
   }

   public ArrayList<NoteValue> getNote() {
      return this.note;
   }

   public void toggle() {
      this.setState(!this.enabled);
   }

   public static ArrayList<Module> getCategoryModules(Module.Category cat) {
      ArrayList<Module> modsInCategory = new ArrayList();
      Iterator var2 = ModuleManager.getModules().iterator();

      while(var2.hasNext()) {
         Module m = (Module)var2.next();
         if (m.getCategory() == cat && GUI.shouldShowModule(m)) {
            modsInCategory.add(m);
         }
      }

      return modsInCategory;
   }

   public List<Object> getOrderedValues() {
      return this.orderedValues;
   }

   public String getTooltip() {
      return this.tooltip;
   }

   public Module.ModuleTag getTag() {
      return this.tag;
   }

   public int getSortingIndex() {
      return this.sortingIndex;
   }

   public static <T extends Module> T get(Class<T> clazz) {
      return ModuleManager.get(clazz);
   }

   public void reset() {
      this.onReset();
   }

   static {
      ENABLED_MESSAGE = EnumChatFormatting.WHITE + ":" + EnumChatFormatting.GREEN.toString() + EnumChatFormatting.BOLD + " ON";
      DISABLED_MESSAGE = EnumChatFormatting.WHITE + ":" + EnumChatFormatting.RED.toString() + EnumChatFormatting.BOLD + " OFF";
   }

   public static enum Category {
      Meowtils,
      Hypixel,
      Skywars,
      Bedwars,
      Render,
      Antisnipe,
      Utility,
      Advanced,
      Extensions;
   }

   public static enum ModuleTag {
      LEGIT,
      SAFE,
      BLATANT;
   }
}
