package wtf.tatp.meowtils.util;

import java.util.function.Supplier;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.gui.Module;
import wtf.tatp.meowtils.module.meowtils.Settings;

public class Prefix {
   private static Supplier<String> prefixSupplier = Prefix::meowtilsPrefix;

   public static String getPrefix() {
      return (String)prefixSupplier.get();
   }

   public static void setPrefix(String prefix) {
      if (prefix != null) {
         setSupplier(() -> {
            return prefix;
         });
      }
   }

   public static void resetPrefix() {
      prefixSupplier = Prefix::meowtilsPrefix;
   }

   private static void setSupplier(Supplier<String> supplier) {
      prefixSupplier = supplier;
   }

   private static String meowtilsPrefix() {
      Settings s = (Settings)Module.get(Settings.class);
      String prefixCase = s.lowerCase ? "m" : "M";
      String boldPrefixCase = s.lowerCase ? EnumChatFormatting.BOLD + "m" : EnumChatFormatting.BOLD + "M";
      String firstBracket = s.usePrefixArrow ? "" : EnumChatFormatting.GRAY + "[";
      String secondBracket = s.usePrefixArrow ? "" : EnumChatFormatting.GRAY + "] ";
      String arrow = s.usePrefixArrow ? EnumChatFormatting.DARK_GRAY + " » " : "";
      String firstBracketCustom = s.usePrefixArrow ? "" : ColorUtil.getColorFromString(s.themeFirstBracket) + "[";
      String secondBracketCustom = s.usePrefixArrow ? "" : ColorUtil.getColorFromString(s.themeSecondBracket) + "] ";
      String arrowCustom = s.usePrefixArrow ? ColorUtil.getColorFromString(s.themeArrow) + " » " : "";
      String var9 = s.prefix;
      byte var10 = -1;
      switch(var9.hashCode()) {
      case -1965582497:
         if (var9.equals("Nebula")) {
            var10 = 3;
         }
         break;
      case -1085510111:
         if (var9.equals("Default")) {
            var10 = 0;
         }
         break;
      case 65834:
         if (var9.equals("Air")) {
            var10 = 4;
         }
         break;
      case 2189910:
         if (var9.equals("Fire")) {
            var10 = 2;
         }
         break;
      case 2413312:
         if (var9.equals("Myau")) {
            var10 = 1;
         }
         break;
      case 79860828:
         if (var9.equals("Short")) {
            var10 = 6;
         }
         break;
      case 2029746065:
         if (var9.equals("Custom")) {
            var10 = 5;
         }
      }

      switch(var10) {
      case 0:
         return firstBracket + EnumChatFormatting.BLUE + prefixCase + EnumChatFormatting.DARK_AQUA + "e" + EnumChatFormatting.AQUA + "o" + EnumChatFormatting.WHITE + "w" + secondBracket + arrow + EnumChatFormatting.WHITE;
      case 1:
         return firstBracket + EnumChatFormatting.RED + prefixCase + EnumChatFormatting.GOLD + "e" + EnumChatFormatting.YELLOW + "o" + EnumChatFormatting.GREEN + "w" + secondBracket + arrow + EnumChatFormatting.WHITE;
      case 2:
         return firstBracket + EnumChatFormatting.YELLOW + prefixCase + EnumChatFormatting.GOLD + "e" + EnumChatFormatting.RED + "o" + EnumChatFormatting.DARK_RED + "w" + secondBracket + arrow + EnumChatFormatting.WHITE;
      case 3:
         return firstBracket + EnumChatFormatting.DARK_RED + prefixCase + EnumChatFormatting.RED + "e" + EnumChatFormatting.LIGHT_PURPLE + "o" + EnumChatFormatting.DARK_PURPLE + "w" + secondBracket + arrow + EnumChatFormatting.WHITE;
      case 4:
         return firstBracket + EnumChatFormatting.AQUA + prefixCase + EnumChatFormatting.WHITE + "e" + EnumChatFormatting.GRAY + "o" + EnumChatFormatting.DARK_GRAY + "w" + secondBracket + arrow + EnumChatFormatting.WHITE;
      case 5:
         return firstBracketCustom + ColorUtil.getColorFromString(s.themeM) + prefixCase + ColorUtil.getColorFromString(s.themeE) + "e" + ColorUtil.getColorFromString(s.themeO) + "o" + ColorUtil.getColorFromString(s.themeW) + "w" + secondBracketCustom + arrowCustom + EnumChatFormatting.WHITE;
      case 6:
         return firstBracketCustom + ColorUtil.getColorFromString(s.themeM) + boldPrefixCase + secondBracketCustom + arrowCustom + EnumChatFormatting.WHITE;
      default:
         return EnumChatFormatting.GRAY + "[" + EnumChatFormatting.BLUE + prefixCase + EnumChatFormatting.DARK_AQUA + "e" + EnumChatFormatting.AQUA + "o" + EnumChatFormatting.WHITE + "w" + EnumChatFormatting.GRAY + "] " + EnumChatFormatting.WHITE;
      }
   }
}
