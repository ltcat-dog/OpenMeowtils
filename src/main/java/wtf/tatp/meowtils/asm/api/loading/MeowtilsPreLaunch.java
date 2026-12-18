package wtf.tatp.meowtils.asm.api.loading;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import wtf.tatp.meowtils.asm.api.hook.HookRegistry;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.asm.api.transformers.MeowtilsKnotTransformer;

public class MeowtilsPreLaunch implements PreLaunchEntrypoint {
   public void onPreLaunch() {
      MappingEnvironment.init();
      HookRegistry.registerAll();

      try {
         MeowtilsKnotTransformer.install(MeowtilsPreLaunch.class.getClassLoader());
      } catch (ReflectiveOperationException var2) {
         throw new RuntimeException("Failed to install Meowtils transformer into Knot", var2);
      }

      System.out.println("[Meowtils] Ran MeowtilsPreLaunch");
   }
}
