package dev.travelboy.firmamedica.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;

import dev.travelboy.firmamedica.compat.viewer.KnifeDisplays;
import dev.travelboy.firmamedica.registry.FMItems;

/** The Knife Work category in JEI, laid out as in EMI. */
public class KnifeWorkJeiCategory extends AbstractRecipeCategory<KnifeDisplays.Display> {
    public KnifeWorkJeiCategory(IGuiHelper gui) {
        super(FMJeiPlugin.KNIFE_WORK, KnifeDisplays.TITLE, gui.createDrawableItemLike(FMItems.WILLOW_BARK.get()), 160, 54);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, KnifeDisplays.Display d, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CATALYST, 1, 1).setStandardSlotBackground().addItemStacks(KnifeDisplays.knives());
        builder.addInputSlot(21, 1).setStandardSlotBackground().addItemStacks(d.sources());
        builder.addOutputSlot(77, 1).setOutputSlotBackground().addItemStack(d.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, KnifeDisplays.Display d, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(45, 1);
        for (int i = 0; i < d.notes().size(); i++) {
            builder.addText(d.notes().get(i), 160, 10).setPosition(0, 22 + 10 * i).setColor(0xFF404040);
        }
    }
}
