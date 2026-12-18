package wtf.tatp.meowtils.handler;

import java.util.Iterator;
import wtf.tatp.meowtils.event.WorldEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.ModuleManager;
import wtf.tatp.meowtils.manager.session.SessionManager;
import wtf.tatp.meowtils.util.TeamUtil;

public class ResetHandler {
   @EventTarget
   public void onWorldLoad(WorldEvent event) {
      if (event.getType() == WorldEvent.Type.LOAD) {
         if (event.getWorld().isRemote) {
            TeamUtil.reset();
            SessionManager.resetStates();
            Iterator var2 = ModuleManager.getModules().iterator();

            while(var2.hasNext()) {
               Module m = (Module)var2.next();
               m.reset();
            }
         }

      }
   }
}
