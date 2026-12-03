---
navigation:
  title: 配置
  position: 5
---

# 配置

模组只有一个通用配置文件：

```
config/odventure_extras-common.toml
```

首次启动时自动生成。可以关掉游戏手动编辑；也可以安装
**Neo Configuration Screen Port**，模组列表里该模组的配置按钮就会打开图形界面。
没有这个前置时配置文件仍然生效，只是没有界面。

## 维度

| 选项 | 默认值 | 作用 |
|------|--------|------|
| `builtInExplosionProtection` | `true` | 三座内置维度内爆炸不破坏方块。脚本维度使用各自的 `explosionBreakBlock`。 |
| `teleportX` / `teleportY` / `teleportZ` | `0` / `64` / `0` | `/odventure dimension tp` 的落点，也是内置传送器的兜底落点。`64` 是内置平台的表面。 |

## 传送器

| 选项 | 默认值 | 作用 |
|------|--------|------|
| `builtInTeleporters` | `true` | 注册六把内置传送器。关掉不会删除存档里已经存在的物品。 |
| `infiniteUse` | `true` | 内置传送器不消耗耐久。 |
| `industrialActivation` | `INSTANT` | `INSTANT` 右键即传，`HOLD` 需要长按。 |
| `industrialCooldownTicks` | `20` | 工业传送器成功传送后的冷却（tick）；`0` 表示无冷却。 |
| `vanillaActivation` | `HOLD` | 主世界、下界、末地传送器的触发方式。 |
| `vanillaHoldTicks` | `40` | 这三把传送器的长按时间（tick）。 |

## 指令

| 选项 | 默认值 | 作用 |
|------|--------|------|
| `adminPermissionLevel` | `2` | `/bonuspackage` 编辑与管理类指令所需的权限等级。`2` 是普通管理员，`4` 是服主。 |

## 奖励包

| 选项 | 默认值 | 作用 |
|------|--------|------|
| `dataDirectory` | `config/odventureextras/bonus_data` | 按存档隔离的奖励包数据目录，相对游戏或服务端目录。留空或含 `..` 时回退到默认值。 |

## 改完之后

多数选项在使用时读取，改完立即生效。传送器触发方式与落点在物品注册或使用时读取；
若改动没体现，重启游戏即可。
