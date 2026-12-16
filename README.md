# Firma Medica

Roman herbs and remedies for TerraFirmaCraft.

Gather herbs, dry them, grind them in the quern, boil them into draughts in the pot and steep them into oils in the barrel. Remedies ease pain, clear headaches, purge poison and mend wounds. Each works through its own remedy effect. There are no potions, bottles or brewing.

Minecraft 1.21.1, NeoForge, TerraFirmaCraft 4.2.16 or later, Firmalife 3.0.16 or later.

## The four remedy effects

| Effect | What it does |
|---|---|
| Eased | Cures Weakness, Slowness and Mining Fatigue and keeps them off. Incoming damage is cut by 10% per level, at most 50%. |
| Clear-headed | Cures Nausea, Blindness and Darkness and keeps them off. |
| Cleansed | Cures Poison and Hunger and keeps them off. |
| Mending | Heals half a heart every 3 seconds at level I, twice as often at level II. |

Which ailments each effect cures is set by three mob effect tags (see "For modpack makers"). They are mob effects with a timer and an icon, but no potion, tipped arrow or brewing recipe exists for them.

## Herbs

| Herb | Where it comes from |
|---|---|
| Wild Mint | New wild plant. Grows in cool to mild climates with moist ground (3 to 22 C, groundwater 200 to 500), including under trees. |
| Wild Lavender | New wild plant. Grows on warm, dry, open ground (10 to 28 C, groundwater 50 to 260). |
| Willow Bark | Right-click a TFC willow log or wood with a knife. The log is stripped and drops 2 bark. |
| Poppy, Calendula, Milfoil | TFC's own wild flowers. |
| Bay Leaves, Basil Leaves, Oregano | Firmalife's herbs. |
| Myrrh, Frankincense | Right-click a TFC acacia log or wood (myrrh) or kapok log or wood (frankincense) with a knife. The log is stripped and, where the average temperature is 15 C or more, drops a resin 35% of the time. Also found in chests (about 6% of chests each). |

Picking a wild herb by hand gives 1 to 3 sprigs. Cutting it with a knife, scythe or hoe (`#tfc:tools/sharp`) also drops the plant, which can be replanted on dirt, grass or farmland. Fresh mint and lavender decay like greens. Dried herbs keep far longer.

## Preparation

| Step | Tool | Recipe |
|---|---|---|
| Drying | Firmalife drying mat | Mint to Dried Mint, Lavender to Dried Lavender, TFC Poppy to Dried Poppy Heads |
| Grinding | TFC quern | Willow Bark, Dried Poppy Heads, Dried Mint, Dried Lavender, Myrrh, Frankincense each give 2 of their powder |
| Draughts | TFC pot, 1000 mB | see below |
| Oils | TFC barrel, sealed 8 hours | see below |

### Draughts (TFC pot, drunk from a jug)

| Draught | Fluid | Ingredients | Effect |
|---|---|---|---|
| Willow Decoction | Water | 3 Ground Willow Bark | Eased I, 2 min |
| Poppy Draught | Wine | 2 Ground Poppy, Honey | Eased II, 4 min, some intoxication |
| Herbal Tisane | Water | 3 of: ground or dried mint and lavender, bay leaves, basil leaves | Clear-headed, 3 min |
| Theriac | Wine | Ground Myrrh, Ground Frankincense, Honey, Oregano or Bay Leaves | Cleansed, 5 min, and Mending, 30 s |

Each pot gives 1000 mB. The drinks use TFC's own drinkable system, so they are drunk from a TFC jug and also quench thirst.

### Oils (TFC barrel, applied from an unguentarium)

| Oil | Barrel | Effect per dose |
|---|---|---|
| Lavender Oil | 250 mB Olive Oil + 1 Ground Lavender | Clear-headed, 3 min, heals half a heart |
| Myrrh Oil | 250 mB Olive Oil + 1 Ground Myrrh or Ground Frankincense | Mending, 45 s, Cleansed, 30 s, heals one heart |

### Unguentarium

