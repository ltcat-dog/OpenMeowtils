package wtf.tatp.meowtils.reflect.reflections;

import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundManager;
import wtf.tatp.meowtils.reflect.api.ReflectClass;
import wtf.tatp.meowtils.reflect.api.ReflectField;

public final class ReflectSoundHandler {
   public static final ReflectSoundHandler INSTANCE = new ReflectSoundHandler();
   private final ReflectClass owner = new ReflectClass("net/minecraft/client/audio/SoundHandler", "net/minecraft/unmapped/C_95503740", "bpz");
   private final ReflectField sndManager;

   public ReflectSoundHandler() {
      this.sndManager = this.owner.field("sndManager", "field_147694_f", "f_90086216", "f");
   }

   public SoundManager getSndManager(SoundHandler soundHandler) {
      return (SoundManager)this.sndManager.getTyped(soundHandler);
   }
}
