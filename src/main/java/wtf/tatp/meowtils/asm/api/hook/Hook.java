package wtf.tatp.meowtils.asm.api.hook;

import wtf.tatp.meowtils.asm.api.mappings.MappedName;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;

public abstract class Hook {
   public final MappedName targetClass;
   public final MappedName methodName;
   public final MappedName descriptor;
   public final String handlerOwner;
   public final String handlerMethod;
   public final String handlerDescriptor;

   protected Hook(MappedName targetClass, MappedName methodName, MappedName descriptor, String handlerOwner, String handlerMethod, String handlerDescriptor) {
      this.targetClass = targetClass;
      this.methodName = methodName;
      this.descriptor = descriptor;
      this.handlerOwner = handlerOwner;
      this.handlerMethod = handlerMethod;
      this.handlerDescriptor = handlerDescriptor;
   }

   public String resolvedClass() {
      return this.targetClass.resolve(MappingEnvironment.getCurrent()).replace('.', '/');
   }

   public String resolvedMethod() {
      return this.methodName.resolve(MappingEnvironment.getCurrent());
   }

   public abstract Hook withHandler(String var1, String var2);

   public String siteKey() {
      return this.getClass().getSimpleName() + '|' + this.resolvedClass() + '|' + this.resolvedMethod() + resolve(this.descriptor) + '|' + this.handlerDescriptor + '|' + this.siteDetails();
   }

   protected abstract String siteDetails();

   protected static String resolve(MappedName name) {
      return name == null ? "-" : name.resolve(MappingEnvironment.getCurrent());
   }
}
