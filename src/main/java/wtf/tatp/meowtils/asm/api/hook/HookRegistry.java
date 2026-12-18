package wtf.tatp.meowtils.asm.api.hook;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import wtf.tatp.meowtils.asm.api.annotation.HookAnnotationScanner;

public class HookRegistry {
   private static final Map<String, List<Hook>> HOOKS_BY_CLASS = new ConcurrentHashMap();
   private static final String HOOKS_PATH = "wtf/tatp/meowtils/asm/hooks/";

   public static List<Hook> forClass(String internalName) {
      return (List)HOOKS_BY_CLASS.getOrDefault(internalName, Collections.emptyList());
   }

   public static void registerAll() {
      registerAll(getCodeSource());
      System.out.println("[Meowtils] Registered all in HookRegistry");
   }

   public static void registerAll(File source) {
      discoverHookClasses(source).forEach((hook) -> {
         HookAnnotationScanner.scanHooks(hook.getInternalName(), hook.getBytes()).forEach(HookRegistry::register);
      });
      System.out.println("[Meowtils] Registered all in HookRegistry");
   }

   private static File getCodeSource() {
      try {
         URL url = HookRegistry.class.getProtectionDomain().getCodeSource().getLocation();
         return new File(url.toURI());
      } catch (Exception var1) {
         throw new RuntimeException("Failed to resolve HookRegistry code source", var1);
      }
   }

   private static void register(Hook hook) {
      String key = hook.resolvedClass();
      ((List)HOOKS_BY_CLASS.computeIfAbsent(key, (k) -> {
         return new ArrayList();
      })).add(hook);
   }

   private static List<HookClass> discoverHookClasses(File source) {
      ArrayList result = new ArrayList();

      try {
         if (source.isDirectory()) {
            scanDirectory(new File(source, "wtf/tatp/meowtils/asm/hooks/"), "wtf/tatp/meowtils/asm/hooks/", result);
         } else {
            JarFile jar = new JarFile(source);
            Throwable var3 = null;

            try {
               Enumeration entries = jar.entries();

               while(entries.hasMoreElements()) {
                  JarEntry entry = (JarEntry)entries.nextElement();
                  String name = entry.getName();
                  if (name.startsWith("wtf/tatp/meowtils/asm/hooks/") && name.endsWith(".class") && !name.contains("$")) {
                     InputStream in = jar.getInputStream(entry);
                     Throwable var8 = null;

                     try {
                        byte[] bytes = toByteArray(in);
                        result.add(new HookClass(name.substring(0, name.length() - 6), bytes));
                     } catch (Throwable var33) {
                        var8 = var33;
                        throw var33;
                     } finally {
                        if (in != null) {
                           if (var8 != null) {
                              try {
                                 in.close();
                              } catch (Throwable var32) {
                                 var8.addSuppressed(var32);
                              }
                           } else {
                              in.close();
                           }
                        }

                     }
                  }
               }
            } catch (Throwable var35) {
               var3 = var35;
               throw var35;
            } finally {
               if (jar != null) {
                  if (var3 != null) {
                     try {
                        jar.close();
                     } catch (Throwable var31) {
                        var3.addSuppressed(var31);
                     }
                  } else {
                     jar.close();
                  }
               }

            }
         }

         return result;
      } catch (Exception var37) {
         throw new RuntimeException(var37);
      }
   }

   private static void scanDirectory(File dir, String prefix, List<HookClass> result) {
      File[] files = dir.listFiles();
      if (files != null) {
         File[] var4 = files;
         int var5 = files.length;

         for(int var6 = 0; var6 < var5; ++var6) {
            File f = var4[var6];
            if (f.isDirectory()) {
               scanDirectory(f, prefix + f.getName() + "/", result);
            } else if (f.getName().endsWith(".class")) {
               try {
                  byte[] bytes = Files.readAllBytes(f.toPath());
                  result.add(new HookClass(prefix + f.getName().substring(0, f.getName().length() - 6), bytes));
               } catch (IOException var9) {
                  throw new RuntimeException(var9);
               }
            }
         }

      }
   }

   private static byte[] toByteArray(InputStream in) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buffer = new byte[8192];

      int read;
      while((read = in.read(buffer)) != -1) {
         out.write(buffer, 0, read);
      }

      return out.toByteArray();
   }

   public static String[] targetInternalNames() {
      return (String[])HOOKS_BY_CLASS.keySet().toArray(new String[0]);
   }
}
