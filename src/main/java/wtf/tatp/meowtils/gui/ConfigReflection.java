package wtf.tatp.meowtils.gui;

import java.lang.reflect.Field;
import wtf.tatp.meowtils.Meowtils;

public class ConfigReflection {
   public static Field bindField(Object owner, String fieldName, Class<?> expectedType) {
      if (owner != null && fieldName != null && !fieldName.isEmpty()) {
         try {
            Field field = owner.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            if (expectedType != null && !isTypeCompatible(field.getType(), expectedType)) {
               Meowtils.warn("Field " + fieldName + " type mismatch, expected: " + expectedType.getSimpleName() + " but got " + field.getType().getSimpleName());
            }

            return field;
         } catch (NoSuchFieldException var4) {
            Meowtils.error("Invalid config field (" + fieldName + ") in " + owner.getClass().getSimpleName());
            var4.printStackTrace();
            return null;
         }
      } else {
         return null;
      }
   }

   public static <T> T get(Field field, Object instance, T def) {
      if (field != null && instance != null) {
         try {
            Object value = field.get(instance);
            return value == null ? def : (T)value;
         } catch (Exception var4) {
            Meowtils.error("Failed to get field value: " + var4);
            return def;
         }
      } else {
         return def;
      }
   }

   public static boolean set(Field field, Object instance, Object value) {
      if (field != null && instance != null) {
         try {
            if (value instanceof Number && Number.class.isAssignableFrom(field.getType())) {
               value = castNumber(((Number)value).doubleValue(), field.getType());
            }

            field.set(instance, value);
            return true;
         } catch (Exception var4) {
            Meowtils.error("Failed to set field " + field.getName() + ": " + var4);
            return false;
         }
      } else {
         return false;
      }
   }

   public static Object castNumber(double value, Class<?> type) {
      if (type != Integer.TYPE && type != Integer.class) {
         if (type != Float.TYPE && type != Float.class) {
            if (type != Long.TYPE && type != Long.class) {
               if (type != Double.TYPE && type != Double.class) {
                  throw new IllegalArgumentException("Unsupported numeric type: " + type.getName());
               } else {
                  return value;
               }
            } else {
               return (long)value;
            }
         } else {
            return (float)value;
         }
      } else {
         return (int)value;
      }
   }

   private static boolean isTypeCompatible(Class<?> fieldType, Class<?> expected) {
      if (fieldType == expected) {
         return true;
      } else if (fieldType.isPrimitive()) {
         return wrap(fieldType) == expected;
      } else if (expected.isPrimitive()) {
         return wrap(expected) == fieldType;
      } else if (Number.class.isAssignableFrom(fieldType) && Number.class.isAssignableFrom(expected)) {
         return true;
      } else {
         return fieldType != Boolean.class && fieldType != Boolean.TYPE || expected != Boolean.class && expected != Boolean.TYPE ? expected.isAssignableFrom(fieldType) : true;
      }
   }

   private static Class<?> wrap(Class<?> c) {
      if (c == Integer.TYPE) {
         return Integer.class;
      } else if (c == Float.TYPE) {
         return Float.class;
      } else if (c == Double.TYPE) {
         return Double.class;
      } else if (c == Long.TYPE) {
         return Long.class;
      } else if (c == Boolean.TYPE) {
         return Boolean.class;
      } else if (c == Byte.TYPE) {
         return Byte.class;
      } else if (c == Short.TYPE) {
         return Short.class;
      } else {
         return c == Character.TYPE ? Character.class : c;
      }
   }
}
