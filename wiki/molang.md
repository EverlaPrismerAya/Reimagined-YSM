[返回 Wiki 目录](README.md)

# MoLang 动画查询

MoLang 是动画中使用的表达式。它可以读取玩家状态，再把结果用于组的旋转、位移、缩放或动画切换。例如，让角色后退时身体稍微后倾，或让装饰随血量变化。

Reimagined YSM 提供两类扩展：`rysm.` 用于直接查询移动速度，`rysmjs.` 用于读取模型脚本提供的数值。

## 在哪里填写

在 Blockbench 的动画界面中，选择组和关键帧，将表达式填入旋转、位置或缩放的对应轴。也可以将判断表达式填入动画控制器的状态切换条件。

下面的示例可填入身体组的 X 轴旋转：

```molang
math.clamp(rysm.longitudinal_speed * 2, -15, 15)
```

角色向前移动时得到正角度，向后移动时得到负角度，角度范围为 −15° 到 15°。数字 `2` 控制倾斜幅度；调整正负号可改变倾斜方向。保存动画并在游戏中移动角色，即可观察效果。

## 查询实际移动速度

这两个查询直接写在动画中即可使用。

| 查询 | 含义 | 正数方向 | 负数方向 |
| --- | --- | --- | --- |
| `rysm.longitudinal_speed` | 前后移动速度 | 向前 | 向后 |
| `rysm.lateral_speed` | 左右移动速度 | 向左 | 向右 |

单位为格/秒。例如，`rysm.longitudinal_speed` 为 `4` 表示每秒向前移动 4 格，为 `-2` 表示每秒向后移动 2 格。

前后左右以角色自己的水平视线方向为准。抬头和低头保持同一组水平移动方向；上下移动单独留给跳跃、飞行等动画处理。斜向移动时，两项速度可以同时有值。

速度反映角色实际发生的移动：静止时为 `0`，顶住墙停止移动时也为 `0`；击退和滑行同样会带来数值变化。

### 用速度切换动画

将下列表达式用于动画控制器的状态切换条件。条件满足时，切换到对应状态。

| 想要的效果 | 条件 |
| --- | --- |
| 向前移动时播放 | `rysm.longitudinal_speed > 0.1` |
| 向后移动时播放 | `rysm.longitudinal_speed < -0.1` |
| 向左移动时播放 | `rysm.lateral_speed > 0.1` |
| 向右移动时播放 | `rysm.lateral_speed < -0.1` |
| 前后左右均接近静止时播放 | `math.abs(rysm.longitudinal_speed) < 0.1 && math.abs(rysm.lateral_speed) < 0.1` |

这里的 `0.1` 是触发速度，可按动画需要调整。提高它，动作需要更明显的移动才会触发。

### 让身体随侧向移动倾斜

在身体组的 Z 轴旋转中填写：

```molang
math.clamp(rysm.lateral_speed * 3, -12, 12)
```

`3` 控制倾斜幅度，`-12` 和 `12` 控制角度范围。想反转方向时，将 `3` 改为 `-3`。

## 读取脚本提供的数值

需要血量比例、按键开关或多个条件组合时，可以在模型脚本中给计算结果取一个名字，再用 `rysmjs.名称` 读取。脚本文件的创建方法见[按键与动画脚本](scripting.md)。

### 示例：让装饰随血量缩放

在模型脚本中添加：

```js
Rysm.model('molang', event => {
  event.register('health_ratio', game => {
    return game.entity.health / Math.max(game.entity.maxHealth, 1);
  }, {fallback: 1, sync: true});
});
```

在装饰组的 X、Y、Z 三个缩放轴中分别填写：

```molang
0.5 + math.clamp(rysmjs.health_ratio, 0, 1) * 0.5
```

满血时装饰保持原大小，半血时为原大小的 75%，血量降到 0 时为原大小的 50%。

| 写法 | 含义 |
| --- | --- |
| `'health_ratio'` | 为这项查询命名；动画中写作 `rysmjs.health_ratio` |
| `game.entity.health` | 当前生命值 |
| `game.entity.maxHealth` | 最大生命值 |
| `fallback: 1` | 默认数值为 `1`，对应满血时的大小；收到同步数据后使用同步值 |
| `sync: true` | 通过支持脚本同步的服务器，将结果分享给其他玩家 |

名称使用小写英文字母、数字和下划线，首字符使用字母或下划线。每项查询使用一个独立名称。

### 示例：判断血量是否低于指定比例

查询也可以接收数字参数。在脚本中添加：

```js
Rysm.model('molang', event => {
  event.register('health_below', (game, ratio) => {
    return game.entity.health / Math.max(game.entity.maxHealth, 1) < ratio;
  }, {fallback: 0});
});
```

在动画控制器中使用：

```molang
rysmjs.health_below(0.25)
```

血量低于最大生命值的 25% 时，结果为 `1`；其余时候为 `0`。将 `0.25` 改为 `0.5`，即可判断是否低于半血。

带参数的查询用于本机计算。希望其他玩家看到同样的效果时，在脚本中写好阈值，再像前面的血量比例示例一样注册带有 `sync: true` 的查询。

## 继续制作

- [按键与动画脚本](scripting.md)：按键开关、玩家属性和组变换。
- [模型效果](effects.md)：用查询结果选择贴图动画帧。
- [示例模型](examples.md)：血量比例、组合条件和变化平滑的完整脚本。
