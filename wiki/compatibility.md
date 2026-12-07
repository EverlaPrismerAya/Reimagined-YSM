[返回 Wiki 目录](README.md)

# 兼容性与饰品联动

本页介绍联机方式、模型文件、旧模型升级和饰品定位方法。

## 联机环境

| 环境 | 使用说明 |
| --- | --- |
| 客户端与服务端均安装 Reimagined YSM | 启用全部支持功能；两端仍需安装官方 YSM |
| Reimagined YSM 客户端连接官方 YSM 服务端 | 已迁移官方 2.6.5 协议通道；1.21.1 组合尚未联机实测 |
| 官方 YSM 客户端连接 Reimagined YSM 服务端 | 暂不支持 |
| 服务端未安装 YSM | 自动使用纯客户端模式，模型仅自己可见 |

连接官方服务器时，远程模型按官方方式加载，不提供本模组的按页或土豆远程下载。退出强制纯客户端模式后，如出现提示，请重新连接服务器。

## 模型文件

兼容官方 YSM 2.6.x 模型格式。带脚本的导出模型由同名 `.ysm` 和 `.rysm` 组成，分享和安装时应一起提供。

官方 YSM 无法加载 `.rysm` 脚本包。基础模型可以使用，但脚本控制的动画与新增效果可能缺失。

## 旧模型升级

开发阶段前期，RYSM 曾使用组名前缀设置效果。正式版本除官方 `ysmGlow` 外，不再使用这些前缀。旧披风、尾巴或星空等效果失效时，请先升级模型。

1. 备份模型，并准备包含 `ysm.json` 的单个模型文件夹。
2. 按照[旧模型升级工具说明](../.legacy-physic-upgrade-tool/README.md)启动工具。
3. 选择模型文件夹和新的输出位置，生成升级副本。
4. 将副本放入游戏，检查动画和效果。

工具只处理文件夹模型，不直接处理 `.zip`、`.ysm` 或 `.rysm`。

## 饰品联动

Forge 版可为以下饰品添加模型定位组。定位组的枢轴、旋转、缩放和父组变换决定饰品位置。

| 模组或饰品 | 定位组 |
| --- | --- |
| 诡厄巫法及启示录：不洁圣冠、破碎之环、晋升之环 | `HaloLocator` |
| 诡厄巫法：启示录，终末之环 | `OdamaneHaloLocator` |
| 诡厄巫法：星翼幻想，使徒光环、哈迪斯光环 | `FantasyHaloLocator` |
| 秘法法术：伊始之环 | `EsotericHaloLocator` |
| 梦幻终焉：泡影之领域 | `FantasyEndingHaloLocator` |
| 妖怪们的归家：头饰与发饰 | `YoukaiHeadLocator` |

终末之环、秘法法术和梦幻终焉饰品默认按身体定位，其余按头部定位。为定位组设置变换可调整饰品位置。

模型通过 `ysm.has_any_curios` 检测对应 Goety 饰品时，由模型显示该饰品。标签查询 `has_any_curios_with_all_tags` 和 `has_any_curios_with_any_tag` 同样适用。安装 showmeurhalo 时，这些饰品由本模组的饰品层显示。

星翼幻想光环按 Curios 栏位顺序选择一个。装备哈迪斯光环时优先显示哈迪斯光环。

1.21 NeoForge 构建也提供秘法法术兼容。

## NeoForge 1.21.1 越肩持枪

同时使用 TaCZ 与 Shoulder Surfing 时，如需准星随目标位置变化，请退出游戏，在 `config/shouldersurfing-client.toml` 的 `[crosshair]` 下设置 `crosshair_type = "ADAPTIVE"`。此模式按所持物品启用动态准星，TaCZ 枪械无需手工逐项加入物品列表。

`STATIC` 为固定准星模式，不会启用动态准星；希望始终使用动态准星时可选择 `DYNAMIC`。

## Fabric 1.21.1 联动

请安装对应的 Fabric 1.21.1 版本及模组自身所需的依赖。联动模组均需另行安装。Fabric Loader 版本须满足所安装联动模组自身的要求；部分新版需要比 RYSM 最低要求更新的 Loader。

| 功能 | 模组 |
| --- | --- |
| 战斗与玩家动画 | Better Combat、Player Animator |
| 第一人称与相机 | First Person Model、Real Camera |
| 搬运姿势 | Carry On |
| 饰品栏物品与标签查询 | Trinkets，沿用 `ysm.has_any_curios` 等查询名称 |
| 外观盔甲 | Cosmetic Armor: Revitalized [FABRIC] |
| 鞘翅与帽子 | Elytra Slot、Simple Hats |
| 背包显示 | Sophisticated Backpacks 的非官方 Fabric 移植版及 Sophisticated Core |
| 乐器与飞行器 | Immersive Melodies、Immersive Aircraft |
| 女仆模型与动画 | Touhou Little Maid: Orihime Fabric 移植版 |
| 枪械状态与动画 | TaCZ Refabricated |
| 光影与模型材质 | Iris |
| 实体提示中的模型信息 | Jade |
| 带修饰键的快捷键 | Amecs；未安装时使用原版按键方式 |

外观盔甲请使用表中指定的移植项目；同名的 Cosmetic Armor Updated 使用不同的模组标识，不在本表支持范围内。Forge 的 Curios 和 Cosmetic Armor Reworked 不能代替对应 Fabric 模组。

Fabric 1.21.1 暂不提供 SlashBlade、Superb Warfare、Create、ParCool、SWEM、Simple Planes 和 Iron’s Spells ’n Spellbooks 的专用联动。SlashBlade 和 Superb Warfare 已有第三方 Fabric 移植版，但本版仍不提供其专用动画与模型联动。MKB 未找到对应 Fabric 1.21.1 发布版，请使用 Amecs。
