package wtf.tatp.meowtils.module.utility;

import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ToggleValue;

public class Tweaks extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean ownNametag = true;
   @Config
   public boolean fixNametagRotation = true;
   @Config
   public boolean disableDynamicFov = false;
   @Config
   public boolean noHurtCam = false;

   public Tweaks() {
      super("Tweaks", Module.Category.Utility);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("General client tweaks that are too small for an individual module.");
      this.addToggle(new ToggleValue("Show own nametag", "ownNametag", this));
      this.addToggle(new ToggleValue("Fix nametag rotation", "fixNametagRotation", this));
      this.addToggle(new ToggleValue("Disable dynamic FOV", "disableDynamicFov", this));
      this.addToggle(new ToggleValue("No hurt cam", "noHurtCam", this));
   }
}
