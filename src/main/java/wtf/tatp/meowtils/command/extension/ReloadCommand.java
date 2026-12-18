package wtf.tatp.meowtils.command.extension;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.extension.ExtensionManager;
import wtf.tatp.meowtils.handler.command.ClientCommand;

public class ReloadCommand extends ClientCommand {
   public String getName() {
      return "reload";
   }

   public List<String> getAliases() {
      return Arrays.asList("reloadextensions", "reloadextension");
   }

   public void process(String[] args) throws CommandException {
      if (args.length > 0 && args[0].equalsIgnoreCase("hooks")) {
         ExtensionManager.reloadHooks();
      } else {
         Meowtils.addMessage("Reloading extensions...");

         try {
            ExtensionManager.reload();
         } catch (Throwable var3) {
            Meowtils.error("Extension reload failed: " + var3.getMessage());
            Meowtils.addMessage(EnumChatFormatting.RED + "An error occurred while reloading extensions.");
            var3.printStackTrace();
         }

      }
   }
}
