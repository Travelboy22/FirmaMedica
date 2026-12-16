# Firma Medica 1.0.3 (Minecraft 1.21.1, NeoForge)

## New
- EMI and JEI support (both optional, compile-only; the plugins load only when the viewer is installed):
  - A **Knife Work** category (`firmamedica:knife_work`) with every `#c:tools/knife` as workstation or catalyst: willow log or wood gives willow bark (`barkPerLog`), acacia gives myrrh and kapok gives frankincense (`resinChance`, only where the yearly average is at least `resinMinTemperature`). The source slots come from the block tags, so add-on logs show; Dynamic Trees branches have no item and are named only by the tree. Numbers follow the server config.
  - An info page for Wild Mint and Wild Lavender, which only grow in the world.
  - With both EMI and JEI installed, the JEI plugin registers nothing, so EMI does not show the category twice.

# Firma Medica 1.0.2 (Minecraft 1.21.1, NeoForge)

## New
- Dynamic Trees support (optional, no dependency): with Dynamic Trees TFC installed, wild trees are built from `dttfc:*_branch` blocks instead of TFC logs. `#firmamedica:willow_bark_sources`, `#firmamedica:myrrh_sources` and `#firmamedica:frankincense_sources` now also hold `dttfc:willow_branch`, `dttfc:acacia_branch` and `dttfc:kapok_branch` as optional entries (`"required": false`), so knife bark stripping and resin tapping work on wild Dynamic Trees. A tapped branch becomes `dttfc:stripped_<wood>_branch` with the same radius, so the tree stays whole. Climate check and resin chance are unchanged.

# Firma Medica 1.0.1 (Minecraft 1.21.1, NeoForge)

## New
- Resin tapping: right-click a block in `#firmamedica:myrrh_sources` (TFC acacia log and wood) or `#firmamedica:frankincense_sources` (TFC kapok log and wood) with a `#c:tools/knife`. The block is stripped and, where TFC's average yearly temperature is at least `resinMinTemperature` (15 C), drops 1 resin with chance `resinChance` (0.35). Uses 1 knife durability. Config `knifeResinTapping`, `resinChance`, `resinMinTemperature` in `firmamedica-server.toml`.
- Field guide: the Rare Resins page tells where to tap them.

## Fixed
- Myrrh and frankincense could not be renewed in TFC worlds: TFC has almost no vanilla structure chests, and TFC Ruins fills its vessels without loot tables, so the chest loot modifier rarely or never fired. The chest loot stays as an extra source.
- Showcase world: milfoil (a TFC fresh water plant) broke off its dry garden row. It now grows in a water channel.

# Firma Medica 1.0.0 (Minecraft 1.21.1, NeoForge)

First release. Requires TerraFirmaCraft 4.2.16+, Firmalife 3.0.16+ and Patchouli. KubeJS is optional. There is no 1.20.1 version, as TerraFirmaCraft 4.2 is 1.21.1 only.

## New

**Herbs**
- Wild Mint (`firmamedica:wild_mint`) and Wild Lavender (`firmamedica:wild_lavender`), placed by TFC climate through placed features added to `#tfc:feature/land_plants`. Mint: 3 to 22 C average, groundwater 200 to 500, any forest. Lavender: 10 to 28 C, groundwater 50 to 260, open or sparse forest. Edit `data/firmamedica/worldgen/placed_feature/wild_*_patch.json`.
- Plants drop 1 to 3 sprigs; cut with `#tfc:tools/sharp` they also drop themselves. They grow on `#firmamedica:herb_soil` or `#minecraft:dirt`.
- Willow Bark: right-click a block in `#firmamedica:willow_bark_sources` (TFC willow log and wood) with a `#c:tools/knife`. The block is stripped (axe-stripping result, or by TFC naming if the block only strips for axes) and drops 2 bark. Config `knifeBarkStripping`, `barkPerLog`.
- Myrrh and Frankincense: global loot modifier `firmamedica:add_resin`, 6% each per chest roll in `minecraft:chests/` and `tfc_ruins:` tables, 1 to 3. Edit `data/firmamedica/loot_modifiers/*.json`; config `resinLootMultiplier`.

