package wtf.tatp.meowtils.handler;

import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.RenderTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.ModuleManager;
import wtf.tatp.meowtils.module.meowtils.GUI;

public class BindHandler {
   private static final int MOUSE_BIND_OFFSET = -100;
   private static final int MIN_BINDABLE_MOUSE_BUTTON = 3;

   public static boolean isMouseBind(int bind) {
      return bind >= -100 && bind <= -84;
   }

   public static boolean isBindableMouseButton(int button) {
      return button >= 3 && button <= 16;
   }

   public static int fromMouseButton(int button) {
      return -100 + button;
   }

   public static boolean isDown(int bind) {
      if (bind == 0) {
         return false;
      } else {
         return isMouseBind(bind) ? Mouse.isButtonDown(bind - -100) : Keyboard.isKeyDown(bind);
      }
   }

   public static String getName(int bind) {
      if (bind == 0) {
         return "None";
      } else if (isMouseBind(bind)) {
         return "M" + (bind - -100 + 1);
      } else {
         String name = Keyboard.getKeyName(bind);
         return name != null ? name : "Unknown";
      }
   }

   public static int parse(String input) {
      if (input != null && !input.isEmpty()) {
         String normalized = input.trim().toUpperCase().replace(" ", "").replace("_", "");
         int index;
         if (normalized.matches("M\\d+")) {
            index = Integer.parseInt(normalized.substring(1)) - 1;
            return index >= 0 && index <= 16 && isBindableMouseButton(index) ? fromMouseButton(index) : 0;
         } else {
            if (normalized.startsWith("MOUSE") && normalized.length() > 5) {
               try {
                  index = Integer.parseInt(normalized.substring(5)) - 1;
                  if (index >= 0 && index <= 16 && isBindableMouseButton(index)) {
                     return fromMouseButton(index);
                  }
               } catch (NumberFormatException var3) {
               }

               index = Keyboard.getKeyIndex(normalized);
               if (index != 0) {
                  return index;
               }
            }

            return Keyboard.getKeyIndex(normalized);
         }
      } else {
         return 0;
      }
   }

   public static boolean isUnbindKey(int key) {
      return key == 14 || key == 1 || key == 211 || key == 0;
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null && mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (mc.currentScreen == null) {
            Iterator var3 = ModuleManager.getModules().iterator();

            while(var3.hasNext()) {
               Module m = (Module)var3.next();
               int key = m.getKey();
               if (key != 0) {
                  boolean down = isDown(key);
                  boolean allowedToggle = GUI.shouldShowModule(m);
                  if (down && !m.isKeyHeld()) {
                     if (allowedToggle) {
                        m.setState(!m.getState());
                        m.setKeyHeld(true);
                     } else {
                        Meowtils.addMessage(EnumChatFormatting.RED + "Unable to toggle disabled module: " + EnumChatFormatting.WHITE + m.getName());
                        m.setKeyHeld(true);
                     }
                  }

                  if (!down) {
                     m.setKeyHeld(false);
                  }
               }
            }

         }
      }
   }

   @EventTarget
   public void onRenderTick(RenderTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null && mc.theWorld != null && event.getPhase() == RenderTickEvent.Phase.PRE) {
         if (mc.currentScreen == null) {
            if (isDown(((GUI)Module.get(GUI.class)).key)) {
               mc.displayGuiScreen(Meowtils.getClickGUI());
               Meowtils.debugMessage("Attempted to open GUI");
            }

         }
      }
   }
}
