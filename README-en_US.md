<p align="center">
  <a href="README.md">日本語</a> ・
  <a href="README-zh_CN.md">简体中文</a> ・
  <strong>English</strong>
</p>

# Meowtils 2.1.0

A Minecraft 1.8.9 (Vanilla / Forge 11.15.1.2318 / Fabric) client utility mod.

**Based on:** `Meowtils-2.1.0` (release JAR: `Meowtils-2.1.0.jar`, SHA-256: `FB0B9867695C130813905642916C7EF6E69616B4ED29A00C93A61CEED549352D`)

This repository restores the published **Meowtils 2.1.0** JAR and reorganizes it into a Gradle-buildable, unofficial source tree. It is not affiliated with the original author.

> Read `src/main/resources/LICENSE.txt` before publishing or redistributing the complete source. Permission from the original author may be required.

## Changes

- Restored classes, resources, and `MeowtilsAutoUpdate` source from the 2.1.0 JAR
- Remapped Notch obfuscated names (OBF) to MCP names in source, and remaps back to OBF during build via `McpToObfRemapper` for `RuntimeRemapper` compatibility
- Added a Gradle 8.8 build setup (targeting Java 8) and Wrapper
- Fixed compilation errors caused by decompilation and Java 8 bytecode compatibility

If you encounter an issue or have a feature suggestion, please [create an issue](../../issues/new).

## Building

```bash
./gradlew build
```

Windows:

```bat
gradlew.bat build
```

Output:

```text
build/libs/OpenMeowtils-2.1.0.jar
build/libs/OpenMeowtils-2.1.0-mcp.jar
```

The first build requires network access to download dependencies.

## Contributing

Issues and pull requests are welcome.

## Credits

- Original: [femboytatp/meowtils](https://github.com/femboytatp/meowtils)
- Embedded agent: [curxxed-mc/mod-agent](https://github.com/curxxed-mc/mod-agent)
