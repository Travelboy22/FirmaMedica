package dev.travelboy.firmamedica.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.compat.viewer.KnifeDisplays;

/**
 * JEI support, loaded only by JEI (through {@link JeiPlugin}): the same Knife Work category as in EMI, every knife as
 * its catalyst, and the wild herbs' info page. When EMI is also installed it shows our own EMI plugin, so this one
 * registers nothing (EMI would otherwise import it a second time through JEMI).
 */
@JeiPlugin
public class FMJeiPlugin implements IModPlugin {
    public static final RecipeType<KnifeDisplays.Display> KNIFE_WORK = RecipeType.create(FirmaMedica.MOD_ID, "knife_work", KnifeDisplays.Display.class);

    private static boolean active() {
        return !ModList.get().isLoaded("emi");
    }

    @Override
    public ResourceLocation getPluginUid() {
        return FirmaMedica.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (!active()) return;
        registration.addRecipeCategories(new KnifeWorkJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (!active()) return;
        registration.addRecipes(KNIFE_WORK, KnifeDisplays.all());
        registration.addIngredientInfo(KnifeDisplays.wildHerbs(), VanillaTypes.ITEM_STACK, KnifeDisplays.wildHerbInfo().toArray(Component[]::new));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (!active()) return;
        for (ItemStack knife : KnifeDisplays.knives()) registration.addRecipeCatalyst(knife, KNIFE_WORK);
    }
}
