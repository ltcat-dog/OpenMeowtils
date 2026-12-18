package wtf.tatp.meowtils.stats;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.event.WorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;

public class StatsManager {
   private static final int MAX_CONCURRENT = 10;
   private static final int MAX_QUEUED = 250;
   private static final long TIMEOUT = 15000L;
   private static final Object LOCK = new Object();
   private static final HashMap<String, StatsManager.FetchTask> TASKS = new HashMap();
   private static final ArrayDeque<StatsManager.FetchTask> QUEUE = new ArrayDeque();
   private static int active = 0;
   private static boolean pollScheduled = false;
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor((r) -> {
      Thread t = new Thread(r, "Meowtils-Stats-Scheduler");
      t.setDaemon(true);
      return t;
   });
   private static final ExecutorService FETCH_POOL = Executors.newFixedThreadPool(11, (r) -> {
      Thread t = new Thread(r, "Meowtils-Stats-Fetch");
      t.setDaemon(true);
      return t;
   });

   public static void request(String name, StatsSource source, StatsManager.Callback callback) {
      if (name != null && !name.isEmpty() && source != null) {
         String key = source.getId() + ":" + name.toLowerCase();
         StatsContainer cached = StatsCache.getValid(key);
         if (cached != null) {
            callback(callback, cached);
         } else if (!StatsCache.canRetry(key)) {
            callback(callback, (StatsContainer)null);
         } else {
            boolean dropped = false;
            synchronized(LOCK) {
               StatsManager.FetchTask existing = (StatsManager.FetchTask)TASKS.get(key);
               if (existing != null) {
                  existing.addCallback(callback);
                  return;
               }

               if (QUEUE.size() >= 250) {
                  dropped = true;
               } else {
                  StatsManager.FetchTask task = new StatsManager.FetchTask(name.toLowerCase(), key, source);
                  task.addCallback(callback);
                  TASKS.put(key, task);
                  QUEUE.add(task);
                  ensurePoll();
               }
            }

            if (dropped) {
               callback(callback, (StatsContainer)null);
            }

         }
      } else {
         callback(callback, (StatsContainer)null);
      }
   }

   private static void ensurePoll() {
      if (!pollScheduled) {
         pollScheduled = true;

         try {
            SCHEDULER.execute(StatsManager::poll);
         } catch (RejectedExecutionException var1) {
            pollScheduled = false;
         }

      }
   }

   private static void poll() {
      StatsManager.FetchTask task;
      synchronized(LOCK) {
         if (QUEUE.isEmpty() || active >= 10) {
            pollScheduled = false;
            return;
         }

         task = (StatsManager.FetchTask)QUEUE.poll();
         task.currentlyFetching = true;
         ++active;
      }

      fetch(task);

      long delay;
      try {
         delay = Math.max(0L, task.source.getCooldown());
      } catch (Throwable var8) {
         delay = 100L;
      }

      try {
         SCHEDULER.schedule(StatsManager::poll, delay, TimeUnit.MILLISECONDS);
      } catch (RejectedExecutionException var7) {
         synchronized(LOCK) {
            pollScheduled = false;
         }
      }

   }

   private static void fetch(StatsManager.FetchTask task) {
      AtomicBoolean fetchDone = new AtomicBoolean(false);
      ScheduledFuture timeLimit = SCHEDULER.schedule(() -> {
         if (finish(task, (StatsContainer)null, fetchDone)) {
            Meowtils.error("Stats fetch timed out for: " + task.name);
         }

      }, 15000L, TimeUnit.MILLISECONDS);

      try {
         FETCH_POOL.execute(() -> {
            StatsContainer result = null;

            try {
               result = task.source.fetch(task.name);
            } catch (Throwable var5) {
               Meowtils.error("Stats fetch error: " + task.name + ", " + var5);
            }

            timeLimit.cancel(false);
            finish(task, result, fetchDone);
         });
      } catch (Throwable var4) {
         timeLimit.cancel(false);
         finish(task, (StatsContainer)null, fetchDone);
      }

   }

   private static boolean finish(StatsManager.FetchTask task, StatsContainer stats, AtomicBoolean fetchDone) {
      if (!fetchDone.compareAndSet(false, true)) {
         return false;
      } else {
         if (stats != null) {
            StatsCache.put(task.key, stats);
         } else {
            StatsCache.markFailed(task.key);
         }

         List callbacks;
         synchronized(LOCK) {
            TASKS.remove(task.key);
            if (active > 0) {
               --active;
            }

            callbacks = task.callbacks;
            task.callbacks = null;
            if (!QUEUE.isEmpty()) {
               ensurePoll();
            }
         }

         if (callbacks != null) {
            Iterator var4 = callbacks.iterator();

            while(var4.hasNext()) {
               StatsManager.Callback c = (StatsManager.Callback)var4.next();
               callback(c, stats);
            }
         }

         return true;
      }
   }

   private static void callback(StatsManager.Callback callback, StatsContainer stats) {
      Minecraft mc = Minecraft.getMinecraft();
      if (callback != null) {
         mc.addScheduledTask(() -> {
            if (mc.theWorld != null) {
               try {
                  callback.call(stats);
               } catch (Throwable var4) {
                  Meowtils.error("Stats callback failed: " + var4);
               }

            }
         });
      }
   }

   @EventTarget
   public void onWorldUnload(WorldEvent event) {
      if (event.getType() == WorldEvent.Type.UNLOAD) {
         synchronized(LOCK) {
            QUEUE.clear();
            Iterator iterator = TASKS.values().iterator();

            while(iterator.hasNext()) {
               StatsManager.FetchTask task = (StatsManager.FetchTask)iterator.next();
               task.callbacks = null;
               if (!task.currentlyFetching) {
                  iterator.remove();
               }
            }
         }
      }

   }

   private static final class FetchTask {
      final String name;
      final String key;
      final StatsSource source;
      List<StatsManager.Callback> callbacks;
      boolean currentlyFetching;

      FetchTask(String name, String key, StatsSource source) {
         this.name = name;
         this.key = key;
         this.source = source;
      }

      void addCallback(StatsManager.Callback callback) {
         if (callback != null) {
            if (this.callbacks == null) {
               this.callbacks = new ArrayList();
            }

            this.callbacks.add(callback);
         }
      }
   }

   public interface Callback {
      void call(StatsContainer var1);
   }
}
