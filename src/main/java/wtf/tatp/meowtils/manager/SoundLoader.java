package wtf.tatp.meowtils.manager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundManager;
import paulscode.sound.SoundSystem;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.reflect.reflections.ReflectSoundHandler;
import wtf.tatp.meowtils.reflect.reflections.ReflectSoundManager;

public class SoundLoader {
   private static final Random RANDOM = new Random();
   private static URL[] critSounds;
   private static SoundSystem soundSystem;
   private static int soundCounter = 0;

   public static void init() {
      try {
         soundSystem = getSoundSystem();
         critSounds = new URL[]{getSoundFile("/meowtils/sounds/crit/Crit1.ogg", "Crit1"), getSoundFile("/meowtils/sounds/crit/Crit2.ogg", "Crit2"), getSoundFile("/meowtils/sounds/crit/Crit3.ogg", "Crit3")};
         Meowtils.info("Sounds loaded!");
      } catch (Exception var1) {
         Meowtils.error("Failed to load sounds: " + var1);
      }

   }

   public static void playSound(int volume) {
      URL critSound = critSounds[RANDOM.nextInt(critSounds.length)];
      String sourceId = "meowtils_crit_" + soundCounter++;
      float vol = (float)volume / 100.0F;
      soundSystem.newSource(false, sourceId, critSound, "crit.ogg", false, 0.0F, 0.0F, 0.0F, 0, 0.0F);
      soundSystem.setVolume(sourceId, vol);
      soundSystem.play(sourceId);
      if (soundCounter > 50) {
         soundCounter = 0;
      }

   }

   private static URL getSoundFile(String jarPath, String name) throws IOException {
      InputStream inputStream = SoundLoader.class.getResourceAsStream(jarPath);
      if (inputStream == null) {
         throw new FileNotFoundException("Not in jar: " + jarPath);
      } else {
         File temp = File.createTempFile("meowtils_" + name + "_", ".ogg");
         temp.deleteOnExit();
         InputStream is = inputStream;
         Throwable var5 = null;

         try {
            FileOutputStream fileOutputStream = new FileOutputStream(temp);
            Throwable var7 = null;

            try {
               byte[] byteBuffer = new byte[4096];

               int n;
               while((n = is.read(byteBuffer)) != -1) {
                  fileOutputStream.write(byteBuffer, 0, n);
               }
            } catch (Throwable var31) {
               var7 = var31;
               throw var31;
            } finally {
               if (fileOutputStream != null) {
                  if (var7 != null) {
                     try {
                        fileOutputStream.close();
                     } catch (Throwable var30) {
                        var7.addSuppressed(var30);
                     }
                  } else {
                     fileOutputStream.close();
                  }
               }

            }
         } catch (Throwable var33) {
            var5 = var33;
            throw var33;
         } finally {
            if (is != null) {
               if (var5 != null) {
                  try {
                     is.close();
                  } catch (Throwable var29) {
                     var5.addSuppressed(var29);
                  }
               } else {
                  is.close();
               }
            }

         }

         return temp.toURI().toURL();
      }
   }

   private static SoundSystem getSoundSystem() {
      SoundManager soundManager = ReflectSoundHandler.INSTANCE.getSndManager(Minecraft.getMinecraft().getSoundHandler());
      return ReflectSoundManager.INSTANCE.getSndSystem(soundManager);
   }
}
