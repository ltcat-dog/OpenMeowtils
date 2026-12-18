package wtf.tatp.meowtils.reflect.reflections;

import java.util.List;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectGuiNewChat {
   public static final ReflectGuiNewChat INSTANCE = new ReflectGuiNewChat();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/gui/GuiNewChat", "net/minecraft/unmapped/C_51094326", "avt");
   private final ReflectField drawnChatLines;
   private final ReflectField scrollPos;

   public ReflectGuiNewChat() {
      this.drawnChatLines = this.owner.field("drawnChatLines", "field_146253_i", "f_88224172", "i");
      this.scrollPos = this.owner.field("scrollPos", "field_146250_j", "f_01826520", "j");
   }

   public List<ChatLine> getDrawnChatLines(GuiNewChat guiNewChat) {
      return (List)this.drawnChatLines.getTyped(guiNewChat);
   }

   public int getScrollPos(GuiNewChat guiNewChat) {
      return this.scrollPos.getInt(guiNewChat);
   }
}
