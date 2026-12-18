package wtf.tatp.meowtils.module.meowtils;

import java.util.Arrays;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;

public class Icons extends Module {
   @wtf.tatp.meowtils.config.Config
   public boolean enabled = true;
   @wtf.tatp.meowtils.config.Config
   public int key = 0;
   @wtf.tatp.meowtils.config.Config
   public String display = "Always";
   @wtf.tatp.meowtils.config.Config
   public boolean blacklistIcon = true;
   @wtf.tatp.meowtils.config.Config
   public boolean safelistIcon = true;
   @wtf.tatp.meowtils.config.Config
   public boolean friendIcon = true;
   @wtf.tatp.meowtils.config.Config
   public boolean badgeIcon = true;
   @wtf.tatp.meowtils.config.Config
   public boolean badgeForSelf = false;

   public Icons() {
      super("Icons", Module.Category.Meowtils, true, 4);
      this.tooltip("Settings for player icons.");
      this.addMode(new ModeValue("Display", Arrays.asList("Always", "Tablist", "Nametags"), "display", this));
      this.addToggle(new ToggleValue("§4Blacklist §fIcons", "blacklistIcon", this));
      this.addToggle(new ToggleValue("§aSafelist §fIcons", "safelistIcon", this));
      this.addToggle(new ToggleValue("§6Friend §fIcons", "friendIcon", this));
      this.addToggle(new ToggleValue("§dBadge §fIcons", "badgeIcon", this));
      this.addCheck(new CheckValue("Badge for self", "badgeForSelf", this));
   }

   public static boolean displayInTab() {
      Icons i = (Icons)Module.get(Icons.class);
      return i.display.equals("Tablist") || i.display.equals("Always");
   }

   public static boolean displayInNametag() {
      Icons i = (Icons)Module.get(Icons.class);
      return i.display.equals("Nametags") || i.display.equals("Always");
   }
}
