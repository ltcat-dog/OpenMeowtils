package wtf.tatp.meowtils.asm.api.mappings;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import wtf.tatp.meowtils.libs.asm.Type;

public class MappingRegistry {
   private static final String TINY_HEADER = "v1\tofficial\tintermediary";
   private final EnumMap<MappingRegistry.Namespace, Map<String, MappingRegistry.ClassMapping>> classesByName = new EnumMap(MappingRegistry.Namespace.class);
   private final EnumMap<MappingRegistry.Namespace, Map<String, MappingRegistry.MethodMapping>> methodsBySignature = new EnumMap(MappingRegistry.Namespace.class);
   private final EnumMap<MappingRegistry.Namespace, Map<String, MappingRegistry.FieldMapping>> fieldsBySignature = new EnumMap(MappingRegistry.Namespace.class);
   private final Map<String, MappingRegistry.MethodMapping> methodsBySrgName = new HashMap();
   private final Map<String, MappingRegistry.FieldMapping> fieldsBySrgName = new HashMap();
   private final Map<String, List<MappingRegistry.MethodMapping>> methodsByName = new HashMap();
   private final Map<String, List<MappingRegistry.FieldMapping>> fieldsByName = new HashMap();
   private int classCount;
   private int fieldCount;
   private int methodCount;

