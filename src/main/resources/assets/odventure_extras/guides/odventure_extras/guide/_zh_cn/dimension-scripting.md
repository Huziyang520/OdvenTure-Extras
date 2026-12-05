---
navigation:
  parent: dimensions.md
  title: 维度脚本
  position: 1
---

# 维度脚本

在 `kubejs/startup_scripts/` 里放一个脚本，就能搭建自己的超平坦维度。下面是最
简单的可用示例：

1. `OdventureDimension.create({`
2. `    id: "my_platform",`
3. `    layers: [`
4. `        { block: "minecraft:stone_bricks", height: 3 }`
5. `    ],`
6. `    mobSpawnAllowed: false,`
7. `    fixedBrightness: 15`
8. `});`

`id` 会变成 `odventure:my_platform`，因为命名空间默认补 `odventure:`。层从下往上
依次书写。

## 可以设置的内容

| 键 | 类型 | 默认值 | 含义 |
|----|------|--------|------|
| `id` | 文本 | 必填 | 维度名。不写命名空间时补 `odventure:`。 |
| `layers` | 列表 | 空 | 由 `block` 与 `height` 组成的层，从下往上排列。 |
| `doDaylightCycle` | 是/否 | `false` | 关闭时时间固定在正午。 |
| `mobSpawnAllowed` | 是/否 | `false` | 是否允许生成怪物。 |
| `explosionBreakBlock` | 是/否 | `false` | 关闭时爆炸不会破坏方块。 |
| `fixedBrightness` | 数字 | `15` | 环境光，取值 0 到 15。 |
| `generateStructures` | 是/否 | `false` | 是否允许生成原版结构。 |

`block` 不写命名空间时默认是 `minecraft:`，`height` 默认是 1。

## 两个在本版本不起作用的设置

`doWeatherCycle` 与 `gravityModifier` 会被接收，以免旧脚本报错，但这个版本的
Minecraft 无法应用它们：天气由世界级的游戏规则控制，重力属于每个生物而不是维度。
两者都会被忽略，并在日志里留下说明。

## 需要注意

- 三个内置维度名不能被取代。脚本使用它们时只会记一条日志并跳过。
- 维度只在游戏启动时创建，每次修改都要重启游戏。
- 不要让已有存档访问过的维度消失。存档记录着它，定义丢失会让该存档无法打开；
  把脚本按同名恢复即可修复。
- 模块化维度里，每个新生成的区块只装饰一次。已经存在的区块保持原样，不会覆盖
  你的建筑。
