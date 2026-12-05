# Odventure Extras — 数据包编写示例（1.20.1）

> 面向整合包作者：**不用写 Java、不用等模组更新**，只用一个数据包就能新增维度、覆盖内置维度、
> 以及为脚本传送器准备贴图。
>
> 另见：`README.md`（指令与 KubeJS 配置）。
>
> **前置知识**：维度由两份 JSON 组成——`dimension_type`（这个维度长什么样：光照、时间、刷怪…）
> 与 `dimension`（这个维度怎么生成：地形生成器）。Minecraft 在**打开世界时**就会解析它们。

---

## 0. 数据包放在哪里

两种都可以：

| 位置 | 作用范围 | 说明 |
|---|---|---|
| `<存档>/datapacks/<你的包名>/` | 只对该存档生效 | 推荐做试验；模组自己写的脚本维度也放在这里（`datapacks/odventure_extras_dimensions/`） |
| 整合包全局数据包（由整合包加载器提供） | 所有新建存档 | 适合发行 |

目录结构固定为：

```
<包名>/
├── pack.mcmeta
└── data/
    └── <命名空间>/
        ├── dimension_type/<维度名>.json
        └── dimension/<维度名>.json
```

`pack.mcmeta`（1.20.1 的 `pack_format` 是 **15**，必须是严格 JSON、UTF-8 无 BOM）：

```json
{
  "pack": {
    "pack_format": 15,
    "description": "我的工业维度"
  }
}
```

> ⚠️ 只有 `data/<命名空间>/dimension*/` 里同时存在 `dimension_type` 与 `dimension`，
> Minecraft 才能在世界列表里正常打开用到这个维度的存档；缺一个就会报
> `Failed to get element ResourceKey[minecraft:dimension_type / <id>]`。

---

## 1. 新增维度：安山岩扁平平台（示例）

需求：做一个和「分区块模块化平台」很像的维度，但
**内部填充换成平滑安山岩、区块边框换成安山岩、四角换成荧石**。

> 注意：**逐区块的图案（边框/内部/四角）不是数据包能表达的**，它由模组在生成区块时铺设
> （见 §3）。数据包负责的是「平台用什么方块、平台在什么高度、以及维度属性」。

### 1.1 `data/my_pack/dimension_type/andesite_flat.json`

| 字段 | 含义 | 本示例取值 |
|---|---|---|
| `fixed_time` | 固定时间（不写则时间会流动） | `6000`（正午） |
| `has_skylight` | 是否有天空光 | `true` |
| `has_ceiling` | 是否有天花板（下界那样） | `false` |
| `ultrawarm` | 是否像下界那样（水蒸发、岩浆流动更快） | `false` |
| `natural` | 是否是「自然」维度（影响传送门/罗盘等） | `false` |
| `coordinate_scale` | 与主世界的坐标比例 | `1.0` |
| `bed_works` / `respawn_anchor_works` | 床 / 重生锚能否使用 | 都 `false` |
| `piglin_safe` / `has_raids` | 猪灵是否安全 / 是否会刷袭击 | 都 `false` |
| `min_y` / `height` | 世界最低点 / 总高度（1.20.1 常用 `0` + `256`） | `0` / `256` |
| `logical_height` | 逻辑高度（传送门/建筑限制） | `256` |
| `infiniburn` | 不会烧毁的方块标签 | `#minecraft:infiniburn_overworld` |
| `effects` | 天空/雾效，取原版某个维度的效果 | `minecraft:overworld` |
| `ambient_light` | 环境光 `0.0~1.0`（`1.0` = 亮度 15） | `1.0` |
| `monster_spawn_light_level` | 刷怪光照上限（可写整数或 `{"type":"minecraft:uniform",...}`） | `0`（不刷怪） |
| `monster_spawn_block_light_limit` | 刷怪方块光上限 | `0` |

```json
{
  "fixed_time": 6000,
  "has_skylight": true,
  "has_ceiling": false,
  "ultrawarm": false,
  "natural": false,
  "coordinate_scale": 1.0,
  "bed_works": false,
  "respawn_anchor_works": false,
  "piglin_safe": false,
  "has_raids": false,
  "min_y": 0,
  "height": 256,
  "logical_height": 256,
  "infiniburn": "#minecraft:infiniburn_overworld",
  "effects": "minecraft:overworld",
  "ambient_light": 1.0,
  "monster_spawn_light_level": 0,
  "monster_spawn_block_light_limit": 0
}
```

