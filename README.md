# Odventure Extras

> **In short:** a helper mod for modpack authors. It adds floating industrial dimensions,
> teleporter items, a command driven bonus package system, a built-in guide book (GuideME),
> and an in-game config screen. It requires Neo Configuration Screen Port on the client;
> KubeJS is optional and lets you define dimensions, teleporters and packages by script.
>
> The full documentation below is written in Chinese.

> 整合包辅助工具模组 —— 自定义工业维度系统 × 奖励包指令系统 × 内置指南
>
> **适用版本**：Minecraft **1.20.1**（Forge `[47,)`）
> **必需前置**：**[Neo Configuration Screen Port]**（游戏内设置界面，客户端）
> **可选前置**：**[KubeJS]**（指令与脚本，`[2001,)`）、**[GuideME]**（内置指南书）
> **仓库地址**：<https://github.com/Huziyang520/Odventure-Extras>
> **反馈地址**：<https://github.com/Huziyang520/Odventure-Extras/issues> ｜ <https://issue.mengcai.online/>
> **配套文档**：`数据包编写示例.md`（用数据包新增/魔改维度）、`文档包/项目结构文档-OTE.md`（结构与接口）

---

## ⚙️ 模组简介

**Odventure Extras** 是一款面向整合包作者的**多模块辅助工具模组**，目前包含四个模块：

| 模块 | 说明 |
|------|------|
| **模块 A · 便携工业维度系统** | 内置 3 套工业维度，并允许用脚本注册任意超平坦虚空维度与「右键即跨维度传送」的传送器道具 |
| **模块 B · 奖励包系统** | 通过指令把背包 / 容器 / 整个模组的物品打包成「奖励包」，配合密钥或一次性领取规则发放给玩家 |
| **模块 C · 内置指南** | 依赖 GuideME 的指南书物品，中英双语讲解维度、传送器、奖励包、脚本与配置 |
| **模块 D · 配置界面** | 依赖必需的 Neo Configuration Screen Port 把配置文件渲染成游戏内界面 |

### 核心设计理念

**Java 层只做「底座」，业务全部交给 KubeJS。** 维度方块配置、传送器参数、奖励包内容、物品黑名单**均不硬编码**，全部由脚本或指令编写。

### 前置与降级

- **Neo Configuration Screen Port 是必需依赖**（`mandatory=true`、`side=CLIENT`）：它提供游戏内设置界面，客户端缺少它时游戏不会启动。
- **KubeJS 是可选依赖**（`mandatory=false`、`ordering=AFTER`）：未安装时游戏**不会**拒绝启动，只是脚本与指令功能关闭。
- 未安装 KubeJS 时：`/odventure`、`/bonuspackage` 指令不注册，日志打印提示信息；**三个内置维度及其数据包、模块化平台图案、维度防爆规则、六把内置传送器仍然可用**——否则已经用到自定义维度的存档会在卸载 KubeJS 后无法打开。
- **GuideME 是可选依赖**：缺少它时不注册指南书物品，其余功能不受影响。

---

## 📦 安装说明

| 项目 | 要求 |
|------|------|
| Minecraft | 1.20.1 |
| 加载器 | Forge（`forge_version_range [47,)`、`loader_version_range [47,)`） |
| 前置模组 | **[Neo Configuration Screen Port]**（必需，客户端）；可选 [KubeJS]（`[2001,)`，指令与脚本）、[GuideME]（指南书） |
| Java | 17（编译目标；服务端运行 1.20.1 需 Java 17+） |

安装步骤：

1. 把 `odventure_extras-<版本>.jar` 放进游戏根目录 `mods/`；
2. 确认 `mods/` 内安装了 **Neo Configuration Screen Port**（必需）；想用指令与脚本时再放入 KubeJS，想读指南书时放入 GuideME；
3. 启动游戏。首次启动会自动创建两个运行时目录：
   - `config/odventureextras/bonus_data/`（奖励包数据）
   - `config/odventureextras/generated_resources/`（脚本传送器模型）
   同时生成配置文件 `config/odventure_extras-common.toml`；
