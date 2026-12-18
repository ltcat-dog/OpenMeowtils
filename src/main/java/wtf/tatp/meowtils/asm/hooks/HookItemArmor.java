package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfoReturnable;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.skywars.NoArmorDye;

@HookTarget(
   normal = "net/minecraft/item/ItemArmor",
   intermediary = "net/minecraft/unmapped/C_97645581",
   vanilla = "yj"
)
public class HookItemArmor {
   @Inject(
      mcp = "getColorFromItemStack",
      srg = "func_82790_a",
      intermediary = "m_73217034",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/item/ItemStack;I)I",
      desIntermediary = "(Lnet/minecraft/unmapped/C_88708284;I)I",
      desVanilla = "(Lzx;I)I",
      at = InjectPoint.HEAD,
      passThis = true,
      cancellable = true
   )
   public static void getColorFromItemStack(Object itemArmor, CallbackInfoReturnable cir) {
      ItemArmor itemArmorCast = (ItemArmor)itemArmor;
      NoArmorDye s = (NoArmorDye)Module.get(NoArmorDye.class);
      if (s.enabled && Skywars.GAME.isActive() && itemArmorCast.getArmorMaterial() == ArmorMaterial.LEATHER && (s.mode.equals("Item") || s.mode.equals("Both"))) {
         cir.setReturnValue(10511680);
      }

   }
}
