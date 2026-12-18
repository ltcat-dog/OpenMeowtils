package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectPlayerControllerMP {
   public static final ReflectPlayerControllerMP INSTANCE = new ReflectPlayerControllerMP();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/multiplayer/PlayerControllerMP", "net/minecraft/unmapped/C_34267874", "bda");
   private final ReflectField curBlockDamageMP;
   private final ReflectField blockHitDelay;

   public ReflectPlayerControllerMP() {
      this.curBlockDamageMP = this.owner.field("curBlockDamageMP", "field_78770_f", "f_65470646", "e");
      this.blockHitDelay = this.owner.field("blockHitDelay", "field_78781_i", "f_74318294", "g");
   }

   public float getCurBlockDamageMP(PlayerControllerMP playerControllerMP) {
      return this.curBlockDamageMP.getFloat(playerControllerMP);
   }

   public int getBlockHitDelay(PlayerControllerMP playerControllerMP) {
      return this.blockHitDelay.getInt(playerControllerMP);
   }

   public void setBlockHitDelay(PlayerControllerMP playerControllerMP, int value) {
      this.blockHitDelay.setInt(playerControllerMP, value);
   }
}