4. **修改脚本后必须重启游戏**：维度与物品都在启动阶段一次性注册，不支持热重载。

---

## 🧭 模块 A · 自定义工业维度系统

### 2.1 内置预设维度

模组启动时自动注册以下三个维度（维度 ID 强制命名空间 `odventure:`）：

| 维度 ID | 结构 | 默认规则 |
|---------|------|----------|
| `odventure:industrial_sand` | **全砂岩**超平坦平台，平台面位于 **Y=63**，其下 63 格空气（虚空），无基岩 | 关闭昼夜循环（时间固定 6000）、固定亮度 15、禁止刷怪、防爆、**不生成结构** |
| `odventure:industrial_modular` | **分区块模块化平台**：每个区块以**深板岩瓦**为边框、**深板岩**为内部填充、内部四角为**海晶灯**；平台面 Y=63，其下虚空，无基岩 | 同上 |
| `odventure:industrial_modular_stone` | 同上的模块化布局，但材质为**石砖**边框 + **平滑石**内部 + 内部四角**海晶灯** | 同上 |

- 三个预设都不生成村庄、矿井等原版结构（`structure_overrides: []`）；
- 传送指令与示例脚本的落点 `Y=64` 正好站在平台表面（`Y=63` 方块之上）。

> ⚠️ **旧存档提示**：维度的生成器参数（层数、结构开关）在世界创建时写入存档 `level.dat`，之后修改模组**不会**改变已有世界的生成结果。若要看到本文描述的平台，请**新建世界**；旧测试世界会保留它当初生成的地形（例如平台贴在 Y=0 的旧布局）。

### 2.2 指令传送

```
/odventure dimension tp <维度 ID>
/odventure dimension list
```

| 指令 | 权限 | 行为 |
|------|------|------|
| `/odventure dimension tp <维度 ID>` | 全体玩家（必须由玩家执行，控制台无法执行） | 传送到目标维度的安全落点；`维度 ID` 可省略 `odventure:` 前缀自动补齐；只能传送到**已注册**的维度（2 个预设 + 脚本注册的维度），目标不存在时聊天栏红色报错 |
| `/odventure dimension list` | 全体玩家 | 列出 2 个预设维度与全部脚本维度（仅 ID，无详情） |

### 2.3 脚本注册维度（OdventureDimension API）

```javascript
// 必须放在 kubejs/startup_scripts/ 目录下
OdventureDimension.create({
    id: "my_platform",                   // 省略命名空间时补 odventure:
    layers: [
        { block: "minecraft:sandstone", height: 1 },
        { block: "minecraft:sand",      height: 10 }
    ],
    doDaylightCycle: false,
    doWeatherCycle: false,
    mobSpawnAllowed: false,
    explosionBreakBlock: false,
    gravityModifier: 1.0,
    fixedBrightness: 15,
    generateStructures: false
});
```

| 配置项 | 类型 | 默认值 | 实际效果 |
|--------|------|--------|----------|
| `id` | String | 必填 | 维度 ID；省略命名空间补 `odventure:`；非法 ID 会打印报错并跳过 |
| `layers` | Array | `[]` | 超平坦方块层 `{ block, height }`；`height` 缺省 1，`block` 缺省命名空间 `minecraft:` |
| `doDaylightCycle` | Boolean | `false` | **生效**：`false` 时时间固定为 6000 |
| `doWeatherCycle` | Boolean | `false` | ⚠️ **当前不生效**：1.20.1 的维度类型没有独立天气开关，值会被接收但被忽略 |
| `mobSpawnAllowed` | Boolean | `false` | **生效**：控制该维度的怪物生成参数 |
| `explosionBreakBlock` | Boolean | `false` | **生效**：`false` 时该维度内爆炸不破坏方块 |
| `gravityModifier` | Float | `1.0` | ⚠️ **当前不生效**：原版维度类型没有重力字段，值会被接收但被忽略 |
| `fixedBrightness` | Integer | `15` | **生效**：换算为环境光 `值/15`；`0~15` 之外（含 `-1`）一律按环境光 `0.0` 处理 |
| `generateStructures` | Boolean | `false` | **生效**：是否允许原版结构（村庄 / 矿井等）生成；`false` 时写入 `structure_overrides: []`。**三个内置维度均为 `false`** |

