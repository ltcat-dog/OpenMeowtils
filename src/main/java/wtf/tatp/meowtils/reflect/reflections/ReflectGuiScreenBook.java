package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.item.ItemStack;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectGuiScreenBook {
   public static final ReflectGuiScreenBook INSTANCE = new ReflectGuiScreenBook();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/gui/GuiScreenBook", "net/minecraft/unmapped/C_88380901", "ayo");
   private final ReflectField bookObj;

   public ReflectGuiScreenBook() {
      this.bookObj = this.owner.field("bookObj", "field_146474_h", "f_34353069", "h");
   }

   public ItemStack getBookObj(GuiScreenBook guiScreenBook) {
      return (ItemStack)this.bookObj.getTyped(guiScreenBook);
   }
}
