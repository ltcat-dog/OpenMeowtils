package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.RenderPlayerEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/client/renderer/entity/RenderPlayer",
   intermediary = "net/minecraft/unmapped/C_34859172",
   vanilla = "bln"
)
public class HookRenderPlayer {
   @Inject(
      mcp = "doRender",
      srg = "func_76986_a",
      intermediary = "m_69546567",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_23527099;DDDFF)V",
      desVanilla = "(Lbet;DDDFF)V",
      at = InjectPoint.HEAD,
      passThis = true,
      passArgs = true
   )
   public static void doRenderHead(Object renderPlayer, Object abstractClientPlayer, double x, double y, double z, float yaw, float partialTicks) {
      RenderPlayer renderPlayerCast = (RenderPlayer)renderPlayer;
      AbstractClientPlayer abstractClientPlayerCast = (AbstractClientPlayer)abstractClientPlayer;
      RenderPlayerEvent event = new RenderPlayerEvent(renderPlayerCast, abstractClientPlayerCast, x, y, z, yaw, partialTicks, RenderPlayerEvent.Stage.PRE);
      EventManager.post(event);
   }

   @Inject(
      mcp = "doRender",
      srg = "func_76986_a",
      intermediary = "m_69546567",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_23527099;DDDFF)V",
      desVanilla = "(Lbet;DDDFF)V",
      at = InjectPoint.RETURN,
      passThis = true,
      passArgs = true
   )
   public static void doRenderReturn(Object renderPlayer, Object abstractClientPlayer, double x, double y, double z, float yaw, float partialTicks) {
      RenderPlayer renderPlayerCast = (RenderPlayer)renderPlayer;
      AbstractClientPlayer abstractClientPlayerCast = (AbstractClientPlayer)abstractClientPlayer;
      RenderPlayerEvent event = new RenderPlayerEvent(renderPlayerCast, abstractClientPlayerCast, x, y, z, yaw, partialTicks, RenderPlayerEvent.Stage.POST);
      EventManager.post(event);
   }
}
