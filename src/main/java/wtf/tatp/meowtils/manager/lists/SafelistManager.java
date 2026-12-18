package wtf.tatp.meowtils.manager.lists;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;
import wtf.tatp.meowtils.Meowtils;

public class SafelistManager {
   private static final File FILE;
   private static final Gson gson;
   private static final Type TYPE;
   private static Set<String> safelist;

   public static void add(String uuidOrName) {
      safelist.add(uuidOrName);
      saveSafelist();
   }

   public static void remove(String uuidOrName) {
      safelist.remove(uuidOrName);
      saveSafelist();
   }

   public static boolean isSafelisted(String uuidOrName) {
      return safelist.contains(uuidOrName);
   }

   private static void loadSafelist() {
      if (FILE.exists()) {
         try {
            Reader reader = new FileReader(FILE);
            Throwable var1 = null;

            try {
               safelist = (Set)gson.fromJson(reader, TYPE);
               if (safelist == null) {
                  safelist = new HashSet();
               }
            } catch (Throwable var11) {
               var1 = var11;
               throw var11;
            } finally {
               if (reader != null) {
                  if (var1 != null) {
                     try {
                        reader.close();
                     } catch (Throwable var10) {
                        var1.addSuppressed(var10);
                     }
                  } else {
                     reader.close();
                  }
               }

            }
         } catch (Exception var13) {
            var13.printStackTrace();
         }

      }
   }

   private static void saveSafelist() {
      try {
         Writer writer = new FileWriter(FILE);
         Throwable var1 = null;

         try {
            gson.toJson(safelist, writer);
         } catch (Throwable var11) {
            var1 = var11;
            throw var11;
         } finally {
            if (writer != null) {
               if (var1 != null) {
                  try {
                     writer.close();
                  } catch (Throwable var10) {
                     var1.addSuppressed(var10);
                  }
               } else {
                  writer.close();
               }
            }

         }
      } catch (IOException var13) {
         var13.printStackTrace();
      }

   }

   static {
      FILE = Meowtils.MEOWTILS_SAFELIST;
      gson = (new GsonBuilder()).setPrettyPrinting().create();
      TYPE = (new TypeToken<Set<String>>() {
      }).getType();
      safelist = new HashSet();
      loadSafelist();
   }
}
