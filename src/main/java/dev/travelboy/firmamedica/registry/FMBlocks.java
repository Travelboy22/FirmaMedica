package dev.travelboy.firmamedica.registry;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.block.HerbPlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The two wild herbs this mod adds. Everything else comes from TFC and Firmalife plants. */
public final class FMBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FirmaMedica.MOD_ID);

    public static final DeferredBlock<HerbPlantBlock> WILD_MINT = BLOCKS.register("wild_mint", () -> new HerbPlantBlock(herb(MapColor.PLANT)));
    public static final DeferredBlock<HerbPlantBlock> WILD_LAVENDER = BLOCKS.register("wild_lavender", () -> new HerbPlantBlock(herb(MapColor.COLOR_PURPLE)));

    private static BlockBehaviour.Properties herb(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noCollission().instabreak().sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    private FMBlocks() {}
}
