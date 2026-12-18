package wtf.tatp.meowtils.asm.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE})
public @interface HookTarget {
   String normal();

   String intermediary();

   String vanilla();
}
