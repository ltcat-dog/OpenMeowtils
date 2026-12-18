package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.world.chunk.Chunk;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.bedwars.BedESP;

@HookTarget(
   normal = "net/minecraft/world/chunk/Chunk",
   intermediary = "net/minecraft/unmapped/C_14917579",
   vanilla = "amy"
)
public class HookChunk {
   @Inject(
      mcp = "fillChunk",
      srg = "func_177439_a",
      intermediary = "m_75107034",
      vanilla = "a",
      desNormal = "([BIZ)V",
      desIntermediary = "([BIZ)V",
      desVanilla = "([BIZ)V",
      at = InjectPoint.RETURN,
      passThis = true,
      passArgs = true
   )
   public static void fillChunk(Object chunk, byte[] data, int mask, boolean hasSkyLight) {
      Chunk chunkCast = (Chunk)chunk;
      if (Minecraft.getMinecraft().theWorld.isRemote) {
         if (((BedESP)Module.get(BedESP.class)).enabled) {
            BedESP.updateChunk(chunkCast);
         }
      }
   }
}
