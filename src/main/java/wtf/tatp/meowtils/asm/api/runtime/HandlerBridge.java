package wtf.tatp.meowtils.asm.api.runtime;

import java.lang.instrument.Instrumentation;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.ProtectionDomain;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import wtf.tatp.meowtils.libs.asm.ClassWriter;
import wtf.tatp.meowtils.libs.asm.Label;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;
import wtf.tatp.meowtils.libs.asm.Type;

public final class HandlerBridge {
   private static final String PACKAGE = "wtf/tatp/meowtils/asm/api/runtime/generated/";
   private static final String FIELD = "target";
   public static final String METHOD = "invoke";
   private static final String METHOD_HANDLE = "java/lang/invoke/MethodHandle";
   private static final AtomicInteger COUNTER = new AtomicInteger();
   private static Method defineClass;

   public static Class<?> define(ClassLoader cl, String descriptor, boolean redirect, HandlerBridge.Call original, Instrumentation inst) throws ReflectiveOperationException {
      String name = "wtf/tatp/meowtils/asm/api/runtime/generated/Bridge" + COUNTER.getAndIncrement();
      byte[] bytes = generate(name, descriptor, redirect, original);
      Class<?> bridge = (Class)getDefineClass(inst).invoke(cl, name.replace('/', '.'), bytes, 0, bytes.length, null);
      if (Class.forName(bridge.getName(), false, cl) != bridge) {
         throw new IllegalStateException(cl + " does not find bridge " + bridge.getName());
      } else {
         return bridge;
      }
   }

   public static void setTarget(Class<?> bridge, MethodHandle target) {
      try {
         bridge.getField("target").set((Object)null, target);
      } catch (ReflectiveOperationException var3) {
         throw new IllegalStateException("Bridge " + bridge.getName() + " has no target field", var3);
      }
   }

   public static boolean fallsBack(String descriptor, boolean redirect, HandlerBridge.Call original) {
      if (redirect) {
         return original != null && original.fits(descriptor);
      } else {
         Type[] args = Type.getArgumentTypes(descriptor);
         Type returnType = Type.getReturnType(descriptor);
         return returnType.getSort() == 0 || args.length > 0 && args[0].equals(returnType);
      }
   }

   private static byte[] generate(String name, String descriptor, boolean redirect, HandlerBridge.Call original) {
      Type[] args = Type.getArgumentTypes(descriptor);
      Type returnType = Type.getReturnType(descriptor);
      ClassWriter cw = new ClassWriter(3) {
         protected String getCommonSuperClass(String type1, String type2) {
            return "java/lang/Object";
         }
      };
      cw.visit(52, 4145, name, (String)null, "java/lang/Object", (String[])null);
      cw.visitField(73, "target", "Ljava/lang/invoke/MethodHandle;", (String)null, (Object)null).visitEnd();
      MethodVisitor mv = cw.visitMethod(9, "invoke", descriptor, (String)null, (String[])null);
      mv.visitCode();
      int handleSlot = 0;
      Type[] var9 = args;
      int slot = args.length;

      for(int var11 = 0; var11 < slot; ++var11) {
         Type arg = var9[var11];
         handleSlot += arg.getSize();
      }

      Label fallback = new Label();
      mv.visitFieldInsn(178, name, "target", "Ljava/lang/invoke/MethodHandle;");
      mv.visitVarInsn(58, handleSlot);
      mv.visitVarInsn(25, handleSlot);
      mv.visitJumpInsn(198, fallback);
      mv.visitVarInsn(25, handleSlot);
      slot = 0;
      Type[] var16 = args;
      int var17 = args.length;

      for(int var13 = 0; var13 < var17; ++var13) {
         Type arg = var16[var13];
         mv.visitVarInsn(arg.getOpcode(21), slot);
         slot += arg.getSize();
      }

      mv.visitMethodInsn(182, "java/lang/invoke/MethodHandle", "invokeExact", descriptor, false);
      mv.visitInsn(returnType.getOpcode(172));
      mv.visitLabel(fallback);
      if (redirect) {
         if (fallsBack(descriptor, true, original)) {
            original.emit(mv, args, returnType);
         } else {
            throwUnloaded(mv, name);
         }
      } else if (returnType.getSort() == 0) {
         mv.visitInsn(177);
      } else if (args.length > 0 && args[0].equals(returnType)) {
         mv.visitVarInsn(args[0].getOpcode(21), 0);
         mv.visitInsn(returnType.getOpcode(172));
      } else {
         throwUnloaded(mv, name);
      }

      mv.visitMaxs(0, 0);
      mv.visitEnd();
      cw.visitEnd();
      return cw.toByteArray();
   }

