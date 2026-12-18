package wtf.tatp.meowtils.module.skywars;

import java.awt.Color;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.RenderWorldLastEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Render;

public class StrengthESP extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int red = 255;
   @Config
   public int green = 0;
   @Config
   public int blue = 0;
   @Config
   public boolean fillBox = true;
   @Config
   public String mode = "3D";
   @Config
   public boolean fadeOut = true;
   private static final Map<String, Long> RECENT_KILLERS = new HashMap();
   private static final String[] KILL_MESSAGES = new String[]{" by ", " to ", " with ", " of ", " from ", " knight ", " for ", " on ", " league "};

   public StrengthESP() {
      super("StrengthESP", Module.Category.Skywars);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Renders a box on players who have the Strength effect.");
      this.addMode(new ModeValue("Mode", Arrays.asList("3D", "2D"), "mode", this));
      ColorLink color = new ColorLink("red", "green", "blue", this);
      this.addColor(new ColorValue("ESP color", color));
      this.addSaturation(new SaturationValue(color));
      this.addBrightness(new BrightnessValue(color));
      this.addToggle(new ToggleValue("Fill entire box", "fillBox", this));
      this.addToggle(new ToggleValue("Fade out", "fadeOut", this));
   }

   @EventTarget
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (this.mc.theWorld != null && this.mc.thePlayer != null) {
         long currentTime = System.currentTimeMillis();
         boolean use3D = this.mode.equalsIgnoreCase("3D");
         Iterator var5 = this.mc.theWorld.playerEntities.iterator();

         while(var5.hasNext()) {
            EntityPlayer player = (EntityPlayer)var5.next();
            if (player != null && player != this.mc.thePlayer) {
               String name = player.getName();
               Long killTime = (Long)RECENT_KILLERS.get(name);
               if (killTime != null) {
                  long elapsed = currentTime - killTime;
                  if (elapsed <= 5000L) {
                     int alpha = 255;
                     if (this.fadeOut) {
                        float fadeProgress = (float)elapsed / 5000.0F;
                        alpha = (int)(150.0F * (1.0F - fadeProgress));
                     }

                     Color color = ColorUtil.getColor(this.red, this.green, this.blue, alpha);
                     Render.drawEntityBox(player, use3D, this.fillBox, color, true, color, 0.1D, 0.1D, 0.1D, false);
                  }
               }
            }
         }

      }
   }

   @EventTarget
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() == 0) {
         if (!Skywars.GAME.isNotActive()) {
            String msg = event.getComponent().getUnformattedText();
            if (msg.endsWith(".")) {
               String killer = null;
               String[] var4 = KILL_MESSAGES;
               int var5 = var4.length;

               for(int var6 = 0; var6 < var5; ++var6) {
                  String killMsg = var4[var6];
                  int index = msg.lastIndexOf(killMsg);
                  if (index != -1) {
                     killer = msg.substring(index + killMsg.length(), msg.length() - 1);
                     break;
                  }
               }

               if (killer != null) {
                  if (killer.matches("\\w{1,16}")) {
                     RECENT_KILLERS.put(killer, System.currentTimeMillis());
                  }
               }
            }
         }
      }
   }

   public void onReset() {
      RECENT_KILLERS.clear();
   }
}
