package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.session.Bedwars;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.module.bedwars.HeightOverlay;

@HookTarget(
   normal = "net/minecraft/block/Block",
   intermediary = "net/minecraft/unmapped/C_81592558",
   vanilla = "afh"
)
public class HookBlock {
   @Inject(
      mcp = "getActualState",
      srg = "func_176221_a",
      intermediary = "m_43334227",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/BlockPos;)Lnet/minecraft/block/state/IBlockState;",
      desIntermediary = "(Lnet/minecraft/unmapped/C_15815210;Lnet/minecraft/unmapped/C_46108969;Lnet/minecraft/unmapped/C_32594356;)Lnet/minecraft/unmapped/C_15815210;",
      desVanilla = "(Lalz;Ladq;Lcj;)Lalz;",
      at = InjectPoint.HEAD,
      passArgs = true,
      passThis = true,
      cancellable = true
   )
   public static void getActualState(Object block, Object iBlockState, Object iBlockAccess, Object blockPos, CallbackInfoReturnable cir) {
      Block blockCast = (Block)block;
      IBlockState iBlockStateCast = (IBlockState)iBlockState;
      BlockPos blockPosCast = (BlockPos)blockPos;
      HeightOverlay h = (HeightOverlay)Module.get(HeightOverlay.class);
      if (h.enabled) {
         if (h.woolOverlay) {
            if (blockCast == Blocks.wool) {
               if (!Server.HYPIXEL.isNotActive()) {
                  if (!Bedwars.GAME.isNotActive()) {
                     if (blockPosCast.getY() >= HeightOverlay.getHeight() - 1) {
                        cir.setReturnValue(iBlockStateCast.withProperty(BlockColored.COLOR, HeightOverlay.getWoolColor()));
                     }

                  }
               }
            }
         }
      }
   }
}
