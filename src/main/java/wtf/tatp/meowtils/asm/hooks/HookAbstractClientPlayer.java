package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ResourceLocation;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.CapeManager;
import wtf.tatp.meowtils.manager.SkinManager;
import wtf.tatp.meowtils.module.hypixel.AccountHider;
import wtf.tatp.meowtils.module.render.Cape;

@HookTarget(
   normal = "net/minecraft/client/entity/AbstractClientPlayer",
   intermediary = "net/minecraft/unmapped/C_23527099",
   vanilla = "bet"
)
public class HookAbstractClientPlayer {
   @Inject(
      mcp = "getLocationCape",
      srg = "func_110303_q",
      intermediary = "m_73214921",
      vanilla = "k",
      desNormal = "()Lnet/minecraft/util/ResourceLocation;",
      desIntermediary = "()Lnet/minecraft/unmapped/C_22168528;",
      desVanilla = "()Ljy;",
      at = InjectPoint.HEAD,
      passThis = true,
      cancellable = true
   )
   public static void getLocationCape(Object abstractClientPlayer, CallbackInfoReturnable cir) {
      AbstractClientPlayer abstractClientPlayerCast = (AbstractClientPlayer)abstractClientPlayer;
      Cape c = (Cape)Module.get(Cape.class);
      if (c.enabled && (abstractClientPlayerCast != null && c.renderOnAll || abstractClientPlayerCast instanceof EntityPlayerSP)) {
         ResourceLocation cape = CapeManager.getCape(c.selectedCape);
         if (cape != null) {
            cir.setReturnValue(cape);
         }
      }

   }

   @Inject(
      mcp = "getLocationSkin",
      srg = "func_110306_p",
      intermediary = "m_68930603",
      vanilla = "i",
      desNormal = "()Lnet/minecraft/util/ResourceLocation;",
      desIntermediary = "()Lnet/minecraft/unmapped/C_22168528;",
      desVanilla = "()Ljy;",
      at = InjectPoint.RETURN,
      passThis = true,
      cancellable = true
   )
   public static void getLocationSkin(Object abstractClientPlayer, CallbackInfoReturnable cir) {
      AbstractClientPlayer abstractClientPlayerCast = (AbstractClientPlayer)abstractClientPlayer;
      if (((AccountHider)Module.get(AccountHider.class)).enabled) {
         if (((AccountHider)Module.get(AccountHider.class)).skin) {
            if (abstractClientPlayerCast != null && abstractClientPlayerCast == Minecraft.getMinecraft().thePlayer) {
               ResourceLocation skin = SkinManager.getSkin(((AccountHider)Module.get(AccountHider.class)).skinLocation);
               if (skin != null) {
                  cir.setReturnValue(skin);
               }

            }
         }
      }
   }

   @Inject(
      mcp = "getSkinType",
      srg = "func_175154_l",
      intermediary = "m_63406370",
      vanilla = "l",
      desNormal = "()Ljava/lang/String;",
      desIntermediary = "()Ljava/lang/String;",
      desVanilla = "()Ljava/lang/String;",
      at = InjectPoint.HEAD,
      passThis = true,
      cancellable = true
   )
   public static void getSkinType(Object abstractClientPlayer, CallbackInfoReturnable cir) {
      AbstractClientPlayer abstractClientPlayerCast = (AbstractClientPlayer)abstractClientPlayer;
      AccountHider a = (AccountHider)Module.get(AccountHider.class);
      if (a.enabled && a.skin && abstractClientPlayerCast == Minecraft.getMinecraft().thePlayer) {
         if (a.armMode.equals("Default")) {
            cir.setReturnValue("default");
         } else if (a.armMode.equals("Slim")) {
            cir.setReturnValue("slim");
         } else {
            cir.setReturnValue("default");
         }
      }

   }
}