### 2.4 维度注册时机与限制

1. 维度**仅在启动阶段一次性注册**，运行时不支持热重载新增/删除；改脚本必须重启游戏。
2. 维度 ID 一旦被某个存档使用，就**不要再删改**：`level.dat` 会记录它引用的维度类型，删掉定义会让该存档无法打开（详见 §5）。
3. 用脚本 `create` 覆盖三个内置预设的 ID **不会生效**，内置定义优先，日志会给出警告。

### 2.5 维度数据包（重要：防存档损坏机制）

脚本注册的维度除了在本次会话内即时注册，还会被写成一份**存档内的普通数据包**：

```
<存档>/datapacks/odventure_extras_dimensions/
├── pack.mcmeta
└── data/<命名空间>/dimension_type/<路径>.json
    data/<命名空间>/dimension/<路径>.json
```

原因：维度会被写进存档的 `level.dat`，而游戏在打开存档时会**先解析 `level.dat`、后启动服务端**；如果维度类型只存在于运行时注册表里，这一步就会失败并提示 `Failed to load level data or datapacks`，表现为「存档损坏、进不去」。放进存档 `datapacks/` 后，任何时刻都能解析这些维度。

- 该目录由模组自动生成与覆盖，**不需要手工维护**；
- 每次服务端启动会按当前脚本内容**整体重写**（删除再写入）；没有脚本维度时该目录内容为空；
- 三个内置维度直接内置在模组 jar 的 `data/odventure/...`，不受此机制影响；
- ⚠️ **不要用 `AddPackFindersEvent` 之类的方式注册「合成数据包」**：那会让客户端在创建/进入世界时弹出
  「警告！这些设置使用了实验性功能」——模组自身已因此改为写入存档目录，原因见决策记录 ADR-020。

> 想用**数据包**（而不是脚本）新增或魔改维度？见 `1.20.1/数据包编写示例.md`。

---

## 🔮 传送器物品（OdventureTeleporter API）

右键使用即跨维度传送，物品堆叠上限为 1。

```javascript
// 必须放在 kubejs/startup_scripts/ 目录下
OdventureTeleporter.create({
    itemId: "sand_teleporter",                  // 省略命名空间时补 odventure:
    boundDimension: "odventure:industrial_sand",
    targetMode: "last",                         // last = 回到上次离开位置；fixed = 永远去 targetPos
    targetPos: { x: 0, y: 64, z: 0 },           // last 模式下的兜底落点
    activation: "instant",                      // instant = 右键；hold = 长按
    holdTicks: 40,                              // hold 模式的长按时长（20 tick = 1 秒）
    infiniteUse: true,
    cooldownTick: 20,
    tooltip: ["§7传送至工业沙地维度", "§8无限使用"],
    modelResource: "odventure_extras:item/sand_teleporter"
});
```

| 配置项 | 类型 | 默认值 | 实际效果 |
|--------|------|--------|----------|
| `itemId` | String | 必填 | 物品 ID；省略命名空间补 `odventure:` |
| `boundDimension` | String | 必填 | 绑定维度 ID，可指向任意维度（含原版维度） |
| `targetMode` | String | `"last"` | `"last"`：回到**上次离开该维度的位置**；`"fixed"`：永远使用 `targetPos` |
| `targetPos` | Object | 可省略 | `{ x, y, z }`；`last` 模式下作为「没有记录时」的兜底点，省略则自动搜索安全落点 |
| `activation` | String | `"instant"` | `"instant"` 右键即传；`"hold"` 需长按 |
| `holdTicks` | Integer | `40` | `hold` 模式的长按时长（tick，20 = 1 秒） |
| `infiniteUse` | Boolean | `true` | `false` 时每次成功传送消耗 1 点耐久 |
| `cooldownTick` | Integer | `20` | 右键防抖冷却（tick，50ms/tick）；`0` 表示无冷却。**注意：冷却按玩家计算且被该玩家所有传送器共用** |
| `tooltip` | Array | `[]` | 悬浮提示文本，支持 `§` 颜色码 |
| `modelResource` | String | 可省略 | 贴图路径；模组会据此自动生成物品模型（见下），缺省按 `<命名空间>:item/<路径>` 猜测 |

