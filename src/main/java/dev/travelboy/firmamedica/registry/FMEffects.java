package dev.travelboy.firmamedica.registry;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.effect.MendingEffect;
import dev.travelboy.firmamedica.effect.RemedyEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The four remedy effects. They are mob effects (so they show with a timer and icon), but there are
 * no potions, splash bottles or brewing recipes for them: they come only from remedies.
 * Each of Eased, Clear-headed and Cleansed cures the ailments in its tag and, while active, keeps them off
 * (see AilmentHandler). Mending heals slowly.
 */
public final class FMEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, FirmaMedica.MOD_ID);

    /** Ailments Eased cures: Weakness, Slowness, Mining Fatigue by default. */
    public static final TagKey<MobEffect> PAIN = tag("pain");
    /** Ailments Clear-headed cures: Nausea, Blindness, Darkness by default. */
    public static final TagKey<MobEffect> HEADACHE = tag("headache");
    /** Ailments Cleansed cures: Poison, Hunger by default. */
    public static final TagKey<MobEffect> TOXINS = tag("toxins");

    public static final DeferredHolder<MobEffect, RemedyEffect> EASED = EFFECTS.register("eased", () -> new RemedyEffect(0xC9A36B, PAIN));
    public static final DeferredHolder<MobEffect, RemedyEffect> CLEAR_HEADED = EFFECTS.register("clear_headed", () -> new RemedyEffect(0x9C8FD6, HEADACHE));
    public static final DeferredHolder<MobEffect, RemedyEffect> CLEANSED = EFFECTS.register("cleansed", () -> new RemedyEffect(0x7E9C4A, TOXINS));
    public static final DeferredHolder<MobEffect, MendingEffect> MENDING = EFFECTS.register("mending", MendingEffect::new);

    private static TagKey<MobEffect> tag(String name) {
        return TagKey.create(Registries.MOB_EFFECT, FirmaMedica.id(name));
    }

    private FMEffects() {}
}
