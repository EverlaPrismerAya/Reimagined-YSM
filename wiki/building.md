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
$env:JAVA_HOME = 'D:/Program Files/Java/zulu21'
$env:CI = 'true'
./gradlew.bat :neoforge:build '-Penabled_platforms=neoforge'
```

`CI=true` 使 Loom 跳过不必要的依赖源码下载。构建插件与可选模组依赖使用固定版本；ImageStream 固定到上游提交 `b543665ea567479fba1570cb20258ba87d4c36c4`。首次构建仍需访问 Maven、Modrinth、Curse Maven 与 JitPack。

NeoForge 运行要求 Java 21、NeoForge 21.1.228 或更新的 21.1 版本，以及官方 `YSM 2.6.5-neoforge+mc1.21.1`。Architectury 13.0.6 已内嵌。官方 JAR 由用户另行安装，RYSM 不包含官方内置模型。

开发启动时单独提供官方 JAR：

```powershell
./gradlew.bat :neoforge:runClient '-Penabled_platforms=neoforge' '-PofficialYsmJar=path/to/official-ysm.jar'
./gradlew.bat :neoforge:runServer '-Penabled_platforms=neoforge' '-PofficialYsmJar=path/to/official-ysm.jar'
python -X utf8 gradle/official_ysm_profiles.py path/to/official-ysm.jar
```

启动目录分别为 `neoforge/run/client` 与 `neoforge/run/server`。最后一条命令核对官方包的 30 个启动目标，不会加载官方类。只有重新核对过官方发布包时才使用 `--write` 更新接管清单。

当前仓库没有 acceptance 测试模组源码；`-Pacceptance` 会明确报错，不能把空测试任务视为验收通过。启动与构建结果及未验证项目见 [1.21.1 移植记录](porting-1.21.1.md)。
