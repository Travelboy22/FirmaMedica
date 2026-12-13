package dev.travelboy.firmamedica;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config (firmamedica-server.toml in the world's serverconfig folder).
 * Remedy strengths and durations themselves live in data files (data/<ns>/firmamedica/remedy and
 * data/<ns>/tfc/drinkable); these options tune how the effects behave.
 */
public final class FMConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue EASED_DAMAGE_REDUCTION;
    public static final ModConfigSpec.DoubleValue EASED_MAX_REDUCTION;
    public static final ModConfigSpec.IntValue MENDING_INTERVAL;
    public static final ModConfigSpec.DoubleValue MENDING_HEAL;
    public static final ModConfigSpec.BooleanValue BLOCK_AILMENTS;
    public static final ModConfigSpec.IntValue UNGUENTARIUM_CAPACITY;
    public static final ModConfigSpec.IntValue BARK_PER_LOG;
    public static final ModConfigSpec.BooleanValue BARK_STRIPPING;
    public static final ModConfigSpec.BooleanValue RESIN_TAPPING;
    public static final ModConfigSpec.DoubleValue RESIN_CHANCE;
    public static final ModConfigSpec.DoubleValue RESIN_MIN_TEMPERATURE;
    public static final ModConfigSpec.DoubleValue RESIN_LOOT_MULTIPLIER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("effects");
        EASED_DAMAGE_REDUCTION = b.comment("Eased (pain relief): fraction of incoming damage removed per effect level. Default 0.1, range 0 to 1.")
                .defineInRange("easedDamageReductionPerLevel", 0.1, 0.0, 1.0);
        EASED_MAX_REDUCTION = b.comment("Eased: the most damage it can remove, as a fraction. Default 0.5, range 0 to 1.")
                .defineInRange("easedMaxReduction", 0.5, 0.0, 1.0);
        MENDING_INTERVAL = b.comment("Mending: ticks between heals at level I; each level above halves it. Default 60, range 5 to 1200.")
                .defineInRange("mendingIntervalTicks", 60, 5, 1200);
        MENDING_HEAL = b.comment("Mending: health restored per heal (2 = one heart). Default 1.0, range 0 to 20.")
                .defineInRange("mendingHealAmount", 1.0, 0.0, 20.0);
        BLOCK_AILMENTS = b.comment("While a remedy effect is active, the ailments it cures (see the firmamedica mob effect tags) cannot be applied at all. Default true.")
                .define("remediesBlockAilments", true);
        b.pop();
        b.push("items");
        UNGUENTARIUM_CAPACITY = b.comment("Oil an unguentarium holds, in mB. Each use takes the amount set in the oil's remedy file. Default 100, range 25 to 1000.")
                .defineInRange("unguentariumCapacity", 100, 25, 1000);
        BARK_STRIPPING = b.comment("Right-clicking a willow log with a knife strips it and drops willow bark. Default true.")
                .define("knifeBarkStripping", true);
        BARK_PER_LOG = b.comment("Willow bark dropped per stripped log. Default 2, range 1 to 16.")
                .defineInRange("barkPerLog", 2, 1, 16);
        RESIN_TAPPING = b.comment("Right-clicking an acacia log (myrrh) or kapok log (frankincense) with a knife strips it",
                        "and may drop a lump of resin. Default true.")
                .define("knifeResinTapping", true);
        RESIN_CHANCE = b.comment("Chance that a tapped log drops a resin. Default 0.35, range 0 to 1.")
                .defineInRange("resinChance", 0.35, 0.0, 1.0);
        RESIN_MIN_TEMPERATURE = b.comment("Lowest average yearly temperature (C) where a tree gives resin. Colder trees give none. Default 15.")
                .defineInRange("resinMinTemperature", 15.0, -50.0, 50.0);
        b.pop();
        b.push("loot");
        RESIN_LOOT_MULTIPLIER = b.comment("Multiplies the chance of finding myrrh and frankincense in chests (the base chances are in data/firmamedica/loot_modifiers). 0 turns it off. Default 1.0, range 0 to 10.")
                .defineInRange("resinLootMultiplier", 1.0, 0.0, 10.0);
        b.pop();
        SPEC = b.build();
    }

    /** Unguentarium capacity, safe to call before the server config has loaded (for example on the title screen). */
    public static int unguentariumCapacity() {
        try {
            return UNGUENTARIUM_CAPACITY.get();
        } catch (IllegalStateException notLoaded) {
            return UNGUENTARIUM_CAPACITY.getDefault();
        }
    }

    private FMConfig() {}
}
