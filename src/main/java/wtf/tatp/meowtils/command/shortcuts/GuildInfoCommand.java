package wtf.tatp.meowtils.command.shortcuts;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class GuildInfoCommand extends ClientCommand {
   public String getName() {
      return "gi";
   }

   public void process(String[] args) throws CommandException {
      if (args.length < 1) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /gi <player>");
      } else {
         String playerName = args[0];
         Meowtils.sendCleanMessage("/guild info " + playerName);
      }
   }

   public boolean tabCompleteNames() {
      return true;
   }
}
