package wtf.tatp.meowtils.module.meowtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.EntityJoinWorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.lists.BlacklistManager;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.module.hypixel.Stats;
import wtf.tatp.meowtils.util.DelayedTask;
import wtf.tatp.meowtils.util.NameUtil;
import wtf.tatp.meowtils.util.Util;

public class Settings extends Module {
   @wtf.tatp.meowtils.config.Config
   public boolean enabled = true;
   @wtf.tatp.meowtils.config.Config
   public int key = 0;
   @wtf.tatp.meowtils.config.Config
   public String themeM = "WHITE";
   @wtf.tatp.meowtils.config.Config
   public String themeE = "WHITE";
   @wtf.tatp.meowtils.config.Config
   public String themeO = "WHITE";
   @wtf.tatp.meowtils.config.Config
   public String themeW = "WHITE";
   @wtf.tatp.meowtils.config.Config
   public String themeFirstBracket = "GRAY";
   @wtf.tatp.meowtils.config.Config
   public String themeSecondBracket = "GRAY";
   @wtf.tatp.meowtils.config.Config
   public String themeArrow = "DARK_GRAY";
   @wtf.tatp.meowtils.config.Config
   public boolean autoUpdate = true;
   @wtf.tatp.meowtils.config.Config
   public boolean smoothFont = true;
   @wtf.tatp.meowtils.config.Config
   public String prefix = "Default";
   @wtf.tatp.meowtils.config.Config
   public boolean lowerCase = false;
   @wtf.tatp.meowtils.config.Config
   public boolean usePrefixArrow = false;
   @wtf.tatp.meowtils.config.Config
   public boolean copyChat = false;
   @wtf.tatp.meowtils.config.Config
   public String hypixelApiKey = "";
   @wtf.tatp.meowtils.config.Config
   public String coralApiKey = "";
   @wtf.tatp.meowtils.config.Config
   public boolean toggleMessage = true;
   @wtf.tatp.meowtils.config.Config
   public boolean toggleSound = false;
   @wtf.tatp.meowtils.config.Config
   public boolean challengeWarning = true;
   @wtf.tatp.meowtils.config.Config
   public boolean shoutCooldown = false;
   @wtf.tatp.meowtils.config.Config
   public boolean modWarnings = true;
   @wtf.tatp.meowtils.config.Config
   public boolean startNotifications = true;
   @wtf.tatp.meowtils.config.Config
   public String notificationMode = "Chat";
   @wtf.tatp.meowtils.config.Config
   public boolean blacklistedWarning = true;
   @wtf.tatp.meowtils.config.Config
   public boolean showBannedPlayer = true;
   private static final HashSet<String> BLACKLISTED_ALERTED = new HashSet();
   private static final HashSet<String> PLAYERS_BEFORE = new HashSet();
   private static final HashSet<String> PLAYERS_AFTER = new HashSet();
   private static int tickCounter = 0;
   private static boolean shoutAlerted = true;
   public static long lastShout = 0L;
   public static int shoutTimeLeft = 0;
   private static boolean loadedOld = false;

