package dev.travelboy.firmamedica.remedy;

import dev.travelboy.firmamedica.api.RemedyEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;

/** Applies a remedy to an entity, through {@link RemedyEvent}. Server side only. */
public final class RemedyLogic {

    /** @return false if a listener cancelled it */
    public static boolean apply(LivingEntity target, Remedy remedy, ItemStack used) {
        List<MobEffectInstance> effects = new ArrayList<>();
        for (Remedy.EffectEntry e : remedy.effects()) effects.add(e.create());
        RemedyEvent event = NeoForge.EVENT_BUS.post(new RemedyEvent(target, remedy, used, effects, remedy.heal()));
        if (event.isCanceled()) return false;
        for (MobEffectInstance inst : event.getEffects()) target.addEffect(inst);
        if (event.getHeal() > 0) target.heal(event.getHeal());
        return true;
    }

    private RemedyLogic() {}
}
