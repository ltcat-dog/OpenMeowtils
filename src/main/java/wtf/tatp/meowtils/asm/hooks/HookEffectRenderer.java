package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.util.BlockPos;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.utility.NoParticles;

@HookTarget(
   normal = "net/minecraft/client/particle/EffectRenderer",
   intermediary = "net/minecraft/unmapped/C_16190149",
   vanilla = "bec"
)
public class HookEffectRenderer {
   @Inject(
      mcp = "addBlockHitEffects",
      srg = "func_180532_a",
      intermediary = "m_96196664",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/EnumFacing;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;)V",
      desVanilla = "(Lcj;Lcq;)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void addBlockHitEffects(Object blockPos, Object enumFacing, CallbackInfo ci) {
      BlockPos blockPosCast = (BlockPos)blockPos;
      NoParticles n = (NoParticles)Module.get(NoParticles.class);
      if (n.enabled && n.removeBreak && !NoParticles.isRedstoneBlock(blockPosCast)) {
         ci.setCancelled(true);
      }

   }

   @Inject(
      mcp = "addBlockDestroyEffects",
      srg = "func_180533_a",
      intermediary = "m_80935546",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_15815210;)V",
      desVanilla = "(Lcj;Lalz;)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void addBlockDestroyEffects(Object blockPos, Object iBlockState, CallbackInfo ci) {
      BlockPos blockPosCast = (BlockPos)blockPos;
      NoParticles n = (NoParticles)Module.get(NoParticles.class);
      if (n.enabled && n.removeBreak && !NoParticles.isRedstoneBlock(blockPosCast)) {
         ci.setCancelled(true);
      }

   }
}
