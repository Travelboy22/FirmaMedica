package dev.travelboy.firmamedica.item;

import dev.travelboy.firmamedica.remedy.Remedy;
import dev.travelboy.firmamedica.remedy.RemedyLogic;
import dev.travelboy.firmamedica.remedy.RemedyManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * A salve or poultice. Hold use to dress your own wounds; use it on another creature to dress theirs.
 * What it does comes from its remedy file (data/firmamedica/firmamedica/remedy). Items with durability
 * (the salve pot) lose one use; the rest are used up.
 */
public class RemedyItem extends Item {
    private final int useTicks;

    public RemedyItem(Properties props, int useTicks) {
        super(props);
        this.useTicks = useTicks;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide()) {
            Remedy remedy = RemedyManager.forItem(stack);
            if (remedy != null && RemedyLogic.apply(user, remedy, stack)) {
                level.playSound(null, user.blockPosition(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.8f, 1.2f);
                return useUp(stack, user);
            }
        }
        return stack;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        Remedy remedy = RemedyManager.forItem(stack);
        if (remedy == null || !RemedyLogic.apply(target, remedy, stack)) return InteractionResult.PASS;
        player.level().playSound(null, target.blockPosition(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.8f, 1.2f);
        ItemStack left = useUp(stack, player);
        if (left != stack) player.setItemInHand(hand, left);
        return InteractionResult.CONSUME;
    }

    private ItemStack useUp(ItemStack stack, LivingEntity user) {
        if (user instanceof Player p && p.getAbilities().instabuild) return stack;
        if (stack.isDamageableItem()) {
            stack.hurtAndBreak(1, user, LivingEntity.getSlotForHand(user.getUsedItemHand()));
        } else {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
