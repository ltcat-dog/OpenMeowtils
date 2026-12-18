package wtf.tatp.meowtils.module.render;

import java.util.Collections;
import java.util.List;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.hudeditor.HudEntry;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.handler.LatencyHandler;

public class PingHUD extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int posX = 0;
   @Config
   public int posY = 0;
   @Config
   public float scale = 1.0F;
   @Config
   public boolean text = true;
   @Config
   public boolean brackets = true;
   @Config
   public boolean dynamicColor = true;
   private static final long PING_FREQUENCY = 60000L;
   private static long lastPingTime = 0L;
   private static int ping;

   public PingHUD() {
      super("PingHUD", Module.Category.Render);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Displays your ping.");
      this.addSlider(new SliderValue("Scale", 0.5D, 1.5D, 0.05D, (String)null, "scale", this, Float.TYPE));
      this.addToggle(new ToggleValue("Dynamic color", "dynamicColor", this));
      this.addToggle(new ToggleValue("Text", "text", this));
      this.addToggle(new ToggleValue("Brackets", "brackets", this));
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         long now = System.currentTimeMillis();
         if (now - lastPingTime >= 60000L) {
            lastPingTime = now;
            ServerData serverData = this.mc.getCurrentServerData();
            if (serverData != null) {
               LatencyHandler.ping(serverData, (p) -> {
                  ping = p;
               });
               lastPingTime = now;
               Meowtils.info("Pinged server: " + serverData.serverIP);
            }
         }

      }
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (GuiUtil.inEditor() || this.mc.currentScreen == null) {
            ping = this.mc.isSingleplayer() ? 0 : ping;
            String pingText = this.text ? "Ping: " : "";
            String hudText = (this.brackets ? "[" : "") + pingText + this.getColor() + ping + "ms" + (this.brackets ? EnumChatFormatting.WHITE + "]" : "");
            Meowtils.drawString(hudText, this.posX, this.posY, this.scale, -1);
         }
      }
   }

   private EnumChatFormatting getColor() {
      return this.dynamicColor ? LatencyHandler.getLatencyColor(ping) : EnumChatFormatting.WHITE;
   }

   public List<HudEntry> hudEditor() {
      return Collections.singletonList(new HudEntry((String)null, this, "posX", "posY", () -> {
         return GuiUtil.getHudBounds("[Ping: 1000ms]", 1, this.scale);
      }));
   }

   public void onReset() {
      lastPingTime = 0L;
   }

   public void onDisable() {
      lastPingTime = 0L;
   }
}
