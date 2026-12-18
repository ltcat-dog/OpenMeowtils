package wtf.tatp.meowtils.command.config.flagmessagecolor;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.antisnipe.AntiCheat;

public class SetFlagMessageColorCommand extends ClientCommand {
   public String getName() {
      return "setflagmessagecolor";
   }

   public void process(String[] args) throws CommandException {
      if (args.length != 2) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /setflagmessagecolor");
      } else {
         String letter = args[0].toLowerCase();
         String colorName = args[1].toUpperCase();

         try {
            AntiCheat a = (AntiCheat)Module.get(AntiCheat.class);
            EnumChatFormatting.valueOf(colorName);
            byte var6 = -1;
            switch(letter.hashCode()) {
            case -934964668:
               if (letter.equals("reason")) {
                  var6 = 0;
               }
               break;
            case 117573:
               if (letter.equals("wdr")) {
                  var6 = 1;
               }
               break;
            case 137407656:
               if (letter.equals("bracket")) {
                  var6 = 2;
               }
            }

            switch(var6) {
            case 0:
               a.componentColor = colorName;
               break;
            case 1:
               a.buttonColor = colorName;
               break;
            case 2:
               a.bracketColor = colorName;
               break;
            default:
               Meowtils.addMessage(EnumChatFormatting.RED + "Invalid letter.");
               return;
            }

            ConfigManager.save();
            Meowtils.addMessage(EnumChatFormatting.GREEN + "Set color for '" + letter.toUpperCase() + "' to " + colorName);
         } catch (IllegalArgumentException var7) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Invalid color name.");
         }

      }
   }
}
