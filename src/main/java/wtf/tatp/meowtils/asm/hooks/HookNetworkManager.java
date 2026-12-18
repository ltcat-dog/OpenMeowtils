package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.SendPacketEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.handler.LatencyHandler;

@HookTarget(
   normal = "net/minecraft/network/NetworkManager",
   intermediary = "net/minecraft/unmapped/C_05587068",
   vanilla = "ek"
)
public class HookNetworkManager {
   @Inject(
      mcp = "sendPacket",
      srg = "func_179290_a",
      intermediary = "m_48086380",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/network/Packet;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_03562565;)V",
      desVanilla = "(Lff;)V",
      at = InjectPoint.HEAD,
      passArgs = true,
      cancellable = true
   )
   public static void onSendPacket(Object packet, CallbackInfo ci) {
      try {
         SendPacketEvent event = new SendPacketEvent((Packet)packet);
         EventManager.post(event);
         if (event.isCancelled()) {
            ci.setCancelled(true);
         }
      } catch (Throwable var3) {
         Meowtils.error("Error while posting SendPacketEvent: " + var3);
      }

   }

   @Inject(
      mcp = "channelRead0",
      srg = "channelRead0",
      intermediary = "channelRead0",
      vanilla = "a",
      desNormal = "(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V",
      desIntermediary = "(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/unmapped/C_03562565;)V",
      desVanilla = "(Lio/netty/channel/ChannelHandlerContext;Lff;)V",
      at = InjectPoint.HEAD,
      passThis = true
   )
   public static void onReceivePacket(Object networkManager) {
      NetworkManager networkManagerCast = (NetworkManager)networkManager;

      try {
         if (networkManagerCast.getNetHandler() instanceof NetHandlerPlayClient) {
            LatencyHandler.onPacketArrived();
         }
      } catch (Throwable var3) {
      }

   }
}
