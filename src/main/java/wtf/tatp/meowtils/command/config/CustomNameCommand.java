package wtf.tatp.meowtils.command.config;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.hypixel.AccountHider;

public class CustomNameCommand extends ClientCommand {
   public String getName() {
      return "customname";
   }

   public void process(String[] args) throws CommandException {
      AccountHider a = (AccountHider)Module.get(AccountHider.class);
      if (args.length == 0) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /customname <text>");
      } else {
         a.customName = String.join(" ", args);
         ConfigManager.save();
         Meowtils.addMessage(EnumChatFormatting.GREEN + "Set custom name to: " + EnumChatFormatting.RESET + a.customName);
      }
   }
}
