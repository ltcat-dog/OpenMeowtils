package wtf.tatp.meowtils.asm.api.runtime;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.io.File;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.jar.Attributes.Name;
import wtf.tatp.meowtils.libs.asm.ClassWriter;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;

public final class InstrumentationProvider {
   private static volatile Instrumentation instrumentation;
   private static volatile Throwable failure;
   private static final String MEOWTILS_AGENT = "wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent";
   private static final String[] AGENTS = new String[]{"wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent", "dev.curxxed.agent.AgentBootstrap", "dev.curxxed.agent.BadlionFinalStage"};

   public static Throwable failure() {
      return failure;
   }

   public static Instrumentation get() {
      if (instrumentation != null) {
         return instrumentation;
      } else {
         Class var0 = InstrumentationProvider.class;
         synchronized(InstrumentationProvider.class) {
            if (instrumentation != null) {
               return instrumentation;
            } else {
               Instrumentation inst = fromAgent();
               if (inst != null) {
                  print("Using Instrumentation from loaded agent");
               } else {
                  try {
                     inst = attachAgent();
                     print("Using Instrumentation from internal agent");
                  } catch (Throwable var4) {
                     failure = var4;
                     print("Unable to get Instrumentation, runtime hooks are unavailable: " + var4);
                     return null;
                  }
               }

               if (!inst.isRetransformClassesSupported()) {
                  failure = new IllegalStateException("Instrumentation does not support class retransformation");
                  print(failure.getMessage());
                  return null;
               } else {
                  instrumentation = inst;
                  return inst;
               }
            }
         }
      }
   }

   private static Instrumentation fromAgent() {
      String[] var0 = AGENTS;
      int var1 = var0.length;

      for(int var2 = 0; var2 < var1; ++var2) {
         String agent = var0[var2];

         try {
            Field field = Class.forName(agent, false, ClassLoader.getSystemClassLoader()).getDeclaredField("instrumentation");
            field.setAccessible(true);
            Object value = field.get((Object)null);
            if (value instanceof Instrumentation) {
               return (Instrumentation)value;
            }
         } catch (NoClassDefFoundError | ClassNotFoundException var6) {
         } catch (Throwable var7) {
            print("Could not read Instrumentation from " + agent + ": " + var7);
         }
      }

      return null;
   }

   private static Instrumentation attachAgent() throws Exception {
      File jar = createAgent();
      Pointer vm = getJavaVM();
      Function onAttach = getFunction(libraries("instrument"), "Agent_OnAttach", "_Agent_OnAttach@12");
      byte[] path = jar.getAbsolutePath().getBytes(StandardCharsets.UTF_8);
      Memory options = new Memory((long)path.length + 1L);
      options.write(0L, (byte[])path, 0, path.length);
      options.setByte((long)path.length, (byte)0);
      int result = onAttach.invokeInt(new Object[]{vm, options, null});
      if (result != 0) {
         throw new IllegalStateException("Agent_OnAttach returned " + result);
      } else {
         Object value = Class.forName("wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent", true, ClassLoader.getSystemClassLoader()).getField("instrumentation").get((Object)null);
         if (!(value instanceof Instrumentation)) {
            throw new IllegalStateException("Internal agent loaded but agentmain did not run");
         } else {
            return (Instrumentation)value;
         }
      }
   }

   private static Pointer getJavaVM() {
      String last = "jvm library not found";
      Iterator var1 = libraries("jvm").iterator();

      while(var1.hasNext()) {
         String lib = (String)var1.next();

         Function get;
         try {
            get = getFunction(Collections.singletonList(lib), "JNI_GetCreatedJavaVMs", "_JNI_GetCreatedJavaVMs@12");
         } catch (Throwable var7) {
            last = var7.toString();
            continue;
         }

         Memory buffer = new Memory((long)Native.POINTER_SIZE);
         IntByReference count = new IntByReference();
         int result = get.invokeInt(new Object[]{buffer, 1, count});
         if (result == 0 && count.getValue() > 0) {
            return buffer.getPointer(0L);
         }

         last = lib + ": JNI_GetCreatedJavaVMs returned " + result + ", count: " + count.getValue();
      }

      throw new IllegalStateException("Could not find JavaVM: " + last);
   }

