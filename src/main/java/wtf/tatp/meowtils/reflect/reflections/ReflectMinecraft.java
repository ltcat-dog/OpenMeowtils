package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectMinecraft {
   public static final ReflectMinecraft INSTANCE = new ReflectMinecraft();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/Minecraft", "net/minecraft/client/Minecraft", "ave");
   private final ReflectField leftClickCounter;
   private final ReflectField timer;

   public ReflectMinecraft() {
      this.leftClickCounter = this.owner.field("leftClickCounter", "field_71429_W", "f_12143847", "ag");
      this.timer = this.owner.field("timer", "field_71428_T", "f_45385386", "Y");
   }

   public void setLeftClickCounter(Minecraft mc, int value) {
      this.leftClickCounter.setInt(mc, value);
   }

   public Timer getTimer(Minecraft mc) {
      return (Timer)this.timer.getTyped(mc);
   }
}
