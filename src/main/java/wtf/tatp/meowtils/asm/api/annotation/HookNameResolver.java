package wtf.tatp.meowtils.asm.api.annotation;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import wtf.tatp.meowtils.asm.api.mappings.MappedName;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.asm.api.mappings.MappingRegistry;
import wtf.tatp.meowtils.asm.api.mappings.RuntimeRemapper;

public final class HookNameResolver {
   private final MappingRegistry mappings = MappingEnvironment.getMappings();
   private final ClassLoader loader;
   private final Map<String, String[]> supertypes = new HashMap();

   public HookNameResolver(ClassLoader loader) {
      this.loader = loader;
   }

   public MappedName type(String mcpName) {
      String name = internal(mcpName);
      MappingRegistry.ClassMapping mapping = this.mappings.classByName(MappingRegistry.Namespace.MCP, name);
      return mapping == null ? new MappedName(name, name, name, name) : new MappedName(mapping.mcpName, mapping.srgName, mapping.intermediaryName, mapping.obfName);
   }

   public MappedName runtimeType(String runtimeName) {
      MappingRegistry.ClassMapping mapping = this.mappings.classByName(RuntimeRemapper.toNamespace(MappingEnvironment.getCurrent()), runtimeName);
      return mapping == null ? new MappedName(runtimeName, runtimeName, runtimeName, runtimeName) : new MappedName(mapping.mcpName, mapping.srgName, mapping.intermediaryName, mapping.obfName);
   }

   public HookNameResolver.Method method(String owner, String method, boolean declared) {
      String trimmed = method.trim();
      int i = trimmed.indexOf(40);
      return this.method(owner, i < 0 ? trimmed : trimmed.substring(0, i), i < 0 ? "" : trimmed.substring(i), declared);
   }

   public HookNameResolver.Call call(String target) {
      String trimmed = target.trim();
      int descStart = trimmed.indexOf(40);
      String ownerAndName = descStart < 0 ? trimmed : trimmed.substring(0, descStart);
      int ownerEnd = ownerAndName.indexOf(59);
      int nameStart = ownerAndName.lastIndexOf(46);
      String owner;
      String name;
      if (ownerAndName.startsWith("L") && ownerEnd > 1) {
         owner = ownerAndName.substring(1, ownerEnd);
         name = ownerAndName.substring(ownerEnd + 1);
      } else {
         owner = nameStart < 0 ? "" : ownerAndName.substring(0, nameStart);
         name = nameStart < 0 ? ownerAndName : ownerAndName.substring(nameStart + 1);
      }

      if (!owner.isEmpty() && !name.isEmpty()) {
         MappedName ownerName = this.type(owner);
         return new HookNameResolver.Call(ownerName, this.method(ownerName.mcp, name, descStart < 0 ? "" : trimmed.substring(descStart), false));
      } else {
         throw new IllegalStateException("Target \"" + target + "\" has to look like Lowner;name(desc)");
      }
   }

   public MappedName descriptor(String mcpDesc) {
      return new MappedName(this.mappings.remapDescriptor(mcpDesc, MappingRegistry.Namespace.MCP), this.mappings.remapDescriptor(mcpDesc, MappingRegistry.Namespace.SRG), this.mappings.remapDescriptor(mcpDesc, MappingRegistry.Namespace.INTERMEDIARY), this.mappings.remapDescriptor(mcpDesc, MappingRegistry.Namespace.OBF));
   }

   public HookNameResolver.Method method(String owner, String name, String desc, boolean declared) {
      String ownerName = internal(owner);
      if (name.isEmpty()) {
         throw new IllegalStateException("No method name given for " + ownerName);
      } else {
         MappingRegistry.ClassMapping ownerMapping = this.mappings.classByName(MappingRegistry.Namespace.MCP, ownerName);
         String mcpDesc = desc.isEmpty() ? this.inferDescriptor(ownerMapping, ownerName, name) : desc;
         MappingRegistry.MethodMapping mapping = ownerMapping != null ? this.declaredMethod(ownerMapping, name, mcpDesc) : null;
         if (mapping == null && ownerMapping != null && !declared && !name.startsWith("<")) {
            mapping = RuntimeRemapper.findExtensionMethod(ownerName, name, mcpDesc, this.mappings, MappingEnvironment.getCurrent(), this.loader, this.supertypes);
         }

         if (mapping == null) {
            if (ownerMapping != null && !name.startsWith("<")) {
               if (declared) {
                  throw new IllegalStateException("No method " + ownerName + "." + name + mcpDesc);
               }

               print("No mapping for " + ownerName + "." + name + mcpDesc + ", using its name as is");
            }

            return new HookNameResolver.Method(new MappedName(name, name, name, name), this.descriptor(mcpDesc));
         } else {
            return new HookNameResolver.Method(new MappedName(mapping.mcpName, mapping.srgName, mapping.intermediaryName, mapping.obfName), this.descriptor(mcpDesc));
         }
      }
   }

   private MappingRegistry.MethodMapping declaredMethod(MappingRegistry.ClassMapping owner, String name, String mcpDesc) {
      Iterator var4 = this.mappings.methodsNamed(name).iterator();

      MappingRegistry.MethodMapping m;
      do {
         if (!var4.hasNext()) {
            return null;
         }

         m = (MappingRegistry.MethodMapping)var4.next();
      } while(m.owner != owner || !m.mcpDesc.equals(mcpDesc));

      return m;
   }

   private String inferDescriptor(MappingRegistry.ClassMapping owner, String ownerName, String name) {
      Set<String> d = this.descriptors(owner, name);
      if (d.size() == 1) {
         return (String)d.iterator().next();
      } else if (d.isEmpty()) {
         throw new IllegalStateException("No method " + ownerName + "." + name + (owner == null ? ", not a Minecraft class, add the descriptor" : ", add its descriptor if inherited"));
      } else {
         throw new IllegalStateException(ownerName + "." + name + " is overloaded, add one of these descriptors: " + d);
      }
   }

   private Set<String> descriptors(MappingRegistry.ClassMapping owner, String name) {
      Set<String> d = new LinkedHashSet();
      if (owner == null) {
         return d;
      } else {
         Iterator var4 = this.mappings.methodsNamed(name).iterator();

         while(var4.hasNext()) {
            MappingRegistry.MethodMapping m = (MappingRegistry.MethodMapping)var4.next();
            if (m.owner == owner) {
               d.add(m.mcpDesc);
            }
         }

         return d;
      }
   }

   private static String internal(String name) {
      return name.replace('.', '/');
   }

   private static void print(String text) {
      System.out.println("[Meowtils] " + text);
   }

   public static final class Call {
      public final MappedName owner;
      public final HookNameResolver.Method method;

      Call(MappedName owner, HookNameResolver.Method method) {
         this.owner = owner;
         this.method = method;
      }
   }

   public static final class Method {
      public final MappedName name;
      public final MappedName descriptor;

      Method(MappedName name, MappedName descriptor) {
         this.name = name;
         this.descriptor = descriptor;
      }
   }
}
