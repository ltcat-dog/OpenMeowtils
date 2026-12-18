package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.core.BadgeRenderer;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.utility.Tweaks;

@HookTarget(
   normal = "net/minecraft/client/renderer/entity/RendererLivingEntity",
   intermediary = "net/minecraft/unmapped/C_71252617",
   vanilla = "bjl"
)
public class HookRenderLivingEntity {
   @Inject(
      mcp = "canRenderName",
      srg = "func_177070_b",
      intermediary = "m_00180693",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/EntityLivingBase;)Z",
      desIntermediary = "(Lnet/minecraft/unmapped/C_74425583;)Z",
      desVanilla = "(Lpr;)Z",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void canRenderNameHead(Object entityLivingBase, CallbackInfoReturnable cir) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc != null && mc.thePlayer != null) {
         Tweaks t = (Tweaks)Module.get(Tweaks.class);
         EntityLivingBase entity = (EntityLivingBase)entityLivingBase;
         if (entity == mc.thePlayer && !entity.isInvisible() && t.enabled && t.ownNametag) {
            cir.setReturnValue(true);
         }

      }
   }

   @Inject(
      mcp = "renderName",
      srg = "func_177067_a",
      intermediary = "m_57999929",
      vanilla = "b",
      desNormal = "(Lnet/minecraft/entity/EntityLivingBase;DDD)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_74425583;DDD)V",
      desVanilla = "(Lpr;DDD)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void renderNameHead(Object entityLivingBase, double x, double y, double z) {
      BadgeRenderer.beginSneakName((Entity)entityLivingBase);
   }

   @Inject(
      mcp = "renderName",
      srg = "func_177067_a",
      intermediary = "m_57999929",
      vanilla = "b",
      desNormal = "(Lnet/minecraft/entity/EntityLivingBase;DDD)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_74425583;DDD)V",
      desVanilla = "(Lpr;DDD)V",
      at = InjectPoint.RETURN
   )
   public static void renderNameReturn() {
      BadgeRenderer.endSneakName();
   }
}
