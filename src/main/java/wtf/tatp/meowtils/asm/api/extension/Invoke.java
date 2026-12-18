package wtf.tatp.meowtils.asm.api.extension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD})
public @interface Invoke {
   String method();

   String target();

   InvokeShift shift();

   boolean passThis() default false;

   boolean passArgs() default false;

   boolean cancellable() default false;
}
