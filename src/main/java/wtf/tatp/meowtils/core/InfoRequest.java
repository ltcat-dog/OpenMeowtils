package wtf.tatp.meowtils.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import wtf.tatp.meowtils.Meowtils;

public class InfoRequest {
   private static final String URL = "https://info.meowtils.dev/";
   private static volatile String latest = "";
   private static volatile String message = "";
   private static volatile List<UUID> owner = Collections.emptyList();
   private static volatile List<UUID> developer = Collections.emptyList();
   private static volatile List<UUID> webDeveloper = Collections.emptyList();
   private static volatile List<UUID> staff = Collections.emptyList();
   private static volatile List<UUID> creator = Collections.emptyList();
   private static volatile boolean finished = false;

   public static void init() {
      Thread thread = new Thread(InfoRequest::fetch, "Meowtils-InfoRequest");
      thread.setDaemon(true);
      thread.start();
   }

   public static String getLatest() {
      return latest;
   }

   public static String getMessage() {
      return message;
   }

   public static List<UUID> getOwner() {
      return owner;
   }

   public static List<UUID> getDeveloper() {
      return developer;
   }

   public static List<UUID> getWebDeveloper() {
      return webDeveloper;
   }

   public static List<UUID> getStaff() {
      return staff;
   }

   public static List<UUID> getCreator() {
      return creator;
   }

   public static boolean isFinished() {
      return finished;
   }

   private static void fetch() {
      HttpURLConnection conn = null;

      try {
         conn = (HttpURLConnection)(new URL("https://info.meowtils.dev/")).openConnection();
         conn.setConnectTimeout(5000);
         conn.setReadTimeout(5000);
         conn.setRequestProperty("User-Agent", "Meowtils");
         Reader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8);
         Throwable var3 = null;

         JsonObject root;
         try {
            root = (new JsonParser()).parse(reader).getAsJsonObject();
         } catch (Throwable var21) {
            var3 = var21;
            throw var21;
         } finally {
            if (reader != null) {
               if (var3 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var20) {
                     var3.addSuppressed(var20);
                  }
               } else {
                  reader.close();
               }
            }

         }

         JsonObject badge = root.getAsJsonObject("badge");
         owner = uuids(badge.getAsJsonArray("owner"));
         developer = uuids(badge.getAsJsonArray("developer"));
         webDeveloper = uuids(badge.getAsJsonArray("webDeveloper"));
         staff = uuids(badge.getAsJsonArray("staff"));
         creator = uuids(badge.getAsJsonArray("creator"));
         latest = root.get("latest").getAsString();
         message = root.get("message").getAsString();
         Meowtils.info("Info request completed");
         finished = true;
      } catch (Exception var23) {
         Meowtils.error("Info request failed: " + var23);
      } finally {
         if (conn != null) {
            conn.disconnect();
            finished = true;
         }

      }

   }

   private static List<UUID> uuids(JsonArray jsonArray) {
      List<UUID> list = new ArrayList(jsonArray.size());
      Iterator var2 = jsonArray.iterator();

      while(var2.hasNext()) {
         JsonElement jsonElement = (JsonElement)var2.next();
         list.add(UUID.fromString(jsonElement.getAsString()));
      }

      return Collections.unmodifiableList(list);
   }
}
