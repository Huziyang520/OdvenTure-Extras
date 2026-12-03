---
navigation:
  title: 快速开始
  position: 1
item_ids:
  - odventure_extras:guide_book
---

# 快速开始

## 安装

1. 把模组 jar 放进实例或服务端的 `mods` 目录。
2. 同时安装 **KubeJS**，否则指令与脚本保持禁用。
3. 安装 **GuideME** 才能看到本指南和指南书物品。
4. 启动一次游戏，服务端首次启动时会创建数据目录。

## 打开本指南

指南书没有定义合成配方；从创造模式标签页 **工具与实用物品** 取出
<ItemLink id="guide_book" />，或直接给自己：

<CommandLink command="/give @s odventure_extras:guide_book">/give @s odventure_extras:guide_book</CommandLink>

右键指南书即可打开。悬停在任意模组物品上时长按 GuideME 快捷键（默认 **G**），
可以直接跳到讲解该物品的页面。

## 目录

| 目录 | 内容 |
|------|------|
| `config/odventure_extras-common.toml` | 模组配置文件 |
| `config/odventureextras/bonus_data/` | 奖励包数据，每个存档一个子目录 |
| `kubejs/startup_scripts/` | 维度、传送器与奖励包脚本 |
| `<存档>/datapacks/odventure_extras_dimensions/` | 由脚本生成的维度数据包 |

## 改脚本后必须重启

维度与物品只在启动阶段注册一次。改完脚本必须完整重启游戏，按 F3+T 或 `/reload`
都不够。

## 配置

首次启动会写出 `config/odventure_extras-common.toml`。可以手动编辑，也可以安装
**Neo Configuration Screen Port**，用模组列表里的配置按钮打开图形界面。全部选项见
[配置](config.md)。
