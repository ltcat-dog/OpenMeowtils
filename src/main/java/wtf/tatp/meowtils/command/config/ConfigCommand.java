package wtf.tatp.meowtils.command.config;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.module.meowtils.Config;
import wtf.tatp.meowtils.util.Util;

public class ConfigCommand extends ClientCommand {
   private static final String LINE;
   private static final String SEPARATOR;

   public String getName() {
      return "config";
   }

   public List<String> getAliases() {
      return Arrays.asList("configs", "meowconfig", "meowconfigs", "meowtilsconfig", "meowtilsconfigs");
   }

   public void process(String[] args) throws CommandException {
      Config c = (Config)Module.get(Config.class);
      if (args.length != 0 && !args[0].equalsIgnoreCase("help")) {
         if (args[0].equalsIgnoreCase("folder")) {
            Util.openFolder(Meowtils.MEOWTILS_CONFIG_DIR, "configs");
         } else if (!args[0].equalsIgnoreCase("select") && !args[0].equalsIgnoreCase("load")) {
            if (args[0].equalsIgnoreCase("create")) {
               if (args.length < 2) {
                  Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /config create <name>");
               } else {
                  c.selectedConfig = args[1].trim();
                  ConfigManager.create(c.selectedConfig, false);
               }
            } else {
               if (args[0].equalsIgnoreCase("copy")) {
                  ConfigManager.create(c.selectedConfig, true);
               }

            }
         } else if (args.length < 2) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Usage: /config select|load <name>");
         } else {
            c.selectedConfig = args[1].trim();
            ConfigManager.reload(c.selectedConfig);
         }
      } else {
         Meowtils.addMessage(LINE);
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/config help" + SEPARATOR + "Shows this message.");
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/config folder" + SEPARATOR + "Opens config folder.");
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/config select|load <name>" + SEPARATOR + "Select config.");
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/config create <name>" + SEPARATOR + "Create config.");
         Meowtils.addMessage(EnumChatFormatting.YELLOW + "/config copy" + SEPARATOR + "Copy current config.");
         Meowtils.addMessage(LINE);
      }
   }

   static {
      LINE = EnumChatFormatting.GRAY.toString() + EnumChatFormatting.STRIKETHROUGH + "--------------------------------";
      SEPARATOR = EnumChatFormatting.DARK_GRAY + " » " + EnumChatFormatting.GRAY;
   }
}
