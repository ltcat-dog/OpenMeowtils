package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.entity.Entity;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.ModifyVariable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.core.BadgeRenderer;

@HookTarget(
   normal = "net/minecraft/client/renderer/entity/Render",
   intermediary = "net/minecraft/unmapped/C_53593123",
   vanilla = "biv"
)
public class HookRender {
   @Inject(
      mcp = "renderLivingLabel",
      srg = "func_147906_a",
      intermediary = "m_28017159",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/Entity;Ljava/lang/String;DDDI)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_42232651;Ljava/lang/String;DDDI)V",
      desVanilla = "(Lpk;Ljava/lang/String;DDDI)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void renderLivingLabelHead(Object entity, String s, double x, double y, double z, int maxDistance) {
      Entity entityCast = (Entity)entity;
      BadgeRenderer.beginNametag(entityCast);
   }

   @ModifyVariable(
      mcp = "renderLivingLabel",
      srg = "func_147906_a",
      intermediary = "m_28017159",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/Entity;Ljava/lang/String;DDDI)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_42232651;Ljava/lang/String;DDDI)V",
      desVanilla = "(Lpk;Ljava/lang/String;DDDI)V",
      ordinal = 1
   )
   public static String renderLivingLabelText(String s) {
      return BadgeRenderer.nametagText(s);
   }

   @Inject(
      mcp = "renderLivingLabel",
      srg = "func_147906_a",
      intermediary = "m_28017159",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/Entity;Ljava/lang/String;DDDI)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_42232651;Ljava/lang/String;DDDI)V",
      desVanilla = "(Lpk;Ljava/lang/String;DDDI)V",
      at = InjectPoint.RETURN,
      passArgs = true
   )
   public static void renderLivingLabel(Object entity, String str, double x, double y, double z, int maxDistance) {
      Entity entityCast = (Entity)entity;
      BadgeRenderer.renderNametag(entityCast, str, x, y, z, maxDistance);
   }
}
