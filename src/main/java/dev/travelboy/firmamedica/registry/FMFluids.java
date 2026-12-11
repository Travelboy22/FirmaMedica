package dev.travelboy.firmamedica.registry;

import dev.travelboy.firmamedica.FirmaMedica;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * The six remedy liquids. They live only in containers (TFC pot, barrel, jug, and the unguentarium):
 * there are no buckets or placeable blocks. Drinks are drinkable through TFC's drinkable data
 * (data/firmamedica/tfc/drinkable); oils are applied from an unguentarium (data/firmamedica/firmamedica/remedy).
 * They render with the vanilla water texture tinted to {@link Remedy#color}.
 */
public final class FMFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, FirmaMedica.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(net.minecraft.core.registries.Registries.FLUID, FirmaMedica.MOD_ID);

    public static final List<Remedy> ALL = new ArrayList<>();

    public static final Remedy WILLOW_DECOCTION = make("willow_decoction", 0xFF9A6A3A);
    public static final Remedy POPPY_DRAUGHT = make("poppy_draught", 0xFF7A2638);
    public static final Remedy HERBAL_TISANE = make("herbal_tisane", 0xFF9DB36A);
    public static final Remedy THERIAC = make("theriac", 0xFF4A2A1E);
    public static final Remedy LAVENDER_OIL = make("lavender_oil", 0xFFB8A2D8);
    public static final Remedy MYRRH_OIL = make("myrrh_oil", 0xFFC98A3A);

    /** One remedy liquid: its fluid type, still fluid and (required by the API, never placed) flowing fluid. */
    public static final class Remedy {
        public final String name;
        public final int color;
        public DeferredHolder<FluidType, FluidType> type;
        public DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
        public DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;

        Remedy(String name, int color) {
            this.name = name;
            this.color = color;
        }
    }

    private static Remedy make(String name, int color) {
        Remedy r = new Remedy(name, color);
        r.type = FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                .descriptionId("fluid_type." + FirmaMedica.MOD_ID + "." + name).density(1100).viscosity(1500)));
        BaseFlowingFluid.Properties[] props = new BaseFlowingFluid.Properties[1];
        r.source = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(props[0]));
        r.flowing = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(props[0]));
        props[0] = new BaseFlowingFluid.Properties(r.type, r.source, r.flowing);
        ALL.add(r);
        return r;
    }

    private FMFluids() {}
}
