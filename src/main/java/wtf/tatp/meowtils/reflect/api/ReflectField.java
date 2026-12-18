package wtf.tatp.meowtils.reflect.api;

import java.lang.reflect.Field;
import wtf.tatp.meowtils.asm.api.enums.MappingType;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;

public final class ReflectField {
   private final ReflectClass owner;
   private final String mcp;
   private final String srg;
   private final String intermediary;
   private final String vanilla;
   private volatile Field resolvedField;

   ReflectField(ReflectClass owner, String mcp, String srg, String intermediary, String vanilla) {
      this.owner = owner;
      this.mcp = mcp;
      this.srg = srg;
      this.intermediary = intermediary;
      this.vanilla = vanilla;
   }

   public Field getField() {
      Field cached = this.resolvedField;
      if (cached != null) {
         return cached;
      } else {
         synchronized(this) {
            if (this.resolvedField == null) {
               this.resolvedField = this.resolve();
            }

            return this.resolvedField;
         }
      }
   }

   private Field resolve() {
      MappingType type = MappingEnvironment.getCurrent();
      String name;
      switch(type) {
      case MCP:
         name = this.mcp;
         break;
      case SRG:
         name = this.srg;
         break;
      case INTERMEDIARY:
         name = this.intermediary;
         break;
      case VANILLA:
         name = this.vanilla;
         break;
      default:
         throw new IllegalStateException("Unknown mapping type: " + type);
      }

      Class current = this.owner.get();

      while(current != null) {
         try {
            Field field = current.getDeclaredField(name);
            field.setAccessible(true);
            return field;
         } catch (NoSuchFieldException var5) {
            current = current.getSuperclass();
         }
      }

      throw new RuntimeException("Unable to find field: " + this.owner.get().getName() + "." + name);
   }

   public Object get(Object instance) {
      try {
         return this.getField().get(instance);
      } catch (IllegalAccessException var3) {
         throw new RuntimeException("Failed to get " + this.getField(), var3);
      }
   }

   public <T> T getTyped(Object instance) {
      return (T)this.get(instance);
   }

   public int getInt(Object instance) {
      try {
         return this.getField().getInt(instance);
      } catch (IllegalAccessException var3) {
         throw new RuntimeException("Failed to get " + this.getField(), var3);
      }
   }

   public float getFloat(Object instance) {
      try {
         return this.getField().getFloat(instance);
      } catch (IllegalAccessException var3) {
         throw new RuntimeException("Failed to get " + this.getField(), var3);
      }
   }

   public boolean getBoolean(Object instance) {
      try {
         return this.getField().getBoolean(instance);
      } catch (IllegalAccessException var3) {
         throw new RuntimeException("Failed to get " + this.getField(), var3);
      }
   }

   public void set(Object instance, Object value) {
      try {
         this.getField().set(instance, value);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException("Failed to set " + this.getField(), var4);
      }
   }

   public void setInt(Object instance, int value) {
      try {
         this.getField().setInt(instance, value);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException("Failed to set " + this.getField(), var4);
      }
   }

   public void setFloat(Object instance, float value) {
      try {
         this.getField().setFloat(instance, value);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException("Failed to set " + this.getField(), var4);
      }
   }

   public void setBoolean(Object instance, boolean value) {
      try {
         this.getField().setBoolean(instance, value);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException("Failed to set " + this.getField(), var4);
      }
   }
}
