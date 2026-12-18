package wtf.tatp.meowtils.command.shortcuts;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.meowtils.Settings;

public class ShoutCommand extends ClientCommand {
   public String getName() {
      return "sh";
   }

   public void process(String[] args) throws CommandException {
      if (args.length < 1) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /sh <msg>");
      } else {
         String shoutMessage = String.join(" ", args);
         if (!((Settings)Module.get(Settings.class)).shoutCooldown) {
            Meowtils.sendCleanMessage("/shout " + shoutMessage);
         } else {
            if (System.currentTimeMillis() - Settings.lastShout >= 60000L) {
               Meowtils.sendCleanMessage("/shout " + shoutMessage);
            } else if (Settings.shoutTimeLeft >= 1) {
               Meowtils.addMessage(EnumChatFormatting.BOLD + "Shout cooldown ends in " + EnumChatFormatting.RED.toString() + EnumChatFormatting.BOLD + Settings.shoutTimeLeft + EnumChatFormatting.WHITE.toString() + EnumChatFormatting.BOLD + " seconds!");
            } else {
               Meowtils.sendCleanMessage("/shout " + shoutMessage);
            }

         }
      }
   }

   public boolean tabCompleteNames() {
      return true;
   }
}
