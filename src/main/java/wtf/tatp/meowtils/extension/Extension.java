package wtf.tatp.meowtils.extension;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.asm.api.mappings.MappingRegistry;
import wtf.tatp.meowtils.asm.api.mappings.RuntimeRemapper;
import wtf.tatp.meowtils.event.api.EventManager;
import wtf.tatp.meowtils.gui.ColorLink;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.ModuleManager;
import wtf.tatp.meowtils.gui.values.BindValue;
import wtf.tatp.meowtils.gui.values.BrightnessValue;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ColorValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.ModeValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.OpacityValue;
import wtf.tatp.meowtils.gui.values.SaturationValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;

public abstract class Extension extends Module {
   private final String author;
   private final String moduleName;
   public final Object owner = this;

   protected Extension(String moduleName, @Nullable String author) {
      super(moduleName, Module.Category.Extensions);
      this.tag(Module.ModuleTag.LEGIT);
      this.author = author;
      this.moduleName = moduleName;
   }

   public Object getOwner() {
      return this;
   }

   public void toggle(String name, String config) {
      try {
         this.addToggle(new ToggleValue(name, config, this));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add toggle component");
         var4.printStackTrace();
      }

   }

   public void check(String name, String config) {
      try {
         this.addCheck(new CheckValue(name, config, this));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add check component");
         var4.printStackTrace();
      }

   }

   public void slider(String name, double min, double max, double increment, @Nullable String valueType, String config, Class<?> targetType) {
      try {
         this.addSlider(new SliderValue(name, min, max, increment, valueType, config, this, targetType));
      } catch (Throwable var12) {
         Meowtils.error(this.moduleName + " failed to add slider component");
         var12.printStackTrace();
      }

   }

   public void mode(String name, List<String> modes, String config) {
      try {
         this.addMode(new ModeValue(name, modes, config, this));
      } catch (Throwable var5) {
         Meowtils.error(this.moduleName + " failed to add mode component");
         var5.printStackTrace();
      }

   }

   public void text(@Nullable String name, String config) {
      try {
         this.addText(new TextValue(name, config, this));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add text component");
         var4.printStackTrace();
      }

   }

   public void text(@Nullable String name, String description, String config) {
      try {
         this.addText(new TextValue(name, description, config, this));
      } catch (Throwable var5) {
         Meowtils.error(this.moduleName + " failed to add text component");
         var5.printStackTrace();
      }

   }

   public void color(String name, @Nonnull ColorLink link) {
      try {
         this.addColor(new ColorValue(name, link));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add color component");
         var4.printStackTrace();
      }

   }

   public void saturation(@Nonnull ColorLink link) {
      try {
         this.addSaturation(new SaturationValue(link));
      } catch (Throwable var3) {
         Meowtils.error(this.moduleName + " failed to add saturation component");
         var3.printStackTrace();
      }

   }

   public void brightness(@Nonnull ColorLink link) {
      try {
         this.addBrightness(new BrightnessValue(link));
      } catch (Throwable var3) {
         Meowtils.error(this.moduleName + " failed to add brightness component");
         var3.printStackTrace();
      }

   }

   public void opacity(String name, String config) {
      try {
         this.addOpacity(new OpacityValue(name, config, this));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add opacity component");
         var4.printStackTrace();
      }

   }

   /** @deprecated */
   @Deprecated
   public void opacity(String name, String config, ColorLink link) {
      try {
         this.addOpacity(new OpacityValue(name, config, this));
         Meowtils.warn("opacity in " + this.moduleName + " is deprecated, use opacity without the ColorLink parameter instead");
      } catch (Throwable var5) {
         Meowtils.error(this.moduleName + " failed to add opacity component");
         var5.printStackTrace();
      }

   }

   public void info(String name) {
      try {
         if (this.author != null) {
            this.tooltip(name + "\n§9Author: §9" + this.author);
         } else {
            this.tooltip(name);
         }
      } catch (Throwable var3) {
         Meowtils.error(this.moduleName + " failed to add info component");
         var3.printStackTrace();
      }

   }

   public void button(String name, float textScale, Runnable action) {
      try {
         this.addButton(new ButtonValue(name, textScale, action));
      } catch (Throwable var5) {
         Meowtils.error(this.moduleName + " failed to add button component");
         var5.printStackTrace();
      }

   }

