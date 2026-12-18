package wtf.tatp.meowtils.module.render;

import java.time.LocalTime;
import org.lwjgl.input.Keyboard;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.BindValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.handler.BindHandler;

public class TimeChanger extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int time = 12;
   @Config
   public boolean realTime = false;
   @Config
   public int increaseKey = 0;
   @Config
   public int decreaseKey = 0;
   private static int tickCounter = 0;

   public TimeChanger() {
      super("TimeChanger", Module.Category.Render);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Changes time clientside.");
      this.addSlider(new SliderValue("Time", 0.0D, 24.0D, 1.0D, "hours", "time", this, Integer.class));
      this.addToggle(new ToggleValue("Use real time", "realTime", this));
      this.addBind(new BindValue("Increase", "increaseKey", this));
      this.addBind(new BindValue("Decrease", "decreaseKey", this));
   }

   public static long getRealTime() {
      LocalTime now = LocalTime.now();
      double totalHours = (double)now.getHour() + (double)now.getMinute() / 60.0D + (double)now.getSecond() / 3600.0D;
      return toIngameTime(totalHours);
   }

   public static long toIngameTime(double hour) {
      double shifted = hour - 6.0D;
      if (shifted < 0.0D) {
         shifted += 24.0D;
      }

      return (long)(shifted * 1000.0D);
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (!Keyboard.isKeyDown(0)) {
            if (!this.realTime) {
               if (this.time >= 0 && this.time <= 24) {
                  ++tickCounter;
                  if (tickCounter >= 2) {
                     tickCounter = 0;
                     if (BindHandler.isDown(this.increaseKey)) {
                        if (this.time > 23) {
                           return;
                        }

                        ++this.time;
                     } else if (BindHandler.isDown(this.decreaseKey)) {
                        if (this.time < 1) {
                           return;
                        }

                        --this.time;
                     }

                  }
               }
            }
         }
      }
   }
}
