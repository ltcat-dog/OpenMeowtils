package wtf.tatp.meowtils.manager;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class TextureManager {
   private static final Map<String, ResourceLocation> CACHE = new HashMap();

   public static ResourceLocation get(String path) {
      return (ResourceLocation)CACHE.computeIfAbsent(path, TextureManager::load);
   }

   private static ResourceLocation load(String path) {
      try {
         InputStream inputStream = TextureManager.class.getClassLoader().getResourceAsStream("meowtils/" + path);
         Throwable var2 = null;

         ResourceLocation var6;
         try {
            if (inputStream == null) {
               throw new IllegalStateException("Missing textures: " + path);
            }

            BufferedImage image = ImageIO.read(inputStream);
            DynamicTexture texture = new DynamicTexture(image);
            String key = "meowtils_asset/" + path;
            var6 = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(key, texture);
         } catch (Throwable var16) {
            var2 = var16;
            throw var16;
         } finally {
            if (inputStream != null) {
               if (var2 != null) {
                  try {
                     inputStream.close();
                  } catch (Throwable var15) {
                     var2.addSuppressed(var15);
                  }
               } else {
                  inputStream.close();
               }
            }

         }

         return var6;
      } catch (Exception var18) {
         throw new RuntimeException("Failed to load texture: " + path, var18);
      }
   }
}
