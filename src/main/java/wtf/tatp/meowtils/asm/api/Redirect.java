package wtf.tatp.meowtils.asm.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD})
public @interface Redirect {
   String mcp();

   String srg();

   String intermediary();

   String vanilla();

   String desNormal();

   String desIntermediary();

   String desVanilla();

   String targetOwnerNormal();

   String targetOwnerIntermediary();

   String targetOwnerVanilla();

   String targetMcp();

   String targetSrg();

   String targetIntermediary();

   String targetVanilla();

   String targetDesNormal();

   String targetDesIntermediary();

   String targetDesVanilla();

   int ordinal() default -1;
}
