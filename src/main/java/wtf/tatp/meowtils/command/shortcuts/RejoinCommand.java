package wtf.tatp.meowtils.command.shortcuts;

import net.minecraft.command.CommandException;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class RejoinCommand extends ClientCommand {
   public String getName() {
      return "rj";
   }

   public void process(String[] args) throws CommandException {
      Meowtils.sendCleanMessage("/rejoin");
   }
}
