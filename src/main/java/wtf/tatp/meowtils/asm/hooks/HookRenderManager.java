package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.utility.Freelook;
import wtf.tatp.meowtils.module.utility.Tweaks;

@HookTarget(
   normal = "net/minecraft/client/renderer/entity/RenderManager",
   intermediary = "net/minecraft/unmapped/C_32232284",
   vanilla = "biu"
)
public class HookRenderManager {
   @Inject(
      mcp = "cacheActiveRenderInfo",
      srg = "func_180597_a",
      intermediary = "m_62512441",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/world/World;Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;Lnet/minecraft/client/settings/GameSettings;F)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_23014920;Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_76792751;F)V",
      desVanilla = "(Ladm;Lavn;Lpk;Lpk;Lavh;F)V",
      at = InjectPoint.RETURN,
      passThis = true
   )
   public static void cacheActiveRenderInfo(Object renderManager) {
      Minecraft mc = Minecraft.getMinecraft();
      Tweaks t = (Tweaks)Module.get(Tweaks.class);
      RenderManager renderManagerCast = (RenderManager)renderManager;
      if (Freelook.isActive()) {
         renderManagerCast.playerViewX = Freelook.getPitch();
         renderManagerCast.playerViewY = Freelook.getYaw();
      }

      if (mc.gameSettings.thirdPersonView == 2 && t.enabled && t.fixNametagRotation && !MappingEnvironment.isLunar()) {
         renderManagerCast.playerViewX = -renderManagerCast.playerViewX;
      }

   }
}
