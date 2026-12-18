package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.audio.SoundManager;
import paulscode.sound.SoundSystem;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectSoundManager {
   public static final ReflectSoundManager INSTANCE = new ReflectSoundManager();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/audio/SoundManager", "net/minecraft/unmapped/C_03111506", "bpx");
   private final ReflectField sndSystem;

   public ReflectSoundManager() {
      this.sndSystem = this.owner.field("sndSystem", "field_148620_e", "f_94591770", "e");
   }

   public SoundSystem getSndSystem(SoundManager soundManager) {
      return (SoundSystem)this.sndSystem.getTyped(soundManager);
   }
}
