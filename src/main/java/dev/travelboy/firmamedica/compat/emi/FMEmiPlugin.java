package dev.travelboy.firmamedica.compat.emi;

import java.util.List;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.compat.viewer.KnifeDisplays;
import dev.travelboy.firmamedica.event.BarkStripping;
import dev.travelboy.firmamedica.registry.FMItems;

/**
 * EMI support, loaded only by EMI (through {@link EmiEntrypoint}): a Knife Work category (willow bark, myrrh,
 * frankincense) with every knife as its workstation, and an info page for the wild herbs, which only grow in the world.
 */
@EmiEntrypoint
public class FMEmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory KNIFE_WORK = new EmiRecipeCategory(KnifeDisplays.CATEGORY, EmiStack.of(FMItems.WILLOW_BARK.get()));

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(KNIFE_WORK);
        registry.addWorkstation(KNIFE_WORK, EmiIngredient.of(BarkStripping.KNIVES));
        for (KnifeDisplays.Display d : KnifeDisplays.all()) registry.addRecipe(new KnifeWorkEmiRecipe(d));
        registry.addRecipe(new EmiInfoRecipe(KnifeDisplays.wildHerbs().stream().map(s -> (EmiIngredient) EmiStack.of(s)).toList(),
            KnifeDisplays.wildHerbInfo(), FirmaMedica.id("/info/wild_herbs")));
    }
}
