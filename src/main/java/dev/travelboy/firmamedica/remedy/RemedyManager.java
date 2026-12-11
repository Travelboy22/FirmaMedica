package dev.travelboy.firmamedica.remedy;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import dev.travelboy.firmamedica.FirmaMedica;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Loads remedy files (data/<namespace>/firmamedica/remedy/*.json) on the server. Format:
 * <pre>
 * {
 *   "item": "firmamedica:wound_salve",        // or "#some:item_tag"; use this OR "fluid"
 *   "fluid": "firmamedica:lavender_oil",       // or "#some:fluid_tag"
 *   "fluid_amount": 25,                        // mB per use, oils only (default 25)
 *   "heal": 2.0,                               // instant health, optional
 *   "effects": [ { "effect": "firmamedica:mending", "duration": 1200, "amplifier": 0 } ]
 * }
 * </pre>
 * The first file that matches wins; files load in id order. A datapack can replace a file by using the
 * same id, or add new ones (for example a remedy for another mod's item).
 */
@EventBusSubscriber(modid = FirmaMedica.MOD_ID)
public final class RemedyManager extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static List<Remedy> remedies = List.of();

    private RemedyManager() {
        super(new Gson(), "firmamedica/remedy");
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new RemedyManager());
    }

    @Nullable
    public static Remedy forItem(ItemStack stack) {
        for (Remedy r : remedies) if (r.itemMatch() != null && r.itemMatch().test(stack)) return r;
        return null;
    }

    @Nullable
    public static Remedy forFluid(FluidStack fluid) {
        if (fluid.isEmpty()) return null;
        for (Remedy r : remedies) if (r.fluidMatch() != null && r.fluidMatch().test(fluid)) return r;
        return null;
    }

    public static List<Remedy> all() {
        return remedies;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        List<Remedy> out = new ArrayList<>();
        files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> {
            try {
                out.add(parse(e.getKey(), e.getValue().getAsJsonObject()));
            } catch (Exception ex) {
                LOGGER.error("Firma Medica: skipping remedy {}: {}", e.getKey(), ex.getMessage());
            }
        });
        remedies = List.copyOf(out);
        LOGGER.info("Firma Medica: loaded {} remedies", remedies.size());
    }

    static Remedy parse(ResourceLocation id, JsonObject json) {
        Predicate<ItemStack> item = null;
        Predicate<FluidStack> fluid = null;
        if (json.has("item")) {
            String s = GsonHelper.getAsString(json, "item");
            if (s.startsWith("#")) {
                TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(s.substring(1)));
                item = st -> st.is(tag);
            } else {
                Item it = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(s)).orElseThrow(() -> new IllegalArgumentException("unknown item " + s));
                item = st -> st.is(it);
            }
        } else if (json.has("fluid")) {
            String s = GsonHelper.getAsString(json, "fluid");
            if (s.startsWith("#")) {
                TagKey<Fluid> tag = TagKey.create(Registries.FLUID, ResourceLocation.parse(s.substring(1)));
                fluid = fs -> fs.is(tag);
            } else {
                Fluid fl = BuiltInRegistries.FLUID.getOptional(ResourceLocation.parse(s)).orElseThrow(() -> new IllegalArgumentException("unknown fluid " + s));
                fluid = fs -> fs.is(fl);
            }
        } else {
            throw new IllegalArgumentException("needs \"item\" or \"fluid\"");
        }
        int amount = GsonHelper.getAsInt(json, "fluid_amount", 25);
        float heal = GsonHelper.getAsFloat(json, "heal", 0f);
        List<Remedy.EffectEntry> effects = new ArrayList<>();
        JsonArray arr = GsonHelper.getAsJsonArray(json, "effects", new JsonArray());
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            ResourceLocation effId = ResourceLocation.parse(GsonHelper.getAsString(o, "effect"));
            Optional<Holder.Reference<MobEffect>> holder = BuiltInRegistries.MOB_EFFECT.getHolder(effId);
            if (holder.isEmpty()) throw new IllegalArgumentException("unknown effect " + effId);
            effects.add(new Remedy.EffectEntry(holder.get(), GsonHelper.getAsInt(o, "duration", 600), GsonHelper.getAsInt(o, "amplifier", 0)));
        }
        return new Remedy(id, item, fluid, Math.max(1, amount), heal, List.copyOf(effects));
    }
}
