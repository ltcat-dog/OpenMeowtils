import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassWriter;
import wtf.tatp.meowtils.libs.asm.commons.ClassRemapper;
import wtf.tatp.meowtils.libs.asm.commons.Remapper;

/**
 * Remaps compiled MCP classes back to Notch/OBF names using 1.8.9-mcp-srg-obf.csv
 * so that Meowtils' runtime remapper can adapt them to Vanilla, Forge, or Fabric.
 */
public final class McpToObfRemapper extends Remapper {
    private final Map<String, String> classMcpToObf = new HashMap<>();
    private final Map<String, String> methodMcpToObf = new HashMap<>();
    private final Map<String, String> fieldMcpToObf = new HashMap<>();
    private final Map<String, String[]> supertypes = new HashMap<>();
    private final ClassLoader loader;

    public McpToObfRemapper(InputStream csvStream, ClassLoader loader) throws IOException {
        super(589824);
        this.loader = loader;
        loadCsv(csvStream);
    }

    private void loadCsv(InputStream is) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalStateException("Empty mapping CSV");
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 5) continue;
                String type = parts[0];
                String obfOwner = parts[1];
                String obfNameDesc = parts[2];
                String mcpName = parts[4];
                if ("class".equals(type)) {
                    if (!obfNameDesc.isEmpty() && !mcpName.isEmpty()) {
                        classMcpToObf.put(mcpName, obfNameDesc);
                    }
                } else if ("field".equals(type)) {
                    String mcpOwner = classMcpToObf.getOrDefault(obfOwner, obfOwner);
                    // classMcpToObf maps mcp -> obf; build reverse lookup later if needed
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 4) {
            System.err.println("Usage: McpToObfRemapper <csv> <mcMcpJar> <inputClassesDir> <outputClassesDir>");
            System.exit(1);
        }
        File csvFile = new File(args[0]);
        File mcMcpJar = new File(args[1]);
        Path inDir = Paths.get(args[2]);
        Path outDir = Paths.get(args[3]);

        URLClassLoader cl = new URLClassLoader(new URL[]{
            inDir.toUri().toURL(),
            mcMcpJar.toURI().toURL()
        }, McpToObfRemapper.class.getClassLoader());

        McpToObfRemapper remapper = createFromCsv(csvFile, cl);
        int remappedCount = 0;
        int copiedCount = 0;

        List<Path> files = new ArrayList<>();
        Files.walk(inDir).filter(Files::isRegularFile).forEach(files::add);
        for (Path src : files) {
            String rel = inDir.relativize(src).toString().replace('\\', '/');
            Path dst = outDir.resolve(rel);
            Files.createDirectories(dst.getParent());
            if (rel.endsWith(".class")) {
                String internal = rel.substring(0, rel.length() - 6);
                byte[] bytes = Files.readAllBytes(src);
                if (isOwnRemappableClass(internal)) {
                    ClassReader cr = new ClassReader(bytes);
                    ClassWriter cw = new ClassWriter(cr, 0);
                    cr.accept(new ClassRemapper(cw, remapper), 0);
                    Files.write(dst, cw.toByteArray());
                    remappedCount++;
                    continue;
                }
                copiedCount++;
            }
            Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
        }
        System.out.println("[McpToObfRemapper] Remapped " + remappedCount + " classes to OBF, copied " + copiedCount + " classes.");
    }

    private static boolean isOwnRemappableClass(String internalName) {
        return internalName.startsWith("wtf/tatp/meowtils/")
            && !internalName.startsWith("wtf/tatp/meowtils/libs/")
            && !internalName.startsWith("wtf/tatp/meowtils/asm/api/");
    }

    private static McpToObfRemapper createFromCsv(File csvFile, ClassLoader cl) throws IOException {
        List<String[]> rows = new ArrayList<>();
        Map<String, String> obfToMcpClass = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 5) continue;
                rows.add(parts);
                if ("class".equals(parts[0]) && !parts[2].isEmpty() && !parts[4].isEmpty()) {
                    obfToMcpClass.put(parts[2], parts[4]);
                }
            }
        }
        McpToObfRemapper r = new McpToObfRemapper(new ByteArrayInputStream("type\n".getBytes(StandardCharsets.UTF_8)), cl);
        for (Map.Entry<String, String> e : obfToMcpClass.entrySet()) {
            r.classMcpToObf.put(e.getValue(), e.getKey());
        }
        for (String[] parts : rows) {
            String type = parts[0];
            String obfOwner = parts[1];
            String obfNameDesc = parts[2];
            String mcpName = parts[4];
            if (mcpName.isEmpty()) continue;
            String mcpOwner = obfToMcpClass.getOrDefault(obfOwner, obfOwner);
            if ("field".equals(type)) {
                r.fieldMcpToObf.put(mcpOwner + "." + mcpName, obfNameDesc);
            } else if ("method".equals(type)) {
                int sp = obfNameDesc.indexOf(' ');
                if (sp >= 0) {
                    String obfName = obfNameDesc.substring(0, sp);
                    String obfDesc = obfNameDesc.substring(sp + 1);
                    String mcpDesc = r.remapMethodDesc(obfDesc, obfToMcpClass);
                    r.methodMcpToObf.put(mcpOwner + "." + mcpName + mcpDesc, obfName);
                }
            }
        }
        return r;
    }

    private String remapMethodDesc(String desc, Map<String, String> classMap) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int semi = desc.indexOf(';', i);
                if (semi < 0) break;
                String cls = desc.substring(i + 1, semi);
                sb.append('L').append(classMap.getOrDefault(cls, cls)).append(';');
                i = semi + 1;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    @Override
    public String map(String internalName) {
        return classMcpToObf.getOrDefault(internalName, internalName);
    }

    @Override
    public String mapMethodName(String owner, String name, String descriptor) {
        for (String type : hierarchyOf(owner)) {
            String mapped = methodMcpToObf.get(type + "." + name + descriptor);
            if (mapped != null) return mapped;
        }
        return name;
    }

    @Override
    public String mapFieldName(String owner, String name, String descriptor) {
        for (String type : hierarchyOf(owner)) {
            String mapped = fieldMcpToObf.get(type + "." + name);
            if (mapped != null) return mapped;
        }
        return name;
    }

    private List<String> hierarchyOf(String owner) {
        List<String> result = new ArrayList<>();
        Deque<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        queue.add(owner);
        while (!queue.isEmpty() && result.size() < 64) {
            String type = queue.poll();
            if (type == null || type.startsWith("java/") || !visited.add(type)) continue;
            result.add(type);
            Collections.addAll(queue, supertypesOf(type));
        }
        return result;
    }

    private String[] supertypesOf(String mcpName) {
        String[] cached = supertypes.get(mcpName);
        if (cached != null) return cached;
        String[] result = new String[0];
        try (InputStream is = loader.getResourceAsStream(mcpName + ".class")) {
            if (is != null) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int len;
                while ((len = is.read(buf)) != -1) out.write(buf, 0, len);
                ClassReader cr = new ClassReader(out.toByteArray());
                List<String> types = new ArrayList<>();
                if (cr.getSuperName() != null) types.add(cr.getSuperName());
                Collections.addAll(types, cr.getInterfaces());
                result = types.toArray(new String[0]);
            }
        } catch (Exception ignored) {
        }
        supertypes.put(mcpName, result);
        return result;
    }
}
