package wtf.tatp.meowtils.asm.api.hook;

import wtf.tatp.meowtils.asm.api.mappings.MappedName;

public class RedirectHook extends Hook {
   public final MappedName targetOwner;
   public final MappedName targetMethod;
   public final MappedName targetDescriptor;
   public final int ordinal;

   public RedirectHook(MappedName targetClass, MappedName methodName, MappedName descriptor, MappedName targetOwner, MappedName targetMethod, MappedName targetDescriptor, String handlerOwner, String handlerMethod, String handlerDescriptor, int ordinal) {
      super(targetClass, methodName, descriptor, handlerOwner, handlerMethod, handlerDescriptor);
      this.targetOwner = targetOwner;
      this.targetMethod = targetMethod;
      this.targetDescriptor = targetDescriptor;
      this.ordinal = ordinal;
   }

   protected String siteDetails() {
      return resolve(this.targetOwner) + '.' + resolve(this.targetMethod) + resolve(this.targetDescriptor) + '|' + this.ordinal;
   }

   public RedirectHook withHandler(String owner, String method) {
      return new RedirectHook(this.targetClass, this.methodName, this.descriptor, this.targetOwner, this.targetMethod, this.targetDescriptor, owner, method, this.handlerDescriptor, this.ordinal);
   }
}
