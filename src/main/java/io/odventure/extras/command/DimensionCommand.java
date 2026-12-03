package io.odventure.extras.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.odventure.extras.data.DimensionRegistry;
import io.odventure.extras.util.TeleportUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DimensionCommand {

    private static final String KEY_NOT_FOUND = "message.odventure_extras.dimension.not_found";
    private static final String KEY_TELEPORT_FAILED = "message.odventure_extras.dimension.teleport_failed";
    private static final String KEY_LIST = "message.odventure_extras.dimension.list";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("odventure")
                        .then(Commands.literal("dimension")
                                .then(Commands.literal("tp")
                                        .then(Commands.argument("dimensionId", StringArgumentType.string())
                                                .executes(DimensionCommand::teleportToDimension)
                                        )
                                )
                                .then(Commands.literal("list")
                                        .executes(DimensionCommand::listDimensions)
                                )
                        )
        );
    }

    private static int teleportToDimension(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String dimIdStr = StringArgumentType.getString(context, "dimensionId");

        if (!dimIdStr.contains(":")) {
            dimIdStr = "odventure:" + dimIdStr;
        }

        ResourceLocation dimId = ResourceLocation.parse(dimIdStr);

        if (!DimensionRegistry.isDimensionRegistered(dimId)) {
            context.getSource().sendFailure(
                    Component.translatable(KEY_NOT_FOUND, dimId.toString()).withStyle(ChatFormatting.RED)
            );
            return 0;
        }

        ServerPlayer player = context.getSource().getPlayerOrException();
        // Landing spot is configurable (default 0/64/0, which is the surface of the built-in platforms).
        BlockPos spawnPos = new BlockPos(
                io.odventure.extras.config.OdventureConfig.teleportX(),
                io.odventure.extras.config.OdventureConfig.teleportY(),
                io.odventure.extras.config.OdventureConfig.teleportZ());

        boolean success = TeleportUtil.teleportToDimension(player, dimId, spawnPos);

        if (!success) {
            context.getSource().sendFailure(
                    Component.translatable(KEY_TELEPORT_FAILED, dimId.toString()).withStyle(ChatFormatting.RED)
            );
        }

        return 1;
    }

    private static int listDimensions(CommandContext<CommandSourceStack> context) {
        Stream<String> customDims = DimensionRegistry.getCustomDimensions().stream()
                .map(c -> c.getId().toString());
        // Always list every built-in dimension, so adding one to the mod cannot forget to
        // update this command again.
        Stream<String> presetDims = DimensionRegistry.getBuiltInDimensionIds().stream()
                .map(ResourceLocation::toString);

        String dimList = Stream.concat(presetDims, customDims)
                .collect(Collectors.joining(", "));

        context.getSource().sendSuccess(
                () -> Component.translatable(KEY_LIST, dimList),
                false
        );

        return 1;
    }
}
