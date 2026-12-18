package wtf.tatp.meowtils.command.config.autogg;

import java.util.Arrays;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.hypixel.AutoGG;

public class AutoGlCommand extends ClientCommand {
   private static final String LINE;
   private static final String SEPARATOR;

   public String getName() {
      return "autogl";
   }

   public void process(String[] args) throws CommandException {
      if (args.length == 0) {
         Meowtils.addMessage(LINE);
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/autogl add <msg>" + SEPARATOR + "Add message to list");
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/autogl remove <msg>" + SEPARATOR + "Remove message from list");
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/autogl list" + SEPARATOR + "List all messages");
         Meowtils.addMessage(LINE);
      } else {
         String msg;
         if (args[0].equalsIgnoreCase("add")) {
            if (args.length < 2) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /autogl add <msg>");
               return;
            }

            msg = String.join(" ", (CharSequence[])Arrays.copyOfRange(args, 1, args.length));
            if (AutoGG.hasGlMessage(msg)) {
               Meowtils.addMessage(msg + EnumChatFormatting.GREEN + " is already added.");
               return;
            }

            AutoGG.addGlMessage(msg);
            Meowtils.addMessage(EnumChatFormatting.GREEN + "Added " + EnumChatFormatting.WHITE + msg + EnumChatFormatting.GREEN + " to the list.");
         }

         if (args[0].equalsIgnoreCase("remove")) {
            if (args.length < 2) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /autogl remove <msg>");
               return;
            }

            msg = String.join(" ", (CharSequence[])Arrays.copyOfRange(args, 1, args.length));
            if (!AutoGG.hasGlMessage(msg)) {
               Meowtils.addMessage(msg + EnumChatFormatting.RED + " is not in the list.");
               return;
            }

            AutoGG.removeGlMessage(msg);
            Meowtils.addMessage(EnumChatFormatting.RED + "Removed " + EnumChatFormatting.WHITE + msg + EnumChatFormatting.RED + " from the list.");
         }

         if (args[0].equalsIgnoreCase("list")) {
            Meowtils.addMessage(LINE);
            AutoGG.showGlMessages();
            Meowtils.addMessage(LINE);
         }

      }
   }

   static {
      LINE = EnumChatFormatting.GRAY.toString() + EnumChatFormatting.STRIKETHROUGH + "--------------------------------";
      SEPARATOR = EnumChatFormatting.DARK_GRAY + " » " + EnumChatFormatting.GRAY;
   }
}