   private static Function getFunction(List<String> libraries, String... names) {
      int convention = Platform.isWindows() && !Platform.is64Bit() ? 63 : 0;
      Throwable last = null;
      Iterator var4 = libraries.iterator();

      while(var4.hasNext()) {
         String lib = (String)var4.next();

         NativeLibrary nativeLibrary;
         try {
            nativeLibrary = NativeLibrary.getInstance(lib);
         } catch (Throwable var12) {
            last = var12;
            continue;
         }

         String[] var7 = names;
         int var8 = names.length;
         int var9 = 0;

         while(var9 < var8) {
            String name = var7[var9];

            try {
               return nativeLibrary.getFunction(name, convention);
            } catch (Throwable var13) {
               last = var13;
               ++var9;
            }
         }
      }

      throw new IllegalStateException("Could not find " + names[0] + " in " + libraries, last);
   }

   private static List<String> libraries(String name) {
      List<String> found = new ArrayList();
      find(new File(System.getProperty("java.home")), System.mapLibraryName(name), 0, found);
      found.sort((a, b) -> {
         return Boolean.compare(!a.contains("server"), !b.contains("server"));
      });
      List<String> result = new ArrayList();
      if (Platform.isWindows()) {
         result.add(name);
      }

      result.addAll(found);
      if (!Platform.isWindows()) {
         result.add(name);
      }

      return result;
   }

   private static void find(File dir, String file, int depth, List<String> result) {
      File[] files = dir.listFiles();
      if (files != null && depth <= 4) {
         File[] var5 = files;
         int var6 = files.length;

         for(int var7 = 0; var7 < var6; ++var7) {
            File f = var5[var7];
            if (f.isDirectory()) {
               find(f, file, depth + 1, result);
            } else if (f.getName().equals(file)) {
               result.add(f.getAbsolutePath());
            }
         }

      }
   }

   private static File createAgent() throws Exception {
      File jar = File.createTempFile("meowtils-agent", ".jar");
      jar.deleteOnExit();
      Manifest manifest = new Manifest();
      Attributes attributes = manifest.getMainAttributes();
      attributes.put(Name.MANIFEST_VERSION, "1.0");
      attributes.putValue("Agent-Class", "wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent");
      attributes.putValue("Premain-Class", "wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent");
      attributes.putValue("Can-Retransform-Classes", "true");
      attributes.putValue("Can-Redefine-Classes", "true");
      JarOutputStream out = new JarOutputStream(Files.newOutputStream(jar.toPath()), manifest);
      Throwable var4 = null;

      try {
         out.putNextEntry(new JarEntry("wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent".replace('.', '/') + ".class"));
         out.write(agentClass());
         out.closeEntry();
      } catch (Throwable var13) {
         var4 = var13;
         throw var13;
      } finally {
         if (out != null) {
            if (var4 != null) {
               try {
                  out.close();
               } catch (Throwable var12) {
                  var4.addSuppressed(var12);
               }
            } else {
               out.close();
            }
         }

      }

      return jar;
   }

   private static byte[] agentClass() {
      String name = "wtf.tatp.meowtils.asm.api.runtime.generated.MeowtilsAgent".replace('.', '/');
      String inst = "Ljava/lang/instrument/Instrumentation;";
      ClassWriter cw = new ClassWriter(1);
      cw.visit(50, 49, name, (String)null, "java/lang/Object", (String[])null);
      cw.visitField(73, "instrumentation", "Ljava/lang/instrument/Instrumentation;", (String)null, (Object)null).visitEnd();
      String[] var3 = new String[]{"agentmain", "premain"};
      int var4 = var3.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         String method = var3[var5];
         MethodVisitor mv = cw.visitMethod(9, method, "(Ljava/lang/String;Ljava/lang/instrument/Instrumentation;)V", (String)null, (String[])null);
         mv.visitCode();
         mv.visitVarInsn(25, 1);
         mv.visitFieldInsn(179, name, "instrumentation", "Ljava/lang/instrument/Instrumentation;");
         mv.visitInsn(177);
         mv.visitMaxs(0, 0);
         mv.visitEnd();
      }

      cw.visitEnd();
      return cw.toByteArray();
   }

   private static void print(String message) {
      System.out.println("[Meowtils] " + message);
   }
}