### 3.1 内置传送器（随模组提供，无需脚本）

模组内置 **6 把**传送器，**不依赖 KubeJS**，无限耐久：

| 物品 ID | 绑定维度 | 触发 | 目标模式 |
|---------|----------|------|----------|
| `odventure_extras:industrial_sand_teleporter` | `odventure:industrial_sand` | 右键 | 上次离开位置（兜底 `0,64,0`） |
| `odventure_extras:industrial_modular_teleporter` | `odventure:industrial_modular` | 右键 | 同上 |
| `odventure_extras:industrial_modular_stone_teleporter` | `odventure:industrial_modular_stone` | 右键 | 同上 |
| `odventure_extras:overworld_teleporter` | `minecraft:overworld` | **长按右键 2 秒** | 上次离开位置（兜底：安全落点搜索） |
| `odventure_extras:nether_teleporter` | `minecraft:the_nether` | **长按右键 2 秒** | 同上 |
| `odventure_extras:end_teleporter` | `minecraft:the_end` | **长按右键 2 秒** | 同上 |

- 获取方式：创造模式「工具与实用物品」标签页（生存获取途径需求未定义，见 `文档包/项目结构文档-OTE.md`）；
- **默认送回「上次离开该维度时的位置」**：玩家离开该维度（传送/退出世界）时记录，没记录过则用配置的坐标（工业维度为 `0,64,0`，原版维度为安全落点搜索）；
- 悬浮提示随语言变化（13 种语言均有）。

### 3.2 反馈与失败

- 传送失败（目标维度未加载等）：聊天栏红色报错；
- 冷却中再次使用：聊天栏红色提示「冷却中」；
- 物品可绑定非 `odventure:` 命名空间的维度，例如 `minecraft:the_end`。

### 3.3 生成维度 vs 指令传送

指令 `/odventure dimension tp` 只能传送到**已注册维度**；传送器道具**不受此限制**，可绑定任意已加载维度。

### 3.4 物品模型

注册物品必须要有模型，否则显示为紫黑缺失贴图。模组会把每个脚本传送器的模型写入：

```
config/odventureextras/generated_resources/
├── pack.mcmeta
└── assets/<命名空间>/models/item/<路径>.json     # parent: minecraft:item/generated, layer0: modelResource
```

该资源包同样以「必需包」身份启用。**贴图本体仍需由资源包提供**（`assets/<命名空间>/textures/item/<路径>.png`），模组不会替你画贴图。

---

## 🎁 模块 B · 奖励包系统（Bonus Package）

### 4.1 指令总览

> 权限：**编辑 / 管控类**仅限 OP（权限等级 2），**查询 / 领取类**全体玩家可用。
> 包名参数为「单词」类型：**不能包含空格**。

| 指令 | 权限 | 行为 |
|------|------|------|
| `/bonuspackage build <包名>` | OP | 创建**空**奖励包；包名已存在时报错并拒绝 |
| `/bonuspackage build <包名> inventory` | OP | 抓取玩家背包 + 快捷栏（不含盔甲 / 副手 / 饰品栏）打包，**不清空背包**；包名已存在时**静默覆盖** |
| `/bonuspackage build <包名> block add` | OP | 瞄准 20 格内的容器方块（箱子 / 木桶等任意 `Container`），读取全部非空物品；**不清空容器**；未瞄准方块 / 非容器 / 容器为空时报错；包名已存在时**静默覆盖** |
| `/bonuspackage build mod <modid> <包名>` | OP | 创建**模组奖励池**：不预生成物品，**领取时**实时遍历该 modid 的全部已注册物品并按黑名单过滤后发放 |
| `/bonuspackage remove <包名>` | OP | 删除奖励包；包名不存在时报错 |
| `/bonuspackage lock <包名> key <密钥>` | OP | 为奖励包设置一次性全局密钥（简写 `/bonuspackage lock <包名> <密钥>` 亦可） |
| `/bonuspackage list` | 全体 | 列出全部奖励包**名称**，不展示物品详情；无包时提示 `No bonus packages registered.` |
| `/bonuspackage view <包名>` | 全体 | 打印包内物品清单（数量 / 名称 / 物品 ID / 是否带 NBT）；模组奖励池会额外说明该列表为实时解析 |
| `/bonuspackage key <密钥>` | 全体 | 用密钥领取对应礼包；密钥全局一次性，消耗后永久作废 |
| `/bonuspackage give <玩家> <包名>` | OP | 直接发放给指定玩家（**必须在线**） |
| `/bonuspackage reset <玩家> <包名>` | OP | 清除该玩家对该包的领取记录（**必须在线**） |

