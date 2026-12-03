// ============================================
//  Odventure Extras - 自定义维度示例脚本
//  ⚠️ 必须放到 kubejs/startup_scripts/ 目录下
//     （维度与物品都是启动阶段注册，server_scripts 里不会生效）
// ============================================

// 示例1：一个工业沙地维度（省略命名空间 → 补 odventure:）
// 实际维度 ID: odventure:test_sand
OdventureDimension.create({
    id: "test_sand",
    layers: [
        { block: "minecraft:sandstone", height: 1 },
        { block: "minecraft:sand", height: 10 },
        { block: "minecraft:gravel", height: 5 }
    ],
    doDaylightCycle: false,
    doWeatherCycle: false,      // 注意：1.20.1 无独立天气开关，该项当前不生效
    mobSpawnAllowed: false,
    explosionBreakBlock: false, // 生效：该维度内爆炸不破坏方块
    fixedBrightness: 15
});

// 示例2：一个允许刷怪、可破坏方块的模块化测试维度
// 实际维度 ID: odventure:test_modular
OdventureDimension.create({
    id: "test_modular",
    layers: [
        { block: "minecraft:iron_block", height: 1 },
        { block: "minecraft:stone_bricks", height: 5 },
        { block: "minecraft:polished_blackstone", height: 3 }
    ],
    doDaylightCycle: true,
    doWeatherCycle: false,
    mobSpawnAllowed: true,
    explosionBreakBlock: true,
    fixedBrightness: 10
});

// 示例3：使用完整命名空间 ID
// 实际维度 ID: my_custom:testing_grounds
// ⚠️ 自定义命名空间可以任意取名，但不要在脚本里覆盖内置预设
//    （odventure:industrial_sand / odventure:industrial_modular 会被忽略）
OdventureDimension.create({
    id: "my_custom:testing_grounds",
    layers: [
        { block: "minecraft:bedrock", height: 1 },
        { block: "minecraft:stone", height: 20 },
        { block: "minecraft:dirt", height: 3 },
        { block: "minecraft:grass_block", height: 1 }
    ],
    doDaylightCycle: true,
    doWeatherCycle: true,
    mobSpawnAllowed: true,
    explosionBreakBlock: true,
    fixedBrightness: -1          // 0~15 之外一律按环境光 0.0 处理
});
