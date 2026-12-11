package dev.travelboy.firmamedica.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.travelboy.firmamedica.FMConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.List;

/**
 * Global loot modifier that sometimes adds a rare resin (myrrh, frankincense) to chest loot.
 * Files: data/firmamedica/loot_modifiers/*.json, listed in data/neoforge/loot_modifiers/global_loot_modifiers.json.
 * "tables" holds loot table id prefixes ("minecraft:chests/" matches every vanilla chest, which TFC ruins use too).
 * The chance is multiplied by the server config resinLootMultiplier.
 */
public class AddResinModifier extends LootModifier {
    public static final MapCodec<AddResinModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(inst.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item),
            Codec.FLOAT.fieldOf("chance").forGetter(m -> m.chance),
            Codec.INT.optionalFieldOf("min", 1).forGetter(m -> m.min),
            Codec.INT.optionalFieldOf("max", 2).forGetter(m -> m.max),
            Codec.STRING.listOf().fieldOf("tables").forGetter(m -> m.tables)
    )).apply(inst, AddResinModifier::new));

    private final Item item;
    private final float chance;
    private final int min, max;
    private final List<String> tables;

    public AddResinModifier(LootItemCondition[] conditions, Item item, float chance, int min, int max, List<String> tables) {
        super(conditions);
        this.item = item;
        this.chance = chance;
        this.min = min;
        this.max = Math.max(min, max);
        this.tables = tables;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        String table = ctx.getQueriedLootTableId().toString();
        if (tables.stream().noneMatch(table::startsWith)) return loot;
        if (ctx.getRandom().nextFloat() < chance * FMConfig.RESIN_LOOT_MULTIPLIER.get()) {
            loot.add(new ItemStack(item, min + ctx.getRandom().nextInt(max - min + 1)));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
