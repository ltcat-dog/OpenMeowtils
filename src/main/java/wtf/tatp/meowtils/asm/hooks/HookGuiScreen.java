package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.event.GuiScrollEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.module.meowtils.Settings;
import wtf.tatp.meowtils.util.ChatCopyUtil;

@HookTarget(
   normal = "net/minecraft/client/gui/GuiScreen",
   intermediary = "net/minecraft/unmapped/C_85740840",
   vanilla = "axu"
)
public class HookGuiScreen {
   @Inject(
      mcp = "mouseClicked",
      srg = "func_73864_a",
      intermediary = "m_23755539",
      vanilla = "a",
      desNormal = "(III)V",
      desIntermediary = "(III)V",
      desVanilla = "(III)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void mouseClicked(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
      if (mouseButton == 1) {
         if (((Settings)Module.get(Settings.class)).copyChat) {
            if (MappingEnvironment.isLunar()) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Copy chat is not supported on " + EnumChatFormatting.AQUA + "Lunar Client" + EnumChatFormatting.RED + ", instead use the provided chat mod.");
            } else {
               IChatComponent chatLine = ChatCopyUtil.getHoveredChatLine();
               if (chatLine == null) {
                  return;
               }

               String text = EnumChatFormatting.getTextWithoutFormattingCodes(chatLine.getFormattedText());
               if (text == null) {
                  text = chatLine.getUnformattedText();
               }

               if (text == null || text.trim().isEmpty()) {
                  return;
               }

               GuiScreen.setClipboardString(text.trim());
               if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
                  Meowtils.addMessage("Copied message.");
               }

               if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
                  NotificationManager.show("Meowtils", "Copied chat message", NotificationManager.Type.INFO, 1500L);
               }

               ci.setCancelled(true);
            }

         }
      }
   }

   @Inject(
      mcp = "handleMouseInput",
      srg = "func_146274_d",
      intermediary = "m_29921564",
      vanilla = "k",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      at = InjectPoint.HEAD,
      passThis = true
   )
   public static void handleMouseInput(Object guiScreen) {
      GuiScreen guiScreenCast = (GuiScreen)guiScreen;
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         EventManager.post(new GuiScrollEvent(guiScreenCast, wheel));
      }
   }
}