   public void bind(String name, String config) {
      try {
         this.addBind(new BindValue(name, config, this));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add bind component");
         var4.printStackTrace();
      }

   }

   public void expand(String name, Consumer<ExpandValue> builder) {
      try {
         this.addExpand(new ExpandValue(name, builder, this));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add expand component");
         var4.printStackTrace();
      }

   }

   public void note(String note, NoteValue.Type type) {
      try {
         this.addNote(new NoteValue(note, type));
      } catch (Throwable var4) {
         Meowtils.error(this.moduleName + " failed to add note component");
         var4.printStackTrace();
      }

   }

   public ColorLink linkColor(String redConfig, String greenConfig, String blueConfig) {
      return new ColorLink(redConfig, greenConfig, blueConfig, this);
   }

   public static void registerModule(Module module) {
      if (module == null) {
         throw new IllegalArgumentException("Module cannot be null");
      } else if (ModuleManager.getModules().contains(module)) {
         throw new IllegalStateException("Duplicate module name: " + module);
      } else {
         ModuleManager.register(module);
         ExtensionManager.EXTENSION_MODULES.add(module);
      }
   }

   public static void registerEvent(Object listener) {
      try {
         EventManager.register(listener);
         ExtensionManager.EXTENSION_LISTENERS.add(listener);
      } catch (Throwable var2) {
         Meowtils.error("Unable to register event " + listener);
         var2.printStackTrace();
      }

   }

   public static String fieldName(Class<?> owner, String name) {
      MappingRegistry.Namespace runtime = RuntimeRemapper.toNamespace(MappingEnvironment.getCurrent());
      List<MappingRegistry.FieldMapping> fields = MappingEnvironment.getMappings().fieldsNamed(name);
      if (fields.isEmpty()) {
         return name;
      } else {
         Iterator var4 = hierarchy(owner, runtime).iterator();

         while(var4.hasNext()) {
            MappingRegistry.ClassMapping type = (MappingRegistry.ClassMapping)var4.next();
            Iterator var6 = fields.iterator();

            while(var6.hasNext()) {
               MappingRegistry.FieldMapping f = (MappingRegistry.FieldMapping)var6.next();
               if (f.owner == type) {
                  return f.name(runtime);
               }
            }
         }

         return name;
      }
   }

   public static String methodName(Class<?> owner, String name, @Nullable String desc) {
      MappingRegistry.Namespace runtime = RuntimeRemapper.toNamespace(MappingEnvironment.getCurrent());
      List<MappingRegistry.MethodMapping> methods = MappingEnvironment.getMappings().methodsNamed(name);
      if (methods.isEmpty()) {
         return name;
      } else {
         Iterator var5 = hierarchy(owner, runtime).iterator();

         while(var5.hasNext()) {
            MappingRegistry.ClassMapping type = (MappingRegistry.ClassMapping)var5.next();
            Iterator var7 = methods.iterator();

            while(var7.hasNext()) {
               MappingRegistry.MethodMapping m = (MappingRegistry.MethodMapping)var7.next();
               if (m.owner == type && (desc == null || desc.equals(m.desc(MappingRegistry.Namespace.MCP)))) {
                  return m.name(runtime);
               }
            }
         }

         return name;
      }
   }

   public static String methodName(Class<?> owner, String name) {
      return methodName(owner, name, (String)null);
   }

   private static Set<MappingRegistry.ClassMapping> hierarchy(Class<?> owner, MappingRegistry.Namespace runtime) {
      MappingRegistry mappings = MappingEnvironment.getMappings();
      Set<MappingRegistry.ClassMapping> result = new LinkedHashSet();
      Set<Class<?>> seen = new HashSet();
      Deque<Class<?>> queue = new ArrayDeque();
      queue.add(owner);

      while(!queue.isEmpty()) {
         Class<?> type = (Class)queue.poll();
         if (seen.add(type)) {
            MappingRegistry.ClassMapping mapping = mappings.classByName(runtime, type.getName().replace('.', '/'));
            if (mapping != null) {
               result.add(mapping);
            }

            if (type.getSuperclass() != null) {
               queue.add(type.getSuperclass());
            }

            Collections.addAll(queue, type.getInterfaces());
         }
      }

      return result;
   }
}
