package wtf.tatp.meowtils.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.event.api.EventTarget;

public class DelayedTask {
   private static final Queue<DelayedTask> PENDING = new ConcurrentLinkedQueue();
   private static final List<DelayedTask> ACTIVE = new ArrayList();
   private final Runnable runnable;
   private int counter;

   public DelayedTask(Runnable task, int ticks) {
      this.runnable = task;
      this.counter = ticks;
      PENDING.add(this);
   }

   static {
      EventManager.register(new DelayedTask.Tick());
   }

   private static final class Tick {
      private Tick() {
      }

      @EventTarget
      public void onClientTick(ClientTickEvent event) {
         if (event.getPhase() == ClientTickEvent.Phase.PRE) {
            DelayedTask pending;
            while((pending = (DelayedTask)DelayedTask.PENDING.poll()) != null) {
               DelayedTask.ACTIVE.add(pending);
            }

            if (!DelayedTask.ACTIVE.isEmpty()) {
               Minecraft mc = Minecraft.getMinecraft();
               Iterator iterator = DelayedTask.ACTIVE.iterator();

               while(iterator.hasNext()) {
                  DelayedTask task = (DelayedTask)iterator.next();
                  if (task.counter-- <= 0) {
                     iterator.remove();
                     if (mc.theWorld != null && mc.thePlayer != null) {
                        try {
                           task.runnable.run();
                        } catch (Throwable var7) {
                           var7.printStackTrace();
                        }
                     }
                  }
               }

            }
         }
      }
   }
}
