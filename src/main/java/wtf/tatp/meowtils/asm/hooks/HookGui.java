package wtf.tatp.meowtils.asm.hooks;

import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.core.BadgeRenderer;

@HookTarget(
   normal = "net/minecraft/client/gui/Gui",
   intermediary = "net/minecraft/unmapped/C_29058632",
   vanilla = "avp"
)
public class HookGui {
   @Inject(
      mcp = "drawRect",
      srg = "func_73734_a",
      intermediary = "m_57734177",
      vanilla = "a",
      desNormal = "(IIIII)V",
      desIntermediary = "(IIIII)V",
      desVanilla = "(IIIII)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void drawRect(int left, int top, int right, int bottom, int color) {
      BadgeRenderer.onRect(left, top);
   }
}
