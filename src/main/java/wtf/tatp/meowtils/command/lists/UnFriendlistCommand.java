package wtf.tatp.meowtils.command.lists;

import java.util.Collections;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.manager.lists.FriendlistManager;
import wtf.tatp.meowtils.util.MojangNameToUUID;
import wtf.tatp.meowtils.util.NameUtil;

public class UnFriendlistCommand extends ClientCommand {
   public String getName() {
      return "meowunfriend";
   }

   public List<String> getAliases() {
      return Collections.singletonList("muf");
   }

   public void process(String[] args) throws CommandException {
      if (args.length < 1) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /meowunfriend <player>");
      } else {
         String playerName = args[0];
         MojangNameToUUID.lookup(playerName, (uuid) -> {
            if (FriendlistManager.isFriendlisted(uuid)) {
               FriendlistManager.remove(uuid);
               Meowtils.addMessage(EnumChatFormatting.GRAY + "Removed " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GRAY + " from your friend list.");
            } else if (FriendlistManager.isFriendlisted(playerName)) {
               FriendlistManager.remove(playerName);
               Meowtils.addMessage(EnumChatFormatting.GRAY + "Removed " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GRAY + " from your friend list.");
            } else {
               Meowtils.addMessage(NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.RED + " is not in your friend list.");
            }

         });
      }
   }

   public boolean tabCompleteNames() {
      return true;
   }
}
