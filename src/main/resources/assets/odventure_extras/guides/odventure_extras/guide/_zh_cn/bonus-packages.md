---
navigation:
  title: 奖励包
  position: 4
---

# 奖励包

奖励包是存在存档里的一组命名物品。可以从背包、容器或整个模组抓取内容，然后按
「每人一次」发放，或用一次性密钥保护。

## 指令

编辑与管理类指令需要管理员权限（默认等级 2，可配置）。`list`、`view`、`key` 所有
玩家都能用。

| 指令 | 权限 | 作用 |
|------|------|------|
| `/bonuspackage build <包名>` | OP | 创建空奖励包；包名已存在时报错。 |
| `/bonuspackage build <包名> inventory` | OP | 把背包与快捷栏复制进奖励包；跳过盔甲、副手与饰品栏，且**不清空**背包。 |
| `/bonuspackage build <包名> block add` | OP | 复制你正看着的容器（20 格内）里的全部非空物品；**不清空**容器。 |
| `/bonuspackage build mod <模组ID> <包名>` | OP | 创建模组奖励池：物品在**领取时**才从注册表收集，而不是现在。 |
| `/bonuspackage remove <包名>` | OP | 删除奖励包。 |
| `/bonuspackage list` | 全体 | 只列出包名。 |
| `/bonuspackage view <包名>` | 全体 | 打印物品的数量、名称以及是否带 NBT；模组奖励池会实时解析。 |
| `/bonuspackage lock <包名> key <密钥>` | OP | 设置奖励包的一次性密钥；`/bonuspackage lock <包名> <密钥>` 也可以。 |
| `/bonuspackage key <密钥>` | 全体 | 领取该密钥对应的奖励包。密钥全局消耗，之后永久失效。 |
| `/bonuspackage give <玩家> <包名>` | OP | 直接发给在线玩家。无密钥包每人只能发一次。 |
| `/bonuspackage reset <玩家> <包名>` | OP | 清除该玩家的领取记录，使其可以再次领取。 |

包名是单个单词，不能包含空格。

## 领取规则

- **无密钥**的奖励包在该存档里每个玩家只能领取一次；重复发放会提示已领取。
- **有密钥**的奖励包，密钥全局一次性：谁先使用谁拿到，之后密钥作废。用 `give`
  发放密钥包不会记录领取。
- 背包放不下的物品会掉落在玩家脚下。
- 所有打包方式都会完整保留 NBT、附魔与自定义名称。

## 存储

数据按存档隔离，位于游戏目录下：

```
config/odventureextras/bonus_data/<存档目录名>/
├── bonus_data.json
└── bonus_data.json.bak
```

文件里包含 `bonusPackages`、`playerClaims` 与 `consumedKeys`。写入是原子的，写前会
把上一份保存为备份。手工改坏、无法解析的文件会被改名为
`bonus_data.unreadable-<时间戳>.json`，服务端以空领取数据继续启动，而不是拒绝加载
存档；修好后改回原名即可恢复。

目录可以在配置里改，见[配置](config.md)。

## 脚本奖励包

奖励包也可以由 KubeJS 脚本注册，并能维护模组奖励池黑名单，见
[奖励包脚本](bonus-scripting.md)。
