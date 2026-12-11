package dev.travelboy.firmamedica.event;

import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.registry.FMItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Willow bark: right-click a log in #firmamedica:willow_bark_sources (TFC willow logs and wood) with a knife
 * (#c:tools/knife). The log is stripped the same way an axe would strip it and drops willow bark.
 */
@EventBusSubscriber(modid = FirmaMedica.MOD_ID)
public final class BarkStripping {
    public static final TagKey<Block> SOURCES = TagKey.create(Registries.BLOCK, FirmaMedica.id("willow_bark_sources"));
    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!held.is(KNIVES) || !FMConfig.BARK_STRIPPING.get()) return;
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!state.is(SOURCES)) return;
        UseOnContext ctx = new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec());
        BlockState stripped = state.getToolModifiedState(ctx, ItemAbilities.AXE_STRIP, false);
        if (stripped == null || stripped == state) stripped = strippedByName(state);
        if (stripped == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        if (event.getLevel().isClientSide()) return;
        event.getLevel().setBlock(event.getPos(), stripped, 11);
        event.getLevel().playSound(null, event.getPos(), SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1f, 1.2f);
        Block.popResourceFromFace(event.getLevel(), event.getPos(), event.getFace() == null ? net.minecraft.core.Direction.UP : event.getFace(),
                new ItemStack(FMItems.WILLOW_BARK.get(), FMConfig.BARK_PER_LOG.get()));
        held.hurtAndBreak(1, event.getEntity(), LivingEntity.getSlotForHand(event.getHand()));
    }

    /**
     * TFC only strips logs for axes, so for a knife the stripped block is found by TFC's naming:
     * ns:wood/log/x becomes ns:wood/stripped_log/x and ns:wood/wood/x becomes ns:wood/stripped_wood/x
     * (ArborFirmaCraft uses the same names). Block state properties such as the axis are kept.
     */
    @Nullable
    static BlockState strippedByName(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = id.getPath();
        String stripped;
        if (path.contains("/log/")) stripped = path.replace("/log/", "/stripped_log/");
        else if (path.contains("/wood/wood/")) stripped = path.replace("/wood/wood/", "/wood/stripped_wood/");
        else if (path.startsWith("wood/wood/")) stripped = "wood/stripped_wood/" + path.substring("wood/wood/".length());
        else return null;
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), stripped))
                .map(b -> b.withPropertiesOf(state)).orElse(null);
    }

    private BarkStripping() {}
}
