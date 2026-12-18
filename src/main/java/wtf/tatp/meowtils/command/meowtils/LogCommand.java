package wtf.tatp.meowtils.command.meowtils;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class LogCommand extends ClientCommand {
   public String getName() {
      return "meowlog";
   }

   public void process(String[] args) throws CommandException {
      Meowtils.addMessage(EnumChatFormatting.RED + "Log is currently disabled.");
   }
}
