package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.settings.KeyBinding;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectKeyBinding {
   public static final ReflectKeyBinding INSTANCE = new ReflectKeyBinding();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/settings/KeyBinding", "net/minecraft/unmapped/C_23708450", "avb");
   private final ReflectField pressTime;
   private final ReflectField pressed;
   private final ReflectField keyCode;

   public ReflectKeyBinding() {
      this.pressTime = this.owner.field("pressTime", "field_151474_i", "f_40334952", "i");
      this.pressed = this.owner.field("pressed", "field_74513_e", "f_12238520", "h");
      this.keyCode = this.owner.field("keyCode", "field_74512_d", "f_57264828", "g");
   }

   public int getPressTime(KeyBinding keyBinding) {
      return this.pressTime.getInt(keyBinding);
   }

   public void setPressTime(KeyBinding keyBinding, int time) {
      this.pressTime.setInt(keyBinding, time);
   }

   public boolean getPressed(KeyBinding keyBinding) {
      return this.pressed.getBoolean(keyBinding);
   }

   public void setPressed(KeyBinding keyBinding, boolean state) {
      this.pressed.setBoolean(keyBinding, state);
   }

   public int getKeyCode(KeyBinding keyBinding) {
      return this.keyCode.getInt(keyBinding);
   }
}
