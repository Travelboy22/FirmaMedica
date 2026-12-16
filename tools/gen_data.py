"""Writes Firma Medica's JSON data and models into src/main/resources.

Run from the repo root: python tools/gen_data.py
Everything here is plain JSON afterwards; pack makers edit those files (or override them by datapack),
not this script.
"""
import json, os

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources')
M = 'firmamedica'


def w(path, obj):
    p = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')


def fresh(item):
    return {'type': 'tfc:and', 'children': [item, {'type': 'tfc:not_rotten'}]}


SWEET = fresh({'tag': 'tfc:foods/sweeteners'})

# ---------- items: models ----------
simple_items = ['mint', 'lavender', 'willow_bark', 'dried_mint', 'dried_lavender', 'dried_poppy', 'myrrh', 'frankincense',
                'willow_bark_powder', 'poppy_powder', 'mint_powder', 'lavender_powder', 'myrrh_powder', 'frankincense_powder',
                'wound_salve', 'herb_poultice', 'unfired_unguentarium']
for i in simple_items:
    w(f'assets/{M}/models/item/{i}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/{i}'}})
w(f'assets/{M}/models/item/unguentarium.json', {
    'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/unguentarium'},
    'overrides': [{'predicate': {f'{M}:filled': 1}, 'model': f'{M}:item/unguentarium_filled'}]})
w(f'assets/{M}/models/item/unguentarium_filled.json', {
    'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/unguentarium', 'layer1': f'{M}:item/unguentarium_oil'}})

for plant in ['wild_mint', 'wild_lavender']:
    w(f'assets/{M}/blockstates/{plant}.json', {'variants': {'': {'model': f'{M}:block/{plant}'}}})
    w(f'assets/{M}/models/block/{plant}.json', {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:cutout',
                                               'textures': {'cross': f'{M}:block/{plant}'}})
    w(f'assets/{M}/models/item/{plant}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/{plant}'}})

# ---------- loot ----------
for plant, herb in [('wild_mint', 'mint'), ('wild_lavender', 'lavender')]:
    w(f'data/{M}/loot_table/blocks/{plant}.json', {'type': 'minecraft:block', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{M}:{plant}'}],
         'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'items': '#tfc:tools/sharp'}}]},
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{M}:{herb}', 'functions': [
            {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}]}],
         'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

for resin, chance in [('myrrh', 0.06), ('frankincense', 0.06)]:
    w(f'data/{M}/loot_modifiers/{resin}_in_chests.json', {
        'type': f'{M}:add_resin', 'conditions': [], 'item': f'{M}:{resin}', 'chance': chance, 'min': 1, 'max': 3,
        'tables': ['minecraft:chests/', 'tfc_ruins:']})
w('data/neoforge/loot_modifiers/global_loot_modifiers.json', {'replace': False, 'entries': [
    f'{M}:myrrh_in_chests', f'{M}:frankincense_in_chests']})

