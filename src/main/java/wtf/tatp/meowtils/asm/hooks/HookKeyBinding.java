package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.settings.KeyBinding;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.KeyInputEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.module.utility.NullMove;
import wtf.tatp.meowtils.reflect.reflections.ReflectKeyBinding;

@HookTarget(
   normal = "net/minecraft/client/settings/KeyBinding",
   intermediary = "net/minecraft/unmapped/C_23708450",
   vanilla = "avb"
)
public class HookKeyBinding {
   @Inject(
      mcp = "isPressed",
      srg = "func_151468_f",
      intermediary = "m_37810647",
      vanilla = "f",
      desNormal = "()Z",
      desIntermediary = "()Z",
      desVanilla = "()Z",
      at = InjectPoint.HEAD,
      passThis = true,
      cancellable = true
   )
   public static void isPressed(Object keyBinding, CallbackInfoReturnable cir) {
      KeyBinding keyBindingCast = (KeyBinding)keyBinding;
      if (ReflectKeyBinding.INSTANCE.getPressTime(keyBindingCast) > 0) {
         KeyInputEvent event = new KeyInputEvent(keyBindingCast);
         EventManager.post(event);
         if (event.isCancelled()) {
            ReflectKeyBinding.INSTANCE.setPressed(keyBindingCast, false);
            ReflectKeyBinding.INSTANCE.setPressTime(keyBindingCast, 0);
            cir.setReturnValue(false);
         }

      }
   }

   @Inject(
      mcp = "isKeyDown",
      srg = "func_151470_d",
      intermediary = "m_70603120",
      vanilla = "d",
      desNormal = "()Z",
      desIntermediary = "()Z",
      desVanilla = "()Z",
      at = InjectPoint.HEAD,
      passThis = true,
      cancellable = true
   )
   public static void isKeyDown(Object keyBinding, CallbackInfoReturnable cir) {
      KeyBinding keyBindingCast = (KeyBinding)keyBinding;
      if (NullMove.shouldOverride()) {
         if (NullMove.isMovementKey(ReflectKeyBinding.INSTANCE.getKeyCode(keyBindingCast))) {
            cir.setReturnValue(NullMove.checkKey(ReflectKeyBinding.INSTANCE.getKeyCode(keyBindingCast), ReflectKeyBinding.INSTANCE.getPressed(keyBindingCast)));
         }
      }
   }

   @Inject(
      mcp = "setKeyBindState",
      srg = "func_74510_a",
      intermediary = "m_57566831",
      vanilla = "a",
      desNormal = "(IZ)V",
      desIntermediary = "(IZ)V",
      desVanilla = "(IZ)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void setKeyBindState(int keyCode, boolean pressed) {
      if (NullMove.shouldOverride()) {
         if (NullMove.isMovementKey(keyCode)) {
            NullMove.updateTime(keyCode, pressed);
         }
      }
   }
}
