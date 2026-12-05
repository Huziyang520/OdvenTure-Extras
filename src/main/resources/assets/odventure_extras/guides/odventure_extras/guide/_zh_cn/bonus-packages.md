---
navigation:
  title: 奖励包
  position: 4
---

# 奖励包

奖励包是一堆存在存档里的、有名字的物品。你可以从自己的背包、从箱子、甚至从一整个
模组里收集物品放进包里，然后让每位玩家领取一次，或者用密钥保护它。

## 指令

编辑和管理类指令面向管理员，查看和领取面向所有人。

| 指令 | 谁可用 | 作用 |
|------|--------|------|
| `/bonuspackage build <包名>` | OP | 创建一个空奖励包。 |
| `/bonuspackage build <包名> inventory` | OP | 把你的背包与快捷栏复制进去，不会清空你的背包。 |
| `/bonuspackage build <包名> block add` | OP | 复制你正看着的容器，不会清空容器。 |
| `/bonuspackage build mod <模组ID> <包名>` | OP | 创建该模组的物品池，领取时才生成清单。 |
| `/bonuspackage remove <包名>` | OP | 删除奖励包。 |
| `/bonuspackage list` | 全体 | 只列出包名。 |
| `/bonuspackage view <包名>` | 全体 | 显示物品、数量以及是否带 NBT。 |
| `/bonuspackage lock <包名> key <密钥>` | OP | 为该包设置一次性密钥。 |
| `/bonuspackage key <密钥>` | 全体 | 领取该密钥对应的奖励包。 |
| `/bonuspackage give <玩家> <包名>` | OP | 直接发给在线的玩家。 |
| `/bonuspackage reset <玩家> <包名>` | OP | 清除该玩家的领取记录，使其可以再次领取。 |

包名是单个词，不能带空格。`remove`、`view`、`lock`、`give`、`reset` 都支持用
Tab 补全包名。

## 领取规则

- **没有密钥**的奖励包，在同一存档里每位玩家只能领取一次。再次发放会提示已经领过。
- **带密钥**的奖励包，密钥全局通用且只用一次：第一位使用的玩家拿走奖励，密钥随即
  作废。
- 背包放不下的物品会掉在玩家脚下。
- 无论用哪种方式打包，附魔、自定义名称和其它物品数据都会完整保留。

## 存在哪里

每个存档的数据各自独立，位于游戏目录下的 `config/odventureextras/bonus_data/<存档>/`。

里面是 `bonus_data.json` 和一个名为 `bonus_data.json.bak` 的备份。写入是原子操作，
即使崩溃也不会留下写了一半的文件。如果手工修改过的文件无法读取，模组会把它改名为
`bonus_data.unreadable-<时间>.json`，并以空的领取数据启动，而不是拒绝打开世界。修好
文件后改回原名即可恢复。

这个文件夹可以在设置里移动，见[配置](config.md)。

## 用脚本创建

奖励包也可以由 KubeJS 脚本注册，还能为模组物品池维护黑名单，见
[奖励包脚本](bonus-scripting.md)。
