package wtf.tatp.meowtils.asm.api.transformers;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;

public final class MeowtilsIClassTransformer implements IClassTransformer {
   public byte[] transform(String name, String transformedName, byte[] basicClass) {
      if (basicClass == null) {
         return null;
      } else {
         String internalName = transformedName.replace('.', '/');
         return MeowtilsTransformer.transform(internalName, basicClass, Launch.classLoader);
      }
   }
}
