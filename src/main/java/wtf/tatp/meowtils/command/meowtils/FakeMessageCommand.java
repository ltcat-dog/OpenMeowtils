package wtf.tatp.meowtils.command.meowtils;

import java.util.Collections;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.util.ColorUtil;

public class FakeMessageCommand extends ClientCommand {
   public String getName() {
      return "fakemessage";
   }

   public List<String> getAliases() {
      return Collections.singletonList("fakemsg");
   }

   public void process(String[] args) throws CommandException {
      if (args.length < 1) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /fakemessage <msg>");
      } else {
         Meowtils.addCleanMessage(ColorUtil.convertFormatting(String.join(" ", args)));
      }
   }

   public boolean tabCompleteNames() {
      return true;
   }
}
