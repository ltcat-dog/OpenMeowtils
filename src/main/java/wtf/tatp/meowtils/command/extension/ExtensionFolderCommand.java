package wtf.tatp.meowtils.command.extension;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.util.Util;

public class ExtensionFolderCommand extends ClientCommand {
   public String getName() {
      return "extension";
   }

   public List<String> getAliases() {
      return Arrays.asList("extensions", "extensionfolder");
   }

   public void process(String[] args) throws CommandException {
      if (!ConfigManager.globalConfig.extensionWarning) {
         Meowtils.addMessage(EnumChatFormatting.RED.toString() + EnumChatFormatting.BOLD + "ONLY USE EXTENSIONS FROM TRUSTED SOURCES!");
         ConfigManager.globalConfig.extensionWarning = true;
         ConfigManager.saveGlobal();
      }

      Util.openFolder(Meowtils.EXTENSION_DIR, "extension");
   }
}
