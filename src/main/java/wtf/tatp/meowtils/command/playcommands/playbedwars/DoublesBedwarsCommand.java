package wtf.tatp.meowtils.command.playcommands.playbedwars;

import java.util.Collections;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class DoublesBedwarsCommand extends ClientCommand {
   public String getName() {
      return "2s";
   }

   public List<String> getAliases() {
      return Collections.singletonList("bw2");
   }

   public void process(String[] args) throws CommandException {
      Meowtils.sendCleanMessage("/play bedwars_eight_two");
      Meowtils.addMessage(EnumChatFormatting.GREEN + "Sending you to a " + EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.ITALIC + "doubles bedwars" + EnumChatFormatting.GREEN + " game.");
   }
}
