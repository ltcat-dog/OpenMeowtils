package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.util.fixes.ResourceExploitFix;

@HookTarget(
   normal = "net/minecraft/client/network/NetHandlerPlayClient",
   intermediary = "net/minecraft/unmapped/C_88014908",
   vanilla = "bcy"
)
public class HookNetHandlerPlayClient {
   @Inject(
      mcp = "handleResourcePack",
      srg = "func_175095_a",
      intermediary = "m_87672889",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/network/play/server/S48PacketResourcePackSend;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_89996999;)V",
      desVanilla = "(Lhd;)V",
      at = InjectPoint.HEAD,
      passThis = true,
      passArgs = true,
      cancellable = true
   )
   public static void handleResourcePack(Object netHandlerPlayClient, Object s48PacketResourcePackSend, CallbackInfo ci) {
      NetHandlerPlayClient netHandlerPlayClientCast = (NetHandlerPlayClient)netHandlerPlayClient;
      S48PacketResourcePackSend s48PacketResourcePackSendCast = (S48PacketResourcePackSend)s48PacketResourcePackSend;
      if (!ResourceExploitFix.isValid(s48PacketResourcePackSendCast, netHandlerPlayClientCast)) {
         ci.setCancelled(true);
      }

   }
}
