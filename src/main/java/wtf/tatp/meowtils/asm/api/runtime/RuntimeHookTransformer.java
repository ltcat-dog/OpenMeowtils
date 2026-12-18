package wtf.tatp.meowtils.asm.api.runtime;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;
import java.util.Collections;
import java.util.List;
import wtf.tatp.meowtils.asm.api.hook.Hook;
import wtf.tatp.meowtils.asm.api.visitors.MeowtilsClassVisitor;
import wtf.tatp.meowtils.asm.api.visitors.MeowtilsClassWriter;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassWriter;

final class RuntimeHookTransformer implements ClassFileTransformer {
   public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) {
      if (className != null && classfileBuffer != null) {
         if (classBeingRedefined != null) {
            RuntimeHookManager.redefining(className);
         }

         List<Hook> hooks = RuntimeHookManager.hooksFor(className);
         if (!hooks.isEmpty() && RuntimeHookManager.canSeeBridges(loader)) {
            try {
               ClassReader cr = new ClassReader(classfileBuffer);
               ClassWriter cw = new MeowtilsClassWriter(cr, 2, loader);
               MeowtilsClassVisitor cv = new MeowtilsClassVisitor(cw, hooks);
               cr.accept(cv, 8);
               RuntimeHookManager.transformed(className, cv.unmatched(), cv.redirectOpcodes(), (Throwable)null);
               return cw.toByteArray();
            } catch (Throwable var10) {
               System.err.println("[Meowtils] Failed applying runtime hooks to " + className + ": " + var10);
               var10.printStackTrace();
               RuntimeHookManager.transformed(className, Collections.emptyList(), Collections.emptyMap(), var10);
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }
}
