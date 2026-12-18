package wtf.tatp.meowtils.manager.lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import wtf.tatp.meowtils.stats.StatsContainer;

public class UrchinManager {
   private static final Object LOCK = new Object();
   private static final Map<String, UrchinManager.Entry> taggedPlayers = new HashMap();

   public static void put(String name, String uuid, List<StatsContainer.UrchinTag> tags) {
      if (name != null && !name.isEmpty()) {
         UrchinManager.Entry entry = new UrchinManager.Entry();
         entry.name = name;
         entry.uuid = uuid;
         entry.tags = tags;
         synchronized(LOCK) {
            taggedPlayers.entrySet().removeIf((e) -> {
               return uuid != null && !uuid.isEmpty() && uuid.equalsIgnoreCase(((UrchinManager.Entry)e.getValue()).uuid);
            });
            taggedPlayers.put(name.toLowerCase(), entry);
         }
      }
   }

   public static void remove(String name, String uuid) {
      synchronized(LOCK) {
         if (name != null && !name.isEmpty()) {
            taggedPlayers.remove(name.toLowerCase());
         }

         if (uuid != null && !uuid.isEmpty()) {
            taggedPlayers.entrySet().removeIf((e) -> {
               return uuid.equalsIgnoreCase(((UrchinManager.Entry)e.getValue()).uuid);
            });
         }

      }
   }

   public static UrchinManager.Entry get(String name) {
      if (name != null && !name.isEmpty()) {
         synchronized(LOCK) {
            return (UrchinManager.Entry)taggedPlayers.get(name.toLowerCase());
         }
      } else {
         return null;
      }
   }

   public static void clear() {
      synchronized(LOCK) {
         taggedPlayers.clear();
      }
   }

   public static class Entry {
      public String name;
      public String uuid;
      public List<StatsContainer.UrchinTag> tags;
   }
}
