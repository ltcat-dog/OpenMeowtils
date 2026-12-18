package wtf.tatp.meowtils.module.advanced;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.AttackEntityEvent;
import wtf.tatp.meowtils.event.RenderTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;

public class AutoSwap extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean blocks = true;
   @Config
   public boolean projectiles = true;
   @Config
   public boolean resources = true;
   @Config
   public boolean pearls = true;
   @Config
   public boolean swords = true;
   @Config
   public boolean swordOnAttack = false;
   @Config
   public boolean tools = true;
   private static Item lastItem;
   private static int lastSlot = -1;
   public static final List<String> ALLOWED_BLOCKS = Arrays.asList("stone", "grass", "dirt", "planks", "wool", "wood", "glass", "leaves", "clay", "cloth", "log");
   private static final List<String> PROJECTILES = Arrays.asList("egg", "snowball");
   private static final List<String> PEARLS = Collections.singletonList("pearl");
   private static final List<String> SWORDS = Collections.singletonList("sword");
   private static final List<String> TOOLS = Arrays.asList("rod", "pickaxe", "axe", "shovel", "hoe", "flint_and_steel");
   private static final List<String> RESOURCES = Arrays.asList("265", "266", "388", "264");

   public AutoSwap() {
      super("AutoSwap", Module.Category.Advanced);
      this.tag(Module.ModuleTag.BLATANT);
      this.tooltip("Automatically swap slots when running out of certain items.");
      this.addNote(new NoteValue("§cDetectable Feature", NoteValue.Type.DETECTED));
      this.addToggle(new ToggleValue("§7Blocks", "blocks", this));
      this.addToggle(new ToggleValue("§6Projectiles", "projectiles", this));
      this.addToggle(new ToggleValue("§2Resources", "resources", this));
      this.addToggle(new ToggleValue("§5Pearls", "pearls", this));
      this.addToggle(new ToggleValue("§3Swords", "swords", this));
      this.addCheck(new CheckValue("Swap on attack", "swordOnAttack", this));
      this.addToggle(new ToggleValue("§eTools", "tools", this));
   }

   @EventTarget
   public void onRenderTick(RenderTickEvent event) {
      if (this.mc.theWorld != null && this.mc.thePlayer != null && event.getPhase() == RenderTickEvent.Phase.POST) {
         if (this.mc.currentScreen == null) {
            int slot = this.mc.thePlayer.inventory.currentItem;
            ItemStack held = this.mc.thePlayer.inventory.getStackInSlot(slot);
            if (lastItem != null && slot == lastSlot && (held == null || held.stackSize < 1)) {
               this.swapItem(lastItem);
            }

            lastItem = held != null ? held.getItem() : null;
            lastSlot = slot;
         }
      }
   }

   @EventTarget
   public void onAttackEntity(AttackEntityEvent event) {
      if (this.swordOnAttack) {
         if (this.mc.thePlayer.getHeldItem() == null || !(this.mc.thePlayer.getHeldItem().getItem() instanceof ItemSword)) {
            for(int i = 0; i < 9; ++i) {
               ItemStack stack = this.mc.thePlayer.inventory.getStackInSlot(i);
               if (stack != null && stack.getItem() instanceof ItemSword) {
                  this.mc.thePlayer.inventory.currentItem = i;
               }
            }
         }

      }
   }

   private void swapItem(Item lastItem) {
      if (lastItem != null) {
         int itemId = Item.getIdFromItem(lastItem);
         String idString = String.valueOf(itemId);
         String lastId = lastItem.getUnlocalizedName().toLowerCase();
         boolean isBlock = lastItem instanceof ItemBlock;
         int current = this.mc.thePlayer.inventory.currentItem;
         List<String> category = null;
         Stream<String> var10000;
         if (!isBlock) {
            var10000 = PROJECTILES.stream();
            if (var10000.anyMatch(lastId::contains) && !lastId.contains("leggings") && this.projectiles) {
               category = PROJECTILES;
            } else {
               var10000 = PEARLS.stream();
               if (var10000.anyMatch(lastId::contains) && this.pearls) {
                  category = PEARLS;
               } else {
                  var10000 = SWORDS.stream();
                  if (var10000.anyMatch(lastId::contains) && this.swords) {
                     category = SWORDS;
                  } else {
                     var10000 = TOOLS.stream();
                     if (var10000.anyMatch(lastId::contains) && this.tools) {
                        category = TOOLS;
                     } else {
                        var10000 = RESOURCES.stream();
                        if (!var10000.anyMatch(idString::contains) || !this.resources) {
                           return;
                        }

                        category = RESOURCES;
                     }
                  }
               }
            }
         }

         for(int offset = 1; offset <= 9; ++offset) {
            int i = (current + offset) % 9;
            ItemStack stack = this.mc.thePlayer.inventory.getStackInSlot(i);
            if (stack != null && stack.stackSize >= 1) {
               Item item = stack.getItem();
               String id = item.getUnlocalizedName().toLowerCase();
               String numericId = String.valueOf(Item.getIdFromItem(item));
               if (item == lastItem) {
                  this.mc.thePlayer.inventory.currentItem = i;
                  return;
               }

               if (isBlock && this.blocks && isValidBlock(stack)) {
                  this.mc.thePlayer.inventory.currentItem = i;
                  return;
               }

               if (category != null) {
                  var10000 = category.stream();
                  if (!var10000.anyMatch(id::contains)) {
                     var10000 = category.stream();
                     if (!var10000.anyMatch(numericId::contains)) {
                        continue;
                     }
                  }

                  if (!id.contains("leggings")) {
                     this.mc.thePlayer.inventory.currentItem = i;
                     return;
                  }
               }
            }
         }

      }
   }

   public static boolean isValidBlock(ItemStack stack) {
      if (!((AutoSwap)Module.get(AutoSwap.class)).blocks) {
         return false;
      } else if (!(stack.getItem() instanceof ItemBlock)) {
         return false;
      } else {
         String id = stack.getItem().getUnlocalizedName().toLowerCase();
         Stream<String> var10000 = ALLOWED_BLOCKS.stream();
         return var10000.anyMatch(id::contains);
      }
   }
}
