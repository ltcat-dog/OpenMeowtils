package wtf.tatp.meowtils.module.meowtils;

import wtf.tatp.meowtils.config.ConfigManager;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.TextValue;

public class Config extends Module {
   @wtf.tatp.meowtils.config.Config
   public boolean enabled = true;
   @wtf.tatp.meowtils.config.Config
   public int key = 0;
   public String selectedConfig = "default";

   public Config() {
      super("Config", Module.Category.Meowtils, true, 2);
      this.tooltip("Currently selected Meowtils config.");
      this.addNote(new NoteValue("Selected config:", NoteValue.Type.FILE));
      this.addText(new TextValue((String)null, "Config", "selectedConfig", this));
      this.addButton(new ButtonValue("Load Config", 5.0F, () -> {
         ConfigManager.reload(this.selectedConfig.trim());
      }));
      this.addButton(new ButtonValue("New Config", 5.0F, () -> {
         ConfigManager.create(this.selectedConfig.trim(), false);
      }));
      this.addButton(new ButtonValue("New Copy", 5.0F, () -> {
         ConfigManager.create(this.selectedConfig.trim(), true);
      }));
   }
}
