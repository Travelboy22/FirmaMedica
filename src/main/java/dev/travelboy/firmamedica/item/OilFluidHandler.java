package dev.travelboy.firmamedica.item;

import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.registry.FMComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The unguentarium's fluid capability. It holds one oil from #firmamedica:anointing_oils, so TFC's barrel
 * (its container slot) and right-clicking a barrel or pot fill and empty it like a small jug.
 */
public class OilFluidHandler extends FluidHandlerItemStack {
    public static final TagKey<Fluid> ANOINTING_OILS = TagKey.create(Registries.FLUID, FirmaMedica.id("anointing_oils"));

    public OilFluidHandler(ItemStack stack) {
        super(FMComponents.FLUID, stack, FMConfig.unguentariumCapacity());
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return fluid.is(ANOINTING_OILS);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.is(ANOINTING_OILS);
    }
}
