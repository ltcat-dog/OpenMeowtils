package wtf.tatp.meowtils.asm.api.loading;

import java.util.Map;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.relauncher.IFMLCallHook;
import wtf.tatp.meowtils.asm.api.hook.HookRegistry;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;

public class MeowtilsLoadingSetup implements IFMLCallHook {
   public void injectData(Map<String, Object> data) {
      MappingEnvironment.init();
      HookRegistry.registerAll();
      Launch.classLoader.registerTransformer("wtf.tatp.meowtils.asm.api.transformers.MeowtilsIClassTransformer");
      System.out.println("[Meowtils] Registered MeowtilsIClassTransformer");
   }

   public Void call() {
      return null;
   }
}
