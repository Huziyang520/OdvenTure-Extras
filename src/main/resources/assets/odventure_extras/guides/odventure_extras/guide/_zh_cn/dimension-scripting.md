---
navigation:
  parent: dimensions.md
  title: 维度脚本
  position: 1
---

# 维度脚本

在 `kubejs/startup_scripts/` 里可以定义自己的超平坦维度：

```javascript
OdventureDimension.create({
    id: "my_platform",                  // 省略命名空间时补 odventure:
    layers: [
        { block: "minecraft:stone_bricks", height: 3 },
        { block: "minecraft:smooth_quartz", height: 3 }
    ],
    doDaylightCycle: false,
    mobSpawnAllowed: false,
    explosionBreakBlock: false,
    fixedBrightness: 15,
    generateStructures: false
});
```

## 配置项

| 键 | 类型 | 默认值 | 作用 |
|----|------|--------|------|
| `id` | String | 必填 | 维度 ID；省略命名空间补 `odventure:`。 |
| `layers` | Array | 空 | 超平坦层 `{ block, height }`，由下往上。`height` 默认 1，`block` 默认补 `minecraft:`。 |
| `doDaylightCycle` | Boolean | `false` | `false` 时时间固定在正午。 |
| `mobSpawnAllowed` | Boolean | `false` | 是否允许生成怪物。 |
| `explosionBreakBlock` | Boolean | `false` | `false` 时该维度内爆炸不破坏方块。 |
| `fixedBrightness` | Integer | `15` | 环境光，按 `值 / 15` 换算；0..15 之外按 0 处理。 |
| `generateStructures` | Boolean | `false` | 是否允许生成原版结构。 |
| `doWeatherCycle` | Boolean | `false` | 会被接收，但本游戏版本没有效果；降雨由全局游戏规则控制。 |
| `gravityModifier` | Float | `1.0` | 会被接收但没有效果；重力属于实体而不是维度。 |

## 规则

- 三座内置维度的 ID 不能被覆盖。脚本使用这些 ID 时只会在日志里留一条警告，内置
  定义优先。
- 维度只在启动阶段注册，每次修改都要重启游戏。
- 不要让已有存档访问过的维度消失。`level.dat` 记录了它的维度类型，定义缺失会让
  存档无法打开。
- 存档里生成的数据包保存着脚本维度；把脚本按原 ID 恢复即可修复这类存档。
- 模块化维度里每个新生成的区块只装饰一次，已有区块保持原样，不会覆盖玩家的建筑。
