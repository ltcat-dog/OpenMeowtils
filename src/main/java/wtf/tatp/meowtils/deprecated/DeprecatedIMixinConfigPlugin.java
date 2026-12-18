package wtf.tatp.meowtils.deprecated;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.awt.Desktop.Action;
import java.net.URI;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map.Entry;
import javax.swing.Icon;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import wtf.tatp.meowtils.core.InstallerFrame;

public final class DeprecatedIMixinConfigPlugin implements IMixinConfigPlugin {
   private static final String MINECRAFT_CLASS = "net.minecraft.client.Minecraft";
   private static final String ALERT_CLASS = "wtf.tatp.meowtils.deprecated.DeprecatedAlert";
   private static final String DIALOG_MESSAGE = "Meowtils was updated, in order to load it on Lunar Client you will need to re-install.";
   private static final String INSTALL_URL = "https://docs.meowtils.dev/guides/installation/";

   public void onLoad(String mixinPackage) {
      if (Boolean.getBoolean("meowtils.agent.injected")) {
         Thread thread = new Thread(DeprecatedIMixinConfigPlugin::run, "Meowtils deprecated alert");
         thread.setDaemon(true);
         thread.start();
      }
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return false;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   private static void run() {
      showDialog();

      try {
         Thread gameThread;
         while((gameThread = findThreadInMinecraft()) == null) {
            Thread.sleep(1000L);
         }

         Class.forName("wtf.tatp.meowtils.deprecated.DeprecatedAlert", true, gameThread.getContextClassLoader()).getMethod("run").invoke((Object)null);
      } catch (Throwable var1) {
         showFailMessage(var1);
      }

   }

   private static void showDialog() {
      try {
         if (GraphicsEnvironment.isHeadless()) {
            return;
         }

         if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac")) {
            return;
         }

         SwingUtilities.invokeLater(() -> {
            try {
               JOptionPane pane = new JOptionPane("Meowtils was updated, in order to load it on Lunar Client you will need to re-install.", 2, -1, (Icon)null, new Object[]{"OK", "Install", "Docs"}, "OK");
               JDialog dialog = pane.createDialog("Meowtils");
               dialog.setAlwaysOnTop(true);
               dialog.setVisible(true);
               Object selectedValue = pane.getValue();
               if ("Install".equals(selectedValue)) {
                  InstallerFrame.open();
               }

               if ("Docs".equals(selectedValue) && Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.BROWSE)) {
                  Desktop.getDesktop().browse(new URI("https://docs.meowtils.dev/guides/installation/"));
               }
            } catch (Throwable var3) {
               showFailMessage(var3);
            }

         });
      } catch (Throwable var1) {
         showFailMessage(var1);
      }

   }

   private static Thread findThreadInMinecraft() {
      Iterator var0 = Thread.getAllStackTraces().entrySet().iterator();

      while(var0.hasNext()) {
         Entry<Thread, StackTraceElement[]> entry = (Entry)var0.next();
         StackTraceElement[] var2 = (StackTraceElement[])entry.getValue();
         int var3 = var2.length;

         for(int var4 = 0; var4 < var3; ++var4) {
            StackTraceElement frame = var2[var4];
            if (frame.getClassName().equals("net.minecraft.client.Minecraft")) {
               return (Thread)entry.getKey();
            }
         }
      }

      return null;
   }

   private static void showFailMessage(Throwable t) {
      System.out.println("[Meowtils] Deprecated lunar-agent, re-install Meowtils - " + t);
   }
}
