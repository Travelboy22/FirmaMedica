package dev.travelboy.firmamedica.registry;

import com.mojang.serialization.MapCodec;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.loot.AddResinModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Loot modifier types. */
public final class FMLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, FirmaMedica.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddResinModifier>> ADD_RESIN =
            SERIALIZERS.register("add_resin", () -> AddResinModifier.CODEC);

    private FMLootModifiers() {}
}
