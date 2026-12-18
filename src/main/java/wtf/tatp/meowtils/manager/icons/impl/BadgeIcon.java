package wtf.tatp.meowtils.manager.icons.impl;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.core.InfoRequest;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.icons.IconProvider;
import wtf.tatp.meowtils.module.meowtils.Icons;
import wtf.tatp.meowtils.module.utility.Freelook;
import wtf.tatp.meowtils.util.ColorUtil;

public class BadgeIcon implements IconProvider {
   public static final String BACKGROUND = "   ";
   private static final int OWNER_COLOR;
   private static final int DEVELOPER_COLOR;
   private static final int WEB_DEVELOPER_COLOR;
   private static final int STAFF_COLOR;
   private static final int CREATOR_COLOR;
   private static int normalColor;

   public String getPrefix(GameProfile profile, boolean tablist, boolean nametag) {
      if (nametag && !Icons.displayInNametag()) {
         return "";
      } else if (tablist && !Icons.displayInTab()) {
         return "";
      } else if (getColor(profile) == -2) {
         return "";
      } else {
         Minecraft mc = Minecraft.getMinecraft();
         return nametag && hiddenInNametag(mc.theWorld == null ? null : mc.theWorld.getPlayerEntityByUUID(profile.getId())) ? "" : "   ";
      }
   }

   public static boolean hiddenInNametag(EntityPlayer player) {
      return Freelook.isActive() || player != null && player.isSneaking();
   }

   public static int getColor(GameProfile profile) {
      Icons i = (Icons)Module.get(Icons.class);
      if (i.badgeIcon && profile != null && profile.getId() != null) {
         UUID uuid = profile.getId();
         EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
         boolean self = player != null && uuid.equals(player.getGameProfile().getId());
         if (self && !i.badgeForSelf) {
            return -2;
         } else if (self && normalColor != -1) {
            return normalColor;
         } else if (InfoRequest.getOwner().contains(uuid)) {
            return OWNER_COLOR;
         } else if (InfoRequest.getDeveloper().contains(uuid)) {
            return DEVELOPER_COLOR;
         } else if (InfoRequest.getWebDeveloper().contains(uuid)) {
            return WEB_DEVELOPER_COLOR;
         } else if (InfoRequest.getStaff().contains(uuid)) {
            return STAFF_COLOR;
         } else if (InfoRequest.getCreator().contains(uuid)) {
            return CREATOR_COLOR;
         } else {
            return self ? normalColor : -2;
         }
      } else {
         return -2;
      }
   }

   public static void setColor(int rgb) {
      try {
         normalColor = rgb;
      } catch (Exception var2) {
         Meowtils.error("Invalid color, should be an int: " + var2);
      }

   }

   static {
      OWNER_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.BLACK);
      DEVELOPER_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.DARK_RED);
      WEB_DEVELOPER_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.DARK_AQUA);
      STAFF_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.DARK_PURPLE);
      CREATOR_COLOR = ColorUtil.getRGBFromFormatting(EnumChatFormatting.GOLD);
      normalColor = ColorUtil.getRGBFromFormatting(EnumChatFormatting.WHITE);
   }
}
