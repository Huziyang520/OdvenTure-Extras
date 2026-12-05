---
navigation:
  parent: bonus-packages.md
  title: 奖励包脚本
  position: 1
---

# 奖励包脚本

在 `kubejs/startup_scripts/` 里的脚本可以注册奖励包，并维护模组物品池的黑名单。

## 一个完整的奖励包

1. `OdventureBonusPackage.create({`
2. `    name: "starter_pack",`
3. `    items: [`
4. `        { id: "minecraft:wooden_pickaxe", count: 1 },`
5. `        { id: "minecraft:cooked_beef", count: 16 }`
6. `    ],`
7. `    key: "WELCOME-2026"`
8. `});`

`key` 是可选项，它设置的就是 `/bonuspackage lock` 设置的那个一次性密钥。每个物品还
可以带 `nbt`，用 SNBT 字符串写下附魔或自定义名称。

## 可以设置的内容

| 键 | 类型 | 含义 |
|----|------|------|
| `name` | 文本 | 包名，必填。与已有奖励包同名时会覆盖它。 |
| `items` | 列表 | 每项包含 `id`，可选 `count` 与可选 `nbt`。 |
| `key` | 文本 | 可选的一次性密钥。 |

## 把物品排除在模组物品池之外

下面三个调用只影响用 `/bonuspackage build mod` 创建的奖励包：

- `OdventureBonusPackage.blacklist("modid:some_item")`——跳过这个物品。
- `OdventureBonusPackage.allow("modid:some_item")`——不再跳过它。
- `OdventureBonusPackage.clearBlacklist()`——清空跳过名单。

模组物品池在领取时才生成，所以其它模组之后新增的物品会自动包含进来，而黑名单里的
物品会被排除。

## 为什么没有奖励函数

旧示例里有一种 `dynamicReward` 函数，用来即时计算奖励。它不会被调用：服务端无法在
之后安全地跳回脚本里。更简单的替代做法是「每种结果注册一个奖励包」，再由服务端脚本
发放，比如执行 `/bonuspackage give <玩家> <包名>`。
