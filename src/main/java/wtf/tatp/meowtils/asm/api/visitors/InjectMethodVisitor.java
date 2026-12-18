package wtf.tatp.meowtils.asm.api.visitors;

import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;
import wtf.tatp.meowtils.asm.api.hook.InjectHook;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.libs.asm.Label;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;
import wtf.tatp.meowtils.libs.asm.Type;
import wtf.tatp.meowtils.libs.asm.commons.LocalVariablesSorter;

public class InjectMethodVisitor extends LocalVariablesSorter {
   private static final String CALLBACK_INFO = "wtf/tatp/meowtils/asm/api/callback/CallbackInfo";
   private static final String CALLBACK_INFO_RETURNABLE = "wtf/tatp/meowtils/asm/api/callback/CallbackInfoReturnable";
   private final InjectHook hook;
   private final int methodAccess;
   private final Runnable invoked;

   public InjectMethodVisitor(int access, String descriptor, MethodVisitor mv, InjectHook hook, Runnable invoked) {
      super(589824, access, descriptor, mv);
      this.methodAccess = access;
      this.hook = hook;
      this.invoked = invoked;
   }

   public void visitCode() {
      super.visitCode();
      if (this.hook.injectPoint == InjectPoint.HEAD) {
         this.emitCallback(-1);
      }

   }

   public void visitInsn(int opcode) {
      if (this.hook.injectPoint == InjectPoint.RETURN && isReturnCode(opcode)) {
         this.emitCallback(opcode);
      } else {
         super.visitInsn(opcode);
      }
   }

