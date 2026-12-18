package wtf.tatp.meowtils.asm.api.mappings;

import java.io.InputStream;
import wtf.tatp.meowtils.asm.api.enums.MappingType;

public class MappingEnvironment {
   private static final String NORMAL_MAPPINGS = "/meowtils/mappings/1.8.9-mcp-srg-obf.csv";
   private static final String CALAMUS_MAPPINGS = "/meowtils/mappings/1.8.9-calamus.tiny";
   private static final String VANILLA_CLASS = "ave";
   private static final String MCP_CLASS = "net/minecraft/client/Minecraft";
   private static final String FORGE_CLASS = "net/minecraftforge/common/MinecraftForge";
   private static final String LUNAR_CLASS = "com/moonsworth/lunar/genesis/Genesis";
   private static final String BADLION_CLASS = "net/badlion/a/mk";
   private static final String INTERMEDIARY_CLASS = "net/minecraft/unmapped/C_71252617";
   private static volatile MappingType current;
   private static volatile MappingRegistry mappings;
   private static volatile boolean intermediary = false;
   private static volatile boolean forge = false;
   private static volatile boolean vanilla = false;
   private static volatile boolean lunar = false;
   private static volatile boolean badlion = false;

   public static boolean isIntermediary() {
      init();
      return intermediary;
   }

   public static boolean isForge() {
      init();
      return forge;
   }

   public static boolean isVanilla() {
      init();
      return vanilla;
   }

   public static boolean isLunar() {
      init();
      return lunar;
   }

   public static boolean isBadlion() {
      init();
      return badlion;
   }

   public static void init() {
      if (current == null) {
         Class var0 = MappingEnvironment.class;
         synchronized(MappingEnvironment.class) {
            if (current == null) {
               mappings = loadMappings();
               current = detect();
               print("Initialized mapping environment");
            }
         }
      }
   }

   public static MappingType getCurrent() {
      init();
      return current;
   }

   public static MappingRegistry getMappings() {
      init();
      return mappings;
   }

   private static MappingRegistry loadMappings() {
      try {
         InputStream normal = MappingEnvironment.class.getResourceAsStream("/meowtils/mappings/1.8.9-mcp-srg-obf.csv");
         Throwable var1 = null;

         Object var5;
         try {
            InputStream intermediary = MappingEnvironment.class.getResourceAsStream("/meowtils/mappings/1.8.9-calamus.tiny");
            Throwable var3 = null;

            try {
               Object mappings;
               try {
                  if (normal == null) {
                     print("Mappings not found: /meowtils/mappings/1.8.9-mcp-srg-obf.csv");
                     mappings = new MappingRegistry();
                     return (MappingRegistry)mappings;
                  }

                  if (intermediary == null) {
                     print("Intermediary mappings not found: /meowtils/mappings/1.8.9-calamus.tiny, names will fall back to VANILLA");
                  }

                  mappings = MappingRegistry.load(normal, intermediary);
                  print("Loaded mappings: " + ((MappingRegistry)mappings).classCount() + " classes, " + ((MappingRegistry)mappings).methodCount() + " methods, " + ((MappingRegistry)mappings).fieldCount() + " fields");
                  var5 = mappings;
               } catch (Throwable var33) {
                  mappings = var33;
                  var3 = var33;
                  throw var33;
               }
            } finally {
               if (intermediary != null) {
                  if (var3 != null) {
                     try {
                        intermediary.close();
                     } catch (Throwable var32) {
                        var3.addSuppressed(var32);
                     }
                  } else {
                     intermediary.close();
                  }
               }

            }
         } catch (Throwable var35) {
            var1 = var35;
            throw var35;
         } finally {
            if (normal != null) {
               if (var1 != null) {
                  try {
                     normal.close();
                  } catch (Throwable var31) {
                     var1.addSuppressed(var31);
                  }
               } else {
                  normal.close();
               }
            }

         }

         return (MappingRegistry)var5;
      } catch (Exception var37) {
         print("Failed to load mappings /meowtils/mappings/1.8.9-mcp-srg-obf.csv: " + var37);
         throw new RuntimeException("Failed to load Meowtils mappings", var37);
      }
   }

   private static MappingType detect() {
      if (classExists("net/minecraft/unmapped/C_71252617")) {
         print("Detected environment: ORNITHE/INTERMEDIARY");
         intermediary = true;
         return MappingType.INTERMEDIARY;
      } else if (classExists("com/moonsworth/lunar/genesis/Genesis") && !classExists("net/minecraftforge/common/MinecraftForge")) {
         if (!classExists("net/minecraft/client/Minecraft")) {
            print("MCP class not found, lunar class cache is probably used");
         }

         print("Detected environment: LUNAR/MCP");
         lunar = true;
         return MappingType.MCP;
      } else if (classExists("net/badlion/a/mk") && !classExists("net/minecraftforge/common/MinecraftForge")) {
         print("Detected environment: BADLION/OBF");
         badlion = true;
         return MappingType.VANILLA;
      } else if (classExists("ave") && !classExists("net/minecraftforge/common/MinecraftForge")) {
         print("Detected environment: VANILLA/OBF");
         vanilla = true;
         return MappingType.VANILLA;
      } else if (classExists("net/minecraftforge/common/MinecraftForge") && !classExists("com/moonsworth/lunar/genesis/Genesis") && !classExists("net/badlion/a/mk")) {
         print("Detected environment: FORGE/SRG");
         forge = true;
         return MappingType.SRG;
      } else if (classExists("net/minecraftforge/common/MinecraftForge") && classExists("com/moonsworth/lunar/genesis/Genesis")) {
         print("Detected environment: LUNAR/SRG");
         forge = true;
         return MappingType.SRG;
      } else {
         print("Unable to detect environment, defaulting to PLAIN/MCP");
         return MappingType.MCP;
      }
   }

   private static boolean classExists(String name) {
      String resource = name.replace('.', '/') + ".class";

      try {
         ClassLoader loader = Thread.currentThread().getContextClassLoader();
         if (loader != null && loader.getResource(resource) != null) {
            print("Found " + name);
            return true;
         }

         ClassLoader ownLoader = MappingEnvironment.class.getClassLoader();
         if (ownLoader != null && ownLoader.getResource(resource) != null) {
            print("Found " + name);
            return true;
         }
      } catch (Throwable var4) {
      }

      print("Unable to find " + name);
      return false;
   }

   private static void print(String text) {
      System.out.println("[Meowtils] " + text);
   }
}
