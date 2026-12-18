package wtf.tatp.meowtils.module.bedwars;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Duels;
import wtf.tatp.meowtils.module.hypixel.PartyNotifier;
import wtf.tatp.meowtils.util.NameUtil;
import wtf.tatp.meowtils.util.TeamUtil;
import wtf.tatp.meowtils.util.Util;

public class ConsumeAlerts extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int distance = 0;
   @Config
   public boolean sound = true;
   @Config
   public boolean showDistance = true;
   @Config
   public boolean goldenApple = true;
   @Config
   public boolean milk = true;
   @Config
   public boolean speed = true;
   @Config
   public boolean jump = true;
   @Config
   public boolean invis = true;
   @Config
   public String alertType = "Chat";
   private static final Map<UUID, Long> LAST_ALERT_TIME = new HashMap();
   private static final Map<UUID, ConsumeAlerts.TrackedUse> USING_ITEM = new HashMap();
   private static final long ALERT_COOLDOWN = 1600L;

   public ConsumeAlerts() {
      super("ConsumeAlerts", Module.Category.Bedwars);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Alerts you when players consume a specific item.");
      this.addMode(new ModeValue("Alert", Arrays.asList("Chat", "Notification", "All"), "alertType", this));
      this.addSlider(new SliderValue("Max distance", 0.0D, 250.0D, 5.0D, "m", "distance", this, Integer.TYPE));
      this.addToggle(new ToggleValue("Ping sound", "sound", this));
      this.addToggle(new ToggleValue("Show distance", "showDistance", this));
      this.addCheck(new CheckValue("§6Golden Apple ", "goldenApple", this));
      this.addCheck(new CheckValue("Milk", "milk", this));
      this.addCheck(new CheckValue("§eSpeed Potion", "speed", this));
      this.addCheck(new CheckValue("§aJump Potion", "jump", this));
      this.addCheck(new CheckValue("§bInvis Potion", "invis", this));
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (event.getPhase() == ClientTickEvent.Phase.POST && this.mc.theWorld != null && this.mc.thePlayer != null) {
         if (!Bedwars.GAME.isNotActive() || !Duels.BEDWARS.isNotActive()) {
            Iterator var2 = this.mc.theWorld.playerEntities.iterator();

            while(true) {
               UUID uuid;
               ItemStack heldItem;
               ConsumeAlerts.TrackedUse previous;
               do {
                  while(true) {
                     EntityPlayer player;
                     float distanceToPlayer;
                     do {
                        do {
                           do {
                              do {
                                 do {
                                    if (!var2.hasNext()) {
                                       return;
                                    }

                                    player = (EntityPlayer)var2.next();
                                 } while(player == this.mc.thePlayer);
                              } while(TeamUtil.isTeam(player));
                           } while(TeamUtil.ignoreFriends(player.getUniqueID().toString()));
                        } while(TeamUtil.ignoreFriends(player.getName()));

                        distanceToPlayer = player.getDistanceToEntity(this.mc.thePlayer);
                     } while(this.distance > 0 && distanceToPlayer > (float)this.distance);

                     uuid = player.getUniqueID();
                     heldItem = player.getHeldItem();
                     boolean isUsing = player.isUsingItem();
                     previous = (ConsumeAlerts.TrackedUse)USING_ITEM.get(uuid);
                     if (isUsing && heldItem != null && isTrackedItem(heldItem.getItem())) {
                        break;
                     }

                     if (previous != null) {
                        USING_ITEM.remove(uuid);
                        if (heldItem == null || !ItemStack.areItemStacksEqual(heldItem, previous.item)) {
                           this.alert(player, previous.item);
                        }
                     }
                  }
               } while(previous != null && ItemStack.areItemStacksEqual(heldItem, previous.item));

               USING_ITEM.put(uuid, new ConsumeAlerts.TrackedUse(heldItem.copy(), System.currentTimeMillis()));
            }
         }
      }
   }

   private static boolean isTrackedItem(Item item) {
      return item == Items.golden_apple || item == Items.potionitem || item == Items.milk_bucket;
   }

   private void alert(EntityPlayer player, ItemStack item) {
      UUID uuid = player.getUniqueID();
      long now = System.currentTimeMillis();
      Long lastAlert = (Long)LAST_ALERT_TIME.getOrDefault(uuid, 0L);
      if (now - lastAlert >= 1600L) {
         LAST_ALERT_TIME.put(uuid, now);
         String name = player.getName();
         int distanceToEntity = (int)player.getDistanceToEntity(this.mc.thePlayer);
         String distance = this.showDistance ? EnumChatFormatting.GRAY + " (" + EnumChatFormatting.AQUA + distanceToEntity + "m" + EnumChatFormatting.GRAY + ")" : "";
         Item heldItem = item.getItem();
         if (heldItem == Items.golden_apple && this.goldenApple) {
            this.send(name, "Golden Apple", distance);
         } else if (heldItem == Items.milk_bucket && this.milk) {
            this.send(name, "Milk", distance);
         } else if (heldItem == Items.potionitem) {
            String potion = item.getDisplayName().toLowerCase();
            if (potion.contains("speed") && this.speed) {
               this.send(name, "Speed Potion", distance);
            } else if (potion.contains("jump") && this.jump) {
               this.send(name, "Jump Potion", distance);
            } else if (potion.contains("invis") && this.invis) {
               this.send(name, "Invis Potion", distance);
            }
         }

      }
   }

   private void send(String name, String item, String distance) {
      byte var6 = -1;
      switch(item.hashCode()) {
      case -1672657533:
         if (item.equals("Golden Apple")) {
            var6 = 0;
         }
         break;
      case 2398267:
         if (item.equals("Milk")) {
            var6 = 1;
         }
         break;
      case 1110664140:
         if (item.equals("Speed Potion")) {
            var6 = 2;
         }
         break;
      case 1805478072:
         if (item.equals("Invis Potion")) {
            var6 = 4;
         }
         break;
      case 1861280197:
         if (item.equals("Jump Potion")) {
            var6 = 3;
         }
      }

      EnumChatFormatting color;
      switch(var6) {
      case 0:
         color = EnumChatFormatting.GOLD;
         break;
      case 1:
         color = EnumChatFormatting.WHITE;
         break;
      case 2:
         color = EnumChatFormatting.YELLOW;
         break;
      case 3:
         color = EnumChatFormatting.GREEN;
         break;
      case 4:
         color = EnumChatFormatting.AQUA;
         break;
      default:
         color = EnumChatFormatting.GRAY;
      }

      if (!this.alertType.equals("Notification")) {
         Meowtils.addMessage(NameUtil.getTabDisplayName(name) + EnumChatFormatting.GRAY + " consumed " + color + item + distance);
      }

      if (!this.alertType.equals("Chat")) {
         NotificationManager.show("ConsumeAlerts", NameUtil.getTabDisplayName(name) + EnumChatFormatting.GRAY + " consumed " + color + item, NotificationManager.Type.ALERT, 1500L);
      }

      PartyNotifier.consumeAlerts(name, item);
      if (this.sound) {
         Util.playSound(Util.Sound.PING_MEDIUM, 100);
      }

   }

   public void onReset() {
      USING_ITEM.clear();
      LAST_ALERT_TIME.clear();
   }

   private static class TrackedUse {
      final ItemStack item;
      final long startUseDuration;

      TrackedUse(ItemStack item, long useDuration) {
         this.item = item;
         this.startUseDuration = useDuration;
      }
   }
}