**Preparation (all JSON recipes)**
- `firmalife:drying`: mint, lavender, TFC poppy to dried forms.
- `tfc:quern`: willow bark, dried poppy heads, dried mint, dried lavender, myrrh, frankincense to 2 powder each.
- `tfc:pot`: Willow Decoction, Poppy Draught (wine, `firmalife:wine` tag), Herbal Tisane (`#firmamedica:headache_herbs`), Theriac (`#firmamedica:theriac_herbs`), each 1000 mB; Wound Salve (250 mB `tfc:olive_oil`, beeswax, sweetener, two `#firmamedica:wound_herbs`) to 2 item outputs.
- `tfc:barrel_sealed`: Lavender Oil and Myrrh Oil, 250 mB olive oil + 1 powder, 8000 ticks.
- `minecraft:crafting_shapeless`: Herb Poultice. `tfc:knapping` (clay) and `tfc:heating` (1399 C): Unguentarium.

**Fluids** (`firmamedica:willow_decoction`, `poppy_draught`, `herbal_tisane`, `theriac`, `lavender_oil`, `myrrh_oil`): no buckets or source blocks; tinted water textures. Drinks are in `#tfc:drinkables`, all six in `#tfc:ingredients`, oils in `#firmamedica:anointing_oils`.

**Remedy effects** (mob effects, no potions or brewing):
- `firmamedica:eased`: cures `#firmamedica:pain` (weakness, slowness, mining_fatigue) and cuts incoming damage 10% per level, max 50% (`easedDamageReductionPerLevel`, `easedMaxReduction`).
- `firmamedica:clear_headed`: cures `#firmamedica:headache` (nausea, blindness, darkness).
- `firmamedica:cleansed`: cures `#firmamedica:toxins` (poison, hunger).
- `firmamedica:mending`: heals `mendingHealAmount` every `mendingIntervalTicks` (halved per level).
- Curing runs every 10 ticks from an entity tick handler, so effects from TFC drinks, commands or other mods also cure. With `remediesBlockAilments` the cured ailments are refused while the remedy lasts (`MobEffectEvent.Applicable`). Remedy effects are applied without swirl particles.

**Drinking and applying**
- Draughts use TFC's drinkable data (`data/firmamedica/tfc/drinkable/*.json`, `may_drink_when_full: true`), so they are drunk from a TFC jug.
- Unguentarium: item fluid capability (`firmamedica:fluid` component, `unguentariumCapacity` mB, oils only). Fills from a TFC barrel. Hold use to anoint yourself, use on an entity to anoint it.
- Wound Salve (4 uses) and Herb Poultice (single use): hold use, or use on an entity.
- What salves, poultices and oils do is in `data/<ns>/firmamedica/remedy/*.json`: `item` or `fluid` (id or `#tag`), `fluid_amount`, `heal`, `effects` (effect, duration, amplifier).

**KubeJS**
- `dev.travelboy.firmamedica.api.RemedyEvent` (NeoForge game bus, cancellable): change `heal`, edit `effects`, or cancel. Use with `NativeEvents.onEvent`.
- Recipes are TFC and Firmalife types; add them with KubeJS TFC schemas or `event.custom`. TFC caches quern recipes, so script-added quern recipes apply after a world restart.

**Field guide**: "Medicina" category in TFC's field guide with six entries.

## Config (`config/firmamedica-server.toml`)
`easedDamageReductionPerLevel` 0.1, `easedMaxReduction` 0.5, `mendingIntervalTicks` 60, `mendingHealAmount` 1.0, `remediesBlockAilments` true, `unguentariumCapacity` 100, `knifeBarkStripping` true, `barkPerLog` 2, `resinLootMultiplier` 1.0.

## Tested
12 GameTests (remedy data, recipes, worldgen registration, herb soil, salve, Mending timing, Eased/Clear-headed/Cleansed curing and blocking, damage reduction, unguentarium filling and doses, knife stripping). In game with TFC 4.2.16 and Firmalife 3.0.16: natural worldgen of both herbs, every drying, quern, pot and barrel recipe, jug drinking, anointing self and a pig, salve and poultice on self and a pig, food decay on herbs, chest loot, KubeJS event and recipe, save and reload, and running without KubeJS.
