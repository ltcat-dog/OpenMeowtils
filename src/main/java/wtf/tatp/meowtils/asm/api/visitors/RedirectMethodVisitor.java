package wtf.tatp.meowtils.asm.api.visitors;

import java.util.function.IntConsumer;
import wtf.tatp.meowtils.asm.api.hook.RedirectHook;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;
import wtf.tatp.meowtils.libs.asm.Type;

public class RedirectMethodVisitor extends MethodVisitor {
   private final RedirectHook hook;
   private final String resolvedTargetOwner;
   private final String resolvedTargetName;
   private final IntConsumer replaced;
   private int occurence;

   public RedirectMethodVisitor(MethodVisitor mv, RedirectHook hook) {
      this(mv, hook, (IntConsumer)null);
   }

   public RedirectMethodVisitor(MethodVisitor mv, RedirectHook hook, IntConsumer replaced) {
      super(589824, mv);
      this.occurence = 0;
      this.hook = hook;
      this.replaced = replaced;
      this.resolvedTargetOwner = hook.targetOwner.resolve(MappingEnvironment.getCurrent()).replace('.', '/');
      this.resolvedTargetName = hook.targetMethod.resolve(MappingEnvironment.getCurrent());
   }

   public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
      boolean matches = owner.equals(this.resolvedTargetOwner) && name.equals(this.resolvedTargetName) && descriptor.equals(this.hook.targetDescriptor.resolve(MappingEnvironment.getCurrent()));
      if (matches) {
         boolean ordinal = this.hook.ordinal < 0 || this.occurence == this.hook.ordinal;
         ++this.occurence;
         if (ordinal) {
            if (this.replaced != null) {
               this.replaced.accept(opcode);
            }

            String handlerDescriptor = this.hook.handlerDescriptor != null ? this.hook.handlerDescriptor : descriptorBuilder(this.hook, opcode);
            super.visitMethodInsn(184, this.hook.handlerOwner, this.hook.handlerMethod, handlerDescriptor, false);
            return;
         }
      }

      super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
   }

   private static String descriptorBuilder(RedirectHook hook, int opcode) {
      String resolvedDescriptor = hook.targetDescriptor.resolve(MappingEnvironment.getCurrent());
      Type[] args = Type.getArgumentTypes(resolvedDescriptor);
      Type returnType = Type.getReturnType(resolvedDescriptor);
      StringBuilder sb = new StringBuilder("(");
      if (opcode != 184) {
         sb.append("Ljava/lang/Object;");
      }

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

      sb.append(')');
      if (returnType.getSort() != 10 && returnType.getSort() != 9) {
         sb.append(returnType.getDescriptor());
      } else {
         sb.append("Ljava/lang/Object;");
      }

      return sb.toString();
   }
}
