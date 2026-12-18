package wtf.tatp.meowtils.stats.api.urchin;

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
import wtf.tatp.meowtils.manager.lists.UrchinManager;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.stats.StatsCache;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.stats.StatsSource;
import wtf.tatp.meowtils.stats.util.StatsUtil;

public class UrchinTags implements StatsSource {
   private static final String PREFIX = "(Urchin) ";

   public String getId() {
      return "urchin-tags";
   }

   public StatsContainer fetch(String name) {
      Settings s = (Settings)Module.get(Settings.class);
      if (s.coralApiKey != null && !s.coralApiKey.isEmpty()) {
         HttpURLConnection conn = null;

         StatsContainer var9;
         try {
            String response;
            try {
               String url = "https://api.urchin.gg/v3/player/tags?player=" + name + "&key=" + s.coralApiKey.replace(" ", "");
               conn = (HttpURLConnection)(new URL(url)).openConnection();
               conn.setRequestMethod("GET");
               conn.setRequestProperty("User-Agent", "Mozilla/5.0");
               conn.setConnectTimeout(this.getTimeout());
               conn.setReadTimeout(this.getTimeout());
               if (conn.getResponseCode() != 200) {
                  Meowtils.error("(Urchin) Error: " + conn.getResponseCode());
                  StatsUtil.drainErrorStream(conn);
                  return null;
               }

               response = readResponse(conn);
               JsonObject json = (new JsonParser()).parse(response).getAsJsonObject();
               String uuid = getString(json, "uuid");
               List<StatsContainer.UrchinTag> tags = parseTags(json.has("tags") && json.get("tags").isJsonArray() ? json.getAsJsonArray("tags") : new JsonArray());
               Meowtils.info("(Urchin) Fetched blacklist for: " + name);
               var9 = this.storeResult(name, uuid, tags);
            } catch (Exception var13) {
               Meowtils.error("(Urchin) Fetching blacklist failed: " + var13.getMessage());
               return null;
            }
         } finally {
            if (conn != null) {
               conn.disconnect();
            }

         }

         return var9;
      } else {
         Meowtils.error("(Urchin) API key is missing");
         return null;
      }
   }

   private StatsContainer storeResult(String name, String uuid, List<StatsContainer.UrchinTag> tags) {
      if (tags.isEmpty()) {
         UrchinManager.remove(name, uuid);
      } else {
         UrchinManager.put(name, uuid, tags);
      }

      StatsContainer container = new StatsContainer();
      container.updateUrchinTags(tags);
      StatsCache.put(this.getId() + ":" + name.toLowerCase(), container);
      return container;
   }

   private static List<StatsContainer.UrchinTag> parseTags(JsonArray tagsArray) {
      List<StatsContainer.UrchinTag> tags = new ArrayList();
      Iterator var2 = tagsArray.iterator();

      while(var2.hasNext()) {
         JsonElement element = (JsonElement)var2.next();
         if (element.isJsonObject()) {
            JsonObject tag = element.getAsJsonObject();
            String type = getString(tag, "tag_type");
            if (type.isEmpty()) {
               type = getString(tag, "type");
            }

            if (!isStaleTag(type)) {
               tags.add(new StatsContainer.UrchinTag(type, getString(tag, "reason"), getString(tag, "added_on")));
            }
         }
      }

      return tags;
   }

   private static String readResponse(HttpURLConnection conn) throws Exception {
      BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
      Throwable var2 = null;

      String var3;
      try {
         var3 = (String)reader.lines().collect(Collectors.joining());
      } catch (Throwable var12) {
         var2 = var12;
         throw var12;
      } finally {
         if (reader != null) {
            if (var2 != null) {
               try {
                  reader.close();
               } catch (Throwable var11) {
                  var2.addSuppressed(var11);
               }
            } else {
               reader.close();
            }
         }

      }

      return var3;
   }

   public static String formatTag(String tag) {
      if (isStaleTag(tag)) {
         return "Unknown";
      } else {
         String[] words = tag.split("_");
         StringBuilder formatted = new StringBuilder();
         String[] var3 = words;
         int var4 = words.length;

         for(int var5 = 0; var5 < var4; ++var5) {
            String word = var3[var5];
            if (!word.isEmpty()) {
               if (formatted.length() > 0) {
                  formatted.append(' ');
               }

               formatted.append(Character.toUpperCase(word.charAt(0)));
               if (word.length() > 1) {
                  formatted.append(word.substring(1).toLowerCase());
               }
            }
         }

         return formatted.length() == 0 ? "Unknown" : formatted.toString();
      }
   }

   public static boolean isStaleTag(String type) {
      return type == null || type.isEmpty() || type.equalsIgnoreCase("unknown");
   }

   public static boolean hasStaleTags(List<StatsContainer.UrchinTag> tags) {
      if (tags != null && !tags.isEmpty()) {
         Iterator var1 = tags.iterator();

         StatsContainer.UrchinTag tag;
         do {
            if (!var1.hasNext()) {
               return false;
            }

            tag = (StatsContainer.UrchinTag)var1.next();
         } while(tag != null && !isStaleTag(tag.type));

         return true;
      } else {
         return false;
      }
   }

   private static String getString(JsonObject json, String key) {
      return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : "";
   }
}
