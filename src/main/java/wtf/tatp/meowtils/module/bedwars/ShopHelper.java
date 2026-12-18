package wtf.tatp.meowtils.module.bedwars;

import java.awt.Color;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.SlotClickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Duels;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.reflect.reflections.ReflectGuiChest;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Util;

public class ShopHelper extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean highlightAffordable = true;
   @Config
   public boolean replaceClicks = true;
   @Config
   public boolean preventDuplicate = false;
   @Config
   public float opacity = 50.0F;
   public static final Map<Item, Integer> INVENTORY_RESOURCES = new HashMap();
   private static final Map<Item, Integer> CURRENT_RESOURCES = new HashMap();
   private static final Map<Item, ShopHelper.ItemCategory> CATEGORY = new HashMap();
   private static final Map<Item, Integer> PRIORITY = new HashMap();
   private static final EnumMap<ShopHelper.ItemCategory, Integer> BEST_ITEMS = new EnumMap(ShopHelper.ItemCategory.class);
   private static final Color IRON_COLOR;
   private static final Color GOLD_COLOR;
   private static final Color DIAMOND_COLOR;
   private static final Color EMERALD_COLOR;
   private static final String[] BEDWARS_SHOP;

   public ShopHelper() {
      super("ShopHelper", Module.Category.Bedwars);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Helps you shop faster by highlighting affordable items, replacing clicks with middle clicks and\npreventing purchasing certain duplicate items.");
      this.addOpacity(new OpacityValue("Opacity", "opacity", this));
      this.addToggle(new ToggleValue("Highlight affordable", "highlightAffordable", this));
      this.addToggle(new ToggleValue("Replace clicks", "replaceClicks", this));
      this.addToggle(new ToggleValue("Prevent duplicate", "preventDuplicate", this));
   }

   public static int getColor(Item item) {
      Color color = ColorUtil.getColorFromFormatting(EnumChatFormatting.GRAY);
      if (item == Items.iron_ingot) {
         color = IRON_COLOR;
      } else if (item == Items.gold_ingot) {
         color = GOLD_COLOR;
      } else if (item == Items.diamond) {
         color = DIAMOND_COLOR;
      } else if (item == Items.emerald) {
         color = EMERALD_COLOR;
      }

      return ColorUtil.rgba(color.getRed(), color.getGreen(), color.getBlue(), ColorUtil.convertOpacity(((ShopHelper)Module.get(ShopHelper.class)).opacity));
   }

   @EventTarget
   public void onSlotClick(SlotClickEvent event) {
      if (!Bedwars.GAME.isNotActive() || !Duels.BEDWARS.isNotActive()) {
         if (event.getGuiContainer() instanceof GuiChest) {
            GuiChest chest = (GuiChest)event.getGuiContainer();
            String title = ReflectGuiChest.INSTANCE.getLowerChestInventory(chest).getDisplayName().getUnformattedText();
            if (Arrays.asList(BEDWARS_SHOP).contains(title) && !title.contains("Upgrades & Traps")) {
               if (!event.getSlot().getHasStack()) {
                  return;
               }

               ItemStack stack = event.getSlot().getStack();
               Item item = stack.getItem();
               if (this.preventDuplicate && isDuplicate(item) && (item instanceof ItemSword || item == Items.stick) && item != Items.golden_sword) {
                  event.setCancelled(true);
                  if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
                     Meowtils.addMessage(EnumChatFormatting.RED + "Prevented you from buying duplicate item!");
                  }

                  if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
                     NotificationManager.show("ShopHelper", "Prevented duplicate!", NotificationManager.Type.INFO, 1500L);
                  }

                  Util.playSound(Util.Sound.ERROR, 100);
                  return;
               }
            }

            if (Arrays.asList(BEDWARS_SHOP).contains(title) && this.replaceClicks && event.getClickType() == 0) {
               event.setReplaceClick();
            }

         }
      }
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (this.highlightAffordable || this.preventDuplicate) {
            if (!Bedwars.GAME.isNotActive() || !Duels.BEDWARS.isNotActive()) {
               CURRENT_RESOURCES.clear();
               BEST_ITEMS.clear();
               if (this.mc.currentScreen instanceof GuiChest) {
                  GuiChest chest = (GuiChest)this.mc.currentScreen;
                  String title = ReflectGuiChest.INSTANCE.getLowerChestInventory(chest).getDisplayName().getUnformattedText();
                  String[] var4 = BEDWARS_SHOP;
                  int var5 = var4.length;

                  for(int var6 = 0; var6 < var5; ++var6) {
                     String s = var4[var6];
                     if (title.equals(s)) {
                        ItemStack[] var8 = this.mc.thePlayer.inventory.mainInventory;
                        int var9 = var8.length;

                        for(int var10 = 0; var10 < var9; ++var10) {
                           ItemStack stack = var8[var10];
                           if (stack != null) {
                              if (this.shouldTrack(stack.getItem())) {
                                 CURRENT_RESOURCES.put(stack.getItem(), (Integer)CURRENT_RESOURCES.getOrDefault(stack.getItem(), 0) + stack.stackSize);
                              }

                              ShopHelper.ItemCategory category = (ShopHelper.ItemCategory)CATEGORY.get(stack.getItem());
                              if (category != null) {
                                 int priority = (Integer)PRIORITY.get(stack.getItem());
                                 BEST_ITEMS.merge(category, priority, Math::min);
                              }
                           }
                        }

                        INVENTORY_RESOURCES.clear();
                        INVENTORY_RESOURCES.putAll(CURRENT_RESOURCES);
                     }
                  }

               }
            }
         }
      }
   }

   public static ShopHelper.ItemCost getCostFromLore(ItemStack stack) {
      if (stack == null) {
         return null;
      } else {
         Iterator var1 = stack.getTooltip(Minecraft.getMinecraft().thePlayer, false).iterator();

         int amount;
         Item item;
         do {
            String type;
            while(true) {
               String clean;
               String[] split;
               do {
                  do {
                     if (!var1.hasNext()) {
                        return null;
                     }

                     String line = (String)var1.next();
                     clean = EnumChatFormatting.getTextWithoutFormattingCodes(line);
                     split = clean.split(" ");
                  } while(!clean.contains("Cost:") && !clean.contains("Tier"));
               } while(split.length < 3);

               if (clean.contains("Cost:")) {
                  if (isNumeric(split[1])) {
                     amount = Integer.parseInt(split[1]);
                     type = split[2].toLowerCase();
                     break;
                  }
               } else {
                  int commaIndex = clean.lastIndexOf(44);
                  if (commaIndex != -1 && commaIndex + 2 < clean.length()) {
                     String costPart = clean.substring(commaIndex + 2);
                     String[] costSplit = costPart.split(" ");
                     if (costSplit.length >= 2 && isNumeric(costSplit[0])) {
                        amount = Integer.parseInt(costSplit[0]);
                        type = costSplit[1].toLowerCase();
                        break;
                     }
                  }
               }
            }

            item = type.startsWith("iron") ? Items.iron_ingot : (type.startsWith("gold") ? Items.gold_ingot : (type.startsWith("diamond") ? Items.diamond : (type.startsWith("diamonds") ? Items.diamond : (type.startsWith("emerald") ? Items.emerald : null))));
            if (type.contains("unlocked")) {
               return null;
            }
         } while(item == null);

         return new ShopHelper.ItemCost(item, amount);
      }
   }

   public static boolean shouldHighlight(ItemStack stack, ShopHelper.ItemCost cost) {
      Minecraft mc = Minecraft.getMinecraft();
      if (stack != null && cost != null) {
         int available = (Integer)INVENTORY_RESOURCES.getOrDefault(cost.resourceType, 0);
         boolean affordable = available >= cost.amount;
         if (mc.currentScreen instanceof GuiChest) {
            GuiChest chest = (GuiChest)mc.currentScreen;
            String title = ReflectGuiChest.INSTANCE.getLowerChestInventory(chest).getDisplayName().getUnformattedText();
            if (title.contains("Upgrades & Traps")) {
               return affordable;
            }
         }

         if (cost.resourceType == Items.diamond) {
            return affordable;
         } else {
            Item item = stack.getItem();
            ShopHelper.ItemCategory category = (ShopHelper.ItemCategory)CATEGORY.get(item);
            if (category == null) {
               return affordable;
            } else {
               int priority = (Integer)PRIORITY.get(item);
               int bestItem = (Integer)BEST_ITEMS.getOrDefault(category, Integer.MAX_VALUE);
               return priority < bestItem && affordable;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean isDuplicate(Item item) {
      ShopHelper.ItemCategory itemCategory = (ShopHelper.ItemCategory)CATEGORY.get(item);
      if (itemCategory == null) {
         return false;
      } else {
         return (Integer)PRIORITY.get(item) >= (Integer)BEST_ITEMS.getOrDefault(itemCategory, Integer.MAX_VALUE);
      }
   }

   private static boolean isNumeric(String s) {
      if (s != null && !s.isEmpty()) {
         for(int i = 0; i < s.length(); ++i) {
            if (!Character.isDigit(s.charAt(i))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void register(ShopHelper.ItemCategory category, Item... items) {
      for(int i = 0; i < items.length; ++i) {
         CATEGORY.put(items[i], category);
         PRIORITY.put(items[i], i);
      }

   }

   private boolean shouldTrack(Item item) {
      if (item == Items.iron_ingot) {
         return true;
      } else if (item == Items.gold_ingot) {
         return true;
      } else if (item == Items.diamond) {
         return true;
      } else {
         return item == Items.emerald;
      }
   }

   static {
      IRON_COLOR = ColorUtil.WHITE;
      GOLD_COLOR = ColorUtil.GOLD;
      DIAMOND_COLOR = ColorUtil.AQUA;
      EMERALD_COLOR = ColorUtil.DARK_GREEN;
      BEDWARS_SHOP = new String[]{"Quick Buy", "Blocks", "Melee", "Armor", "Tools", "Ranged", "Potions", "Utility", "Rotating Items", "Upgrades & Traps"};
      register(ShopHelper.ItemCategory.SWORD, Items.diamond_sword, Items.iron_sword, Items.stone_sword);
      register(ShopHelper.ItemCategory.ARMOR, Items.diamond_leggings, Items.iron_leggings, Items.chainmail_leggings);
      register(ShopHelper.ItemCategory.PICKAXE, Items.diamond_pickaxe, Items.golden_pickaxe, Items.iron_pickaxe, Items.wooden_pickaxe);
      register(ShopHelper.ItemCategory.AXE, Items.diamond_axe, Items.iron_axe, Items.stone_axe, Items.wooden_axe);
      register(ShopHelper.ItemCategory.STICK, Items.stick);
      register(ShopHelper.ItemCategory.SHEARS, Items.shears);
   }

   public static class ItemCost {
      public final Item resourceType;
      public final int amount;

      public ItemCost(Item resourceType, int amount) {
         this.resourceType = resourceType;
         this.amount = amount;
      }
   }

   private static enum ItemCategory {
      SWORD,
      ARMOR,
      PICKAXE,
      AXE,
      STICK,
      SHEARS;
   }
}
