package wtf.tatp.meowtils.manager;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.ThreadUtil;

public class NotificationManager {
   private static final ResourceLocation NOTIFICATION = TextureManager.get("textures/notification/notification.png");
   private static final ResourceLocation ALERT_ICON = TextureManager.get("textures/icon/alert.png");
   private static final ResourceLocation BELL_ICON = TextureManager.get("textures/icon/bell.png");
   private static final ResourceLocation DETECTED_ICON = TextureManager.get("textures/icon/detected.png");
   private static final ResourceLocation FILE_ICON = TextureManager.get("textures/icon/file.png");
   private static final ResourceLocation INFO_ICON = TextureManager.get("textures/icon/info.png");
   private static final ResourceLocation SAFE_ICON = TextureManager.get("textures/icon/safe.png");
   private static final ResourceLocation SERVER_ICON = TextureManager.get("textures/icon/server.png");
   private static final ResourceLocation TIP_ICON = TextureManager.get("textures/icon/tip.png");
   private static final ResourceLocation UNFINISHED_ICON = TextureManager.get("textures/icon/unfinished.png");
   private static final ResourceLocation WARNING_ICON = TextureManager.get("textures/icon/warning.png");
   private static final ResourceLocation TARGET_ICON = TextureManager.get("textures/icon/target.png");
   private static long displayTime = 1500L;
   private static NotificationManager.Type selectedType;
   private static String notificationTitle;
   private static float notificationTitleScale;
   private static String notificationMessage;
   private static float notificationMessageScale;
   private static long startTime;
   private static final int WIDTH = 100;
   private static final int HEIGHT = 25;
   private static float offsetX;
   private static boolean displaying;

   public static void show(String title, String message, NotificationManager.Type type, long time) {
      if (!ThreadUtil.isMainThread()) {
         ThreadUtil.runOnMain(() -> {
            show(title, message, type, time);
         });
      } else {
         startTime = System.currentTimeMillis();
         displaying = true;
         offsetX = 100.0F;
         selectedType = type;
         displayTime = time;
         notificationTitle = title;
         notificationMessage = message;
         notificationTitleScale = 7.0F;
         notificationMessageScale = 5.0F;
      }
   }

   public static void show(String title, float titleScale, String message, float messageScale, NotificationManager.Type type, long time) {
      if (!ThreadUtil.isMainThread()) {
         ThreadUtil.runOnMain(() -> {
            show(title, titleScale, message, messageScale, type, time);
         });
      } else {
         show(title, message, type, time);
         notificationTitleScale = titleScale;
         notificationMessageScale = messageScale;
      }
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null && mc.theWorld != null) {
         ScaledResolution sr = new ScaledResolution(mc);
         if (displaying) {
            float scale = GuiUtil.getScale();
            long elapsed = System.currentTimeMillis() - startTime;
            NotificationManager.Type type = selectedType;
            ResourceLocation icon = this.getIcon(type);
            if (elapsed < 250L) {
               offsetX = 100.0F * (1.0F - (float)elapsed / 250.0F);
            } else if (elapsed < displayTime) {
               offsetX = 0.0F;
            } else {
               if (elapsed >= displayTime + 250L) {
                  displaying = false;
                  return;
               }

               offsetX = (float)(100L * (elapsed - displayTime)) / 250.0F;
            }

            int x = (int)((float)sr.getScaledWidth() / scale - 100.0F + offsetX);
            int y = (int)((float)sr.getScaledHeight() / scale - 25.0F - 10.0F);
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.scale(scale, scale, scale);
            mc.getTextureManager().bindTexture(NOTIFICATION);
            Gui.drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F, 100, 25, 100.0F, 25.0F);
            Color color = this.getIconColor(type);
            float r = (float)color.getRed() / 255.0F;
            float g = (float)color.getGreen() / 255.0F;
            float b = (float)color.getBlue() / 255.0F;
            mc.getTextureManager().bindTexture(icon);
            GlStateManager.color(r, g, b);
            Gui.drawModalRectWithCustomSizedTexture(x + 5, y + 4, 0.0F, 0.0F, 9, 9, 9.0F, 9.0F);
            Meowtils.fontRenderer.drawScaledStringWithShadow(notificationTitle, (float)(x + 18), (float)(y + 6), color.getRGB(), notificationTitleScale);
            Meowtils.fontRenderer.drawScaledStringWithShadow(notificationMessage, (float)(x + 19), (float)(y + 16), ColorUtil.WHITE.getRGB(), notificationMessageScale);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
         }
      }
   }

   private ResourceLocation getIcon(NotificationManager.Type type) {
      switch(type) {
      case ALERT:
         return ALERT_ICON;
      case BELL:
         return BELL_ICON;
      case DETECTED:
         return DETECTED_ICON;
      case FILE:
         return FILE_ICON;
      case INFO:
         return INFO_ICON;
      case SAFE:
         return SAFE_ICON;
      case SERVER:
         return SERVER_ICON;
      case TIP:
         return TIP_ICON;
      case UNFINISHED:
         return UNFINISHED_ICON;
      case WARNING:
         return WARNING_ICON;
      case TARGET:
         return TARGET_ICON;
      default:
         return INFO_ICON;
      }
   }

   private Color getIconColor(NotificationManager.Type type) {
      switch(type) {
      case ALERT:
         return ColorUtil.GOLD;
      case BELL:
         return ColorUtil.YELLOW;
      case DETECTED:
         return ColorUtil.RED;
      case FILE:
         return ColorUtil.DARK_AQUA;
      case INFO:
         return ColorUtil.WHITE;
      case SAFE:
         return ColorUtil.DARK_GREEN;
      case SERVER:
         return ColorUtil.BLUE;
      case TIP:
         return ColorUtil.GREEN;
      case UNFINISHED:
         return ColorUtil.AQUA;
      case WARNING:
         return ColorUtil.DARK_RED;
      case TARGET:
         return ColorUtil.LIGHT_PURPLE;
      default:
         return ColorUtil.WHITE;
      }
   }

   static {
      selectedType = NotificationManager.Type.INFO;
      notificationTitle = "Title";
      notificationMessage = "Message";
      startTime = -1L;
      offsetX = 0.0F;
      displaying = false;
   }

   public static enum Type {
      INFO,
      SAFE,
      TIP,
      BELL,
      FILE,
      SERVER,
      TARGET,
      UNFINISHED,
      ALERT,
      WARNING,
      DETECTED;
   }
}
