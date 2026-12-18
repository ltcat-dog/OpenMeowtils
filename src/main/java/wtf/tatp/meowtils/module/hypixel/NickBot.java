package wtf.tatp.meowtils.module.hypixel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S33PacketUpdateSign;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent.Serializer;
import org.lwjgl.input.Keyboard;
import wtf.tatp.meowtils.Meowtils;
import wtf.tatp.meowtils.config.Config;
import wtf.tatp.meowtils.event.ChatReceivedEvent;
import wtf.tatp.meowtils.event.ClientTickEvent;
import wtf.tatp.meowtils.event.GuiOpenEvent;
import wtf.tatp.meowtils.event.ReceivePacketEvent;
import wtf.tatp.meowtils.event.RenderGameOverlayEvent;
import wtf.tatp.meowtils.event.api.EventPriority;
import wtf.tatp.meowtils.event.api.EventTarget;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.gui.values.ButtonValue;
import wtf.tatp.meowtils.gui.values.CheckValue;
import wtf.tatp.meowtils.gui.values.NoteValue;
import wtf.tatp.meowtils.gui.values.SliderValue;
import wtf.tatp.meowtils.gui.values.ToggleValue;
import wtf.tatp.meowtils.reflect.reflections.ReflectGuiScreenBook;
import wtf.tatp.meowtils.util.ColorUtil;
import wtf.tatp.meowtils.util.DelayedTask;

public class NickBot extends Module {
   @Config
   public boolean enabled = false;
   @Config
   public int key = 0;
   @Config
   public int delay = 500;
   @Config
   public boolean fourChar = true;
   @Config
   public boolean maxChar = false;
   @Config
   public boolean legacyNicks = true;
   @Config
   public boolean customWords = true;
   @Config
   public boolean plainText = false;
   @Config
   public boolean specialAffix = true;
   @Config
   public boolean autoAccept = true;
   @Config
   public boolean ignoreLimboKick = false;
   @Config
   public boolean listSkippedNicks = false;
   private static final File NICK_LIST;
   private static final Gson gson;
   private static final Type TYPE;
   private static Set<String> list;
   private static boolean active;
   private static String currentNick;
   private static int skippedNicks;
   private static boolean leavingLimbo;
   private static final String LIMBO_SIGN = "Use /limbo for more info.";
   private static final Map<Character, Character> ALT_LETTERS;

   public NickBot() {
      super("NickBot", Module.Category.Hypixel);
      this.tag(Module.ModuleTag.SAFE);
      this.tooltip("Automatically reroll nicks on Hypixel. Press ESC to stop it.\n§d/nickbot §f- For more info about commands");
      this.addNote(new NoteValue("Currently in beta.", NoteValue.Type.UNFINISHED));
      this.addSlider(new SliderValue("Delay", 0.0D, 2000.0D, 50.0D, "ms", "delay", this, Integer.TYPE));
      this.addButton(new ButtonValue("Start", 5.0F, NickBot::start));
      this.addToggle(new ToggleValue("Auto accept good nick", "autoAccept", this));
      this.addToggle(new ToggleValue("Ignore limbo kick", "ignoreLimboKick", this));
      this.addToggle(new ToggleValue("List skipped nicks", "listSkippedNicks", this));
      this.addCheck(new CheckValue("Legacy nicks", "legacyNicks", this));
      this.addCheck(new CheckValue("Four char", "fourChar", this));
      this.addCheck(new CheckValue("Max char", "maxChar", this));
      this.addCheck(new CheckValue("Plain text", "plainText", this));
      this.addCheck(new CheckValue("Special affixes", "specialAffix", this));
      this.addCheck(new CheckValue("Custom words", "customWords", this));
   }

   public static void init() {
      load();
   }

