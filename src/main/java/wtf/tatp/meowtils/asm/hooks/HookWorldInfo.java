package wtf.tatp.meowtils.asm.hooks;

import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.render.TimeChanger;

@HookTarget(
   normal = "net/minecraft/world/storage/WorldInfo",
   intermediary = "net/minecraft/unmapped/C_64676926",
   vanilla = "ato"
)
public class HookWorldInfo {
   @Inject(
      mcp = "getWorldTime",
      srg = "func_76073_f",
      intermediary = "m_04335648",
      vanilla = "g",
      desNormal = "()J",
      desIntermediary = "()J",
      desVanilla = "()J",
      at = InjectPoint.HEAD,
      cancellable = true
   )
   public static void getWorldTime(CallbackInfoReturnable cir) {
      TimeChanger t = (TimeChanger)Module.get(TimeChanger.class);
      if (t.enabled) {
         if (t.realTime) {
            cir.setReturnValue(TimeChanger.getRealTime());
         } else {
            cir.setReturnValue(TimeChanger.toIngameTime((double)t.time));
         }

      }
   }
}
