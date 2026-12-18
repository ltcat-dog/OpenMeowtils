package wtf.tatp.meowtils.util;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.reflect.reflections.ReflectGuiNewChat;

public class ChatCopyUtil {
   public static IChatComponent getHoveredChatLine() {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.ingameGUI == null) {
         return null;
      } else {
         GuiNewChat chat = mc.ingameGUI.getChatGUI();
         if (!chat.getChatOpen()) {
            return null;
         } else {
            List<ChatLine> drawnChatLines = ReflectGuiNewChat.INSTANCE.getDrawnChatLines(chat);
            if (drawnChatLines.isEmpty()) {
               return null;
            } else {
               int scaleFactor = (new ScaledResolution(mc)).getScaleFactor();
               float chatScale = chat.getChatScale();
               int chatX = MathHelper.floor_float((float)(Mouse.getX() / scaleFactor - 3) / chatScale);
               int chatY = MathHelper.floor_float((float)(Mouse.getY() / scaleFactor - 27) / chatScale);
               if (chatX >= 0 && chatY >= 0) {
                  int visibleLines = Math.min(chat.getLineCount(), drawnChatLines.size());
                  int maxWidth = MathHelper.floor_float((float)chat.getChatWidth() / chatScale);
                  int maxHeight = mc.fontRendererObj.FONT_HEIGHT * visibleLines + visibleLines;
                  if (chatX <= maxWidth && chatY < maxHeight) {
                     int lineIndex = chatY / mc.fontRendererObj.FONT_HEIGHT + ReflectGuiNewChat.INSTANCE.getScrollPos(chat);
                     if (lineIndex >= 0 && lineIndex < drawnChatLines.size()) {
                        ChatLine chatLine = (ChatLine)drawnChatLines.get(lineIndex);
                        return chatLine == null ? null : chatLine.getChatComponent();
                     } else {
                        return null;
                     }
                  } else {
                     return null;
                  }
               } else {
                  return null;
               }
            }
         }
      }
   }
}
