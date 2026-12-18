package wtf.tatp.meowtils.manager;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.render.Cape;

public class CapeManager {
   private static String lastCape = null;
   private static ResourceLocation cachedCape = null;
   private static final int FRAME_DELAY = 100;
   private static ResourceLocation[] cachedFrames = null;

   public static ResourceLocation getCape(String selectedCape) {
      String capeKey = selectedCape.equals("Custom") ? "custom_" + ((Cape)Module.get(Cape.class)).customCapeName : selectedCape;
      if (!capeKey.equals(lastCape)) {
         lastCape = capeKey;
         cachedCape = null;
         cachedFrames = null;
         cachedCape = loadCape(selectedCape);
      }

      if (cachedFrames != null && cachedFrames.length > 0) {
         int frame = (int)(System.currentTimeMillis() / 100L % (long)cachedFrames.length);
         return cachedFrames[frame];
      } else {
         return cachedCape;
      }
   }

   private static ResourceLocation loadCape(String id) {
      try {
         if ("Custom".equalsIgnoreCase(id)) {
            String cape = ((Cape)Module.get(Cape.class)).customCapeName.replace(".png", "").replace(".gif", "");
            File capeGif = new File(Meowtils.CUSTOM_CAPE_DIR, cape + ".gif");
            File capePng = new File(Meowtils.CUSTOM_CAPE_DIR, cape + ".png");
            File file = capeGif.exists() ? capeGif : capePng;
            if (!file.exists()) {
               return null;
            } else if (file.getName().endsWith(".gif")) {
               InputStream inputStream = Files.newInputStream(file.toPath());
               Throwable var6 = null;

               ResourceLocation var7;
               try {
                  var7 = loadGif(inputStream, "custom_" + cape);
               } catch (Throwable var33) {
                  var6 = var33;
                  throw var33;
               } finally {
                  if (inputStream != null) {
                     if (var6 != null) {
                        try {
                           inputStream.close();
                        } catch (Throwable var32) {
                           var6.addSuppressed(var32);
                        }
                     } else {
                        inputStream.close();
                     }
                  }

               }

               return var7;
            } else {
               return registerTexture("custom_" + cape, 0, ImageIO.read(file));
            }
         } else {
            InputStream in = CapeManager.class.getClassLoader().getResourceAsStream("meowtils/capes/" + id + ".png");
            Throwable var2 = null;

            ResourceLocation var3;
            try {
               if (in == null) {
                  var3 = null;
                  return var3;
               }

               var3 = registerTexture(id, 0, ImageIO.read(in));
            } catch (Throwable var35) {
               var2 = var35;
               throw var35;
            } finally {
               if (in != null) {
                  if (var2 != null) {
                     try {
                        in.close();
                     } catch (Throwable var31) {
                        var2.addSuppressed(var31);
                     }
                  } else {
                     in.close();
                  }
               }

            }

            return var3;
         }
      } catch (Exception var37) {
         Meowtils.error("Failed to load cape: " + var37);
         return null;
      }
   }

   private static ResourceLocation loadGif(InputStream inputStream, String key) throws Exception {
      ImageReader reader = (ImageReader)ImageIO.getImageReadersByFormatName("gif").next();
      ArrayList frames = new ArrayList();

      try {
         ImageInputStream imageInputStream = ImageIO.createImageInputStream(inputStream);
         Throwable var5 = null;

         try {
            reader.setInput(imageInputStream, false);
            int count = reader.getNumImages(true);
            BufferedImage image = null;

            for(int i = 0; i < count; ++i) {
               BufferedImage frame = reader.read(i);
               if (frame != null) {
                  if (image == null) {
                     image = new BufferedImage(frame.getWidth(), frame.getHeight(), 2);
                  }

                  int left = 0;
                  int top = 0;
                  IIOMetadata metadata = reader.getImageMetadata(i);
                  Node root = metadata.getAsTree("javax_imageio_gif_image_1.0");

                  for(Node node = root.getFirstChild(); node != null; node = node.getNextSibling()) {
                     if ("ImageDescriptor".equals(node.getNodeName())) {
                        NamedNodeMap attributes = node.getAttributes();
                        left = Integer.parseInt(attributes.getNamedItem("imageLeftPosition").getNodeValue());
                        top = Integer.parseInt(attributes.getNamedItem("imageTopPosition").getNodeValue());
                        break;
                     }
                  }

                  Graphics2D g = image.createGraphics();
                  g.drawImage(frame, left, top, (ImageObserver)null);
                  g.dispose();
                  frames.add(registerTexture(key, i, image));
               }
            }
         } catch (Throwable var30) {
            var5 = var30;
            throw var30;
         } finally {
            if (imageInputStream != null) {
               if (var5 != null) {
                  try {
                     imageInputStream.close();
                  } catch (Throwable var29) {
                     var5.addSuppressed(var29);
                  }
               } else {
                  imageInputStream.close();
               }
            }

         }
      } finally {
         reader.dispose();
      }

      if (frames.isEmpty()) {
         return null;
      } else {
         cachedFrames = (ResourceLocation[])frames.toArray(new ResourceLocation[0]);
         return cachedFrames[0];
      }
   }

   private static ResourceLocation registerTexture(String key, int frame, BufferedImage image) {
      String location = "meowtils_cape/" + key.toLowerCase().replaceAll("[^a-z0-9_]", "_") + "/" + frame;
      return Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(location, new DynamicTexture(image));
   }
}
