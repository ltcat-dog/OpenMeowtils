package wtf.tatp.meowtils.asm.api.mappings;

import wtf.tatp.meowtils.asm.api.enums.MappingType;

public class MappedName {
   public final String mcp;
   public final String srg;
   public final String intermediary;
   public final String vanilla;

   public MappedName(String mcp, String srg, String intermediary, String vanilla) {
      this.mcp = mcp;
      this.srg = srg;
      this.intermediary = intermediary;
      this.vanilla = vanilla;
   }

   public String resolve(MappingType type) {
      switch(type) {
      case MCP:
         return this.mcp;
      case SRG:
         return this.srg;
      case INTERMEDIARY:
         return this.intermediary;
      case VANILLA:
         return this.vanilla;
      default:
         throw new IllegalStateException("Unknown mapping type: " + type);
      }
   }
}