# ---------- worldgen ----------
CLIMATE = {
    # mint: cool to mild, moist ground, also under trees
    'wild_mint': dict(min_temperature=3.0, max_temperature=22.0, min_groundwater=200, max_groundwater=500, min_forest=0, max_forest=4, chance=6),
    # lavender: warm and dry, open ground (the Mediterranean hillside)
    'wild_lavender': dict(min_temperature=10.0, max_temperature=28.0, min_groundwater=50, max_groundwater=260, min_forest=0, max_forest=2, chance=6),
}
for plant, c in CLIMATE.items():
    w(f'data/{M}/worldgen/configured_feature/{plant}.json', {'type': 'minecraft:simple_block', 'config': {
        'to_place': {'type': 'minecraft:simple_state_provider', 'state': {'Name': f'{M}:{plant}'}}}})
    w(f'data/{M}/worldgen/placed_feature/{plant}.json', {'feature': f'{M}:{plant}', 'placement': [
        {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'},
        {'type': 'block_predicate_filter', 'predicate': {'type': 'tfc:air_or_empty_fluid'}},
        {'type': 'block_predicate_filter', 'predicate': {'type': 'would_survive', 'state': {'Name': f'{M}:{plant}'}}}]})
    w(f'data/{M}/worldgen/configured_feature/{plant}_patch.json', {'type': 'minecraft:random_patch', 'config': {
        'tries': 12, 'xz_spread': 6, 'y_spread': 1, 'feature': f'{M}:{plant}'}})
    w(f'data/{M}/worldgen/placed_feature/{plant}_patch.json', {'feature': f'{M}:{plant}_patch', 'placement': [
        {'type': 'minecraft:rarity_filter', 'chance': c['chance']},
        {'type': 'minecraft:in_square'},
        {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'},
        {'type': 'tfc:climate', 'min_temperature': c['min_temperature'], 'max_temperature': c['max_temperature'],
         'min_groundwater': c['min_groundwater'], 'max_groundwater': c['max_groundwater'],
         'min_rain_variance': -1, 'max_rain_variance': 1, 'rain_variance_absolute': False,
         'min_forest': c['min_forest'], 'max_forest': c['max_forest'], 'min_elevation': -64, 'max_elevation': 320}]})
w('data/tfc/tags/worldgen/placed_feature/feature/land_plants.json', {'replace': False, 'values': [
    f'{M}:wild_mint_patch', f'{M}:wild_lavender_patch']})

# ---------- tags ----------
def tree_tag(name, wood):
    # TFC log and wood, plus the Dynamic Trees TFC branch when that mod is installed (wild trees are DT branches then)
    w(f'data/{M}/tags/block/{name}.json', {'values': [f'tfc:wood/log/{wood}', f'tfc:wood/wood/{wood}',
                                                       {'id': f'dttfc:{wood}_branch', 'required': False}]})


tree_tag('willow_bark_sources', 'willow')
tree_tag('myrrh_sources', 'acacia')
tree_tag('frankincense_sources', 'kapok')
w(f'data/{M}/tags/block/herb_soil.json', {'values': [{'id': '#tfc:grass', 'required': False}, {'id': '#tfc:dirt', 'required': False},
                                                     {'id': '#tfc:farmland', 'required': False}]})
w('data/minecraft/tags/block/replaceable_by_trees.json', {'replace': False, 'values': [f'{M}:wild_mint', f'{M}:wild_lavender']})
w(f'data/{M}/tags/item/headache_herbs.json', {'values': [f'{M}:mint_powder', f'{M}:lavender_powder', f'{M}:dried_mint', f'{M}:dried_lavender',
                                                         {'id': 'firmalife:spice/bay_leaves', 'required': False},
                                                         {'id': 'firmalife:spice/basil_leaves', 'required': False}]})
w(f'data/{M}/tags/item/wound_herbs.json', {'values': ['tfc:plant/calendula', 'tfc:plant/milfoil']})
w(f'data/{M}/tags/item/wound_resins.json', {'values': [f'{M}:myrrh_powder', f'{M}:frankincense_powder']})
w(f'data/{M}/tags/item/theriac_herbs.json', {'values': [{'id': 'firmalife:plant/oregano', 'required': False},
                                                        {'id': 'firmalife:spice/bay_leaves', 'required': False}]})
w(f'data/{M}/tags/item/poultice_cloth.json', {'values': ['tfc:burlap_cloth', 'tfc:wool_cloth', 'tfc:silk_cloth']})
w(f'data/{M}/tags/item/remedies.json', {'values': [f'{M}:wound_salve', f'{M}:herb_poultice', f'{M}:unguentarium']})

w(f'data/{M}/tags/mob_effect/pain.json', {'values': ['minecraft:weakness', 'minecraft:slowness', 'minecraft:mining_fatigue']})
w(f'data/{M}/tags/mob_effect/headache.json', {'values': ['minecraft:nausea', 'minecraft:blindness', 'minecraft:darkness']})
w(f'data/{M}/tags/mob_effect/toxins.json', {'values': ['minecraft:poison', 'minecraft:hunger']})

DRINKS = ['willow_decoction', 'poppy_draught', 'herbal_tisane', 'theriac']
OILS = ['lavender_oil', 'myrrh_oil']
w('data/tfc/tags/fluid/drinkables.json', {'replace': False, 'values': [f'{M}:{d}' for d in DRINKS]})
w('data/tfc/tags/fluid/ingredients.json', {'replace': False, 'values': [f'{M}:{d}' for d in DRINKS + OILS]})
w(f'data/{M}/tags/fluid/anointing_oils.json', {'values': [f'{M}:{o}' for o in OILS]})
w(f'data/{M}/tags/fluid/remedies.json', {'values': [f'{M}:{d}' for d in DRINKS + OILS]})

# ---------- TFC item data ----------
sizes = {
    'tiny': ['mint', 'lavender', 'dried_mint', 'dried_lavender', 'dried_poppy', 'willow_bark', 'myrrh', 'frankincense',
             'willow_bark_powder', 'poppy_powder', 'mint_powder', 'lavender_powder', 'myrrh_powder', 'frankincense_powder'],
    'small': ['wound_salve', 'herb_poultice', 'unguentarium', 'unfired_unguentarium', 'wild_mint', 'wild_lavender'],
}
for size, items in sizes.items():
    for i in items:
        w(f'data/{M}/tfc/item_size/{i}.json', {'ingredient': {'item': f'{M}:{i}'}, 'size': size, 'weight': 'very_light' if size == 'tiny' else 'light'})
# fresh herbs wilt like greens; dried ones keep for a long time
for i, decay in [('mint', 2.0), ('lavender', 1.5), ('dried_mint', 0.2), ('dried_lavender', 0.2), ('dried_poppy', 0.2)]:
    w(f'data/{M}/tfc/food/{i}.json', {'ingredient': {'item': f'{M}:{i}'}, 'hunger': 0, 'saturation': 0.0, 'decay_modifier': decay})
w(f'data/{M}/tfc/item_heat/unfired_unguentarium.json', {'ingredient': {'item': f'{M}:unfired_unguentarium'}, 'heat_capacity': 0.4})

# drinks: TFC's own drinkable system (jugs), with this mod's effects
drinkable = {
    'willow_decoction': dict(water=5.0, effects=[('eased', 2400, 0)]),
    'poppy_draught': dict(water=3.0, intoxication=1500, effects=[('eased', 4800, 1)]),
    'herbal_tisane': dict(water=8.0, effects=[('clear_headed', 3600, 0)]),
    'theriac': dict(water=3.0, intoxication=1000, effects=[('cleansed', 6000, 0), ('mending', 600, 0)]),
}
for d, v in drinkable.items():
    # remedies can be taken even when not thirsty
    o = {'ingredient': {'fluid': f'{M}:{d}'}, 'water': v['water'], 'may_drink_when_full': True}
    if 'intoxication' in v:
        o['intoxication'] = v['intoxication']
    o['effects'] = [{'effect': f'{M}:{e}', 'duration': t, 'amplifier': a, 'chance': 1.0} for e, t, a in v['effects']]
    w(f'data/{M}/tfc/drinkable/{d}.json', o)

# remedies: oils (unguentarium) and items (salve, poultice)
w(f'data/{M}/firmamedica/remedy/lavender_oil.json', {'fluid': f'{M}:lavender_oil', 'fluid_amount': 25, 'heal': 1.0,
    'effects': [{'effect': f'{M}:clear_headed', 'duration': 3600, 'amplifier': 0}]})
w(f'data/{M}/firmamedica/remedy/myrrh_oil.json', {'fluid': f'{M}:myrrh_oil', 'fluid_amount': 25, 'heal': 2.0,
    'effects': [{'effect': f'{M}:mending', 'duration': 900, 'amplifier': 0}, {'effect': f'{M}:cleansed', 'duration': 600, 'amplifier': 0}]})
w(f'data/{M}/firmamedica/remedy/wound_salve.json', {'item': f'{M}:wound_salve', 'heal': 2.0,
    'effects': [{'effect': f'{M}:mending', 'duration': 1200, 'amplifier': 0}]})
w(f'data/{M}/firmamedica/remedy/herb_poultice.json', {'item': f'{M}:herb_poultice', 'heal': 4.0,
    'effects': [{'effect': f'{M}:mending', 'duration': 600, 'amplifier': 1}, {'effect': f'{M}:eased', 'duration': 600, 'amplifier': 0}]})

# ---------- recipes ----------
R = f'data/{M}/recipe'
for src, out in [(f'{M}:willow_bark', 'willow_bark_powder'), (f'{M}:dried_poppy', 'poppy_powder'), (f'{M}:dried_mint', 'mint_powder'),
                 (f'{M}:dried_lavender', 'lavender_powder'), (f'{M}:myrrh', 'myrrh_powder'), (f'{M}:frankincense', 'frankincense_powder')]:
    w(f'{R}/quern/{out}.json', {'type': 'tfc:quern', 'ingredient': {'item': src}, 'result': {'count': 2, 'id': f'{M}:{out}'}})

for src, out in [(f'{M}:mint', 'dried_mint'), (f'{M}:lavender', 'dried_lavender'), ('tfc:plant/poppy', 'dried_poppy')]:
    w(f'{R}/drying/{out}.json', {'type': 'firmalife:drying', 'ingredient': {'item': src}, 'result': {'count': 1, 'id': f'{M}:{out}'}})

WINE = {'amount': 1000, 'tag': 'firmalife:wine'}
WATER = {'amount': 1000, 'fluid': 'minecraft:water'}


def pot(name, fluid_in, ingredients, fluid_out=None, items_out=None, duration=1500):
    o = {'type': 'tfc:pot', 'duration': duration, 'fluid_ingredient': fluid_in, 'ingredients': ingredients, 'temperature': 300.0}
    if fluid_out:
        o['fluid_output'] = {'amount': 1000, 'id': f'{M}:{fluid_out}'}
    if items_out:
        o['item_output'] = items_out
    w(f'{R}/pot/{name}.json', o)


pot('willow_decoction', WATER, [{'item': f'{M}:willow_bark_powder'}] * 3, 'willow_decoction')
pot('poppy_draught', WINE, [{'item': f'{M}:poppy_powder'}] * 2 + [SWEET], 'poppy_draught')
pot('herbal_tisane', WATER, [{'tag': f'{M}:headache_herbs'}] * 3, 'herbal_tisane')
pot('theriac', WINE, [{'item': f'{M}:myrrh_powder'}, {'item': f'{M}:frankincense_powder'}, SWEET, {'tag': f'{M}:theriac_herbs'}], 'theriac', duration=2400)
pot('wound_salve', {'amount': 250, 'fluid': 'tfc:olive_oil'},
    [{'item': 'firmalife:beeswax'}, SWEET, {'tag': f'{M}:wound_herbs'}, {'tag': f'{M}:wound_herbs'}],
    items_out=[{'count': 1, 'id': f'{M}:wound_salve'}, {'count': 1, 'id': f'{M}:wound_salve'}], duration=1200)

for oil, src in [('lavender_oil', {'item': f'{M}:lavender_powder', 'count': 1}), ('myrrh_oil', {'tag': f'{M}:wound_resins', 'count': 1})]:
    w(f'{R}/barrel/{oil}.json', {'type': 'tfc:barrel_sealed', 'duration': 8000, 'input_fluid': {'amount': 250, 'fluid': 'tfc:olive_oil'},
                                 'input_item': src, 'output_fluid': {'amount': 250, 'id': f'{M}:{oil}'}})

w(f'{R}/crafting/herb_poultice.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [
    {'tag': f'{M}:poultice_cloth'}, {'tag': f'{M}:wound_herbs'}, {'tag': f'{M}:wound_herbs'}, {'tag': 'tfc:foods/sweeteners'}],
    'result': {'count': 2, 'id': f'{M}:herb_poultice'}})
w(f'{R}/knapping/unfired_unguentarium.json', {'type': 'tfc:knapping', 'knapping_type': 'tfc:clay',
    'pattern': ['  #  ', ' ### ', '  #  ', ' ### ', ' ### '], 'result': {'count': 1, 'id': f'{M}:unfired_unguentarium'}})
w(f'{R}/heating/unguentarium.json', {'type': 'tfc:heating', 'ingredient': {'item': f'{M}:unfired_unguentarium'},
    'result_item': {'count': 1, 'id': f'{M}:unguentarium'}, 'temperature': 1399.0})

print('data written')