A small clay flask for oils. Knap it from clay, fire it in a pit kiln or charcoal forge. Fill it at a barrel holding an oil (right-click, or the barrel's container slot). It holds 100 mB, which is four doses of 25 mB. It only accepts oils.

- Hold use to anoint yourself.
- Use it on another creature (a horse, a dog, another player) to anoint them.

### Wound Salve and Herb Poultice

- **Wound Salve:** TFC pot with 250 mB Olive Oil, Beeswax, Honey and two wound herbs (Calendula or Milfoil). Makes 2 salves. Each has 4 uses: heals one heart at once and gives Mending for 1 minute.
- **Herb Poultice:** crafted from cloth (burlap, wool or silk), two wound herbs and honey. Makes 2. Single use: heals two hearts, Mending II and Eased for 30 seconds.

Both are used by holding use, or used on another creature.

## Field guide

The mod adds a "Medicina" category to TFC's field guide: The Medicus' Art, Gathering Herbs, Drying and Grinding, Draughts, Healing Oils, and Salves and Poultices.

## For modpack makers

### Server config (`config/firmamedica-server.toml`)

A copy in a world's `serverconfig` folder overrides it for that world.

| Option | Default | Range | What it does |
|---|---|---|---|
| `effects.easedDamageReductionPerLevel` | 0.1 | 0 to 1 | Damage cut per level of Eased |
| `effects.easedMaxReduction` | 0.5 | 0 to 1 | Most damage Eased can cut |
| `effects.mendingIntervalTicks` | 60 | 5 to 1200 | Ticks between Mending heals at level I; each level halves it |
| `effects.mendingHealAmount` | 1.0 | 0 to 20 | Health per Mending heal |
| `effects.remediesBlockAilments` | true | | While a remedy effect is active, its ailments cannot be applied |
| `items.unguentariumCapacity` | 100 | 25 to 1000 | mB an unguentarium holds |
| `items.knifeBarkStripping` | true | | Knife on a willow log gives bark |
| `items.barkPerLog` | 2 | 1 to 16 | Bark per stripped log |
| `items.knifeResinTapping` | true | | Knife on an acacia or kapok log can give myrrh or frankincense |
| `items.resinChance` | 0.35 | 0 to 1 | Chance a tapped log drops a resin |
| `items.resinMinTemperature` | 15.0 | -50 to 50 | Lowest average temperature (C) where trees give resin |
| `loot.resinLootMultiplier` | 1.0 | 0 to 10 | Multiplies the chest chance of myrrh and frankincense; 0 turns it off |

### Data files

| Path | What it holds |
|---|---|
| `data/<ns>/firmamedica/remedy/*.json` | What salves, poultices and oils do (see format below) |
| `data/firmamedica/tfc/drinkable/*.json` | TFC drinkable entries for the four draughts (effects, thirst, intoxication) |
| `data/firmamedica/recipe/{quern,drying,pot,barrel,crafting,knapping,heating}/` | All recipes, in TFC's and Firmalife's own recipe types |
| `data/firmamedica/worldgen/placed_feature/wild_*_patch.json` | Climate ranges and rarity of wild mint and lavender (`tfc:climate` placement) |
| `data/tfc/tags/worldgen/placed_feature/feature/land_plants.json` | Adds the two herbs to TFC's wild plant list |
| `data/firmamedica/loot_modifiers/*.json` | Chest chance and loot table prefixes for myrrh and frankincense |
| `data/firmamedica/tfc/food`, `tfc/item_size`, `tfc/item_heat` | Decay, size and weight, firing |

Remedy file format:

```json
{
  "item": "firmamedica:wound_salve",
  "heal": 2.0,
  "effects": [ { "effect": "firmamedica:mending", "duration": 1200, "amplifier": 0 } ]
}
```

Use `"item"` (an item id or `#tag`) for items used by hand, or `"fluid"` (a fluid id or `#tag`) plus `"fluid_amount"` (mB per dose, default 25) for oils in an unguentarium. A new item remedy only works on items that can be used like a salve (the mod's own salve and poultice); a new oil works if its fluid is in `#firmamedica:anointing_oils`.

### Tags

| Tag | Default contents | Used for |
|---|---|---|
| `#firmamedica:pain` (mob effect) | weakness, slowness, mining_fatigue | cured and blocked by Eased |
| `#firmamedica:headache` (mob effect) | nausea, blindness, darkness | cured and blocked by Clear-headed |
| `#firmamedica:toxins` (mob effect) | poison, hunger | cured and blocked by Cleansed |
| `#firmamedica:headache_herbs` (item) | ground and dried mint and lavender, bay leaves, basil leaves | Herbal Tisane |
| `#firmamedica:wound_herbs` (item) | calendula, milfoil | salve, poultice |
| `#firmamedica:myrrh_sources` (block) | TFC acacia log and wood, `dttfc:acacia_branch` if present | knife resin tapping, gives myrrh |
| `#firmamedica:frankincense_sources` (block) | TFC kapok log and wood, `dttfc:kapok_branch` if present | knife resin tapping, gives frankincense |
| `#firmamedica:wound_resins` (item) | ground myrrh, ground frankincense | Myrrh Oil |
| `#firmamedica:theriac_herbs` (item) | oregano, bay leaves | Theriac |
| `#firmamedica:poultice_cloth` (item) | burlap, wool and silk cloth | poultice |
| `#firmamedica:remedies` (item) | salve, poultice, unguentarium | grouping |
| `#firmamedica:anointing_oils` (fluid) | lavender_oil, myrrh_oil | what an unguentarium accepts |
| `#firmamedica:remedies` (fluid) | all six remedy liquids | grouping |
| `#firmamedica:willow_bark_sources` (block) | TFC willow log and wood, `dttfc:willow_branch` if present | knife bark stripping |
| `#firmamedica:herb_soil` (block) | TFC grass, dirt, farmland | where the herbs can grow |

The four draughts are added to `#tfc:drinkables`, and all six liquids to `#tfc:ingredients` (so pots and barrels accept them).

### KubeJS

KubeJS is optional. With KubeJS TFC, every recipe above can be added or changed with `event.recipes.tfc.pot(...)`, `quern`, `barrel_sealed` and so on; without it, `event.custom({...})` with the JSON from the recipe files works too. TFC caches some recipe lookups (the quern, for one), so a recipe added by script takes effect after a world restart rather than after `/reload`.

`dev.travelboy.firmamedica.api.RemedyEvent` fires on the server before a salve, poultice or oil is applied. It can change the heal, add or remove effects, or be cancelled:

```js
// server_scripts/firmamedica.js
const $MobEffectInstance = Java.loadClass('net.minecraft.world.effect.MobEffectInstance')
NativeEvents.onEvent('dev.travelboy.firmamedica.api.RemedyEvent', e => {
  // a medicus heals better at night
  if (e.entity.level.isNight()) e.heal = e.heal * 2
  if (e.remedy.id().toString() == 'firmamedica:myrrh_oil') {
    e.effects.add(new $MobEffectInstance('minecraft:resistance', 200, 0))
  }
})
```

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1 |
| Required | TerraFirmaCraft 4.2.16+, Firmalife 3.0.16+, Patchouli (TFC needs it) |
| Optional | KubeJS 2101.7+; Dynamic Trees TFC (knife stripping and resin tapping work on its branches); EMI or JEI (Knife Work category and wild herb info) |

There is no 1.20.1 version: TerraFirmaCraft 4.2 is 1.21.1 only.

## Building from source

```
gradlew build
```

The jar is in `build/libs`. `gradlew runClient` starts a dev client with TFC, Firmalife and Patchouli; add `-PwithKubeJS` to include KubeJS. `gradlew runGameTestServer` runs the GameTests in `src/gametest` (not part of the jar). `tools/gen_data.py` and `tools/gen_textures.py` regenerate the JSON data and the textures.

Branch: `1.21.1`.

## License and credit

MIT. Made by Travelboy22.
