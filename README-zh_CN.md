<p align="center">
  <a href="README.md">日本語</a> ・
  <strong>简体中文</strong> ・
  <a href="README-en_US.md">English</a>
</p>

# Meowtils 2.1.0

Minecraft 1.8.9（Vanilla / Forge 11.15.1.2318 / Fabric）客户端工具 Mod。

**基础版本：** `Meowtils-2.1.0`（发布 JAR：`Meowtils-2.1.0.jar`，SHA-256：`FB0B9867695C130813905642916C7EF6E69616B4ED29A00C93A61CEED549352D`）

本项目基于已发布的 **Meowtils 2.1.0** JAR 还原，并整理为可用 Gradle 构建的非官方源码。与原作者无关。

> 请阅读 `src/main/resources/LICENSE.txt`。公开或再分发完整源码前，可能需要取得原作者授权。

## 变更

- 还原 2.1.0 JAR 的类、资源及 `MeowtilsAutoUpdate` 源码
- 将 Notch 混淆名（OBF）还原为 MCP 名称以便阅读与维护，并在构建时通过 `McpToObfRemapper` 重映射回 OBF 以兼容运行时 `RuntimeRemapper`
- 添加 Gradle 8.8 构建环境（Java 8 目标字节码）和 Wrapper
- 修复反编译产生的编译错误以及 JDK 8 字节码兼容性问题

遇到问题或有功能建议，请[提交 Issue](../../issues/new)。

## 构建

```bash
./gradlew build
```

Windows：

```bat
gradlew.bat build
```

产物：

```text
build/libs/OpenMeowtils-2.1.0.jar
build/libs/OpenMeowtils-2.1.0-mcp.jar
```

首次构建需要联网下载依赖。

## 贡献

欢迎提交 Issue 或 Pull Request。

## 致谢

- 原项目：[femboytatp/meowtils](https://github.com/femboytatp/meowtils)
- 内嵌 agent：[curxxed-mc/mod-agent](https://github.com/curxxed-mc/mod-agent)
