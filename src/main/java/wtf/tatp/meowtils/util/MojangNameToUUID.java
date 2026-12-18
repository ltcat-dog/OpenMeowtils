package wtf.tatp.meowtils.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.stats.util.StatsUtil;

public class MojangNameToUUID {
   private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2, (r) -> {
      Thread t = new Thread(r, "Meowtils-UUID-Lookup");
      t.setDaemon(true);
      return t;
   });

   public static void lookup(String name, Consumer<String> callback) {
      Minecraft mc = Minecraft.getMinecraft();
      if (callback != null) {
         if (name != null && !name.isEmpty()) {
            if (!mc.isCallingFromMinecraftThread()) {
               mc.addScheduledTask(() -> {
                  lookup(name, callback);
               });
            } else {
               String local = lookupLocal(name);
               if (local != null) {
                  callback.accept(local);
               } else {
                  try {
                     EXECUTOR.submit(() -> {
                        String result = lookupFromAPI(name);
                        mc.addScheduledTask(() -> {
                           try {
                              callback.accept(result);
                           } catch (Throwable var3) {
                              Meowtils.error("UUID callback failed: " + var3);
                           }

                        });
                     });
                  } catch (Throwable var5) {
                     callback.accept(null);
                  }

               }
            }
         } else {
            callback.accept(null);
         }
      }
   }

   private static String lookupLocal(String name) {
      Minecraft mc = Minecraft.getMinecraft();
      NetHandlerPlayClient netHandler = mc.getNetHandler();
      Iterator var3;
      GameProfile gameProfile;
      if (mc.theWorld != null) {
         var3 = mc.theWorld.playerEntities.iterator();

         while(var3.hasNext()) {
            EntityPlayer player = (EntityPlayer)var3.next();
            if (player != null) {
               gameProfile = player.getGameProfile();
               if (gameProfile != null && gameProfile.getName() != null && gameProfile.getId() != null && gameProfile.getName().equalsIgnoreCase(name)) {
                  return gameProfile.getId().toString();
               }
            }
         }
      }

      if (netHandler != null) {
         var3 = netHandler.getPlayerInfoMap().iterator();

         while(var3.hasNext()) {
            NetworkPlayerInfo info = (NetworkPlayerInfo)var3.next();
            if (info != null) {
               gameProfile = info.getGameProfile();
               if (gameProfile != null && gameProfile.getName() != null && gameProfile.getId() != null && gameProfile.getName().equalsIgnoreCase(name)) {
                  return gameProfile.getId().toString();
               }
            }
         }
      }

      return null;
   }

   private static String lookupFromAPI(String name) {
      HttpURLConnection conn = null;

      String raw;
      try {
         InputStreamReader reader;
         try {
            URL url = new URL("https://api.mojang.com/users/profiles/minecraft/" + name);
            conn = (HttpURLConnection)url.openConnection();
            conn.setRequestMethod("GET");
            conn.setReadTimeout(5000);
            conn.setConnectTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) {
               StatsUtil.drainErrorStream(conn);
               return null;
            }

            reader = new InputStreamReader(conn.getInputStream());
            Throwable var4 = null;

            try {
               JsonObject response = (new JsonParser()).parse(reader).getAsJsonObject();
               if (response != null && response.has("id") && !response.get("id").isJsonNull()) {
                  raw = response.get("id").getAsString();
                  String var7 = raw.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
                  return var7;
               }

               raw = null;
            } catch (Throwable var27) {
               var4 = var27;
               throw var27;
            } finally {
               if (reader != null) {
                  if (var4 != null) {
                     try {
                        reader.close();
                     } catch (Throwable var26) {
                        var4.addSuppressed(var26);
                     }
                  } else {
                     reader.close();
                  }
               }

            }
         } catch (Exception var29) {
            return null;
         }
      } finally {
         if (conn != null) {
            conn.disconnect();
         }

      }

      return raw;
   }
}
