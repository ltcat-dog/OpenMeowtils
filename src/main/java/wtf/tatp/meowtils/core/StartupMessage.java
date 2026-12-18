package wtf.tatp.meowtils.core;

import net.minecraft.client.Minecraft;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.DelayedTask;
import wtf.tatp.meowtils.util.Prefix;

public class StartupMessage {
   private static final String MEOWTILS_TEXT;
   private static final String BETA_TEXT;
   private static final String DEV_TEXT;
   private static final String EXPERIMENTAL_TEXT;
   private static int tickCounter;

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null && mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         ++tickCounter;
         if (tickCounter >= 40) {
            versionMessage();
            if (((Settings)Module.get(Settings.class)).startNotifications) {
               startMessage();
            }

            if (ConfigManager.globalConfig.firstStartup) {
               Meowtils.addMessage(EnumChatFormatting.BLUE + "Welcome to " + EnumChatFormatting.DARK_PURPLE.toString() + EnumChatFormatting.BOLD + "Meowtils" + EnumChatFormatting.BLUE + "!");
               Meowtils.addMessage(EnumChatFormatting.RED + "Open GUI: " + EnumChatFormatting.GREEN + "Right Shift");
               Meowtils.addMessage(EnumChatFormatting.GRAY + "If you are unable to open the GUI, you can use the " + EnumChatFormatting.GREEN + "/meowtilsgui" + EnumChatFormatting.GRAY + " command and rebind in the " + EnumChatFormatting.BLUE + "GUI Module" + EnumChatFormatting.GRAY + " or use the " + EnumChatFormatting.GREEN + "/bind <key>" + EnumChatFormatting.GRAY + " command to set it directly.");
               documentationMessage();
               ConfigManager.globalConfig.firstStartup = false;
               ConfigManager.saveGlobal();
            }

            EventManager.unregister(this);
         }
      }
   }

   private static void documentationMessage() {
      ChatComponentText msg = new ChatComponentText(Prefix.getPrefix() + "Read the full documentation at " + EnumChatFormatting.LIGHT_PURPLE.toString() + EnumChatFormatting.UNDERLINE + "docs.meowtils.dev" + EnumChatFormatting.WHITE + ".");
      msg.setChatStyle(msg.getChatStyle().setChatClickEvent(new ClickEvent(Action.OPEN_URL, "https://docs.meowtils.dev/")).setUnderlined(true));
      Minecraft.getMinecraft().thePlayer.addChatMessage(msg);
   }

   private static void versionMessage() {
      String versionText = Meowtils.EXPERIMENTAL ? "an " + EXPERIMENTAL_TEXT : (Meowtils.DEV ? "a " + DEV_TEXT : "a " + BETA_TEXT);
      if (Meowtils.DEV || Meowtils.BETA || Meowtils.EXPERIMENTAL) {
         Meowtils.addMessage(EnumChatFormatting.GOLD + "You are currently using " + versionText + EnumChatFormatting.GOLD + " version of " + MEOWTILS_TEXT + EnumChatFormatting.GOLD + "!");
      }

   }

   private static void startMessage() {
      if (InfoRequest.isFinished()) {
         Meowtils.addMessage(InfoRequest.getMessage());
      } else {
         new DelayedTask(() -> {
            if (InfoRequest.getMessage().isEmpty()) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Unable to get info message.");
            } else {
               Meowtils.addMessage(InfoRequest.getMessage());
            }

         }, 60);
      }

   }

   static {
      MEOWTILS_TEXT = EnumChatFormatting.DARK_PURPLE.toString() + EnumChatFormatting.BOLD + "Meowtils" + EnumChatFormatting.RESET;
      BETA_TEXT = EnumChatFormatting.BLUE.toString() + EnumChatFormatting.BOLD + "BETA" + EnumChatFormatting.RESET;
      DEV_TEXT = EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.BOLD + "DEV" + EnumChatFormatting.RESET;
      EXPERIMENTAL_TEXT = EnumChatFormatting.DARK_RED.toString() + EnumChatFormatting.BOLD + "EXPERIMENTAL" + EnumChatFormatting.RESET;
      tickCounter = 0;
   }
}
