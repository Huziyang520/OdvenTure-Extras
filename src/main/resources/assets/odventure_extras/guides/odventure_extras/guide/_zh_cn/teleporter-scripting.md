---
navigation:
  parent: teleporters.md
  title: 传送器脚本
  position: 1
---

# 传送器脚本

在 `kubejs/startup_scripts/` 里的脚本可以创建自己的传送器物品。下面这个例子会把
你送回自己的平台：

1. `OdventureTeleporter.create({`
2. `    itemId: "my_platform_teleporter",`
3. `    boundDimension: "odventure:my_platform",`
4. `    targetMode: "last",`
5. `    targetPos: { x: 0, y: 64, z: 0 },`
6. `    activation: "instant",`
7. `    cooldownTick: 20`
8. `});`

## 可以设置的内容

| 键 | 类型 | 默认值 | 含义 |
|----|------|--------|------|
| `itemId` | 文本 | 必填 | 物品名。不写命名空间时补 `odventure:`。 |
| `boundDimension` | 文本 | 必填 | 目标维度，可用任意命名空间。 |
| `targetMode` | 文本 | `"last"` | `"last"` 回到上次离开的位置；`"fixed"` 永远用 `targetPos`。 |
| `targetPos` | 坐标 | 可省略 | `x`、`y`、`z` 落点。省略时会寻找安全位置。 |
| `activation` | 文本 | `"instant"` | `"instant"` 右键即传；`"hold"` 需要按住。 |
| `holdTicks` | 数字 | `40` | `"hold"` 的长按时长，20 tick 为一秒。 |
| `infiniteUse` | 是/否 | `true` | 关闭时每次传送消耗 1 点耐久。 |
| `cooldownTick` | 数字 | `20` | 再次使用前的等待时间，`0` 表示不冷却。 |
| `tooltip` | 列表 | 空 | 鼠标悬停时显示的额外文字。 |
| `modelResource` | 文本 | 可省略 | 贴图，例如 `odventure_extras:item/my_item`。 |

## 给它一个外观

没有模型的物品会显示紫黑缺失贴图。对于每个脚本传送器，模组会把它需要物品模型写进
`config/odventureextras/generated_resources/`，并自动加载。贴图本身仍需存在于资源包
的 `assets/<命名空间>/textures/item/<路径>.png`。

最省事的做法，是把 `modelResource` 指向一张已经存在的贴图，比如某个内置传送器的
贴图，这样完全不需要新画素材。

## 与内置传送器的共同之处

脚本传送器与内置传送器共用同一套冷却、失败提示和「上次位置」记忆。脚本不能取代
内置物品；用同一个名字再次注册只会被记一条日志并跳过。
