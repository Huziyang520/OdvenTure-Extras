package io.odventure.extras.item;

import guideme.internal.item.GuideItem;
import io.odventure.extras.guide.OdventureGuide;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The guide book of this mod.
 *
 * <p>{@link GuideItem} opens whatever guide id is stored in the stack's {@code guideId} tag;
 * the tag is attached on first use so every stack (creative pick, /give, KubeJS) works.
 */
public class GuideBookItem extends GuideItem {

    public GuideBookItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(TAG_GUIDE_ID)) {
            tag.putString(TAG_GUIDE_ID, OdventureGuide.ID.toString());
        }
        return super.use(level, player, hand);
    }
}
