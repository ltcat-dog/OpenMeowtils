package wtf.tatp.meowtils.asm.api.transformers;

import java.io.File;
import java.util.List;
import wtf.tatp.meowtils.asm.api.hook.Hook;
import wtf.tatp.meowtils.asm.api.hook.HookRegistry;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.asm.api.mappings.RuntimeRemapper;
import wtf.tatp.meowtils.asm.api.visitors.MeowtilsClassVisitor;
import wtf.tatp.meowtils.asm.api.visitors.MeowtilsClassWriter;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassWriter;

public final class MeowtilsTransformer {
   private static volatile boolean initialized = false;
   private static final Object INIT_LOCK = new Object();

   public static void init(File modJar, ClassLoader loader) {
      if (!initialized) {
         synchronized(INIT_LOCK) {
            if (!initialized) {
               MappingEnvironment.init();
               HookRegistry.registerAll(modJar);
               initialized = true;
            }
         }
      }
   }

   public static byte[] transform(String internalName, byte[] bytes, ClassLoader loader) {
      if (isOwnClass(internalName)) {
         bytes = RuntimeRemapper.remap(bytes, MappingEnvironment.getMappings(), MappingEnvironment.getCurrent(), loader);
      }

      List<Hook> hooks = HookRegistry.forClass(internalName);
      if (hooks.isEmpty()) {
         return bytes;
      } else {
         System.out.println("[Meowtils] Transform called for name=" + internalName + " hooks=" + hooks.size());
         ClassReader cr = new ClassReader(bytes);
         ClassWriter cw = new MeowtilsClassWriter(cr, 2, loader);
         cr.accept(new MeowtilsClassVisitor(cw, hooks), 8);
         return cw.toByteArray();
      }
   }

   private static boolean isOwnClass(String internalName) {
      return internalName != null && internalName.startsWith("wtf/tatp/meowtils/") && !internalName.startsWith("wtf/tatp/meowtils/libs/") && !internalName.startsWith("wtf/tatp/meowtils/asm/api/");
   }
}
