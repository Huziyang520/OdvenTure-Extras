package io.odventure.extras.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * Remembers, per player and per dimension, where that player last was.
 *
 * <p>Stored in the player's own persistent data, so it lives in the world's {@code playerdata}
 * and needs no extra file handling. Teleporters configured with
 * {@link TeleporterConfig.TargetMode#LAST_POSITION} use it; when nothing was recorded yet they
 * fall back to the configured target position.
 */
public final class TeleporterPositions {

    private static final String PREFIX = "odventure_extras:last_pos/";

    private TeleporterPositions() {
    }

    public static void remember(ServerPlayer player, ResourceKey<Level> dimension) {
        if (player == null || dimension == null) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        data.putLong(PREFIX + dimension.location(), player.blockPosition().asLong());
    }

    /** @return the recorded position, or {@code null} when this player never left that dimension */
    public static BlockPos recall(ServerPlayer player, ResourceKey<Level> dimension) {
        if (player == null || dimension == null) {
            return null;
        }
        CompoundTag data = player.getPersistentData();
        String key = PREFIX + dimension.location();
        if (!data.contains(key)) {
            return null;
        }
        return BlockPos.of(data.getLong(key));
    }
}
