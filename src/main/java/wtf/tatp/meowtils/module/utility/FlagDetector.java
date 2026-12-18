package wtf.tatp.meowtils.module.utility;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ReceivePacketEvent;
import wtf.tatp.meowtils.event.WorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.Util;

public class FlagDetector extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int alertCooldown = 500;
   @Config
   public boolean sound = true;
   @Config
   public boolean disableOnJoin = true;
   @Config
   public boolean ignoreTeleport = true;
   private static long currentCooldown;

   public FlagDetector() {
      super("FlagDetector", Module.Category.Utility);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Alerts when you potentially flag an anticheat.");
      this.addSlider(new SliderValue("Alert cooldown", 0.0D, 2000.0D, 50.0D, "ms", "alertCooldown", this, Integer.TYPE));
      this.addToggle(new ToggleValue("Ping sound", "sound", this));
      this.addToggle(new ToggleValue("Disable on join", "disableOnJoin", this));
      this.addToggle(new ToggleValue("Ignore teleports", "ignoreTeleport", this));
   }

   @EventTarget
   public void onReceivePacket(ReceivePacketEvent event) {
      Packet<?> packet = event.getPacket();
      if (packet instanceof S08PacketPlayerPosLook) {
         long currentTime = System.currentTimeMillis();
         if (this.ignoreTeleport && wasTeleported((S08PacketPlayerPosLook)packet)) {
            return;
         }

         if (currentTime - currentCooldown < (long)this.alertCooldown) {
            return;
         }

         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Flag detected!");
         }

         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("FlagDetector", "You flagged!", NotificationManager.Type.WARNING, 1500L);
         }

         if (this.sound) {
            Util.playSound(Util.Sound.FIREWORK_SMALL, 100);
         }

         currentCooldown = currentTime;
      }

   }

   @EventTarget
   public void onWorldLoad(WorldEvent event) {
      if (event.getType() == WorldEvent.Type.LOAD) {
         long currentTime = System.currentTimeMillis();
         if (this.disableOnJoin) {
            currentCooldown = currentTime + 2000L;
         } else {
            currentCooldown = currentTime;
         }

      }
   }

   private static boolean wasTeleported(S08PacketPlayerPosLook packet) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null) {
         double x = packet.getX() - mc.thePlayer.posX;
         double z = packet.getZ() - mc.thePlayer.posZ;
         double distanceSq = x * x + z * z;
         return distanceSq > 9.0D;
      } else {
         return false;
      }
   }
}
