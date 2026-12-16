package dev.travelboy.firmamedica.compat.emi;

import java.util.List;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;

import dev.travelboy.firmamedica.compat.viewer.KnifeDisplays;

/** One kind of knife work in EMI: a knife, the logs it works on, the arrow, the drop (with its chance) and notes. */
public class KnifeWorkEmiRecipe extends BasicEmiRecipe {
    private final List<Component> notes;

    public KnifeWorkEmiRecipe(KnifeDisplays.Display d) {
        super(FMEmiPlugin.KNIFE_WORK, d.id(), 160, 24 + 10 * d.notes().size());
        this.catalysts = List.of(EmiIngredient.of(KnifeDisplays.knives().stream().map(EmiStack::of).toList()));
        this.inputs = List.of(EmiIngredient.of(d.sources().stream().map(EmiStack::of).toList()));
        this.outputs = List.of(EmiStack.of(d.output()).setChance(d.chance()));
        this.notes = d.notes();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(catalysts.get(0), 0, 0).catalyst(true);
        widgets.addSlot(inputs.get(0), 20, 0);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 44, 1);
        widgets.addSlot(outputs.get(0), 76, 0).recipeContext(this);
        for (int i = 0; i < notes.size(); i++) {
            widgets.addText(notes.get(i), 0, 22 + 10 * i, 0x404040, false);
        }
    }
}
