package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.item.EntityItem;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Invoke;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.render.ItemScale;

@HookTarget(
   normal = "net/minecraft/client/renderer/entity/RenderEntityItem",
   intermediary = "net/minecraft/unmapped/C_81523983",
   vanilla = "bjf"
)
public class HookRenderEntityItem {
   @Invoke(
      mcp = "doRender",
      srg = "func_76986_a",
      intermediary = "m_07166077",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/entity/item/EntityItem;DDDFF)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_06774341;DDDFF)V",
      desVanilla = "(Lpk;DDDFF)V",
      invokeOwnerNormal = "net/minecraft/client/renderer/entity/RenderItem",
      invokeOwnerIntermediary = "net/minecraft/unmapped/C_84615110",
      invokeOwnerVanilla = "bjh",
      invokeMcp = "renderItem",
      invokeSrg = "func_180454_a",
      invokeIntermediary = "m_86893883",
      invokeVanilla = "a",
      invokeDesNormal = "(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/resources/model/IBakedModel;)V",
      invokeDesIntermediary = "(Lnet/minecraft/unmapped/C_88708284;Lnet/minecraft/unmapped/C_41102159;)V",
      invokeDesVanilla = "(Luz;DDDFF)V",
      passArgs = true,
      shift = InvokeShift.BEFORE
   )
   public static void doRender(Object entityItem, double x, double y, double z, float entityYaw, float partialTicks) {
      EntityItem entityItemCast = (EntityItem)entityItem;
      ItemScale i = (ItemScale)Module.get(ItemScale.class);
      if (i.enabled) {
         if (i.importantOnly && !ItemScale.shouldScale(entityItemCast.getEntityItem().getItem())) {
            return;
         }

         GlStateManager.scale(i.scale, i.scale, i.scale);
      }

   }
}
