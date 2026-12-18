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

public class HypixelPlayer implements StatsSource {
   private static final String PREFIX = "(Hypixel API) ";

   public String getId() {
      return "hypixel-player";
   }

   public StatsContainer fetch(String name) {
      Settings s = (Settings)Module.get(Settings.class);
      if (s.hypixelApiKey != null && !s.hypixelApiKey.isEmpty()) {
         HttpURLConnection conn = null;

         try {
            String url = "https://api.hypixel.net/v2/player?key=" + s.hypixelApiKey.replace(" ", "") + "&name=" + name;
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
            } else {
               BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
               Throwable var8 = null;

               Throwable var9;
               try {
                  response = (String)reader.lines().collect(Collectors.joining());
               } catch (Throwable var69) {
                  var9 = var69;
                  var8 = var69;
                  throw var69;
               } finally {
                  if (reader != null) {
                     if (var8 != null) {
                        try {
                           reader.close();
                        } catch (Throwable var68) {
                           var8.addSuppressed(var68);
                        }
                     } else {
                        reader.close();
                     }
                  }

               }

               JsonObject json = (new JsonParser()).parse(response).getAsJsonObject();
               if (json.has("success") && json.get("success").getAsBoolean()) {
                  if (json.has("player") && !json.get("player").isJsonNull()) {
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
                     Meowtils.info("(Hypixel API) Fetched stats for " + name);
                     StatsContainer var54 = container;
                     return var54;
                  } else {
                     Meowtils.error("(Hypixel API) missing player field");
                     return null;
                  }
               } else {
                  String cause = json.has("cause") ? json.get("cause").getAsString() : "Unknown reason";
                  Meowtils.error("(Hypixel API) error: " + cause);
                  return null;
               }
            }
         } catch (Exception var71) {
            Meowtils.error("Fetching stats from Hypixel API failed: " + var71.getMessage());
            Object var5 = null;
            return (StatsContainer)var5;
         } finally {
            if (conn != null) {
               conn.disconnect();
            }

         }
      } else {
         Meowtils.error("(Hypixel API) API key is missing");
         return null;
      }
   }
}
