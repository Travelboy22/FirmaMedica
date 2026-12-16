package dev.travelboy.firmamedica.event;

import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.registry.FMItems;
import net.dries007.tfc.util.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Willow bark: right-click a log in #firmamedica:willow_bark_sources (TFC willow logs and wood) with a knife
 * (#c:tools/knife). The log is stripped the same way an axe would strip it and drops willow bark.
 * <p>
 * Resin tapping works the same way on #firmamedica:myrrh_sources (acacia) and #firmamedica:frankincense_sources
 * (kapok): the log is stripped and, where the average temperature is warm enough, it may weep a lump of resin.
 */
@EventBusSubscriber(modid = FirmaMedica.MOD_ID)
public final class BarkStripping {
    public static final TagKey<Block> SOURCES = TagKey.create(Registries.BLOCK, FirmaMedica.id("willow_bark_sources"));
    public static final TagKey<Block> MYRRH_SOURCES = TagKey.create(Registries.BLOCK, FirmaMedica.id("myrrh_sources"));
    public static final TagKey<Block> FRANKINCENSE_SOURCES = TagKey.create(Registries.BLOCK, FirmaMedica.id("frankincense_sources"));
    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!held.is(KNIVES)) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Item drop;
        if (state.is(SOURCES)) {
            if (!FMConfig.BARK_STRIPPING.get()) return;
            drop = FMItems.WILLOW_BARK.get();
        } else if (state.is(MYRRH_SOURCES) || state.is(FRANKINCENSE_SOURCES)) {
            if (!FMConfig.RESIN_TAPPING.get()) return;
            drop = state.is(MYRRH_SOURCES) ? FMItems.MYRRH.get() : FMItems.FRANKINCENSE.get();
        } else return;
        UseOnContext ctx = new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec());
        BlockState stripped = state.getToolModifiedState(ctx, ItemAbilities.AXE_STRIP, false);
        if (stripped == null || stripped == state) stripped = strippedByName(state);
        if (stripped == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        if (level.isClientSide()) return;
        level.setBlock(pos, stripped, 11);
        level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1f, 1.2f);
        int count = drop == FMItems.WILLOW_BARK.get() ? FMConfig.BARK_PER_LOG.get() : resinCount(level, pos);
        if (count > 0) {
            Block.popResourceFromFace(level, pos, event.getFace() == null ? Direction.UP : event.getFace(), new ItemStack(drop, count));
        }
        held.hurtAndBreak(1, event.getEntity(), LivingEntity.getSlotForHand(event.getHand()));
    }

    /** One lump of resin, by chance, and only where the tree grows warm enough. */
    static int resinCount(Level level, BlockPos pos) {
        if (Climate.getAverageTemperature(level, pos) < FMConfig.RESIN_MIN_TEMPERATURE.get()) return 0;
        return level.getRandom().nextDouble() < FMConfig.RESIN_CHANCE.get() ? 1 : 0;
    }

    /**
     * TFC only strips logs for axes, so for a knife the stripped block is found by TFC's naming:
     * ns:wood/log/x becomes ns:wood/stripped_log/x and ns:wood/wood/x becomes ns:wood/stripped_wood/x
     * (ArborFirmaCraft uses the same names). Dynamic Trees branches become ns:stripped_x_branch.
     * Block state properties such as the axis or a branch's radius are kept.
     */
    @Nullable
    static BlockState strippedByName(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = id.getPath();
        String stripped;
        if (path.contains("/log/")) stripped = path.replace("/log/", "/stripped_log/");
        else if (path.contains("/wood/wood/")) stripped = path.replace("/wood/wood/", "/wood/stripped_wood/");
        else if (path.startsWith("wood/wood/")) stripped = "wood/stripped_wood/" + path.substring("wood/wood/".length());
        // Dynamic Trees (dttfc:acacia_branch and so on): the stripped branch keeps the radius, so the tree stays whole
        else if (path.endsWith("_branch") && !path.startsWith("stripped_")) stripped = "stripped_" + path;
        else return null;
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), stripped))
                .map(b -> b.withPropertiesOf(state)).orElse(null);
    }

    private BarkStripping() {}
}
