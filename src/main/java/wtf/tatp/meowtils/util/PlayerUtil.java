package wtf.tatp.meowtils.util;

import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;

public class PlayerUtil {
   public static boolean isNicked(GameProfile profile) {
      if (Minecraft.getMinecraft().getNetHandler() == null) {
         return false;
      } else if (profile == null) {
         return false;
      } else {
         UUID uuid = profile.getId();
         if (uuid == null) {
            return false;
         } else {
            return uuid.version() == 1;
         }
      }
   }

   public static GameProfile getProfile(String name) {
      Minecraft mc = Minecraft.getMinecraft();
      if (name != null && !name.isEmpty()) {
         if (!mc.isCallingFromMinecraftThread()) {
            return null;
         } else {
            NetHandlerPlayClient netHandler = mc.getNetHandler();
            if (netHandler == null) {
               return null;
            } else {
               Iterator var3 = netHandler.getPlayerInfoMap().iterator();

               NetworkPlayerInfo info;
               do {
                  if (!var3.hasNext()) {
                     return null;
                  }

                  info = (NetworkPlayerInfo)var3.next();
               } while(info == null || !info.getGameProfile().getName().equalsIgnoreCase(name));

               return info.getGameProfile();
            }
         }
      } else {
         return null;
      }
   }
}
