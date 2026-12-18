package wtf.tatp.meowtils.extension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.annotation.HookAnnotationScanner;
import wtf.tatp.meowtils.asm.api.annotation.HookNameResolver;
import wtf.tatp.meowtils.asm.api.hook.Hook;
import wtf.tatp.meowtils.asm.api.runtime.RuntimeHookManager;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.gui.ClickGUI;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.ModuleManager;
import wtf.tatp.meowtils.libs.asm.AnnotationVisitor;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassVisitor;

public final class ExtensionManager {
   public static final List<Module> EXTENSION_MODULES = new ArrayList();
   public static final List<Object> EXTENSION_LISTENERS = new ArrayList();
   private static final List<ExtensionClassLoader> OPEN_LOADERS = new ArrayList();
   private static RuntimeHookManager.Result lastHookResult;

   public static void load(File dir) {
      load(dir, new ArrayList());
   }

   private static int load(File dir, List<String> failures) {
      File[] files = dir.listFiles();
      List<RuntimeHookManager.Prepared> hooks = new ArrayList();
      int loaded = 0;
      if (files != null) {
         File[] var5 = files;
         int var6 = files.length;

         for(int var7 = 0; var7 < var6; ++var7) {
            File file = var5[var7];
            if (file.getName().endsWith(".meowtils")) {
               try {
                  loadExtension(file, hooks);
                  ++loaded;
               } catch (Throwable var10) {
                  Meowtils.error("Failed to load extension: " + file.getName());
                  var10.printStackTrace();
                  failures.add(file.getName() + ": " + reason(var10));
               }
            }
         }
      }

      applyHooks(hooks);
      return loaded;
   }

   private static void applyHooks(List<RuntimeHookManager.Prepared> hooks) {
      try {
         lastHookResult = RuntimeHookManager.apply(hooks);
         if (lastHookResult.error != null) {
            Meowtils.error("Extension hooks were not applied: " + lastHookResult.error);
         } else if (!lastHookResult.failedClasses.isEmpty()) {
            Meowtils.error("Extension hooks could not be applied to " + lastHookResult.failedClasses);
         }
      } catch (Throwable var2) {
         lastHookResult = null;
         Meowtils.error("Failed to apply extension hooks: " + var2);
         var2.printStackTrace();
      }

   }

