package dev.travelboy.firmamedica.effect;

import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.registry.FMEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * What the remedy effects actually do, apart from Mending's heal:
 * <ul>
 *   <li>Eased, Clear-headed and Cleansed remove the ailments in their tag (checked every 10 ticks, so a
 *   remedy taken from a TFC jug, a command or another mod also cures).</li>
 *   <li>While one of them is active, its ailments are refused when something tries to apply them
 *   (config remediesBlockAilments).</li>
 *   <li>Eased also dulls incoming damage by a configurable fraction per level.</li>
 * </ul>
 */
@EventBusSubscriber(modid = FirmaMedica.MOD_ID)
public final class AilmentHandler {

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide() || living.tickCount % 10 != 0) return;
        if (living.getActiveEffectsMap().isEmpty()) return;
        List<Holder<MobEffect>> toRemove = null;
        for (MobEffectInstance inst : living.getActiveEffects()) {
            if (inst.getEffect().value() instanceof RemedyEffect remedy) {
                for (MobEffectInstance other : living.getActiveEffects()) {
                    if (other.getEffect().is(remedy.cures())) {
                        if (toRemove == null) toRemove = new ArrayList<>();
                        toRemove.add(other.getEffect());
                    }
                }
            }
        }
        if (toRemove != null) toRemove.forEach(living::removeEffect);
    }

    @SubscribeEvent
    public static void onApplicable(MobEffectEvent.Applicable event) {
        if (!FMConfig.BLOCK_AILMENTS.get()) return;
        Holder<MobEffect> incoming = event.getEffectInstance().getEffect();
        LivingEntity living = event.getEntity();
        for (MobEffectInstance inst : living.getActiveEffects()) {
            if (inst.getEffect().value() instanceof RemedyEffect remedy && incoming.is(remedy.cures())) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        MobEffectInstance eased = event.getEntity().getEffect(FMEffects.EASED);
        if (eased == null) return;
        double cut = Math.min(FMConfig.EASED_MAX_REDUCTION.get(), FMConfig.EASED_DAMAGE_REDUCTION.get() * (eased.getAmplifier() + 1));
        event.setAmount((float) (event.getAmount() * (1.0 - cut)));
    }

    private AilmentHandler() {}
}
