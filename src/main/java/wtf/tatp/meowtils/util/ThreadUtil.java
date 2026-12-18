package wtf.tatp.meowtils.util;

import net.minecraft.client.Minecraft;
import wtf.tatp.meowtils.Meowtils;

public final class ThreadUtil {
   public static boolean isMainThread() {
      Minecraft mc = Minecraft.getMinecraft();
      return mc == null || mc.isCallingFromMinecraftThread();
   }

   public static void runOnMain(Runnable task) {
      if (task != null) {
         if (isMainThread()) {
            task.run();
         } else {
            Minecraft.getMinecraft().addScheduledTask(() -> {
               try {
                  task.run();
               } catch (Throwable var2) {
                  Meowtils.error("Main thread task failed: " + var2);
                  var2.printStackTrace();
               }

            });
         }
      }
   }
}
