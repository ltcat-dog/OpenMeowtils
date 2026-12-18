package wtf.tatp.meowtils.asm.api.visitors;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.launchwrapper.Launch;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.asm.api.mappings.MappingRegistry;
import wtf.tatp.meowtils.asm.api.mappings.RuntimeRemapper;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassWriter;

public class MeowtilsClassWriter extends ClassWriter {
   private static final Map<String, List<String>> CACHE = new ConcurrentHashMap();
   private static final String OBJECT = "java/lang/Object";
   private final ClassLoader loader;

   public MeowtilsClassWriter(ClassReader classReader, int flags, ClassLoader loader) {
      super(classReader, flags);
      this.loader = loader;
   }

   protected String getCommonSuperClass(String type1, String type2) {
      if (type1.equals(type2)) {
         return type1;
      } else if (!type1.equals("java/lang/Object") && !type2.equals("java/lang/Object")) {
         List<String> chain1 = this.superClassChain(type1);
         List<String> chain2 = this.superClassChain(type2);
         Iterator var5 = chain1.iterator();

         String c;
         do {
            if (!var5.hasNext()) {
               System.err.println("[Meowtils] Falling back to Object, chain 1= " + chain1 + " chain 2= " + chain2);
               return "java/lang/Object";
            }

            c = (String)var5.next();
         } while(!chain2.contains(c));

         return c;
      } else {
         return "java/lang/Object";
      }
   }

   private List<String> superClassChain(String internalName) {
      return (List)CACHE.computeIfAbsent(internalName, (name) -> {
         List<String> chain = new ArrayList();
         String current = name;

         try {
            while(current != null && !current.equals("java/lang/Object")) {
               chain.add(current);
               byte[] bytes = this.readClassBytes(current);
               if (bytes == null) {
                  break;
               }

               ClassReader cr = new ClassReader(bytes);
               if ((cr.getAccess() & 512) != 0) {
                  break;
               }

               current = toRuntimeName(cr.getSuperName());
            }
         } catch (Exception var6) {
            throw new RuntimeException("Failed reading class bytes for " + name, var6);
         }

         chain.add("java/lang/Object");
         return chain;
      });
   }

   private static String toRuntimeName(String internalName) {
      if (internalName == null) {
         return null;
      } else {
         MappingRegistry.Namespace namespace = RuntimeRemapper.toNamespace(MappingEnvironment.getCurrent());
         return MappingEnvironment.getMappings().mapClass(internalName, namespace);
      }
   }

   private byte[] readClassBytes(String internalName) {
      if (this.loader == null) {
         try {
            return Launch.classLoader.getClassBytes(internalName.replace('/', '.'));
         } catch (IOException var19) {
            throw new RuntimeException("Failed reading class bytes for " + internalName, var19);
         }
      } else {
         Exception last = null;
         int attempt = 0;

         while(true) {
            if (attempt < 15) {
               try {
                  InputStream is = this.loader.getResourceAsStream(internalName + ".class");
                  Throwable var5 = null;

                  byte[] var6;
                  try {
                     var6 = is == null ? null : readAll(is);
                  } catch (Throwable var18) {
                     var5 = var18;
                     throw var18;
                  } finally {
                     if (is != null) {
                        if (var5 != null) {
                           try {
                              is.close();
                           } catch (Throwable var17) {
                              var5.addSuppressed(var17);
                           }
                        } else {
                           is.close();
                        }
                     }

                  }

                  return var6;
               } catch (IOException | ConcurrentModificationException var22) {
                  label134: {
                     last = var22;

                     try {
                        Thread.sleep(25L);
                     } catch (InterruptedException var21) {
                        Thread.currentThread().interrupt();
                        break label134;
                     }

                     ++attempt;
                     continue;
                  }
               }
            }

            System.err.println("[Meowtils] Stopping resolving " + internalName + " after retries: " + last);
            return null;
         }
      }
   }

   private static byte[] readAll(InputStream inputStream) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buf = new byte[4096];

      int n;
      while((n = inputStream.read(buf)) != -1) {
         out.write(buf, 0, n);
      }

      return out.toByteArray();
   }
}