   public static void reload() {
      try {
         ConfigManager.extensionReload();
         ArrayList failures = new ArrayList();

         int loaded;
         try {
            Iterator var2 = EXTENSION_LISTENERS.iterator();

            while(true) {
               if (!var2.hasNext()) {
                  EXTENSION_LISTENERS.clear();

                  Module m;
                  for(var2 = EXTENSION_MODULES.iterator(); var2.hasNext(); ModuleManager.unregister(m)) {
                     m = (Module)var2.next();
                     if (m.getState()) {
                        m.setState(false);
                     }
                  }

                  EXTENSION_MODULES.clear();
                  var2 = OPEN_LOADERS.iterator();

                  while(var2.hasNext()) {
                     ExtensionClassLoader l = (ExtensionClassLoader)var2.next();
                     l.close();
                  }

                  OPEN_LOADERS.clear();
                  Meowtils.loadedExtensions = false;
                  loaded = load(Meowtils.EXTENSION_DIR, failures);
                  break;
               }

               Object lst = var2.next();
               EventManager.unregister(lst);
            }
         } finally {
            ConfigManager.load();
         }

         ClickGUI gui = Meowtils.getClickGUI();
         if (gui != null) {
            gui.rebuildExtensionsFrame();
         }

         feedback(loaded, failures, lastHookResult);
      } catch (Exception var8) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Extension reload failed.");
         var8.printStackTrace();
      }

   }

   private static String reason(Throwable t) {
      while(t instanceof InvocationTargetException && t.getCause() != null) {
         t = t.getCause();
      }

      return t.getClass().getSimpleName() + (t.getMessage() != null ? ": " + t.getMessage() : "");
   }

   private static void loadExtension(File file, List<RuntimeHookManager.Prepared> hooks) throws Exception {
      byte[] jarBytes;
      int i;
      try {
         FileInputStream f = new FileInputStream(file);
         Throwable var4 = null;

         try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            Throwable var6 = null;

            try {
               byte[] buffer = new byte[8192];

               while(true) {
                  if ((i = f.read(buffer)) == -1) {
                     jarBytes = b.toByteArray();
                     break;
                  }

                  b.write(buffer, 0, i);
               }
            } catch (Throwable var38) {
               var6 = var38;
               throw var38;
            } finally {
               if (b != null) {
                  if (var6 != null) {
                     try {
                        b.close();
                     } catch (Throwable var36) {
                        var6.addSuppressed(var36);
                     }
                  } else {
                     b.close();
                  }
               }

            }
         } catch (Throwable var40) {
            var4 = var40;
            throw var40;
         } finally {
            if (f != null) {
               if (var4 != null) {
                  try {
                     f.close();
                  } catch (Throwable var35) {
                     var4.addSuppressed(var35);
                  }
               } else {
                  f.close();
               }
            }

         }
      } catch (IOException var42) {
         Meowtils.error("Error loading extension: " + var42);
         throw var42;
      }

      Properties properties = getProperties(file, jarBytes);
      ExtensionClassLoader extensionLoader = new ExtensionClassLoader(jarBytes, ExtensionManager.class.getClassLoader());
      int moduleStart = EXTENSION_MODULES.size();
      int listenerStart = EXTENSION_LISTENERS.size();

      try {
         RuntimeHookManager.Prepared prepared = RuntimeHookManager.prepare(getHooks(extensionLoader), extensionLoader);
         String main = properties.getProperty("main");
         Class<?> clazz = extensionLoader.loadClass(main);
         clazz.getMethod("init").invoke((Object)null);
         OPEN_LOADERS.add(extensionLoader);
         if (!prepared.isEmpty()) {
            hooks.add(prepared);
            Meowtils.warn("Prepared " + prepared.size() + " hooks from " + file.getName());
         }

         Meowtils.warn("Loaded " + file.getName());
         Meowtils.loadedExtensions = true;
      } catch (Throwable var37) {
         for(i = EXTENSION_LISTENERS.size() - 1; i >= listenerStart; --i) {
            Object listener = EXTENSION_LISTENERS.remove(i);
            EventManager.unregister(listener);
         }

         for(i = EXTENSION_MODULES.size() - 1; i >= moduleStart; --i) {
            Module module = (Module)EXTENSION_MODULES.remove(i);
            if (module.getState()) {
               module.setState(false);
            }

            ModuleManager.unregister(module);
         }

         try {
            extensionLoader.close();
         } catch (Exception var34) {
         }

         throw var37;
      }
   }

   private static List<Hook> getHooks(ExtensionClassLoader loader) {
      List<Hook> hooks = new ArrayList();
      HookNameResolver resolver = new HookNameResolver(loader);
      Iterator var3 = loader.getClassNames().iterator();

      while(var3.hasNext()) {
         String name = (String)var3.next();
         final boolean[] hookClass = new boolean[]{false};
         (new ClassReader(loader.getClassBytes(name))).accept(new ClassVisitor(589824) {
            public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
               if (descriptor.equals(HookAnnotationScanner.EXTENSION_HOOK_TARGET_DES) || descriptor.equals(HookAnnotationScanner.HOOK_TARGET_DES)) {
                  hookClass[0] = true;
               }

               return null;
            }
         }, 7);
         if (hookClass[0]) {
            hooks.addAll(HookAnnotationScanner.scanHooks(name, loader.getRemapped(name), resolver));
         }
      }

      return hooks;
   }

   private static Properties getProperties(File file, byte[] jarBytes) throws IOException {
      Properties properties = new Properties();
      JarInputStream j = new JarInputStream(new ByteArrayInputStream(jarBytes));
      Throwable var4 = null;

      try {
         JarEntry entry;
         try {
            while((entry = j.getNextJarEntry()) != null) {
               if (entry.getName().equals("META-INF/meowtils.extension")) {
                  properties.load(j);
                  break;
               }
            }
         } catch (Throwable var13) {
            var4 = var13;
            throw var13;
         }
      } finally {
         if (j != null) {
            if (var4 != null) {
               try {
                  j.close();
               } catch (Throwable var12) {
                  var4.addSuppressed(var12);
               }
            } else {
               j.close();
            }
         }

      }

      if (properties.isEmpty()) {
         throw new IllegalStateException("Missing meowtils.extension in " + file.getName());
      } else {
         return properties;
      }
   }

   private static void feedback(int loaded, List<String> failures, RuntimeHookManager.Result hooks) {
      String failure;
      if (hooks != null && hooks.error == null && (hooks.retransformed > 0 || hooks.hooks > 0)) {
         List<String> parts = new ArrayList();
         if (hooks.retransformed > 0) {
            parts.add("retransformed " + EnumChatFormatting.BLUE.toString() + EnumChatFormatting.ITALIC + hooks.retransformed + EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + " classes");
         }

         if (hooks.hooks > 0) {
            parts.add("applied " + EnumChatFormatting.BLUE.toString() + EnumChatFormatting.ITALIC + hooks.hooks + EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + " runtime hooks");
         }

         failure = String.join(", ", parts);
         Meowtils.addMessage(EnumChatFormatting.WHITE + "Reloaded " + EnumChatFormatting.LIGHT_PURPLE.toString() + EnumChatFormatting.BOLD + loaded + EnumChatFormatting.WHITE + " extensions. " + EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + Character.toUpperCase(failure.charAt(0)) + failure.substring(1) + ".");
      } else if (loaded > 0) {
         Meowtils.addMessage(EnumChatFormatting.WHITE + "Reloaded " + EnumChatFormatting.LIGHT_PURPLE.toString() + EnumChatFormatting.BOLD + loaded + EnumChatFormatting.WHITE + " extensions.");
      } else {
         Meowtils.addMessage(EnumChatFormatting.RED + "No extensions found.");
      }

      Iterator var5 = failures.iterator();

      while(var5.hasNext()) {
         failure = (String)var5.next();
         Meowtils.addMessage(EnumChatFormatting.RED + "Failed to load " + failure);
      }

      hookFeedback(hooks);
   }

   public static void reloadHooks() {
      RuntimeHookManager.Result result;
      try {
         result = RuntimeHookManager.applyWaiting();
      } catch (Throwable var2) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Failed to apply extension hooks: " + var2);
         var2.printStackTrace();
         return;
      }

      if (result == null) {
         Meowtils.addMessage(EnumChatFormatting.WHITE + "No extension hooks need to be applied.");
      } else {
         lastHookResult = result;
         Meowtils.addMessage(EnumChatFormatting.WHITE + "Applied extension hooks." + EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + " Retransformed " + EnumChatFormatting.BLUE.toString() + EnumChatFormatting.ITALIC + result.retransformed + EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + " classes.");
         hookFeedback(result);
      }
   }

   private static void hookFeedback(RuntimeHookManager.Result hooks) {
      if (hooks == null) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Extension hooks could not be applied.");
      } else {
         if (hooks.error != null) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Extension hooks are unavailable: " + hooks.error);
         }

         if (!hooks.failedClasses.isEmpty()) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Hooks failed for " + String.join(", ", hooks.failedClasses));
         }

         if (!hooks.skipped.isEmpty()) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Hook changes for " + EnumChatFormatting.WHITE.toString() + EnumChatFormatting.ITALIC + String.join(".class, ", hooks.skipped) + EnumChatFormatting.RED + " weren't applied, another agent changed " + (hooks.skipped.size() == 1 ? "that class" : "those classes") + " and retransforming can undo the changes. Use " + EnumChatFormatting.BLUE + "/forcereload" + EnumChatFormatting.RED + " if you still want to force it.");
         }

         if (!hooks.unmatched.isEmpty()) {
            Meowtils.addMessage(EnumChatFormatting.YELLOW + "Hooks didn't find their method: " + EnumChatFormatting.WHITE + String.join(", ", hooks.unmatched));
         }

      }
   }
}
