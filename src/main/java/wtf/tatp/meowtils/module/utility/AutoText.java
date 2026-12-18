package wtf.tatp.meowtils.module.utility;

import org.lwjgl.input.Keyboard;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.BindValue;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.handler.BindHandler;

public class AutoText extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean repeat = false;
   @Config
   public String autoText1 = "";
   @Config
   public String autoText2 = "";
   @Config
   public String autoText3 = "";
   @Config
   public String autoText4 = "";
   @Config
   public String autoText5 = "";
   @Config
   public String autoText6 = "";
   @Config
   public String autoText7 = "";
   @Config
   public String autoText8 = "";
   @Config
   public String autoText9 = "";
   @Config
   public String autoText10 = "";
   @Config
   public int autoText1Bind = 0;
   @Config
   public int autoText2Bind = 0;
   @Config
   public int autoText3Bind = 0;
   @Config
   public int autoText4Bind = 0;
   @Config
   public int autoText5Bind = 0;
   @Config
   public int autoText6Bind = 0;
   @Config
   public int autoText7Bind = 0;
   @Config
   public int autoText8Bind = 0;
   @Config
   public int autoText9Bind = 0;
   @Config
   public int autoText10Bind = 0;
   private static boolean pressed = false;
   private static boolean held = false;

   public AutoText() {
      super("AutoText", Module.Category.Utility);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Automatically send a message on key press.");
      this.addToggle(new ToggleValue("Repeat while held", "repeat", this));
      this.addText(new TextValue("1", "autoText1", this));
      this.addBind(new BindValue("Bind", "autoText1Bind", this));
      this.addText(new TextValue("2", "autoText2", this));
      this.addBind(new BindValue("Bind", "autoText2Bind", this));
      this.addText(new TextValue("3", "autoText3", this));
      this.addBind(new BindValue("Bind", "autoText3Bind", this));
      this.addText(new TextValue("4", "autoText4", this));
      this.addBind(new BindValue("Bind", "autoText4Bind", this));
      this.addText(new TextValue("5", "autoText5", this));
      this.addBind(new BindValue("Bind", "autoText5Bind", this));
      this.addText(new TextValue("6", "autoText6", this));
      this.addBind(new BindValue("Bind", "autoText6Bind", this));
      this.addText(new TextValue("7", "autoText7", this));
      this.addBind(new BindValue("Bind", "autoText7Bind", this));
      this.addText(new TextValue("8", "autoText8", this));
      this.addBind(new BindValue("Bind", "autoText8Bind", this));
      this.addText(new TextValue("9", "autoText9", this));
      this.addBind(new BindValue("Bind", "autoText9Bind", this));
      this.addText(new TextValue("10", "autoText10", this));
      this.addBind(new BindValue("Bind", "autoText10Bind", this));
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (this.mc.currentScreen == null) {
            held = this.isBindDown();
            if ((held && !pressed || this.repeat) && !Keyboard.isKeyDown(0)) {
               if (BindHandler.isDown(this.autoText1Bind)) {
                  alert(this.autoText1);
               }

               if (BindHandler.isDown(this.autoText2Bind)) {
                  alert(this.autoText2);
               }

               if (BindHandler.isDown(this.autoText3Bind)) {
                  alert(this.autoText3);
               }

               if (BindHandler.isDown(this.autoText4Bind)) {
                  alert(this.autoText4);
               }

               if (BindHandler.isDown(this.autoText5Bind)) {
                  alert(this.autoText5);
               }

               if (BindHandler.isDown(this.autoText6Bind)) {
                  alert(this.autoText6);
               }

               if (BindHandler.isDown(this.autoText7Bind)) {
                  alert(this.autoText7);
               }

               if (BindHandler.isDown(this.autoText8Bind)) {
                  alert(this.autoText8);
               }

               if (BindHandler.isDown(this.autoText9Bind)) {
                  alert(this.autoText9);
               }

               if (BindHandler.isDown(this.autoText10Bind)) {
                  alert(this.autoText10);
               }
            }

            pressed = held;
         }
      }
   }

   private boolean isBindDown() {
      if (Keyboard.isKeyDown(0)) {
         return false;
      } else {
         return BindHandler.isDown(this.autoText1Bind) || BindHandler.isDown(this.autoText2Bind) || BindHandler.isDown(this.autoText3Bind) || BindHandler.isDown(this.autoText4Bind) || BindHandler.isDown(this.autoText5Bind) || BindHandler.isDown(this.autoText6Bind) || BindHandler.isDown(this.autoText7Bind) || BindHandler.isDown(this.autoText8Bind) || BindHandler.isDown(this.autoText9Bind) || BindHandler.isDown(this.autoText10Bind);
      }
   }

   private static void alert(String msg) {
      if (msg.isEmpty()) {
         Meowtils.addMessage("No message set!");
      } else {
         Meowtils.sendCleanMessage(msg);
      }

   }
}
