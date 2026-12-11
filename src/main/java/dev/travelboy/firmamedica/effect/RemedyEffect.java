package dev.travelboy.firmamedica.effect;

import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * A remedy effect that treats a group of ailments, given as a mob effect tag. The curing itself is done in
 * {@link AilmentHandler}, outside the effect tick, because removing effects while the entity iterates its
 * own effect list would throw.
 */
public class RemedyEffect extends MobEffect {
    private final TagKey<MobEffect> cures;

    public RemedyEffect(int color, TagKey<MobEffect> cures) {
        super(MobEffectCategory.BENEFICIAL, color);
        this.cures = cures;
    }

    public TagKey<MobEffect> cures() {
        return cures;
    }
}
