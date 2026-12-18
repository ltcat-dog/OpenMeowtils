package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.utility.HotbarLock;
import wtf.tatp.meowtils.util.Render;

@HookTarget(
   normal = "net/minecraft/client/gui/GuiIngame",
   intermediary = "net/minecraft/unmapped/C_97866173",
   vanilla = "avo"
)
public class HookGuiIngame {
   @Inject(
      mcp = "renderHotbarItem",
      srg = "func_175184_a",
      intermediary = "m_43516960",
      vanilla = "a",
      desNormal = "(IIIFLnet/minecraft/entity/player/EntityPlayer;)V",
      desIntermediary = "(IIIFLnet/minecraft/unmapped/C_40996800;)V",
      desVanilla = "(IIIFLwn;)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void renderHotbarItem(int index, int xPos, int yPos, float partialTicks, Object entityPlayer) {
      EntityPlayer entityPlayerCast = (EntityPlayer)entityPlayer;
      if (entityPlayerCast != null) {
         ItemStack stack = entityPlayerCast.inventory.getStackInSlot(index);
         HotbarLock h = (HotbarLock)Module.get(HotbarLock.class);
         if (h.enabled) {
            if (h.showLocked) {
               if (h.mode.equals("Manual")) {
                  if (HotbarLock.isSlotLocked(index + 1)) {
                     Render.drawSlotBackground(xPos, yPos, HotbarLock.LOCK_COLOR);
                  }
               } else if (h.mode.equals("Swords") && stack != null && stack.getItem() instanceof ItemSword) {
                  Render.drawSlotBackground(xPos, yPos, HotbarLock.LOCK_COLOR);
               }

            }
         }
      }
   }
}
