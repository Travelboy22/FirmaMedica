package dev.travelboy.firmamedica.gametest;

import dev.travelboy.firmamedica.FirmaMedica;
import dev.travelboy.firmamedica.block.HerbPlantBlock;
import dev.travelboy.firmamedica.item.OilFluidHandler;
import dev.travelboy.firmamedica.item.UnguentariumItem;
import dev.travelboy.firmamedica.registry.FMBlocks;
import dev.travelboy.firmamedica.registry.FMEffects;
import dev.travelboy.firmamedica.registry.FMFluids;
import dev.travelboy.firmamedica.FMConfig;
import dev.travelboy.firmamedica.registry.FMItems;
import dev.travelboy.firmamedica.remedy.Remedy;
import dev.travelboy.firmamedica.remedy.RemedyLogic;
import dev.travelboy.firmamedica.remedy.RemedyManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Dev-only tests (not in the mod jar), run with {@code gradlew runGameTestServer}. Each checks one behaviour
 * against the real code and the mod's real data files, inside an empty 32 x 16 x 32 template.
 */
@GameTestHolder(FirmaMedica.MOD_ID)
@PrefixGameTestTemplate(false)
public class MedicaGameTests {
    private static final String T = "floor";

    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) h.fail(what);
    }

    private static Pig pig(GameTestHelper h, int x) {
        h.setBlock(x, 1, 1, Blocks.STONE);
        Pig p = h.spawn(EntityType.PIG, x, 2, 1);
        p.setNoAi(true);
        return p;
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    @GameTest(template = T)
    public static void remedyFilesLoad(GameTestHelper h) {
        check(h, RemedyManager.all().size() >= 4, "expected 4 remedies, got " + RemedyManager.all().size());
        check(h, RemedyManager.forItem(new ItemStack(FMItems.WOUND_SALVE.get())) != null, "no salve remedy");
        check(h, RemedyManager.forItem(new ItemStack(FMItems.HERB_POULTICE.get())) != null, "no poultice remedy");
        check(h, RemedyManager.forFluid(new FluidStack(FMFluids.LAVENDER_OIL.source.get(), 25)) != null, "no lavender oil remedy");
        check(h, RemedyManager.forFluid(new FluidStack(FMFluids.MYRRH_OIL.source.get(), 25)) != null, "no myrrh oil remedy");
        check(h, RemedyManager.forFluid(new FluidStack(Fluids.WATER, 25)) == null, "water should not be a remedy");
        h.succeed();
    }

    @GameTest(template = T)
    public static void allRecipesLoad(GameTestHelper h) {
        List<String> ids = List.of("quern/willow_bark_powder", "quern/poppy_powder", "quern/mint_powder", "quern/lavender_powder",
                "quern/myrrh_powder", "quern/frankincense_powder", "drying/dried_mint", "drying/dried_lavender", "drying/dried_poppy",
                "pot/willow_decoction", "pot/poppy_draught", "pot/herbal_tisane", "pot/theriac", "pot/wound_salve",
                "barrel/lavender_oil", "barrel/myrrh_oil", "crafting/herb_poultice", "knapping/unfired_unguentarium", "heating/unguentarium");
        var rm = h.getLevel().getRecipeManager();
        for (String id : ids) {
            check(h, rm.byKey(FirmaMedica.id(id)).isPresent(), "recipe missing or failed to parse: " + id);
        }
        h.succeed();
    }

    @GameTest(template = T)
    public static void worldgenRegistered(GameTestHelper h) {
        var reg = h.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        TagKey<PlacedFeature> land = TagKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("tfc", "feature/land_plants"));
        for (String f : List.of("wild_mint_patch", "wild_lavender_patch")) {
            var holder = reg.getHolder(FirmaMedica.id(f));
            check(h, holder.isPresent(), "placed feature missing: " + f);
            check(h, holder.get().is(land), f + " not in #tfc:feature/land_plants");
        }
        h.succeed();
    }

    @GameTest(template = T)
    public static void herbsGrowOnSoilOnly(GameTestHelper h) {
        h.setBlock(2, 1, 2, block("tfc:grass/mollisol"));
        h.setBlock(4, 1, 2, Blocks.STONE);
        BlockState mint = FMBlocks.WILD_MINT.get().defaultBlockState();
        check(h, mint.canSurvive(h.getLevel(), h.absolutePos(new BlockPos(2, 2, 2))), "mint should grow on TFC grass");
        check(h, !mint.canSurvive(h.getLevel(), h.absolutePos(new BlockPos(4, 2, 2))), "mint should not grow on stone");
        check(h, FMBlocks.WILD_LAVENDER.get() instanceof HerbPlantBlock, "lavender block type");
        h.succeed();
    }

    @GameTest(template = T)
    public static void salveHealsAndMends(GameTestHelper h) {
        Pig p = pig(h, 2);
        p.setHealth(3f);
        ItemStack salve = new ItemStack(FMItems.WOUND_SALVE.get());
        Remedy r = RemedyManager.forItem(salve);
        check(h, RemedyLogic.apply(p, r, salve), "apply failed");
        check(h, Math.abs(p.getHealth() - 5f) < 0.01f, "salve should heal 2 at once, health " + p.getHealth());
        check(h, p.hasEffect(FMEffects.MENDING), "salve should give Mending");
        h.succeed();
    }

    @GameTest(template = T, timeoutTicks = 200)
    public static void mendingHealsOverTime(GameTestHelper h) {
        Pig p = pig(h, 2);
        p.setHealth(2f);
        p.addEffect(new MobEffectInstance(FMEffects.MENDING, 600, 0));
        h.runAfterDelay(130, () -> {
            check(h, p.getHealth() >= 3.9f, "Mending I should heal about 1 per 60 ticks, health " + p.getHealth());
            h.succeed();
        });
    }

    @GameTest(template = T, timeoutTicks = 100)
    public static void easedCuresAndBlocksPain(GameTestHelper h) {
        Pig p = pig(h, 2);
        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1200));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1200));
        p.addEffect(new MobEffectInstance(MobEffects.POISON, 1200));
        p.addEffect(new MobEffectInstance(FMEffects.EASED, 1200));
        h.runAfterDelay(25, () -> {
            check(h, !p.hasEffect(MobEffects.WEAKNESS), "Weakness should be cured");
            check(h, !p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Slowness should be cured");
            check(h, p.hasEffect(MobEffects.POISON), "Eased must not cure Poison");
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200));
            check(h, !p.hasEffect(MobEffects.DIG_SLOWDOWN), "Mining Fatigue should be refused while Eased");
            h.succeed();
        });
    }

    @GameTest(template = T, timeoutTicks = 100)
    public static void clearHeadedAndCleansed(GameTestHelper h) {
        Pig a = pig(h, 2);
        Pig b = pig(h, 5);
        a.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 1200));
        a.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 1200));
        a.addEffect(new MobEffectInstance(FMEffects.CLEAR_HEADED, 1200));
        b.addEffect(new MobEffectInstance(MobEffects.POISON, 1200));
        b.addEffect(new MobEffectInstance(MobEffects.HUNGER, 1200));
        b.addEffect(new MobEffectInstance(FMEffects.CLEANSED, 1200));
        h.runAfterDelay(25, () -> {
            check(h, !a.hasEffect(MobEffects.CONFUSION) && !a.hasEffect(MobEffects.BLINDNESS), "Clear-headed should cure Nausea and Blindness");
            check(h, !b.hasEffect(MobEffects.POISON) && !b.hasEffect(MobEffects.HUNGER), "Cleansed should cure Poison and Hunger");
            b.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
            check(h, !b.hasEffect(MobEffects.POISON), "Poison should be refused while Cleansed");
            h.succeed();
        });
    }

    @GameTest(template = T)
    public static void easedDullsDamage(GameTestHelper h) {
        Pig plain = pig(h, 2);
        Pig eased = pig(h, 5);
        eased.addEffect(new MobEffectInstance(FMEffects.EASED, 1200, 1));
        plain.hurt(h.getLevel().damageSources().generic(), 5f);
        eased.hurt(h.getLevel().damageSources().generic(), 5f);
        float lostPlain = plain.getMaxHealth() - plain.getHealth();
        float lostEased = eased.getMaxHealth() - eased.getHealth();
        check(h, Math.abs(lostPlain - 5f) < 0.01f, "plain pig lost " + lostPlain);
        check(h, Math.abs(lostEased - 4f) < 0.01f, "Eased II should cut 20%, lost " + lostEased);
        h.succeed();
    }

    @GameTest(template = T)
    public static void unguentariumHoldsOnlyOils(GameTestHelper h) {
        ItemStack flask = new ItemStack(FMItems.UNGUENTARIUM.get());
        IFluidHandler cap = flask.getCapability(Capabilities.FluidHandler.ITEM);
        check(h, cap != null, "no fluid capability");
        check(h, cap.fill(new FluidStack(Fluids.WATER, 100), IFluidHandler.FluidAction.EXECUTE) == 0, "water must not go in");
        check(h, cap.fill(new FluidStack(FMFluids.WILLOW_DECOCTION.source.get(), 100), IFluidHandler.FluidAction.EXECUTE) == 0, "drinks must not go in");
        int filled = cap.fill(new FluidStack(FMFluids.LAVENDER_OIL.source.get(), 250), IFluidHandler.FluidAction.EXECUTE);
        check(h, filled == 100, "should take 100 mB, took " + filled);
        check(h, UnguentariumItem.getFluid(flask).getAmount() == 100, "stored amount");
        h.succeed();
    }

    @GameTest(template = T)
    public static void anointingUsesOneDose(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack flask = new ItemStack(FMItems.UNGUENTARIUM.get());
        new OilFluidHandler(flask).fill(new FluidStack(FMFluids.LAVENDER_OIL.source.get(), 100), IFluidHandler.FluidAction.EXECUTE);
        player.setItemInHand(InteractionHand.MAIN_HAND, flask);
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 1200));
        flask.finishUsingItem(h.getLevel(), player);
        check(h, UnguentariumItem.getFluid(flask).getAmount() == 75, "one dose is 25 mB, left " + UnguentariumItem.getFluid(flask).getAmount());
        check(h, player.hasEffect(FMEffects.CLEAR_HEADED), "lavender oil should give Clear-headed");
        h.succeed();
    }

    @GameTest(template = T, timeoutTicks = 60)
    public static void knifeStripsWillowBark(GameTestHelper h) {
        BlockPos rel = new BlockPos(3, 2, 3);
        h.setBlock(3, 1, 3, Blocks.STONE);
        h.setBlock(rel, block("tfc:wood/log/willow"));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack knife = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tfc:metal/knife/copper")));
        player.setItemInHand(InteractionHand.MAIN_HAND, knife);
        BlockPos abs = h.absolutePos(rel);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.NORTH, abs, false);
        // the same event a real right-click fires (a mock server player can't be used: TFC sends it packets)
        var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, abs, hit));
        check(h, event.isCanceled(), "knife on willow should be handled");
        h.runAfterDelay(2, () -> {
            check(h, h.getBlockState(rel).is(block("tfc:wood/stripped_log/willow")), "log should be stripped, is " + h.getBlockState(rel));
            List<ItemEntity> drops = h.getEntities(EntityType.ITEM);
            int bark = drops.stream().filter(e -> e.getItem().is(FMItems.WILLOW_BARK.get())).mapToInt(e -> e.getItem().getCount()).sum();
            check(h, bark == 2, "expected 2 willow bark, got " + bark);
            check(h, knife.getDamageValue() == 1, "knife should take 1 damage");
            h.succeed();
        });
    }

    private static void tapWithKnife(GameTestHelper h, BlockPos rel, String log, ItemStack knife) {
        h.setBlock(rel.below(), Blocks.STONE);
        h.setBlock(rel, block(log));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, knife);
        BlockPos abs = h.absolutePos(rel);
        var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, abs,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.NORTH, abs, false)));
        check(h, event.isCanceled(), "knife on " + log + " should be handled");
        }

    @GameTest(template = T, timeoutTicks = 60)
    public static void knifeTapsResinOnlyWhereWarm(GameTestHelper h) {
        double chance = FMConfig.RESIN_CHANCE.get(), minT = FMConfig.RESIN_MIN_TEMPERATURE.get();
        ItemStack knife = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tfc:metal/knife/copper")));
        // warm enough everywhere, always weeps: acacia gives myrrh
        FMConfig.RESIN_CHANCE.set(1.0);
        FMConfig.RESIN_MIN_TEMPERATURE.set(-50.0);
        tapWithKnife(h, new BlockPos(2, 2, 2), "tfc:wood/log/acacia", knife);
        // too cold everywhere: kapok is stripped but gives nothing
        FMConfig.RESIN_MIN_TEMPERATURE.set(50.0);
        tapWithKnife(h, new BlockPos(5, 2, 5), "tfc:wood/log/kapok", knife);
        FMConfig.RESIN_CHANCE.set(chance);
        FMConfig.RESIN_MIN_TEMPERATURE.set(minT);
        h.runAfterDelay(2, () -> {
            check(h, h.getBlockState(new BlockPos(2, 2, 2)).is(block("tfc:wood/stripped_log/acacia")), "acacia should be stripped");
            check(h, h.getBlockState(new BlockPos(5, 2, 5)).is(block("tfc:wood/stripped_log/kapok")), "kapok should be stripped");
            List<ItemEntity> drops = h.getEntities(EntityType.ITEM);
            int myrrh = drops.stream().filter(e -> e.getItem().is(FMItems.MYRRH.get())).mapToInt(e -> e.getItem().getCount()).sum();
            int frank = drops.stream().filter(e -> e.getItem().is(FMItems.FRANKINCENSE.get())).mapToInt(e -> e.getItem().getCount()).sum();
            check(h, myrrh == 1, "expected 1 myrrh from warm acacia, got " + myrrh);
            check(h, frank == 0, "cold kapok should give no frankincense, got " + frank);
            check(h, knife.getDamageValue() == 2, "knife should take 1 damage per tap");
            h.succeed();
        });
    }
}
