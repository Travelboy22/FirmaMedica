package dev.travelboy.firmamedica.client;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.item.UnguentariumItem;
import dev.travelboy.firmamedica.registry.FMFluids;
import dev.travelboy.firmamedica.registry.FMItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Client setup: remedy liquids draw as tinted water (in TFC's pot, barrel and jug views), and a filled
 * unguentarium shows its oil's colour on the item.
 */
@EventBusSubscriber(modid = FirmaMedica.MOD_ID, value = Dist.CLIENT)
public final class FMClient {
    private static final ResourceLocation STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation FLOW = ResourceLocation.withDefaultNamespace("block/water_flow");

    @SubscribeEvent
    public static void clientExtensions(RegisterClientExtensionsEvent event) {
        for (FMFluids.Remedy r : FMFluids.ALL) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return STILL; }
                @Override public ResourceLocation getFlowingTexture() { return FLOW; }
                @Override public int getTintColor() { return r.color; }
            }, r.type.get());
        }
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> {
            if (layer != 1) return -1;
            FluidStack fluid = UnguentariumItem.getFluid(stack);
            if (fluid.isEmpty()) return -1;
            return IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid) | 0xFF000000;
        }, FMItems.UNGUENTARIUM.get());
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(FMItems.UNGUENTARIUM.get(), FirmaMedica.id("filled"),
                (stack, level, entity, seed) -> UnguentariumItem.getFluid(stack).isEmpty() ? 0f : 1f));
    }

    private FMClient() {}
}
