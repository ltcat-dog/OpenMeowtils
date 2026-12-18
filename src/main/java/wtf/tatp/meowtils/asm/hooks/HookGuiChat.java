package wtf.tatp.meowtils.asm.hooks;

import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.handler.command.CommandHandler;
import wtf.tatp.meowtils.reflect.reflections.ReflectGuiChat;

@HookTarget(
   normal = "net/minecraft/client/gui/GuiChat",
   intermediary = "net/minecraft/unmapped/C_63704535",
   vanilla = "awv"
)
public class HookGuiChat {
   private static String lastTyped = "";

   @Inject(
      mcp = "sendAutocompleteRequest",
      srg = "func_146405_a",
      intermediary = "m_63691428",
      vanilla = "a",
      desNormal = "(Ljava/lang/String;Ljava/lang/String;)V",
      desIntermediary = "(Ljava/lang/String;Ljava/lang/String;)V",
      desVanilla = "(Ljava/lang/String;Ljava/lang/String;)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      passThis = true,
      cancellable = true
   )
   public static void sendAutocompleteRequest(Object guiChat, String string, String string2, CallbackInfo ci) {
      GuiChat guiChatCast = (GuiChat)guiChat;
      String text = ReflectGuiChat.INSTANCE.getInputField(guiChatCast).getText();
      if (text.startsWith("/")) {
         String[] parts = text.substring(1).split(" ", 2);
         ClientCommand command = CommandHandler.getCommand(parts[0]);
         if (command != null) {
            if (!command.tabCompleteNames()) {
               ci.setCancelled(true);
            }

            NetHandlerPlayClient netHandler = Minecraft.getMinecraft().getNetHandler();
            if (netHandler != null) {
               String beforeCursor = text.substring(0, ReflectGuiChat.INSTANCE.getInputField(guiChatCast).getCursorPosition());
               String[] args = beforeCursor.substring(1).split(" ", -1);
               if (args.length >= 2) {
                  ci.setCancelled(true);
                  String typed = args[args.length - 1].toLowerCase();
                  if (!typed.equals(lastTyped)) {
                     ReflectGuiChat.INSTANCE.setPlayerNamesFound(guiChatCast, false);
                     ReflectGuiChat.INSTANCE.setAutoCompleteIndex(guiChatCast, 0);
                     ReflectGuiChat.INSTANCE.getFoundPlayerNames(guiChatCast).clear();
                  }

                  lastTyped = typed;
                  Iterator var12 = netHandler.getPlayerInfoMap().iterator();

                  while(var12.hasNext()) {
                     NetworkPlayerInfo info = (NetworkPlayerInfo)var12.next();
                     String name = info.getGameProfile().getName();
                     if (name.toLowerCase().startsWith(typed)) {
                        ReflectGuiChat.INSTANCE.getFoundPlayerNames(guiChatCast).add(name);
                     }
                  }

                  if (!ReflectGuiChat.INSTANCE.getFoundPlayerNames(guiChatCast).isEmpty()) {
                     ReflectGuiChat.INSTANCE.setPlayerNamesFound(guiChatCast, true);
                  }

               }
            }
         }
      }
   }
}
