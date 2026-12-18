package wtf.tatp.meowtils.event;

import net.minecraft.client.gui.GuiScreen;
import wtf.tatp.meowtils.event.api.Event;

public class GuiScrollEvent extends Event {
   private final GuiScreen gui;
   private final int amount;

   public GuiScrollEvent(GuiScreen gui, int amount) {
      this.gui = gui;
      this.amount = amount;
   }

   public GuiScreen getGui() {
      return this.gui;
   }

   public int getAmount() {
      return this.amount;
   }
}
