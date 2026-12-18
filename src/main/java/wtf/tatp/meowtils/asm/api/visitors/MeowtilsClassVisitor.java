package wtf.tatp.meowtils.asm.api.visitors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import wtf.tatp.meowtils.asm.api.hook.Hook;
import wtf.tatp.meowtils.asm.api.hook.InjectHook;
import wtf.tatp.meowtils.asm.api.hook.ModifyVariableHook;
import wtf.tatp.meowtils.asm.api.hook.RedirectHook;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.libs.asm.ClassVisitor;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;

public class MeowtilsClassVisitor extends ClassVisitor {
   private final List<Hook> hooks;
   private final Set<Hook> matched = new HashSet();
   private final Set<Hook> called = new HashSet();
   private final Map<Hook, Set<Integer>> redirectOpcodes = new HashMap();
   private String className;

   public MeowtilsClassVisitor(ClassVisitor cv, List<Hook> hooks) {
      super(589824, cv);
      this.hooks = hooks;
   }

   public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
      MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
      Iterator var7 = this.hooks.iterator();

      while(var7.hasNext()) {
         Hook hook = (Hook)var7.next();
         if (hook.resolvedMethod().equals(name) && hook.descriptor.resolve(MappingEnvironment.getCurrent()).equals(descriptor)) {
            this.matched.add(hook);
            if (hook instanceof InjectHook) {
               mv = new InjectMethodVisitor(access, descriptor, (MethodVisitor)mv, (InjectHook)hook, () -> {
                  this.called.add(hook);
               });
            } else if (hook instanceof RedirectHook) {
               mv = new RedirectMethodVisitor((MethodVisitor)mv, (RedirectHook)hook, (opcode) -> {
                  this.called.add(hook);
                  ((Set)this.redirectOpcodes.computeIfAbsent(hook, (k) -> {
                     return new HashSet();
                  })).add(opcode);
               });
            } else if (hook instanceof ModifyVariableHook) {
               mv = new ModifyVariableMethodVisitor(access, descriptor, (MethodVisitor)mv, (ModifyVariableHook)hook);
            }
         }
      }

      return (MethodVisitor)mv;
   }

   public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
      this.className = name;
      super.visit(version, access, name, signature, superName, interfaces);
   }

   public List<Hook> unmatched() {
      List<Hook> result = new ArrayList();
      Iterator var2 = this.hooks.iterator();

      while(var2.hasNext()) {
         Hook hook = (Hook)var2.next();
         if (!this.matched.contains(hook)) {
            result.add(hook);
         }
      }

      return result;
   }

   private static String expectedCall(Hook hook) {
      if (hook instanceof RedirectHook) {
         return simpleName(((RedirectHook)hook).targetOwner.mcp) + "." + ((RedirectHook)hook).targetMethod.mcp;
      } else {
         return hook instanceof InjectHook && ((InjectHook)hook).isInvoke() ? simpleName(((InjectHook)hook).invokeOwner.mcp) + "." + ((InjectHook)hook).invokeName.mcp : null;
      }
   }

   private static String simpleName(String name) {
      return name.substring(name.lastIndexOf(47) + 1);
   }

   public Map<Hook, Set<Integer>> redirectOpcodes() {
      return this.redirectOpcodes;
   }

   public void visitEnd() {
      Iterator var1 = this.hooks.iterator();

      while(var1.hasNext()) {
         Hook hook = (Hook)var1.next();
         if (!this.matched.contains(hook)) {
            System.out.println("[Meowtils] Hook matched nothing in " + this.className + ": " + hook.resolvedMethod() + hook.descriptor.resolve(MappingEnvironment.getCurrent()));
         } else if (!this.called.contains(hook) && expectedCall(hook) != null) {
            System.out.println("[Meowtils] " + (hook instanceof RedirectHook ? "Redirect" : "Invoke") + " in " + simpleName(hook.targetClass.mcp) + "." + hook.methodName.mcp + " matched no calls to " + expectedCall(hook));
         }
      }

      super.visitEnd();
   }
}
