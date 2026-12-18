package wtf.tatp.meowtils.manager.icons;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import wtf.tatp.meowtils.Meowtils;

public class IconManager {
   private static final List<IconProvider> PROVIDERS = new ArrayList();

   public static void register(IconProvider provider) {
      if (provider != null) {
         PROVIDERS.add(provider);
      }
   }

   public static String buildPrefix(GameProfile profile, boolean tablist, boolean nametag) {
      StringBuilder result = new StringBuilder();
      Iterator var4 = PROVIDERS.iterator();

      while(var4.hasNext()) {
         IconProvider provider = (IconProvider)var4.next();

         try {
            String prefix = provider.getPrefix(profile, tablist, nametag);
            if (prefix != null) {
               result.append(prefix);
            }
         } catch (Throwable var7) {
            Meowtils.error("Icon prefix build failed in: " + provider.getClass() + ", " + var7);
            Meowtils.addMessage(EnumChatFormatting.RED + "Error while building prefix (this should not be ignored): " + provider.getClass().getSimpleName());
         }
      }

      return result.toString();
   }

   public static String buildSuffix(GameProfile profile, boolean tablist, boolean nametag) {
      StringBuilder result = new StringBuilder();
      Iterator var4 = PROVIDERS.iterator();

      while(var4.hasNext()) {
         IconProvider provider = (IconProvider)var4.next();

         try {
            String suffix = provider.getSuffix(profile, tablist, nametag);
            if (suffix != null) {
               result.append(suffix);
            }
         } catch (Throwable var7) {
            Meowtils.error("Icon suffix build failed in: " + provider.getClass() + ", " + var7);
            Meowtils.addMessage(EnumChatFormatting.RED + "Error while building suffix (this should not be ignored): " + provider.getClass().getSimpleName());
         }
      }

      return result.toString();
   }
}
