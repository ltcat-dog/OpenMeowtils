package wtf.tatp.meowtils.deprecated;

import net.minecraft.client.Minecraft;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.core.LoadState;

public class DeprecatedAlert {
   private static final String PREFIX;
   private static volatile boolean sent;

   public static void run() throws InterruptedException {
      while(Minecraft.getMinecraft() == null) {
         Thread.sleep(1000L);
      }

      for(Minecraft mc = Minecraft.getMinecraft(); !sent; Thread.sleep(2000L)) {
         if (LoadState.initialized) {
            sent = true;
            return;
         }

         if (mc.thePlayer != null && mc.theWorld != null) {
            mc.addScheduledTask(() -> {
               if (!sent && mc.thePlayer != null && mc.theWorld != null) {
                  ChatComponentText msg = new ChatComponentText(PREFIX + EnumChatFormatting.DARK_PURPLE.toString() + EnumChatFormatting.BOLD + "Meowtils" + EnumChatFormatting.RED + " has been updated, in order to load it on Lunar Client again you will have to re-install. " + EnumChatFormatting.AQUA.toString() + EnumChatFormatting.UNDERLINE + "Installation Guide");
                  msg.setChatStyle(msg.getChatStyle().setChatClickEvent(new ClickEvent(Action.OPEN_URL, "https://docs.meowtils.dev/guides/installation/")));
                  mc.thePlayer.addChatMessage(msg);
                  System.out.println("[Meowtils] Deprecated lunar-agent, you will need to run the installer again in order to load Meowtils on Lunar Client");
                  sent = true;
               }
            });
         }
      }

   }

   static {
      PREFIX = EnumChatFormatting.GRAY + "[" + EnumChatFormatting.BLUE + "M" + EnumChatFormatting.DARK_AQUA + "e" + EnumChatFormatting.AQUA + "o" + EnumChatFormatting.WHITE + "w" + EnumChatFormatting.GRAY + "] " + EnumChatFormatting.RESET;
      sent = false;
   }
}
