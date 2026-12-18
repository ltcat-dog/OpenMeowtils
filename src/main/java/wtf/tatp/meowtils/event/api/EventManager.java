package wtf.tatp.meowtils.event.api;

import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventManager {
   private static final EnumMap<EventPriority, List<ListenerMethod>> LISTENERS = new EnumMap(EventPriority.class);

   public static synchronized void register(Object listener) {
      Method[] var1 = listener.getClass().getDeclaredMethods();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         Method method = var1[var3];
         EventTarget target = (EventTarget)method.getAnnotation(EventTarget.class);
         if (target != null && method.getParameterCount() == 1 && Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
            Class<? extends Event> eventType = method.getParameterTypes()[0].asSubclass(Event.class);
            List<ListenerMethod> listeners = (List)LISTENERS.get(target.priority());
            boolean alreadyRegistered = listeners.stream().anyMatch((existing) -> {
               return existing.owner == listener && existing.method.equals(method) && existing.eventType == eventType;
            });
            if (!alreadyRegistered) {
               listeners.add(new ListenerMethod(listener, method, target.priority(), eventType));
            }
         }
      }

   }

   public static synchronized void unregister(Object listener) {
      Iterator var1 = LISTENERS.values().iterator();

      while(var1.hasNext()) {
         List<ListenerMethod> list = (List)var1.next();
         list.removeIf((lm) -> {
            return lm.owner == listener;
         });
      }

   }

   public static void post(Event event) {
      EventPriority[] var1 = EventPriority.values();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         EventPriority priority = var1[var3];
         Iterator var5 = ((List)LISTENERS.get(priority)).iterator();

         while(var5.hasNext()) {
            ListenerMethod lm = (ListenerMethod)var5.next();
            if (lm.eventType.isAssignableFrom(event.getClass())) {
               lm.invoke(event);
               if (event.isCancelled()) {
                  return;
               }
            }
         }
      }

   }

   static {
      EventPriority[] var0 = EventPriority.values();
      int var1 = var0.length;

      for(int var2 = 0; var2 < var1; ++var2) {
         EventPriority priority = var0[var2];
         LISTENERS.put(priority, new CopyOnWriteArrayList());
      }

   }
}