包名补全：`remove` / `view` / `lock` / `give` / `reset` 支持 Tab 补全已有包名，`build` 不支持。

### 4.2 打包与发放规则

1. **完整保留**物品 NBT、附魔、自定义名称；
2. 打包**不会清空**玩家背包或原容器；
3. 背包放不下的溢出物品**直接掉落在玩家脚下**；
4. **无密钥包**：单玩家终生仅可领取一次（`give` 同样受此限制，重复发放会报错）；
5. **密钥包**：密钥全局一次性；`give` 发放密钥包时不记录领取记录，可重复发放；
6. 密钥只能通过**脚本 `key` 字段**或 `/bonuspackage lock` 设置，没有「查看已作废密钥」的指令。

### 4.3 脚本注册（OdventureBonusPackage API）

```javascript
// 必须放在 kubejs/startup_scripts/ 目录下
OdventureBonusPackage.create({
    name: "starter_pack",
    items: [
        { id: "minecraft:wooden_pickaxe", count: 1 },
        { id: "minecraft:cooked_beef",    count: 16 },
        { id: "minecraft:diamond_sword",  count: 1,
          nbt: '{Enchantments:[{id:"minecraft:sharpness",lvl:5s}]}' }   // SNBT 字符串
    ],
    key: "WELCOME-2026"          // 可选：直接给该包设置一次性密钥
});

// 模组奖励池黑名单（只对 /bonuspackage build mod 生成的池生效）
OdventureBonusPackage.blacklist("modid:some_item");
OdventureBonusPackage.allow("modid:some_item");
OdventureBonusPackage.clearBlacklist();
```

| API | 参数 | 说明 |
|-----|------|------|
| `OdventureBonusPackage.create({name, items, key})` | `items[].id` / `items[].count` / `items[].nbt`(SNBT 字符串) | 注册礼包；`key` 可选 |
| `OdventureBonusPackage.blacklist(itemId)` | `"命名空间:路径"` | 从所有模组奖励池中排除该物品 |
| `OdventureBonusPackage.allow(itemId)` | 同上 | 解除排除 |
| `OdventureBonusPackage.clearBlacklist()` | - | 清空排除表 |

> ⚠️ **`dynamicReward` 运行时不支持**。需求文档示例中的 `dynamicReward: (player) => {...}` 不会被调用：服务端线程无法安全地回调脚本函数。替代做法是注册多个礼包，再由服务端脚本按条件调用 `/bonuspackage give`。

### 4.4 数据文件与持久化

路径（按**存档目录名**隔离，单人多存档互不污染）：

```
config/odventureextras/bonus_data/<存档目录名>/bonus_data.json
```

结构：

```json
{
  "bonusPackages": {
    "starter_pack": {
      "key": "WELCOME-2026",
      "items": [
        { "id": "minecraft:wooden_pickaxe", "count": 1 },
        { "id": "minecraft:diamond_sword", "count": 1,
          "nbt": "{Enchantments:[{id:\"minecraft:sharpness\",lvl:5s}]}" }
      ]
    },
    "some_mod_pool": {
      "modId": "some_mod"
    }
  },
  "playerClaims": {
    "6015aaf2-e569-4326-9e3c-cbe607e81120": ["starter_pack"]
  },
  "consumedKeys": ["WELCOME-2026"]
}
```

