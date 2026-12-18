package wtf.tatp.meowtils.core;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.Util;

public class ModConflictWarning {
   private static int tickCounter = 0;
   private static boolean checkedMods = false;
   private static boolean checkedProxy = false;
   private static boolean unregistered = false;

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null && mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (!((Settings)Module.get(Settings.class)).modWarnings) {
            this.unregister();
         } else {
            if (!checkedMods) {
               ++tickCounter;
               if (tickCounter < 20) {
                  return;
               }

               if (Util.isClassLoaded("utils.extort.in.Main")) {
                  alert("Utils", "Meowtils already contains all features from this mod. You should remove it.");
               }

               if (Util.isClassLoaded("org.afterlike.openutils.OpenUtils")) {
                  alert("OpenUtils", "Meowtils already contains most features from this mod, remove this if you notice issues.");
               }

               if (Util.isClassLoaded("utilsmod.BetterUtils")) {
                  alert("BetterUtils", "Meowtils already contains most features of this mod. You should remove it.");
               }

               if (Util.isClassLoaded("net.labymod.core.LabyMod")) {
                  alert("LabyMod", "Certain Meowtils features may not work on LabyMod. This is not a bug.");
               }

               if (Util.isClassLoaded("org.afterlike.lucid.platform.mixin.client.MinecraftMixin")) {
                  alert("Lucid", "Meowtils already contains anticheat features, remove this if you notice issues.");
               }

               if (Util.isClassLoaded("xyz.blowsy.freelook.Main")) {
                  alert("Freelook (TimeChanger)", "Meowtils already has a Freelook module.");
               }

               if (Util.isClassLoaded("org.polyfrost.chatting.mixin.ChatLineMixin") || Util.isClassLoaded("org.polyfrost.chatting.mixin.ChatComponentMixin")) {
                  alert("Chatting", "Copy chat may not be compatible with this mod.");
               }

               if (Util.isClassLoaded("org.polyfrost.hytils.HytilsReborn")) {
                  alert("Hytils", "Certain features conflict with this mod.");
               }

               if (MappingEnvironment.isLunar()) {
                  alert("Lunar Client", "Nametag icons will not work.");
               }

               if (MappingEnvironment.isBadlion()) {
                  alert("Badlion Client", "Render issues may occur.");
               }

               checkedMods = true;
               this.unregister();
            }

            if (!checkedProxy) {
               if (mc.getCurrentServerData() != null && mc.getCurrentServerData().serverIP.contains("localhost")) {
                  Meowtils.addMessage(EnumChatFormatting.RED + "You appear to be using a local proxy, if this is for stats or utils, " + EnumChatFormatting.DARK_PURPLE + "Meowtils" + EnumChatFormatting.RED + " already has all of these features.");
               }

               checkedProxy = true;
               this.unregister();
            }

         }
      }
   }

   private static void alert(String env, String desc) {
      Meowtils.addMessage(EnumChatFormatting.RED + "You are currently using " + EnumChatFormatting.WHITE + env + EnumChatFormatting.RED + ". It may not work correctly with " + EnumChatFormatting.DARK_PURPLE + "Meowtils" + EnumChatFormatting.RED + ". " + EnumChatFormatting.GRAY + "You can disable this in Notifications.");
      if (desc != null) {
         Meowtils.addMessage(EnumChatFormatting.BLUE.toString() + EnumChatFormatting.ITALIC + desc);
      }

   }

   private void unregister() {
      if (!unregistered) {
         if (((Settings)Module.get(Settings.class)).modWarnings) {
            Meowtils.info("Warned for potential mod conflicts");
         } else {
            Meowtils.warn("Conflict warnings are disabled");
         }

         EventManager.unregister(this);
         unregistered = true;
      }
   }
}
