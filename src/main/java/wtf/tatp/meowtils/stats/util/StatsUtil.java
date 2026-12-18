package wtf.tatp.meowtils.stats.util;

import com.google.gson.JsonObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import net.minecraft.util.EnumChatFormatting;

public class StatsUtil {
   public static String getRank(JsonObject playerData) {
      String newRank;
      if (playerData.has("rank") && !playerData.get("rank").isJsonNull()) {
         newRank = playerData.get("rank").getAsString();
         if (!newRank.equals("NORMAL")) {
            if (newRank.equals("STAFF")) {
               return "ዞ";
            }

            if (newRank.equals("YOUTUBER")) {
               return "YOUTUBE";
            }
         }
      }

      if (playerData.has("monthlyPackageRank") && !playerData.get("monthlyPackageRank").isJsonNull() && "SUPERSTAR".equals(playerData.get("monthlyPackageRank").getAsString())) {
         return "MVP++";
      } else if (playerData.has("newPackageRank") && !playerData.get("newPackageRank").isJsonNull()) {
         newRank = playerData.get("newPackageRank").getAsString();
         if ("VIP_PLUS".equals(newRank)) {
            return "VIP+";
         } else {
            return "MVP_PLUS".equals(newRank) ? "MVP+" : newRank;
         }
      } else {
         return playerData.has("packageRank") && !playerData.get("packageRank").isJsonNull() ? playerData.get("packageRank").getAsString() : "NONE";
      }
   }

   public static EnumChatFormatting getPlusColor(JsonObject playerData) {
      if (playerData.has("rankPlusColor") && !playerData.get("rankPlusColor").isJsonNull()) {
         try {
            String color = playerData.get("rankPlusColor").getAsString().toUpperCase();
            return EnumChatFormatting.valueOf(color);
         } catch (IllegalArgumentException var2) {
            return EnumChatFormatting.RED;
         }
      } else {
         return EnumChatFormatting.RED;
      }
   }

   public static EnumChatFormatting getRankColor(String rank) {
      byte var2 = -1;
      switch(rank.hashCode()) {
      case -273762557:
         if (rank.equals("YOUTUBE")) {
            var2 = 5;
         }
         break;
      case 4830:
         if (rank.equals("ዞ")) {
            var2 = 6;
         }
         break;
      case 76743:
         if (rank.equals("MVP")) {
            var2 = 0;
         }
         break;
      case 84989:
         if (rank.equals("VIP")) {
            var2 = 3;
         }
         break;
      case 2379076:
         if (rank.equals("MVP+")) {
            var2 = 1;
         }
         break;
      case 2634702:
         if (rank.equals("VIP+")) {
            var2 = 4;
         }
         break;
      case 73751399:
         if (rank.equals("MVP++")) {
            var2 = 2;
         }
      }

      switch(var2) {
      case 0:
      case 1:
         return EnumChatFormatting.AQUA;
      case 2:
         return EnumChatFormatting.GOLD;
      case 3:
      case 4:
         return EnumChatFormatting.GREEN;
      case 5:
      case 6:
         return EnumChatFormatting.RED;
      default:
         return EnumChatFormatting.GRAY;
      }
   }

   public static String getFormattedRankDisplay(String rank, EnumChatFormatting plusColor) {
      if ("ዞ".equals(rank)) {
         return EnumChatFormatting.RED + "[" + EnumChatFormatting.GOLD + "ዞ" + EnumChatFormatting.RED + "] ";
      } else if ("YOUTUBE".equals(rank)) {
         return EnumChatFormatting.RED + "[" + EnumChatFormatting.WHITE + "YOUTUBE" + EnumChatFormatting.RED + "] ";
      } else if ("MVP++".equals(rank)) {
         return EnumChatFormatting.GOLD + "[MVP" + plusColor + "++" + EnumChatFormatting.GOLD + "] ";
      } else if ("MVP+".equals(rank)) {
         return EnumChatFormatting.AQUA + "[MVP" + plusColor + "+" + EnumChatFormatting.AQUA + "] ";
      } else if ("VIP+".equals(rank)) {
         return EnumChatFormatting.GREEN + "[VIP" + EnumChatFormatting.GOLD + "+" + EnumChatFormatting.GREEN + "] ";
      } else {
         return !"NONE".equals(rank) ? getRankColor(rank) + "[" + rank + "] " : EnumChatFormatting.GRAY + " ";
      }
   }

   public static String formattedChannel(String channel) {
      byte var2 = -1;
      switch(channel.hashCode()) {
      case -830724842:
         if (channel.equals("OFFICER")) {
            var2 = 3;
         }
         break;
      case 64897:
         if (channel.equals("ALL")) {
            var2 = 1;
         }
         break;
      case 68174803:
         if (channel.equals("GUILD")) {
            var2 = 2;
         }
         break;
      case 75899590:
         if (channel.equals("PARTY")) {
            var2 = 0;
         }
         break;
      case 1379812394:
         if (channel.equals("Unknown")) {
            var2 = 4;
         }
      }

      switch(var2) {
      case 0:
         return EnumChatFormatting.BLUE + "Party";
      case 1:
         return EnumChatFormatting.GREEN + "All";
      case 2:
         return EnumChatFormatting.DARK_GREEN + "Guild";
      case 3:
         return EnumChatFormatting.DARK_AQUA + "Officer";
      case 4:
         return EnumChatFormatting.RED + "Unknown";
      default:
         return channel;
      }
   }

   public static boolean isUnknown(String stat) {
      return stat.equals("Unknown");
   }

   public static JsonObject getObj(JsonObject object, String key) {
      return object.has(key) && object.get(key).isJsonObject() ? object.getAsJsonObject(key) : new JsonObject();
   }

   public static boolean getBoolean(JsonObject object, String key, boolean fallback) {
      return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsBoolean() : fallback;
   }

   public static String getString(JsonObject object, String key, String fallback) {
      return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : fallback;
   }

   public static int getInt(JsonObject object, String key, int fallback) {
      return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsInt() : fallback;
   }

   public static long getLong(JsonObject object, String key, long fallback) {
      return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsLong() : fallback;
   }

   public static double getDouble(JsonObject object, String key, double fallback) {
      return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsDouble() : fallback;
   }

   public static String extractValue(String html, String start, String end) {
      int startIndex = html.indexOf(start);
      if (startIndex == -1) {
         return "";
      } else {
         startIndex += start.length();
         int endIndex = html.indexOf(end, startIndex);
         return endIndex == -1 ? "" : html.substring(startIndex, endIndex).trim();
      }
   }

   public static void drainErrorStream(HttpURLConnection conn) {
      if (conn != null) {
         try {
            InputStream err = conn.getErrorStream();
            Throwable var2 = null;

            try {
               if (err != null) {
                  byte[] buffer = new byte[1024];

                  while(true) {
                     if (err.read(buffer) != -1) {
                        continue;
                     }
                  }
               }
            } catch (Throwable var12) {
               var2 = var12;
               throw var12;
            } finally {
               if (err != null) {
                  if (var2 != null) {
                     try {
                        err.close();
                     } catch (Throwable var11) {
                        var2.addSuppressed(var11);
                     }
                  } else {
                     err.close();
                  }
               }

            }
         } catch (Exception var14) {
         }

      }
   }
}
