package dev.travelboy.firmamedica.compat.viewer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.event.BarkStripping;
import dev.travelboy.firmamedica.registry.FMItems;

/**
 * What the recipe viewers (EMI, JEI) show for knife work, without referring to either viewer. Knife work is an
 * in-world action ({@link BarkStripping}), not a recipe, so the displays are built from the source block tags:
 * willow gives bark, acacia gives myrrh and kapok gives frankincense, each with the config's numbers.
 * Blocks without an item (Dynamic Trees branches) are left out of the slots; the text names the trees.
 */
public final class KnifeDisplays {
    private KnifeDisplays() {}

    public static final ResourceLocation CATEGORY = FirmaMedica.id("knife_work");
    public static final Component TITLE = Component.translatable("emi.category.firmamedica.knife_work");

    /**
     * @param id      a unique id for this display
     * @param sources the logs and wood that can be worked, as items
     * @param output  what drops
     * @param chance  chance of the drop, 1 for always
     * @param notes   the lines shown under the slots
     */
    public record Display(ResourceLocation id, List<ItemStack> sources, ItemStack output, float chance, List<Component> notes) {}

    public static List<Display> all() {
        List<Display> out = new ArrayList<>();
        out.add(new Display(FirmaMedica.id("/knife_work/willow_bark"), items(BarkStripping.SOURCES),
            new ItemStack(FMItems.WILLOW_BARK.get(), get(FMConfig.BARK_PER_LOG::get, 2)), 1f,
            List.of(Component.translatable("firmamedica.viewer.knife.strips"))));
        float chance = get(FMConfig.RESIN_CHANCE::get, 0.35).floatValue();
        Component odds = Component.translatable("firmamedica.viewer.knife.chance", Math.round(chance * 100));
        Component warm = Component.translatable("firmamedica.viewer.knife.warm", Math.round(get(FMConfig.RESIN_MIN_TEMPERATURE::get, 15.0)));
        out.add(new Display(FirmaMedica.id("/knife_work/myrrh"), items(BarkStripping.MYRRH_SOURCES),
            new ItemStack(FMItems.MYRRH.get()), chance, List.of(Component.translatable("firmamedica.viewer.knife.strips"), odds, warm)));
        out.add(new Display(FirmaMedica.id("/knife_work/frankincense"), items(BarkStripping.FRANKINCENSE_SOURCES),
            new ItemStack(FMItems.FRANKINCENSE.get()), chance, List.of(Component.translatable("firmamedica.viewer.knife.strips"), odds, warm)));
        return out;
    }

    /** Every knife, the tool for knife work. */
    public static List<ItemStack> knives() {
        List<ItemStack> out = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(BarkStripping.KNIVES).forEach(h -> out.add(new ItemStack(h.value())));
        return out;
    }

    /** Wild mint and lavender, the herbs that only come from worldgen, and their info text. */
    public static List<ItemStack> wildHerbs() {
        return List.of(new ItemStack(FMItems.WILD_MINT.get()), new ItemStack(FMItems.WILD_LAVENDER.get()));
    }

    public static List<Component> wildHerbInfo() {
        return List.of(Component.translatable("firmamedica.viewer.wild.1"), Component.translatable("firmamedica.viewer.wild.2"),
            Component.translatable("firmamedica.viewer.wild.3"));
    }

    private static List<ItemStack> items(TagKey<Block> tag) {
        Set<Item> seen = new LinkedHashSet<>();
        for (Holder<Block> h : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
            Item item = h.value().asItem();
            if (item != Items.AIR) seen.add(item);
        }
        return seen.stream().map(ItemStack::new).toList();
    }

    /** Server config values reach the client when it joins; before that (or in a menu) the defaults stand in. */
    private static <T> T get(Supplier<T> value, T fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }
}
