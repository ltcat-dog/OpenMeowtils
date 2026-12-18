package wtf.tatp.meowtils.stats.api.hypixel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.stats.StatsSource;
import wtf.tatp.meowtils.stats.util.StatsUtil;

public class HypixelRecent implements StatsSource {
   private static final String PREFIX = "(Hypixel API) ";

   public String getId() {
      return "hypixel-recent";
   }

   public StatsContainer fetch(String uuid) {
      Settings s = (Settings)Module.get(Settings.class);
      if (s.hypixelApiKey != null && !s.hypixelApiKey.isEmpty()) {
         HttpURLConnection conn = null;

         String response;
         try {
            String url = "https://api.hypixel.net/v2/recentgames?key=" + s.hypixelApiKey.replace(" ", "") + "&uuid=" + uuid;
            conn = (HttpURLConnection)(new URL(url)).openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(this.getTimeout());
            conn.setReadTimeout(this.getTimeout());
            int code = conn.getResponseCode();
            if (code == 200) {
               BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
               Throwable var8 = null;

               Throwable var9;
               try {
                  response = (String)reader.lines().collect(Collectors.joining());
               } catch (Throwable var35) {
                  var9 = var35;
                  var8 = var35;
                  throw var35;
               } finally {
                  if (reader != null) {
                     if (var8 != null) {
                        try {
                           reader.close();
                        } catch (Throwable var34) {
                           var8.addSuppressed(var34);
                        }
                     } else {
                        reader.close();
                     }
                  }

               }

               JsonObject json = (new JsonParser()).parse(response).getAsJsonObject();
               if (json.has("success") && json.get("success").getAsBoolean()) {
                  List<StatsContainer.RecentGames> recent = new ArrayList();
                  if (json.has("games") && json.get("games").isJsonArray()) {
                     JsonArray gamesArray = json.getAsJsonArray("games");
                     List<JsonObject> gameObjects = new ArrayList();
                     Iterator var11 = gamesArray.iterator();

                     while(var11.hasNext()) {
                        JsonElement element = (JsonElement)var11.next();
                        if (element.isJsonObject()) {
                           gameObjects.add(element.getAsJsonObject());
                        }
                     }

                     gameObjects.sort((a, b) -> {
                        return Long.compare(StatsUtil.getLong(b, "date", 0L), StatsUtil.getLong(a, "date", 0L));
                     });
                     int limit = Math.min(3, gameObjects.size());

                     for(int i = 0; i < limit; ++i) {
                        JsonObject game = (JsonObject)gameObjects.get(i);
                        long date = StatsUtil.getLong(game, "date", 0L);
                        long ended = StatsUtil.getLong(game, "ended", 0L);
                        String gameType = StatsUtil.getString(game, "gameType", "Unknown");
                        String mode = StatsUtil.getString(game, "mode", "Unknown");
                        String map = StatsUtil.getString(game, "map", "Unknown");
                        recent.add(new StatsContainer.RecentGames(date, gameType, mode, map, ended));
                     }
                  }

                  StatsContainer container = new StatsContainer();
                  container.updateRecent(recent);
                  Meowtils.info("(Hypixel API) Fetched stats for " + uuid);
                  StatsContainer var45 = container;
                  return var45;
               }

               String cause = json.has("cause") ? json.get("cause").getAsString() : "Unknown reason";
               Meowtils.error("(Hypixel API) error: " + cause);
               return null;
            }

            if (code == 400) {
               Meowtils.error("(Hypixel API) Some data is missing");
            } else if (code == 403) {
               Meowtils.error("(Hypixel API) Access forbidden");
            } else if (code == 422) {
               Meowtils.error("(Hypixel API) Some data is invalid");
            } else if (code == 429) {
               Meowtils.error("(Hypixel API) Request limit has been reached");
            } else {
               Meowtils.error("(Hypixel API) Unsigned error: " + code);
            }

            StatsUtil.drainErrorStream(conn);
         } catch (Exception var37) {
            Meowtils.error("Fetching recent from Hypixel API failed: " + var37.getMessage());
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
