// ============================================
//  Odventure Extras - 传送器物品示例脚本
//  ⚠️ 必须放到 kubejs/startup_scripts/ 目录下
// ============================================

// 示例1：传送到预设维度 industrial_sand
// 实际物品 ID: odventure:sand_teleporter（省略命名空间补 odventure:）
// 默认 targetMode 为 "last"：回到上次离开该维度的位置；targetPos 只是兜底
OdventureTeleporter.create({
    itemId: "sand_teleporter",
    boundDimension: "odventure:industrial_sand",
    targetMode: "last",                 // "last" 回上次离开位置；"fixed" 永远去 targetPos
    targetPos: { x: 0, y: 64, z: 0 },   // last 模式下的兜底落点
    activation: "instant",              // "instant" 右键即传；"hold" 需长按
    infiniteUse: true,
    cooldownTick: 0,
    tooltip: [
        "§7传送至工业沙地维度",
        "§8无限使用"
    ],
    // 贴图路径：模组会据此生成物品模型，
    // 贴图本体需要资源包提供 assets/odventure_extras/textures/item/sand_teleporter.png
    modelResource: "odventure_extras:item/sand_teleporter"
});

// 示例2：固定坐标 + 长按传送（避免误触），有耐久消耗
// 实际物品 ID: odventure:modular_teleporter
OdventureTeleporter.create({
    itemId: "modular_teleporter",
    boundDimension: "odventure:industrial_modular",
    targetMode: "fixed",                // 永远传送到下面的坐标
    targetPos: { x: 100, y: 64, z: 50 },
    activation: "hold",                 // 长按
    holdTicks: 30,                      // 1.5 秒
    infiniteUse: false,
    cooldownTick: 100,                  // 5 秒冷却（按玩家计算）
    tooltip: [
        "§7传送至模块化工业维度",
        "§c长按右键 1.5 秒 · 每次消耗 1 点耐久"
    ],
    modelResource: "odventure_extras:item/modular_teleporter"
});

// 示例3：传送到原版维度（传送器不要求维度是被本模组注册的）
// 实际物品 ID: odventure:end_teleporter
OdventureTeleporter.create({
    itemId: "end_teleporter",
    boundDimension: "minecraft:the_end",
    targetPos: { x: 0, y: 60, z: 0 },
    infiniteUse: true,
    cooldownTick: 200,
    tooltip: [
        "§d传送至末地",
        "§7冷却: 10 秒"
    ],
    modelResource: "odventure_extras:item/end_teleporter"
});

// 示例4：使用完整命名空间 ID 的物品
OdventureTeleporter.create({
    itemId: "my_custom:nether_device",
    boundDimension: "minecraft:the_nether",
    targetPos: { x: 0, y: 128, z: 0 },
    infiniteUse: true,
    cooldownTick: 0,
    tooltip: [
        "§c传送至下界顶部"
    ]
});
