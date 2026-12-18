package wtf.tatp.meowtils.reflect.api;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import wtf.tatp.meowtils.asm.api.enums.MappingType;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;

public final class ReflectMethod {
   private final ReflectClass owner;
   private final String mcp;
   private final String srg;
   private final String intermediary;
   private final String vanilla;
   private final String normalDesc;
   private final String intermediaryDesc;
   private final String vanillaDesc;
   private volatile Method resolvedMethod;

   ReflectMethod(ReflectClass owner, String mcp, String srg, String intermediary, String vanilla, String normalDesc, String intermediaryDesc, String vanillaDesc) {
      this.owner = owner;
      this.mcp = mcp;
      this.srg = srg;
      this.intermediary = intermediary;
      this.vanilla = vanilla;
      this.normalDesc = normalDesc;
      this.intermediaryDesc = intermediaryDesc;
      this.vanillaDesc = vanillaDesc;
   }

   public Method getMethod() {
      Method cached = this.resolvedMethod;
      if (cached != null) {
         return cached;
      } else {
         synchronized(this) {
            if (this.resolvedMethod == null) {
               this.resolvedMethod = this.resolve();
            }

            return this.resolvedMethod;
         }
      }
   }

   private Method resolve() {
      MappingType type = MappingEnvironment.getCurrent();
      String name;
      String descriptor;
      switch(type) {
      case MCP:
         name = this.mcp;
         descriptor = this.normalDesc;
         break;
      case SRG:
         name = this.srg;
         descriptor = this.normalDesc;
         break;
      case INTERMEDIARY:
         name = this.intermediary;
         descriptor = this.intermediaryDesc;
         break;
      case VANILLA:
         name = this.vanilla;
         descriptor = this.vanillaDesc;
         break;
      default:
         throw new IllegalStateException("Unknown mapping type: " + type);
      }

      for(Class current = this.owner.get(); current != null; current = current.getSuperclass()) {
         Method[] var5 = current.getDeclaredMethods();
         int var6 = var5.length;

         for(int var7 = 0; var7 < var6; ++var7) {
            Method method = var5[var7];
            if (method.getName().equals(name) && (descriptor == null || buildDescriptor(method).equals(descriptor))) {
               method.setAccessible(true);
               return method;
            }
         }
      }

      throw new RuntimeException("Unable to find method: " + this.owner.get().getName() + "." + name + " " + descriptor);
   }

   public Object invoke(Object instance, Object... args) {
      try {
         return this.getMethod().invoke(instance, args);
      } catch (InvocationTargetException | IllegalAccessException var4) {
         throw new RuntimeException("Failed to invoke " + this.getMethod(), var4);
      }
   }

   public <T> T invokeTyped(Object instance, Object... args) {
      return (T)this.invoke(instance, args);
   }

   public void invokeVoid(Object instance, Object... args) {
      this.invoke(instance, args);
   }

   public int invokeInt(Object instance, Object... args) {
      return (Integer)this.invoke(instance, args);
   }

   public boolean invokeBoolean(Object instance, Object... args) {
      return (Boolean)this.invoke(instance, args);
   }

   public float invokeFloat(Object instance, Object... args) {
      return (Float)this.invoke(instance, args);
   }

   private static String buildDescriptor(Method method) {
      StringBuilder descriptor = new StringBuilder("(");
      Class[] var2 = method.getParameterTypes();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         Class<?> parameter = var2[var4];
         descriptor.append(getDescriptor(parameter));
      }

      descriptor.append(')');
      descriptor.append(getDescriptor(method.getReturnType()));
      return descriptor.toString();
   }

   private static String getDescriptor(Class<?> type) {
      if (type == Void.TYPE) {
         return "V";
      } else if (type == Boolean.TYPE) {
         return "Z";
      } else if (type == Byte.TYPE) {
         return "B";
      } else if (type == Character.TYPE) {
         return "C";
      } else if (type == Short.TYPE) {
         return "S";
      } else if (type == Integer.TYPE) {
         return "I";
      } else if (type == Long.TYPE) {
         return "J";
      } else if (type == Float.TYPE) {
         return "F";
      } else if (type == Double.TYPE) {
         return "D";
      } else {
         return type.isArray() ? type.getName().replace('.', '/') : "L" + type.getName().replace('.', '/') + ";";
      }
   }
}
