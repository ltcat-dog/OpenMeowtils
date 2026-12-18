package wtf.tatp.meowtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.tatp.meowtils.command.RegisterCommand;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.core.InfoRequest;
import wtf.tatp.meowtils.core.LoadState;
import wtf.tatp.meowtils.core.ModConflictWarning;
import wtf.tatp.meowtils.core.StartupMessage;
import wtf.tatp.meowtils.core.UpdateManager;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.font.FontManager;
import wtf.tatp.meowtils.font.FontRenderer;
import wtf.tatp.meowtils.gui.ClickGUI;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.BindHandler;
import wtf.tatp.meowtils.handler.LatencyHandler;
import wtf.tatp.meowtils.handler.PartyHandler;
import wtf.tatp.meowtils.handler.ResetHandler;
import wtf.tatp.meowtils.handler.command.CommandHandler;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.SoundLoader;
import wtf.tatp.meowtils.manager.icons.RegisterIcon;
import wtf.tatp.meowtils.manager.session.SessionManager;
import wtf.tatp.meowtils.manager.slots.RegisterSlot;
import wtf.tatp.meowtils.module.bedwars.HeightOverlay;
import wtf.tatp.meowtils.module.hypixel.AutoGG;
import wtf.tatp.meowtils.module.hypixel.NickBot;
import wtf.tatp.meowtils.module.meowtils.GUI;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.module.skywars.ItemHighlight;
import wtf.tatp.meowtils.module.utility.ChatFilter;
import wtf.tatp.meowtils.stats.StatsManager;
import wtf.tatp.meowtils.util.FileUtil;
import wtf.tatp.meowtils.util.Prefix;
import wtf.tatp.meowtils.util.TeamUtil;
import wtf.tatp.meowtils.util.ThreadUtil;
import wtf.tatp.meowtils.util.Util;
import wtf.tatp.meowtils.util.anticheat.AntiCheatData;

public class Meowtils {
   private static boolean initialized = false;
   private static boolean preInitialized = false;
   public static boolean loadedExtensions = false;
   private static final Logger LOGGER = LogManager.getLogger("Meowtils");
   private static final Minecraft mc = Minecraft.getMinecraft();
   private static ClickGUI clickGUI;
   public static final File MEOWTILS_DIR;
   public static final File MEOWTILS_CONFIG;
   public static final File MEOWTILS_CONFIG_DIR;
   public static final File MEOWTILS_LOG;
   public static final File EXTENSION_DIR;
   public static final File CUSTOM_CAPE_DIR;
   public static final File CUSTOM_SKIN_DIR;
   public static final File ITEM_DIR;
   public static final File ITEMHIGHLIGHT_BLACKLIST;
   public static final File ITEMHIGHLIGHT_SAFELIST;
   public static final File AUTO_UPDATE_DIR;
   public static final File MEOWTILS_SAFELIST;
   public static final File MEOWTILS_BLACKLIST;
   public static final File MEOWTILS_FRIENDLIST;
   public static final File NICKBOT_LIST;
   public static final File AUTOGG_LIST;
   public static final File AUTOGL_LIST;
   public static final File CHAT_FILTER_DIR;
   public static final File DEFAULT_CHAT_FILTER;
   public static final String VERSION;
   public static final String BETA_VERSION;
   public static final boolean BETA;
   public static final boolean DEV;
   public static final boolean EXPERIMENTAL;
   public static FontRenderer fontRenderer;
   public static final Meowtils INSTANCE;

   public static void log(String msg) {
      System.out.println("[Meowtils]: " + msg);
   }

   public static void info(String msg) {
      LOGGER.info("[Meowtils]: {}", new Object[]{msg});
   }

   public static void warn(String msg) {
      LOGGER.warn("[Meowtils]: {}", new Object[]{msg});
   }

   public static void error(String msg) {
      LOGGER.error("[Meowtils]: {}", new Object[]{msg});
   }

   public static void fatal(String msg) {
      LOGGER.fatal("[Meowtils]: {}", new Object[]{msg});
   }

   public static void addMessage(String message) {
      if (!ThreadUtil.isMainThread()) {
         ThreadUtil.runOnMain(() -> {
            addMessage(message);
         });
      } else if (mc.thePlayer != null && mc.theWorld != null) {
         mc.thePlayer.addChatMessage(new ChatComponentText(Prefix.getPrefix() + EnumChatFormatting.RESET + message));
      }
   }

