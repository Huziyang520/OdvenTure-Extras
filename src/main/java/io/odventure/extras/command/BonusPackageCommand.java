package io.odventure.extras.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.odventure.extras.data.BonusDataManager;
import io.odventure.extras.data.BonusPackage;
import io.odventure.extras.util.ItemGivingUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class BonusPackageCommand {

    /** Translation keys - every player-visible string goes through the language files. */
    private static final String KEY_ALREADY_EXISTS = "message.odventure_extras.bonus.already_exists";
    private static final String KEY_CREATED_EMPTY = "message.odventure_extras.bonus.created_empty";
    private static final String KEY_BUILT_INVENTORY = "message.odventure_extras.bonus.built_inventory";
    private static final String KEY_NOT_LOOKING = "message.odventure_extras.bonus.not_looking_at_block";
    private static final String KEY_NO_CONTAINER = "message.odventure_extras.bonus.no_container";
    private static final String KEY_CONTAINER_EMPTY = "message.odventure_extras.bonus.container_empty";
    private static final String KEY_BUILT_CONTAINER = "message.odventure_extras.bonus.built_container";
    private static final String KEY_MOD_POOL = "message.odventure_extras.bonus.created_mod_pool";
    private static final String KEY_REMOVED = "message.odventure_extras.bonus.removed";
    private static final String KEY_NOT_FOUND = "message.odventure_extras.bonus.not_found";
    private static final String KEY_NONE = "message.odventure_extras.bonus.none";
    private static final String KEY_LIST = "message.odventure_extras.bonus.list";
    private static final String KEY_VIEW_HEADER = "message.odventure_extras.bonus.view_header";
    private static final String KEY_VIEW_MOD_POOL = "message.odventure_extras.bonus.view_mod_pool";
    private static final String KEY_VIEW_EMPTY = "message.odventure_extras.bonus.view_empty";
    private static final String KEY_VIEW_ENTRY = "message.odventure_extras.bonus.view_entry";
    private static final String KEY_VIEW_ENTRY_NBT = "message.odventure_extras.bonus.view_entry_nbt";
    private static final String KEY_LOCKED = "message.odventure_extras.bonus.locked";
    private static final String KEY_KEY_USED = "message.odventure_extras.bonus.key_used";
    private static final String KEY_CLAIMED = "message.odventure_extras.bonus.claimed";
    private static final String KEY_KEY_INVALID = "message.odventure_extras.bonus.key_invalid";
    private static final String KEY_GIVE_ALREADY = "message.odventure_extras.bonus.give_already_claimed";
    private static final String KEY_GAVE = "message.odventure_extras.bonus.gave";
    private static final String KEY_RESET = "message.odventure_extras.bonus.reset";

    private static final SuggestionProvider<CommandSourceStack> PACKAGE_SUGGESTIONS =
            (ctx, builder) -> SharedSuggestionProvider.suggest(
                    BonusDataManager.getPackageNames(), builder
            );

    private static void success(CommandSourceStack source, boolean broadcast, String key, Object... args) {
        source.sendSuccess(() -> Component.translatable(key, args), broadcast);
    }

    private static void failure(CommandSourceStack source, String key, Object... args) {
        source.sendFailure(Component.translatable(key, args).withStyle(ChatFormatting.RED));
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("bonuspackage")
                        .then(Commands.literal("build")
                                .requires(source -> source.hasPermission(io.odventure.extras.config.OdventureConfig.adminPermissionLevel()))
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(BonusPackageCommand::buildEmpty)
                                        .then(Commands.literal("inventory")
                                                .executes(BonusPackageCommand::buildFromInventory)
                                        )
                                        .then(Commands.literal("block")
                                                .then(Commands.literal("add")
                                                        .executes(BonusPackageCommand::buildFromBlock)
                                                )
                                        )
                                )
                                .then(Commands.literal("mod")
                                        .requires(source -> source.hasPermission(io.odventure.extras.config.OdventureConfig.adminPermissionLevel()))
                                        .then(Commands.argument("modid", StringArgumentType.string())
                                                .then(Commands.argument("name", StringArgumentType.word())
                                                        .executes(BonusPackageCommand::buildModPackage)
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .requires(source -> source.hasPermission(io.odventure.extras.config.OdventureConfig.adminPermissionLevel()))
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(PACKAGE_SUGGESTIONS)
                                        .executes(BonusPackageCommand::removePackage)
                                )
                        )
                        .then(Commands.literal("list")
                                .executes(BonusPackageCommand::listPackages)
                        )
                        .then(Commands.literal("view")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(PACKAGE_SUGGESTIONS)
                                        .executes(BonusPackageCommand::viewPackage)
                                )
                        )
                        .then(Commands.literal("lock")
                                .requires(source -> source.hasPermission(io.odventure.extras.config.OdventureConfig.adminPermissionLevel()))
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(PACKAGE_SUGGESTIONS)
                                        // documented form: /bonuspackage lock <name> key <key>
                                        .then(Commands.literal("key")
                                                .then(Commands.argument("key", StringArgumentType.string())
                                                        .executes(BonusPackageCommand::lockPackage)
                                                )
                                        )
                                        // shorthand: /bonuspackage lock <name> <key>
                                        .then(Commands.argument("key", StringArgumentType.string())
                                                .executes(BonusPackageCommand::lockPackage)
                                        )
                                )
                        )
                        .then(Commands.literal("key")
                                .then(Commands.argument("key", StringArgumentType.string())
                                        .executes(BonusPackageCommand::claimWithKey)
                                )
                        )
                        .then(Commands.literal("give")
                                .requires(source -> source.hasPermission(io.odventure.extras.config.OdventureConfig.adminPermissionLevel()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("name", StringArgumentType.word())
                                                .suggests(PACKAGE_SUGGESTIONS)
                                                .executes(BonusPackageCommand::givePackage)
                                        )
                                )
                        )
                        .then(Commands.literal("reset")
                                .requires(source -> source.hasPermission(io.odventure.extras.config.OdventureConfig.adminPermissionLevel()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("name", StringArgumentType.word())
                                                .suggests(PACKAGE_SUGGESTIONS)
                                                .executes(BonusPackageCommand::resetClaim)
                                        )
                                )
                        )
        );
    }

    private static int buildEmpty(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        if (BonusDataManager.hasPackage(name)) {
            failure(context.getSource(), KEY_ALREADY_EXISTS, name);
            return 0;
        }
        BonusDataManager.registerPackage(name, new ArrayList<>());
        success(context.getSource(), true, KEY_CREATED_EMPTY, name);
        return 1;
    }

    private static int buildFromInventory(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        ServerPlayer player = context.getSource().getPlayerOrException();

        List<BonusPackage.ItemEntry> items = new ArrayList<>();
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty()) {
                items.add(new BonusPackage.ItemEntry(stack));
            }
        }

        BonusDataManager.registerPackage(name, items);
        success(context.getSource(), true, KEY_BUILT_INVENTORY, name, items.size());
        return 1;
    }

    private static int buildFromBlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        ServerPlayer player = context.getSource().getPlayerOrException();
        Level level = player.level();

        // Raytrace to find the block the player is looking at
        BlockHitResult hitResult = (BlockHitResult) player.pick(20.0D, 1.0F, false);
        if (hitResult.getType() == HitResult.Type.MISS) {
            failure(context.getSource(), KEY_NOT_LOOKING);
            return 0;
        }

        BlockPos pos = hitResult.getBlockPos();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) {
            failure(context.getSource(), KEY_NO_CONTAINER);
            return 0;
        }

        // Read items from the container
        List<BonusPackage.ItemEntry> items = new ArrayList<>();
        ItemGivingUtil.readItemsFromContainer(blockEntity, items);

        if (items.isEmpty()) {
            failure(context.getSource(), KEY_CONTAINER_EMPTY);
            return 0;
        }

        BonusDataManager.registerPackage(name, items);
        success(context.getSource(), true, KEY_BUILT_CONTAINER, name, items.size());
        return 1;
    }

    private static int removePackage(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        if (BonusDataManager.removePackage(name)) {
            success(context.getSource(), true, KEY_REMOVED, name);
            return 1;
        }
        failure(context.getSource(), KEY_NOT_FOUND, name);
        return 0;
    }

    private static int listPackages(CommandContext<CommandSourceStack> context) {
        Set<String> names = BonusDataManager.getPackageNames();
        if (names.isEmpty()) {
            success(context.getSource(), false, KEY_NONE);
            return 1;
        }
        success(context.getSource(), false, KEY_LIST, String.join(", ", names));
        return 1;
    }

    private static int viewPackage(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        BonusPackage pkg = BonusDataManager.getPackage(name);
        if (pkg == null) {
            failure(context.getSource(), KEY_NOT_FOUND, name);
            return 0;
        }

        success(context.getSource(), false, KEY_VIEW_HEADER, name);

        if (pkg.isModPackage()) {
            success(context.getSource(), false, KEY_VIEW_MOD_POOL, pkg.getModId());
        }

        List<BonusPackage.ItemEntry> preview = pkg.resolveItems();
        if (preview.isEmpty()) {
            success(context.getSource(), false, KEY_VIEW_EMPTY);
        }
        for (BonusPackage.ItemEntry entry : preview) {
            ItemStack stack = entry.createStack();
            String itemName = stack.getHoverName().getString();
            String key = entry.getNbt() != null ? KEY_VIEW_ENTRY_NBT : KEY_VIEW_ENTRY;
            success(context.getSource(), false, key, stack.getCount(), itemName, entry.getItemId());
        }
        return 1;
    }

    private static int lockPackage(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        String key = StringArgumentType.getString(context, "key");

        if (!BonusDataManager.lockPackage(name, key)) {
            failure(context.getSource(), KEY_NOT_FOUND, name);
            return 0;
        }

        success(context.getSource(), true, KEY_LOCKED, name);
        return 1;
    }

    private static int claimWithKey(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String key = StringArgumentType.getString(context, "key");
        ServerPlayer player = context.getSource().getPlayerOrException();

        if (BonusDataManager.isKeyConsumed(key)) {
            failure(context.getSource(), KEY_KEY_USED);
            return 0;
        }

        for (String pkgName : BonusDataManager.getPackageNames()) {
            BonusPackage pkg = BonusDataManager.getPackage(pkgName);
            if (pkg != null && key.equals(pkg.getKey())) {
                BonusDataManager.consumeKey(key);
                ItemGivingUtil.giveItemsToPlayer(player, pkg.resolveItems());
                success(context.getSource(), true, KEY_CLAIMED, pkgName);
                return 1;
            }
        }

        failure(context.getSource(), KEY_KEY_INVALID);
        return 0;
    }

    private static int givePackage(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "target");
        String name = StringArgumentType.getString(context, "name");

        BonusPackage pkg = BonusDataManager.getPackage(name);
        if (pkg == null) {
            failure(context.getSource(), KEY_NOT_FOUND, name);
            return 0;
        }

        // Check if the player has already claimed this package (non-key packages only)
        String playerId = target.getUUID().toString();
        if (pkg.getKey() == null && BonusDataManager.hasPlayerClaimed(playerId, name)) {
            failure(context.getSource(), KEY_GIVE_ALREADY, target.getName().getString(), name);
            return 0;
        }

        ItemGivingUtil.giveItemsToPlayer(target, pkg.resolveItems());
        if (pkg.getKey() == null) {
            BonusDataManager.markPlayerClaimed(playerId, name);
        }
        success(context.getSource(), true, KEY_GAVE, name, target.getName().getString());
        return 1;
    }

    private static int resetClaim(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "target");
        String name = StringArgumentType.getString(context, "name");

        BonusDataManager.resetPlayerClaim(target.getUUID().toString(), name);
        success(context.getSource(), true, KEY_RESET, target.getName().getString(), name);
        return 1;
    }

    private static int buildModPackage(CommandContext<CommandSourceStack> context) {
        String modid = StringArgumentType.getString(context, "modid");
        String name = StringArgumentType.getString(context, "name");

        // The pool is resolved when it is claimed, so items added later (or blacklisted
        // by KubeJS) are always taken into account.
        BonusDataManager.registerModPackage(name, modid);
        BonusPackage created = BonusDataManager.getPackage(name);
        int available = created == null ? 0 : created.resolveItems().size();
        success(context.getSource(), true, KEY_MOD_POOL, name, modid, available);
        return 1;
    }
}
