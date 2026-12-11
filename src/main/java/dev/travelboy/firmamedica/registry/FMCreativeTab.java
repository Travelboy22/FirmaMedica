package dev.travelboy.firmamedica.registry;

import dev.travelboy.firmamedica.FirmaMedica;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Firma Medica creative tab, including an unguentarium of each oil. */
public final class FMCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FirmaMedica.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.firmamedica"))
            .icon(() -> new ItemStack(FMItems.WOUND_SALVE.get()))
            .displayItems((params, out) -> {
                FMItems.ORDER.forEach(i -> out.accept(i.get()));
                for (FMFluids.Remedy oil : new FMFluids.Remedy[] {FMFluids.LAVENDER_OIL, FMFluids.MYRRH_OIL}) {
                    ItemStack full = new ItemStack(FMItems.UNGUENTARIUM.get());
                    full.set(FMComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(oil.source.get(), 100)));
                    out.accept(full);
                }
            }).build());

    private FMCreativeTab() {}
}
