package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.AttackEntityEvent;
import wtf.tatp.meowtils.event.PlayerInteractEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/client/multiplayer/PlayerControllerMP",
   intermediary = "net/minecraft/unmapped/C_34267874",
   vanilla = "bda"
)
public class HookPlayerControllerMP {
   @Inject(
      mcp = "attackEntity",
      srg = "func_78764_a",
      intermediary = "m_41462154",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_40996800;Lnet/minecraft/unmapped/C_42232651;)V",
      desVanilla = "(Lwn;Lpk;)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void attackEntity(Object entityPlayer, Object entity) {
      EntityPlayer entityPlayerCast = (EntityPlayer)entityPlayer;
      Entity entityCast = (Entity)entity;
      AttackEntityEvent event = new AttackEntityEvent(entityPlayerCast, entityCast);
      EventManager.post(event);
   }

   @Inject(
      mcp = "onPlayerRightClick",
      srg = "func_178890_a",
      intermediary = "m_10759796",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/client/entity/EntityPlayerSP;Lnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/EnumFacing;Lnet/minecraft/util/Vec3;)Z",
      desIntermediary = "(Lnet/minecraft/unmapped/C_57778754;Lnet/minecraft/unmapped/C_34399650;Lnet/minecraft/unmapped/C_88708284;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;Lnet/minecraft/unmapped/C_94584382;)Z",
      desVanilla = "(Lbew;Lbdb;Lzx;Lcj;Lcq;Laui;)Z",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void onPlayerRightClick(Object entityPlayerSP, Object worldClient, Object itemStack, Object blockPos, Object enumFacing, Object vec3) {
      EntityPlayerSP entityPlayerSPCast = (EntityPlayerSP)entityPlayerSP;
      WorldClient worldClientCast = (WorldClient)worldClient;
      BlockPos blockPosCast = (BlockPos)blockPos;
      EnumFacing enumFacingCast = (EnumFacing)enumFacing;
      PlayerInteractEvent event = new PlayerInteractEvent(entityPlayerSPCast, worldClientCast, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, blockPosCast, enumFacingCast);
      EventManager.post(event);
   }

   @Inject(
      mcp = "clickBlock",
      srg = "func_180511_b",
      intermediary = "m_60676490",
      vanilla = "b",
      desNormal = "(Lnet/minecraft/util/BlockPos;Lnet/minecraft/util/EnumFacing;)Z",
      desIntermediary = "(Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;)Z",
      desVanilla = "(Lcj;Lcq;)Z",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void clickBlock(Object blockPos, Object enumFacing) {
      Minecraft mc = Minecraft.getMinecraft();
      BlockPos blockPosCast = (BlockPos)blockPos;
      EnumFacing enumFacingCast = (EnumFacing)enumFacing;
      EntityPlayerSP player = mc.thePlayer;
      WorldClient world = mc.theWorld;
      PlayerInteractEvent event = new PlayerInteractEvent(player, world, PlayerInteractEvent.Action.LEFT_CLICK_BLOCK, blockPosCast, enumFacingCast);
      EventManager.post(event);
   }
}