- `bonusPackages`：指令创建 / 脚本注册的礼包与其密钥（脚本注册的包每次启动会由脚本重新写入）；
- `playerClaims`：玩家 UUID → 已领取的包名列表；
- `consumedKeys`：已作废的密钥；
- **读写在服务端启动 / 停止以及每次领取、加锁、删除时自动进行**，可以手工编辑；
- **写入是原子的**（临时文件 + 移动），每次写入前会把上一份文件备份为 `bonus_data.json.bak`；
- 手工改坏文件的后果是**安全**的：模组会打印错误、把该文件改名为 `bonus_data.unreadable-<时间戳>.json`，然后以空数据继续启动，**不会导致存档无法加载**；修好后改名回 `bonus_data.json` 即可恢复。

---

## 📖 内置指南（GuideME）

模组内置一本指南书：`odventure_extras:guide_book`。

- **前置**：[GuideME]（未安装时不注册该物品，其余功能不受影响）；
- **获取**：创造模式「工具与实用物品」标签页（生存获取途径尚未定义）；
- **打开**：右键；悬停在任意本模组物品上时长按 GuideME 快捷键（默认 G）可直接跳到对应页；
- **内容**：快速开始、内置维度、维度脚本、传送器、传送器脚本、奖励包、奖励包脚本、配置、排障；
- **语言**：英文页面为基准，另附完整中文页面；资源包可覆盖 `assets/odventure_extras/guides/odventure_extras/guide/` 下的任意页面。

---

## ⚙️ 配置（Neo Configuration Screen Port）

配置文件：`config/odventure_extras-common.toml`（首次启动生成）。

安装必需的 [Neo Configuration Screen Port] 后，模组列表里的配置按钮会把该文件渲染成游戏内界面；
未安装时直接编辑 TOML，功能完全一致。

| 选项 | 默认值 | 说明 |
|------|--------|------|
| `dimensions.builtInExplosionProtection` | `true` | 内置维度内爆炸不破坏方块 |
| `dimensions.teleportX/Y/Z` | `0/64/0` | `/odventure dimension tp` 与内置传送器的兜底落点 |
| `teleporters.builtInTeleporters` | `true` | 是否注册六把内置传送器 |
| `teleporters.infiniteUse` | `true` | 内置传送器无限耐久 |
| `teleporters.industrialActivation` | `INSTANT` | 工业传送器触发方式（`INSTANT`/`HOLD`） |
| `teleporters.industrialCooldownTicks` | `20` | 工业传送器冷却（tick） |
| `teleporters.vanillaActivation` | `HOLD` | 原版维度传送器触发方式 |
| `teleporters.vanillaHoldTicks` | `40` | 原版维度传送器长按时间（tick） |
| `commands.adminPermissionLevel` | `2` | 奖励包编辑/管理指令所需权限等级 |
| `bonus.dataDirectory` | `config/odventureextras/bonus_data` | 奖励包数据目录（相对游戏目录） |

内置维度的 ID 清单只在 `BuiltInDimensions` 一处定义，新增维度不会漏改指令、装饰或传送器。

---

## 📁 运行时文件目录

```
config/
├── odventure_extras-common.toml     # 本模组配置（首次启动生成）
└── odventureextras/
    ├── bonus_data/
    │   └── <存档目录名>/
    │       ├── bonus_data.json
    │       └── bonus_data.json.bak
    └── generated_resources/       # 脚本传送器的物品模型（自动生成、必需客户端资源包）
        ├── pack.mcmeta
        └── assets/...

<存档>/datapacks/odventure_extras_dimensions/   # 脚本维度写成数据包（随存档，自动重写）
├── pack.mcmeta
└── data/...

kubejs/
└── startup_scripts/               # 业务脚本必须放这里
    ├── dimensions.js
    ├── teleporters.js
    └── bonus_packages.js
```

> 📌 **脚本目录必须是 `startup_scripts/`**：维度与物品都属于「启动阶段一次性注册」的内容，放在 `server_scripts/` 会导致注册时机过晚而完全不生效。

---

## 🔌 KubeJS 全局 API 一览

