package io.odventure.extras.config;

import io.odventure.extras.data.TeleporterConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The mod's own configuration file ({@code config/odventure_extras-common.toml}).
 *
 * <p>Values are read through the accessors below instead of being baked into the code, so an
 * in-game screen (Neo Configuration Screen Port) and a hand edit of the file both work.
 */
public final class OdventureConfig {

    public static final String DEFAULT_BONUS_DIRECTORY = "config/odventureextras/bonus_data";

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue BUILT_IN_EXPLOSION_PROTECTION;
    private static final ForgeConfigSpec.IntValue TELEPORT_X;
    private static final ForgeConfigSpec.IntValue TELEPORT_Y;
    private static final ForgeConfigSpec.IntValue TELEPORT_Z;

    private static final ForgeConfigSpec.BooleanValue BUILT_IN_TELEPORTERS;
    private static final ForgeConfigSpec.BooleanValue TELEPORTER_INFINITE_USE;
    private static final ForgeConfigSpec.EnumValue<TriggerMode> INDUSTRIAL_ACTIVATION;
    private static final ForgeConfigSpec.IntValue INDUSTRIAL_COOLDOWN_TICKS;
    private static final ForgeConfigSpec.EnumValue<TriggerMode> VANILLA_ACTIVATION;
    private static final ForgeConfigSpec.IntValue VANILLA_HOLD_TICKS;

    private static final ForgeConfigSpec.IntValue ADMIN_PERMISSION_LEVEL;
    private static final ForgeConfigSpec.ConfigValue<String> BONUS_DIRECTORY;

    /** How a built-in teleporter is triggered. Kept separate from {@link TeleporterConfig} so scripts keep their API. */
    public enum TriggerMode {
        INSTANT,
        HOLD
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Rules that apply to the three built-in industrial dimensions.").push("dimensions");
        BUILT_IN_EXPLOSION_PROTECTION = builder
                .comment("Keep explosions from breaking blocks inside the built-in dimensions.",
                        "Script dimensions use their own 'explosionBreakBlock' option instead.")
                .define("builtInExplosionProtection", true);
        TELEPORT_X = builder.comment("Landing X used by /odventure dimension tp and as the built-in teleporters' fallback.")
                .defineInRange("teleportX", 0, -30_000_000, 30_000_000);
        TELEPORT_Y = builder.comment("Landing Y used by /odventure dimension tp and as the built-in teleporters' fallback.",
                        "The built-in platforms have their surface at Y=63, so players land on 64.")
                .defineInRange("teleportY", 64, -2_048, 2_048);
        TELEPORT_Z = builder.comment("Landing Z used by /odventure dimension tp and as the built-in teleporters' fallback.")
                .defineInRange("teleportZ", 0, -30_000_000, 30_000_000);
        builder.pop();

        builder.comment("Item behaviour of the teleporters that ship with the mod.").push("teleporters");
        BUILT_IN_TELEPORTERS = builder.comment("Register the six built-in teleporter items.",
                        "Turning this off leaves already existing items in old worlds untouched but removes them from the creative tab.")
                .define("builtInTeleporters", true);
        TELEPORTER_INFINITE_USE = builder.comment("Built-in teleporters never consume durability.")
                .define("infiniteUse", true);
        INDUSTRIAL_ACTIVATION = builder.comment("How the three industrial teleporters react to a right click.")
                .defineEnum("industrialActivation", TriggerMode.INSTANT);
        INDUSTRIAL_COOLDOWN_TICKS = builder.comment("Right-click cooldown of the industrial teleporters, in ticks (20 = 1 second).",
                        "0 disables the cooldown. The cooldown is tracked per player and shared by all teleporters.")
                .defineInRange("industrialCooldownTicks", 20, 0, 72_000);
        VANILLA_ACTIVATION = builder.comment("How the Overworld / Nether / End teleporters react to a right click.")
                .defineEnum("vanillaActivation", TriggerMode.HOLD);
        VANILLA_HOLD_TICKS = builder.comment("Hold duration of the vanilla-dimension teleporters, in ticks (20 = 1 second).")
                .defineInRange("vanillaHoldTicks", 40, 1, 72_000);
        builder.pop();

        builder.comment("Command permissions.").push("commands");
        ADMIN_PERMISSION_LEVEL = builder.comment("Permission level required for the editing and admin commands",
                        "(/bonuspackage build|remove|lock|give|reset, /bonuspackage build mod).",
                        "2 = operator, 4 = server owner only.")
                .defineInRange("adminPermissionLevel", 2, 0, 4);
        builder.pop();

        builder.comment("Bonus package storage.").push("bonus");
        BONUS_DIRECTORY = builder.comment("Folder for the per-world bonus data, relative to the game/server directory.",
                        "A blank value or one containing '..' falls back to the default.")
                .define("dataDirectory", DEFAULT_BONUS_DIRECTORY);
        builder.pop();

        SPEC = builder.build();
    }

    private OdventureConfig() {
    }

    public static boolean builtInExplosionProtection() {
        return BUILT_IN_EXPLOSION_PROTECTION.get();
    }

    public static int teleportX() {
        return TELEPORT_X.get();
    }

    public static int teleportY() {
        return TELEPORT_Y.get();
    }

    public static int teleportZ() {
        return TELEPORT_Z.get();
    }

    public static boolean builtInTeleporters() {
        return BUILT_IN_TELEPORTERS.get();
    }

    public static boolean teleporterInfiniteUse() {
        return TELEPORTER_INFINITE_USE.get();
    }

    public static TeleporterConfig.ActivationMode industrialActivation() {
        return INDUSTRIAL_ACTIVATION.get() == TriggerMode.HOLD
                ? TeleporterConfig.ActivationMode.HOLD
                : TeleporterConfig.ActivationMode.INSTANT;
    }

    public static int industrialCooldownTicks() {
        return INDUSTRIAL_COOLDOWN_TICKS.get();
    }

    public static TeleporterConfig.ActivationMode vanillaActivation() {
        return VANILLA_ACTIVATION.get() == TriggerMode.HOLD
                ? TeleporterConfig.ActivationMode.HOLD
                : TeleporterConfig.ActivationMode.INSTANT;
    }

    public static int vanillaHoldTicks() {
        return VANILLA_HOLD_TICKS.get();
    }

    public static int adminPermissionLevel() {
        return ADMIN_PERMISSION_LEVEL.get();
    }

    /** The validated bonus data folder, relative to the game directory. */
    public static String bonusDataDirectory() {
        String value = BONUS_DIRECTORY.get();
        if (value == null || value.isBlank() || value.contains("..")) {
            return DEFAULT_BONUS_DIRECTORY;
        }
        return value.replace('\\', '/');
    }
}
