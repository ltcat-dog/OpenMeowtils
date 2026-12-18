package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Redirect;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.manager.session.Skywars;
import wtf.tatp.meowtils.module.skywars.NoArmorDye;

@HookTarget(
   normal = "net/minecraft/client/renderer/entity/layers/LayerArmorBase",
   intermediary = "net/minecraft/unmapped/C_02954055",
   vanilla = "bkn"
)
public class HookLayerArmorBase {
   @Redirect(
      mcp = "renderLayer",
      srg = "func_177182_a",
      intermediary = "m_67457619",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/EntityLivingBase;FFFFFFFI)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_74425583;FFFFFFFI)V",
      desVanilla = "(Lpr;FFFFFFFI)V",
      targetOwnerNormal = "net/minecraft/item/ItemArmor",
      targetOwnerIntermediary = "net/minecraft/unmapped/C_97645581",
      targetOwnerVanilla = "yj",
      targetMcp = "getColor",
      targetSrg = "func_82814_b",
      targetIntermediary = "m_48883782",
      targetVanilla = "b",
      targetDesNormal = "(Lnet/minecraft/item/ItemStack;)I",
      targetDesIntermediary = "(Lnet/minecraft/unmapped/C_88708284;)I",
      targetDesVanilla = "(Lzx;)I"
   )
   public static int renderLayer(Object itemArmor, Object itemStack) {
      ItemArmor itemArmorCast = (ItemArmor)itemArmor;
      ItemStack itemStackCast = (ItemStack)itemStack;
      NoArmorDye s = (NoArmorDye)Module.get(NoArmorDye.class);
      return !s.enabled || !Skywars.GAME.isActive() || itemArmorCast.getArmorMaterial() != ArmorMaterial.LEATHER || !s.mode.equals("Model") && !s.mode.equals("Both") ? itemArmorCast.getColor(itemStackCast) : 10511680;
   }
}
