package io.odventure.extras.data;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class TeleporterConfig {

    /** Where a teleporter sends the player. */
    public enum TargetMode {
        /** The place that player last left this dimension (default), falling back to {@code targetPos}. */
        LAST_POSITION,
        /** Always {@code targetPos}. */
        FIXED
    }

    /** How the teleporter is triggered. */
    public enum ActivationMode {
        /** A single right click. */
        INSTANT,
        /** Hold right click for {@code holdTicks} ticks. */
        HOLD
    }

    private final ResourceLocation itemId;
    private final ResourceLocation boundDimension;
    private final BlockPos targetPos;
    private final TargetMode targetMode;
    private final ActivationMode activation;
    private final int holdTicks;
    private final boolean infiniteUse;
    private final int cooldownTick;
    private final List<Component> tooltip;
    private final ResourceLocation modelResource;
    private final boolean builtIn;

    /** Script-defined teleporter: every value comes from the script. */
    public TeleporterConfig(ResourceLocation itemId, ResourceLocation boundDimension,
                            BlockPos targetPos, TargetMode targetMode,
                            ActivationMode activation, int holdTicks,
                            boolean infiniteUse, int cooldownTick,
                            List<Component> tooltip, ResourceLocation modelResource) {
        this(itemId, boundDimension, targetPos, targetMode, activation, holdTicks,
                infiniteUse, cooldownTick, tooltip, modelResource, false);
    }

    /**
     * @param builtIn {@code true} for the teleporters that ship with the mod. Their trigger,
     *                cooldown and durability are taken from the config file when they are used,
     *                because the config is not loaded yet while the items are registered.
     */
    public TeleporterConfig(ResourceLocation itemId, ResourceLocation boundDimension,
                            BlockPos targetPos, TargetMode targetMode,
                            ActivationMode activation, int holdTicks,
                            boolean infiniteUse, int cooldownTick,
                            List<Component> tooltip, ResourceLocation modelResource,
                            boolean builtIn) {
        this.itemId = itemId;
        this.boundDimension = boundDimension;
        this.targetPos = targetPos;
        this.targetMode = targetMode;
        this.activation = activation;
        this.holdTicks = holdTicks;
        this.infiniteUse = infiniteUse;
        this.cooldownTick = cooldownTick;
        this.tooltip = tooltip;
        this.modelResource = modelResource;
        this.builtIn = builtIn;
    }

    public ResourceLocation getItemId() {
        return itemId;
    }

    public ResourceLocation getBoundDimension() {
        return boundDimension;
    }

    public BlockPos getTargetPos() {
        return targetPos;
    }

    public TargetMode getTargetMode() {
        return targetMode;
    }

    public ActivationMode getActivation() {
        return activation;
    }

    public int getHoldTicks() {
        return holdTicks;
    }

    public boolean isInfiniteUse() {
        return infiniteUse;
    }

    public int getCooldownTick() {
        return cooldownTick;
    }

    public List<Component> getTooltip() {
        return tooltip;
    }

    public ResourceLocation getModelResource() {
        return modelResource;
    }

    /** Whether this is one of the mod's own teleporters (config driven) rather than a script one. */
    public boolean isBuiltIn() {
        return builtIn;
    }
}
