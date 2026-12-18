package wtf.tatp.meowtils.stats;

import java.util.concurrent.ConcurrentHashMap;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.hypixel.Stats;

public class StatsCache {
   private static final ConcurrentHashMap<String, StatsContainer> CACHE = new ConcurrentHashMap();
   private static final ConcurrentHashMap<String, Long> FAILED = new ConcurrentHashMap();
   private static final long RETRY_DELAY = 300000L;

   public static StatsContainer getValid(String key) {
      if (key == null) {
         return null;
      } else {
         StatsContainer stats = (StatsContainer)CACHE.get(key);
         if (stats == null) {
            return null;
         } else {
            long ttl = (long)((Stats)Module.get(Stats.class)).cache * 60000L;
            if (stats.isExpired(ttl)) {
               CACHE.remove(key);
               return null;
            } else {
               return stats;
            }
         }
      }
   }

   public static boolean canRetry(String key) {
      if (key == null) {
         return false;
      } else {
         Long last = (Long)FAILED.get(key);
         if (last == null) {
            return true;
         } else {
            return System.currentTimeMillis() - last >= 300000L;
         }
      }
   }

   public static void put(String key, StatsContainer stats) {
      if (key != null && stats != null) {
         CACHE.put(key, stats);
         FAILED.remove(key);
      }
   }

   public static void markFailed(String key) {
      if (key != null) {
         FAILED.put(key, System.currentTimeMillis());
      }
   }

   public static void clearCache() {
      CACHE.clear();
      FAILED.clear();
   }
}
