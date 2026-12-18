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

public class FriendlistCommand extends ClientCommand {
   public String getName() {
      return "meowfriend";
   }

   public List<String> getAliases() {
      return Collections.singletonList("mf");
   }

   public void process(String[] args) throws CommandException {
      if (args.length == 0) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /meowfriend <player>");
      } else {
         String playerName;
         if (args[0].equalsIgnoreCase("info")) {
            if (args.length < 2) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /meowfriend info <player>");
            } else {
               playerName = args[1];
               MojangNameToUUID.lookup(playerName, (uuid) -> {
                  if (FriendlistManager.isFriendlisted(uuid)) {
                     Meowtils.addMessage(NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GOLD + " is in your friend list.");
                  } else if (FriendlistManager.isFriendlisted(playerName)) {
                     Meowtils.addMessage(NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GOLD + " is in your friend list.");
                  } else {
                     Meowtils.addMessage(NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.RED + " is not in your friend list.");
                  }

               });
            }
         } else {
            playerName = args[0];
            MojangNameToUUID.lookup(playerName, (uuid) -> {
               if (FriendlistManager.isFriendlisted(uuid)) {
                  Meowtils.addMessage(NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GOLD + " is already in your friend list.");
               } else if (FriendlistManager.isFriendlisted(playerName)) {
                  Meowtils.addMessage(NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GOLD + " is already in your friend list by name.");
               } else if (uuid != null) {
                  FriendlistManager.add(uuid);
                  Meowtils.addMessage(EnumChatFormatting.GOLD + "Added " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GOLD + " to your friend list.");
               } else {
                  FriendlistManager.add(playerName);
                  Meowtils.addMessage(EnumChatFormatting.GOLD + "Added " + EnumChatFormatting.RESET + NameUtil.getTabDisplayName(playerName) + EnumChatFormatting.GOLD + " to your friend list by name.");
               }

            });
         }
      }
   }

   public boolean tabCompleteNames() {
      return true;
   }
}
