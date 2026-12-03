package io.odventure.extras.data;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.Registries;

import java.util.List;

/**
 * The dimensions that ship with the mod and cannot be replaced by scripts.
 *
 * <p>Everything that used to be duplicated across the registry, the chunk decorator,
 * the teleporter list and the command lives here once: the dimension id, its platform
 * block and the palette used to decorate a chunk.
 */
public final class BuiltInDimensions {

    /** One built-in dimension: id, platform block and the blocks used by the modular pattern. */
    public record Definition(String id, Block platform, Block border, Block light, boolean modular) {
        public ResourceLocation dimensionId() {
            return new ResourceLocation(DimensionRegistry.NAMESPACE, id);
        }

        public ResourceKey<Level> dimensionKey() {
            return ResourceKey.create(Registries.DIMENSION, dimensionId());
        }

        /** {@code industrial_sand} -> {@code industrial_sand_teleporter}. */
        public String teleporterPath() {
            return id + "_teleporter";
        }

        public ResourceLocation teleporterItemId() {
            return new ResourceLocation("odventure_extras", teleporterPath());
        }
    }

    private static final List<Definition> ALL = List.of(
            new Definition("industrial_sand", Blocks.SANDSTONE, Blocks.SANDSTONE, Blocks.SANDSTONE, false),
            new Definition("industrial_modular", Blocks.DEEPSLATE, Blocks.DEEPSLATE_TILES, Blocks.SEA_LANTERN, true),
            new Definition("industrial_modular_stone", Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.SEA_LANTERN, true));

    private BuiltInDimensions() {
    }

    public static List<Definition> all() {
        return ALL;
    }

    public static Definition sand() {
        return ALL.get(0);
    }

    /** The definition of a built-in dimension, or {@code null} for any other dimension. */
    public static Definition byDimension(ResourceLocation id) {
        for (Definition definition : ALL) {
            if (definition.dimensionId().equals(id)) {
                return definition;
            }
        }
        return null;
    }

    public static boolean isBuiltIn(ResourceLocation id) {
        return byDimension(id) != null;
    }
}
