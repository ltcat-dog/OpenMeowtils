package wtf.tatp.meowtils.asm.api.hook;

import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;
import wtf.tatp.meowtils.asm.api.mappings.MappedName;

public class InjectHook extends Hook {
   public final InjectPoint injectPoint;
   public final MappedName invokeOwner;
   public final MappedName invokeName;
   public final MappedName invokeDescriptor;
   public final boolean cancellable;
   public final boolean passArgs;
   public final boolean passThis;
   public final InvokeShift invokeShift;

   public InjectHook(MappedName targetClass, MappedName methodName, MappedName descriptor, InjectPoint injectPoint, String handlerOwner, String handlerMethod, String handlerDescriptor, MappedName invokeOwner, MappedName invokeName, MappedName invokeDescriptor, boolean cancellable, boolean passArgs, boolean passThis, InvokeShift invokeShift) {
      super(targetClass, methodName, descriptor, handlerOwner, handlerMethod, handlerDescriptor);
      this.injectPoint = injectPoint;
      this.invokeOwner = invokeOwner;
      this.invokeName = invokeName;
      this.invokeDescriptor = invokeDescriptor;
      this.cancellable = cancellable;
      this.passArgs = passArgs;
      this.passThis = passThis;
      this.invokeShift = invokeShift;
   }

   public boolean isInvoke() {
      return this.invokeOwner != null;
   }

   protected String siteDetails() {
      return this.injectPoint + "|" + resolve(this.invokeOwner) + '.' + resolve(this.invokeName) + resolve(this.invokeDescriptor) + '|' + this.invokeShift + '|' + this.cancellable + '|' + this.passArgs + '|' + this.passThis;
   }

   public InjectHook withHandler(String owner, String method) {
      return new InjectHook(this.targetClass, this.methodName, this.descriptor, this.injectPoint, owner, method, this.handlerDescriptor, this.invokeOwner, this.invokeName, this.invokeDescriptor, this.cancellable, this.passArgs, this.passThis, this.invokeShift);
   }
}
