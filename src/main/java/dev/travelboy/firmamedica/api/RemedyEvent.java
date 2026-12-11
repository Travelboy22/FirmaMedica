package dev.travelboy.firmamedica.api;

import dev.travelboy.firmamedica.remedy.Remedy;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

import java.util.List;

/**
 * Fired on the NeoForge game bus (server side) when a salve, poultice or oil is about to be applied.
 * Listeners (including KubeJS scripts through NativeEvents) may change the heal amount, add or remove
 * effect instances, or cancel it. A cancelled use still plays the animation but uses nothing up.
 *
 * KubeJS example (server_scripts):
 * <pre>
 * NativeEvents.onEvent('dev.travelboy.firmamedica.api.RemedyEvent', e => {
 *   if (e.entity.isPlayer()) e.heal = e.heal + 2
 * })
 * </pre>
 */
public class RemedyEvent extends LivingEvent implements ICancellableEvent {
    private final Remedy remedy;
    private final ItemStack stack;
    private final List<MobEffectInstance> effects;
    private float heal;

    public RemedyEvent(LivingEntity entity, Remedy remedy, ItemStack stack, List<MobEffectInstance> effects, float heal) {
        super(entity);
        this.remedy = remedy;
        this.stack = stack;
        this.effects = effects;
        this.heal = heal;
    }

    /** The remedy file being applied (its id says which, for example firmamedica:wound_salve). */
    public Remedy getRemedy() { return remedy; }

    /** The item used: the salve or poultice, or the unguentarium holding the oil. */
    public ItemStack getStack() { return stack; }

    /** Mutable list of the effects that will be given. */
    public List<MobEffectInstance> getEffects() { return effects; }

    public float getHeal() { return heal; }

    public void setHeal(float heal) { this.heal = Math.max(0, heal); }
}
