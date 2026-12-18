package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.entity.player.EntityPlayer;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.module.utility.Freelook;

@HookTarget(
   normal = "net/minecraft/client/renderer/ActiveRenderInfo",
   intermediary = "net/minecraft/unmapped/C_93577926",
   vanilla = "auz"
)
public class HookActiveRenderInfo {
   private static float originalYaw;
   private static float originalPitch;

   @Inject(
      mcp = "updateRenderInfo",
      srg = "func_74583_a",
      intermediary = "m_15661785",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/player/EntityPlayer;Z)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_40996800;Z)V",
      desVanilla = "(Lwn;Z)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void updateRenderInfoHead(Object entityPlayer, boolean isThirdPerson) {
      EntityPlayer player = (EntityPlayer)entityPlayer;
      if (Freelook.isActive()) {
         originalYaw = player.rotationYaw;
         originalPitch = player.rotationPitch;
         player.rotationYaw = Freelook.getYaw();
         player.rotationPitch = Freelook.getPitch();
      }

   }

   @Inject(
      mcp = "updateRenderInfo",
      srg = "func_74583_a",
      intermediary = "m_15661785",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/player/EntityPlayer;Z)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_40996800;Z)V",
      desVanilla = "(Lwn;Z)V",
      at = InjectPoint.RETURN,
      passArgs = true
   )
   public static void updateRenderInfoReturn(Object entityPlayer, boolean isThirdPerson) {
      EntityPlayer player = (EntityPlayer)entityPlayer;
      if (Freelook.isActive()) {
         player.rotationYaw = originalYaw;
         player.rotationPitch = originalPitch;
      }

   }
}
