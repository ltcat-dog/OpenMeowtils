package wtf.tatp.meowtils.asm.api.hook;

import wtf.tatp.meowtils.asm.api.mappings.MappedName;

public class ModifyVariableHook extends Hook {
   public final int ordinal;

   public ModifyVariableHook(MappedName targetClass, MappedName methodName, MappedName descriptor, String handlerOwner, String handlerMethod, String handlerDescriptor, int ordinal) {
      super(targetClass, methodName, descriptor, handlerOwner, handlerMethod, handlerDescriptor);
      this.ordinal = ordinal;
   }

   protected String siteDetails() {
      return String.valueOf(this.ordinal);
   }

   public ModifyVariableHook withHandler(String owner, String method) {
      return new ModifyVariableHook(this.targetClass, this.methodName, this.descriptor, owner, method, this.handlerDescriptor, this.ordinal);
   }
}
