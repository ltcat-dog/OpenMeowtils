package wtf.tatp.meowtils.reflect.api;

import wtf.tatp.meowtils.asm.api.enums.MappingType;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;

public final class ReflectClass {
   private final String normal;
   private final String intermediary;
   private final String vanilla;
   private volatile Class<?> resolvedClass;

   public ReflectClass(String normal, String intermediary, String vanilla) {
      this.normal = normal;
      this.intermediary = intermediary;
      this.vanilla = vanilla;
   }

   public Class<?> get() {
      Class<?> cached = this.resolvedClass;
      if (cached != null) {
         return cached;
      } else {
         synchronized(this) {
            if (this.resolvedClass == null) {
               MappingType type = MappingEnvironment.getCurrent();
               String name;
               switch(type) {
               case MCP:
               case SRG:
                  name = this.normal;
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

               try {
                  this.resolvedClass = Class.forName(name.replace('/', '.'));
               } catch (ClassNotFoundException var7) {
                  throw new RuntimeException("Failed to resolve class: " + name, var7);
               }
            }

            return this.resolvedClass;
         }
      }
   }

   public ReflectMethod method(String mcp, String srg, String intermediary, String vanilla, String normalDesc, String intermediaryDesc, String vanillaDesc) {
      return new ReflectMethod(this, mcp, srg, intermediary, vanilla, normalDesc, intermediaryDesc, vanillaDesc);
   }

   public ReflectField field(String mcp, String srg, String intermediary, String vanilla) {
      return new ReflectField(this, mcp, srg, intermediary, vanilla);
   }
}
