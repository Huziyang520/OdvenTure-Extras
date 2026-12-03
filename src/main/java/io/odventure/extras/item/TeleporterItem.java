package io.odventure.extras.item;

import io.odventure.extras.config.OdventureConfig;
import io.odventure.extras.data.TeleporterConfig;
import io.odventure.extras.data.TeleporterPositions;
import io.odventure.extras.util.TeleportUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeleporterItem extends Item {
    private final TeleporterConfig config;
    private static final Map<UUID, Long> cooldownMap = new HashMap<>();

    public TeleporterItem(TeleporterConfig config) {
        super(new Item.Properties().stacksTo(1));
        this.config = config;
    }

    public TeleporterConfig getConfig() {
        return config;
    }

    // ------------------------------------------------------------------ use

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        if (!isEnabled()) {
            return InteractionResultHolder.pass(stack);
        }

        if (activation() == TeleporterConfig.ActivationMode.HOLD) {
            // Start the "hold" animation; the teleport happens in finishUsingItem.
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        teleport(serverPlayer, stack, hand);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return Math.max(1, holdTicks());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            teleport(serverPlayer, stack, entity.getUsedItemHand());
        }
        return stack;
    }

    /** The actual teleport: cooldown check, target resolution, feedback, durability. */
    private void teleport(ServerPlayer player, ItemStack stack, InteractionHand hand) {
        if (isOnCooldown(player)) {
            player.displayClientMessage(
                    Component.translatable("message.odventure_extras.teleporter.cooldown")
                            .withStyle(ChatFormatting.RED),
                    false);
            return;
        }

        ResourceLocation targetDim = config.getBoundDimension();
        BlockPos targetPos = resolveTarget(player, targetDim);

        boolean success = TeleportUtil.teleportToDimension(player, targetDim, targetPos);

        if (success) {
            setCooldown(player, cooldownTicks());
            if (!infiniteUse()) {
                stack.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));
            }
        } else {
            player.displayClientMessage(
                    Component.translatable("message.odventure_extras.teleporter.failed", targetDim.toString())
                            .withStyle(ChatFormatting.RED),
                    false);
        }
    }

    /**
     * {@code LAST_POSITION} sends the player back to where they last left that dimension;
     * when nothing was recorded yet the configured position is used instead.
     */
    private BlockPos resolveTarget(ServerPlayer player, ResourceLocation targetDim) {
        if (config.getTargetMode() == TeleporterConfig.TargetMode.LAST_POSITION) {
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, targetDim);
            BlockPos remembered = TeleporterPositions.recall(player, key);
            if (remembered != null) {
                return remembered;
            }
        }
        return configuredTarget();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (config.getTooltip() != null) {
            tooltip.addAll(config.getTooltip());
        }
    }

    // --------------------------------------------------- config-driven behaviour

    /** Built-in teleporters can be switched off in the config file; script ones are always active. */
    private boolean isEnabled() {
        return !config.isBuiltIn() || OdventureConfig.builtInTeleporters();
    }

    private boolean isVanillaDimension() {
        return "minecraft".equals(config.getBoundDimension().getNamespace());
    }

    private TeleporterConfig.ActivationMode activation() {
        if (!config.isBuiltIn()) {
            return config.getActivation();
        }
        return isVanillaDimension() ? OdventureConfig.vanillaActivation() : OdventureConfig.industrialActivation();
    }

    private int holdTicks() {
        if (config.isBuiltIn() && isVanillaDimension()) {
            return OdventureConfig.vanillaHoldTicks();
        }
        return config.getHoldTicks();
    }

    private int cooldownTicks() {
        if (!config.isBuiltIn()) {
            return config.getCooldownTick();
        }
        return isVanillaDimension() ? OdventureConfig.vanillaHoldTicks() : OdventureConfig.industrialCooldownTicks();
    }

    private boolean infiniteUse() {
        return config.isBuiltIn() ? OdventureConfig.teleporterInfiniteUse() : config.isInfiniteUse();
    }

    /** The config landing spot applies to the industrial presets; vanilla ones search for a safe spot. */
    private BlockPos configuredTarget() {
        if (config.isBuiltIn() && config.getTargetPos() != null) {
            return new BlockPos(
                    OdventureConfig.teleportX(), OdventureConfig.teleportY(), OdventureConfig.teleportZ());
        }
        return config.getTargetPos();
    }

    // -------------------------------------------------------------- cooldown

    private boolean isOnCooldown(Player player) {
        Long cooldownUntil = cooldownMap.get(player.getUUID());
        if (cooldownUntil == null) return false;
        return System.currentTimeMillis() < cooldownUntil;
    }

    private void setCooldown(Player player, int tickCooldown) {
        if (tickCooldown <= 0) return;
        long ms = tickCooldown * 50L; // 50ms per tick
        cooldownMap.put(player.getUUID(), System.currentTimeMillis() + ms);
    }
}
