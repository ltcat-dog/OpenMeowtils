package wtf.tatp.meowtils.asm.hooks;

import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Invoke;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;
import wtf.tatp.meowtils.event.MovementInputUpdateEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/client/entity/EntityPlayerSP",
   intermediary = "net/minecraft/unmapped/C_57778754",
   vanilla = "bew"
)
public class HookEntityPlayerSP {
   @Invoke(
      mcp = "onLivingUpdate",
      srg = "func_70636_d",
      intermediary = "m_11642923",
      vanilla = "m",
      desNormal = "()V",
      desIntermediary = "()V",
      desVanilla = "()V",
      invokeOwnerNormal = "net/minecraft/util/MovementInput",
      invokeOwnerIntermediary = "net/minecraft/unmapped/C_54206210",
      invokeOwnerVanilla = "beu",
      invokeMcp = "updatePlayerMoveState",
      invokeSrg = "func_78898_a",
      invokeIntermediary = "m_81342827",
      invokeVanilla = "a",
      invokeDesNormal = "()V",
      invokeDesIntermediary = "()V",
      invokeDesVanilla = "()V",
      shift = InvokeShift.AFTER
   )
   public static void onLivingUpdate() {
      MovementInputUpdateEvent event = new MovementInputUpdateEvent();
      EventManager.post(event);
   }
}
