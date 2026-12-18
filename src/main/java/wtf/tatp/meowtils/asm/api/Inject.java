package wtf.tatp.meowtils.asm.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD})
public @interface Inject {
   String mcp();

   String srg();

   String intermediary();

   String vanilla();

   String desNormal();

   String desIntermediary();

   String desVanilla();

   InjectPoint at();

   boolean passThis() default false;

   boolean passArgs() default false;

   boolean cancellable() default false;
}
