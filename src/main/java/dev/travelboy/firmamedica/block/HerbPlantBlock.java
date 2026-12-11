package dev.travelboy.firmamedica.block;

import com.mojang.serialization.MapCodec;
import dev.travelboy.firmamedica.FirmaMedica;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A wild herb (mint, lavender). A plain bush that grows on any block in #firmamedica:herb_soil
 * (TFC's dirt and grass by default). Worldgen places it by TFC climate through the placed features in
 * data/firmamedica/worldgen, which are added to TFC's #tfc:feature/land_plants tag. Drops are in its
 * loot table: herb sprigs always, the plant itself only when cut with a sharp tool (as TFC plants do).
 */
public class HerbPlantBlock extends BushBlock {
    public static final MapCodec<HerbPlantBlock> CODEC = simpleCodec(HerbPlantBlock::new);
    public static final TagKey<Block> HERB_SOIL = TagKey.create(Registries.BLOCK, FirmaMedica.id("herb_soil"));
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);

    public HerbPlantBlock(Properties props) {
        super(props);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(HERB_SOIL) || state.is(BlockTags.DIRT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        Vec3 off = state.getOffset(level, pos);
        return SHAPE.move(off.x, off.y, off.z);
    }
}
