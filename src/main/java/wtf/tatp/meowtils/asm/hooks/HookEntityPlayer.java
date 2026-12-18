package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.manager.icons.IconManager;
import wtf.tatp.meowtils.util.Render;

@HookTarget(
   normal = "net/minecraft/entity/player/EntityPlayer",
   intermediary = "net/minecraft/unmapped/C_40996800",
   vanilla = "wn"
)
public class HookEntityPlayer {
   @Inject(
      mcp = "getItemInUseCount",
      srg = "func_71052_bv",
      intermediary = "m_91163182",
      vanilla = "bR",
      desNormal = "()I",
      desIntermediary = "()I",
      desVanilla = "()I",
      at = InjectPoint.HEAD,
      passThis = true,
      cancellable = true
   )
   public static void getItemInUseCount(Object entityPlayer, CallbackInfoReturnable cir) {
      EntityPlayer entityPlayerCast = (EntityPlayer)entityPlayer;
      if (entityPlayerCast instanceof EntityPlayerSP && Render.isBlocking()) {
         cir.setReturnValue(10);
      }

   }

   @Inject(
      mcp = "getDisplayName",
      srg = "func_145748_c_",
      intermediary = "m_33641726",
      vanilla = "f_",
      desNormal = "()Lnet/minecraft/util/IChatComponent;",
      desIntermediary = "()Lnet/minecraft/unmapped/C_95231345;",
      desVanilla = "()Leu;",
      at = InjectPoint.RETURN,
      passArgs = true,
      passThis = true,
      cancellable = true
   )
   public static void getDisplayName(Object entityPlayer, CallbackInfoReturnable cir) {
      Minecraft mc = Minecraft.getMinecraft();
      EntityPlayer entityPlayerCast = (EntityPlayer)entityPlayer;
      if (mc.thePlayer != null && mc.theWorld != null) {
         String prefix = IconManager.buildPrefix(entityPlayerCast.getGameProfile(), false, true);
         String suffix = IconManager.buildSuffix(entityPlayerCast.getGameProfile(), false, true);
         if (!prefix.isEmpty() || !suffix.isEmpty()) {
            IChatComponent originalComponent = (IChatComponent)cir.getReturnValue();
            IChatComponent modifiedComponent = new ChatComponentText("");
            if (!prefix.isEmpty()) {
               modifiedComponent.appendSibling(new ChatComponentText(prefix));
            }

            modifiedComponent.appendSibling(originalComponent);
            if (!suffix.isEmpty()) {
               modifiedComponent.appendSibling(new ChatComponentText(suffix));
            }

            cir.setReturnValue(modifiedComponent);
         }
      }
   }
}
