---
navigation:
  parent: teleporters.md
  title: 传送器脚本
  position: 1
---

# 传送器脚本

在 `kubejs/startup_scripts/` 里可以注册自己的传送器物品：

```javascript
OdventureTeleporter.create({
    itemId: "my_platform_teleporter",
    boundDimension: "odventure:my_platform",
    targetMode: "last",                  // "last" 或 "fixed"
    targetPos: { x: 0, y: 64, z: 0 },    // 兜底落点；"fixed" 时就是固定目标
    activation: "instant",               // "instant" 或 "hold"
    holdTicks: 40,                       // 20 tick = 1 秒
    infiniteUse: true,
    cooldownTick: 20,
    tooltip: ["传送到我的平台"],
    modelResource: "odventure_extras:item/industrial_sand_teleporter"
});
```

## 配置项

| 键 | 类型 | 默认值 | 作用 |
|----|------|--------|------|
| `itemId` | String | 必填 | 物品 ID；省略命名空间补 `odventure:`。 |
| `boundDimension` | String | 必填 | 目标维度，可用任意命名空间。 |
| `targetMode` | String | `"last"` | `"last"` 回到上次离开该维度的位置；`"fixed"` 永远用 `targetPos`。 |
| `targetPos` | Object | 可省略 | `{ x, y, z }` 落点；省略时自动搜索安全位置。 |
| `activation` | String | `"instant"` | `"instant"` 右键即传；`"hold"` 需要长按。 |
| `holdTicks` | Integer | `40` | `"hold"` 模式的长按时长。 |
| `infiniteUse` | Boolean | `true` | `false` 时每次成功传送消耗 1 点耐久。 |
| `cooldownTick` | Integer | `20` | 右键冷却（tick）；`0` 表示无冷却。按玩家计算、所有传送器共用。 |
| `tooltip` | Array | 空 | 额外的悬浮提示文本。 |
| `modelResource` | String | 可省略 | 物品贴图，例如 `odventure_extras:item/my_item`。 |

## 模型与贴图

没有模型的物品会显示紫黑缺失贴图。每个脚本传送器的物品模型由模组生成到：

```
config/odventureextras/generated_resources/assets/<命名空间>/models/item/<路径>.json
```

该目录作为必需客户端资源包加载。贴图本体仍需资源包提供，路径为
`assets/<命名空间>/textures/item/<路径>.png`。像上面示例那样直接指向已有贴图，
就不需要新美术资源。

## 行为

脚本传送器与内置传送器共用冷却、失败提示与 `"last"` 记忆。脚本不能替换内置物品
ID；重复注册会被记录并跳过。