   @EventTarget
   public void onGuiOpen(GuiOpenEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (event.getGui() instanceof GuiScreenBook) {
            if (active) {
               int clickDelay = this.delay / 50;
               GuiScreenBook book = (GuiScreenBook)event.getGui();
               if (book == null) {
                  Meowtils.addMessage(EnumChatFormatting.RED + "Unable to find book.");
                  stop();
               } else {
                  new DelayedTask(() -> {
                     if (active) {
                        if (!(this.mc.currentScreen instanceof GuiScreenBook)) {
                           stop();
                        } else {
                           String text = getBookText(book);
                           if (text == null) {
                              Meowtils.addMessage(EnumChatFormatting.RED + "Unable to find book text.");
                              stop();
                           } else if (text.contains("Uh-oh!")) {
                              new DelayedTask(() -> {
                                 Meowtils.sendCleanMessage("/nick help setrandom");
                                 Meowtils.addMessage(EnumChatFormatting.RED + "Error occurred, rolling nick again.");
                                 ++skippedNicks;
                              }, 40);
                           } else {
                              if (text.contains("USE NAME") && text.contains("TRY AGAIN")) {
                                 String nick = extractNick(text);
                                 if (nick == null || nick.isEmpty()) {
                                    Meowtils.addMessage(EnumChatFormatting.RED + "Nick was null or empty.");
                                    stop();
                                    return;
                                 }

                                 if (this.listSkippedNicks) {
                                    Meowtils.addMessage("Skipped: " + EnumChatFormatting.RED.toString() + EnumChatFormatting.ITALIC + nick);
                                 }

                                 if (isGoodNick(nick)) {
                                    if (this.autoAccept) {
                                       Meowtils.sendCleanMessage("/nick actuallyset " + nick);
                                    }

                                    Meowtils.addMessage("Skipped nicks: " + EnumChatFormatting.YELLOW + skippedNicks);
                                    active = false;
                                    skippedNicks = 0;
                                 } else {
                                    Meowtils.sendCleanMessage("/nick help setrandom");
                                    ++skippedNicks;
                                 }
                              } else if (text.contains("TRY AGAIN")) {
                                 Meowtils.addMessage(EnumChatFormatting.RED + "An error occured in " + EnumChatFormatting.BLUE + "NickBot" + EnumChatFormatting.RED + ", re-rolling...");
                                 Meowtils.sendCleanMessage("/nick help setrandom");
                              } else {
                                 stop();
                              }

                           }
                        }
                     }
                  }, clickDelay);
               }
            }
         }
      }
   }

   @EventTarget(
      priority = EventPriority.LOW
   )
   public void onChatReceived(ChatReceivedEvent event) {
      if (event.getType() == 0) {
         String msg = event.getComponent().getUnformattedText();
         if (active) {
            if (msg.contains("You are now nicked as ")) {
               currentNick = msg.replace("You are now nicked as ", "").replace("!", "").replace(" ", "");
               Meowtils.sendCleanMessage("/nick help setrandom");
            } else if (msg.equals("You are not allowed to do this!")) {
               active = false;
               Meowtils.addMessage(EnumChatFormatting.RED + "Unable to nick.");
            }

            event.setCancelled(true);
         }

      }
   }

   @EventTarget
   public void onReceivePacket(ReceivePacketEvent event) {
      if (this.ignoreLimboKick && !active && !leavingLimbo) {
         if (event.getPacket() instanceof S33PacketUpdateSign) {
            if (isLimboSign(((S33PacketUpdateSign)event.getPacket()).getLines())) {
               leavingLimbo = true;
               Meowtils.addMessage(EnumChatFormatting.BLUE + "NickBot" + EnumChatFormatting.WHITE + ": Ignoring limbo..");
               new DelayedTask(() -> {
                  Meowtils.sendCleanMessage("/lobby");
                  new DelayedTask(() -> {
                     leavingLimbo = false;
                     start();
                  }, 20);
               }, 10);
            }
         }
      }
   }

   private static boolean isLimboSign(IChatComponent[] lines) {
      if (lines == null) {
         return false;
      } else {
         StringBuilder text = new StringBuilder();
         IChatComponent[] var2 = lines;
         int var3 = lines.length;

         for(int var4 = 0; var4 < var3; ++var4) {
            IChatComponent line = var2[var4];
            if (line != null) {
               String s = EnumChatFormatting.getTextWithoutFormattingCodes(line.getUnformattedText()).trim();
               if (!s.isEmpty()) {
                  if (text.length() > 0) {
                     text.append(' ');
                  }

                  text.append(s);
               }
            }
         }

         return text.toString().contains("Use /limbo for more info.");
      }
   }

   @EventTarget
   public void onClientTick(ClientTickEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (!Keyboard.isKeyDown(0)) {
            if (active) {
               if (Keyboard.isKeyDown(1)) {
                  stop();
               }

            }
         }
      }
   }

   @EventTarget
   public void onRenderGameOverlay(RenderGameOverlayEvent event) {
      if (this.mc.thePlayer != null && this.mc.theWorld != null) {
         if (this.mc.currentScreen instanceof GuiScreenBook && active) {
            Meowtils.drawString("NickBot Active", 10, 10, 1.0F, -1);
            Meowtils.drawString("Press " + EnumChatFormatting.RED + "ESC" + EnumChatFormatting.WHITE + " to stop.", 10, 20, 1.0F, -1);
            Meowtils.drawString("Skipped nicks: " + EnumChatFormatting.GREEN + skippedNicks, 10, 30, 1.0F, -1);
         }

      }
   }

   private static String getBookText(GuiScreenBook gui) {
      ItemStack book = ReflectGuiScreenBook.INSTANCE.getBookObj(gui);
      if (book != null && book.hasTagCompound()) {
         NBTTagList pages = book.getTagCompound().getTagList("pages", 8);
         return pages.tagCount() == 0 ? null : jsonSerializer(pages.getStringTagAt(0));
      } else {
         return null;
      }
   }

   private static String jsonSerializer(String bookText) {
      try {
         IChatComponent c = Serializer.jsonToComponent(bookText);
         return c.getUnformattedText();
      } catch (Exception var2) {
         return EnumChatFormatting.getTextWithoutFormattingCodes(bookText);
      }
   }

   private static boolean isGoodNick(String nick) {
      NickBot n = (NickBot)Module.get(NickBot.class);
      String lower = nick.toLowerCase();
      String normalized = normalizeAlt(lower);
      if (currentNick.toLowerCase().equals(lower)) {
         return false;
      } else if ((lower.startsWith("xx") || lower.endsWith("xx")) && n.specialAffix) {
         return true;
      } else if (lower.length() == 4 && n.fourChar) {
         Meowtils.addMessage("Four char nick: " + EnumChatFormatting.YELLOW + nick);
         return true;
      } else if (lower.length() == 16 && normalized.matches("^[a-z]+$") && n.maxChar) {
         Meowtils.addMessage("Max char nick: " + EnumChatFormatting.YELLOW + nick);
         return true;
      } else if (normalized.matches("^[a-z_]+$") && n.plainText) {
         Meowtils.addMessage("Plain text nick: " + EnumChatFormatting.YELLOW + nick);
         return true;
      } else {
         if (Character.isUpperCase(lower.charAt(0)) && n.legacyNicks) {
            for(int i = 1; i < lower.length(); ++i) {
               if (Character.isUpperCase(lower.charAt(i))) {
                  return false;
               }
            }

            char last = 0;
            int count = 1;

            for(int i = 0; i < lower.length(); ++i) {
               char c = lower.charAt(i);
               if ("aeiouy".indexOf(c) >= 0 && c == last) {
                  ++count;
                  if (count >= 3) {
                     Meowtils.addMessage("Legacy nick: " + EnumChatFormatting.YELLOW + nick);
                     return true;
                  }
               } else {
                  last = c;
                  count = 1;
               }
            }
         }

         if ((matches(lower) || matches(normalized)) && n.customWords) {
            Meowtils.addMessage("Nick matched list: " + EnumChatFormatting.YELLOW + nick);
            return true;
         } else {
            return false;
         }
      }
   }

   private static String extractNick(String text) {
      if (text == null) {
         return null;
      } else {
         String[] lines = text.split("\n");
         return lines[1] == null ? null : ColorUtil.unformattedText(lines[1].trim());
      }
   }

   private static String normalizeAlt(String nick) {
      StringBuilder sb = new StringBuilder();
      char[] var2 = nick.toCharArray();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         char c = var2[var4];
         sb.append(ALT_LETTERS.getOrDefault(c, c));
      }

      return sb.toString();
   }

   public static void start() {
      if (!((NickBot)Module.get(NickBot.class)).enabled) {
         Meowtils.addMessage("Enable " + EnumChatFormatting.BLUE + "NickBot" + EnumChatFormatting.WHITE + " module to use this!");
      } else {
         active = true;
         Meowtils.sendCleanMessage("/nick reuse");
         Meowtils.addMessage(EnumChatFormatting.GREEN + "Started " + EnumChatFormatting.BLUE + "NickBot" + EnumChatFormatting.GREEN + ".");
      }
   }

   public static void stop() {
      active = false;
      Meowtils.addMessage(EnumChatFormatting.RED + "Stopped " + EnumChatFormatting.BLUE + "NickBot" + EnumChatFormatting.RED + ".");
   }

   public static boolean matches(String name) {
      if (name == null) {
         return false;
      } else {
         name = name.toLowerCase();
         Iterator var1 = list.iterator();

         while(var1.hasNext()) {
            String entry = (String)var1.next();
            if (entry != null && entry.length() >= 2) {
               char type = entry.charAt(0);
               String value = entry.substring(1).toLowerCase();
               switch(type) {
               case '<':
                  if (name.startsWith(value)) {
                     return true;
                  }
                  break;
               case '=':
                  if (name.equals(value)) {
                     return true;
                  }
                  break;
               case '>':
                  if (name.endsWith(value)) {
                     return true;
                  }
                  break;
               case '?':
                  if (name.contains(value)) {
                     return true;
                  }
                  break;
               default:
                  if (name.contains(entry)) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static void showList() {
      if (list.isEmpty()) {
         Meowtils.addMessage(EnumChatFormatting.RED + "Your list is empty!");
      } else {
         Iterator var0 = list.iterator();

         while(var0.hasNext()) {
            String text = (String)var0.next();
            Meowtils.addMessage(text);
         }

      }
   }

   public static boolean hasEntry(String name) {
      name = name.toLowerCase().replace(" ", "");
      return list.contains(name);
   }

   public static void addName(String name) {
      name = name.toLowerCase().replace(" ", "");
      list.add(name);
      save();
   }

   public static void removeName(String name) {
      name = name.toLowerCase().replace(" ", "");
      list.remove(name);
      save();
   }

   private static void load() {
      if (NICK_LIST.exists()) {
         try {
            Reader reader = new FileReader(NICK_LIST);
            Throwable var1 = null;

            try {
               list = (Set)gson.fromJson(reader, TYPE);
               if (list == null) {
                  list = new HashSet();
               }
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
         }

      }
   }

   private static void save() {
      try {
         Writer writer = new FileWriter(NICK_LIST);
         Throwable var1 = null;

         try {
            gson.toJson(list, writer);
         } catch (Throwable var11) {
            var1 = var11;
            throw var11;
         } finally {
            if (writer != null) {
               if (var1 != null) {
                  try {
                     writer.close();
                  } catch (Throwable var10) {
                     var1.addSuppressed(var10);
                  }
               } else {
                  writer.close();
               }
            }

         }
      } catch (IOException var13) {
         var13.printStackTrace();
      }

   }

   public void onReset() {
      active = false;
      currentNick = "";
      leavingLimbo = false;
   }

   static {
      NICK_LIST = Meowtils.NICKBOT_LIST;
      gson = (new GsonBuilder()).setPrettyPrinting().create();
      TYPE = (new TypeToken<Set<String>>() {
      }).getType();
      list = new HashSet();
      active = false;
      currentNick = "";
      skippedNicks = 0;
      leavingLimbo = false;
      ALT_LETTERS = new HashMap();
      ALT_LETTERS.put('0', 'o');
      ALT_LETTERS.put('1', 'i');
      ALT_LETTERS.put('3', 'e');
      ALT_LETTERS.put('4', 'a');
      ALT_LETTERS.put('5', 's');
      ALT_LETTERS.put('6', 'g');
      ALT_LETTERS.put('7', 't');
      ALT_LETTERS.put('8', 'b');
      ALT_LETTERS.put('9', 'g');
   }
}
