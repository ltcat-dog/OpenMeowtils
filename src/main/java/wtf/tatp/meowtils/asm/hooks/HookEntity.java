package wtf.tatp.meowtils.asm.hooks;

import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.module.utility.Freelook;

@HookTarget(
   normal = "net/minecraft/entity/Entity",
   intermediary = "net/minecraft/unmapped/C_42232651",
   vanilla = "pk"
)
public class HookEntity {
   @Inject(
      mcp = "setAngles",
      srg = "func_70082_c",
      intermediary = "m_74052865",
      vanilla = "c",
      desNormal = "(FF)V",
      desIntermediary = "(FF)V",
      desVanilla = "(FF)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void setAngles(float yaw, float pitch, CallbackInfo ci) {
      if (Freelook.isActive()) {
         Freelook.applyDelta(yaw, pitch);
         ci.setCancelled(true);
      }

   }
}
