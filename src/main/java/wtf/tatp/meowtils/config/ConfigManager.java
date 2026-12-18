package wtf.tatp.meowtils.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.ModuleManager;
import wtf.tatp.meowtils.manager.NotificationManager;
import wtf.tatp.meowtils.module.meowtils.Settings;

public class ConfigManager {
   public static GuiConfig guiConfig = new GuiConfig();
   public static GlobalConfig globalConfig = new GlobalConfig();
   private static final Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
   private static final long SAVE_DELAY = 1000L;
   private static final int MAX_NAME_LENGTH = 32;
   private static final float NOTIFICATION_SCALE = 4.5F;
   private static File configFile;
   private static String defaultsJson;
   private static boolean loading = false;
   private static long lastSave = 0L;
   private static boolean queuedSave = false;
   private static boolean queuedRebuild = false;
   private static final Object SAVE_LOCK = new Object();

   public static void load() {
      defaultsJson = gson.toJson(serializeFields());
      File defaultConfig = fileFor("default");
      JsonObject globalConfig = readJson(Meowtils.MEOWTILS_CONFIG);
      if (globalConfig != null && globalConfig.has("gui")) {
         if (!defaultConfig.exists()) {
            writeJson(defaultConfig, globalConfig);
         }

         ConfigManager.globalConfig.firstStartup = false;
         Meowtils.warn("Copied over values from meowtils.json to new default.meowtilscfg");
      } else if (globalConfig != null) {
         try {
            ConfigManager.globalConfig = (GlobalConfig)gson.fromJson(globalConfig, GlobalConfig.class);
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }

      if (!defaultConfig.exists()) {
         writeJson(defaultConfig, serializeFields());
         Meowtils.warn("Created new default config");
      }

      reload(ConfigManager.globalConfig.selectedConfig);
   }

   public static void reload(String name) {
      synchronized(SAVE_LOCK) {
         if (queuedSave && !name.equals(globalConfig.selectedConfig)) {
            saveFields();
            Meowtils.info("Saved config (reload)");
         }

         queuedSave = false;
      }

      JsonObject jsonObject = name != null && name.matches("[\\w\\-]+") ? readJson(fileFor(name)) : null;
      if (jsonObject != null) {
         applyConfig(jsonObject, name);
         Meowtils.info("Loaded config: " + name);
         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("Config", 7.0F, "Loaded: " + EnumChatFormatting.DARK_AQUA + name, 4.5F, NotificationManager.Type.FILE, 1500L);
         }

         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage("Loaded config: " + EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.ITALIC + name);
         }

      } else {
         Meowtils.error("Config " + name + " is missing or malformed, selecting default");
         jsonObject = readJson(fileFor("default"));
         if (jsonObject == null) {
            fileFor("default").renameTo(new File(Meowtils.MEOWTILS_CONFIG_DIR, "default.meowtilscfg.disabled"));
            jsonObject = new JsonObject();
         }

         applyConfig(jsonObject, "default");
         if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
            NotificationManager.show("Error", "Can't load config.", NotificationManager.Type.WARNING, 1500L);
         }