   public Settings() {
      super("Settings", Module.Category.Meowtils, true, 1);
      this.tooltip("General Meowtils settings.");
      this.addExpand(new ExpandValue("Mod", (e) -> {
         e.addToggle(new ToggleValue("Auto-Updates", "autoUpdate", this));
         e.addToggle(new ToggleValue("Smooth font", "smoothFont", this));
         e.addToggle(new ToggleValue("Copy chat", "copyChat", this));
      }));
      this.addExpand(new ExpandValue("Prefix", (e) -> {
         e.addMode(new ModeValue("Mode", Arrays.asList("Default", "Myau", "Fire", "Nebula", "Air", "Custom", "Short"), "prefix", this));
         e.addToggle(new ToggleValue("Lowercase", "lowerCase", this));
         e.addToggle(new ToggleValue("Use arrow", "usePrefixArrow", this));
         e.addButton(new ButtonValue("Preview", 5.0F, () -> {
            Meowtils.addMessage(this.prefix);
         }));
      }));
      this.addExpand(new ExpandValue("Notifications", (e) -> {
         e.addMode(new ModeValue("Prefer", Arrays.asList("Notification", "Chat", "Both"), "notificationMode", this));
         e.addToggle(new ToggleValue("Module toggled", "toggleMessage", this));
         e.addToggle(new ToggleValue("Toggle sound", "toggleSound", this));
         e.addToggle(new ToggleValue("Start notifications", "startNotifications", this));
         e.addToggle(new ToggleValue("Mod conflict warnings", "modWarnings", this));
         e.addToggle(new ToggleValue("Challenge warning", "challengeWarning", this));
         e.addToggle(new ToggleValue("Shout cooldown", "shoutCooldown", this));
         e.addToggle(new ToggleValue("Blacklisted warning", "blacklistedWarning", this));
         e.addToggle(new ToggleValue("Show banned player", "showBannedPlayer", this));
      }));
      this.addExpand(new ExpandValue("API", (e) -> {
         e.addNote(new NoteValue("Hypixel Key:", NoteValue.Type.NONE));
         e.addText(new TextValue((String)null, "Hypixel Key", "hypixelApiKey", this));
         e.addNote(new NoteValue("Coral Key:", NoteValue.Type.NONE));
         e.addText(new TextValue((String)null, "Coral Key", "coralApiKey", this));
      }));
   }

   public static Settings.NotificationPreference getMode() {
      Settings s = (Settings)Module.get(Settings.class);
      String var1 = s.notificationMode;
      byte var2 = -1;
      switch(var1.hashCode()) {
      case 2099064:
         if (var1.equals("Chat")) {
            var2 = 1;
         }
         break;
      case 759553291:
         if (var1.equals("Notification")) {
            var2 = 0;
         }
      }

      switch(var2) {
      case 0:
         return Settings.NotificationPreference.NOTIFICATION;
      case 1:
         return Settings.NotificationPreference.CHAT;
      default:
         return Settings.NotificationPreference.BOTH;
      }
   }

