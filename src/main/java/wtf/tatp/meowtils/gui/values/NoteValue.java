package wtf.tatp.meowtils.gui.values;

import wtf.tatp.meowtils.gui.component.ModuleComponent;
import wtf.tatp.meowtils.gui.component.subcomponents.NoteComponent;

public class NoteValue {
   private final String name;
   private final NoteValue.Type type;
   private final float scale;

   public NoteValue(String name, NoteValue.Type type) {
      this.name = name;
      this.scale = 5.0F;
      this.type = type;
   }

   public NoteValue(String name, float scale, NoteValue.Type type) {
      this.name = name;
      this.scale = scale;
      this.type = type;
   }

   public String getName() {
      return this.name;
   }

   public NoteValue.Type getType() {
      return this.type;
   }

   public float getScale() {
      return this.scale;
   }

   public NoteComponent createComponent(ModuleComponent parent, int y) {
      return new NoteComponent(this, parent, y);
   }

   public static enum Type {
      INFO,
      SAFE,
      TIP,
      BELL,
      FILE,
      SERVER,
      TARGET,
      UNFINISHED,
      ALERT,
      WARNING,
      DETECTED,
      NONE;
   }
}
