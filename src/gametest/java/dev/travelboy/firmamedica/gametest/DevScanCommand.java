package dev.travelboy.firmamedica.gametest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.registry.FMBlocks;
import net.dries007.tfc.util.climate.Climate;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Dev-only command (gametest source set, never in the jar): /fmscan radius counts wild mint and lavender on
 * the surface within radius blocks and reports the nearest of each with its TFC climate.
 */
@EventBusSubscriber(modid = FirmaMedica.MOD_ID)
public final class DevScanCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("fmscan").then(Commands.argument("r", IntegerArgumentType.integer(8, 512)).executes(c -> {
            ServerLevel level = c.getSource().getLevel();
            BlockPos o = BlockPos.containing(c.getSource().getPosition());
            int r = IntegerArgumentType.getInteger(c, "r");
            final String here = "here avgT " + String.format("%.1f", Climate.getAverageTemperature(level, o)) + " gw " + (int) Climate.getAverageGroundwater(level, o);
            c.getSource().sendSuccess(() -> Component.literal(here), false);
            Block calendula = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse("tfc:plant/calendula"));
            for (Block b : new Block[] {FMBlocks.WILD_MINT.get(), FMBlocks.WILD_LAVENDER.get(), calendula}) {
                int n = 0; BlockPos best = null; double bd = Double.MAX_VALUE;
                for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                    int bx = o.getX() + x, bz = o.getZ() + z;
                    if (!level.hasChunk(bx >> 4, bz >> 4)) continue;
                    int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
                    for (int y = top - 4; y <= top; y++) {
                        BlockPos p = new BlockPos(bx, y, bz);
                        if (level.getBlockState(p).is(b)) {
                            n++;
                            double d = p.distSqr(o);
                            if (d < bd) { bd = d; best = p; }
                        }
                    }
                }
                final String msg = b.getName().getString() + ": " + n + (best == null ? "" : " nearest " + best.toShortString()
                        + " avgT " + String.format("%.1f", Climate.getAverageTemperature(level, best)) + " gw " + (int) Climate.getAverageGroundwater(level, best));
                c.getSource().sendSuccess(() -> Component.literal(msg), false);
            }
            return 1;
        })));
    }
}
