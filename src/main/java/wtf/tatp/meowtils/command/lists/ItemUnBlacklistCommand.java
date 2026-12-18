package wtf.tatp.meowtils.command.lists;

import java.util.Collections;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.skywars.ItemHighlight;

public class ItemUnBlacklistCommand extends ClientCommand {
   public String getName() {
      return "itemunblacklist";
   }

   public List<String> getAliases() {
      return Collections.singletonList("itemubl");
   }

   public void process(String[] args) throws CommandException {
      if (args.length < 1) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /itemunblacklist <example_item>");
      } else {
         String item = args[0];
         if (!ItemHighlight.isBlacklisted(item)) {
            Meowtils.addMessage(EnumChatFormatting.GRAY + "This item is not " + EnumChatFormatting.DARK_RED + "blacklisted" + EnumChatFormatting.GRAY + "!");
         } else {
            ItemHighlight.removeBlacklistItem(item);
            Meowtils.addMessage(EnumChatFormatting.RED + "Removed " + EnumChatFormatting.WHITE.toString() + EnumChatFormatting.ITALIC + item + EnumChatFormatting.RED + " from the item " + EnumChatFormatting.DARK_RED + "blacklist" + EnumChatFormatting.RED + "!");
         }
      }
   }
}
