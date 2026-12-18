package wtf.tatp.meowtils.manager.slots;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.inventory.Slot;

public class SlotManager {
   private static final List<SlotProvider> PROVIDERS = new ArrayList();

   public static void register(SlotProvider provider) {
      PROVIDERS.add(provider);
   }

   public static int getSlotColor(Slot slot) {
      Iterator var1 = PROVIDERS.iterator();

      SlotProvider PROVIDER;
      do {
         if (!var1.hasNext()) {
            return 0;
         }

         PROVIDER = (SlotProvider)var1.next();
      } while(!PROVIDER.shouldRender(slot));

      return PROVIDER.getColor(slot);
   }
}
