package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.EntityJoinWorldEvent;
import wtf.tatp.meowtils.event.api.EventManager;

@HookTarget(
   normal = "net/minecraft/client/multiplayer/WorldClient",
   intermediary = "net/minecraft/unmapped/C_34399650",
   vanilla = "bdb"
)
public class HookWorldClient {
   @Inject(
      mcp = "spawnEntityInWorld",
      srg = "func_72838_d",
      intermediary = "m_09670988",
      vanilla = "d",
      desNormal = "(Lnet/minecraft/entity/Entity;)Z",
      desIntermediary = "(Lnet/minecraft/unmapped/C_42232651;)Z",
      desVanilla = "(Lpk;)Z",
      at = InjectPoint.HEAD,
      passArgs = true,
      passThis = true
   )
   public static void spawnEntityInWorld(Object worldClient, Object entity) {
      WorldClient worldClientCast = (WorldClient)worldClient;
      Entity entityCast = (Entity)entity;
      EntityJoinWorldEvent event = new EntityJoinWorldEvent(entityCast, worldClientCast);
      EventManager.post(event);
   }
}
