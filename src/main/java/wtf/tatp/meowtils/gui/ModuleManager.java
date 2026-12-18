package wtf.tatp.meowtils.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.extension.ExtensionManager;
import wtf.tatp.meowtils.module.RegisterModule;

public class ModuleManager {
   private static final List<Module> MODULES = new ArrayList();
   private static final Map<Class<? extends Module>, Module> BY_CLASS = new HashMap();
   private static final Comparator<Module> ORDER;

   public static void register(Module... mods) {
      Module[] var1 = mods;
      int var2 = mods.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         Module module = var1[var3];
         if (!BY_CLASS.containsKey(module.getClass())) {
            MODULES.add(module);
            BY_CLASS.put(module.getClass(), module);
         }
      }

      MODULES.sort(ORDER);
   }

   public static void unregister(Module module) {
      MODULES.remove(module);
      BY_CLASS.remove(module.getClass());
   }

   public static List<Module> getModules() {
      return MODULES;
   }

   public static <T extends Module> T get(Class<T> clazz) {
      if (BY_CLASS.get(clazz) == null) {
         throw new IllegalStateException("Module is not registered: " + clazz.getSimpleName());
      } else {
         return clazz.cast(BY_CLASS.get(clazz));
      }
   }

   static {
      ORDER = Comparator.comparingInt(Module::getSortingIndex).thenComparing(Module::getName, String.CASE_INSENSITIVE_ORDER);
      RegisterModule.init();
      ExtensionManager.load(Meowtils.EXTENSION_DIR);
   }
}
