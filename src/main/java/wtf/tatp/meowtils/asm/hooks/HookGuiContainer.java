package wtf.tatp.meowtils.asm.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.callback.CallbackInfo;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.event.SlotClickEvent;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.manager.slots.SlotManager;
import wtf.tatp.meowtils.util.Render;

@HookTarget(
   normal = "net/minecraft/client/gui/inventory/GuiContainer",
   intermediary = "net/minecraft/unmapped/C_87711245",
   vanilla = "ayl"
)
public class HookGuiContainer {
   @Inject(
      mcp = "drawSlot",
      srg = "func_146977_a",
      intermediary = "m_79711246",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/inventory/Slot;)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_12356698;)V",
      desVanilla = "(Lyg;)V",
      at = InjectPoint.HEAD,
      passArgs = true
   )
   public static void drawSlot(Object slot) {
      Slot slotCast = (Slot)slot;
      if (slot != null) {
         int color = SlotManager.getSlotColor(slotCast);
         if (color != 0) {
            Render.drawSlotBackground(slotCast.xDisplayPosition, slotCast.yDisplayPosition, color);
         }

      }
   }

   @Inject(
      mcp = "handleMouseClick",
      srg = "func_146984_a",
      intermediary = "m_70125770",
      vanilla = "a",
      desNormal = "(Lnet/minecraft/inventory/Slot;III)V",
      desIntermediary = "(Lnet/minecraft/unmapped/C_12356698;III)V",
      desVanilla = "(Lyg;III)V",
      at = InjectPoint.HEAD,
      passThis = true,
      passArgs = true,
      cancellable = true
   )
   public static void handleMouseClick(Object guiContainer, Object slot, int slotId, int clickedButton, int clickType, CallbackInfo ci) {
      GuiContainer guiContainerCast = (GuiContainer)guiContainer;
      Slot slotCast = (Slot)slot;
      Minecraft mc = Minecraft.getMinecraft();
      if (slot != null) {
         SlotClickEvent event = new SlotClickEvent(guiContainerCast, slotCast, slotId, clickedButton, clickType);
         EventManager.post(event);
         if (event.getClickedButton() != clickedButton || event.getClickType() != clickType) {
            mc.playerController.windowClick(guiContainerCast.inventorySlots.windowId, slotId, event.getClickedButton(), event.getClickType(), mc.thePlayer);
            ci.setCancelled(true);
         }

         if (event.isCancelled()) {
            ci.setCancelled(true);
         }

         if (event.getReplaceClick()) {
            mc.playerController.windowClick(guiContainerCast.inventorySlots.windowId, slotId, 2, 3, mc.thePlayer);
            ci.setCancelled(true);
         }

      }
   }
}
