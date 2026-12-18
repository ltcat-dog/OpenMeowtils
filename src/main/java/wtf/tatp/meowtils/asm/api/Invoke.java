package wtf.tatp.meowtils.asm.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD})
public @interface Invoke {
   String mcp();

   String srg();

   String intermediary();

   String vanilla();

   String desNormal();

   String desIntermediary();

   String desVanilla();

   String invokeOwnerNormal();

   String invokeOwnerIntermediary();

   String invokeOwnerVanilla();

   String invokeMcp();

   String invokeSrg();

   String invokeIntermediary();

   String invokeVanilla();

   String invokeDesNormal();

   String invokeDesIntermediary();

   String invokeDesVanilla();

   boolean passThis() default false;

   boolean passArgs() default false;

   boolean cancellable() default false;

   InvokeShift shift();
}
