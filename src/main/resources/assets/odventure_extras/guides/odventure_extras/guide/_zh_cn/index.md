---
navigation:
  title: Odventure Extras
---

# Odventure Extras

Odventure Extras 是给整合包作者用的辅助模组：内置数座悬空工业维度、能把玩家送回维度的
传送器、用指令发放的奖励包，以及一套 KubeJS 脚本接口。

<SubPages />

## 包含什么

- **三座内置工业维度**——一座砂岩平台、两座模块化平台，全部悬在虚空之上。
- **六把内置传送器**——三座内置维度各一把，另有主世界、下界、末地各一把。默认送回
  你上次离开该维度的位置。
- **奖励包**——把背包、容器或整个模组的物品打包，然后按「每人一次」发放，或用一次性
  密钥保护。
- **脚本接口**——`OdventureDimension`、`OdventureTeleporter`、`OdventureBonusPackage`
  让 KubeJS 脚本定义上述内容，不必改 Java。

## 前置

- **KubeJS**——指令与脚本接口需要它。
- **GuideME**——本指南书需要它。
- **Neo Configuration Screen Port**——可选，提供游戏内配置界面。

没有安装 KubeJS 时模组仍然能加载：内置维度、它们的数据包与传送器照常可用，但不会
注册 `/odventure` 与 `/bonuspackage` 指令。
