# Minecraft 1.21.1 移植记录

本页记录 `1.21` 分支在 2026-11-29 的实际验证范围。NeoForge 已产出可安装候选包，完整游戏内与联机验收尚未完成。

## NeoForge 验证

| 项目 | 结果 |
| --- | --- |
| Java 21、NeoForge 21.1.228 干净构建 | 通过，common 与 neoforge 均执行 clean |
| 官方 YSM 2.6.5 接管 | 客户端与专用服务端日志均确认 30 个启动目标已禁用 |
| 客户端初始化 | 默认模型、纹理图集、声音与界面资源初始化完成；未操作界面验收 |
| 专用服务端 | 完成世界初始化，日志出现 Done；加载 27 个模型，无客户端类隔离错误 |
| 缺少官方前置 | 加载器明确提示需要 2.6.5-neoforge+mc1.21.1 |
| 不支持的官方版本 | 修改测试副本元数据为 2.6.4 后，加载器拒绝；并非实际旧版发布包测试 |
| 最终 JAR | ZIP 完整性、NeoForge 元数据、Mixin 类、嵌套依赖和解码/脚本库检查通过；未包含官方 builtin 模型 |
| UI 与第一人称手部 | 已包含背景绘制顺序、投影视图裁剪与手部动画上下文修正；尚未进行游戏内视觉复测 |
| 模型选择/重载、动画、物理、JS、按键、配置保存、实体生命周期 | 尚未逐项实测 |
| GPU、透明面、轮廓、第一人称与 Iris 着色器 | 尚未逐项实测；Iris 1.8.8 PBR 包路径已适配并编译 |
| 同版本官方服务器、跨平台同步、重连、扩展协商 | 尚未联机实测 |

开发启动使用已有本地运行目录；本次未更改 EULA。启动成功不等同于正式安装包的游戏内验收。

可重跑的静态核对：

```powershell
python -X utf8 gradle/official_ysm_profiles.py path/to/official-ysm.jar
python -X utf8 gradle/verify_neoforge_jar.py neoforge/build/libs/ReimaginedYSM-1.21.1-neoforge-2.7.0.jar
```

本地详细日志保存在 `build/porting/`：`build-neo-clean.log`、`run-neo-client-v2.log`、`run-neo-server-v3.log`、`run-neo-missing-official.log` 与 `run-neo-unsupported-official.log`。

## 第三方兼容范围

`neoforge/build.gradle` 中列出的可选依赖均锁定到 1.21.1 包，仅用于编译，不随模组分发。它们通过正式源码编译，但尚未逐个安装进行交互验收。

| 项目 | 当前状态 |
| --- | --- |
| SWEM | 使用 1.6.8、Curse 文件 7963694；已迁移 AbstractSwemHorse API |
| Esoteric Spell | 使用 1.3.55、Curse 文件 9382100；环渲染与接管桥接源码通过编译 |
| Iris | 使用 1.8.8；PBR loader 改为 net.irisshaders.iris.pbr.loader |
| Curios、Create、女仆、TaCZ、ParCool、Better Combat、Player Animator、Real Camera、背包、飞机等 | 固定依赖版本见构建文件；尚未实际联动验收 |
| Goety | 已查到 1.21.1 NeoForge 发布包；本地包下载未完成，渲染目标与反射兼容仍待核对，不计为通过 |
| Goety Revelation | 已查询发布元数据仅列出 1.20.1；不计为 1.21.1 支持 |
| StarFantasy、Fantasy Ending、showmeurhalo、妖怪们的归家 | 发布包与注入目标尚未完成核对；不计为已支持 |

旧版兼容源码的保留不代表已完成移植。后续仍须核对上述待办的注册与注入，并对不存在对应版本的项目停用入口。禁止用本地 1.20.1 JAR 补足这些验收项。

Fabric 的已有迁移与 UI/手部修正保留；本轮优先推进 NeoForge，未重新进行 Fabric 游戏内验收。
