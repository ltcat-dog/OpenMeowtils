package wtf.tatp.meowtils.stats.api.abyss;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.stats.StatsSource;
import wtf.tatp.meowtils.stats.util.StatsUtil;
import wtf.tatp.meowtils.util.MojangNameToUUID;

public class AbyssPlayer implements StatsSource {
   private static final String PREFIX = "(Abyss API) ";

   public String getId() {
      return "abyss-player";
   }

   public StatsContainer fetch(String name) {
      String uuid;
      try {
         uuid = getUuid(name);
      } catch (Exception var72) {
         return null;
      }

      if (uuid == null) {
         return null;
      } else {
         HttpURLConnection conn = null;

         StatsContainer var54;
         try {
            String url = "http://api.abyssoverlay.com/player?uuid=" + uuid;
            conn = (HttpURLConnection)(new URL(url)).openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "node-ao/2.0.3");
            conn.setConnectTimeout(this.getTimeout());
            conn.setReadTimeout(this.getTimeout());
            int code = conn.getResponseCode();
            String response;
            if (code != 200) {
               Meowtils.error("(Abyss API) Error: " + code);
               StatsUtil.drainErrorStream(conn);
               return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            Throwable var8 = null;

            Throwable var9;
            try {
               response = (String)reader.lines().collect(Collectors.joining());
            } catch (Throwable var71) {
               var9 = var71;
               var8 = var71;
               throw var71;
            } finally {
               if (reader != null) {
                  if (var8 != null) {
                     try {
                        reader.close();
                     } catch (Throwable var70) {
                        var8.addSuppressed(var70);
                     }
                  } else {
                     reader.close();
                  }
               }

            }

            JsonObject json = (new JsonParser()).parse(response).getAsJsonObject();
            if (!json.has("success") || !json.get("success").getAsBoolean()) {
               String cause = json.has("cause") ? json.get("cause").getAsString() : "Unknown reason";
               Meowtils.error("(Abyss API) error: " + cause);
               return null;
            }

            if (!json.has("player") || json.get("player").isJsonNull()) {
               Meowtils.error("(Abyss API) missing player field");
               return null;
            }

            JsonObject playerData = json.getAsJsonObject("player");
            JsonObject lastExp = StatsUtil.getObj(playerData, "eugene");
            long firstLogin = StatsUtil.getLong(playerData, "firstLogin", 0L);
            long lastLogin = StatsUtil.getLong(playerData, "lastLogin", 0L);
            long lastLogout = StatsUtil.getLong(playerData, "lastLogout", 0L);
            int networkExp = StatsUtil.getInt(playerData, "networkExp", 0);
            int karma = StatsUtil.getInt(playerData, "karma", 0);
            int achievementPoints = StatsUtil.getInt(playerData, "achievementPoints", 0);
            long lastClaimedReward = StatsUtil.getLong(playerData, "lastClaimedReward", 0L);
            long lastClaimedExp = StatsUtil.getLong(lastExp, "dailyTwoKExp", 0L);
            String channel = StatsUtil.getString(playerData, "channel", "Unknown");
            String language = StatsUtil.getString(playerData, "userLanguage", "Unknown");
            StatsContainer.GeneralStats generalStats = new StatsContainer.GeneralStats(StatsUtil.getRank(playerData), StatsUtil.getPlusColor(playerData), firstLogin, lastLogin, lastLogout, networkExp, karma, achievementPoints, lastClaimedReward, lastClaimedExp, channel, language);
            JsonObject bw = StatsUtil.getObj(StatsUtil.getObj(playerData, "stats"), "Bedwars");
            int finalKills = StatsUtil.getInt(bw, "final_kills_bedwars", 0);
            int finalDeaths = StatsUtil.getInt(bw, "final_deaths_bedwars", 1);
            int beds = StatsUtil.getInt(bw, "beds_broken_bedwars", 0);
            int bedsLost = StatsUtil.getInt(bw, "beds_lost_bedwars", 0);
            double fkdr = (double)finalKills / (double)finalDeaths;
            int wins = StatsUtil.getInt(bw, "wins_bedwars", 0);
            int losses = StatsUtil.getInt(bw, "losses_bedwars", 1);
            double wlr = (double)wins / (double)losses;
            int ws = StatsUtil.getInt(bw, "winstreak", 0);
            int level = StatsUtil.getInt(StatsUtil.getObj(playerData, "achievements"), "bedwars_level", 0);
            double clutchRatio = bedsLost == 0 ? 0.0D : 1.0D - (double)finalDeaths / (double)bedsLost;
            StatsContainer.BedwarsStats bedwarsStats = new StatsContainer.BedwarsStats(level, finalKills, beds, bedsLost, fkdr, wlr, ws, clutchRatio);
            JsonObject sw = StatsUtil.getObj(StatsUtil.getObj(playerData, "stats"), "SkyWars");
            String skywarsLevel = StatsUtil.getString(sw, "levelFormatted", "0");
            int skywarsKills = StatsUtil.getInt(sw, "kills", 0);
            int skywarsDeaths = StatsUtil.getInt(sw, "deaths", 1);
            double skywarsKdr = (double)skywarsKills / (double)skywarsDeaths;
            int skywarsWins = StatsUtil.getInt(sw, "wins", 0);
            int skywarsLosses = StatsUtil.getInt(sw, "losses", 1);
            double skywarsWlr = (double)skywarsWins / (double)skywarsLosses;
            StatsContainer.SkywarsStats skywarsStats = new StatsContainer.SkywarsStats(skywarsLevel, skywarsKills, skywarsKdr, skywarsWins, skywarsWlr);
            StatsContainer container = new StatsContainer();
            container.updateGeneral(generalStats);
            container.updateBedwars(bedwarsStats);
            container.updateSkywars(skywarsStats);
            Meowtils.info("(Abyss API) Fetched stats for " + name);
            var54 = container;
         } catch (Exception var74) {
            Meowtils.error("Fetching stats from Abyss API failed: " + var74.getMessage());
            Object var5 = null;
            return (StatsContainer)var5;
         } finally {
            if (conn != null) {
               conn.disconnect();
            }

         }

         return var54;
      }
   }

   private static String getUuid(String name) throws Exception {
      CompletableFuture<String> future = new CompletableFuture();
      int timeout = 5000;
      MojangNameToUUID.lookup(name, future::complete);
      return (String)future.get(5000L, TimeUnit.MILLISECONDS);
   }
}
