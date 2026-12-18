package wtf.tatp.meowtils.command.extension;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.extension.ExtensionManager;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class ForceReloadCommand extends ClientCommand {
   public String getName() {
      return "forcereload";
   }

   public void process(String[] args) throws CommandException {
      Meowtils.addMessage(EnumChatFormatting.BLUE.toString() + EnumChatFormatting.ITALIC + "Forcing reload..");
      ExtensionManager.reloadHooks();
   }
}