   public MappingRegistry() {
      MappingRegistry.Namespace[] var1 = MappingRegistry.Namespace.values();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         MappingRegistry.Namespace n = var1[var3];
         this.classesByName.put(n, new HashMap());
         this.methodsBySignature.put(n, new HashMap());
         this.fieldsBySignature.put(n, new HashMap());
      }

   }

   public static MappingRegistry load(InputStream normal, InputStream intermediary) throws Exception {
      MappingRegistry registry = new MappingRegistry();
      Map<String, String> intermediaryClasses = new HashMap();
      Map<String, String> intermediaryFields = new HashMap();
      Map<String, String> intermediaryMethods = new HashMap();
      if (intermediary != null) {
         parseIntermediary(intermediary, intermediaryClasses, intermediaryFields, intermediaryMethods);
      }

      BufferedReader reader = new BufferedReader(new InputStreamReader(normal, StandardCharsets.UTF_8));
      List<List<String>> rows = new ArrayList();
      boolean first = true;

      String line;
      while((line = reader.readLine()) != null) {
         if (first) {
            first = false;
         } else {
            List<String> parts = parseCsvLine(line);
            if (parts.size() >= 5) {
               rows.add(parts);
            }
         }
      }

      Iterator var27 = rows.iterator();

      String type;
      String obfOwner;
      String obfNameDesc;
      while(var27.hasNext()) {
         List<String> row = (List)var27.next();
         if ("class".equals(column(row, 0))) {
            String obfName = column(row, 2);
            type = column(row, 3);
            obfOwner = emptyTo(column(row, 4), type);
            if (!obfName.isEmpty() && !type.isEmpty()) {
               obfNameDesc = (String)intermediaryClasses.getOrDefault(obfName, obfName);
               registry.addClass(new MappingRegistry.ClassMapping(obfName, type, obfOwner, obfNameDesc));
            }
         }
      }

      Map<String, String> srgToIntermediary = new HashMap();
      Iterator var29 = rows.iterator();

      String mcpName;
      String intermediaryName;
      List row;
      while(var29.hasNext()) {
         row = (List)var29.next();
         if ("method".equals(column(row, 0))) {
            type = column(row, 1);
            obfOwner = column(row, 2);
            obfNameDesc = column(row, 3);
            if (obfNameDesc.startsWith("func_")) {
               int i = obfOwner.indexOf(32);
               mcpName = i >= 0 ? obfOwner.substring(0, i) : obfOwner;
               String obfDesc = i >= 0 ? obfOwner.substring(i + 1) : "";
               intermediaryName = (String)intermediaryMethods.get(methodKey(type, mcpName, obfDesc));
               if (intermediaryName != null) {
                  srgToIntermediary.put(obfNameDesc, intermediaryName);
               }
            }
         }
      }

      var29 = rows.iterator();

      while(true) {
         do {
            if (!var29.hasNext()) {
               return registry;
            }

            row = (List)var29.next();
            type = column(row, 0);
         } while(!"field".equals(type) && !"method".equals(type));

         obfOwner = column(row, 1);
         obfNameDesc = column(row, 2);
         String srgName = column(row, 3);
         mcpName = emptyTo(column(row, 4), srgName);
         if (!obfOwner.isEmpty() && !obfNameDesc.isEmpty() && !srgName.isEmpty()) {
            MappingRegistry.ClassMapping owner = registry.classByName(MappingRegistry.Namespace.OBF, obfOwner);
            if (owner == null) {
               owner = new MappingRegistry.ClassMapping(obfOwner, obfOwner, obfOwner, (String)intermediaryClasses.getOrDefault(obfOwner, obfOwner));
               registry.addClass(owner);
            }

            if ("field".equals(type)) {
               intermediaryName = (String)intermediaryFields.getOrDefault(fieldKey(obfOwner, obfNameDesc), obfNameDesc);
               MappingRegistry.FieldMapping field = new MappingRegistry.FieldMapping(owner, obfNameDesc, srgName, mcpName, intermediaryName);
               registry.addField(field);
            } else {
               int spaceIndex = obfNameDesc.indexOf(32);
               String obfName = spaceIndex >= 0 ? obfNameDesc.substring(0, spaceIndex) : obfNameDesc;
               String obfDesc = spaceIndex >= 0 ? obfNameDesc.substring(spaceIndex + 1) : "";
               String srgDesc = registry.remapDescriptor(obfDesc, MappingRegistry.Namespace.SRG);
               String mcpDesc = registry.remapDescriptor(obfDesc, MappingRegistry.Namespace.MCP);
               intermediaryName = (String)intermediaryMethods.get(methodKey(obfOwner, obfName, obfDesc));
               if (intermediaryName == null) {
                  intermediaryName = (String)srgToIntermediary.getOrDefault(srgName, obfName);
               }

               String intermediaryDesc = registry.remapDescriptor(obfDesc, MappingRegistry.Namespace.INTERMEDIARY);
               MappingRegistry.MethodMapping method = new MappingRegistry.MethodMapping(owner, obfName, obfDesc, srgName, srgDesc, mcpName, mcpDesc, intermediaryName, intermediaryDesc);
               registry.addMethod(method);
            }
         }
      }
   }

   private static void parseIntermediary(InputStream is, Map<String, String> classes, Map<String, String> fields, Map<String, String> methods) throws IOException {
      BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
      String header = reader.readLine();
      if (!"v1\tofficial\tintermediary".equals(header)) {
         throw new IllegalStateException("Unsupported tiny header: " + header);
      } else {
         String line;
         while((line = reader.readLine()) != null) {
            String[] parts = line.split("\t");
            String var8 = parts[0];
            byte var9 = -1;
            switch(var8.hashCode()) {
            case -2024225567:
               if (var8.equals("METHOD")) {
                  var9 = 2;
               }
               break;
            case 64205144:
               if (var8.equals("CLASS")) {
                  var9 = 0;
               }
               break;
            case 66889946:
               if (var8.equals("FIELD")) {
                  var9 = 1;
               }
            }

            switch(var9) {
            case 0:
               classes.put(parts[1], parts[2]);
               break;
            case 1:
               fields.put(fieldKey(parts[1], parts[3]), parts[4]);
               break;
            case 2:
               methods.put(methodKey(parts[1], parts[3], parts[2]), parts[4]);
            }
         }

      }
   }

   public int classCount() {
      return this.classCount;
   }

   public int fieldCount() {
      return this.fieldCount;
   }

   public int methodCount() {
      return this.methodCount;
   }

   public MappingRegistry.MethodMapping findMethodBySrgName(String name) {
      return (MappingRegistry.MethodMapping)this.methodsBySrgName.get(name);
   }

   public MappingRegistry.FieldMapping findFieldBySrgName(String name) {
      return (MappingRegistry.FieldMapping)this.fieldsBySrgName.get(name);
   }

   public List<MappingRegistry.MethodMapping> methodsNamed(String name) {
      return (List)this.methodsByName.getOrDefault(name, Collections.emptyList());
   }

   public List<MappingRegistry.FieldMapping> fieldsNamed(String name) {
      return (List)this.fieldsByName.getOrDefault(name, Collections.emptyList());
   }

   public String mapClass(String internalName, MappingRegistry.Namespace from, MappingRegistry.Namespace to) {
      if (internalName == null) {
         return null;
      } else {
         MappingRegistry.ClassMapping mapping = this.classByName(from, internalName);
         return mapping == null ? internalName : mapping.name(to);
      }
   }

   public String mapClass(String internalName, MappingRegistry.Namespace targetNamespace) {
      if (internalName == null) {
         return null;
      } else {
         MappingRegistry.ClassMapping mapping = this.findClass(internalName);
         return mapping == null ? internalName : mapping.name(targetNamespace);
      }
   }

   public MappingRegistry.MethodMapping findMethod(MappingRegistry.Namespace n, String owner, String name, String descriptor) {
      return (MappingRegistry.MethodMapping)((Map)this.methodsBySignature.get(n)).get(methodKey(owner, name, descriptor));
   }

   public MappingRegistry.FieldMapping findField(MappingRegistry.Namespace n, String owner, String name) {
      return (MappingRegistry.FieldMapping)((Map)this.fieldsBySignature.get(n)).get(fieldKey(owner, name));
   }

   private static String methodKey(String owner, String name, String descriptor) {
      return owner + '\u0000' + name + '\u0000' + descriptor;
   }

   private static String fieldKey(String owner, String name) {
      return owner + '\u0000' + name;
   }

   public String remapDescriptor(String desc, MappingRegistry.Namespace targetNamespace) {
      if (desc != null && !desc.isEmpty()) {
         try {
            if (desc.charAt(0) != '(') {
               return this.remapType(Type.getType(desc), targetNamespace).getDescriptor();
            } else {
               Type methodType = Type.getMethodType(desc);
               Type[] args = methodType.getArgumentTypes();
               StringBuilder sb = new StringBuilder("(");
               Type[] var6 = args;
               int var7 = args.length;

               for(int var8 = 0; var8 < var7; ++var8) {
                  Type arg = var6[var8];
                  sb.append(this.remapType(arg, targetNamespace));
               }

               sb.append(")").append(this.remapType(methodType.getReturnType(), targetNamespace));
               return sb.toString();
            }
         } catch (RuntimeException var10) {
            return desc;
         }
      } else {
         return desc;
      }
   }

   private Type remapType(Type type, MappingRegistry.Namespace targetNamespace) {
      switch(type.getSort()) {
      case 9:
         StringBuilder prefix = new StringBuilder();

         for(int i = 0; i < type.getDimensions(); ++i) {
            prefix.append('[');
         }

         return Type.getType(prefix + this.remapType(type.getElementType(), targetNamespace).getDescriptor());
      case 10:
         return Type.getObjectType(this.mapClassToward(type.getInternalName(), targetNamespace));
      default:
         return type;
      }
   }

   private String mapClassToward(String internalName, MappingRegistry.Namespace targetNamespace) {
      MappingRegistry.ClassMapping mapping = this.findClass(internalName);
      return mapping != null ? mapping.name(targetNamespace) : internalName;
   }

   private void addClass(MappingRegistry.ClassMapping mapping) {
      ++this.classCount;
      MappingRegistry.Namespace[] var2 = MappingRegistry.Namespace.values();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         MappingRegistry.Namespace n = var2[var4];
         ((Map)this.classesByName.get(n)).put(mapping.name(n), mapping);
      }

   }

   private void addField(MappingRegistry.FieldMapping mapping) {
      ++this.fieldCount;
      if (!mapping.srgName.isEmpty() && !mapping.srgName.equals(mapping.obfName)) {
         this.fieldsBySrgName.putIfAbsent(mapping.srgName, mapping);
      }

      MappingRegistry.Namespace[] var2 = MappingRegistry.Namespace.values();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         MappingRegistry.Namespace n = var2[var4];
         ((Map)this.fieldsBySignature.get(n)).put(fieldKey(mapping.ownerName(n), mapping.name(n)), mapping);
      }

      ((List)this.fieldsByName.computeIfAbsent(mapping.mcpName, (k) -> {
         return new ArrayList();
      })).add(mapping);
      if (!mapping.srgName.equals(mapping.mcpName)) {
         ((List)this.fieldsByName.computeIfAbsent(mapping.srgName, (k) -> {
            return new ArrayList();
         })).add(mapping);
      }

   }

   private void addMethod(MappingRegistry.MethodMapping mapping) {
      ++this.methodCount;
      if (!mapping.srgName.isEmpty() && !mapping.srgName.equals(mapping.obfName)) {
         this.methodsBySrgName.putIfAbsent(mapping.srgName, mapping);
      }

      MappingRegistry.Namespace[] var2 = MappingRegistry.Namespace.values();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         MappingRegistry.Namespace n = var2[var4];
         ((Map)this.methodsBySignature.get(n)).put(methodKey(mapping.ownerName(n), mapping.name(n), mapping.desc(n)), mapping);
      }

      ((List)this.methodsByName.computeIfAbsent(mapping.mcpName, (k) -> {
         return new ArrayList();
      })).add(mapping);
      if (!mapping.srgName.equals(mapping.mcpName)) {
         ((List)this.methodsByName.computeIfAbsent(mapping.srgName, (k) -> {
            return new ArrayList();
         })).add(mapping);
      }

   }

   private MappingRegistry.ClassMapping findClass(String internalName) {
      MappingRegistry.Namespace[] var2 = MappingRegistry.Namespace.values();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         MappingRegistry.Namespace n = var2[var4];
         MappingRegistry.ClassMapping mapping = this.classByName(n, internalName);
         if (mapping != null) {
            return mapping;
         }
      }

      return null;
   }

   public MappingRegistry.ClassMapping classByName(MappingRegistry.Namespace n, String internalName) {
      return (MappingRegistry.ClassMapping)((Map)this.classesByName.get(n)).get(internalName);
   }

   private static String column(List<String> row, int index) {
      return index < row.size() ? ((String)row.get(index)).trim() : "";
   }

   private static String emptyTo(String value, String fallback) {
      return value != null && !value.isEmpty() ? value : fallback;
   }

   private static List<String> parseCsvLine(String line) {
      List<String> values = new ArrayList();
      StringBuilder current = new StringBuilder();
      boolean quoted = false;

      for(int i = 0; i < line.length(); ++i) {
         char c = line.charAt(i);
         if (c == '"') {
            if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
               current.append('"');
               ++i;
            } else {
               quoted = !quoted;
            }
         } else if (c == ',' && !quoted) {
            values.add(current.toString());
            current.setLength(0);
         } else {
            current.append(c);
         }
      }

      values.add(current.toString());
      return values;
   }

   public static class MethodMapping {
      public final MappingRegistry.ClassMapping owner;
      public final String obfName;
      public final String obfDesc;
      public final String srgName;
      public final String srgDesc;
      public final String mcpName;
      public final String mcpDesc;
      public final String intermediaryName;
      public final String intermediaryDesc;

      MethodMapping(MappingRegistry.ClassMapping owner, String obfName, String obfDesc, String srgName, String srgDesc, String mcpName, String mcpDesc, String intermediaryName, String intermediaryDesc) {
         this.owner = owner;
         this.obfName = obfName;
         this.obfDesc = obfDesc;
         this.srgName = srgName;
         this.srgDesc = srgDesc;
         this.mcpName = mcpName;
         this.mcpDesc = mcpDesc;
         this.intermediaryName = intermediaryName;
         this.intermediaryDesc = intermediaryDesc;
      }

      public String ownerName(MappingRegistry.Namespace n) {
         return this.owner.name(n);
      }

      public String name(MappingRegistry.Namespace n) {
         switch(n) {
         case OBF:
            return this.obfName;
         case SRG:
            return this.srgName;
         case MCP:
            return this.mcpName;
         case INTERMEDIARY:
            return this.intermediaryName;
         default:
            throw new IllegalArgumentException("Unknown namespace: " + n);
         }
      }

      public String desc(MappingRegistry.Namespace n) {
         switch(n) {
         case OBF:
            return this.obfDesc;
         case SRG:
            return this.srgDesc;
         case MCP:
            return this.mcpDesc;
         case INTERMEDIARY:
            return this.intermediaryDesc;
         default:
            throw new IllegalArgumentException("Unknown namespace: " + n);
         }
      }
   }

   public static class FieldMapping {
      public final MappingRegistry.ClassMapping owner;
      public final String obfName;
      public final String srgName;
      public final String mcpName;
      public final String intermediaryName;

      FieldMapping(MappingRegistry.ClassMapping owner, String obfName, String srgName, String mcpName, String intermediaryName) {
         this.owner = owner;
         this.obfName = obfName;
         this.srgName = srgName;
         this.mcpName = mcpName;
         this.intermediaryName = intermediaryName;
      }

      public String ownerName(MappingRegistry.Namespace n) {
         return this.owner.name(n);
      }

      public String name(MappingRegistry.Namespace n) {
         switch(n) {
         case OBF:
            return this.obfName;
         case SRG:
            return this.srgName;
         case MCP:
            return this.mcpName;
         case INTERMEDIARY:
            return this.intermediaryName;
         default:
            throw new IllegalArgumentException("Unknown namespace: " + n);
         }
      }
   }

   public static class ClassMapping {
      public final String obfName;
      public final String srgName;
      public final String mcpName;
      public final String intermediaryName;

      ClassMapping(String obfName, String srgName, String mcpName, String intermediaryName) {
         this.obfName = obfName;
         this.srgName = srgName;
         this.mcpName = mcpName;
         this.intermediaryName = intermediaryName;
      }

      public String name(MappingRegistry.Namespace n) {
         switch(n) {
         case OBF:
            return this.obfName;
         case SRG:
            return this.srgName;
         case MCP:
            return this.mcpName;
         case INTERMEDIARY:
            return this.intermediaryName;
         default:
            throw new IllegalArgumentException("Unknown namespace: " + n);
         }
      }
   }

   public static enum Namespace {
      OBF,
      SRG,
      MCP,
      INTERMEDIARY;
   }
}
