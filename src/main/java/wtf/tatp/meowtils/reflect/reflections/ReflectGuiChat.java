package wtf.tatp.meowtils.reflect.reflections;

import java.util.List;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiTextField;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectGuiChat {
   public static final ReflectGuiChat INSTANCE = new ReflectGuiChat();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/gui/GuiChat", "net/minecraft/unmapped/C_63704535", "awv");
   private final ReflectField inputField;
   private final ReflectField foundPlayerNames;
   private final ReflectField playerNamesFound;
   private final ReflectField autoCompleteIndex;

   public ReflectGuiChat() {
      this.inputField = this.owner.field("inputField", "field_146415_a", "f_48091600", "a");
      this.foundPlayerNames = this.owner.field("foundPlayerNames", "field_146412_t", "f_73116063", "t");
      this.playerNamesFound = this.owner.field("playerNamesFound", "field_146417_i", "f_16072174", "i");
      this.autoCompleteIndex = this.owner.field("autocompleteIndex", "field_146413_s", "f_97198123", "s");
   }

   public GuiTextField getInputField(GuiChat guiChat) {
      return (GuiTextField)this.inputField.getTyped(guiChat);
   }

   public List<String> getFoundPlayerNames(GuiChat guiChat) {
      return (List)this.foundPlayerNames.getTyped(guiChat);
   }

   public void setPlayerNamesFound(GuiChat guiChat, boolean state) {
      this.playerNamesFound.setBoolean(guiChat, state);
   }

   public void setAutoCompleteIndex(GuiChat guiChat, int index) {
      this.autoCompleteIndex.setInt(guiChat, index);
   }
}
