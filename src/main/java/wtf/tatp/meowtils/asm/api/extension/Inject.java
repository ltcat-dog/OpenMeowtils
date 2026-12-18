package wtf.tatp.meowtils.asm.api.extension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD})
public @interface Inject {
   String method();

   InjectPoint at();

   boolean passThis() default false;

   boolean passArgs() default false;

   boolean cancellable() default false;
}
