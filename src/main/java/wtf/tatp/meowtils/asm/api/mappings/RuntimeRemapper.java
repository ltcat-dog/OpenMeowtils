package wtf.tatp.meowtils.asm.api.mappings;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import wtf.tatp.meowtils.asm.api.enums.MappingType;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassWriter;
import wtf.tatp.meowtils.libs.asm.commons.ClassRemapper;
import wtf.tatp.meowtils.libs.asm.commons.Remapper;

public final class RuntimeRemapper extends Remapper {
   private static final String[] NO_TYPES = new String[0];
   private static final Map<String, String[]> SUPERTYPES = new ConcurrentHashMap();
   private final String className;
   private final MappingRegistry mappings;
   private final MappingRegistry.Namespace target;
   private final ClassLoader loader;
   private final boolean extension;
   private final Map<String, String[]> supertypes;
   private boolean changed;

   private RuntimeRemapper(String className, MappingRegistry mappings, MappingRegistry.Namespace target, ClassLoader loader, boolean extension, Map<String, String[]> supertypes) {
      super(589824);
      this.className = className;
      this.mappings = mappings;
      this.target = target;
      this.loader = loader;
      this.extension = extension;
      this.supertypes = supertypes;
   }

   public static byte[] remap(byte[] bytes, MappingRegistry mappings, MappingType target, ClassLoader loader) {
      return bytes != null && mappings != null && target != null && target != MappingType.VANILLA ? run(bytes, mappings, target, loader, false, SUPERTYPES) : bytes;
   }

   public static byte[] remapExtension(byte[] bytes, MappingRegistry mappings, MappingType target, ClassLoader loader, Map<String, String[]> supertypes) {
      return bytes != null && mappings != null && target != null ? run(bytes, mappings, target, loader, true, supertypes) : bytes;
   }

   private static byte[] run(byte[] bytes, MappingRegistry mappings, MappingType target, ClassLoader loader, boolean extension, Map<String, String[]> supertypes) {
      ClassReader reader = new ClassReader(bytes);
      ClassWriter writer = new ClassWriter(reader, 0);
      RuntimeRemapper remapper = new RuntimeRemapper(reader.getClassName(), mappings, toNamespace(target), loader, extension, supertypes);
      reader.accept(new ClassRemapper(writer, remapper), 0);
      return remapper.changed ? writer.toByteArray() : bytes;
   }

   public static MappingRegistry.Namespace toNamespace(MappingType type) {
      switch(type) {
      case VANILLA:
         return MappingRegistry.Namespace.OBF;
      case SRG:
         return MappingRegistry.Namespace.SRG;
      case MCP:
         return MappingRegistry.Namespace.MCP;
      case INTERMEDIARY:
         return MappingRegistry.Namespace.INTERMEDIARY;
      default:
         throw new IllegalArgumentException("Unknown mapping type: " + type);
      }
   }

   public String map(String internalName) {
      String mapped = this.extension ? this.mappings.mapClass(internalName, MappingRegistry.Namespace.MCP, this.target) : this.mappings.mapClass(internalName, this.target);
      if (mapped != null && !mapped.equals(internalName)) {
         this.log("class", internalName, mapped);
      }

      return mapped;
   }

   public String mapMethodName(String owner, String name, String descriptor) {
      MappingRegistry.MethodMapping mapping;
      String mapped;
      if (this.extension && name.startsWith("func_")) {
         mapping = this.mappings.findMethodBySrgName(name);
         if (mapping == null) {
            return name;
         } else {
            mapped = mapping.name(this.target);
            if (!mapped.equals(name)) {
               this.log("method", owner + "." + name + descriptor, mapped);
            }

            return mapped;
         }
      } else {
         mapping = this.findInHierarchy(owner, name, descriptor);
         if (mapping == null) {
            return name;
         } else {
            mapped = mapping.name(this.target);
            if (!mapped.equals(name)) {
               this.log("method", owner + "." + name + descriptor, mapped);
            }

            return mapped;
         }
      }
   }

   public static MappingRegistry.MethodMapping findExtensionMethod(String owner, String name, String descriptor, MappingRegistry mappings, MappingType runtime, ClassLoader loader, Map<String, String[]> supertypes) {
      return (new RuntimeRemapper(owner, mappings, toNamespace(runtime), loader, true, supertypes)).findInHierarchy(owner, name, descriptor);
   }

   private MappingRegistry.MethodMapping findInHierarchy(String owner, String name, String descriptor) {
      Iterator var4 = this.hierarchyOf(owner).iterator();

      MappingRegistry.MethodMapping mapping;
      do {
         if (!var4.hasNext()) {
            return null;
         }

         String type = (String)var4.next();
         mapping = this.extension ? this.mappings.findMethod(MappingRegistry.Namespace.MCP, this.mappings.mapClass(type, MappingRegistry.Namespace.MCP), name, descriptor) : this.mappings.findMethod(MappingRegistry.Namespace.OBF, type, name, descriptor);
      } while(mapping == null);

      return mapping;
   }

