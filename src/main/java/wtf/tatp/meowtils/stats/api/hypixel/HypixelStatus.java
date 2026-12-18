package wtf.tatp.meowtils.stats.api.hypixel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.stats.StatsSource;
import wtf.tatp.meowtils.stats.util.StatsUtil;

public class HypixelStatus implements StatsSource {
   private static final String PREFIX = "(Hypixel API) ";

   public String getId() {
      return "hypixel-status";
   }

   public StatsContainer fetch(String uuid) {
      Settings s = (Settings)Module.get(Settings.class);
      if (s.hypixelApiKey != null && !s.hypixelApiKey.isEmpty()) {
         HttpURLConnection conn = null;

         Throwable var8;
         try {
            String url = "https://api.hypixel.net/v2/status?key=" + s.hypixelApiKey.replace(" ", "") + "&uuid=" + uuid;
            conn = (HttpURLConnection)(new URL(url)).openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(this.getTimeout());
            conn.setReadTimeout(this.getTimeout());
            int code = conn.getResponseCode();
            String response;
            if (code != 200) {
               if (code == 400) {
                  Meowtils.error("(Hypixel API) Some data is missing");
               } else if (code == 403) {
                  Meowtils.error("(Hypixel API) Access forbidden");
               } else if (code == 429) {
                  Meowtils.error("(Hypixel API) Request limit has been reached");
               } else {
                  Meowtils.error("(Hypixel API) Unsigned error: " + code);
               }

               StatsUtil.drainErrorStream(conn);
               return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            var8 = null;

            Throwable var9;
            try {
               response = (String)reader.lines().collect(Collectors.joining());
            } catch (Throwable var30) {
               var9 = var30;
               var8 = var30;
               throw var30;
            } finally {
               if (reader != null) {
                  if (var8 != null) {
                     try {
                        reader.close();
                     } catch (Throwable var29) {
                        var8.addSuppressed(var29);
                     }
                  } else {
                     reader.close();
                  }
               }

            }

            JsonObject json = (new JsonParser()).parse(response).getAsJsonObject();
            if (!json.has("success") || !json.get("success").getAsBoolean()) {
               String cause = json.has("cause") ? json.get("cause").getAsString() : "Unknown reason";
               Meowtils.error("(Hypixel API) error: " + cause);
               return null;
            }

            if (json.has("session") && !json.get("session").isJsonNull()) {
               JsonObject sessionData = json.getAsJsonObject("session");
               boolean online = StatsUtil.getBoolean(sessionData, "online", false);
               String gameType = StatsUtil.getString(sessionData, "gameType", "Unknown");
               String mode = StatsUtil.getString(sessionData, "mode", "Unknown");
               String map = StatsUtil.getString(sessionData, "map", "Unknown");
               StatsContainer.OnlineStatus onlineStatus = new StatsContainer.OnlineStatus(online, gameType, mode, map);
               StatsContainer container = new StatsContainer();
               container.updateStatus(onlineStatus);
               Meowtils.info("(Hypixel API) Fetched status for " + uuid);
               StatsContainer var15 = container;
               return var15;
            }

            Meowtils.error("(Hypixel API) missing session field");
         } catch (Exception var32) {
            Meowtils.error("Fetching status from Hypixel API failed: " + var32.getMessage());
            return null;
         } finally {
            if (conn != null) {
               conn.disconnect();
            }

         }

         return null;
      } else {
         Meowtils.error("(Hypixel API) API key is missing");
         return null;
      }
   }
}
