package wtf.tatp.meowtils.module.hypixel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.play.server.S47PacketPlayerListHeaderFooter;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.ReceivePacketEvent;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.api.EventPriority;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.hudeditor.HudEntry;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.DelayedTask;
import wtf.tatp.meowtils.util.HypixelUtil;
import wtf.tatp.meowtils.util.Util;

public class SessionStats extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int red = 255;
   @Config
   public int green = 255;
   @Config
   public int blue = 255;
   @Config
   public String mode = "Horizontal";
   @Config
   public float scale = 1.0F;
   @Config
   public boolean reset = false;
   @Config
   public boolean recap = true;
   @Config
   public boolean bedwars = true;
   @Config
   public boolean bedwarsSessionKills = true;
   @Config
   public boolean bedwarsSessionFinals = true;
   @Config
   public boolean bedwarsSessionExp = true;
   @Config
   public boolean bedwarsSessionFkdr = true;
   @Config
   public boolean skywars = true;
   @Config
   public boolean skywarsSessionKills = true;
   @Config
   public boolean skywarsSessionExp = true;
   @Config
   public int posX = 1;
   @Config
   public int posY = 1;
   private static final String SEPARATOR;
   private static boolean activated;
   private static int bedwarsKills;
   private static int bedwarsFinalKills;
   private static int bedwarsFinalDeaths;
   private static float bedwarsFkdr;
   private static int bedwarsExp;
   private static int bedwarsKillsTemp;
   private static int bedwarsFinalKillsTemp;
   private static int bedwarsExpTemp;
   private static int skywarsKills;
   private static int skywarsExp;
   private static int skywarsKillsTemp;
   private static int skywarsExpTemp;

   public SessionStats() {
      super("SessionStats", Module.Category.Hypixel);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Tracks your own stats for this game session.");
      ColorLink colorLink = new ColorLink("red", "green", "blue", this);
      this.addColor(new ColorValue("Color", colorLink));
      this.addSaturation(new SaturationValue(colorLink));
      this.addBrightness(new BrightnessValue(colorLink));
      this.addMode(new ModeValue("Display", Arrays.asList("Horizontal", "Vertical"), "mode", this));
      this.addButton(new ButtonValue("Reset", 5.0F, () -> {
         resetNormal();
         resetTemp();
         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage("Reset session stats!");
         }

         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("SessionStats", "Reset stats!", NotificationManager.Type.INFO, 1500L);
         }

      }));
      this.addSlider(new SliderValue("Scale", 0.5D, 1.5D, 0.05D, (String)null, "scale", this, Float.TYPE));
      this.addToggle(new ToggleValue("Reset after game", "reset", this));
      this.addToggle(new ToggleValue("Game recap message", "recap", this));
      this.addExpand(new ExpandValue("Bedwars", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "bedwars", this));
         e.addCheck(new CheckValue("Show: §7Kills", "bedwarsSessionKills", this));
         e.addCheck(new CheckValue("Show: §7Final kills", "bedwarsSessionFinals", this));
         e.addCheck(new CheckValue("Show: §7FKDR", "bedwarsSessionFkdr", this));
         e.addCheck(new CheckValue("Show: §7Earned exp", "bedwarsSessionExp", this));
      }));
      this.addExpand(new ExpandValue("Skywars", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "skywars", this));
         e.addCheck(new CheckValue("Show: §7Kills", "skywarsSessionKills", this));
         e.addCheck(new CheckValue("Show: §7Earned exp", "skywarsSessionExp", this));
      }));
   }

   @EventTarget(
      priority = EventPriority.HIGHEST
   )
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() == 0) {
         if (!Server.HYPIXEL.isNotActive() || !Server.UNIVERSAL.isNotActive()) {
            String msg = event.getComponent().getUnformattedText();
            String value;
            int parsedValue;
            if (Bedwars.GAME.isActive()) {
               if (msg.equals("You have been eliminated!")) {
                  ++bedwarsFinalDeaths;
                  bedwarsFkdr = bedwarsFinalDeaths == 0 ? (float)bedwarsFinalKills : (float)bedwarsFinalKills / (float)bedwarsFinalDeaths;
               }

               if (msg.contains("Bed Wars XP") && msg.contains("+") && !msg.contains("Quest")) {
                  try {
                     value = msg.replaceAll("[^0-9]", "");
                     if (!value.isEmpty()) {
                        parsedValue = Integer.parseInt(value);
                        bedwarsExp += parsedValue;
                        bedwarsExpTemp += parsedValue;
                     }
                  } catch (NumberFormatException var6) {
                  }
               }
            }

            if (Skywars.GAME.isActive() || Skywars.MINI.isActive()) {
               if (msg.startsWith("+") && msg.contains("SkyWars Experience") && msg.endsWith("Kill") && !msg.contains(":")) {
                  ++skywarsKills;
                  ++skywarsKillsTemp;
               }

               if (msg.contains("SkyWars Experience") && msg.contains("+") && !msg.contains("Quest")) {
                  try {
                     value = msg.replaceAll("[^0-9]", "");
                     if (!value.isEmpty()) {
                        parsedValue = Integer.parseInt(value);
                        skywarsExp += parsedValue;
                        skywarsExpTemp += parsedValue;
                     }
                  } catch (NumberFormatException var5) {
                  }
               }
            }

            if (this.recap && !activated) {
               Stream<String> var10000 = Arrays.stream(HypixelUtil.GAME_END_MESSAGES);
               if (var10000.anyMatch(msg::contains)) {
                  if (Bedwars.GAME.isActive()) {
                     new DelayedTask(() -> {
                        Meowtils.addMessage(EnumChatFormatting.LIGHT_PURPLE + "Last game: " + EnumChatFormatting.WHITE + "Kills: " + EnumChatFormatting.BLUE + bedwarsKillsTemp + SEPARATOR + "Finals: " + EnumChatFormatting.BLUE + bedwarsFinalKillsTemp + SEPARATOR + "EXP: " + EnumChatFormatting.BLUE + bedwarsExpTemp);
                        resetTemp();
                     }, 40);
                  } else if (Skywars.GAME.isActive() || Skywars.MINI.isActive()) {
                     new DelayedTask(() -> {
                        Meowtils.addMessage(EnumChatFormatting.LIGHT_PURPLE + "Last game: " + EnumChatFormatting.WHITE + "Kills: " + EnumChatFormatting.BLUE + skywarsKillsTemp + SEPARATOR + "EXP: " + EnumChatFormatting.BLUE + skywarsExpTemp);
                        resetTemp();
                     }, 40);
                  }

                  activated = true;
               }
            }

         }
      }
   }

   @EventTarget
   public void onReceivePacket(ReceivePacketEvent event) {
      if (event.getPacket() instanceof S47PacketPlayerListHeaderFooter) {
         if (!Server.HYPIXEL.isNotActive() || !Server.UNIVERSAL.isNotActive()) {
            if (!Bedwars.GAME.isNotActive()) {
               S47PacketPlayerListHeaderFooter packet = (S47PacketPlayerListHeaderFooter)event.getPacket();
               if (packet.getFooter() != null) {
                  String footer = packet.getFooter().getUnformattedText();
                  if (footer != null && !footer.isEmpty()) {
                     int killsIndex = footer.indexOf("Kills: ");
                     int finalKillsIndex = footer.indexOf("Final Kills: ");
                     if (killsIndex != -1 && finalKillsIndex != -1) {
                        int parsedKills = Util.parseIntFromString(footer, killsIndex + 7);
                        int parsedFinalKills = Util.parseIntFromString(footer, finalKillsIndex + 13);
                        bedwarsKills = parsedKills;
                        bedwarsKillsTemp = parsedKills;
                        bedwarsFinalKills = parsedFinalKills;
                        bedwarsFinalKillsTemp = parsedFinalKills;
                     }
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (this.mc.currentScreen == null || GuiUtil.inEditor()) {
            if (!Server.HYPIXEL.isNotActive() || !Server.UNIVERSAL.isNotActive() || GuiUtil.inEditor()) {
               int x = this.posX;
               int y = this.posY;
               int color = ColorUtil.rgb(this.red, this.green, this.blue);
               List<String> counterStrings = new ArrayList();
               EnumChatFormatting killsColor;
               EnumChatFormatting expColor;
               String text;
                if (this.bedwars && Bedwars.ALL.isActive() || GuiUtil.inEditor()) {
                  EnumChatFormatting fkdrColor;
                  if (this.reset) {
                     killsColor = bedwarsKills < 5 ? EnumChatFormatting.GREEN : (bedwarsKills < 10 ? EnumChatFormatting.YELLOW : (bedwarsKills < 15 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     expColor = bedwarsFinalKills < 4 ? EnumChatFormatting.GREEN : (bedwarsFinalKills < 6 ? EnumChatFormatting.YELLOW : (bedwarsFinalKills < 8 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     fkdrColor = bedwarsFkdr < 2.0F ? EnumChatFormatting.GREEN : (bedwarsFinalKills < 5 ? EnumChatFormatting.YELLOW : (bedwarsFinalKills < 8 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     expColor = bedwarsExp < 300 ? EnumChatFormatting.GREEN : (bedwarsExp < 500 ? EnumChatFormatting.YELLOW : (bedwarsExp < 750 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                  } else {
                     killsColor = bedwarsKills < 50 ? EnumChatFormatting.GREEN : (bedwarsKills < 100 ? EnumChatFormatting.YELLOW : (bedwarsKills < 200 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     expColor = bedwarsFinalKills < 30 ? EnumChatFormatting.GREEN : (bedwarsFinalKills < 60 ? EnumChatFormatting.YELLOW : (bedwarsFinalKills < 100 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     fkdrColor = bedwarsFinalKills < 20 ? EnumChatFormatting.GREEN : (bedwarsFinalKills < 40 ? EnumChatFormatting.YELLOW : (bedwarsFinalKills < 60 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     expColor = bedwarsExp < 2000 ? EnumChatFormatting.GREEN : (bedwarsExp < 4000 ? EnumChatFormatting.YELLOW : (bedwarsExp < 6000 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                  }

                  if (this.mode.equals("Vertical")) {
                     if (this.bedwarsSessionKills) {
                        counterStrings.add("Kills: " + killsColor + bedwarsKills);
                     }

                     if (this.bedwarsSessionFinals) {
                        counterStrings.add("Finals: " + expColor + bedwarsFinalKills);
                     }

                     if (this.bedwarsSessionFkdr) {
                        counterStrings.add("FKDR: " + fkdrColor + String.format("%.1f", bedwarsFkdr).replace(",", "."));
                     }

                     if (this.bedwarsSessionFinals) {
                        counterStrings.add("EXP: " + expColor + bedwarsExp);
                     }

                     for(Iterator var10 = counterStrings.iterator(); var10.hasNext(); y += Meowtils.offsetString(this.scale)) {
                        text = (String)var10.next();
                        Meowtils.drawString(text, x, y, this.scale, color);
                     }
                  } else {
                     if (this.bedwarsSessionKills) {
                        counterStrings.add("Kills: " + killsColor + bedwarsKills);
                     }

                     if (this.bedwarsSessionFinals) {
                        counterStrings.add("Finals: " + expColor + bedwarsFinalKills);
                     }

                     if (this.bedwarsSessionFkdr) {
                        counterStrings.add("FKDR: " + fkdrColor + String.format("%.1f", bedwarsFkdr).replace(",", "."));
                     }

                     if (this.bedwarsSessionExp) {
                        counterStrings.add("EXP: " + expColor + bedwarsExp);
                     }

                     text = String.join(SEPARATOR, counterStrings);
                     Meowtils.drawString(text, x, y, this.scale, color);
                  }
               }

               if (this.skywars && Skywars.ALL.isActive() && !GuiUtil.inEditor()) {
                  if (this.reset) {
                     killsColor = skywarsKills < 2 ? EnumChatFormatting.GREEN : (skywarsKills < 5 ? EnumChatFormatting.YELLOW : (skywarsKills < 10 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     expColor = skywarsExp < 3 ? EnumChatFormatting.GREEN : (skywarsExp < 7 ? EnumChatFormatting.YELLOW : (skywarsExp < 15 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                  } else {
                     killsColor = skywarsKills < 20 ? EnumChatFormatting.GREEN : (skywarsKills < 50 ? EnumChatFormatting.YELLOW : (skywarsKills < 100 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                     expColor = skywarsExp < 50 ? EnumChatFormatting.GREEN : (skywarsExp < 100 ? EnumChatFormatting.YELLOW : (skywarsExp < 200 ? EnumChatFormatting.RED : EnumChatFormatting.LIGHT_PURPLE));
                  }

                  if (this.mode.equals("Vertical")) {
                     if (this.skywarsSessionKills) {
                        counterStrings.add("Kills: " + killsColor + skywarsKills);
                     }

                     if (this.skywarsSessionExp) {
                        counterStrings.add("EXP: " + expColor + skywarsExp);
                     }

                     for(Iterator var12 = counterStrings.iterator(); var12.hasNext(); y += Meowtils.offsetString(this.scale)) {
                        text = (String)var12.next();
                        Meowtils.drawString(text, x, y, this.scale, color);
                     }
                  } else {
                     String killString = this.skywarsSessionKills ? "Kills: " + killsColor + skywarsKills + (this.skywarsSessionExp ? SEPARATOR : "") + EnumChatFormatting.RESET : "";
                     text = this.skywarsSessionExp ? "EXP: " + expColor + skywarsExp + EnumChatFormatting.RESET : "";
                     text = killString + text;
                     Meowtils.drawString(text, x, y, this.scale, color);
                  }
               }

            }
         }
      }
   }

   private static void resetNormal() {
      bedwarsKills = 0;
      bedwarsFinalKills = 0;
      bedwarsExp = 0;
      skywarsKills = 0;
      skywarsExp = 0;
      bedwarsFinalDeaths = 0;
      bedwarsFkdr = 0.0F;
   }

   private static void resetTemp() {
      bedwarsKillsTemp = 0;
      bedwarsFinalKillsTemp = 0;
      bedwarsExpTemp = 0;
      skywarsKillsTemp = 0;
      skywarsExpTemp = 0;
   }

   public List<HudEntry> hudEditor() {
      return Collections.singletonList(new HudEntry((String)null, this, "posX", "posY", () -> {
         return GuiUtil.getHudBounds("Kills: 0 Finals: 0 FKDR: 0 EXP: 9999", 1, this.scale);
      }));
   }

   public void onReset() {
      if (this.reset) {
         resetNormal();
      }

      resetTemp();
      activated = false;
   }

   static {
      SEPARATOR = EnumChatFormatting.GRAY + " | " + EnumChatFormatting.RESET;
      activated = false;
      bedwarsKills = 0;
      bedwarsFinalKills = 0;
      bedwarsFinalDeaths = 0;
      bedwarsFkdr = 0.0F;
      bedwarsExp = 0;
      bedwarsKillsTemp = 0;
      bedwarsFinalKillsTemp = 0;
      bedwarsExpTemp = 0;
      skywarsKills = 0;
      skywarsExp = 0;
      skywarsKillsTemp = 0;
      skywarsExpTemp = 0;
   }
}
