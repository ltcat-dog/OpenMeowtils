package wtf.tatp.meowtils.command.meowtils;

import java.util.Collections;
import java.util.List;
import net.minecraft.command.CommandException;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.handler.command.ClientCommand;
import wtf.tatp.meowtils.util.Util;

public class MeowtilsFolderCommand extends ClientCommand {
   public String getName() {
      return "meowtilsfolder";
   }

   public List<String> getAliases() {
      return Collections.singletonList("meowfolder");
   }

   public void process(String[] args) throws CommandException {
      Util.openFolder(Meowtils.MEOWTILS_DIR, "Meowtils");
   }
}
