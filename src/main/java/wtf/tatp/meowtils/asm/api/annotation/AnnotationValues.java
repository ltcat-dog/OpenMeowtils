package wtf.tatp.meowtils.asm.api.annotation;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Map;
import wtf.tatp.meowtils.libs.asm.Type;

public final class AnnotationValues {
   private final Class<? extends Annotation> type;
   private final Map<String, Object> values = new HashMap();

   public AnnotationValues(Class<? extends Annotation> type) {
      this.type = type;
   }

   public void put(String name, Object value) {
      this.values.put(name, value);
   }

   public String getString(String member) {
      return (String)this.get(member);
   }

   public String getClassName(String member) {
      Object v = this.get(member);
      String name = v instanceof Type ? ((Type)v).getInternalName() : Type.getInternalName((Class)v);
      return !"V".equals(name) && !"void".equals(name) ? name : null;
   }

   public int getInt(String member) {
      return (Integer)this.get(member);
   }

   public boolean getBoolean(String member) {
      return (Boolean)this.get(member);
   }

   public <E extends Enum<E>> E getEnum(String member, Class<E> enumType) {
      Object v = this.get(member);
      return v instanceof String ? Enum.valueOf(enumType, (String)v) : enumType.cast(v);
   }

   private Object get(String member) {
      if (this.values.containsKey(member)) {
         return this.values.get(member);
      } else {
         try {
            Object v = this.type.getMethod(member).getDefaultValue();
            if (v == null) {
               throw new IllegalStateException(this.type.getSimpleName() + "." + member + "() has no value and no default");
            } else {
               return v;
            }
         } catch (NoSuchMethodException var3) {
            throw new IllegalStateException("Unknown annotation member: " + member, var3);
         }
      }
   }
}
