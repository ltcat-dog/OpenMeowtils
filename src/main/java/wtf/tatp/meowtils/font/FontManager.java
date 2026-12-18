package wtf.tatp.meowtils.font;

import java.awt.Font;
import java.io.InputStream;

public class FontManager {
   public static Font load(String path) {
      try {
         InputStream inputStream = FontManager.class.getClassLoader().getResourceAsStream("meowtils/fonts/" + path);
         Throwable var2 = null;

         Font var3;
         try {
            if (inputStream == null) {
               throw new IllegalStateException("Missing font: " + path);
            }

            var3 = Font.createFont(0, inputStream);
         } catch (Throwable var13) {
            var2 = var13;
            throw var13;
         } finally {
            if (inputStream != null) {
               if (var2 != null) {
                  try {
                     inputStream.close();
                  } catch (Throwable var12) {
                     var2.addSuppressed(var12);
                  }
               } else {
                  inputStream.close();
               }
            }

         }

         return var3;
      } catch (Exception var15) {
         throw new RuntimeException("Failed to load font: " + path, var15);
      }
   }
}
