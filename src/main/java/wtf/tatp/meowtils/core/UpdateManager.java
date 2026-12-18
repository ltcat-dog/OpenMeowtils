package wtf.tatp.meowtils.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import org.apache.commons.io.FileUtils;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.Prefix;
import wtf.tatp.meowtils.util.ThreadUtil;

public class UpdateManager {
   private static final String MEOWTILS_LATEST = "https://api.github.com/repos/femboytatp/meowtils/releases/latest";
   private static final String MEOWTILS_UPDATER = "/MeowtilsAutoUpdate.meowtils";
   private static final String VERSION;
   private static final int RELEASE_RANK = 4;
   private static final int TIMEOUT_MS = 10000;
   private static boolean verified;

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (!verified && mc.thePlayer != null && mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         Meowtils.addMessage(EnumChatFormatting.GRAY + "Verifying " + EnumChatFormatting.DARK_PURPLE.toString() + EnumChatFormatting.BOLD + "Meowtils" + EnumChatFormatting.GRAY + " version...");
         Meowtils.warn("Verifying version.");
         verified = true;
         (new Thread(UpdateManager::checkForUpdate, "Meowtils-Updater")).start();
         EventManager.unregister(this);
      }
   }

   private static void checkForUpdate() {
      try {
         JsonObject release = fetchLatest();
         if (release == null) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Unable to fetch update.");
            Meowtils.error("Unable to fetch update.");
            return;
         }

         String latestTag = release.get("tag_name").getAsString();
         if (compareVersions(VERSION, latestTag) >= 0) {
            Meowtils.addMessage(EnumChatFormatting.GREEN + "Already using latest " + EnumChatFormatting.DARK_PURPLE.toString() + EnumChatFormatting.BOLD + "Meowtils" + EnumChatFormatting.GREEN + " version: " + EnumChatFormatting.GRAY + VERSION);
            Meowtils.warn("Using latest version already: " + latestTag);
            return;
         }

         JsonArray assets = release.getAsJsonArray("assets");
         if (assets.size() == 0) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Failed to verify version.");
            Meowtils.error("Failed to verify version, assets size was 0.");
            return;
         }

         String url = null;
         String name = null;
         String digest = null;
         Iterator var6 = assets.iterator();

         while(var6.hasNext()) {
            JsonElement e = (JsonElement)var6.next();
            JsonObject asset = e.getAsJsonObject();
            if (asset.get("name").getAsString().endsWith(".jar")) {
               url = asset.get("browser_download_url").getAsString();
               name = asset.get("name").getAsString();
               JsonElement digestElement = asset.get("digest");
               digest = digestElement != null && !digestElement.isJsonNull() ? digestElement.getAsString() : null;
               Meowtils.warn("Set URL and name, URL: " + url + " Name: " + name);
               break;
            }
         }

         if (url == null) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Failed to find update.");
            Meowtils.error("Failed to find update, browser_download_url was null.");
            return;
         }

         Meowtils.addMessage(EnumChatFormatting.DARK_PURPLE.toString() + EnumChatFormatting.BOLD + "Meowtils" + EnumChatFormatting.GREEN + " update " + EnumChatFormatting.GRAY + latestTag + EnumChatFormatting.GREEN + " is available!");
         if (((Settings)Module.get(Settings.class)).autoUpdate) {
            if (!verifyHash(digest)) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Unable to verify update, you will have to update manually.");
               return;
            }

            Meowtils.addMessage(EnumChatFormatting.GREEN + "Downloading update...");
            download(url, name);
            Meowtils.warn("Download URL: " + url + " Name: " + name);
         } else {
            ChatComponentText msg = new ChatComponentText(Prefix.getPrefix() + EnumChatFormatting.GREEN.toString() + EnumChatFormatting.BOLD + "Click to download update!");
            msg.setChatStyle((new ChatStyle()).setChatClickEvent(new ClickEvent(Action.OPEN_URL, url)).setChatHoverEvent(new HoverEvent(net.minecraft.event.HoverEvent.Action.SHOW_TEXT, new ChatComponentText(EnumChatFormatting.YELLOW + url))));
            ThreadUtil.runOnMain(() -> {
               Minecraft mc = Minecraft.getMinecraft();
               if (mc.thePlayer != null) {
                  mc.thePlayer.addChatMessage(msg);
               }

            });
            Meowtils.warn("Auto updates are disabled, manual download is required.");
         }
      } catch (Exception var10) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Failed to verify update.");
         Meowtils.error("Failed to verify update.");
         var10.printStackTrace();
      }

   }

   private static void download(String url, String name) {
      try {
         if (!Meowtils.AUTO_UPDATE_DIR.exists()) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Update directory does not exist or was not found.");
            Meowtils.error("Couldn't find cache directory for update: " + Meowtils.AUTO_UPDATE_DIR);
            return;
         }

         File oldJar = getCurrentJar();
         String newName;
         if (oldJar == null) {
            newName = name;
            Meowtils.error("Updated jar was null and did not get renamed.");
         } else {
            String oldName = oldJar.getName();
            boolean isVersioned = oldName.contains("-") && oldName.substring(0, oldName.lastIndexOf(46)).contains(".");
            if (isVersioned) {
               newName = name;
               Meowtils.warn("Updated jar was not renamed as it has version tags.");
            } else {
               newName = oldName;
               Meowtils.addMessage(EnumChatFormatting.GREEN + "Renamed jar to: " + EnumChatFormatting.WHITE + oldName.replace(".jar", ""));
               Meowtils.warn("Updated jar was renamed to: " + oldName);
            }
         }

         File target = new File(Meowtils.AUTO_UPDATE_DIR, newName);
         FileUtils.copyURLToFile(new URL(url), target, 10000, 10000);
         if (!updater(target)) {
            return;
         }

         Meowtils.addMessage(EnumChatFormatting.GREEN + "Done!" + EnumChatFormatting.GRAY.toString() + EnumChatFormatting.ITALIC + " Update will be applied next launch.");
         Meowtils.warn("Update is completed and will be applied next launch.");
      } catch (Exception var6) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Failed to download update.");
         Meowtils.error("Failed to download update.");
         var6.printStackTrace();
      }

   }

   private static boolean updater(File newJar) {
      Minecraft mc = Minecraft.getMinecraft();
      File autoUpdateJar = new File(mc.mcDataDir, "meowtils/auto_update/MeowtilsAutoUpdate.jar");

      try {
         InputStream is = UpdateManager.class.getResourceAsStream("/MeowtilsAutoUpdate.meowtils");
         Throwable var4 = null;

         try {
            if (is == null) {
               throw new FileNotFoundException("Not in jar: /MeowtilsAutoUpdate.meowtils");
            }

            Files.copy(is, autoUpdateJar.toPath(), new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
         } catch (Throwable var14) {
            var4 = var14;
            throw var14;
         } finally {
            if (is != null) {
               if (var4 != null) {
                  try {
                     is.close();
                  } catch (Throwable var13) {
                     var4.addSuppressed(var13);
                  }
               } else {
                  is.close();
               }
            }

         }
      } catch (Exception var16) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Failed to unpack updater jar, contact support.");
         Meowtils.error("Failed to unpack updater jar: " + var16);
         var16.printStackTrace();
         return false;
      }

      File oldJar = getCurrentJar();
      if (oldJar == null) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Unable to find path, you will have to update manually.");
         Meowtils.error("Old jar was null and you will have to update manually.");
         return false;
      } else {
         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
               String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
               (new ProcessBuilder(new String[]{javaBin, "-jar", autoUpdateJar.getAbsolutePath(), oldJar.getAbsolutePath(), newJar.getAbsolutePath()})).start();
               Meowtils.warn("Successfully registered shutdown hook for update.");
            } catch (Exception var4) {
               Meowtils.error("Unable to register shutdown hook for update jar.");
               var4.printStackTrace();
            }

         }));
         return true;
      }
   }

   private static File getCurrentJar() {
      try {
         URL url = UpdateManager.class.getProtectionDomain().getCodeSource().getLocation();
         URI uri = url.toURI();
         if ("jar".equals(uri.getScheme())) {
            String path = uri.getSchemeSpecificPart();
            uri = new URI(path.substring(0, path.lastIndexOf("!")));
         }

         File jar = new File(uri);
         if (jar.exists() && jar.getName().endsWith(".jar")) {
            return jar;
         } else {
            Meowtils.addMessage(EnumChatFormatting.RED + "Unexpected path, you will have to update manually.");
            Meowtils.error("Unexpected jar path, you will have to update manually. " + jar);
            return null;
         }
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   private static int compareVersions(String a, String b) {
      String[] versionA = splitVersion(a);
      String[] versionB = splitVersion(b);
      int base = compareNumbers(versionA[0], versionB[0]);
      if (base != 0) {
         return base;
      } else {
         int rankA = tagRank(versionA[1]);
         int rankB = tagRank(versionB[1]);
         if (rankA != rankB) {
            return Integer.compare(rankA, rankB);
         } else {
            return rankA == 4 ? 0 : compareNumbers(versionA[1], versionB[1]);
         }
      }
   }

   private static String[] splitVersion(String version) {
      String v = version.trim();
      if (v.startsWith("v") || v.startsWith("V")) {
         v = v.substring(1);
      }

      int dash = v.indexOf(45);
      return dash == -1 ? new String[]{v, ""} : new String[]{v.substring(0, dash), v.substring(dash + 1).toLowerCase(Locale.ROOT)};
   }

   private static int tagRank(String tag) {
      if (!tag.isEmpty() && !tag.startsWith("release")) {
         if (tag.startsWith("rc")) {
            return 3;
         } else if (tag.startsWith("beta")) {
            return 1;
         } else {
            return tag.startsWith("alpha") ? 0 : 2;
         }
      } else {
         return 4;
      }
   }

   private static int compareNumbers(String a, String b) {
      String[] numbersA = a.replaceAll("^\\D+", "").split("\\D+");
      String[] numbersB = b.replaceAll("^\\D+", "").split("\\D+");

      for(int i = 0; i < Math.max(numbersA.length, numbersB.length); ++i) {
         long vA = i < numbersA.length ? parseLong(numbersA[i]) : 0L;
         long vB = i < numbersB.length ? parseLong(numbersB[i]) : 0L;
         if (vA != vB) {
            return Long.compare(vA, vB);
         }
      }

      return 0;
   }

   private static boolean verifyHash(@Nullable String digest) {
      for(int i = 0; i < 40 && !InfoRequest.isFinished(); ++i) {
         try {
            Thread.sleep(250L);
         } catch (InterruptedException var3) {
            Thread.currentThread().interrupt();
            return false;
         }
      }

      String expected = normalizeHash(InfoRequest.getLatest());
      String actual = normalizeHash(digest);
      if (!expected.isEmpty() && !actual.isEmpty()) {
         if (!expected.equals(actual)) {
            Meowtils.error("Update hash mismatch.");
            return false;
         } else {
            Meowtils.warn("Update hash verified: " + actual);
            return true;
         }
      } else {
         Meowtils.error("Unable to verify update hash.");
         return false;
      }
   }

   private static String normalizeHash(@Nullable String hash) {
      if (hash == null) {
         return "";
      } else {
         String h = hash.trim().toLowerCase(Locale.ROOT);
         return h.startsWith("sha256:") ? h.substring("sha256:".length()) : h;
      }
   }

   private static JsonObject fetchLatest() throws Exception {
      HttpURLConnection conn = null;

      Object var3;
      try {
         conn = (HttpURLConnection)(new URL("https://api.github.com/repos/femboytatp/meowtils/releases/latest")).openConnection();
         conn.setRequestProperty("User-Agent", "Meowtils-Updater");
         conn.setConnectTimeout(10000);
         conn.setReadTimeout(10000);
         InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8);
         Throwable var2 = null;

         try {
            var3 = (new JsonParser()).parse(reader).getAsJsonObject();
         } catch (Throwable var19) {
            var3 = var19;
            var2 = var19;
            throw var19;
         } finally {
            if (reader != null) {
               if (var2 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var18) {
                     var2.addSuppressed(var18);
                  }
               } else {
                  reader.close();
               }
            }

         }
      } finally {
         if (conn != null) {
            conn.disconnect();
         }

      }

      return (JsonObject)var3;
   }

   private static long parseLong(String s) {
      try {
         return Long.parseLong(s);
      } catch (NumberFormatException var2) {
         return 0L;
      }
   }

   static {
      VERSION = Meowtils.BETA ? Meowtils.VERSION + "-" + Meowtils.BETA_VERSION : Meowtils.VERSION;
      verified = false;
   }
}
