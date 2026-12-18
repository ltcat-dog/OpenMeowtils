package wtf.tatp.meowtils.util;

import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;

public class NameUtil {
   public static String getTabDisplayName(String playerName) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.theWorld != null && mc.theWorld.getScoreboard() != null) {
         Scoreboard scoreboard = mc.theWorld.getScoreboard();
         ScorePlayerTeam team = scoreboard.getPlayersTeam(playerName);
         return team != null ? team.getColorPrefix() + playerName + team.getColorSuffix() : playerName;
      } else {
         return playerName;
      }
   }

   public static EnumChatFormatting getNameColor(String formattedName) {
      if (formattedName != null && !formattedName.isEmpty()) {
         Map<EnumChatFormatting, Integer> counts = new EnumMap(EnumChatFormatting.class);
         EnumChatFormatting current = EnumChatFormatting.WHITE;

         for(int i = 0; i < formattedName.length(); ++i) {
            char c = formattedName.charAt(i);
            if (c == 167 && i + 1 < formattedName.length()) {
               ++i;
               char code = formattedName.charAt(i);
               if (code >= '0' && code <= '9' || code >= 'a' && code <= 'f') {
                  current = ColorUtil.getColorFromCode(code);
               }
            } else if (c != ' ') {
               counts.merge(current, 1, Integer::sum);
            }
         }

         return (EnumChatFormatting)counts.entrySet().stream().max(Entry.comparingByValue()).map(Entry::getKey).orElse(EnumChatFormatting.WHITE);
      } else {
         return EnumChatFormatting.GRAY;
      }
   }
}