   public static void debugMessage(String message) {
      if (((GUI)Module.get(GUI.class)).debugMode) {
         if (!ThreadUtil.isMainThread()) {
            ThreadUtil.runOnMain(() -> {
               debugMessage(message);
            });
         } else if (mc.thePlayer != null && mc.theWorld != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(Prefix.getPrefix() + EnumChatFormatting.RESET + message));
         }
      }
   }

   public static void addCleanMessage(String message) {
      if (!ThreadUtil.isMainThread()) {
         ThreadUtil.runOnMain(() -> {
            addCleanMessage(message);
         });
      } else if (mc.thePlayer != null && mc.theWorld != null) {
         mc.thePlayer.addChatMessage(new ChatComponentText(message));
      }
   }

   public static void sendMessage(String message) {
      if (!ThreadUtil.isMainThread()) {
         ThreadUtil.runOnMain(() -> {
            sendMessage(message);
         });
      } else if (mc.thePlayer != null && mc.theWorld != null) {
         mc.thePlayer.sendChatMessage("/pc Meow » " + message);
      }
   }

   public static void sendCleanMessage(String message) {
      if (!ThreadUtil.isMainThread()) {
         ThreadUtil.runOnMain(() -> {
            sendCleanMessage(message);
         });
      } else if (mc.thePlayer != null && mc.theWorld != null) {
         mc.thePlayer.sendChatMessage(message);
      }
   }

   public static void preInit() {
      if (!preInitialized) {
         preInitialized = true;
         warn("Attempting to load..");
         INSTANCE.onPreInit();
         LoadState.initialized = true;
      }
   }

   public static void init() {
      if (!initialized) {
         initialized = true;
         INSTANCE.onInit();
         warn("Loaded successfully!");
      }
   }

   public void onPreInit() {
      FileUtil.createDir(MEOWTILS_DIR);
      FileUtil.createDir(MEOWTILS_CONFIG_DIR);
      FileUtil.createFile(MEOWTILS_CONFIG);
      FileUtil.createFile(MEOWTILS_LOG);
      InfoRequest.init();
   }

   public void onInit() {
      FileUtil.createDir(EXTENSION_DIR);
      FileUtil.createDir(AUTO_UPDATE_DIR);
      FileUtil.createDir(CUSTOM_CAPE_DIR);
      FileUtil.createDir(CUSTOM_SKIN_DIR);
      FileUtil.createDir(ITEM_DIR);
      FileUtil.createDir(CHAT_FILTER_DIR);
      FileUtil.createFile(MEOWTILS_SAFELIST);
      FileUtil.createFile(MEOWTILS_BLACKLIST);
      FileUtil.createFile(MEOWTILS_FRIENDLIST);
      FileUtil.createFile(ITEMHIGHLIGHT_BLACKLIST);
      FileUtil.createFile(ITEMHIGHLIGHT_SAFELIST);
      FileUtil.createFile(NICKBOT_LIST);
      FileUtil.createFile(AUTOGG_LIST);
      FileUtil.createFile(AUTOGL_LIST);
      FileUtil.createFile(DEFAULT_CHAT_FILTER);
      ConfigManager.load();
      fontRenderer = new FontRenderer(FontManager.load("Roboto-Regular.ttf"), FontManager.load("Roboto-Bold.ttf"), FontManager.load("Roboto-Italic.ttf"), FontManager.load("Roboto-BoldItalic.ttf"));
      clickGUI = new ClickGUI();
      RegisterCommand.init();
      RegisterIcon.init();
      RegisterSlot.init();
      ItemHighlight.init();
      HeightOverlay.init();
      SoundLoader.init();
      NickBot.init();
      AutoGG.init();
      GUI.init();
      ChatFilter.init();
      EventManager.register(this);
      EventManager.register(new SessionManager());
      EventManager.register(new AntiCheatData());
      EventManager.register(new ResetHandler());
      EventManager.register(new UpdateManager());
      EventManager.register(new PartyHandler());
      EventManager.register(new StartupMessage());
      EventManager.register(new TeamUtil());
      EventManager.register(new BindHandler());
      EventManager.register(new ModConflictWarning());
      EventManager.register(new ConfigManager());
      EventManager.register(new NotificationManager());
      EventManager.register(new CommandHandler());
      EventManager.register(new LatencyHandler());
      EventManager.register(new StatsManager());
   }

   public static ClickGUI getClickGUI() {
      return clickGUI;
   }

   public static void drawString(String text, int x, int y, float scale, int color) {
      if (((Settings)Module.get(Settings.class)).smoothFont) {
         fontRenderer.drawScaledStringWithShadow(text, (float)x, (float)y, color, scale * 10.0F);
      } else {
         GlStateManager.pushMatrix();
         GlStateManager.enableBlend();
         GlStateManager.scale(scale, scale, scale);
         mc.fontRendererObj.drawStringWithShadow(text, (float)x / scale, (float)y / scale, color);
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
      }

   }

   public static void drawWorldString(String text, float x, float y, float scale, int color) {
      if (((Settings)Module.get(Settings.class)).smoothFont) {
         float size = scale * 10.0F;
         fontRenderer.drawScaledStringWithShadow(text, x - fontRenderer.getStringWidth(text, size) / 2.0F, y, color, size);
      } else {
         GlStateManager.pushMatrix();
         GlStateManager.scale(scale, scale, scale);
         mc.fontRendererObj.drawStringWithShadow(text, (x - (float)mc.fontRendererObj.getStringWidth(text) * scale / 2.0F) / scale, y / scale, color);
         GlStateManager.popMatrix();
      }

   }

   public static int offsetString(float scale) {
      int height = mc.fontRendererObj.FONT_HEIGHT;
      int offset = ((Settings)Module.get(Settings.class)).smoothFont ? 2 : 3;
      return (int)((float)height * scale + (float)offset);
   }

   /** @deprecated */
   @Deprecated
   public static void notify(String title, String message, NotificationManager.Type type, long time) {
      NotificationManager.show(title, message, type, time);
   }

   /** @deprecated */
   @Deprecated
   public static boolean isLunar() {
      return Util.isClassLoaded("com.moonsworth.lunar.genesis.Genesis");
   }

   static {
      MEOWTILS_DIR = new File(mc.mcDataDir, "meowtils");
      MEOWTILS_CONFIG = new File(mc.mcDataDir, "meowtils/meowtils.json");
      MEOWTILS_CONFIG_DIR = new File(mc.mcDataDir, "meowtils/configs");
      MEOWTILS_LOG = new File(mc.mcDataDir, "meowtils/meowtils.log");
      EXTENSION_DIR = new File(mc.mcDataDir, "meowtils/extensions");
      CUSTOM_CAPE_DIR = new File(mc.mcDataDir, "meowtils/custom_cape");
      CUSTOM_SKIN_DIR = new File(mc.mcDataDir, "meowtils/custom_skins");
      ITEM_DIR = new File(mc.mcDataDir, "meowtils/items");
      ITEMHIGHLIGHT_BLACKLIST = new File(mc.mcDataDir, "meowtils/items/itemhighlightblacklist.json");
      ITEMHIGHLIGHT_SAFELIST = new File(mc.mcDataDir, "meowtils/items/itemhighlightsafelist.json");
      AUTO_UPDATE_DIR = new File(mc.mcDataDir, "meowtils/auto_update");
      MEOWTILS_SAFELIST = new File(mc.mcDataDir, "meowtils/meowtilssafelist.json");
      MEOWTILS_BLACKLIST = new File(mc.mcDataDir, "meowtils/meowtilsblacklist.json");
      MEOWTILS_FRIENDLIST = new File(mc.mcDataDir, "meowtils/meowtilsfriendlist.json");
      NICKBOT_LIST = new File(mc.mcDataDir, "meowtils/nickbot_list.json");
      AUTOGG_LIST = new File(mc.mcDataDir, "meowtils/autogg_list.json");
      AUTOGL_LIST = new File(mc.mcDataDir, "meowtils/autogl_list.json");
      CHAT_FILTER_DIR = new File(mc.mcDataDir, "meowtils/chatfilters");
      DEFAULT_CHAT_FILTER = new File(mc.mcDataDir, "meowtils/chatfilters/default.txt");
      INSTANCE = new Meowtils();
      Properties p = new Properties();

      try {
         InputStream is = Meowtils.class.getResourceAsStream("/version.properties");
         Throwable var2 = null;

         try {
            p.load(is);
         } catch (Throwable var12) {
            var2 = var12;
            throw var12;
         } finally {
            if (is != null) {
               if (var2 != null) {
                  try {
                     is.close();
                  } catch (Throwable var11) {
                     var2.addSuppressed(var11);
                  }
               } else {
                  is.close();
               }
            }

         }
      } catch (IOException var14) {
         throw new RuntimeException("Invalid Meowtils version", var14);
      }

      VERSION = p.getProperty("version");
      BETA_VERSION = p.getProperty("betaVersion");
      BETA = Boolean.parseBoolean(p.getProperty("beta"));
      DEV = Boolean.parseBoolean(p.getProperty("dev"));
      EXPERIMENTAL = Boolean.parseBoolean(p.getProperty("experimental"));
   }
}
