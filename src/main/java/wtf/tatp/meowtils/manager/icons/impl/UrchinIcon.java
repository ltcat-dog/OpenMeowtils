package wtf.tatp.meowtils.manager.icons.impl;

import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.icons.IconProvider;
import wtf.tatp.meowtils.module.hypixel.Stats;
import wtf.tatp.meowtils.module.meowtils.Icons;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.util.PlayerUtil;

public class UrchinIcon implements IconProvider {
   private static final String DARK_RED_SPIKE;
   private static final String RED_SPIKE;
   private static final String PURPLE_SPIKE;
   private static final String GRAY_SPIKE;
   private static final String DARK_GRAY_SPIKE;
   private static final String YELLOW_STAR;
   private static final String YELLOW_INFO;

   public String getPrefix(GameProfile profile, boolean tablist, boolean nametag) {
      Stats s = (Stats)Module.get(Stats.class);
      if (s != null && s.enabled) {
         if (!s.urchinIcon) {
            return "";
         } else if (!s.urchinApi) {
            return "";
         } else if (nametag && !Icons.displayInNametag()) {
            return "";
         } else if (tablist && !Icons.displayInTab()) {
            return "";
         } else if (profile == null) {
            return "";
         } else {
            String name = profile.getName();
            if (name != null && !name.isEmpty()) {
               if (profile.getId() == null) {
                  return "";
               } else if (profile.getId().version() == 2) {
                  return "";
               } else if (PlayerUtil.isNicked(profile)) {
                  return "";
               } else {
                  EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
                  if (s.urchinIgnoreSelf && player != null && name.equals(player.getName())) {
                     return "";
                  } else {
                     StatsContainer stats = Stats.getCachedUrchin(name);
                     if (stats == null) {
                        return "";
                     } else if (stats.urchinTags != null && !stats.urchinTags.isEmpty()) {
                        StringBuilder urchinTag = new StringBuilder();
                        Iterator var9 = stats.urchinTags.iterator();

                        while(var9.hasNext()) {
                           StatsContainer.UrchinTag tag = (StatsContainer.UrchinTag)var9.next();
                           if (tag != null && tag.type != null) {
                              urchinTag.append(this.getTag(tag));
                           }
                        }

                        return urchinTag.toString();
                     } else {
                        return "";
                     }
                  }
               }
            } else {
               return "";
            }
         }
      } else {
         return "";
      }
   }

   private String getTag(StatsContainer.UrchinTag tag) {
      String var2 = tag.type;
      byte var3 = -1;
      switch(var2.hashCode()) {
      case -1177318867:
         if (var2.equals("account")) {
            var3 = 5;
         }
         break;
      case -897788689:
         if (var2.equals("sniper")) {
            var3 = 3;
         }
         break;
      case -709200821:
         if (var2.equals("blatant_cheater")) {
            var3 = 0;
         }
         break;
      case 3237038:
         if (var2.equals("info")) {
            var3 = 4;
         }
         break;
      case 557191019:
         if (var2.equals("caution")) {
            var3 = 6;
         }
         break;
      case 1163011040:
         if (var2.equals("confirmed_cheater")) {
            var3 = 1;
         }
         break;
      case 2040026365:
         if (var2.equals("closet_cheater")) {
            var3 = 2;
         }
      }

      switch(var3) {
      case 0:
         return DARK_RED_SPIKE;
      case 1:
         return PURPLE_SPIKE;
      case 2:
         return YELLOW_STAR;
      case 3:
         return RED_SPIKE;
      case 4:
         return GRAY_SPIKE;
      case 5:
         return DARK_GRAY_SPIKE;
      case 6:
         return YELLOW_INFO;
      default:
         return "";
      }
   }

   static {
      DARK_RED_SPIKE = EnumChatFormatting.DARK_RED + "✹ " + EnumChatFormatting.RESET;
      RED_SPIKE = EnumChatFormatting.RED + "✹ " + EnumChatFormatting.RESET;
      PURPLE_SPIKE = EnumChatFormatting.DARK_PURPLE + "✹ " + EnumChatFormatting.RESET;
      GRAY_SPIKE = EnumChatFormatting.GRAY + "✹ " + EnumChatFormatting.RESET;
      DARK_GRAY_SPIKE = EnumChatFormatting.DARK_GRAY + "✹ " + EnumChatFormatting.RESET;
      YELLOW_STAR = EnumChatFormatting.YELLOW + "✴ " + EnumChatFormatting.RESET;
      YELLOW_INFO = EnumChatFormatting.YELLOW + "ⓘ " + EnumChatFormatting.RESET;
   }
}
