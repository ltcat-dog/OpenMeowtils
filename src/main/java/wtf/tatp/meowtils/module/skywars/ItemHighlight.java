package wtf.tatp.meowtils.module.skywars;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.SlotClickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.Util;

public class ItemHighlight extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public float opacity = 50.0F;
   @Config
   public String blacklistColor = "§4Dark Red";
   @Config
   public String safelistColor = "§aGreen";
   @Config
   public String bestColor = "§dLight Purple";
   @Config
   public boolean showBlacklisted = true;
   @Config
   public boolean showSafelisted = true;
   @Config
   public boolean showBest = true;
   @Config
   public boolean swords = true;
   @Config
   public boolean armor = true;
   @Config
   public boolean healing = true;
   @Config
   public boolean bows = true;
   @Config
   public boolean tools = true;
   @Config
   public boolean preventDropSafelisted = false;
   @Config
   public boolean preventDropBest = true;
   private static final File BLACKLIST;
   private static final File SAFELIST;
   private static final Gson gson;
   private static final Type TYPE;
   private static Set<String> safelist;
   private static Set<String> blacklist;
   private static ItemStack bestSword;
   private static int bestSwordScore;
   private static int bestSwordAny;
   private static ItemStack bestBow;
   private static int bestBowScore;
   private static int bestBowAny;
   private static final ItemStack[] bestArmor;
   private static final int[] bestArmorScore;
   private static final int[] bestArmorAny;
   private static ItemStack bestPickaxe;
   private static int bestPickaxeSharp;
   private static int bestPickaxeEff;
   private static int bestPickaxeAny;
   private static ItemStack bestAxe;
   private static int bestAxeSharp;
   private static int bestAxeEff;
   private static int bestAxeAny;
   private static ItemStack bestShovel;
   private static int bestShovelSharp;
   private static int bestShovelEff;
   private static int bestShovelAny;
   private static ItemStack bestHoe;
   private static int bestHoeSharp;
   private static int bestHoeEff;
   private static int bestHoeAny;
   private static final List<String> DEFAULT_BLACKLIST;
   private static final List<String> DEFAULT_SAFELIST;

   public ItemHighlight() {
      super("ItemHighlight", Module.Category.Skywars);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Highlights important items in your inventory.\n§d/itemsl §d<item> §f- safelist\n§d/itemusl §d<item> §f- unsafelist\n§d/itembl §d<item> §f- blacklist\n§d/itemubl §d<item> §f- unblacklist");
      this.addOpacity(new OpacityValue("Opacity", "opacity", this));
      this.addMode(new ModeValue("Blacklist", Arrays.asList("§4Dark Red", "§cRed", "§eYellow", "§1Dark Blue"), "blacklistColor", this));
      this.addMode(new ModeValue("Safelist", Arrays.asList("§aGreen", "§2Dark Green", "§9Blue", "§3Dark Aqua"), "safelistColor", this));
      this.addMode(new ModeValue("Best", Arrays.asList("§dLight Purple", "§5Dark Purple", "§6Gold", "§bAqua"), "bestColor", this));
      this.addToggle(new ToggleValue("Prevent drop for best", "preventDropBest", this));
      this.addToggle(new ToggleValue("Prevent drop for safelisted", "preventDropSafelisted", this));
      this.addToggle(new ToggleValue("Render §4Blacklisted §fItems", "showBlacklisted", this));
      this.addToggle(new ToggleValue("Render §aSafelisted §fItems", "showSafelisted", this));
      this.addToggle(new ToggleValue("Render §dBest §fItems", "showBest", this));
      this.addExpand(new ExpandValue("Items", (e) -> {
         e.addCheck(new CheckValue("§bSwords", "swords", this));
         e.addCheck(new CheckValue("§3Armor", "armor", this));
         e.addCheck(new CheckValue("§dHealing", "healing", this));
         e.addCheck(new CheckValue("§6Bows", "bows", this));
         e.addCheck(new CheckValue("§2Tools", "tools", this));
      }));
   }

   public static void init() {
      load();
   }

   public static String getListName(ItemStack stack) {
      return ((ResourceLocation)Item.itemRegistry.getNameForObject(stack.getItem())).toString().replaceAll("minecraft:", "");
   }

   public static boolean shouldHighlight(ItemStack stack) {
      ItemHighlight i = (ItemHighlight)Module.get(ItemHighlight.class);
      if (stack == null) {
         return false;
      } else if (!isSafelisted(getListName(stack))) {
         return false;
      } else {
         update();
         if (i.swords && stack == bestSword) {
            return true;
         } else if (i.bows && stack == bestBow) {
            return true;
         } else if (i.healing && isHealingItem(stack)) {
            return true;
         } else if (!i.tools || stack != bestPickaxe && stack != bestAxe && stack != bestShovel && stack != bestHoe) {
            if (i.armor) {
               ItemStack[] var2 = bestArmor;
               int var3 = var2.length;

               for(int var4 = 0; var4 < var3; ++var4) {
                  ItemStack armor = var2[var4];
                  if (stack == armor) {
                     return true;
                  }
               }
            }

            return false;
         } else {
            return true;
         }
      }
   }

   public static int getColor(String config) {
      if (config != null && !config.isEmpty()) {
         config = config.replace(" ", "_").replaceAll("§.", "");
         EnumChatFormatting enumColor = ColorUtil.getColorFromString(config);
         Color color = ColorUtil.getColorFromFormatting(enumColor);
         return ColorUtil.rgba(color.getRed(), color.getGreen(), color.getBlue(), ColorUtil.convertOpacity(((ItemHighlight)Module.get(ItemHighlight.class)).opacity));
      } else {
         return ColorUtil.getRGBFromFormatting(EnumChatFormatting.WHITE);
      }
   }

   @EventTarget
   public void onSlotClick(SlotClickEvent event) {
      if (event.getClickType() == 4 && (Skywars.GAME.isActive() || Skywars.MINI.isActive())) {
         if (!event.getSlot().getHasStack()) {
            return;
         }

         if (this.preventDropBest && shouldHighlight(event.getSlot().getStack())) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Stopped you from dropping best item!");
            Util.playSound(Util.Sound.ERROR_DEEP, 100);
            event.setCancelled(true);
            return;
         }

         if (this.preventDropSafelisted && isSafelisted(getListName(event.getSlot().getStack()))) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Stopped you from dropping safelisted item!");
            Util.playSound(Util.Sound.ERROR_DEEP, 100);
            event.setCancelled(true);
         }
      }

   }

   private static void update() {
      Minecraft mc = Minecraft.getMinecraft();
      clear();

      for(int i = 0; i < 4; ++i) {
         compare(mc.thePlayer.inventory.armorInventory[i]);
      }

      ItemStack[] var5 = mc.thePlayer.inventory.mainInventory;
      int var2 = var5.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         ItemStack stack = var5[var3];
         compare(stack);
      }

      if (mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer) {
         Iterator var6 = mc.thePlayer.openContainer.inventorySlots.iterator();

         while(var6.hasNext()) {
            Slot object = (Slot)var6.next();
            if (object != null) {
               compare(object.getStack());
            }
         }
      }

   }

   private static void compare(ItemStack stack) {
      if (stack != null) {
         Item item = stack.getItem();
         int sharp;
         int slot;
         if (item instanceof ItemSword) {
            sharp = (int)(((ItemSword)item).getDamageVsEntity() + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, stack));
            slot = stack.isItemEnchanted() ? 1 : 0;
            if (bestSword == null || sharp > bestSwordScore || sharp == bestSwordScore && slot > bestSwordAny) {
               bestSwordScore = sharp;
               bestSwordAny = slot;
               bestSword = stack;
            }
         } else if (item instanceof ItemBow) {
            sharp = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, stack);
            slot = stack.isItemEnchanted() ? 1 : 0;
            if (bestBow == null || sharp > bestBowScore || sharp == bestBowScore && slot > bestBowAny) {
               bestBowScore = sharp;
               bestBowAny = slot;
               bestBow = stack;
            }
         } else {
            int score;
            if (item instanceof ItemPickaxe) {
               sharp = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, stack);
               slot = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, stack);
               score = stack.isItemEnchanted() ? 1 : 0;
               if (bestPickaxe == null || sharp > bestPickaxeSharp || sharp == bestPickaxeSharp && slot > bestPickaxeEff || sharp == bestPickaxeSharp && slot == bestPickaxeEff && score > bestPickaxeAny) {
                  bestPickaxeSharp = sharp;
                  bestPickaxeEff = slot;
                  bestPickaxeAny = score;
                  bestPickaxe = stack;
               }
            } else if (item instanceof ItemAxe) {
               sharp = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, stack);
               slot = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, stack);
               score = stack.isItemEnchanted() ? 1 : 0;
               if (bestAxe == null || sharp > bestAxeSharp || sharp == bestAxeSharp && slot > bestAxeEff || sharp == bestAxeSharp && slot == bestAxeEff && score > bestAxeAny) {
                  bestAxeSharp = sharp;
                  bestAxeEff = slot;
                  bestAxeAny = score;
                  bestAxe = stack;
               }
            } else if (item instanceof ItemSpade) {
               sharp = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, stack);
               slot = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, stack);
               score = stack.isItemEnchanted() ? 1 : 0;
               if (bestShovel == null || sharp > bestShovelSharp || sharp == bestShovelSharp && slot > bestShovelEff || sharp == bestShovelSharp && slot == bestShovelEff && score > bestShovelAny) {
                  bestShovelSharp = sharp;
                  bestShovelEff = slot;
                  bestShovelAny = score;
                  bestShovel = stack;
               }
            } else if (item instanceof ItemHoe) {
               sharp = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, stack);
               slot = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, stack);
               score = stack.isItemEnchanted() ? 1 : 0;
               if (bestHoe == null || sharp > bestHoeSharp || sharp == bestHoeSharp && slot > bestHoeEff || sharp == bestHoeSharp && slot == bestHoeEff && score > bestHoeAny) {
                  bestHoeSharp = sharp;
                  bestHoeEff = slot;
                  bestHoeAny = score;
                  bestHoe = stack;
               }
            } else if (item instanceof ItemArmor) {
               ItemArmor armor = (ItemArmor)item;
               slot = armor.armorType;
               score = armor.damageReduceAmount + EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, stack);
               int any = stack.isItemEnchanted() ? 1 : 0;
               if (score > bestArmorScore[slot] || score == bestArmorScore[slot] && any > bestArmorAny[slot]) {
                  bestArmorScore[slot] = score;
                  bestArmorAny[slot] = any;
                  bestArmor[slot] = stack;
               }
            }
         }

      }
   }

   private static boolean isHealingItem(ItemStack stack) {
      if (stack == null) {
         return false;
      } else {
         Item item = stack.getItem();
         return item instanceof ItemAppleGold;
      }
   }

   private static void clear() {
      bestSword = null;
      bestBow = null;
      bestPickaxe = null;
      bestAxe = null;
      bestShovel = null;
      bestHoe = null;
      bestSwordScore = 0;
      bestSwordAny = 0;
      bestBowScore = 0;
      bestBowAny = 0;
      bestPickaxeSharp = 0;
      bestPickaxeEff = 0;
      bestPickaxeAny = 0;
      bestAxeSharp = 0;
      bestAxeEff = 0;
      bestAxeAny = 0;
      bestShovelSharp = 0;
      bestShovelEff = 0;
      bestShovelAny = 0;
      bestHoeSharp = 0;
      bestHoeEff = 0;
      bestHoeAny = 0;

      for(int i = 0; i < 4; ++i) {
         bestArmor[i] = null;
         bestArmorScore[i] = bestArmorAny[i] = 0;
      }

   }

   public static void addSafelistItem(String id) {
      id = id.toLowerCase();
      safelist.add(id);
      save();
   }

   public static void removeSafelistItem(String id) {
      id = id.toLowerCase();
      safelist.remove(id);
      save();
   }

   public static void addBlacklistItem(String id) {
      id = id.toLowerCase();
      blacklist.add(id);
      save();
   }

   public static void removeBlacklistItem(String id) {
      id = id.toLowerCase();
      blacklist.remove(id);
      save();
   }

   public static boolean isSafelisted(String id) {
      id = id.toLowerCase();
      return safelist.contains(id);
   }

   public static boolean isBlacklisted(String id) {
      id = id.toLowerCase();
      return blacklist.contains(id);
   }

   private static void load() {
      boolean initSafelist = !SAFELIST.exists() || SAFELIST.length() == 0L;
      boolean initBlacklist = !BLACKLIST.exists() || BLACKLIST.length() == 0L;
      if (initSafelist) {
         safelist.clear();
         safelist.addAll(DEFAULT_SAFELIST);
      } else {
         readSafelist();
      }

      if (initBlacklist) {
         blacklist.clear();
         blacklist.addAll(DEFAULT_BLACKLIST);
      } else {
         readBlacklist();
      }

      if (initBlacklist || initSafelist) {
         save();
      }

   }

   private static void readSafelist() {
      try {
         Reader reader = new FileReader(SAFELIST);
         Throwable var1 = null;

         try {
            Set<String> data = (Set)gson.fromJson(reader, TYPE);
            safelist = (Set)(data != null ? data : new HashSet());
         } catch (Throwable var11) {
            var1 = var11;
            throw var11;
         } finally {
            if (reader != null) {
               if (var1 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var10) {
                     var1.addSuppressed(var10);
                  }
               } else {
                  reader.close();
               }
            }

         }
      } catch (Exception var13) {
         var13.printStackTrace();
         safelist = new HashSet();
      }

   }

   private static void readBlacklist() {
      try {
         Reader reader = new FileReader(BLACKLIST);
         Throwable var1 = null;

         try {
            Set<String> data = (Set)gson.fromJson(reader, TYPE);
            blacklist = (Set)(data != null ? data : new HashSet());
         } catch (Throwable var11) {
            var1 = var11;
            throw var11;
         } finally {
            if (reader != null) {
               if (var1 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var10) {
                     var1.addSuppressed(var10);
                  }
               } else {
                  reader.close();
               }
            }

         }
      } catch (Exception var13) {
         var13.printStackTrace();
         blacklist = new HashSet();
      }

   }

   private static void save() {
      FileWriter writer;
      Throwable var1;
      try {
         writer = new FileWriter(SAFELIST);
         var1 = null;

         try {
            gson.toJson(safelist, writer);
         } catch (Throwable var29) {
            var1 = var29;
            throw var29;
         } finally {
            if (writer != null) {
               if (var1 != null) {
                  try {
                     writer.close();
                  } catch (Throwable var28) {
                     var1.addSuppressed(var28);
                  }
               } else {
                  writer.close();
               }
            }

         }
      } catch (IOException var33) {
         var33.printStackTrace();
      }

      try {
         writer = new FileWriter(BLACKLIST);
         var1 = null;

         try {
            gson.toJson(blacklist, writer);
         } catch (Throwable var27) {
            var1 = var27;
            throw var27;
         } finally {
            if (writer != null) {
               if (var1 != null) {
                  try {
                     writer.close();
                  } catch (Throwable var26) {
                     var1.addSuppressed(var26);
                  }
               } else {
                  writer.close();
               }
            }

         }
      } catch (IOException var31) {
         var31.printStackTrace();
      }

   }

   static {
      BLACKLIST = Meowtils.ITEMHIGHLIGHT_BLACKLIST;
      SAFELIST = Meowtils.ITEMHIGHLIGHT_SAFELIST;
      gson = (new GsonBuilder()).setPrettyPrinting().create();
      TYPE = (new TypeToken<Set<String>>() {
      }).getType();
      safelist = new HashSet();
      blacklist = new HashSet();
      bestArmor = new ItemStack[4];
      bestArmorScore = new int[4];
      bestArmorAny = new int[4];
      DEFAULT_BLACKLIST = Arrays.asList("chest", "double_plant", "feather", "fireworks", "glass_bottle", "gunpowder", "jukebox", "leather", "lever", "magma_cream", "noteblock", "prismarine_crystals", "prismarine_shard", "rabbit_foot", "rabbit_hide", "record_11", "record_13", "record_blocks", "record_cat", "record_chirp", "record_far", "record_mall", "record_mellohi", "record_stal", "record_strad", "record_wait", "record_ward", "red_flower", "redstone", "redstone_torch", "repeater", "rotten_flesh", "saddle", "sand", "sapling", "spider_eye", "stone_button", "stone_pressure_plate", "string", "torch", "tripwire_hook", "waterlily", "wheat", "wooden_button", "wooden_pressure_plate", "yellow_flower", "carrot_on_a_stick", "cactus", "wheat", "wheat_seeds", "skull", "gravel", "oak_stairs", "stone_stairs", "brick_stairs", "stone_brick_stairs", "nether_brick_stairs", "sandstone_stairs", "spruce_stairs", "birch_stairs", "jungle_stairs", "quartz_stairs", "acacia_stairs", "dark_oak_stairs", "red_sandstone_stairs", "stone_slab", "wooden_slab", "stone_slab2", "wooden_pickaxe", "wooden_shovel", "wooden_hoe");
      DEFAULT_SAFELIST = Arrays.asList("arrow", "bow", "chainmail_boots", "chainmail_chestplate", "chainmail_helmet", "chainmail_leggings", "clock", "diamond", "diamond_axe", "diamond_pickaxe", "diamond_shovel", "diamond_hoe", "diamond_block", "diamond_boots", "diamond_chestplate", "diamond_helmet", "diamond_leggings", "diamond_sword", "ender_pearl", "fishing_rod", "golden_apple", "golden_axe", "golden_boots", "golden_chestplate", "golden_helmet", "golden_leggings", "golden_sword", "iron_axe", "iron_pickaxe", "iron_shovel", "iron_hoe", "iron_boots", "iron_chestplate", "iron_helmet", "iron_leggings", "iron_sword", "leather_boots", "leather_chestplate", "leather_helmet", "leather_leggings", "snowball", "stone_axe", "stone_sword", "wooden_axe", "wooden_sword", "egg", "lava_bucket", "water_bucket", "potion");
   }
}
