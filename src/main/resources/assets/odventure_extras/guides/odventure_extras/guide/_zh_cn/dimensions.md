---
navigation:
  title: 维度
  position: 2
  icon: industrial_sand_teleporter
---

# 维度

模组始终注册三座工业维度，它们不依赖 KubeJS。

| 维度 | 平台材质 | 装饰 |
|------|----------|------|
| `odventure:industrial_sand` | 砂岩 | 纯平台 |
| `odventure:industrial_modular` | 深板岩 | 区块边缘为深板岩瓦，内部四角放海晶灯 |
| `odventure:industrial_modular_stone` | 平滑石 | 区块边缘为石砖，内部四角放海晶灯 |

平台只有一层，位于 **Y = 63**，其下直到 Y = 0 全是空气。没有基岩也没有底层，掉下
平台就是掉进虚空。三座维度都不会生成村庄、矿井等原版结构。

站在 Y = 64，正好落在平台表面。

## 指令

<CommandLink command="/odventure dimension list">/odventure dimension list</CommandLink>
列出三座内置维度以及脚本注册的全部维度。

<CommandLink command="/odventure dimension tp odventure:industrial_sand">/odventure dimension tp odventure:industrial_sand</CommandLink>
把执行指令的玩家传送到配置的落点（默认 `0 64 0`）。`odventure:` 前缀可以省略。
该指令只接受本模组已知的维度；要去末地、下界或其它维度请用传送器。

## 生成的数据包

维度会被写进存档的 `level.dat`。为保证存档以后仍能打开，脚本维度还会被写进存档
本身：

```
<存档>/datapacks/odventure_extras_dimensions/
├── pack.mcmeta
└── data/<命名空间>/dimension_type/<id>.json
    data/<命名空间>/dimension/<id>.json
```

该目录每次服务端启动都会按当前脚本整体重写，不要手工编辑，改脚本即可。三座内置
维度随模组 jar 分发，不在这个目录里。

## 旧存档

维度的生成器在创建世界时写入 `level.dat`，之后改模组不会改变已有世界的地形。平台
抬到 Y = 63 之前创建的世界会保留旧布局；想看本指南描述的平台需要新建世界。

## 自定义维度

脚本维度的写法见[维度脚本](dimension-scripting.md)。也可以用普通数据包添加维度，
目录结构与上面一致，项目里附带 `数据包编写示例.md`。
