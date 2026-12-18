package wtf.tatp.meowtils.asm.api.extension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE})
public @interface HookTarget {
   Class<?> value() default void.class;

   String name() default "";
}
