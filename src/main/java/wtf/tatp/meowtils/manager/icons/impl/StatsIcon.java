package wtf.tatp.meowtils.manager.icons.impl;

import com.mojang.authlib.GameProfile;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.icons.IconProvider;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.hypixel.Stats;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.stats.util.BedwarsStatsUtil;
import wtf.tatp.meowtils.stats.util.SkywarsStatsUtil;
import wtf.tatp.meowtils.util.PlayerUtil;

public class StatsIcon implements IconProvider {
   private static final String SEPARATOR;
   private static final String STARTER = " ▶ ";

   public String getPrefix(GameProfile profile, boolean tablist, boolean nametag) {
      Stats s = (Stats)Module.get(Stats.class);
      if (!s.enabled) {
         return "";
      } else if (Server.HYPIXEL.isNotActive()) {
         return "";
      } else if (profile == null) {
         return "";
      } else if (nametag && !s.nametag) {
         return "";
      } else if (tablist && !s.tablist) {
         return "";
      } else {
         String name = profile.getName();
         if (name != null && !PlayerUtil.isNicked(profile)) {
            if (profile.getId() == null) {
               return "";
            } else if (profile.getId().version() == 2) {
               return "";
            } else {
               StatsContainer stats = Stats.getCached(name);
               if (stats == null) {
                  return "";
               } else if (Bedwars.GAME.isActive()) {
                  if (stats.bedwars == null) {
                     return "";
                  } else {
                     return nametag ? BedwarsStatsUtil.getFormattedLevel(stats.bedwars.level).replace("[", "").replace("]", "") + " " : BedwarsStatsUtil.getFormattedLevel(stats.bedwars.level) + " ";
                  }
               } else if (!Skywars.GAME.isActive() && !Skywars.MINI.isActive()) {
                  return "";
               } else {
                  return stats.skywars == null ? "" : stats.skywars.level + "✯ ";
               }
            }
         } else {
            return "";
         }
      }
   }

   public String getSuffix(GameProfile profile, boolean tablist, boolean nametag) {
      Stats s = (Stats)Module.get(Stats.class);
      if (!s.enabled) {
         return "";
      } else if (Server.HYPIXEL.isNotActive()) {
         return "";
      } else if (profile == null) {
         return "";
      } else if (nametag && !s.nametag) {
         return "";
      } else if (tablist && !s.tablist) {
         return "";
      } else if (nametag && s.displayMode.equals("Compact")) {
         return "";
      } else {
         boolean lowercase = s.displayMode.equals("Lowercase");
         boolean compact = s.displayMode.equals("Compact");
         String name = profile.getName();
         if (name != null && !PlayerUtil.isNicked(profile)) {
            if (profile.getId() == null) {
               return "";
            } else if (profile.getId().version() == 2) {
               return "";
            } else {
               StatsContainer stats = Stats.getCached(name);
               if (stats == null) {
                  return "";
               } else {
                  ArrayList parts;
                  String statType;
                  if (Bedwars.GAME.isActive()) {
                     if (stats.bedwars == null) {
                        return "";
                     } else {
                        parts = new ArrayList();
                        if (s.bedwarsFinals) {
                           statType = compact ? "" : (lowercase ? "f: " : "F: ");
                           parts.add(BedwarsStatsUtil.getFinalsColor(stats.bedwars.finals) + statType + stats.bedwars.finals);
                        }

                        if (s.bedwarsFkdr) {
                           statType = compact ? "" : (lowercase ? "fkd: " : "FKD: ");
                           parts.add(BedwarsStatsUtil.getFKDRColor(stats.bedwars.fkdr) + statType + this.format(stats.bedwars.fkdr));
                        }

                        if (s.bedwarsWlr) {
                           statType = compact ? "" : (lowercase ? "wl: " : "WL: ");
                           parts.add(BedwarsStatsUtil.getWLRColor(stats.bedwars.wlr) + statType + this.format(stats.bedwars.wlr));
                        }

                        if (s.bedwarsWs) {
                           statType = compact ? "" : (lowercase ? "ws: " : "WS: ");
                           String winstreak = stats.bedwars.ws > 1 ? BedwarsStatsUtil.getWSColor(stats.bedwars.ws) + statType + stats.bedwars.ws : "";
                           if (!winstreak.isEmpty()) {
                              parts.add(winstreak);
                           }
                        }

                        if (s.bedwarsCr) {
                           statType = compact ? "" : (lowercase ? "cr: " : "CR: ");
                           parts.add(BedwarsStatsUtil.getClutchRatioColor(stats.bedwars.clutchRatio) + statType + BigDecimal.valueOf(stats.bedwars.clutchRatio).setScale(2, RoundingMode.DOWN).toPlainString().replace(",", "."));
                        }

                        return this.joinStats(parts);
                     }
                  } else if (!Skywars.GAME.isActive() && !Skywars.MINI.isActive()) {
                     return "";
                  } else if (stats.skywars == null) {
                     return "";
                  } else {
                     parts = new ArrayList();
                     if (s.skywarsKills) {
                        statType = compact ? "" : (lowercase ? "k: " : "K: ");
                        parts.add(SkywarsStatsUtil.getKillsColor(stats.skywars.kills) + statType + stats.skywars.kills);
                     }

                     if (s.skywarsWins) {
                        statType = compact ? "" : (lowercase ? "w: " : "W: ");
                        parts.add(SkywarsStatsUtil.getWinsColor(stats.skywars.wins) + statType + stats.skywars.wins);
                     }

                     if (s.skywarsKdr) {
                        statType = compact ? "" : (lowercase ? "kd: " : "KD: ");
                        parts.add(SkywarsStatsUtil.getKdrColor(stats.skywars.kdr) + statType + this.format(stats.skywars.kdr));
                     }

                     if (s.skywarsWlr) {
                        statType = compact ? "" : (lowercase ? "wl: " : "WL: ");
                        parts.add(SkywarsStatsUtil.getWlrColor(stats.skywars.wlr) + statType + this.format(stats.skywars.wlr));
                     }

                     return this.joinStats(parts);
                  }
               }
            }
         } else {
            return "";
         }
      }
   }

   private String format(double d) {
      return String.format("%.1f", d).replace(",", ".");
   }

   private String joinStats(List<String> parts) {
      return parts.isEmpty() ? "" : " ▶ " + String.join(SEPARATOR, parts);
   }

   static {
      SEPARATOR = EnumChatFormatting.DARK_GRAY + " ● ";
   }
}
