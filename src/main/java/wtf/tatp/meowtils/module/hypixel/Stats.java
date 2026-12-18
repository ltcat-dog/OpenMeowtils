package wtf.tatp.meowtils.module.hypixel;

import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.WorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.lists.UrchinManager;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.stats.StatsCache;
import wtf.tatp.meowtils.stats.StatsContainer;
import wtf.tatp.meowtils.stats.StatsManager;
import wtf.tatp.meowtils.stats.StatsSource;
import wtf.tatp.meowtils.stats.api.abyss.AbyssPlayer;
import wtf.tatp.meowtils.stats.api.hypixel.HypixelPlayer;
import wtf.tatp.meowtils.stats.api.hypixel.HypixelRecent;
import wtf.tatp.meowtils.stats.api.hypixel.HypixelStatus;
import wtf.tatp.meowtils.stats.api.urchin.UrchinTags;
import wtf.tatp.meowtils.stats.util.ChatStats;
import wtf.tatp.meowtils.util.DelayedTask;
import wtf.tatp.meowtils.util.NameUtil;
import wtf.tatp.meowtils.util.PlayerUtil;

public class Stats extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public String api = "Abyss";
   @Config
   public String apiKey = "";
   @Config
   public int cache = 60;
   @Config
   public int cooldown = 100;
   @Config
   public String displayMode = "Compact";
   @Config
   public boolean tablist = true;
   @Config
   public boolean nametag = true;
   @Config
   public boolean chat = true;
   @Config
   public boolean autoCheck = false;
   @Config
   public boolean useTeamColor = false;
   @Config
   public boolean urchinApi = false;
   @Config
   public boolean urchinIgnoreSelf = true;
   @Config
   public boolean urchinIcon = true;
   @Config
   public boolean urchinChat = true;
   @Config
   public String urchinApiKey = "";
   @Config
   public boolean bedwars = true;
   @Config
   public boolean bedwarsLevel = true;
   @Config
   public boolean bedwarsKills = false;
   @Config
   public boolean bedwarsFinals = false;
   @Config
   public boolean bedwarsFkdr = true;
   @Config
   public boolean bedwarsWlr = true;
   @Config
   public boolean bedwarsWs = true;
   @Config
   public boolean bedwarsCr = false;
   @Config
   public boolean skywars = true;
   @Config
   public boolean skywarsLevel = true;
   @Config
   public boolean skywarsKills = false;
   @Config
   public boolean skywarsWins = false;
   @Config
   public boolean skywarsKdr = true;
   @Config
   public boolean skywarsWlr = true;
   private static final Pattern PLAYER_PATTERN = Pattern.compile("(?:\\[[^]]+]\\s+|§7)([A-Za-z0-9_]{1,16})");
   private static final StatsSource HYPIXEL_PLAYER = new HypixelPlayer();
   private static final StatsSource HYPIXEL_RECENT = new HypixelRecent();
   private static final StatsSource HYPIXEL_STATUS = new HypixelStatus();
   private static final StatsSource URCHIN_PLAYER = new UrchinTags();
   private static final StatsSource ABYSS = new AbyssPlayer();
   private static final int MAX_PREFETCH = 4;
   private static final int MAX_PREFETCH_PROFILES = 16;
   private static int currentPrefetchPosition = 0;

   public Stats() {
      super("Stats", Module.Category.Hypixel);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Displays certain stats of players.");
      this.addNote(new NoteValue("Modes may require API key.", NoteValue.Type.INFO));
      this.addMode(new ModeValue("API", Arrays.asList("Hypixel", "Abyss"), "api", this));
      this.addButton(new ButtonValue("Clear cache", 5.0F, () -> {
         StatsCache.clearCache();
         UrchinManager.clear();
         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage("Cleared stats cache.");
         }

         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("Stats", "Cleared cache.", NotificationManager.Type.INFO, 1500L);
         }

      }));
      this.addSlider(new SliderValue("Cache duration", 5.0D, 60.0D, 5.0D, "min", "cache", this, Integer.TYPE));
      this.addSlider(new SliderValue("Fetch cooldown", 0.0D, 2000.0D, 50.0D, "ms", "cooldown", this, Integer.TYPE));
      this.addMode(new ModeValue("Display mode", Arrays.asList("Full", "Compact", "Lowercase"), "displayMode", this));
      this.addExpand(new ExpandValue("Display", (e) -> {
         e.addToggle(new ToggleValue("Tablist", "tablist", this));
         e.addToggle(new ToggleValue("Nametags", "nametag", this));
         e.addToggle(new ToggleValue("Chat", "chat", this));
      }));
      this.addExpand(new ExpandValue("Chat options", (e) -> {
         e.addToggle(new ToggleValue("Auto-check certain players", "autoCheck", this));
         e.addToggle(new ToggleValue("Use team colors", "useTeamColor", this));
      }));
      this.addExpand(new ExpandValue("Urchin", (e) -> {
         e.addToggle(new ToggleValue("Check Urchin API", "urchinApi", this));
         e.addToggle(new ToggleValue("Ignore self", "urchinIgnoreSelf", this));
         e.addCheck(new CheckValue("Show name icons", "urchinIcon", this));
         e.addCheck(new CheckValue("Show in chat", "urchinChat", this));
      }));
      this.addExpand(new ExpandValue("Bedwars", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "bedwars", this));
         e.addCheck(new CheckValue("Level", "bedwarsLevel", this));
         e.addCheck(new CheckValue("Final kills", "bedwarsFinals", this));
         e.addCheck(new CheckValue("FKDR", "bedwarsFkdr", this));
         e.addCheck(new CheckValue("WLR", "bedwarsWlr", this));
         e.addCheck(new CheckValue("Winstreak", "bedwarsWs", this));
         e.addCheck(new CheckValue("Clutch ratio", "bedwarsCr", this));
      }));
      this.addExpand(new ExpandValue("Skywars", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "skywars", this));
         e.addCheck(new CheckValue("Level", "skywarsLevel", this));
         e.addCheck(new CheckValue("Kills", "skywarsKills", this));
         e.addCheck(new CheckValue("Wins", "skywarsWins", this));
         e.addCheck(new CheckValue("KDR", "skywarsKdr", this));
         e.addCheck(new CheckValue("WLR", "skywarsWlr", this));
      }));
   }

   public static StatsSource getStatsSource() {
      String mode = ((Stats)Module.get(Stats.class)).api;
      byte var2 = -1;
      switch(mode.hashCode()) {
      case -1248403467:
         if (mode.equals("Hypixel")) {
            var2 = 0;
         }
         break;
      case 63068344:
         if (mode.equals("Abyss")) {
            var2 = 1;
         }
      }

      switch(var2) {
      case 0:
         return HYPIXEL_PLAYER;
      case 1:
         return ABYSS;
      default:
         return null;
      }
   }

   public static void getStats(String name, StatsManager.Callback callback) {
      StatsSource source = getStatsSource();
      if (source == null) {
         if (callback != null) {
            Meowtils.addMessage(EnumChatFormatting.RED + "No valid stats source set!");
         }

      } else {
         StatsManager.request(name, source, callback);
      }
   }

   public static void getRecent(String uuid, StatsManager.Callback callback) {
      StatsManager.request(uuid, HYPIXEL_RECENT, callback);
   }

   public static void getStatus(String uuid, StatsManager.Callback callback) {
      StatsManager.request(uuid, HYPIXEL_STATUS, callback);
   }

   public static StatsContainer getCached(String name) {
      if (name != null && !name.isEmpty()) {
         StatsSource source = getStatsSource();
         return source == null ? null : StatsCache.getValid(source.getId() + ":" + name.toLowerCase());
      } else {
         return null;
      }
   }

   public static void checkUrchin(String name, boolean manualCheck) {
      Minecraft mc = Minecraft.getMinecraft();
      Stats s = (Stats)Module.get(Stats.class);
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (s.urchinApi && name != null && !name.isEmpty() && !isNicked(name)) {
            if (!name.equals(mc.thePlayer.getName()) || !s.urchinIgnoreSelf || manualCheck) {
               StatsContainer cached = getCachedUrchin(name);
               String msg = "This player is not in the " + EnumChatFormatting.DARK_PURPLE + "Urchin" + EnumChatFormatting.WHITE + " blacklist.";
               if (cached != null) {
                  if (cached.urchinTags != null && !cached.urchinTags.isEmpty()) {
                     sendUrchinAlert(name, cached, manualCheck);
                  } else {
                     if (manualCheck) {
                        Meowtils.addMessage(msg);
                     }

                  }
               } else {
                  requestUrchin(name, (stats) -> {
                     if (stats != null) {
                        if (stats.urchinTags != null && !stats.urchinTags.isEmpty()) {
                           sendUrchinAlert(name, stats, manualCheck);
                        } else {
                           if (manualCheck) {
                              Meowtils.addMessage(msg);
                           }

                        }
                     }
                  });
               }
            }
         }
      }
   }

   public static void requestUrchin(String name, StatsManager.Callback callback) {
      StatsManager.request(name, URCHIN_PLAYER, callback);
   }

   public static StatsContainer getCachedUrchin(String name) {
      if (name != null && !name.isEmpty()) {
         String key = URCHIN_PLAYER.getId() + ":" + name.toLowerCase();
         StatsContainer cached = StatsCache.getValid(key);
         if (cached != null && !UrchinTags.hasStaleTags(cached.urchinTags)) {
            return cached;
         } else {
            UrchinManager.Entry saved = UrchinManager.get(name);
            if (saved != null && saved.tags != null && !saved.tags.isEmpty()) {
               if (UrchinTags.hasStaleTags(saved.tags)) {
                  return null;
               } else {
                  StatsContainer container = new StatsContainer();
                  container.updateUrchinTags(saved.tags);
                  return container;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static void sendUrchinAlert(String name, StatsContainer stats, boolean isManual) {
      String tagNames = (String)stats.urchinTags.stream().map((tag) -> {
         return UrchinTags.formatTag(tag.type);
      }).collect(Collectors.joining(", "));
      String reasons = (String)stats.urchinTags.stream().map((tag) -> {
         return tag.reason != null && !tag.reason.isEmpty() ? tag.reason : "Unknown";
      }).collect(Collectors.joining(", "));
      if (name != null && !name.isEmpty()) {
         Meowtils.addMessage(NameUtil.getTabDisplayName(name) + EnumChatFormatting.GRAY + " is tagged on " + EnumChatFormatting.DARK_PURPLE + "Urchin" + EnumChatFormatting.GRAY + " as " + EnumChatFormatting.RED + tagNames);
         Meowtils.addMessage(EnumChatFormatting.GRAY + "Reason: " + EnumChatFormatting.RED + reasons);
         if (!isManual) {
            PartyNotifier.urchin(name, tagNames);
         }

      } else {
         Meowtils.addMessage(EnumChatFormatting.RED + "Unable to get Urchin information.");
      }
   }

   private static boolean isNicked(String name) {
      return PlayerUtil.isNicked(PlayerUtil.getProfile(name));
   }

   @EventTarget
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() == 0) {
         if (this.mc.thePlayer != null) {
            if (!Server.HYPIXEL.isNotActive()) {
               String msg = event.getComponent().getUnformattedText();
               String[] players;
               String[] var4;
               int var5;
               int var6;
               String player;
               if (Bedwars.GAME.isActive() && msg.startsWith("ONLINE: ")) {
                  String name;
                  try {
                     players = msg.substring(8).split(", ");
                     var4 = players;
                     var5 = players.length;

                     for(var6 = 0; var6 < var5; ++var6) {
                        player = var4[var6];
                        if (this.chat) {
                           ChatStats.showBedwarsStats(player, false, true);
                        }

                        checkUrchin(player, false);
                     }
                  } catch (Exception var12) {
                     Meowtils.error("Unable to parse who message: " + var12);
                  }
               }

               if ((Skywars.GAME.isActive() || Skywars.MINI.isActive()) && msg.startsWith("Team #")) {
                  String name;
                  try {
                     players = msg.substring(msg.indexOf(": ") + 2).split(", ");
                     var4 = players;
                     var5 = players.length;

                     for(var6 = 0; var6 < var5; ++var6) {
                        player = var4[var6];
                        if (this.chat) {
                           ChatStats.showSkywarsStats(player, false, true);
                        }

                        checkUrchin(player, false);
                     }
                  } catch (Exception var11) {
                     Meowtils.error("Unable to parse who message: " + var11);
                  }
               }

               if (this.autoCheck) {
                  if (msg.contains("Guild >>") || msg.contains("Party >>")) {
                     return;
                  }

                  Matcher playerMatcher = PLAYER_PATTERN.matcher(msg);
                  Matcher playerMatcherFirst = PLAYER_PATTERN.matcher(msg);
                  boolean isPartyFormat = (msg.contains("Party Members") || msg.contains("Party Leader") || msg.contains("Party Moderators")) && !msg.contains("summoned");

                  String name;
                  try {
                     if (Bedwars.ALL.isActive() && isPartyFormat) {
                        while(playerMatcher.find()) {
                           final String playerName = playerMatcher.group(1);
                           new DelayedTask(() -> {
                              ChatStats.showBedwarsStats(playerName, false, false);
                           }, 10);
                        }
                     } else if (Skywars.ALL.isActive() && isPartyFormat) {
                        while(playerMatcher.find()) {
                           final String playerName = playerMatcher.group(1);
                           new DelayedTask(() -> {
                              ChatStats.showSkywarsStats(playerName, false, false);
                           }, 10);
                        }
                     }
                  } catch (Exception var10) {
                     var10.printStackTrace();
                  }

                  if (msg.contains(this.mc.thePlayer.getName()) && !msg.contains("*") && msg.contains(":")) {
                     try {
                        while(playerMatcherFirst.find()) {
                           name = playerMatcherFirst.group(1);
                           if (!name.equalsIgnoreCase(this.mc.thePlayer.getName())) {
                              if (isNicked(name)) {
                                 Meowtils.addMessage(EnumChatFormatting.GOLD + name + EnumChatFormatting.GRAY + " mentioned your name but is nicked!");
                              } else if (Bedwars.ALL.isActive()) {
                                 ChatStats.showBedwarsStats(name, false, false);
                              } else if (Skywars.ALL.isActive()) {
                                 ChatStats.showSkywarsStats(name, false, false);
                              }
                           }
                        }
                     } catch (Exception var9) {
                        var9.printStackTrace();
                     }
                  }

                  if (Bedwars.PRE_GAME.isActive()) {
                     try {
                        while(playerMatcherFirst.find()) {
                           name = playerMatcherFirst.group(1);
                           if (!name.equalsIgnoreCase(this.mc.thePlayer.getName())) {
                              if (isNicked(name)) {
                                 Meowtils.addMessage(EnumChatFormatting.GOLD + name + EnumChatFormatting.GRAY + " talked in pre-game but is nicked!");
                              } else {
                                 ChatStats.showBedwarsStats(name, false, true);
                              }
                           }
                        }
                     } catch (Exception var8) {
                        var8.printStackTrace();
                     }
                  }
               }

            }
         }
      }
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.PRE) {
         boolean fetchStats = !Server.HYPIXEL.isNotActive() && (Bedwars.GAME.isActive() || Skywars.GAME.isActive() || Skywars.MINI.isActive());
         if (fetchStats || this.urchinApi) {
            NetHandlerPlayClient netHandler = this.mc.getNetHandler();
            if (netHandler != null) {
               Collection<NetworkPlayerInfo> players = netHandler.getPlayerInfoMap();
               int size = players.size();
               if (size == 0) {
                  currentPrefetchPosition = 0;
               } else {
                  if (currentPrefetchPosition >= size) {
                     currentPrefetchPosition = 0;
                  }

                  String thePlayer = this.urchinIgnoreSelf ? this.mc.thePlayer.getName() : null;
                  int index = 0;
                  int checked = 0;
                  int started = 0;
                  Iterator var10 = players.iterator();

                  while(var10.hasNext()) {
                     NetworkPlayerInfo info = (NetworkPlayerInfo)var10.next();
                     if (index++ >= currentPrefetchPosition) {
                        if (checked >= 16 || started >= 4) {
                           break;
                        }

                        ++checked;
                        if (info != null) {
                           GameProfile profile = info.getGameProfile();
                           if (profile != null) {
                              String name = profile.getName();
                              if (name != null && !name.isEmpty()) {
                                 UUID id = profile.getId();
                                 if (id != null && id.version() != 2 && !PlayerUtil.isNicked(profile)) {
                                    if (fetchStats && getCached(name) == null) {
                                       getStats(name, (StatsManager.Callback)null);
                                       ++started;
                                    }

                                    if (this.urchinApi && !name.equals(thePlayer) && getCachedUrchin(name) == null) {
                                       requestUrchin(name, (StatsManager.Callback)null);
                                       ++started;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  currentPrefetchPosition += checked;
                  if (currentPrefetchPosition >= size) {
                     currentPrefetchPosition = 0;
                  }

               }
            }
         }
      }
   }

   @EventTarget
   public void onWorldUnload(WorldEvent event) {
      if (event.getType() == WorldEvent.Type.UNLOAD) {
         currentPrefetchPosition = 0;
      }

   }
}
