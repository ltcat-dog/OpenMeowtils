package wtf.tatp.meowtils.command.config;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.meowtils.Settings;

public class ApiKeyCommand extends ClientCommand {
   public String getName() {
      return "meowapi";
   }

   public List<String> getAliases() {
      return Arrays.asList("meowapikey", "meowtilsapi");
   }

   public void process(String[] args) throws CommandException {
      if (args.length == 0) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /meowapi <key>");
      } else {
         ((Settings)Module.get(Settings.class)).hypixelApiKey = String.join(" ", args);
         ConfigManager.save();
         Meowtils.addMessage("Set Hypixel API key.");
      }
   }
}
