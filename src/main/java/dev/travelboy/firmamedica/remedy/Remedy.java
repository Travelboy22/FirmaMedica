package dev.travelboy.firmamedica.remedy;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;
import java.util.function.Predicate;

/**
 * One remedy file from data/<namespace>/firmamedica/remedy/*.json: what applying an item (salve, poultice)
 * or one dose of an oil from an unguentarium does.
 *
 * @param id          the file's id
 * @param itemMatch   matches the item it applies to (null if it is an oil remedy)
 * @param fluidMatch  matches the fluid it applies to (null if it is an item remedy)
 * @param fluidAmount mB of oil one use takes from the unguentarium
 * @param heal        health restored at once (2 = one heart)
 * @param effects     effects given, each a fresh instance per use
 */
public record Remedy(ResourceLocation id, Predicate<net.minecraft.world.item.ItemStack> itemMatch,
                     Predicate<net.neoforged.neoforge.fluids.FluidStack> fluidMatch, int fluidAmount,
                     float heal, List<EffectEntry> effects) {

    public record EffectEntry(Holder<MobEffect> effect, int duration, int amplifier) {
        /** No swirl particles (remedies are not potions); the icon and timer still show. */
        public MobEffectInstance create() {
            return new MobEffectInstance(effect, duration, amplifier, false, false, true);
        }
    }
}