         if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
            Meowtils.addMessage(EnumChatFormatting.RED + "Unable to load config: " + EnumChatFormatting.WHITE.toString() + EnumChatFormatting.ITALIC + name);
         }

      }
   }

   public static void create(String name, boolean copy) {
      if (!name.matches("[\\w\\-]+")) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Invalid config name, only use: " + EnumChatFormatting.GRAY.toString() + EnumChatFormatting.ITALIC + "a-z, 0-9, - or _");
      } else if (name.length() > 32) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Config name is too long, max length: " + EnumChatFormatting.WHITE + 32 + EnumChatFormatting.RED + ", current length: " + EnumChatFormatting.WHITE + name.length());
      } else {
         String finalName = name;
         if (fileFor(name).exists()) {
            String base = name.replaceAll("\\d+$", "");
            if (base.isEmpty()) {
               base = name;
            }

            int n;
            for(n = 1; fileFor(base + n).exists(); ++n) {
            }

            finalName = base + n;
         }

         synchronized(SAVE_LOCK) {
            if (queuedSave) {
               saveFields();
            }

            queuedSave = false;
         }

         applyConfig(copy ? serializeFields() : new JsonObject(), finalName);
         if (finalName.equals(name)) {
            if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
               NotificationManager.show("Config", 7.0F, "Created: " + finalName, 4.5F, NotificationManager.Type.FILE, 1500L);
            }

            if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
               Meowtils.addMessage("Created config: " + EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.ITALIC + finalName);
            }
         } else {
            if (Settings.getMode() != Settings.NotificationPreference.CHAT) {
               if (copy) {
                  NotificationManager.show("Config", 7.0F, "Copied: " + name, 4.5F, NotificationManager.Type.FILE, 1500L);
               } else {
                  NotificationManager.show("Config", 7.0F, name + " exists, created: " + finalName, 4.5F, NotificationManager.Type.FILE, 1500L);
               }
            }

            if (Settings.getMode() != Settings.NotificationPreference.NOTIFICATION) {
               if (copy) {
                  Meowtils.addMessage("Copied config " + EnumChatFormatting.DARK_AQUA + name + EnumChatFormatting.WHITE + ", created: " + EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.ITALIC + finalName);
               } else {
                  Meowtils.addMessage("Config " + EnumChatFormatting.DARK_AQUA + name + EnumChatFormatting.WHITE + " already exists, created: " + EnumChatFormatting.DARK_AQUA.toString() + EnumChatFormatting.ITALIC + finalName);
               }
            }
         }

      }
   }

   public static void save() {
      if (configFile != null) {
         if (!loading) {
            synchronized(SAVE_LOCK) {
               queuedSave = true;
               if (System.currentTimeMillis() - lastSave >= 1000L) {
                  saveFields();
                  queuedSave = false;
               }

            }
         }
      }
   }

   public static void extensionReload() {
      if (configFile != null) {
         synchronized(SAVE_LOCK) {
            saveFields();
            queuedSave = false;
         }

         loading = true;
      }
   }

   public static void saveGlobal() {
      writeJson(Meowtils.MEOWTILS_CONFIG, gson.toJsonTree(globalConfig));
   }

   private static void saveFields() {
      lastSave = System.currentTimeMillis();
      writeJson(configFile, serializeFields());
   }

   private static JsonObject readJson(File file) {
      if (!file.exists()) {
         return null;
      } else {
         try {
            FileReader fileReader = new FileReader(file);
            Throwable var2 = null;

            JsonObject var3;
            try {
               var3 = (JsonObject)gson.fromJson(fileReader, JsonObject.class);
            } catch (Throwable var13) {
               var2 = var13;
               throw var13;
            } finally {
               if (fileReader != null) {
                  if (var2 != null) {
                     try {
                        fileReader.close();
                     } catch (Throwable var12) {
                        var2.addSuppressed(var12);
                     }
                  } else {
                     fileReader.close();
                  }
               }

            }

            return var3;
         } catch (Exception var15) {
            var15.printStackTrace();
            return null;
         }
      }
   }

   private static void writeJson(File file, JsonElement root) {
      try {
         FileWriter w = new FileWriter(file);
         Throwable var3 = null;

         try {
            gson.toJson(root, w);
         } catch (Throwable var13) {
            var3 = var13;
            throw var13;
         } finally {
            if (w != null) {
               if (var3 != null) {
                  try {
                     w.close();
                  } catch (Throwable var12) {
                     var3.addSuppressed(var12);
                  }
               } else {
                  w.close();
               }
            }

         }
      } catch (Exception var15) {
         var15.printStackTrace();
      }

   }

   private static File fileFor(String name) {
      return new File(Meowtils.MEOWTILS_CONFIG_DIR, name + ".meowtilscfg");
   }

   private static List<Field> getAllFields(Class<?> type) {
      List<Field> f = new ArrayList(Arrays.asList(type.getDeclaredFields()));
      Class<?> superclass = type.getSuperclass();
      if (superclass != null && superclass != Object.class) {
         f.addAll(Arrays.asList(superclass.getDeclaredFields()));
      }

      return f;
   }

   private static void applyConfig(JsonObject root, String name) {
      JsonObject jsonObject = (JsonObject)gson.fromJson(defaultsJson, JsonObject.class);
      Iterator var3 = root.entrySet().iterator();

      while(true) {
         Entry entry;
         JsonElement element;
         Iterator var6;
         do {
            do {
               do {
                  if (!var3.hasNext()) {
                     loading = true;

                     Field f;
                     try {
                        GuiConfig loaded = (GuiConfig)gson.fromJson(jsonObject.get("gui"), GuiConfig.class);
                        Field[] var15 = GuiConfig.class.getDeclaredFields();
                        int var17 = var15.length;

                        for(int var19 = 0; var19 < var17; ++var19) {
                           f = var15[var19];
                           if (!Modifier.isStatic(f.getModifiers())) {
                              f.setAccessible(true);
                              f.set(guiConfig, f.get(loaded));
                           }
                        }
                     } catch (Exception var13) {
                        var13.printStackTrace();
                     }

                     var3 = ModuleManager.getModules().iterator();

                     while(true) {
                        Module m;
                        do {
                           if (!var3.hasNext()) {
                              loading = false;
                              configFile = fileFor(name);
                              globalConfig.selectedConfig = name;
                              ((wtf.tatp.meowtils.module.meowtils.Config)Module.get(wtf.tatp.meowtils.module.meowtils.Config.class)).selectedConfig = name;
                              saveGlobal();
                              synchronized(SAVE_LOCK) {
                                 saveFields();
                                 queuedSave = false;
                              }

                              if (Meowtils.getClickGUI() != null) {
                                 queuedRebuild = true;
                              }

                              return;
                           }

                           m = (Module)var3.next();
                        } while(!jsonObject.has(m.getName()));

                        JsonObject moduleObj = jsonObject.getAsJsonObject(m.getName());
                        var6 = getAllFields(m.getClass()).iterator();

                        while(var6.hasNext()) {
                           f = (Field)var6.next();
                           if (!Modifier.isStatic(f.getModifiers()) && f.isAnnotationPresent(Config.class) && moduleObj.has(f.getName())) {
                              try {
                                 Object value = gson.fromJson(moduleObj.get(f.getName()), f.getType());
                                 f.set(m, value);
                                 if (f.getName().equals("enabled")) {
                                    boolean enabled = (Boolean)f.get(m);
                                    m.setState(enabled);
                                 }
                              } catch (Exception var12) {
                                 var12.printStackTrace();
                              }
                           }
                        }
                     }
                  }

                  entry = (Entry)var3.next();
                  element = jsonObject.get((String)entry.getKey());
               } while(element == null);
            } while(!element.isJsonObject());
         } while(!((JsonElement)entry.getValue()).isJsonObject());

         var6 = ((JsonElement)entry.getValue()).getAsJsonObject().entrySet().iterator();

         while(var6.hasNext()) {
            Entry<String, JsonElement> v = (Entry)var6.next();
            element.getAsJsonObject().add((String)v.getKey(), (JsonElement)v.getValue());
         }
      }
   }

   private static JsonObject serializeFields() {
      JsonObject root = new JsonObject();
      root.add("gui", gson.toJsonTree(guiConfig));
      Iterator var1 = ModuleManager.getModules().iterator();

      while(var1.hasNext()) {
         Module m = (Module)var1.next();
         JsonObject moduleObj = new JsonObject();
         Iterator var4 = getAllFields(m.getClass()).iterator();

         while(var4.hasNext()) {
            Field f = (Field)var4.next();
            if (!Modifier.isStatic(f.getModifiers()) && !Modifier.isTransient(f.getModifiers()) && f.isAnnotationPresent(Config.class)) {
               f.setAccessible(true);

               try {
                  Object value = f.get(m);
                  moduleObj.add(f.getName(), gson.toJsonTree(value));
               } catch (Exception var7) {
                  var7.printStackTrace();
               }
            }
         }

         root.add(m.getName(), moduleObj);
      }

      return root;
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      if (mc.thePlayer != null && mc.theWorld != null && event.getPhase() == ClientTickEvent.Phase.POST) {
         if (queuedRebuild) {
            queuedRebuild = false;
            Meowtils.getClickGUI().rebuildFrames();
         }

         if (configFile != null) {
            synchronized(SAVE_LOCK) {
               if (queuedSave) {
                  if (System.currentTimeMillis() - lastSave >= 1000L) {
                     saveFields();
                     queuedSave = false;
                  }

               }
            }
         }
      }
   }
}
