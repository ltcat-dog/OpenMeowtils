package wtf.tatp.meowtils.module.render;

import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.hudeditor.HudEntry;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.module.advanced.AutoSwap;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Util;

public class BlockCount extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int red = 255;
   @Config
   public int green = 255;
   @Config
   public int blue = 255;
   @Config
   public float scale = 1.0F;
   @Config
   public int threshold = 4;
   @Config
   public boolean alert = true;
   @Config
   public boolean sound = true;
   @Config
   public int posX = 1;
   @Config
   public int posY = 1;
   @Config
   public boolean suffix = false;
   @Config
   public boolean fadeOut = true;
   private static final long FADE_TIME = 700L;
   private static boolean alerted = false;
   private static long lastUpdate = 0L;
   private static int lastBlockCount = 0;

   public BlockCount() {
      super("BlockCount", Module.Category.Render);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Displays block count on screen.");
      ColorLink color = new ColorLink("red", "green", "blue", this);
      this.addColor(new ColorValue("Text color", color));
      this.addSaturation(new SaturationValue(color));
      this.addBrightness(new BrightnessValue(color));
      this.addSlider(new SliderValue("Scale", 0.5D, 1.5D, 0.05D, (String)null, "scale", this, Float.TYPE));
      this.addSlider(new SliderValue("Alert threshold", 1.0D, 16.0D, 1.0D, "blocks", "threshold", this, Integer.TYPE));
      this.addToggle(new ToggleValue("Ping sound", "sound", this));
      this.addToggle(new ToggleValue("Alert when low", "alert", this));
      this.addToggle(new ToggleValue("Show suffix", "suffix", this));
      this.addToggle(new ToggleValue("Fade out", "fadeOut", this));
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         long currentTime = System.currentTimeMillis();
         int totalCount = 0;
         if (this.mc.thePlayer.getHeldItem() != null && this.mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock && this.mc.currentScreen == null) {
            int color;
            if (!((AutoSwap)Module.get(AutoSwap.class)).enabled) {
               totalCount = this.mc.thePlayer.getHeldItem().stackSize;
            } else {
               for(color = 0; color < 9; ++color) {
                  ItemStack stack = this.mc.thePlayer.inventory.getStackInSlot(color);
                  if (stack != null && AutoSwap.isValidBlock(stack)) {
                     totalCount += stack.stackSize;
                  }
               }

               if (totalCount == 0) {
                  return;
               }
            }

            if (totalCount != lastBlockCount) {
               lastBlockCount = totalCount;
               lastUpdate = currentTime;
            }

            color = totalCount <= this.threshold ? ColorUtil.getRGBFromFormatting(EnumChatFormatting.DARK_RED) : ColorUtil.rgb(this.red, this.green, this.blue);
            if (this.fadeOut) {
               long elapsedTime = currentTime - lastUpdate;
               if (elapsedTime >= 700L) {
                  long fadeElapsed = elapsedTime - 700L;
                  int alpha = Math.max(0, 255 - (int)(fadeElapsed * 255L / 700L));
                  if (alpha <= 10) {
                     return;
                  }

                  color = totalCount <= this.threshold ? ColorUtil.rgba(170, 0, 0, alpha) : ColorUtil.rgba(this.red, this.green, this.blue, alpha);
               }
            }

            String text = this.suffix ? String.valueOf(totalCount) + EnumChatFormatting.WHITE + " Blocks" : String.valueOf(totalCount);
            Meowtils.drawString(text, this.posX, this.posY, this.scale, color);
         }

         String end;
         if (GuiUtil.inEditor()) {
            end = this.suffix ? "64 Blocks" : "64";
            Meowtils.drawString(end, this.posX, this.posY, this.scale, ColorUtil.rgb(this.red, this.green, this.blue));
         }

         if (totalCount == this.threshold && !alerted) {
            if (this.alert) {
               end = this.threshold == 1 ? " block left!" : " blocks left!";
               if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
                  Meowtils.addMessage(EnumChatFormatting.RED + "You only have " + totalCount + end);
               }

               if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
                  NotificationManager.show("BlockCount", EnumChatFormatting.RED + String.valueOf(totalCount) + end, NotificationManager.Type.ALERT, 1500L);
               }
            }

            if (this.sound) {
               Util.playSound(Util.Sound.PING_DEEP, 100);
            }

            alerted = true;
         } else if (totalCount > this.threshold) {
            alerted = false;
         }

      }
   }

   public List<HudEntry> hudEditor() {
      return Collections.singletonList(new HudEntry((String)null, this, "posX", "posY", () -> {
         return GuiUtil.getHudBounds("576 Blocks", 1, this.scale);
      }));
   }

   public void onReset() {
      lastUpdate = 0L;
      lastBlockCount = 0;
   }
}