   public String mapFieldName(String owner, String name, String descriptor) {
      String mapped;
      if (this.extension && name.startsWith("field_")) {
         MappingRegistry.FieldMapping mapping = this.mappings.findFieldBySrgName(name);
         if (mapping == null) {
            return name;
         } else {
            mapped = mapping.name(this.target);
            if (!mapped.equals(name)) {
               this.log("field", owner + "." + name, mapped);
            }

            return mapped;
         }
      } else {
         Iterator var4 = this.hierarchyOf(owner).iterator();

         MappingRegistry.FieldMapping mapping;
         do {
            if (!var4.hasNext()) {
               return name;
            }

            mapped = (String)var4.next();
            mapping = this.extension ? this.mappings.findField(MappingRegistry.Namespace.MCP, this.mappings.mapClass(mapped, MappingRegistry.Namespace.MCP), name) : this.mappings.findField(MappingRegistry.Namespace.OBF, mapped, name);
         } while(mapping == null);

         String mappedField = mapping.name(this.target);
         if (!mappedField.equals(name)) {
            this.log("field", owner + "." + name, mappedField);
         }

         return mappedField;
      }
   }

   private List<String> hierarchyOf(String owner) {
      List<String> result = new ArrayList();
      Deque<String> queue = new ArrayDeque();
      queue.add(this.extension ? this.mappings.mapClass(owner, MappingRegistry.Namespace.MCP, MappingRegistry.Namespace.OBF) : this.mappings.mapClass(owner, MappingRegistry.Namespace.OBF));

      while(!queue.isEmpty() && result.size() < 64) {
         String type = (String)queue.poll();
         if (type != null && !type.startsWith("java/") && !result.contains(type)) {
            result.add(type);
            Collections.addAll(queue, this.supertypesOf(type));
         }
      }

      return result;
   }

   private String[] supertypesOf(String obfName) {
      String[] cached = (String[])this.supertypes.get(obfName);
      if (cached != null) {
         return cached;
      } else {
         byte[] bytes = this.readClassBytes(obfName);
         if (bytes == null) {
            String mappedName = this.mappings.mapClass(obfName, this.target);
            if (!mappedName.equals(obfName)) {
               bytes = this.readClassBytes(mappedName);
            }
         }

         String[] result = NO_TYPES;
         if (bytes != null) {
            try {
               ClassReader cr = new ClassReader(bytes);
               String superName = cr.getSuperName();
               String[] interfaces = cr.getInterfaces();
               List<String> types = new ArrayList();
               if (superName != null) {
                  types.add(this.mappings.mapClass(superName, MappingRegistry.Namespace.OBF));
               }

               String[] var9 = interfaces;
               int var10 = interfaces.length;

               for(int var11 = 0; var11 < var10; ++var11) {
                  String itf = var9[var11];
                  types.add(this.mappings.mapClass(itf, MappingRegistry.Namespace.OBF));
               }

               result = (String[])types.toArray(NO_TYPES);
            } catch (RuntimeException var13) {
            }
         }

         this.supertypes.put(obfName, result);
         return result;
      }
   }

   private byte[] readClassBytes(String internalName) {
      String resource = internalName + ".class";
      ClassLoader cl = this.loader != null ? this.loader : Thread.currentThread().getContextClassLoader();

      try {
         InputStream is = cl != null ? cl.getResourceAsStream(resource) : null;
         if (is == null) {
            is = ClassLoader.getSystemResourceAsStream(resource);
         }

         if (is == null) {
            return null;
         } else {
            InputStream in = is;
            Throwable var6 = null;

            try {
               ByteArrayOutputStream out = new ByteArrayOutputStream();
               Throwable var8 = null;

               try {
                  byte[] buf = new byte[4096];

                  int len;
                  while((len = in.read(buf)) != -1) {
                     out.write(buf, 0, len);
                  }

                  byte[] var11 = out.toByteArray();
                  return var11;
               } catch (Throwable var36) {
                  var8 = var36;
                  throw var36;
               } finally {
                  if (out != null) {
                     if (var8 != null) {
                        try {
                           out.close();
                        } catch (Throwable var35) {
                           var8.addSuppressed(var35);
                        }
                     } else {
                        out.close();
                     }
                  }

               }
            } catch (Throwable var38) {
               var6 = var38;
               throw var38;
            } finally {
               if (in != null) {
                  if (var6 != null) {
                     try {
                        in.close();
                     } catch (Throwable var34) {
                        var6.addSuppressed(var34);
                     }
                  } else {
                     in.close();
                  }
               }

            }
         }
      } catch (Exception var40) {
         return null;
      }
   }

   private void log(String kind, String from, String to) {
      this.changed = true;
      System.out.println("[Meowtils] " + this.className + ": " + from + " -> " + to);
   }
}
