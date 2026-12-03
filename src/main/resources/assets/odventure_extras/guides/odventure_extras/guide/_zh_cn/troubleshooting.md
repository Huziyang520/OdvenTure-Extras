---
navigation:
  title: 排障
  position: 6
---

# 排障

## 存档打不开

日志里出现：

```
Failed to get element ResourceKey[minecraft:dimension_type / odventure:...]
Failed to load level data or datapacks, can't proceed with server load
```

说明 `level.dat` 里记录的某个维度已经没有定义了。三座内置维度随模组 jar 分发，
所以这只会发生在脚本维度上：脚本被删掉、改名，或者不再被加载。

处理：把 `OdventureDimension.create` 按**完全相同的 `id`** 恢复，然后启动一次游戏。
存档内的数据包会按脚本重写，存档即可重新打开。只要存档访问过某个维度，删除它必然
导致这个结果——改名前先确认没有存档在用。

## 没有指令

没有安装 **KubeJS** 时 `/odventure` 与 `/bonuspackage` 不存在。模组会在启动日志里
给出警告，维度、数据包与传送器照常工作。安装 KubeJS 后重启即可。

## 指南书没用

指南书需要 **GuideME**。没有它时物品根本不会注册。安装 GuideME 后重启，物品会出
现在创造模式 **工具与实用物品** 标签页。

## 没有配置界面

安装 **Neo Configuration Screen Port**，它提供把配置文件渲染成界面的配置按钮。没有
它时直接编辑 `config/odventure_extras-common.toml`。

## 传送器没反应

- 看聊天栏：冷却中与传送失败都会有红色提示。
- 目标维度必须已加载。没有任何玩家去过的维度，无法从别的维度用物品直接进入。
- 第一次使用会回到记住的位置；新世界则回退到配置的落点。

## 维度是空的或还是旧布局

维度的地形在创建世界时写死在 `level.dat` 里。平台抬高之前创建的世界保留旧布局；
要看到本指南描述的平台需要新建世界。

## 模块化图案缺失

只有**首次生成**的区块才会被装饰；已经存在的区块保持原样，包括玩家建筑。若 Y = 63
的平台方块不是预期的那一种（例如旧世界），装饰也会跳过。

## 奖励包数据不见了

看看 `bonus_data.json` 旁边：

- `bonus_data.json.bak` 是上一份，每次保存前生成。
- `bonus_data.unreadable-<时间戳>.json` 是无法解析的文件。修好 JSON 后改回
  `bonus_data.json` 即可恢复。

领取记录与已消耗密钥按存档目录隔离。把世界复制到别的目录时，如果不同时复制对应的
数据目录，就会从空数据开始。
