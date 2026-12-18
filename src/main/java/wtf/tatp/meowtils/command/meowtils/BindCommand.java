package wtf.tatp.meowtils.command.meowtils;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.BindHandler;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.meowtils.GUI;

public class BindCommand extends ClientCommand {
   public String getName() {
      return "bind";
   }

   public void process(String[] args) throws CommandException {
      if (args.length == 0) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /bind <key>");
      } else {
         String key = String.join(" ", args);
         String normalized = key.trim().toUpperCase().replace(" ", "").replace("_", "");
         if (!normalized.matches("M[123]") && !normalized.matches("MOUSE[123]")) {
            int keyCode = BindHandler.parse(key);
            if (keyCode == 0) {
               Meowtils.addMessage(EnumChatFormatting.RED + "Unknown key: " + key);
            } else {
               try {
                  ((GUI)Module.get(GUI.class)).key = keyCode;
                  ConfigManager.save();
                  Meowtils.addMessage("Set key to: " + EnumChatFormatting.YELLOW.toString() + EnumChatFormatting.ITALIC + BindHandler.getName(keyCode));
               } catch (Exception var6) {
                  var6.printStackTrace();
                  Meowtils.addMessage(EnumChatFormatting.RED + "Error while attempting to set bind.");
               }

            }
         } else {
            Meowtils.addMessage(EnumChatFormatting.RED + "Left/right/middle click cannot be used as binds.");
         }
      }
   }
}
