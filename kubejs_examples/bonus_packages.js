// ============================================
//  Odventure Extras - 奖励包示例脚本
//  ⚠️ 必须放到 kubejs/startup_scripts/ 目录下
// ============================================

// 示例1：给新玩家送基础工具（无密钥 → 单玩家终生只能领一次）
OdventureBonusPackage.create({
    name: "starter_pack",
    items: [
        { id: "minecraft:wooden_pickaxe", count: 1 },
        { id: "minecraft:wooden_axe", count: 1 },
        { id: "minecraft:wooden_shovel", count: 1 },
        { id: "minecraft:cooked_beef", count: 16 },
        { id: "minecraft:torch", count: 32 }
    ]
});

// 示例2：工业扩展包
OdventureBonusPackage.create({
    name: "industrial_pack",
    items: [
        { id: "minecraft:iron_ingot", count: 32 },
        { id: "minecraft:redstone", count: 64 },
        { id: "minecraft:copper_ingot", count: 32 },
        { id: "minecraft:crafting_table", count: 1 },
        { id: "minecraft:furnace", count: 2 }
    ]
});

// 示例3：带 NBT 的物品（nbt 必须是 SNBT 字符串）
OdventureBonusPackage.create({
    name: "combat_pack",
    items: [
        { id: "minecraft:iron_sword", count: 1,
          nbt: '{Enchantments:[{id:"minecraft:sharpness",lvl:5s}],display:{Name:\'{"text":"新兵之剑","color":"aqua"}\'}}' },
        { id: "minecraft:bow", count: 1 },
        { id: "minecraft:arrow", count: 32 },
        { id: "minecraft:shield", count: 1 },
        { id: "minecraft:golden_apple", count: 3 }
    ]
});

// 示例4：密钥礼包（密钥全局一次性，用 /bonuspackage key <密钥> 领取）
OdventureBonusPackage.create({
    name: "vip_pack",
    key: "VIP-2026-SPRING",
    items: [
        { id: "minecraft:diamond", count: 16 },
        { id: "minecraft:netherite_ingot", count: 2 }
    ]
});

// 示例5：模组奖励池黑名单
// /bonuspackage build mod <modid> <包名> 生成的池子会实时遍历该模组的全部物品，
// 这里可以排除不需要发放的调试/占位物品。
OdventureBonusPackage.blacklist("minecraft:air");
OdventureBonusPackage.blacklist("some_mod:debug_item");
// OdventureBonusPackage.allow("some_mod:debug_item");   // 需要时再放开
// OdventureBonusPackage.clearBlacklist();              // 清空黑名单

// ⚠️ 不支持 dynamicReward 函数式奖励（Java 无法在领取时安全回调脚本函数）。
//    需要按条件发奖时，注册多个礼包，再由服务端脚本调用 /bonuspackage give。
