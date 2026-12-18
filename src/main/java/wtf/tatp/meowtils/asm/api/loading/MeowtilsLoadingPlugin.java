package wtf.tatp.meowtils.asm.api.loading;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.MCVersion;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.Name;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.SortingIndex;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.TransformerExclusions;

@Name("Meowtils")
@MCVersion("1.8.9")
@SortingIndex(1001)
@TransformerExclusions({"wtf.tatp.meowtils.asm.api.", "wtf.tatp.meowtils.libs."})
public class MeowtilsLoadingPlugin implements IFMLLoadingPlugin {
   public String[] getASMTransformerClass() {
      return new String[0];
   }

   public String getModContainerClass() {
      return null;
   }

   public String getSetupClass() {
      System.out.println("[Meowtils] Returned setup class: MeowtilsLoadingSetup");
      return "wtf.tatp.meowtils.asm.api.loading.MeowtilsLoadingSetup";
   }

   public void injectData(Map<String, Object> map) {
   }

   public String getAccessTransformerClass() {
      return null;
   }
}
