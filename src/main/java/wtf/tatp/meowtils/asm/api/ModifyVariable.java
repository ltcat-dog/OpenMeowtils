package wtf.tatp.meowtils.asm.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD})
public @interface ModifyVariable {
   String mcp();

   String srg();

   String intermediary();

   String vanilla();

   String desNormal();

   String desIntermediary();

   String desVanilla();

   int ordinal();
}
