package dev.travelboy.firmamedica.registry;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.item.OilFluidHandler;
import dev.travelboy.firmamedica.item.RemedyItem;
import dev.travelboy.firmamedica.item.UnguentariumItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * All items. Herbs and powders are plain items; their TFC size, weight and decay are set in
 * data/firmamedica/tfc (item_size, food). Recipes are all JSON (quern, pot, barrel, drying mat, knapping, kiln).
 */
public final class FMItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FirmaMedica.MOD_ID);
    /** Creative tab order. */
    public static final List<DeferredItem<? extends Item>> ORDER = new ArrayList<>();

    public static final DeferredItem<BlockItem> WILD_MINT = add(ITEMS.registerSimpleBlockItem(FMBlocks.WILD_MINT));
    public static final DeferredItem<BlockItem> WILD_LAVENDER = add(ITEMS.registerSimpleBlockItem(FMBlocks.WILD_LAVENDER));

    public static final DeferredItem<Item> MINT = simple("mint");
    public static final DeferredItem<Item> LAVENDER = simple("lavender");
    public static final DeferredItem<Item> WILLOW_BARK = simple("willow_bark");
    public static final DeferredItem<Item> DRIED_MINT = simple("dried_mint");
    public static final DeferredItem<Item> DRIED_LAVENDER = simple("dried_lavender");
    public static final DeferredItem<Item> DRIED_POPPY = simple("dried_poppy");
    public static final DeferredItem<Item> MYRRH = simple("myrrh");
    public static final DeferredItem<Item> FRANKINCENSE = simple("frankincense");

    public static final DeferredItem<Item> WILLOW_BARK_POWDER = simple("willow_bark_powder");
    public static final DeferredItem<Item> POPPY_POWDER = simple("poppy_powder");
    public static final DeferredItem<Item> MINT_POWDER = simple("mint_powder");
    public static final DeferredItem<Item> LAVENDER_POWDER = simple("lavender_powder");
    public static final DeferredItem<Item> MYRRH_POWDER = simple("myrrh_powder");
    public static final DeferredItem<Item> FRANKINCENSE_POWDER = simple("frankincense_powder");

    public static final DeferredItem<RemedyItem> WOUND_SALVE = add(ITEMS.register("wound_salve",
            () -> new RemedyItem(new Item.Properties().durability(4), 32)));
    public static final DeferredItem<RemedyItem> HERB_POULTICE = add(ITEMS.register("herb_poultice",
            () -> new RemedyItem(new Item.Properties().stacksTo(16), 40)));

    public static final DeferredItem<Item> UNFIRED_UNGUENTARIUM = simple("unfired_unguentarium");
    public static final DeferredItem<UnguentariumItem> UNGUENTARIUM = add(ITEMS.register("unguentarium",
            () -> new UnguentariumItem(new Item.Properties().stacksTo(1))));

    private static DeferredItem<Item> simple(String name) {
        return add(ITEMS.registerSimpleItem(name));
    }

    private static <T extends Item> DeferredItem<T> add(DeferredItem<T> item) {
        ORDER.add(item);
        return item;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new OilFluidHandler(stack), UNGUENTARIUM.get());
    }

    private FMItems() {}
}
