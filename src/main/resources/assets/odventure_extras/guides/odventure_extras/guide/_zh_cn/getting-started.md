---
navigation:
  title: 快速开始
  position: 1
item_ids:
  - odventure_extras:guide_book
---

# 快速开始

## 安装

1. 把模组的 jar 放进客户端或服务端的 `mods` 文件夹。
2. 在**客户端**还要安装 **Neo Configuration Screen Port**。游戏内设置界面依赖它，
   客户端缺少它就无法启动；专用服务端不需要它。
3. 只有想用指令和脚本时，才需要安装 **KubeJS**。内置维度与传送器不依赖它。
4. 启动一次游戏，让模组生成自己的文件。

## 打开本指南

从创造模式标签页 **工具与实用物品** 取出<ItemLink id="guide_book" />，或者直接
给自己一本：

<CommandLink command="/give @s odventure_extras:guide_book">/give @s odventure_extras:guide_book</CommandLink>

右键即可阅读。把鼠标停在任意本模组的物品上，按住 GuideME 快捷键（默认 **G**），
就能直接跳到讲解该物品的页面。

## 模组的文件放在哪

| 文件夹 | 里面是什么 |
|--------|------------|
| `config/odventure_extras-common.toml` | 设置文件 |
| `config/odventureextras/bonus_data/` | 礼包数据，每个存档一个子文件夹 |
| `kubejs/startup_scripts/` | 你自己写的维度、传送器与礼包脚本 |
| `<存档>/datapacks/odventure_extras_dimensions/` | 由脚本生成的维度数据包 |

## 改完脚本要重启

维度与物品只在游戏启动时创建一次。改完脚本必须完整重启游戏，按 F3+T 或执行
`/reload` 都不够。

## 设置

模组第一次启动时会写出 `config/odventure_extras-common.toml`。你可以手动编辑，
也可以进入游戏后，在模组列表里 Odventure Extras 旁边点配置按钮打开它。每个选项
的含义见[配置](config.md)。