### 1.2 `data/my_pack/dimension/andesite_flat.json`

生成器用原版 `minecraft:flat`（超平坦）；`layers` **从世界底部往上**依次铺设，
所以「先铺 63 格空气、再铺 1 格平台方块」就得到 **Y=63 的悬空平台**（玩家站在 Y=64）。

| 字段 | 含义 |
|---|---|
| `type` | 必须等于 `dimension_type` 的文件名（这里是 `my_pack:andesite_flat`） |
| `generator.type` | `minecraft:flat` |
| `settings.biome` | 生物群系（影响植被/刷怪/颜色） |
| `settings.layers` | `[{block, height}]`，自底向上 |
| `settings.lakes` | 是否生成湖泊 |
| `settings.features` | 是否生成地物 |
| `settings.structure_overrides` | `[]` = **完全不生成结构**（村庄/矿井等）；整条省略 = 跟随生物群系默认 |

```json
{
  "type": "my_pack:andesite_flat",
  "generator": {
    "type": "minecraft:flat",
    "settings": {
      "biome": "minecraft:plains",
      "lakes": false,
      "features": false,
      "structure_overrides": [],
      "layers": [
        { "block": "minecraft:air", "height": 63 },
        { "block": "minecraft:polished_andesite", "height": 1 }
      ]
    }
  }
}
```

### 1.3 怎么进去

```
/odventure dimension tp my_pack:andesite_flat
```

> 指令只能传送到**已注册**维度：三个内置维度 + 由 KubeJS 脚本注册的维度。
> 数据包新增的维度请用原版 `/execute in my_pack:andesite_flat run tp @s 0 64 0`。

---

## 2. 覆盖（魔改）已有维度

数据包按**加载顺序覆盖同 id 的定义**：后加载的包覆盖先加载的。因此
「复制一份内置 JSON → 改数值 → 用自己的命名空间和数据包重新放回相同 id」即可魔改。

例：把内置的砂岩平台从 **亮度 15** 改成 **亮度 7**、并让平台从 **Y=63 抬到 Y=100**：

```
data/odventure/dimension_type/industrial_sand.json   ← 覆盖模组内置
data/odventure/dimension/industrial_sand.json        ← 覆盖模组内置
```

```json
{
  "type": "odventure:industrial_sand",
  "generator": {
    "type": "minecraft:flat",
    "settings": {
      "biome": "minecraft:plains",
      "lakes": false,
      "features": false,
      "structure_overrides": [],
      "layers": [
        { "block": "minecraft:air", "height": 100 },
        { "block": "minecraft:sandstone", "height": 1 }
      ]
    }
  }
}
```

要点与坑：

1. **id 必须完全一致**（`odventure:industrial_sand`），文件路径也必须落在 `data/odventure/dimension*/` 下；
2. **已生成的区块不会重做**：改层级只影响之后新生成的区块；改 `dimension_type`（光照、时间、刷怪…）会立即对新旧区块生效；
3. **存档里 level.dat 记录的生成器参数优先**：已有存档仍用创建时的层级，想要新层级请**新建世界**；
4. 若你的包与模组内置冲突，请确认你的包排在内置包**之后**（存档 `datapacks/` 下的包默认覆盖模组内置数据）；
5. 覆盖 `dimension_type` 时字段要写全，缺字段会直接导致世界无法打开（例如漏了 `piglin_safe`/`has_raids`）。

---

## 3. 逐区块图案（为什么需要模组）

「每个区块：边框一种方块、内部另一种、四角第三种」**无法用 `minecraft:flat` 的层表达**
（层是全局均匀的）。模组对两个模块化内置维度在**生成新区块时**铺设图案：

| 维度 | 内部 | 边框 | 内部四角 | 平台 Y |
|---|---|---|---|---|
| `odventure:industrial_modular` | 深板岩 | 深板岩瓦 | 海晶灯 | 63 |
| `odventure:industrial_modular_stone` | 平滑石 | 石砖 | 海晶灯 | 63 |

