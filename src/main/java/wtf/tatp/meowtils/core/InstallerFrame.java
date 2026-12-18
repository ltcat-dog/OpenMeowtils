package wtf.tatp.meowtils.core;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Line2D.Float;
import java.awt.geom.Rectangle2D.Double;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class InstallerFrame {
   private static final Color THEME_COLOR = new Color(166, 94, 255);
   private static final Color THEME_LIGHT_COLOR = new Color(189, 140, 255);
   private static final Color THEME_ACCENT_COLOR = new Color(204, 173, 255);
   private static final Color WINDOW_BACKGROUND_COLOR = new Color(20, 20, 20);
   private static final Color WINDOW_BORDER_COLOR = new Color(30, 33, 41);
   private static final Color INFO_TEXT_COLOR = new Color(144, 144, 144);
   private static final Color OPTION_BACKGROUND_COLOR = new Color(32, 32, 32);
   private static final Color OPTION_OUTLINE_COLOR = new Color(44, 44, 50);
   private static final Color OPTION_SELECTED_COLOR;
   private static final Color OPTION_UNSELECTED_COLOR;
   private static final Color FEEDBACK_COLOR;
   private static final Color SUCCESS_COLOR;
   private static final Color ERROR_COLOR;
   private static final FontRenderContext FONT_RENDER_CONTEXT;
   private static final Font FONT_REGULAR;
   private static final Font FONT_BOLD;
   private static final int WINDOW_WIDTH = 920;
   private static final int WINDOW_ROUNDING = 20;
   private static final int WINDOW_BORDER_THICKNESS = 2;
   private static final int HEADER_HEIGHT = 97;
   private static final int HEADER_LINE_HEIGHT = 4;
   private static final int ICON_X = 48;
   private static final int ICON_SIZE = 72;
   private static final int TITLE_X = 156;
   private static final int CONTENT_X = 38;
   private static final int CONTENT_WIDTH = 844;
   private static final int CLOSE_X = 868;
   private static final int MINIMIZE_X = 836;
   private static final int LINK_X = 860;
   private static final int LINK_Y = 155;
   private static final int WINDOW_BUTTON_Y = 36;
   private static final int WINDOW_BUTTON_SIZE = 14;
   private static final float WINDOW_BUTTON_THICKNESS = 2.0F;
   private static final int WINDOW_BUTTON_PADDING = 8;
   private static final int TEXT_X = 64;
   private static final int INFO_TITLE_Y = 149;
   private static final int INFO_TEXT_Y = 175;
   private static final int OPTION_Y = 199;
   private static final int OPTION_HEIGHT = 45;
   private static final int OPTION_GAP = 7;
   private static final int OPTION_ROUNDING = 16;
   private static final int OPTION_OUTLINE_THICKNESS = 2;
   private static final int OPTION_BAR_WIDTH = 2;
   private static final int OPTION_BAR_HEIGHT = 26;
   private static final int OPTIONS_BOTTOM;
   private static final int FOOTER_HEIGHT = 148;
   private static final int WINDOW_HEIGHT;
   private static final int INSTALL_BUTTON_WIDTH = 150;
   private static final int INSTALL_BUTTON_HEIGHT = 40;
   private static final int INSTALL_BUTTON_X = 385;
   private static final int INSTALL_BUTTON_Y;
   private static final int INSTALL_BUTTON_ROUNDING = 14;
   private static final int FEEDBACK_Y;
   private static final int FEEDBACK_LINE_HEIGHT = 22;
   private static final int FOOTER_Y;
   private static final float LINK_UNDERLINE_OFFSET = 2.0F;
   private static final float LINK_UNDERLINE_THICKNESS = 1.6F;
   private static final int LINK_PADDING = 4;
   private static final InstallerFrame.Environment DEFAULT_ENVIRONMENT;
   private static final String AGENT_FOLDER = "Meowtils-Installed";
   private static final String AGENT_TRANSFORMER = "wtf.tatp.meowtils.asm.api.transformers.MeowtilsTransformer";
   private static final String AGENT_EXCLUDE = "wtf/tatp/meowtils/libs/,wtf/tatp/meowtils/asm/api/,com/sun/jna/";
   private static JFrame frame;
   private static JPanel panel;
   private static Point dragOffset;
   private static InstallerFrame.Environment selected;
   private static InstallerFrame.Feedback feedback;
   private static boolean active;
   private static float scale;

   public static void main(String[] args) {
      open();
   }

   public static void open() {
      SwingUtilities.invokeLater(() -> {
         if (frame != null && frame.isDisplayable()) {
            frame.setState(0);
            frame.toFront();
         } else {
            buildFrame();
         }
      });
   }

   private static void closeFrame() {
      if (frame != null) {
         frame.dispose();
         frame = null;
      }

   }

   private static void buildFrame() {
      selected = DEFAULT_ENVIRONMENT;
      feedback = null;
      active = false;
      scale = screenScale();
      BufferedImage icon = loadIcon();
      frame = new JFrame("Meowtils Installer");
      frame.setUndecorated(true);
      frame.setBackground(new Color(0, 0, 0, 0));
      if (icon != null) {
         frame.setIconImage(icon);
      }

      frame.setContentPane(buildContent(icon));
      frame.setSize(Math.round(920.0F * scale), Math.round((float)WINDOW_HEIGHT * scale));
      frame.setLocationRelativeTo((Component)null);
      frame.setDefaultCloseOperation(2);
      frame.setVisible(true);
   }

   private static float screenScale() {
      Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration().getBounds();
      return Math.min((float)screen.width / 1920.0F, (float)screen.height / 1080.0F);
   }

   private static JPanel buildContent(BufferedImage icon) {
      int iconSize = (int)Math.round((double)(72.0F * scale) * GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration().getDefaultTransform().getScaleX());
      final BufferedImage headerIcon;
      if (icon != null) {
         headerIcon = new BufferedImage(iconSize, iconSize, 2);
         Graphics2D g = headerIcon.createGraphics();
         g.drawImage(icon.getScaledInstance(iconSize, iconSize, 4), 0, 0, (ImageObserver)null);
         g.dispose();
      } else {
         headerIcon = null;
      }

      panel = new JPanel((LayoutManager)null) {
         protected void paintComponent(Graphics graphics) {
            Graphics2D g = InstallerFrame.setRenderingHints(graphics);
            g.scale((double)InstallerFrame.scale, (double)InstallerFrame.scale);
            InstallerFrame.drawRect(g, InstallerFrame.WINDOW_BORDER_COLOR, 0, 0, 920, InstallerFrame.WINDOW_HEIGHT, 20);
            InstallerFrame.drawRect(g, InstallerFrame.WINDOW_BACKGROUND_COLOR, 2, 2, 916, InstallerFrame.WINDOW_HEIGHT - 4, 16);
            g.setColor(InstallerFrame.THEME_ACCENT_COLOR);
            g.fillRect(38, 97, 844, 4);
            if (headerIcon != null) {
               g.drawImage(headerIcon, 48, 12, 72, 72, (ImageObserver)null);
            }

            InstallerFrame.drawText(g, "Meowtils", InstallerFrame.convertSize(InstallerFrame.FONT_REGULAR, 36.0F), Color.WHITE, 156.0F, InstallerFrame.centered(0, 97, InstallerFrame.convertSize(InstallerFrame.FONT_REGULAR, 36.0F)), 2);
            InstallerFrame.drawText(g, "Install Meowtils", InstallerFrame.convertSize(InstallerFrame.FONT_BOLD, 20.0F), Color.WHITE, 64.0F, 149, 2);
            InstallerFrame.drawText(g, "Select where you want to use it, files will be created in current directory.", InstallerFrame.convertSize(InstallerFrame.FONT_REGULAR, 12.0F), InstallerFrame.INFO_TEXT_COLOR, 64.0F, 175, 2);
            if (InstallerFrame.feedback != null) {
               String[] lines = InstallerFrame.feedback.text.split("\n");

               for(int i = 0; i < lines.length; ++i) {
                  InstallerFrame.drawText(g, lines[i], InstallerFrame.convertSize(InstallerFrame.FONT_REGULAR, 14.0F), InstallerFrame.feedback.color, 460.0F, InstallerFrame.FEEDBACK_Y + i * 22, 0);
               }
            }

            g.dispose();
         }
      };
      panel.setOpaque(false);
      panel.addMouseListener(new MouseAdapter() {
         public void mousePressed(MouseEvent e) {
            InstallerFrame.dragOffset = e.getPoint();
         }

         public void mouseReleased(MouseEvent e) {
            InstallerFrame.dragOffset = null;
         }
      });
      panel.addMouseMotionListener(new MouseAdapter() {
         public void mouseDragged(MouseEvent e) {
            if (InstallerFrame.dragOffset != null) {
               Point p = e.getLocationOnScreen();
               InstallerFrame.frame.setLocation(p.x - InstallerFrame.dragOffset.x, p.y - InstallerFrame.dragOffset.y);
            }
         }
      });
      InstallerFrame.Environment[] environments = InstallerFrame.Environment.values();

      for(int i = 0; i < environments.length; ++i) {
         InstallerFrame.Environment environment = environments[i];
         int y = 199 + i * 52;
         panel.add(new InstallerFrame.Control(new Rectangle(38, y, 844, 45), () -> {
            if (!active) {
               selected = environment;
               feedback = null;
               panel.repaint();
            }
         }, (gx, hovered) -> {
            boolean isSelected = environment == selected;
            drawRect(gx, OPTION_OUTLINE_COLOR, 38, y, 844, 45, 16);
            drawRect(gx, OPTION_BACKGROUND_COLOR, 40, y + 2, 840, 41, 12);
            gx.setColor(isSelected ? OPTION_SELECTED_COLOR : OPTION_UNSELECTED_COLOR);
            gx.fillRect(38, y + Math.round(9.5F), 2, 26);
            drawText(gx, environment.option, convertSize(FONT_REGULAR, 14.0F), isSelected ? OPTION_SELECTED_COLOR : Color.WHITE, 64.0F, centered(y, 45, convertSize(FONT_REGULAR, 14.0F)), 2);
         }));
      }

      panel.add(new InstallerFrame.Control(new Rectangle(385, INSTALL_BUTTON_Y, 150, 40), () -> {
         run(true);
      }, (gx, hovered) -> {
         drawRect(gx, hovered ? THEME_LIGHT_COLOR : THEME_COLOR, 385, INSTALL_BUTTON_Y, 150, 40, 14);
         drawText(gx, "Install", convertSize(FONT_BOLD, 18.0F), Color.WHITE, 460.0F, centered(INSTALL_BUTTON_Y, 40, convertSize(FONT_BOLD, 18.0F)), 0);
      }));
      addLink("meowtils.dev", convertSize(FONT_REGULAR, 14.0F), THEME_LIGHT_COLOR, 860, 155, 4, () -> {
         try {
            Desktop.getDesktop().browse(new URI("https://docs.meowtils.dev/"));
         } catch (Exception var1) {
         }

      });
      addLink("Uninstall", convertSize(FONT_BOLD, 14.0F), Color.GRAY, 460, FOOTER_Y + 15, 0, () -> {
         run(false);
      });
      panel.add(new InstallerFrame.Control(new Rectangle(828, 28, 30, 30), () -> {
         frame.setState(1);
      }, (gx, hovered) -> {
         float y = 43.0F;
         gx.setColor(hovered ? Color.LIGHT_GRAY : Color.DARK_GRAY);
         gx.setStroke(new BasicStroke(2.0F, 1, 1));
         gx.draw(new Float(837.0F, 43.0F, 849.0F, 43.0F));
      }));
      panel.add(new InstallerFrame.Control(new Rectangle(860, 28, 30, 30), InstallerFrame::closeFrame, (gx, hovered) -> {
         float left = 869.0F;
         float top = 37.0F;
         float right = 881.0F;
         float bottom = 49.0F;
         gx.setColor(hovered ? Color.LIGHT_GRAY : Color.DARK_GRAY);
         gx.setStroke(new BasicStroke(2.0F, 1, 1));
         gx.draw(new Float(869.0F, 37.0F, 881.0F, 49.0F));
         gx.draw(new Float(869.0F, 49.0F, 881.0F, 37.0F));
      }));
      return panel;
   }

   private static void addLink(String text, Font font, Color color, int x, int y, int align, Runnable runnable) {
      TextLayout textLayout = new TextLayout(text, font, FONT_RENDER_CONTEXT);
      Rectangle2D layoutBounds = textLayout.getBounds();
      double left = align == 0 ? (double)x - layoutBounds.getWidth() / 2.0D : (align == 4 ? (double)x - layoutBounds.getWidth() : (double)x);
      Rectangle2D rectangle = new Double(left, (double)y + layoutBounds.getY(), layoutBounds.getWidth(), layoutBounds.getHeight());
      Rectangle2D underline = new Double(rectangle.getX(), (double)((float)y + 2.0F), layoutBounds.getWidth(), 1.600000023841858D);
      Rectangle bounds = rectangle.createUnion(underline).getBounds();
      bounds.grow(4, 4);
      panel.add(new InstallerFrame.Control(bounds, runnable, (g, hovered) -> {
         drawText(g, text, font, color, (float)x, y, align);
         if (hovered) {
            g.setColor(color);
            g.fill(underline);
         }

      }));
   }

   private static void run(boolean install) {
      if (!active) {
         active = true;
         InstallerFrame.Action action = install ? selected.install : selected.uninstall;
         showFeedback(new InstallerFrame.Feedback(install ? "Installing.." : "Uninstalling..", FEEDBACK_COLOR));
         (new Thread(() -> {
            InstallerFrame.Feedback f;
            try {
               f = action.run();
            } catch (Exception var3) {
               f = new InstallerFrame.Feedback("Error: " + (var3.getMessage() != null ? var3.getMessage() : var3.toString()), ERROR_COLOR);
            }

            final InstallerFrame.Feedback finalFeedback = f;
            SwingUtilities.invokeLater(() -> {
               active = false;
               showFeedback(finalFeedback);
            });
         }, "Meowtils Installer")).start();
      }
   }

   private static void showFeedback(InstallerFrame.Feedback f) {
      feedback = f;
      panel.repaint();
   }

   private static Graphics2D setRenderingHints(Graphics graphics) {
      Graphics2D g = (Graphics2D)graphics.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      return g;
   }

   private static void drawRect(Graphics2D g, Color color, int x, int y, int width, int height, int rounding) {
      g.setColor(color);
      g.fill(new java.awt.geom.RoundRectangle2D.Float((float)x, (float)y, (float)width, (float)height, (float)rounding, (float)rounding));
   }

   private static void drawText(Graphics2D g, String text, Font font, Color color, float x, int y, int align) {
      TextLayout textLayout = new TextLayout(text, font, g.getFontRenderContext());
      Rectangle2D layoutBounds = textLayout.getBounds();
      double left = align == 0 ? (double)x - layoutBounds.getWidth() / 2.0D : (align == 4 ? (double)x - layoutBounds.getWidth() : (double)x);
      g.setColor(color);
      textLayout.draw(g, (float)(left - layoutBounds.getX()), (float)y);
   }

   private static int centered(int top, int height, Font font) {
      float h = (float)(-(new TextLayout("H", font, FONT_RENDER_CONTEXT)).getBounds().getY());
      return top + Math.round(((float)height + h) / 2.0F);
   }

   private static Font loadFont(String resource) {
      try {
         InputStream is = InstallerFrame.class.getResourceAsStream(resource);
         Throwable var2 = null;

         Font var3;
         try {
            if (is == null) {
               throw new IOException("Missing " + resource);
            }

            var3 = Font.createFont(0, is).deriveFont(Collections.singletonMap(TextAttribute.KERNING, TextAttribute.KERNING_ON));
         } catch (Throwable var13) {
            var2 = var13;
            throw var13;
         } finally {
            if (is != null) {
               if (var2 != null) {
                  try {
                     is.close();
                  } catch (Throwable var12) {
                     var2.addSuppressed(var12);
                  }
               } else {
                  is.close();
               }
            }

         }

         return var3;
      } catch (Exception var15) {
         return new Font("SansSerif", 0, 1);
      }
   }

   private static Font convertSize(Font f, float p) {
      return f.deriveFont(p * 96.0F / 72.0F);
   }

   private static BufferedImage loadIcon() {
      try {
         InputStream is = InstallerFrame.class.getResourceAsStream("/meowtils/textures/installer/icon.png");
         Throwable var1 = null;

         BufferedImage var2;
         try {
            var2 = is != null ? ImageIO.read(is) : null;
         } catch (Throwable var12) {
            var1 = var12;
            throw var12;
         } finally {
            if (is != null) {
               if (var1 != null) {
                  try {
                     is.close();
                  } catch (Throwable var11) {
                     var1.addSuppressed(var11);
                  }
               } else {
                  is.close();
               }
            }

         }

         return var2;
      } catch (IOException var14) {
         return null;
      }
   }

   private static void copyArgument() throws Exception {
      File outputDir = createAgentFiles();
      List<String> output = runAgent(outputDir, "lunar-argument", "--config", (new File(outputDir, "agent-mods.json")).getAbsolutePath());
      String arg = null;
      Iterator var3 = output.iterator();

      while(var3.hasNext()) {
         String line = (String)var3.next();
         if (line.startsWith("-javaagent:")) {
            arg = line.trim();
         }
      }

      if (arg == null) {
         throw new IOException("The agent did not return a JVM argument.");
      } else {
         final String finalArg = arg;
         SwingUtilities.invokeAndWait(() -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(finalArg), (ClipboardOwner)null);
         });
      }
   }

   private static void badlionInstall() throws Exception {
      File outputDir = createAgentFiles();
      runAgent(outputDir, "setup-badlion", "--config", (new File(outputDir, "agent-mods.json")).getAbsolutePath());
   }

   private static void badlionUndo() throws Exception {
      File outputDir = agentFolder();
      extractAgent(outputDir);
      runAgent(outputDir, "setup-badlion", "--restore");
   }

   private static File agentFolder() throws Exception {
      File jarFile = new File(InstallerFrame.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      File outputDir = new File(jarFile.getParentFile(), "Meowtils-Installed");
      if (!outputDir.isDirectory() && !outputDir.mkdirs()) {
         throw new IOException("Could not create " + outputDir);
      } else {
         return outputDir;
      }
   }

   private static void extractAgent(File outputDir) throws Exception {
      InputStream is = InstallerFrame.class.getResourceAsStream("/Mod-Agent.meowtils");
      Throwable var2 = null;

      try {
         if (is == null) {
            throw new IllegalStateException("Mod-Agent not found in resources.");
         }

         Files.copy(is, (new File(outputDir, "Mod-Agent.jar")).toPath(), new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
      } catch (Throwable var11) {
         var2 = var11;
         throw var11;
      } finally {
         if (is != null) {
            if (var2 != null) {
               try {
                  is.close();
               } catch (Throwable var10) {
                  var2.addSuppressed(var10);
               }
            } else {
               is.close();
            }
         }

      }

   }

   private static File createAgentFiles() throws Exception {
      File jarFile = new File(InstallerFrame.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      File outputDir = agentFolder();
      File modJar = new File(outputDir, "Meowtils.jar");
      File agentJson = new File(outputDir, "agent-mods.json");
      if (!jarFile.getCanonicalFile().equals(modJar.getCanonicalFile())) {
         Files.copy(jarFile.toPath(), modJar.toPath(), StandardCopyOption.REPLACE_EXISTING);
      }

      extractAgent(outputDir);
      String json = "{\n  \"mods\": [\n    {\n      \"jar\": \"Meowtils.jar\",\n      \"asm\": \"wtf.tatp.meowtils.asm.api.transformers.MeowtilsTransformer\",\n      \"exclude\": \"wtf/tatp/meowtils/libs/,wtf/tatp/meowtils/asm/api/,com/sun/jna/\"\n    }\n  ]\n}\n";
      Files.write(agentJson.toPath(), "{\n  \"mods\": [\n    {\n      \"jar\": \"Meowtils.jar\",\n      \"asm\": \"wtf.tatp.meowtils.asm.api.transformers.MeowtilsTransformer\",\n      \"exclude\": \"wtf/tatp/meowtils/libs/,wtf/tatp/meowtils/asm/api/,com/sun/jna/\"\n    }\n  ]\n}\n".getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
      return outputDir;
   }

   private static List<String> runAgent(File outputDir, String... args) throws Exception {
      String executable = System.getProperty("os.name", "").startsWith("Windows") ? "java.exe" : "java";
      File java = new File(new File(System.getProperty("java.home"), "bin"), executable);
      List<String> command = new ArrayList(Arrays.asList(java.getAbsolutePath(), "-jar", (new File(outputDir, "Mod-Agent.jar")).getAbsolutePath()));
      command.addAll(Arrays.asList(args));
      Process process = (new ProcessBuilder(command)).redirectErrorStream(true).start();
      List<String> lines = new ArrayList();
      BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), Charset.defaultCharset()));
      Throwable var8 = null;

      try {
         String line;
         try {
            while((line = reader.readLine()) != null) {
               lines.add(line);
            }
         } catch (Throwable var17) {
            var8 = var17;
            throw var17;
         }
      } finally {
         if (reader != null) {
            if (var8 != null) {
               try {
                  reader.close();
               } catch (Throwable var16) {
                  var8.addSuppressed(var16);
               }
            } else {
               reader.close();
            }
         }

      }

      if (process.waitFor() != 0) {
         Iterator var19 = lines.iterator();

         String line;
         do {
            if (!var19.hasNext()) {
               throw new IOException(lines.isEmpty() ? "The agent exited with an error." : (String)lines.get(lines.size() - 1));
            }

            line = (String)var19.next();
         } while(!line.startsWith("Error: "));

         throw new IOException(line.substring("Error: ".length()));
      } else {
         return lines;
      }
   }

   static {
      OPTION_SELECTED_COLOR = THEME_COLOR;
      OPTION_UNSELECTED_COLOR = new Color(160, 160, 160);
      FEEDBACK_COLOR = new Color(150, 150, 150);
      SUCCESS_COLOR = new Color(92, 247, 110);
      ERROR_COLOR = new Color(247, 77, 77);
      FONT_RENDER_CONTEXT = new FontRenderContext((AffineTransform)null, true, true);
      FONT_REGULAR = loadFont("/meowtils/fonts/Roboto-Regular.ttf");
      FONT_BOLD = loadFont("/meowtils/fonts/Roboto-Bold.ttf");
      OPTIONS_BOTTOM = 199 + InstallerFrame.Environment.values().length * 52 - 7;
      WINDOW_HEIGHT = OPTIONS_BOTTOM + 148;
      INSTALL_BUTTON_Y = OPTIONS_BOTTOM + 18;
      FEEDBACK_Y = INSTALL_BUTTON_Y + 40 + 26;
      FOOTER_Y = WINDOW_HEIGHT - 33;
      DEFAULT_ENVIRONMENT = InstallerFrame.Environment.FORGE;
      selected = DEFAULT_ENVIRONMENT;
      scale = 1.0F;
   }

   private interface Painter {
      void paint(Graphics2D var1, boolean var2);
   }

   private static final class Control extends JComponent {
      private final InstallerFrame.Painter painter;
      private boolean hovered;

      Control(Rectangle rectangle, Runnable runnable, InstallerFrame.Painter painter) {
         this.painter = painter;
         this.setBounds(Math.round((float)rectangle.x * InstallerFrame.scale), Math.round((float)rectangle.y * InstallerFrame.scale), Math.round((float)rectangle.width * InstallerFrame.scale), Math.round((float)rectangle.height * InstallerFrame.scale));
         this.setCursor(Cursor.getPredefinedCursor(12));
         this.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
               Control.this.hovered = true;
               Control.this.repaint();
            }

            public void mouseExited(MouseEvent e) {
               Control.this.hovered = false;
               Control.this.repaint();
            }

            public void mouseReleased(MouseEvent e) {
               if (SwingUtilities.isLeftMouseButton(e) && Control.this.contains(e.getPoint())) {
                  runnable.run();
               }

            }
         });
      }

      protected void paintComponent(Graphics graphics) {
         Graphics2D g = InstallerFrame.setRenderingHints(graphics);
         g.translate(-this.getX(), -this.getY());
         g.scale((double)InstallerFrame.scale, (double)InstallerFrame.scale);
         this.painter.paint(g, this.hovered);
         g.dispose();
      }
   }

   private static final class Feedback {
      final String text;
      final Color color;

      Feedback(String text, Color color) {
         this.text = text;
         this.color = color;
      }
   }

   private interface Action {
      InstallerFrame.Feedback run() throws Exception;
   }

   private static enum Environment {
      VANILLA("Vanilla 1.8.9", () -> {
         InstallerFrame.copyArgument();
         return new InstallerFrame.Feedback("JVM argument was copied to your clipboard.\nAdd it to the JVM arguments field in your launcher.", InstallerFrame.SUCCESS_COLOR);
      }, () -> {
         return new InstallerFrame.Feedback("To uninstall, remove the agent argument from the JVM arguments field in your launcher.", InstallerFrame.ERROR_COLOR);
      }),
      FORGE("Forge 1.8.9", () -> {
         return new InstallerFrame.Feedback("Place the Meowtils.jar file in your Forge mods folder.", InstallerFrame.FEEDBACK_COLOR);
      }, () -> {
         return new InstallerFrame.Feedback("To uninstall, remove the Meowtils.jar from your Forge mods folder.", InstallerFrame.ERROR_COLOR);
      }),
      ORNITHE("Ornithe 1.8.9", () -> {
         return new InstallerFrame.Feedback("Place the Meowtils.jar file in your mods folder.", InstallerFrame.FEEDBACK_COLOR);
      }, () -> {
         return new InstallerFrame.Feedback("To uninstall, remove the Meowtils.jar from your mods folder.", InstallerFrame.ERROR_COLOR);
      }),
      LUNAR("Lunar Client 1.8.9", () -> {
         InstallerFrame.copyArgument();
         return new InstallerFrame.Feedback("JVM argument was copied to your clipboard. Add it to JVM arguments in launcher settings.\nThis requires advanced mode in Lunar Launcher settings.", InstallerFrame.SUCCESS_COLOR);
      }, () -> {
         return new InstallerFrame.Feedback("To uninstall, remove the JVM arguments in Lunar Launcher settings.", InstallerFrame.ERROR_COLOR);
      }),
      BADLION("Badlion Client 1.8.9", () -> {
         InstallerFrame.badlionInstall();
         return new InstallerFrame.Feedback("Installed, launch Badlion like usual.\nIf Lunar Launcher was open, quit it completely and install again.", InstallerFrame.SUCCESS_COLOR);
      }, () -> {
         InstallerFrame.badlionUndo();
         return new InstallerFrame.Feedback("Uninstalled Meowtils from Badlion Client.", InstallerFrame.FEEDBACK_COLOR);
      });

      final String option;
      final InstallerFrame.Action install;
      final InstallerFrame.Action uninstall;

      private Environment(String option, InstallerFrame.Action install, InstallerFrame.Action uninstall) {
         this.option = option;
         this.install = install;
         this.uninstall = uninstall;
      }
   }
}
