package wtf.tatp.meowtils.command.meowtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.command.CommandException;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.manager.lists.BlacklistManager;
import wtf.tatp.meowtils.module.antisnipe.AutoBlacklist;

public class WDRCommand extends ClientCommand {
   public String getName() {
      return "wdr";
   }

   public List<String> getAliases() {
      return Collections.singletonList("watchdogreport");
   }

   public void process(String[] args) throws CommandException {
      if (args.length != 0) {
         AutoBlacklist a = (AutoBlacklist)Module.get(AutoBlacklist.class);
         String msg = String.join(" ", (CharSequence[])Arrays.copyOfRange(args, 0, args.length));
         String reasons = args.length > 1 ? BlacklistManager.formatReasons((String[])Arrays.copyOfRange(args, 1, args.length)) : "cheating";
         String player = args[0];
         Meowtils.sendCleanMessage("/wdr " + msg);
         if (a.forReports && a.whenWdrCommand) {
            AutoBlacklist.blacklistPlayer(player, reasons);
         }
      } else {
         Meowtils.sendCleanMessage("/wdr");
      }

   }
}
