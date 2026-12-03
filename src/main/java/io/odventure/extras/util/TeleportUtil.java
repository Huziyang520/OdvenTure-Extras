package io.odventure.extras.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;

public class TeleportUtil {

    public static boolean teleportToDimension(ServerPlayer player, ResourceLocation targetDimId, BlockPos targetPos) {
        MinecraftServer server = player.getServer();
        if (server == null) return false;

        ResourceKey<Level> dimensionKey = ResourceKey.create(Registries.DIMENSION, targetDimId);
        ServerLevel targetLevel = server.getLevel(dimensionKey);

        if (targetLevel == null) return false;

        BlockPos pos = targetPos != null ? targetPos : findSafePosition(targetLevel, player.blockPosition());
        if (pos == null) {
            pos = new BlockPos(0, 64, 0);
        }

        pos = ensureSafePosition(targetLevel, pos);

        Vec3 targetVec = new Vec3(pos.getX() + 0.5D, pos.getY() + 0.0D, pos.getZ() + 0.5D);

        player.teleportTo(targetLevel, targetVec.x, targetVec.y, targetVec.z, player.getYRot(), player.getXRot());

        return true;
    }

    private static BlockPos findSafePosition(ServerLevel level, BlockPos hint) {
        if (isSafePosition(level, hint)) {
            return hint;
        }
        for (int y = level.dimensionType().height() - 1; y > level.dimensionType().minY(); y--) {
            BlockPos checkPos = new BlockPos(hint.getX(), y, hint.getZ());
            if (isSafePosition(level, checkPos)) {
                return checkPos;
            }
        }
        return new BlockPos(0, 64, 0);
    }

    private static BlockPos ensureSafePosition(ServerLevel level, BlockPos pos) {
        if (isSafePosition(level, pos)) {
            return pos;
        }
        int maxY = level.dimensionType().minY() + level.dimensionType().height();
        for (int y = pos.getY(); y < maxY - 1; y++) {
            BlockPos checkPos = new BlockPos(pos.getX(), y, pos.getZ());
            if (isSafePosition(level, checkPos)) {
                return checkPos;
            }
        }
        for (int y = pos.getY(); y > level.dimensionType().minY(); y--) {
            BlockPos checkPos = new BlockPos(pos.getX(), y, pos.getZ());
            if (isSafePosition(level, checkPos)) {
                return checkPos;
            }
        }
        BlockPos platformPos = new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ());
        if (level.getBlockState(platformPos).isAir()) {
            level.setBlockAndUpdate(platformPos, Blocks.STONE.defaultBlockState());
        }
        return pos;
    }

    private static boolean isSafePosition(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).isSolid()) return false;
        if (level.getBlockState(pos.above()).isSolid()) return false;
        if (level.getBlockState(pos.below()).isAir()) return false;
        WorldBorder border = level.getWorldBorder();
        return border.isWithinBounds(pos);
    }
}