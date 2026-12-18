<p align="center">
  <strong>日本語</strong> ・
  <a href="README-zh_CN.md">简体中文</a> ・
  <a href="README-en_US.md">English</a>
</p>

# Meowtils 2.1.0

Minecraft 1.8.9（Vanilla / Forge 11.15.1.2318 / Fabric）向けのクライアントユーティリティ Mod です。

**Base version:** `Meowtils-2.1.0`（リリース JAR: `Meowtils-2.1.0.jar` / SHA-256: `FB0B9867695C130813905642916C7EF6E69616B4ED29A00C93A61CEED549352D`）

配布されている **Meowtils 2.1.0** の JAR を復元し、Gradle でビルドできるように整理した非公式ソースです。原作者とは関係ありません。

> `src/main/resources/LICENSE.txt` の条件を確認してください。完全なソースの公開・再配布には、原作者の許諾が必要な場合があります。

## 変更点

- 2.1.0 JAR のクラス・リソースおよび `MeowtilsAutoUpdate` を復元
- Notch 難読化名（OBF）を MCP 名に変換してソースを復元し、ビルド時に `McpToObfRemapper` で OBF へ再マッピング
- Gradle 8.8 ビルド環境（Java 8 ターゲット）と Wrapper を追加
- 逆コンパイル由来のコンパイルエラーおよび JDK 8 互換性問題を修正

問題や提案は [Issue](../../issues/new) で報告してください。

## ビルド

```bash
./gradlew build
```

Windows:

```bat
gradlew.bat build
```

生成物:

```text
build/libs/OpenMeowtils-2.1.0.jar
build/libs/OpenMeowtils-2.1.0-mcp.jar
```

初回ビルド時は依存関係のダウンロードにネットワーク接続が必要です。

## コントリビュート

Issue や Pull Request を歓迎します。

## クレジット

- Original: [femboytatp/meowtils](https://github.com/femboytatp/meowtils)
- Embedded agent: [curxxed-mc/mod-agent](https://github.com/curxxed-mc/mod-agent)
