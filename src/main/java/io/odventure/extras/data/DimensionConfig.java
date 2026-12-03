package io.odventure.extras.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class DimensionConfig {
    private final ResourceLocation id;
    private final List<LayerConfig> layers;
    private final boolean doDaylightCycle;
    private final boolean doWeatherCycle;
    private final boolean mobSpawnAllowed;
    private final boolean explosionBreakBlock;
    private final float gravityModifier;
    private final int fixedBrightness;
    private final boolean generateStructures;

    public DimensionConfig(ResourceLocation id, List<LayerConfig> layers,
                           boolean doDaylightCycle, boolean doWeatherCycle,
                           boolean mobSpawnAllowed, boolean explosionBreakBlock,
                           float gravityModifier, int fixedBrightness,
                           boolean generateStructures) {
        this.id = id;
        this.layers = layers;
        this.doDaylightCycle = doDaylightCycle;
        this.doWeatherCycle = doWeatherCycle;
        this.mobSpawnAllowed = mobSpawnAllowed;
        this.explosionBreakBlock = explosionBreakBlock;
        this.gravityModifier = gravityModifier;
        this.fixedBrightness = fixedBrightness;
        this.generateStructures = generateStructures;
    }

    public ResourceLocation getId() {
        return id;
    }

    public List<LayerConfig> getLayers() {
        return layers;
    }

    public boolean doDaylightCycle() {
        return doDaylightCycle;
    }

    public boolean doWeatherCycle() {
        return doWeatherCycle;
    }

    public boolean isMobSpawnAllowed() {
        return mobSpawnAllowed;
    }

    public boolean canExplosionBreakBlock() {
        return explosionBreakBlock;
    }

    public float getGravityModifier() {
        return gravityModifier;
    }

    public int getFixedBrightness() {
        return fixedBrightness;
    }

    /** Whether vanilla structures (villages, mineshafts, ...) may generate. */
    public boolean isGenerateStructures() {
        return generateStructures;
    }

    public static class LayerConfig {
        private final ResourceLocation block;
        private final int height;

        public LayerConfig(ResourceLocation block, int height) {
            this.block = block;
            this.height = height;
        }

        public ResourceLocation getBlock() {
            return block;
        }

        public int getHeight() {
            return height;
        }
    }
}