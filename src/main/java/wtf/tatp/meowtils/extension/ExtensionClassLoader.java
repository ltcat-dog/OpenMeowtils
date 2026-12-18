package wtf.tatp.meowtils.extension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.asm.api.mappings.RuntimeRemapper;

public class ExtensionClassLoader extends ClassLoader implements Closeable {
   private final Map<String, byte[]> resources = new HashMap();
   private final Map<String, String[]> supertypes = new HashMap();
   private final Map<String, byte[]> remapped = new HashMap();

   public ExtensionClassLoader(byte[] jarBytes, ClassLoader cl) throws IOException {
      super(cl);
      JarInputStream j = new JarInputStream(new ByteArrayInputStream(jarBytes));
      Throwable var4 = null;

      try {
         JarEntry entry;
         try {
            while((entry = j.getNextJarEntry()) != null) {
               if (!entry.isDirectory()) {
                  ByteArrayOutputStream b = new ByteArrayOutputStream();
                  byte[] buffer = new byte[4096];

                  int n;
                  while((n = j.read(buffer)) != -1) {
                     b.write(buffer, 0, n);
                  }

                  this.resources.put(entry.getName(), b.toByteArray());
               }
            }
         } catch (Throwable var16) {
            var4 = var16;
            throw var16;
         }
      } finally {
         if (j != null) {
            if (var4 != null) {
               try {
                  j.close();
               } catch (Throwable var15) {
                  var4.addSuppressed(var15);
               }
            } else {
               j.close();
            }
         }

      }

   }

   protected Class<?> findClass(String name) throws ClassNotFoundException {
      byte[] bytes = this.getRemapped(name.replace('.', '/'));
      if (bytes == null) {
         throw new ClassNotFoundException(name);
      } else {
         return this.defineClass(name, bytes, 0, bytes.length);
      }
   }

   public synchronized byte[] getRemapped(String className) {
      String path = className + ".class";
      byte[] bytes = (byte[])this.remapped.get(path);
      if (bytes == null) {
         byte[] classBytes = (byte[])this.resources.get(path);
         if (classBytes == null) {
            return null;
         }

         bytes = RuntimeRemapper.remapExtension(classBytes, MappingEnvironment.getMappings(), MappingEnvironment.getCurrent(), this, this.supertypes);
         this.remapped.put(path, bytes);
      }

      return bytes;
   }

   public byte[] getClassBytes(String className) {
      return (byte[])this.resources.get(className + ".class");
   }

   public List<String> getClassNames() {
      List<String> names = new ArrayList();
      Iterator var2 = this.resources.keySet().iterator();

      while(var2.hasNext()) {
         String path = (String)var2.next();
         if (path.endsWith(".class") && !path.startsWith("META-INF/")) {
            names.add(path.substring(0, path.length() - 6));
         }
      }

      return names;
   }

   public InputStream getResourceAsStream(String name) {
      byte[] data = (byte[])this.resources.get(name);
      return (InputStream)(data != null ? new ByteArrayInputStream(data) : super.getResourceAsStream(name));
   }

   public URL getResource(String name) {
      final byte[] data = (byte[])this.resources.get(name);
      if (data == null) {
         return super.getResource(name);
      } else {
         try {
            return new URL("meowtils-extension", (String)null, -1, "/" + name, new URLStreamHandler() {
               protected URLConnection openConnection(URL url) {
                  return new URLConnection(url) {
                     public void connect() {
                     }

                     public InputStream getInputStream() {
                        return new ByteArrayInputStream(data);
                     }
                  };
               }
            });
         } catch (MalformedURLException var4) {
            return null;
         }
      }
   }

   public void close() {
      this.resources.clear();
      this.supertypes.clear();
      this.remapped.clear();
   }
}
