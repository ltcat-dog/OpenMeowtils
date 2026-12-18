package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;
import net.minecraft.network.play.server.S02PacketChat;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.ReceivePacketEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/network/PacketThreadUtil",
   intermediary = "net/minecraft/unmapped/C_64074579",
   vanilla = "fh"
)
public class HookPacketThreadUtil {
   @Inject(
      mcp = "checkThreadAndEnqueue",
      srg = "func_180031_a",
      intermediary = "m_11206230",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_03562565;Lnet/minecraft/unmapped/C_10918870;Lnet/minecraft/unmapped/C_05113611;)V",
      desVanilla = "(Lff;Lep;Lod;)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void checkThreadAndEnqueue(Object packet, Object netHandler, Object threadListener) {
      if (netHandler instanceof NetHandlerPlayClient && threadListener instanceof Minecraft) {
         Minecraft mc = (Minecraft)threadListener;
         if (!mc.isCallingFromMinecraftThread()) {
            Packet<?> packetCast = (Packet)packet;
            INetHandler netHandlerCast = (INetHandler)netHandler;
            mc.addScheduledTask(() -> {
               process(packetCast, netHandlerCast);
            });
            throw ThreadQuickExitException.INSTANCE;
         }
      }
   }

   private static void process(Packet packet, INetHandler netHandler) {
      if (!postEvents(packet)) {
         packet.processPacket(netHandler);
      }
   }

   private static boolean postEvents(Packet<?> packet) {
      boolean cancelled = false;

      try {
         ReceivePacketEvent packetEvent = new ReceivePacketEvent(packet);
         EventManager.post(packetEvent);
         cancelled = packetEvent.isCancelled();
         if (packet instanceof S02PacketChat) {
            S02PacketChat packetChat = (S02PacketChat)packet;
            ChatReceivedEvent chatEvent = new ChatReceivedEvent(packetChat.getChatComponent(), packetChat.getType());
            EventManager.post(chatEvent);
            cancelled |= chatEvent.isCancelled();
         }
      } catch (Throwable var5) {
         Meowtils.error("Error while posting packet events: " + var5);
      }

      return cancelled;
   }
}
