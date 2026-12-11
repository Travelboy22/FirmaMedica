package dev.travelboy.firmamedica;

import dev.travelboy.firmamedica.registry.FMBlocks;
import dev.travelboy.firmamedica.registry.FMComponents;
import dev.travelboy.firmamedica.registry.FMCreativeTab;
import dev.travelboy.firmamedica.registry.FMEffects;
import dev.travelboy.firmamedica.registry.FMFluids;
import dev.travelboy.firmamedica.registry.FMItems;
import dev.travelboy.firmamedica.registry.FMLootModifiers;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Firma Medica: Roman herbs and remedies for TerraFirmaCraft.
 *
 * Herbs (TFC's poppy, calendula, milfoil and willow, Firmalife's herbs, plus wild mint and lavender
 * added here) are dried on Firmalife's drying mat, ground in TFC's quern, boiled in TFC's pot and
 * steeped in TFC's barrel. The results are drinks (drunk from a TFC jug, see data/firmamedica/tfc/drinkable),
 * oils (anointed from an unguentarium) and salves and poultices (applied by hand). Their effects are
 * the four remedy effects in {@link FMEffects}; which ailments each one cures is set by mob effect tags.
 */
@Mod(FirmaMedica.MOD_ID)
public final class FirmaMedica {
    public static final String MOD_ID = "firmamedica";

    public FirmaMedica(IEventBus modBus, ModContainer container) {
        FMBlocks.BLOCKS.register(modBus);
        FMItems.ITEMS.register(modBus);
        FMFluids.FLUID_TYPES.register(modBus);
        FMFluids.FLUIDS.register(modBus);
        FMEffects.EFFECTS.register(modBus);
        FMComponents.COMPONENTS.register(modBus);
        FMCreativeTab.TABS.register(modBus);
        FMLootModifiers.SERIALIZERS.register(modBus);
        modBus.addListener(FMItems::registerCapabilities);
        container.registerConfig(ModConfig.Type.SERVER, FMConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
