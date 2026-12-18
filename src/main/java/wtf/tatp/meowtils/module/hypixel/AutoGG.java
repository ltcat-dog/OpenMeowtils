package wtf.tatp.meowtils.module.hypixel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.ExpandValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.TextValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.manager.session.Server;
import wtf.tatp.meowtils.util.DelayedTask;
import wtf.tatp.meowtils.util.HypixelUtil;

public class AutoGG extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public boolean autoggEnabled = true;
   @Config
   public boolean sendFirstMessage = true;
   @Config
   public boolean sendSecondMessage = false;
   @Config
   public String firstMessage = "gg";
   @Config
   public String secondMessage = "<3";
   @Config
   public int autoggDelay = 0;
   @Config
   public int autoggSecondDelay = 0;
   @Config
   public boolean autoglEnabled = false;
   @Config
   public String autoglMessage = "glhf";
   @Config
   public int autoglDelay = 5;
   @Config
   public boolean autoggRandom = false;
   @Config
   public boolean autoglRandom = false;
   private static final File AUTOGG_LIST;
   private static final File AUTOGL_LIST;
   private static final Gson gson;
   private static final Type TYPE;
   private static ArrayList<String> gg_messages;
   private static ArrayList<String> gl_messages;
   private static final Random RANDOM;
   private static String lastGgMessage;
   private static String lastGlMessage;
   private static boolean activated;
   private static final List<String> DEFAULT_GG_MESSAGES;
   private static final List<String> DEFAULT_GL_MESSAGES;

   public AutoGG() {
      super("AutoGG", Module.Category.Hypixel);
      this.tag(Module.ModuleTag.LEGIT);
      this.tooltip("Automatically sends messages on game start/end.\n§d/autogg|/autogl <add|remove|list> <msg> §f- Add/remove/list messages");
      this.addExpand(new ExpandValue("Auto GG", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "autoggEnabled", this));
         e.addToggle(new ToggleValue("Random message", "autoggRandom", this));
         e.addCheck(new CheckValue("First message", "sendFirstMessage", this));
         e.addText(new TextValue((String)null, "firstMessage", this));
         e.addSlider(new SliderValue("Delay", 0.0D, 1000.0D, 50.0D, "ms", "autoggDelay", this, Integer.TYPE));
         e.addCheck(new CheckValue("Second message", "sendSecondMessage", this));
         e.addText(new TextValue((String)null, "secondMessage", this));
         e.addSlider(new SliderValue("Delay", 0.0D, 1000.0D, 50.0D, "ms", "autoggSecondDelay", this, Integer.TYPE));
      }));
      this.addExpand(new ExpandValue("Auto GL", (e) -> {
         e.addToggle(new ToggleValue("Enabled", "autoglEnabled", this));
         e.addToggle(new ToggleValue("Random message", "autoglRandom", this));
         e.addText(new TextValue((String)null, "autoglMessage", this));
         e.addSlider(new SliderValue("Send at", 1.0D, 15.0D, 1.0D, "s", "autoglDelay", this, Integer.TYPE));
      }));
   }

   public static void init() {
      load();
   }

   @EventTarget
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() == 0) {
         String msg = event.getComponent().getUnformattedText();
         String end = this.autoglDelay == 1 ? " second!" : " seconds!";
         if (!Server.HYPIXEL.isNotActive() || !Server.UNIVERSAL.isNotActive()) {
            if (this.autoggEnabled && this.sendFirstMessage) {
               Stream<String> var10000 = Arrays.stream(HypixelUtil.GAME_END_MESSAGES);
               if (var10000.anyMatch(msg::contains) && !msg.contains(":") && !activated) {
                  int firstDelay = this.autoggDelay / 50;
                  int secondDelay = this.autoggSecondDelay / 50;
                  if (this.firstMessage.isEmpty() || this.secondMessage.isEmpty() || gg_messages.isEmpty()) {
                     Meowtils.addMessage(EnumChatFormatting.BLUE + "[AutoGG]: " + EnumChatFormatting.WHITE + "No message set!");
                     return;
                  }

                  new DelayedTask(() -> {
                     if (this.autoggRandom) {
                        String randomMessage = getRandomMessage(gg_messages, lastGgMessage);
                        lastGgMessage = randomMessage;
                        Meowtils.sendCleanMessage("/ac " + randomMessage);
                     } else {
                        Meowtils.sendCleanMessage("/ac " + this.firstMessage);
                     }

                  }, firstDelay);
                  if (this.sendSecondMessage) {
                     new DelayedTask(() -> {
                        if (this.autoggRandom) {
                           String randomMessage = getRandomMessage(gg_messages, lastGgMessage);
                           lastGgMessage = randomMessage;
                           Meowtils.sendCleanMessage("/ac " + randomMessage);
                        } else {
                           Meowtils.sendCleanMessage("/ac " + this.secondMessage);
                        }

                     }, secondDelay);
                  }

                  activated = true;
               }
            }

            if (this.autoglEnabled && msg.contains("The game starts in " + this.autoglDelay + end) && !msg.contains(":")) {
               if (this.autoglMessage.isEmpty() || gl_messages.isEmpty()) {
                  Meowtils.addMessage(EnumChatFormatting.BLUE + "[AutoGL]: " + EnumChatFormatting.WHITE + "No message set!");
                  return;
               }

               if (this.autoglRandom) {
                  String randomMessage = getRandomMessage(gl_messages, lastGlMessage);
                  lastGlMessage = randomMessage;
                  Meowtils.sendCleanMessage("/ac " + randomMessage);
               } else {
                  Meowtils.sendCleanMessage("/ac " + this.autoglMessage);
               }
            }

         }
      }
   }

   private static String getRandomMessage(ArrayList<String> messages, String lastMessage) {
      if (messages.isEmpty()) {
         return "";
      } else if (messages.size() == 1) {
         return (String)messages.get(0);
      } else {
         String next;
         do {
            next = (String)messages.get(RANDOM.nextInt(messages.size()));
         } while(next.equals(lastMessage));

         return next;
      }
   }

   public static void showGgMessages() {
      if (gg_messages.isEmpty()) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Your AutoGG message list is empty!");
      } else if (gg_messages.size() > 40) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Your AutoGG message list is too large to display, please open the file instead.");
      } else {
         Iterator var0 = gg_messages.iterator();

         while(var0.hasNext()) {
            String text = (String)var0.next();
            Meowtils.addMessage(text);
         }

      }
   }

   public static void showGlMessages() {
      if (gl_messages.isEmpty()) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Your AutoGL message list is empty!");
      } else if (gl_messages.size() > 40) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Your AutoGL message list is too large to display, please open the file instead.");
      } else {
         Iterator var0 = gl_messages.iterator();

         while(var0.hasNext()) {
            String text = (String)var0.next();
            Meowtils.addMessage(text);
         }

      }
   }

   public static void addGgMessage(String msg) {
      gg_messages.add(msg);
      save();
   }

   public static void removeGgMessage(String msg) {
      gg_messages.remove(msg);
      save();
   }

   public static void addGlMessage(String msg) {
      gl_messages.add(msg);
      save();
   }

   public static void removeGlMessage(String msg) {
      gl_messages.remove(msg);
      save();
   }

   public static boolean hasGgMessage(String msg) {
      return gg_messages.contains(msg);
   }

   public static boolean hasGlMessage(String msg) {
      return gl_messages.contains(msg);
   }

   private static void load() {
      boolean initGgList = !AUTOGG_LIST.exists() || AUTOGG_LIST.length() == 0L;
      boolean initGlList = !AUTOGL_LIST.exists() || AUTOGL_LIST.length() == 0L;
      if (initGgList) {
         gg_messages.clear();
         gg_messages.addAll(DEFAULT_GG_MESSAGES);
      } else {
         readGgList();
      }

      if (initGlList) {
         gl_messages.clear();
         gl_messages.addAll(DEFAULT_GL_MESSAGES);
      } else {
         readGlList();
      }

      if (initGlList || initGgList) {
         save();
      }

   }

   private static void readGgList() {
      try {
         Reader reader = new FileReader(AUTOGG_LIST);
         Throwable var1 = null;

         try {
            ArrayList<String> data = (ArrayList)gson.fromJson(reader, TYPE);
            gg_messages = data != null ? data : new ArrayList();
         } catch (Throwable var11) {
            var1 = var11;
            throw var11;
         } finally {
            if (reader != null) {
               if (var1 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var10) {
                     var1.addSuppressed(var10);
                  }
               } else {
                  reader.close();
               }
            }

         }
      } catch (Exception var13) {
         var13.printStackTrace();
         gg_messages = new ArrayList();
      }

   }

   private static void readGlList() {
      try {
         Reader reader = new FileReader(AUTOGL_LIST);
         Throwable var1 = null;

         try {
            ArrayList<String> data = (ArrayList)gson.fromJson(reader, TYPE);
            gl_messages = data != null ? data : new ArrayList();
         } catch (Throwable var11) {
            var1 = var11;
            throw var11;
         } finally {
            if (reader != null) {
               if (var1 != null) {
                  try {
                     reader.close();
                  } catch (Throwable var10) {
                     var1.addSuppressed(var10);
                  }
               } else {
                  reader.close();
               }
            }

         }
      } catch (Exception var13) {
         var13.printStackTrace();
         gl_messages = new ArrayList();
      }

   }

   private static void save() {
      FileWriter writer;
      Throwable var1;
      try {
         writer = new FileWriter(AUTOGG_LIST);
         var1 = null;

         try {
            gson.toJson(gg_messages, writer);
         } catch (Throwable var29) {
            var1 = var29;
            throw var29;
         } finally {
            if (writer != null) {
               if (var1 != null) {
                  try {
                     writer.close();
                  } catch (Throwable var28) {
                     var1.addSuppressed(var28);
                  }
               } else {
                  writer.close();
               }
            }

         }
      } catch (IOException var33) {
         var33.printStackTrace();
      }

      try {
         writer = new FileWriter(AUTOGL_LIST);
         var1 = null;

         try {
            gson.toJson(gl_messages, writer);
         } catch (Throwable var27) {
            var1 = var27;
            throw var27;
         } finally {
            if (writer != null) {
               if (var1 != null) {
                  try {
                     writer.close();
                  } catch (Throwable var26) {
                     var1.addSuppressed(var26);
                  }
               } else {
                  writer.close();
               }
            }

         }
      } catch (IOException var31) {
         var31.printStackTrace();
      }

   }

   public void onReset() {
      activated = false;
   }

   static {
      AUTOGG_LIST = Meowtils.AUTOGG_LIST;
      AUTOGL_LIST = Meowtils.AUTOGL_LIST;
      gson = (new GsonBuilder()).setPrettyPrinting().create();
      TYPE = (new TypeToken<ArrayList<String>>() {
      }).getType();
      gg_messages = new ArrayList();
      gl_messages = new ArrayList();
      RANDOM = new Random();
      lastGgMessage = "";
      lastGlMessage = "";
      activated = false;
      DEFAULT_GG_MESSAGES = Arrays.asList("gg", "Good Game", "gf");
      DEFAULT_GL_MESSAGES = Arrays.asList("Have a nice game!", "glhf");
   }
}
