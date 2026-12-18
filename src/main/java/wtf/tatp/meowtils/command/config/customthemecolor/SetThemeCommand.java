package wtf.tatp.meowtils.command.config.customthemecolor;

import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.meowtils.Settings;

public class SetThemeCommand extends ClientCommand {
   public String getName() {
      return "settheme";
   }

   public void process(String[] args) throws CommandException {
      if (args.length != 2) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /settheme <m|e|o|w> <COLOR_NAME>");
      } else {
         String letter = args[0].toLowerCase();
         String colorName = args[1].toUpperCase();

         try {
            Settings s = (Settings)Module.get(Settings.class);
            EnumChatFormatting.valueOf(colorName);
            byte var6 = -1;
            switch(letter.hashCode()) {
            case 91:
               if (letter.equals("[")) {
                  var6 = 4;
               }
               break;
            case 93:
               if (letter.equals("]")) {
                  var6 = 5;
               }
               break;
            case 101:
               if (letter.equals("e")) {
                  var6 = 1;
               }
               break;
            case 109:
               if (letter.equals("m")) {
                  var6 = 0;
               }
               break;
            case 111:
               if (letter.equals("o")) {
                  var6 = 2;
               }
               break;
            case 119:
               if (letter.equals("w")) {
                  var6 = 3;
               }
               break;
            case 187:
               if (letter.equals("»")) {
                  var6 = 6;
               }
            }

            switch(var6) {
            case 0:
               s.themeM = colorName;
               break;
            case 1:
               s.themeE = colorName;
               break;
            case 2:
               s.themeO = colorName;
               break;
            case 3:
               s.themeW = colorName;
               break;
            case 4:
               s.themeFirstBracket = colorName;
               break;
            case 5:
               s.themeSecondBracket = colorName;
               break;
            case 6:
               s.themeArrow = colorName;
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