| 全局对象 | 用途 |
|----------|------|
| `OdventureDimension.create({...})` | 注册自定义维度 |
| `OdventureTeleporter.create({...})` | 注册绑定传送器物品 |
| `OdventureBonusPackage.create({...})` | 注册奖励包 |
| `OdventureBonusPackage.blacklist/allow/clearBlacklist(...)` | 维护模组奖励池黑名单 |

---

## ⚠️ 排障：存档提示无法加载 / 好像损坏了

**症状**（`logs/latest.log`）：

```
WorldGenSettings: Failed to get element ResourceKey[minecraft:dimension_type / odventure:xxx]
Failed to load level data or datapacks, can't proceed with server load
```

**原因**：存档 `level.dat` 里记录了它使用过的维度，但该维度的定义（`dimension_type` / `dimension`）现在不存在了。例如：脚本里删掉了某个维度、KubeJS 未安装、或多个版本模组混装。

**处理**：

1. 三个内置维度已内置数据包，正常情况下不会再出现该错误；
2. 脚本维度：把被删除的 `OdventureDimension.create({...})` 脚本内容恢复（ID 必须完全一致），启动一次游戏即可自愈；
3. 确认 `<存档>/datapacks/odventure_extras_dimensions/data/` 下确实存在对应 ID 的 JSON；
4. 删维度前请先确认没有存档在用。

---

## 🔧 开发信息

| 项目 | 内容 |
|------|------|
| 模组 ID / 展示名 | `odventure_extras` / Odventure Extras |
| 版本 | `1.0.0` |
| 加载器 | Forge 1.20.1（`forge_version_range [47,)`） |
| 依赖坐标 | `dev.latvian.mods:kubejs-forge:2001.6.5-build.26`（`compileOnly`）、`org.appliedenergistics:guideme:20.1.15`（指南） |
| 源包名 | `io.odventure.extras` |
| 构建 | `gradlew build`（Gradle Wrapper 8.11 / JDK 17），产物 `build/libs/odventure_extras-<版本>.jar` |
| 许可证 / 作者 | MIT / Huziyang520 |

### 本地化

模组自带 **13 种**语言文件，全部键集合与 `en_us` 完全齐平（缺失键会直接显示键名）：

`en_us`（基准）、`en_gb`、`zh_cn`、`zh_tw`、`zh_hk`、`lzh`、`ru_ru`、`de_de`、`ja_jp`、`fr_fr`、`es_es`、`pt_br`、`ko_kr`

- 所有玩家可见文案（指令反馈、传送器提示）均通过语言键输出，代码中不再有写死的英文；
- 语言文件为严格 JSON、UTF-8 无 BOM，语言值内**不含 `§` 色码**（颜色由组件样式给出）；
- 数据包/资源包的名称与描述由 Minecraft 的数据包界面直接读取 `pack.mcmeta`，这部分按平台设计不参与本地化。

### 已知限制与未实现项

- **维度**：仅启动时一次性注册，不支持热重载；`doWeatherCycle`、`gravityModifier` 不生效（启动日志会给出警告）；`generateStructures` 只影响**新建世界**，已有存档的生成器参数已写入 `level.dat`。
- **内置维度的可配置性**：三个预设的结构、平台高度（Y=63）随 jar 内的数据包固定，`OdventureDimension.create` 无法覆盖（会被忽略并打印警告）；可配置的是落点、防爆与传送器行为。
- **奖励包**：脚本函数式 `dynamicReward` 不支持；无「查看已作废密钥」指令；密钥只能靠脚本或 `lock` 指令设置。
- **指南**：依赖可选的 GuideME，缺失时只少指南书，不影响模组加载。
- **配置界面**：依赖必需的 Neo Configuration Screen Port，客户端缺少它时游戏不会启动。

---

## 📄 许可证

本项目使用 [MIT License] 开源。

[KubeJS]: https://github.com/KubeJS-Mods/KubeJS
[GuideME]: https://github.com/AppliedEnergistics/GuideME
[Neo Configuration Screen Port]: https://github.com/Huziyang520/NeoConfigurationScreenPort
[MIT License]: https://opensource.org/licenses/MIT
