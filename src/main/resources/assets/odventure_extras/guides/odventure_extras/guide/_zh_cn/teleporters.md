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

模组自带六把传送器，不依赖 KubeJS，可在创造模式标签页 **工具与实用物品** 中取得。

| 传送器 | 目的地 | 触发方式 | 兜底落点 |
|--------|--------|----------|----------|
| <ItemLink id="industrial_sand_teleporter" /> | 砂岩平台 | 右键 | `0 64 0` |
| <ItemLink id="industrial_modular_teleporter" /> | 深板岩模块化平台 | 右键 | `0 64 0` |
| <ItemLink id="industrial_modular_stone_teleporter" /> | 石质模块化平台 | 右键 | `0 64 0` |
| <ItemLink id="overworld_teleporter" /> | 主世界 | 长按右键 2 秒 | 搜索安全位置 |
| <ItemLink id="nether_teleporter" /> | 下界 | 长按右键 2 秒 | 搜索安全位置 |
| <ItemLink id="end_teleporter" /> | 末地 | 长按右键 2 秒 | 搜索安全位置 |

## 传送目的地

默认送回**你上次离开该维度的位置**。离开维度或在该维度里退出游戏时记录坐标，数据
存在玩家自己的存档里，所以每个玩家各有一份记忆。

如果还没有记录（新世界、没去过的维度），传送器会使用配置的落点。三把工业传送器用
配置的落点（默认 `0 64 0`，即平台表面）；原版维度那三把没有固定落点，会自行搜索
安全位置。

## 冷却与失败

- 成功传送后进入冷却（工业传送器默认 20 tick）。冷却按玩家计算，该玩家身上的所有
  传送器共用同一个冷却。
- 冷却中再次使用会在聊天栏显示红色提示。
- 传送无法完成时（例如目标维度尚未加载）同样显示红色提示，而不是静默失败。
- 内置传送器无限耐久。触发方式与冷却都能在配置里改，见[配置](config.md)。

## 脚本传送器

脚本可以注册更多传送器，包括绑定末地、下界或其它模组维度的传送器，见
[传送器脚本](teleporter-scripting.md)。