   public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
      if (this.hook.isInvoke() && this.matchesInvoke(owner, name, descriptor)) {
         this.invoked.run();
         if (this.hook.invokeShift == InvokeShift.BEFORE) {
            this.emitCallback(-1);
         }

         super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
         if (this.hook.invokeShift == InvokeShift.AFTER) {
            this.emitCallback(-1);
         }

      } else {
         super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
      }
   }

   private void emitCallback(int returnOpcode) {
      String handlerDescriptor = this.hook.handlerDescriptor != null ? this.hook.handlerDescriptor : descriptorBuilder(this.hook, this.isStatic());
      Type[] args = this.hook.passArgs ? Type.getArgumentTypes(this.hook.descriptor.resolve(MappingEnvironment.getCurrent())) : new Type[0];
      boolean passThis = this.hook.passThis && !this.isStatic();
      boolean returning = returnOpcode != -1;
      Type returnType = Type.getReturnType(this.hook.descriptor.resolve(MappingEnvironment.getCurrent()));
      boolean returnable = returnType != Type.VOID_TYPE;
      int returnLocal = -1;
      if (returning && returnable) {
         returnLocal = this.newLocal(returnType);
         this.visitVarInsn(returnType.getOpcode(54), returnLocal);
      }

      if (!this.hook.cancellable) {
         if (passThis) {
            this.loadThis();
         }

         if (this.hook.passArgs) {
            this.loadArgs(args);
         }

         this.mv.visitMethodInsn(184, this.hook.handlerOwner, this.hook.handlerMethod, handlerDescriptor, false);
         if (returning) {
            if (returnable) {
               this.visitVarInsn(returnType.getOpcode(21), returnLocal);
            }

            this.mv.visitInsn(returnOpcode);
         }

      } else {
         String callbackInfoType = returnable ? "wtf/tatp/meowtils/asm/api/callback/CallbackInfoReturnable" : "wtf/tatp/meowtils/asm/api/callback/CallbackInfo";
         int callbackInfoLocal = this.newLocal(Type.getObjectType(callbackInfoType));
         this.mv.visitTypeInsn(187, callbackInfoType);
         this.mv.visitInsn(89);
         if (returnable) {
            if (returning) {
               this.visitVarInsn(returnType.getOpcode(21), returnLocal);
               this.boxType(returnType);
            } else {
               this.mv.visitInsn(1);
            }

            this.mv.visitMethodInsn(183, callbackInfoType, "<init>", "(Ljava/lang/Object;)V", false);
         } else {
            this.mv.visitMethodInsn(183, callbackInfoType, "<init>", "()V", false);
         }

         this.visitVarInsn(58, callbackInfoLocal);
         if (passThis) {
            this.loadThis();
         }

         if (this.hook.passArgs) {
            this.loadArgs(args);
         }

         this.visitVarInsn(25, callbackInfoLocal);
         this.mv.visitMethodInsn(184, this.hook.handlerOwner, this.hook.handlerMethod, handlerDescriptor, false);
         this.visitVarInsn(25, callbackInfoLocal);
         this.mv.visitMethodInsn(182, "wtf/tatp/meowtils/asm/api/callback/CallbackInfo", "isCancelled", "()Z", false);
         Label label = new Label();
         this.mv.visitJumpInsn(153, label);
         if (!returnable) {
            this.mv.visitInsn(177);
         } else {
            this.visitVarInsn(25, callbackInfoLocal);
            this.mv.visitMethodInsn(182, callbackInfoType, "getReturnValue", "()Ljava/lang/Object;", false);
            this.castType(returnType);
            this.mv.visitInsn(returnType.getOpcode(172));
         }

         this.mv.visitLabel(label);
         if (returning) {
            if (returnable) {
               this.visitVarInsn(returnType.getOpcode(21), returnLocal);
            }

            this.mv.visitInsn(returnOpcode);
         }

      }
   }

   private static boolean isReturnCode(int opcode) {
      return opcode >= 172 && opcode <= 177;
   }

   private void loadArgs(Type[] args) {
      int slot = this.isStatic() ? 0 : 1;
      Type[] var3 = args;
      int var4 = args.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         Type t = var3[var5];
         this.visitVarInsn(t.getOpcode(21), slot);
         slot += t.getSize();
      }

   }

   private void loadThis() {
      this.visitVarInsn(25, 0);
   }

   private boolean isStatic() {
      return (this.methodAccess & 8) != 0;
   }

   private boolean matchesInvoke(String owner, String name, String descriptor) {
      String resolvedOwner = this.hook.invokeOwner.resolve(MappingEnvironment.getCurrent());
      String resolvedName = this.hook.invokeName.resolve(MappingEnvironment.getCurrent());
      return owner.equals(resolvedOwner) && name.equals(resolvedName) && descriptor.equals(this.hook.invokeDescriptor.resolve(MappingEnvironment.getCurrent()));
   }

   private static String descriptorBuilder(InjectHook hook, boolean isStatic) {
      String resolvedDescriptor = hook.descriptor.resolve(MappingEnvironment.getCurrent());
      Type[] args = Type.getArgumentTypes(resolvedDescriptor);
      Type returnType = Type.getReturnType(resolvedDescriptor);
      StringBuilder sb = new StringBuilder("(");
      if (hook.passThis && !isStatic) {
         sb.append('L').append(hook.resolvedClass()).append(';');
      }

      if (hook.passArgs) {
         Type[] var6 = args;
         int var7 = args.length;

         for(int var8 = 0; var8 < var7; ++var8) {
            Type t = var6[var8];
            if (t.getSort() != 10 && t.getSort() != 9) {
               sb.append(t.getDescriptor());
            } else {
               sb.append("Ljava/lang/Object;");
            }
         }
      }

      if (hook.cancellable) {
         boolean returnable = returnType != Type.VOID_TYPE;
         sb.append('L').append(returnable ? "wtf/tatp/meowtils/asm/api/callback/CallbackInfoReturnable" : "wtf/tatp/meowtils/asm/api/callback/CallbackInfo").append(';');
      }

      return sb.append(")V").toString();
   }

   private void castType(Type type) {
      switch(type.getSort()) {
      case 1:
         this.mv.visitTypeInsn(192, "java/lang/Boolean");
         this.mv.visitMethodInsn(182, "java/lang/Boolean", "booleanValue", "()Z", false);
         break;
      case 2:
      case 3:
      case 4:
      default:
         throw new IllegalStateException("Unsupported return type for cancellable: " + type);
      case 5:
         this.mv.visitTypeInsn(192, "java/lang/Integer");
         this.mv.visitMethodInsn(182, "java/lang/Integer", "intValue", "()I", false);
         break;
      case 6:
         this.mv.visitTypeInsn(192, "java/lang/Float");
         this.mv.visitMethodInsn(182, "java/lang/Float", "floatValue", "()F", false);
         break;
      case 7:
         this.mv.visitTypeInsn(192, "java/lang/Long");
         this.mv.visitMethodInsn(182, "java/lang/Long", "longValue", "()J", false);
         break;
      case 8:
         this.mv.visitTypeInsn(192, "java/lang/Double");
         this.mv.visitMethodInsn(182, "java/lang/Double", "doubleValue", "()D", false);
         break;
      case 9:
      case 10:
         this.mv.visitTypeInsn(192, type.getInternalName());
      }

   }

   private void boxType(Type type) {
      switch(type.getSort()) {
      case 1:
         this.mv.visitMethodInsn(184, "java/lang/Boolean", "valueOf", "(Z)Ljava/lang/Boolean;", false);
         break;
      case 2:
         this.mv.visitMethodInsn(184, "java/lang/Character", "valueOf", "(C)Ljava/lang/Character;", false);
         break;
      case 3:
         this.mv.visitMethodInsn(184, "java/lang/Byte", "valueOf", "(B)Ljava/lang/Byte;", false);
         break;
      case 4:
         this.mv.visitMethodInsn(184, "java/lang/Short", "valueOf", "(S)Ljava/lang/Short;", false);
         break;
      case 5:
         this.mv.visitMethodInsn(184, "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", false);
         break;
      case 6:
         this.mv.visitMethodInsn(184, "java/lang/Float", "valueOf", "(F)Ljava/lang/Float;", false);
         break;
      case 7:
         this.mv.visitMethodInsn(184, "java/lang/Long", "valueOf", "(J)Ljava/lang/Long;", false);
         break;
      case 8:
         this.mv.visitMethodInsn(184, "java/lang/Double", "valueOf", "(D)Ljava/lang/Double;", false);
      case 9:
      case 10:
         break;
      default:
         throw new IllegalStateException("Unable to box type: " + type);
      }

   }
}
