package wtf.tatp.meowtils.module.antisnipe;

import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.lists.BlacklistManager;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.MojangNameToUUID;
import wtf.tatp.meowtils.util.NameUtil;

public class AutoBlacklist extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean showNotifications = true;
   @Config
   public boolean forFlags = true;
   @Config
   public boolean flagAutoblock = true;
   @Config
   public boolean flagNoslow = true;
   @Config
   public boolean flagKillaura = true;
   @Config
   public boolean flagLegitScaffold = true;
   @Config
   public boolean forReports = true;
   @Config
   public boolean whenReportCommand = true;
   @Config
   public boolean whenWdrCommand = true;
   @Config
   public boolean forSnipers = false;
   @Config
   public boolean forSniperName = true;
   @Config
   public boolean forSniperGear = true;
   @Config
   public boolean forSniperStats = false;

   public AutoBlacklist() {
      super("AutoBlacklist", Module.Category.Antisnipe);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Automatically adds players to the blacklist for selected events.\n§cNOTE: Some features require AntiCheat & SniperWarning modules to be enabled.");
      this.addToggle(new ToggleValue("Show notifications", "showNotifications", this));
      this.addExpand(new ExpandValue("For flags", (e) -> {
         e.addNote(new NoteValue("Requires §9AntiCheat §fmodule.", NoteValue.Type.INFO));
         e.addToggle(new ToggleValue("Enabled", "forFlags", this));
         e.addCheck(new CheckValue("When flags §cAutoBlock", "flagAutoblock", this));
         e.addCheck(new CheckValue("When flags §cNoSlow", "flagNoslow", this));
         e.addCheck(new CheckValue("When flags §cKillaura", "flagKillaura", this));
         e.addCheck(new CheckValue("When flags §cLegit Scaffold", "flagLegitScaffold", this));
      }));
      this.addExpand(new ExpandValue("For reports", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "forReports", this));
         e.addCheck(new CheckValue("When §b/report", "whenReportCommand", this));
         e.addCheck(new CheckValue("When §b/wdr", "whenWdrCommand", this));
      }));
      this.addExpand(new ExpandValue("For snipers", (e) -> {
         e.addNote(new NoteValue("Requires §9SniperWarning §fmodule.", 4.5F, NoteValue.Type.INFO));
         e.addToggle(new ToggleValue("Enabled", "forSnipers", this));
         e.addCheck(new CheckValue("For §2Name", "forSniperName", this));
         e.addCheck(new CheckValue("For §3Gear", "forSniperGear", this));
         e.addCheck(new CheckValue("For §cStats", "forSniperStats", this));
      }));
   }

   public static void blacklistPlayer(String player, String reasons) {
      MojangNameToUUID.lookup(player, (uuid) -> {
         if (uuid != null) {
            if (!BlacklistManager.isBlacklisted(uuid)) {
               sendNotification(player);
            }

            BlacklistManager.appendReason(uuid, reasons);
         } else {
            if (!BlacklistManager.isBlacklisted(player)) {
               sendNotification(player);
            }

            BlacklistManager.appendReason(player, reasons);
         }

      });
   }

   private static void sendNotification(String player) {
      if (((AutoBlacklist)Module.get(AutoBlacklist.class)).showNotifications) {
         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Auto-blacklisted " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(player) + EnumChatFormatting.RED + ".");
         }

         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("AutoBlacklist", NameUtil.getTabDisplayName(player), NotificationManager.Type.ALERT, 1000L);
         }
      }

   }
}
