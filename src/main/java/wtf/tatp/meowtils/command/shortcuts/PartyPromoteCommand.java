package wtf.tatp.meowtils.command.shortcuts;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class PartyPromoteCommand extends ClientCommand {
   public String getName() {
      return "pp";
   }

   public void process(String[] args) throws CommandException {
      if (args.length < 1) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /pp <player>");
      } else {
         String playerName = args[0];
         Meowtils.sendCleanMessage("/party promote " + playerName);
      }
   }

   public boolean tabCompleteNames() {
      return true;
   }
}
