package wtf.tatp.meowtils.module.antisnipe;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.EntityJoinWorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.hypixel.Stats;
import wtf.tatp.meowtils.stats.util.ChatStats;
import wtf.tatp.meowtils.util.NameUtil;
import wtf.tatp.meowtils.util.PlayerUtil;
import wtf.tatp.meowtils.util.TeamUtil;
import wtf.tatp.meowtils.util.Util;

public class SniperWarning extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean sound = true;
   @Config
   public boolean checkGear = true;
   @Config
   public boolean checkName = true;
   @Config
   public boolean checkStats = false;
   @Config
   public boolean fetchStats = false;
   private static final Map<String, Boolean> SNIPER_ALERTED = new HashMap();
   private static int tickCounter = 0;
   private static final String[] SNIPER_NAMES = new String[]{"mcalt_", "mcalts_", "hassalt_", "dogalt_", "mal_", "bym_", "jy6_", "lf_", "wg_", "ggnekito", "dahai_", "tzi", "nicegen", "opalalts", "msmc", "myau", "vape", "snipe", "nicealts", "rave", "alt", "client", "hack", "hax", "fernan", "watchdog", "anticheat"};

   public SniperWarning() {
      super("SniperWarning", Module.Category.Antisnipe);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Warns you of certain players that may be snipers.");
      this.addToggle(new ToggleValue("Fetch stats", "fetchStats", this));
      this.addToggle(new ToggleValue("Ping sound", "sound", this));
      this.addCheck(new CheckValue("Check gear", "checkGear", this));
      this.addCheck(new CheckValue("Check name", "checkName", this));
      this.addCheck(new CheckValue("Check stats", "checkStats", this));
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         ++tickCounter;
         if (tickCounter >= 20) {
            tickCounter = 0;
            Iterator var2;
            EntityPlayer player;
            if (this.checkGear && Bedwars.GAME.isActive()) {
               var2 = this.mc.theWorld.playerEntities.iterator();

               while(var2.hasNext()) {
                  player = (EntityPlayer)var2.next();
                  this.checkGear(player);
               }
            }

            if (this.checkName) {
               var2 = this.mc.theWorld.playerEntities.iterator();

               while(var2.hasNext()) {
                  player = (EntityPlayer)var2.next();
                  this.checkName(player);
               }
            }

         }
      }
   }

   @EventTarget
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.getEntity() != null) {
         if (event.getEntity() instanceof EntityPlayer) {
            if (event.getEntity() != this.mc.thePlayer) {
               if (((Stats)Module.get(Stats.class)).enabled) {
                  if (!Bedwars.GAME.isNotActive()) {
                     if (this.checkStats) {
                        String name = event.getEntity().getName();
                        EntityPlayer player = (EntityPlayer)event.getEntity();
                        if (!SNIPER_ALERTED.containsKey(name)) {
                           Stats.getStats(name, (stats) -> {
                              if (!PlayerUtil.isNicked(PlayerUtil.getProfile(name))) {
                                 if (!TeamUtil.isTeam(player)) {
                                    if (stats != null) {
                                       if (stats.bedwars.clutchRatio >= 0.5D) {
                                          alert(name, "Clutch Ratio", this.sound);
                                       } else if (stats.bedwars.fkdr >= (double)stats.bedwars.finals * 0.1D) {
                                          alert(name, "Stats", this.sound);
                                       }

                                    }
                                 }
                              }
                           });
                           SNIPER_ALERTED.put(name, true);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void checkGear(EntityPlayer player) {
      if (player != null) {
         if (player != this.mc.thePlayer) {
            if (!TeamUtil.isTeam(player)) {
               String name = player.getName();
               if (!TeamUtil.ignoreFriends(player.getUniqueID().toString()) && !TeamUtil.ignoreFriends(name)) {
                  if (!SNIPER_ALERTED.containsKey(name)) {
                     boolean hasChain = false;
                     boolean hasIronSword = false;
                     boolean hasGoldPick = false;
                     boolean hasMilk = false;
                     ItemStack[] var7 = player.inventory.armorInventory;
                     int var8 = var7.length;

                     for(int var9 = 0; var9 < var8; ++var9) {
                        ItemStack armor = var7[var9];
                        if (armor != null && armor.getItem() instanceof ItemArmor) {
                           ItemArmor itemArmor = (ItemArmor)armor.getItem();
                           if (itemArmor.getArmorMaterial() == ArmorMaterial.CHAIN) {
                              hasChain = true;
                              break;
                           }
                        }
                     }

                     if (player.getHeldItem() != null) {
                        Item item = player.getHeldItem().getItem();
                        if (item instanceof ItemSword) {
                           ItemSword sword = (ItemSword)item;
                           if (sword.getToolMaterialName().equals("IRON")) {
                              hasIronSword = true;
                           }
                        }

                        if (item == Items.milk_bucket) {
                           hasMilk = true;
                        }

                        if (item == Items.golden_pickaxe) {
                           hasGoldPick = true;
                        }
                     }

                     if (hasChain && hasIronSword) {
                        alert(name, "Iron Sword + Chainmail Armor", this.sound);
                        SNIPER_ALERTED.put(name, true);
                     }

                     if (hasGoldPick && hasMilk) {
                        alert(name, "Golden Pickaxe + Milk", this.sound);
                        SNIPER_ALERTED.put(name, true);
                     }

                  }
               }
            }
         }
      }
   }

   private void checkName(EntityPlayer player) {
      if (player != null) {
         if (player != this.mc.thePlayer) {
            if (!TeamUtil.isTeam(player)) {
               String name = player.getName();
               if (!TeamUtil.ignoreFriends(player.getUniqueID().toString()) && !TeamUtil.ignoreFriends(name)) {
                  if (!SNIPER_ALERTED.containsKey(name)) {
                     String[] var3 = SNIPER_NAMES;
                     int var4 = var3.length;

                     for(int var5 = 0; var5 < var4; ++var5) {
                        String sniper = var3[var5];
                        if (name.toLowerCase().contains(sniper.toLowerCase())) {
                           alert(name, "Name", this.sound);
                           SNIPER_ALERTED.put(name, true);
                           return;
                        }
                     }

                  }
               }
            }
         }
      }
   }

   private static void alert(String name, String reason, boolean sound) {
      AutoBlacklist a = (AutoBlacklist)Module.get(AutoBlacklist.class);
      Meowtils.addMessage(EnumChatFormatting.RED + "Warning: " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(name) + EnumChatFormatting.GRAY + " might be a sniper! " + EnumChatFormatting.DARK_GRAY + "(" + EnumChatFormatting.WHITE + reason + EnumChatFormatting.DARK_GRAY + ")");
      if (((SniperWarning)Module.get(SniperWarning.class)).fetchStats) {
         if (Bedwars.GAME.isActive()) {
            ChatStats.showBedwarsStats(name, true, false);
         } else if (Skywars.GAME.isActive()) {
            ChatStats.showSkywarsStats(name, true, false);
         }
      }

      if (a.enabled && a.forSnipers) {
         String alertReason = reason.toLowerCase();
         if (a.forSniperGear && (alertReason.contains("iron") || alertReason.contains("pickaxe"))) {
            AutoBlacklist.blacklistPlayer(name, "sniper-gear");
         } else if (a.forSniperName && alertReason.contains("name")) {
            AutoBlacklist.blacklistPlayer(name, "sniper-name");
         } else if (a.forSniperStats && (alertReason.contains("clutch") || alertReason.contains("stats"))) {
            AutoBlacklist.blacklistPlayer(name, "sniper-stats");
         }
      }

      if (sound) {
         Util.playSound(Util.Sound.PING_DEEP, 100);
      }

   }

   public void onReset() {
      SNIPER_ALERTED.clear();
   }
}
