package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.core.BadgeRenderer;
import wtf.tatp.meowtils.manager.icons.IconManager;

@HookTarget(
   normal = "net/minecraft/client/gui/GuiPlayerTabOverlay",
   intermediary = "net/minecraft/unmapped/C_16311865",
   vanilla = "awh"
)
public class HookGuiPlayerTabOverlay {
   @Inject(
      mcp = "getPlayerName",
      srg = "func_175243_a",
      intermediary = "m_63541474",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/client/network/NetworkPlayerInfo;)Ljava/lang/String;",
      desIntermediary = "(Lnet/minecraft/unmapped/C_97147141;)Ljava/lang/String;",
      desVanilla = "(Lbdc;)Ljava/lang/String;",
      at = InjectPoint.RETURN,
      passArgs = true,
      cancellable = true
   )
   public static void getPlayerName(Object networkPlayerInfo, CallbackInfoReturnable cir) {
      Minecraft mc = Minecraft.getMinecraft();
      NetworkPlayerInfo networkPlayerInfoCast = (NetworkPlayerInfo)networkPlayerInfo;
      if (mc.thePlayer != null && mc.theWorld != null) {
         String originalName = cir.getReturnValue().toString();
         String prefix = IconManager.buildPrefix(networkPlayerInfoCast.getGameProfile(), true, false);
         String suffix = IconManager.buildSuffix(networkPlayerInfoCast.getGameProfile(), true, false);
         String name = prefix + originalName + suffix;
         cir.setReturnValue(name);
         BadgeRenderer.onTabName(networkPlayerInfoCast, name);
      }
   }

   @Inject(
      mcp = "renderPlayerlist",
      srg = "func_175249_a",
      intermediary = "m_35336664",
      vanilla = "a",
      desNormal = "(ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreObjective;)V",
      desIntermediary = "(ILnet/minecraft/unmapped/C_73166169;Lnet/minecraft/unmapped/C_30593188;)V",
      desVanilla = "(ILauo;Lauk;)V",
      at = InjectPoint.HEAD
   )
   public static void renderPlayerlistHead() {
      BadgeRenderer.beginTab();
   }

   @Inject(
      mcp = "renderPlayerlist",
      srg = "func_175249_a",
      intermediary = "m_35336664",
      vanilla = "a",
      desNormal = "(ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreObjective;)V",
      desIntermediary = "(ILnet/minecraft/unmapped/C_73166169;Lnet/minecraft/unmapped/C_30593188;)V",
      desVanilla = "(ILauo;Lauk;)V",
      at = InjectPoint.RETURN
   )
   public static void renderPlayerlistReturn() {
      BadgeRenderer.endTab();
   }
}