放置时机是「区块首次生成」，因此**不会覆盖玩家改动**。想自定义图案需要改模组代码或提需求。

---

## 4. 传送器定义示例（KubeJS）

传送器是**物品**，由 KubeJS 在启动脚本里注册（数据包不能注册物品）：

```javascript
// kubejs/startup_scripts/teleporters.js
OdventureTeleporter.create({
    itemId: "my_pack:andesite_teleporter",
    boundDimension: "my_pack:andesite_flat",

    // 目标：默认 "last"（回到上次离开该维度的位置），"fixed" 则永远去 targetPos
    targetMode: "last",
    targetPos: { x: 0, y: 64, z: 0 },   // last 模式下作为「没有记录时」的兜底

    // 触发方式："instant" 右键即传；"hold" 需长按
    activation: "hold",
    holdTicks: 40,                      // 长按时长（20 tick = 1 秒）

    infiniteUse: true,                  // false 则每次消耗 1 点耐久
    cooldownTick: 20,                   // 传送后的右键防抖

    tooltip: ["§7安山岩平台传送器", "§8长按右键传送"],
    modelResource: "my_pack:item/andesite_teleporter"
});
```

字段一览：

| 字段 | 类型 | 默认 | 说明 |
|---|---|---|---|
| `itemId` | String | 必填 | 物品 ID；省略命名空间补 `odventure:` |
| `boundDimension` | String | 必填 | 目标维度，可指向原版维度 |
| `targetMode` | String | `"last"` | `"last"` 回到上次离开该维度的位置；`"fixed"` 永远用 `targetPos` |
| `targetPos` | Object | 可省略 | `{x,y,z}`；`last` 模式下是兜底点，省略则在其附近找安全落点 |
| `activation` | String | `"instant"` | `"instant"` 右键；`"hold"` 长按 |
| `holdTicks` | Integer | `40` | `hold` 模式的长按时长 |
| `infiniteUse` | Boolean | `true` | `false` 时成功传送消耗 1 点耐久 |
| `cooldownTick` | Integer | `20` | 冷却（按玩家计算，该玩家所有传送器共用） |
| `tooltip` | Array | `[]` | 悬浮文本，支持 `§` 颜色码 |
| `modelResource` | String | 可省略 | 贴图路径；模组会据此生成物品模型 |

模型与贴图：

- 模组会把 `modelResource` 写进 `config/odventureextras/generated_resources/`（客户端资源包，自动启用）；
- **贴图本体要你自己提供**：`assets/<命名空间>/textures/item/<路径>.png`（16×16）。

内置传送器（无需脚本，创造模式「工具与实用物品」页可直接取）：

| 物品 | 目标维度 | 触发 | 目标模式 |
|---|---|---|---|
| `odventure_extras:industrial_sand_teleporter` | `odventure:industrial_sand` | 右键 | last（兜底 `0,64,0`） |
| `odventure_extras:industrial_modular_teleporter` | `odventure:industrial_modular` | 右键 | last（兜底 `0,64,0`） |
| `odventure_extras:industrial_modular_stone_teleporter` | `odventure:industrial_modular_stone` | 右键 | last（兜底 `0,64,0`） |
| `odventure_extras:overworld_teleporter` | `minecraft:overworld` | 长按右键 | last（兜底：安全落点搜索） |
| `odventure_extras:nether_teleporter` | `minecraft:the_nether` | 长按右键 | last（兜底：安全落点搜索） |
| `odventure_extras:end_teleporter` | `minecraft:the_end` | 长按右键 | last（兜底：安全落点搜索） |

---

## 5. 自查清单

1. `pack.mcmeta` 是严格 JSON、`pack_format` = 15、无 BOM；
2. `dimension_type` 与 `dimension` **成对**存在，id 与 `type` 字段一致；
3. `dimension_type` 字段写全（尤其 `piglin_safe`、`has_raids`、`monster_spawn_*`）；
4. 维度 id 的命名空间不要与内置的 `odventure` 冲突（除非就是要覆盖）；
5. 改完重启游戏（维度只在启动阶段注册）；
6. 若世界打不开并提示 `Failed to get element ... dimension_type / <id>`，说明该 id 的定义被删掉了 —— 把 JSON 放回去即可恢复。
