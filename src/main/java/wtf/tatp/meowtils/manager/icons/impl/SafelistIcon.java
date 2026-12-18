package wtf.tatp.meowtils.manager.icons.impl;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.icons.IconProvider;
import wtf.tatp.meowtils.manager.lists.BlacklistManager;
import wtf.tatp.meowtils.manager.lists.SafelistManager;
import wtf.tatp.meowtils.module.meowtils.Icons;

public class SafelistIcon implements IconProvider {
   private static final String CHECK_ICON;
   private static final String CHECK_ICON_BLUE;

   public String getPrefix(GameProfile profile, boolean tablist, boolean nametag) {
      Minecraft mc = Minecraft.getMinecraft();
      if (!((Icons)Module.get(Icons.class)).safelistIcon) {
         return "";
      } else if (nametag && !Icons.displayInNametag()) {
         return "";
      } else if (tablist && !Icons.displayInTab()) {
         return "";
      } else {
         boolean blacklisted = BlacklistManager.isBlacklisted(profile.getId().toString()) || BlacklistManager.isBlacklisted(profile.getName());
         boolean safelisted = SafelistManager.isSafelisted(profile.getId().toString()) || SafelistManager.isSafelisted(profile.getName());
         boolean showIcon = !blacklisted && safelisted;
         return showIcon && profile.getId().equals(mc.thePlayer.getUniqueID()) ? CHECK_ICON_BLUE : (showIcon ? CHECK_ICON : "");
      }
   }

   static {
      CHECK_ICON = EnumChatFormatting.GREEN.toString() + EnumChatFormatting.BOLD + "✓ " + EnumChatFormatting.RESET;
      CHECK_ICON_BLUE = EnumChatFormatting.BLUE.toString() + EnumChatFormatting.BOLD + "✓ " + EnumChatFormatting.RESET;
   }
}
