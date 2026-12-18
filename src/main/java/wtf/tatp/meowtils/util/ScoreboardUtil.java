package wtf.tatp.meowtils.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

public class ScoreboardUtil {
   public static boolean titleContains(String text) {
      return getSidebarTitle().contains(text.toLowerCase());
   }

   public static boolean lineContains(String text) {
      return getSidebarLines().stream().anyMatch((l) -> {
         return l.contains(text.toLowerCase());
      });
   }

   public static Scoreboard getScoreboard() {
      Minecraft mc = Minecraft.getMinecraft();
      return mc.theWorld != null ? mc.theWorld.getScoreboard() : null;
   }

   public static ScoreObjective getSidebar() {
      Scoreboard s = getScoreboard();
      return s != null ? s.getObjectiveInDisplaySlot(1) : null;
   }

   public static String getSidebarTitle() {
      ScoreObjective s = getSidebar();
      return s == null ? "" : ColorUtil.unformattedText(s.getDisplayName().toLowerCase());
   }

   public static List<String> getSidebarLines() {
      Scoreboard scoreboard = getScoreboard();
      ScoreObjective objective = getSidebar();
      if (scoreboard != null && objective != null) {
         List<Score> scores = new ArrayList(scoreboard.getScores());
         scores.sort(Comparator.comparingInt(Score::getScorePoints));
         List<String> lines = new ArrayList();
         Iterator var4 = scores.iterator();

         while(var4.hasNext()) {
            Score score = (Score)var4.next();
            if (score.getObjective() == objective) {
               String name = score.getPlayerName();
               ScorePlayerTeam team = scoreboard.getPlayersTeam(name);
               String line = ScorePlayerTeam.formatPlayerName(team, name);
               line = ColorUtil.unformattedText(line.toLowerCase());
               lines.add(line);
            }
         }

         return lines;
      } else {
         return Collections.emptyList();
      }
   }
}
