---
navigation:
  title: 传送器
  position: 3
  icon: overworld_teleporter
item_ids:
  - odventure_extras:industrial_sand_teleporter
  - odventure_extras:industrial_modular_teleporter
  - odventure_extras:industrial_modular_stone_teleporter
  - odventure_extras:overworld_teleporter
  - odventure_extras:nether_teleporter
  - odventure_extras:end_teleporter
---

# 传送器

模组自带六把传送器，不依赖 KubeJS，放在创造模式的 **工具与实用物品** 标签页里。

| 传送器 | 带你去 | 怎么用 |
|--------|--------|--------|
| <ItemLink id="industrial_sand_teleporter" /> | 砂岩平台 | 右键 |
| <ItemLink id="industrial_modular_teleporter" /> | 深板岩平台 | 右键 |
| <ItemLink id="industrial_modular_stone_teleporter" /> | 石质平台 | 右键 |
| <ItemLink id="overworld_teleporter" /> | 主世界 | 按住右键 2 秒 |
| <ItemLink id="nether_teleporter" /> | 下界 | 按住右键 2 秒 |
| <ItemLink id="end_teleporter" /> | 末地 | 按住右键 2 秒 |

## 会把你送到哪里

默认情况下，传送器会把你送回**你上次离开该维度的位置**。你离开维度或在该维度里
退出游戏时，这个位置会被记下来，并存进你自己的玩家数据里，所以每个玩家都有一份
属于自己的记忆。

如果还没有记录——比如新世界，或从没去过的维度——传送器会退回一个安全的位置。三把
工业传送器使用配置好的落点，默认 `0 64 0`，也就是它们平台的表面；原版那三把没有
固定落点，会自己找一块能站稳的地面。

## 冷却与失败

- 成功传送后会进入一小段冷却。冷却属于玩家，身上所有传送器共用。
- 冷却中再次使用，聊天栏会出现红色提示。
- 传送没能完成时——比如目标维度还没有加载——也会给出红色提示，而不是毫无反应。
- 内置传送器永不磨损。触发方式、冷却与落点都能在设置里改，见[配置](config.md)。

## 自己做一把

脚本可以添加更多传送器，包括通往末地、下界或其它模组维度的传送器，见
[传送器脚本](teleporter-scripting.md)。
