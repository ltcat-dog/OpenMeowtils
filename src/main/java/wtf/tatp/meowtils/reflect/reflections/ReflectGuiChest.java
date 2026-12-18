package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.inventory.IInventory;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectGuiChest {
   public static final ReflectGuiChest INSTANCE = new ReflectGuiChest();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/gui/inventory/GuiChest", "net/minecraft/unmapped/C_80147496", "ayr");
   private final ReflectField lowerChestInventory;

   public ReflectGuiChest() {
      this.lowerChestInventory = this.owner.field("lowerChestInventory", "field_147015_w", "f_31745499", "w");
   }

   public IInventory getLowerChestInventory(GuiChest guiChest) {
      return (IInventory)this.lowerChestInventory.getTyped(guiChest);
   }
}