   private static void throwUnloaded(MethodVisitor mv, String name) {
      mv.visitTypeInsn(187, "java/lang/IllegalStateException");
      mv.visitInsn(89);
      mv.visitLdcInsn("Meowtils extension hook was unloaded: " + name);
      mv.visitMethodInsn(183, "java/lang/IllegalStateException", "<init>", "(Ljava/lang/String;)V", false);
      mv.visitInsn(191);
   }

   private static Method getDefineClass(Instrumentation inst) throws ReflectiveOperationException {
      if (defineClass != null) {
         return defineClass;
      } else {
         Method method = ClassLoader.class.getDeclaredMethod("defineClass", String.class, byte[].class, Integer.TYPE, Integer.TYPE, ProtectionDomain.class);

         try {
            method.setAccessible(true);
         } catch (RuntimeException var3) {
            openJavaLang(inst);
            method.setAccessible(true);
         }

         defineClass = method;
         return method;
      }
   }

   private static void openJavaLang(Instrumentation inst) throws ReflectiveOperationException {
      Method getModule = Class.class.getMethod("getModule");
      Object javaBase = getModule.invoke(Object.class);
      Object handlerBridge = getModule.invoke(HandlerBridge.class);
      Class<?> moduleClass = Class.forName("java.lang.Module");
      Method redefineModule = Instrumentation.class.getMethod("redefineModule", moduleClass, Set.class, Map.class, Map.class, Set.class, Map.class);

      try {
         redefineModule.invoke(inst, javaBase, Collections.emptySet(), Collections.emptyMap(), Collections.singletonMap("java.lang", Collections.singleton(handlerBridge)), Collections.emptySet(), Collections.emptyMap());
      } catch (InvocationTargetException var7) {
         throw new IllegalStateException("Could not open java.lang", var7.getCause());
      }
   }

   public static final class Call {
      final int opcode;
      final String owner;
      final String name;
      final String descriptor;

      public Call(int opcode, String owner, String name, String descriptor) {
         this.opcode = opcode;
         this.owner = owner;
         this.name = name;
         this.descriptor = descriptor;
      }

      boolean fits(String handlerDescriptor) {
         Type[] handler = Type.getArgumentTypes(handlerDescriptor);
         Type[] target = Type.getArgumentTypes(this.descriptor);
         int receiver = this.opcode == 184 ? 0 : 1;
         if (handler.length != target.length + receiver) {
            return false;
         } else if (receiver == 1 && !isReference(handler[0])) {
            return false;
         } else {
            for(int i = 0; i < target.length; ++i) {
               if (!compatible(handler[i + receiver], target[i])) {
                  return false;
               }
            }

            return compatible(Type.getReturnType(handlerDescriptor), Type.getReturnType(this.descriptor));
         }
      }

      void emit(MethodVisitor mv, Type[] args, Type returnType) {
         Type[] target = Type.getArgumentTypes(this.descriptor);
         int slot = 0;
         int arg = 0;
         if (this.opcode != 184) {
            mv.visitVarInsn(25, 0);
            cast(mv, args[0], Type.getObjectType(this.owner));
            slot = 1;
            arg = 1;
         }

         Type[] var7 = target;
         int var8 = target.length;

         for(int var9 = 0; var9 < var8; ++var9) {
            Type t = var7[var9];
            Type given = args[arg++];
            mv.visitVarInsn(given.getOpcode(21), slot);
            cast(mv, given, t);
            slot += given.getSize();
         }

         mv.visitMethodInsn(this.opcode, this.owner, this.name, this.descriptor, this.opcode == 185);
         cast(mv, Type.getReturnType(this.descriptor), returnType);
         mv.visitInsn(returnType.getOpcode(172));
      }

      private static void cast(MethodVisitor mv, Type from, Type to) {
         if (isReference(to) && !from.equals(to) && !"java/lang/Object".equals(to.getInternalName())) {
            mv.visitTypeInsn(192, to.getInternalName());
         }

      }

      private static boolean compatible(Type a, Type b) {
         return isReference(a) ? isReference(b) : a.equals(b);
      }

      private static boolean isReference(Type t) {
         return t.getSort() == 10 || t.getSort() == 9;
      }
   }
}
