---
navigation:
  title: 维度
  position: 2
  icon: industrial_sand_teleporter
---

# 维度

Odventure Extras 始终提供三座工业维度。它们属于模组本身，所以即使没有安装
KubeJS 也能使用。

| 维度 | 平台材质 | 外观 |
|------|----------|------|
| `odventure:industrial_sand` | 砂岩 | 一整块平整平台 |
| `odventure:industrial_modular` | 深板岩 | 深板岩瓦边框，四角是海晶灯 |
| `odventure:industrial_modular_stone` | 平滑石 | 石砖边框，四角是海晶灯 |

每座平台只有一层，位于**高度 63**。它下面一直到世界底部全是空气，没有基岩、
也没有底板，所以掉出平台就是掉进虚空。三座维度都不会生成村庄、矿井等任何结构。

站在高度 64，正好落在平台表面。

## 前往维度

- <CommandLink command="/odventure dimension list">/odventure dimension list</CommandLink>
  会列出你能抵达的全部维度，包括脚本添加的维度。
- <CommandLink command="/odventure dimension tp odventure:industrial_sand">/odventure dimension tp odventure:industrial_sand</CommandLink>
  会把你送到配置好的落点，默认是 `0 64 0`。

维度名里的 `odventure:` 可以省略。这条指令只认识本模组添加的维度；想去下界、末地
或别的地方，请改用传送器。

## 背后的数据包

Minecraft 会把一个存档用过的维度记在存档里的 `level.dat`。为了确保存档以后还能
打开，每个由脚本创建的维度也会被写进存档自身，位于
`<存档>/datapacks/odventure_extras_dimensions/`。

这个文件夹在每次服务端启动时都会按你的脚本重建，所以你不用维护它。三座内置维度
随模组一起分发，不在这个文件夹里。

## 旧版本创建的世界

维度的地形在世界创建的那一刻就确定了，Minecraft 会把它写进 `level.dat`。升级模组
不会改变已有世界的地形。如果世界是在平台抬到高度 63 之前创建的，它会保留旧布局；
想看本指南描述的平台，请新建一个世界。

## 自己做一个

你可以用 KubeJS 脚本添加自己的维度，见[维度脚本](dimension-scripting.md)；也可以
用普通数据包实现。项目里附带了数据包示例 `数据包编写示例.md`。
