package wtf.tatp.meowtils.module.antisnipe;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.EntityJoinWorldEvent;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.GuiUtil;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.hudeditor.HudEntry;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.module.hypixel.PartyNotifier;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.DelayedTask;
import wtf.tatp.meowtils.util.Util;

public class PartyDetector extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int posX = 0;
   @Config
   public int posY = 0;
   @Config
   public float scale = 1.0F;
   @Config
   public boolean sound = true;
   @Config
   public boolean twos = true;
   @Config
   public boolean threes = true;
   @Config
   public boolean foursNormal = true;
   @Config
   public boolean foursTwo = true;
   @Config
   public boolean alertMissed = true;
   @Config
   public boolean showHud = false;
   private static int playerCounter = 0;
   private static long lastJoinTime = 0L;
   private static boolean countingPlayers = false;
   private static int missedCounter = 0;
   private static boolean alertedMissed = false;
   private static int tickCounter = 0;
   private static boolean gameStarted = false;
   private static int missedPartyCount = 0;

   public PartyDetector() {
      super("PartyDetector", Module.Category.Antisnipe);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Detects when a party joins your lobby.");
      this.addSlider(new SliderValue("Scale", 0.5D, 1.5D, 0.05D, (String)null, "scale", this, Float.TYPE));
      this.addToggle(new ToggleValue("Ping sound", "sound", this));
      this.addToggle(new ToggleValue("Alert missed", "alertMissed", this));
      this.addToggle(new ToggleValue("Show HUD", "showHud", this));
      this.addCheck(new CheckValue("Bedwars 2s", "twos", this));
      this.addCheck(new CheckValue("Bedwars 3s", "threes", this));
      this.addCheck(new CheckValue("Bedwars 4s", "foursNormal", this));
      this.addCheck(new CheckValue("Bedwars 4v4", "foursTwo", this));
   }

   @EventTarget
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.getEntity() instanceof EntityPlayer) {
         if (event.getEntity() != this.mc.thePlayer) {
            if (!Bedwars.PRE_GAME.isNotActive()) {
               if (this.getBedwarsMode() != 0) {
                  long currentTime = System.currentTimeMillis();
                  if (!countingPlayers) {
                     lastJoinTime = currentTime;
                  }

                  if (currentTime - lastJoinTime <= 1000L) {
                     ++playerCounter;
                     countingPlayers = true;
                  } else {
                     countingPlayers = false;
                     lastJoinTime = 0L;
                     playerCounter = 0;
                  }

                  if (playerCounter != 0 && playerCounter >= this.getBedwarsMode()) {
                     new DelayedTask(() -> {
                        if (this.alertMissed && !gameStarted) {
                           Meowtils.addMessage(EnumChatFormatting.RED + "Warning: " + EnumChatFormatting.YELLOW + this.getBedwarsMode() + EnumChatFormatting.WHITE + " players joined! " + EnumChatFormatting.DARK_GRAY + "(" + EnumChatFormatting.BLUE + "Party" + EnumChatFormatting.DARK_GRAY + ")");
                           if (this.sound) {
                              Util.playSound(Util.Sound.PING_DEEP, 100);
                           }

                           PartyNotifier.partyDetector(this.getBedwarsMode());
                           ++missedPartyCount;
                        }

                     }, 1);
                     playerCounter = 0;
                     lastJoinTime = 0L;
                     countingPlayers = false;
                  }

               }
            }
         }
      }
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (!Bedwars.PRE_GAME.isNotActive()) {
            if (this.getBedwarsMode() != 0) {
               if (this.alertMissed) {
                  if (!alertedMissed) {
                     ++tickCounter;
                     if (tickCounter >= 10) {
                        Iterator var2 = this.mc.theWorld.playerEntities.iterator();

                        while(var2.hasNext()) {
                           EntityPlayer player = (EntityPlayer)var2.next();
                           if (player != null && player != this.mc.thePlayer && player.getUniqueID().version() == 2) {
                              ++missedCounter;
                           }
                        }

                        if (missedCounter != 0) {
                           if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
                              missedPartyCount = missedCounter / this.getBedwarsMode();
                              if (missedPartyCount != 0) {
                                 String partySuffix = missedPartyCount <= 1 ? EnumChatFormatting.WHITE + " party." : EnumChatFormatting.WHITE + " parties.";
                                 String partyCount = EnumChatFormatting.BLUE + String.valueOf(missedPartyCount) + partySuffix;
                                 Meowtils.addMessage("Missed " + EnumChatFormatting.YELLOW + missedCounter + EnumChatFormatting.WHITE + " players, possibly: " + partyCount);
                              } else {
                                 Meowtils.addMessage("Missed " + EnumChatFormatting.YELLOW + missedCounter + EnumChatFormatting.WHITE + " players.");
                              }
                           }

                           if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
                              NotificationManager.show("PartyDetector", "Missed players: " + EnumChatFormatting.YELLOW + missedCounter, NotificationManager.Type.INFO, 1500L);
                           }
                        }

                        alertedMissed = true;
                     }
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() == 0) {
         String msg = event.getComponent().getUnformattedText();
         if (msg.contains("The game starts in 1 second!")) {
            gameStarted = true;
         }

      }
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (this.mc.currentScreen == null || GuiUtil.inEditor()) {
            if (!Bedwars.PRE_GAME.isNotActive() || GuiUtil.inEditor()) {
               if (this.getBedwarsMode() != 0 || GuiUtil.inEditor()) {
                  if (this.showHud) {
                     if (missedCounter >= 1 || GuiUtil.inEditor()) {
                        String[] hudCounters = new String[]{EnumChatFormatting.YELLOW + "Missed players: " + EnumChatFormatting.WHITE + missedCounter, EnumChatFormatting.BLUE + "Missed parties: " + EnumChatFormatting.WHITE + missedPartyCount};
                        int y = this.posY;
                        String[] var4 = hudCounters;
                        int var5 = hudCounters.length;

                        for(int var6 = 0; var6 < var5; ++var6) {
                           String string = var4[var6];
                           Meowtils.drawString(string, this.posX, y, this.scale, -1);
                           y += Meowtils.offsetString(this.scale);
                        }
                     }

                  }
               }
            }
         }
      }
   }

   private int getBedwarsMode() {
      if (Bedwars.FOUR_FOUR.isActive() && this.foursTwo) {
         return 4;
      } else if (Bedwars.FOURS.isActive() && this.foursNormal) {
         return 4;
      } else if (Bedwars.THREES.isActive() && this.threes) {
         return 3;
      } else {
         return Bedwars.DOUBLES.isActive() && this.twos ? 2 : 0;
      }
   }

   public List<HudEntry> hudEditor() {
      return Collections.singletonList(new HudEntry("PartyDetector", this, "posX", "posY", () -> {
         return GuiUtil.getHudBounds("Missed players: 20", 2, this.scale);
      }));
   }

   public void onReset() {
      playerCounter = 0;
      lastJoinTime = 0L;
      countingPlayers = false;
      alertedMissed = false;
      missedCounter = 0;
      tickCounter = 0;
      gameStarted = false;
      missedPartyCount = 0;
   }
}
