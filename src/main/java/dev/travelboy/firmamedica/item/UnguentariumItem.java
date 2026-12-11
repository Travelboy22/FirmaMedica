package dev.travelboy.firmamedica.item;

import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.registry.FMComponents;
import dev.travelboy.firmamedica.remedy.Remedy;
import dev.travelboy.firmamedica.remedy.RemedyLogic;
import dev.travelboy.firmamedica.remedy.RemedyManager;
import net.minecraft.ChatFormatting;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/**
 * Unguentarium: a small fired clay flask for oils. Filled from a TFC barrel (container slot or right-click),
 * it anoints the holder (hold use) or another creature (use on it). Each use takes the dose set in the oil's
 * remedy file and applies its effects. The fluid sits in the firmamedica:fluid data component, handled by
 * {@link OilFluidHandler}.
 */
public class UnguentariumItem extends Item {
    public UnguentariumItem(Properties props) {
        super(props);
    }

    public static FluidStack getFluid(ItemStack stack) {
        return stack.getOrDefault(FMComponents.FLUID, SimpleFluidContent.EMPTY).copy();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (getFluid(stack).isEmpty()) return InteractionResultHolder.pass(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 24;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide()) anoint(stack, user, user);
        return stack;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (getFluid(stack).isEmpty()) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        return anoint(held, player, target) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    private static boolean anoint(ItemStack stack, LivingEntity user, LivingEntity target) {
        FluidStack fluid = getFluid(stack);
        Remedy remedy = RemedyManager.forFluid(fluid);
        if (remedy == null) {
            if (user instanceof Player p) p.displayClientMessage(Component.translatable("firmamedica.unguentarium.not_remedy"), true);
            return false;
        }
        if (!RemedyLogic.apply(target, remedy, stack)) return false;
        user.level().playSound(null, target.blockPosition(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.6f, 1.6f);
        if (!(user instanceof Player p && p.getAbilities().instabuild)) {
            new OilFluidHandler(stack).drain(remedy.fluidAmount(), IFluidHandler.FluidAction.EXECUTE);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        FluidStack fluid = getFluid(stack);
        if (fluid.isEmpty()) {
            tooltip.add(Component.translatable("firmamedica.unguentarium.empty").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("firmamedica.unguentarium.contents", fluid.getHoverName(), fluid.getAmount(), FMConfig.unguentariumCapacity()).withStyle(ChatFormatting.GRAY));
        }
    }
}
