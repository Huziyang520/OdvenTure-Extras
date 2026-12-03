---
navigation:
  parent: bonus-packages.md
  title: 奖励包脚本
  position: 1
---

# 奖励包脚本

在 `kubejs/startup_scripts/` 里可以注册奖励包并维护模组奖励池黑名单。

```javascript
OdventureBonusPackage.create({
    name: "starter_pack",
    items: [
        { id: "minecraft:wooden_pickaxe", count: 1 },
        { id: "minecraft:cooked_beef", count: 16 },
        { id: "minecraft:diamond_sword", count: 1,
          nbt: '{Enchantments:[{id:"minecraft:sharpness",lvl:5s}]}' }
    ],
    key: "WELCOME-2026"        // 可选的一次性密钥
});

// 让所有模组奖励池跳过这些物品：
OdventureBonusPackage.blacklist("modid:some_item");
OdventureBonusPackage.allow("modid:some_item");
OdventureBonusPackage.clearBlacklist();
```

## 配置项

| 键 | 类型 | 作用 |
|----|------|------|
| `name` | String | 包名，必填。与指令创建的包同名时覆盖它。 |
| `items` | Array | `{ id, count, nbt }`；`count` 默认 1，`nbt` 是 SNBT 字符串。 |
| `key` | String | 可选的一次性密钥，与 `/bonuspackage lock` 设置的是同一个东西。 |

## 黑名单

`blacklist`、`allow`、`clearBlacklist` 只影响 `/bonuspackage build mod` 创建的奖励池。
模组奖励池在领取时才解析物品，所以之后由其它模组新增的物品会自动包含，黑名单里的
ID 会被跳过。

## 不支持动态奖励函数

早期设计里的 `dynamicReward` 函数不会被调用：服务端线程无法在之后安全地回调脚本
函数。请改为「每种结果注册一个奖励包」，再由服务端脚本事件调用
`/bonuspackage give <玩家> <包名>` 发放。
