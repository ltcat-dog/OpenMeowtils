package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.bedwars.BedESP;

@HookTarget(
   normal = "net/minecraft/world/World",
   intermediary = "net/minecraft/unmapped/C_64041439",
   vanilla = "adm"
)
public class HookWorld {
   @Inject(
      mcp = "setBlockState",
      srg = "func_180501_a",
      intermediary = "m_38188749",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
      desIntermediary = "(Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_15815210;I)Z",
      desVanilla = "(Lcj;Lalz;I)Z",
      at = InjectPoint.HEAD,
      passThis = true,
      passArgs = true
   )
   public static void setBlockState(Object world, Object blockPos, Object iBlockState, int flags) {
      World worldCast = (World)world;
      BlockPos blockPosCast = (BlockPos)blockPos;
      IBlockState iBlockStateCast = (IBlockState)iBlockState;
      if (worldCast.isRemote) {
         if (Minecraft.getMinecraft().theWorld != null) {
            if (((BedESP)Module.get(BedESP.class)).enabled) {
               BedESP.updateBlocks(blockPosCast, iBlockStateCast);
            }
         }
      }
   }
}
