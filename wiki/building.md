[返回 Wiki 目录](README.md)

# 从源码构建

此页供需要自行编译的使用者参考。安装和使用已发布模组时无需执行这些步骤。

`1.21` 分支仅面向 Minecraft 1.21.1，支持 NeoForge 与 Fabric，使用 Java 21 编译和运行。在仓库根目录执行：

```powershell
./gradlew.bat :neoforge:build :fabric:build
```

NeoForge 产物位于 `neoforge/build/libs/ReimaginedYSM-1.21.1-neoforge-2.7.0.jar`，Fabric 产物位于 `fabric/build/libs/`。不要安装 `dev-shadow` 或 `sources` 文件。

只构建 NeoForge：

```powershell
./gradlew.bat :neoforge:build '-Penabled_platforms=neoforge'
```

首次构建会下载所需依赖，请保持网络连接。依赖来自 Maven、Modrinth、Curse Maven 与 JitPack 等仓库。

NeoForge 运行要求 Java 21、NeoForge 21.1.228 或更新的 21.1 版本，以及官方 `YSM 2.6.5-neoforge+mc1.21.1`。Architectury 13.0.6 已内嵌。官方 JAR 由用户另行安装，RYSM 不包含官方内置模型。

开发启动时单独提供官方 JAR：

```powershell
./gradlew.bat :neoforge:runClient '-Penabled_platforms=neoforge' '-PofficialYsmJar=path/to/official-ysm.jar'
./gradlew.bat :neoforge:runServer '-Penabled_platforms=neoforge' '-PofficialYsmJar=path/to/official-ysm.jar'
```

将 `path/to/official-ysm.jar` 替换为本机官方 YSM 文件的路径。启动目录分别为 `neoforge/run/client` 与 `neoforge/run/server`。
