package dev.travelboy.firmamedica.effect;

import dev.travelboy.firmamedica.FMConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Mending: a slow, steady heal from salves and myrrh. Gentler than Regeneration: by default one half heart
 * every 3 seconds at level I, twice as often at level II. Both numbers are in the server config.
 */
public class MendingEffect extends MobEffect {
    public MendingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xB5654A);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = Math.max(1, FMConfig.MENDING_INTERVAL.get() >> Math.min(amplifier, 5));
        return duration % interval == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(FMConfig.MENDING_HEAL.get().floatValue());
        }
        return true;
    }
}
