package wtf.tatp.meowtils.asm.api.visitors;

import wtf.tatp.meowtils.asm.api.hook.ModifyVariableHook;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;
import wtf.tatp.meowtils.libs.asm.Type;
import wtf.tatp.meowtils.libs.asm.commons.LocalVariablesSorter;

public class ModifyVariableMethodVisitor extends LocalVariablesSorter {
   private final ModifyVariableHook hook;
   private final int methodAccess;
   private final Type type;
   private final int slot;

   public ModifyVariableMethodVisitor(int methodAccess, String descriptor, MethodVisitor mv, ModifyVariableHook hook) {
      super(589824, methodAccess, descriptor, mv);
      this.methodAccess = methodAccess;
      this.hook = hook;
      Type[] args = Type.getArgumentTypes(hook.descriptor.resolve(MappingEnvironment.getCurrent()));
      this.type = args[hook.ordinal];
      this.slot = getSlot(args, hook.ordinal, this.isStatic());
   }

   public void visitCode() {
      super.visitCode();
      this.emitOverwrite();
   }

   private void emitOverwrite() {
      boolean isObject = this.type.getSort() == 10 || this.type.getSort() == 9;
      String handlerDescriptor = this.hook.handlerDescriptor != null ? this.hook.handlerDescriptor : this.descriptorBuilder(isObject);
      this.visitVarInsn(this.type.getOpcode(21), this.slot);
      this.mv.visitMethodInsn(184, this.hook.handlerOwner, this.hook.handlerMethod, handlerDescriptor, false);
      if (isObject) {
         this.mv.visitTypeInsn(192, this.type.getInternalName());
      }

      this.visitVarInsn(this.type.getOpcode(54), this.slot);
   }

   private String descriptorBuilder(boolean isObject) {
      String des = isObject ? "Ljava/lang/Object;" : this.type.getDescriptor();
      return "(" + des + ")" + des;
   }

   private static int getSlot(Type[] args, int ordinal, boolean isStatic) {
      int slot = isStatic ? 0 : 1;

      for(int i = 0; i < ordinal; ++i) {
         slot += args[i].getSize();
      }

      return slot;
   }

   private boolean isStatic() {
      return (this.methodAccess & 8) != 0;
   }
}