   @EventTarget
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() != 2) {
         String msg = event.getComponent().getUnformattedText();
         if (this.shoutCooldown && msg.startsWith("[SHOUT]") && msg.contains(this.mc.thePlayer.getName() + ":") && Server.HYPIXEL.isActive()) {
            lastShout = System.currentTimeMillis();
            shoutTimeLeft = 60;
            shoutAlerted = false;
         }

         if (this.challengeWarning && msg.contains("You can disable Challenges through any NPC in the Bed Wars lobby using the redstone on the Challenges page.") && !msg.contains(":")) {
            new DelayedTask(() -> {
               if (getMode() != Settings.NotificationPreference.NOTIFICATION) {
                  Meowtils.addMessage(EnumChatFormatting.DARK_RED.toString() + EnumChatFormatting.BOLD + "You currently have a " + EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.BOLD + "bedwars challenge" + EnumChatFormatting.DARK_RED.toString() + EnumChatFormatting.BOLD + " active!");
               }

               if (getMode() != Settings.NotificationPreference.CHAT) {
                  NotificationManager.show("Warning", "Challenge active!", NotificationManager.Type.WARNING, 2000L);
               }

               Util.playSound(Util.Sound.MEOW, 100);
            }, 40);
         }

         if (this.showBannedPlayer && msg.contains("A player has been removed from your game.")) {
            Iterator var3 = this.mc.theWorld.playerEntities.iterator();

            while(var3.hasNext()) {
               EntityPlayer player = (EntityPlayer)var3.next();
               if (player != null) {
                  PLAYERS_BEFORE.add(player.getName());
               }
            }

            new DelayedTask(() -> {
               Iterator var1 = this.mc.theWorld.playerEntities.iterator();

               while(var1.hasNext()) {
                  EntityPlayer player = (EntityPlayer)var1.next();
                  if (player != null) {
                     PLAYERS_AFTER.add(player.getName());
                  }
               }

               PLAYERS_BEFORE.removeAll(PLAYERS_AFTER);
               if (PLAYERS_BEFORE.isEmpty()) {
                  Meowtils.addMessage(EnumChatFormatting.RED + "No players removed!");
               } else {
                  var1 = PLAYERS_BEFORE.iterator();

                  while(var1.hasNext()) {
                     String name = (String)var1.next();
                     if (name != null && !name.isEmpty()) {
                        Meowtils.addMessage(EnumChatFormatting.RED + "Player removed: " + EnumChatFormatting.GRAY + name);
                     }
                  }

               }
            }, 20);
         }

      }
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         Stats stats = (Stats)Module.get(Stats.class);
         if (!loadedOld) {
            if (this.hypixelApiKey.isEmpty() && !stats.apiKey.isEmpty()) {
               this.hypixelApiKey = stats.apiKey;
               ConfigManager.save();
               Meowtils.addMessage("Transferred old Hypixel API key.");
            }

            if (this.coralApiKey.isEmpty() && !stats.urchinApiKey.isEmpty()) {
               this.coralApiKey = stats.urchinApiKey;
               ConfigManager.save();
               Meowtils.addMessage("Transferred old Coral API key.");
            }

            loadedOld = true;
         }

         if (Server.HYPIXEL.isActive()) {
            if (this.shoutCooldown) {
               if (shoutTimeLeft > 0) {
                  ++tickCounter;
                  if (tickCounter < 20) {
                     return;
                  }

                  tickCounter = 0;
                  --shoutTimeLeft;
               }

               if (!shoutAlerted && shoutTimeLeft <= 0) {
                  shoutAlerted = true;
                  if (getMode() != Settings.NotificationPreference.NOTIFICATION) {
                     Meowtils.addMessage(EnumChatFormatting.BOLD + "You may now " + EnumChatFormatting.RED.toString() + EnumChatFormatting.BOLD + "shout" + EnumChatFormatting.WHITE.toString() + EnumChatFormatting.BOLD + " again!");
                  }

                  if (getMode() != Settings.NotificationPreference.CHAT) {
                     NotificationManager.show("Shout", "Cooldown ended.", NotificationManager.Type.INFO, 1500L);
                  }
               }
            } else {
               shoutAlerted = true;
               shoutTimeLeft = 0;
               lastShout = 0L;
            }
         }

      }
   }

   @EventTarget
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (this.blacklistedWarning) {
         if (event.getEntity() instanceof EntityPlayer) {
            if (event.getEntity() != this.mc.thePlayer) {
               String player = event.getEntity().getUniqueID().toString();
               if (!BLACKLISTED_ALERTED.contains(player)) {
                  if (BlacklistManager.isBlacklisted(player)) {
                     Meowtils.addMessage(EnumChatFormatting.RED + "Warning: " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(event.getEntity().getName()) + EnumChatFormatting.GRAY + " is blacklisted since: " + BlacklistManager.getFormattedEntry(player));
                     if (getMode() != Settings.NotificationPreference.CHAT) {
                        NotificationManager.show("Blacklisted Player", event.getEntity().getName(), NotificationManager.Type.WARNING, 2000L);
                     }

                     BLACKLISTED_ALERTED.add(player);
                  }

               }
            }
         }
      }
   }

   public void onReset() {
      BLACKLISTED_ALERTED.clear();
      PLAYERS_BEFORE.clear();
      PLAYERS_AFTER.clear();
      tickCounter = 0;
      shoutAlerted = true;
      lastShout = 0L;
      shoutTimeLeft = 0;
   }

   public static enum NotificationPreference {
      NOTIFICATION,
      CHAT,
      BOTH;
   }
}
