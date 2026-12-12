"""Writes data/firmamedica_showcase/function/build.mcfunction for the Firma Medica showcase world.

Usage: python tools/showcase_build.py <out.mcfunction> [x0 y0 z0]
x0, z0 is the north-west corner of the site and y0 the ground level players stand on.
The site is a small Roman medicus' workshop with an herb garden, a willow, and a pig to treat.
The released showcase world (TFC overworld, seed 4242) was built with: -2130 65 7838.
In that world, rebuild with /function firmamedica_showcase:build.
"""
import json
import pathlib
import sys

out = pathlib.Path(sys.argv[1])
X0, Y0, Z0 = (int(v) for v in sys.argv[2:5]) if len(sys.argv) >= 5 else (0, 70, 0)
M = "firmamedica"

L = []


def c(cmd):
    L.append(cmd)


def P(x, y, z):
    return f"{X0 + x} {Y0 + y} {Z0 + z}"


def fill(x1, y1, z1, x2, y2, z2, block, mode=""):
    c(f"fill {P(x1, y1, z1)} {P(x2, y2, z2)} {block}{(' ' + mode) if mode else ''}")


def snbt_json(text):
    j = json.dumps(text)
    return '"' + j.replace('\\', '\\\\').replace('"', '\\"') + '"'


def sign(x, z, lines, rot=8):
    msgs = ",".join(snbt_json(t) for t in (lines + [""] * 4)[:4])
    c(f"setblock {P(x, 0, z)} minecraft:oak_sign[rotation={rot}]{{front_text:{{messages:[{msgs}]}}}}")


def items_nbt(items):
    return ",".join(f'{{Slot:{i}b,id:"{id_}",count:{n}{extra}}}' for i, (id_, n, extra) in enumerate(items))


def fluid(comp, fid, amount):
    return f',components:{{"{comp}":{{id:"{fid}",amount:{amount}}}}}'


def pot(x, z, fid, items=()):
    inv = items_nbt([(i, n, "") for i, n in items]) if items else ""
    # slots 0-3 are fuel, 4-8 the pot's ingredients
    inv = ",".join(f'{{Slot:{4 + k}b,id:"{i}",count:{n}}}' for k, (i, n) in enumerate(items))
    tank = f'{{Fluid:{{id:"{fid}",amount:1000}}}}' if fid else "{}"
    c(f"setblock {P(x, 0, z)} tfc:pot{{inventory:{{inventory:{{Size:9,Items:[{inv}]}},tank:{tank}}}}}")


def barrel(x, z, fid, amount, item=None):
    inv = f'{{Slot:2b,id:"{item[0]}",count:{item[1]}}}' if item else ""
    c(f"setblock {P(x, 0, z)} tfc:wood/barrel/oak{{inventory:{{excess:[],inventory:{{Size:3,Items:[{inv}]}},"
      f'tank:{{Fluid:{{id:"{fid}",amount:{amount}}}}}}}}}')


# Site: x 0..31, z 0..23. Ground is y -1; players stand on y 0.
W0, W1, N0, N1 = 0, 31, 0, 23
c("# Firma Medica showcase. Rebuild with /function firmamedica_showcase:build")
c(f"kill @e[type=!minecraft:player,x={X0 + W0},y={Y0 - 6},z={Z0 + N0},dx={W1 - W0},dy=30,dz={N1 - N0}]")
for y in range(0, 21, 10):
    fill(W0, y, N0, W1, y + 9, N1, "minecraft:air")
# wild trees just outside the site would hang over it: clear them in a 4 block margin
for tag in ("#minecraft:leaves", "#minecraft:logs"):
    fill(W0 - 4, 0, N0 - 4, W1 + 4, 20, N1 + 4, "minecraft:air", "replace " + tag)
# TFC soil slides like gravel, so the site stands on raw rock with one layer of dirt under the grass
fill(W0, -9, N0, W1, -3, N1, "tfc:rock/raw/granite")
fill(W0, -2, N0, W1, -2, N1, "tfc:dirt/mollisol")
fill(W0, -1, N0, W1, -1, N1, "tfc:grass/mollisol")

# ---- workshop: granite brick floor, oak posts and a plank roof on the north half
fill(1, -1, 1, 14, -1, 11, "tfc:rock/bricks/granite")
for x, z in [(1, 1), (14, 1), (1, 11), (14, 11)]:
    fill(x, 0, z, x, 3, z, "tfc:wood/log/oak[axis=y]")
fill(1, 4, 1, 14, 4, 11, "tfc:thatch")

# grinding and drying
c(f"setblock {P(3, 0, 3)} tfc:quern[has_handstone=true]{{inventory:{{Size:3,Items:["
  f'{{Slot:0b,id:"tfc:handstone",count:1}},{{Slot:1b,id:"{M}:willow_bark",count:4}}]}}}}')
for x, item in [(5, f"{M}:mint"), (6, f"{M}:lavender"), (7, "tfc:plant/poppy")]:
    c(f'setblock {P(x, 0, 3)} firmalife:drying_mat{{inventory:{{Size:1,Items:[{{Slot:0b,id:"{item}",count:1}}]}}}}')
c(f'setblock {P(9, 0, 3)} firmalife:drying_mat{{inventory:{{Size:1,Items:[{{Slot:0b,id:"{M}:dried_lavender",count:1}}]}}}}')
c(f'setblock {P(10, 0, 3)} firmalife:drying_mat{{inventory:{{Size:1,Items:[{{Slot:0b,id:"{M}:dried_mint",count:1}}]}}}}')
sign(3, 4, ["Quern", "Willow bark", "grinds to powder"], rot=0)
sign(6, 4, ["Drying Mats", "Mint, lavender,", "poppy"], rot=0)
sign(10, 4, ["Dried herbs", "keep. Grind them", "in the quern."], rot=0)

# the four draughts, finished, in pots (fill a jug from them)
for x, fid in [(3, "willow_decoction"), (5, "poppy_draught"), (7, "herbal_tisane"), (9, "theriac")]:
    c(f"setblock {P(x, -1, 6)} tfc:rock/bricks/granite")
    pot(x, 6, f"{M}:{fid}")
pot(11, 6, None, [(f"{M}:wound_salve", 1), (f"{M}:wound_salve", 1)])
sign(3, 7, ["Willow", "Decoction", "Eases pain"], rot=0)
sign(5, 7, ["Poppy", "Draught", "Strong relief"], rot=0)
sign(7, 7, ["Herbal", "Tisane", "Clears the head"], rot=0)
sign(9, 7, ["Theriac", "The antidote"], rot=0)
sign(11, 7, ["Wound Salve", "Boiled in", "olive oil"], rot=0)

# oils: two finished barrels and one ready to seal
barrel(3, 9, f"{M}:lavender_oil", 1000)
barrel(5, 9, f"{M}:myrrh_oil", 1000)
barrel(7, 9, "tfc:olive_oil", 1000, (f"{M}:lavender_powder", 4))
sign(3, 10, ["Lavender Oil", "Fill an", "unguentarium"], rot=0)
sign(5, 10, ["Myrrh Oil", "Mends wounds"], rot=0)
sign(7, 10, ["Olive oil and", "ground lavender:", "seal it 8 hours"], rot=0)

# chest, field guide, workbench
J = "tfc:fluid"
U = f"{M}:fluid"
chest = [
    ("tfc:metal/knife/copper", 1, ""),
    (f"{M}:unguentarium", 1, fluid(U, f"{M}:lavender_oil", 100)),
    (f"{M}:unguentarium", 1, fluid(U, f"{M}:myrrh_oil", 100)),
    (f"{M}:unguentarium", 2, ""),
    ("tfc:ceramic/jug", 1, fluid(J, f"{M}:willow_decoction", 100)),
    ("tfc:ceramic/jug", 1, fluid(J, f"{M}:poppy_draught", 100)),
    ("tfc:ceramic/jug", 1, fluid(J, f"{M}:herbal_tisane", 100)),
    ("tfc:ceramic/jug", 1, fluid(J, f"{M}:theriac", 100)),
    ("tfc:ceramic/jug", 2, ""),
    (f"{M}:wound_salve", 2, ""),
    (f"{M}:herb_poultice", 4, ""),
    (f"{M}:myrrh", 4, ""),
    (f"{M}:frankincense", 4, ""),
    (f"{M}:willow_bark_powder", 6, ""),
    (f"{M}:poppy_powder", 4, ""),
    (f"{M}:mint_powder", 4, ""),
    (f"{M}:lavender_powder", 4, ""),
    (f"{M}:myrrh_powder", 2, ""),
    (f"{M}:frankincense_powder", 2, ""),
    (f"{M}:dried_mint", 4, ""),
    (f"{M}:dried_lavender", 4, ""),
    (f"{M}:dried_poppy", 4, ""),
    ("firmalife:beeswax", 4, ""),
    ("firmalife:food/raw_honey", 4, ""),
    ("tfc:burlap_cloth", 4, ""),
    (f"{M}:unfired_unguentarium", 2, ""),
    ("minecraft:clay_ball", 10, ""),
]
c(f"setblock {P(9, 0, 9)} minecraft:chest[facing=south]{{Items:[{items_nbt(chest)}]}}")
guide = '{id:"patchouli:guide_book",count:1,components:{"patchouli:book":"tfc:field_guide"}}'
c(f"setblock {P(11, 0, 9)} minecraft:lectern[facing=south,has_book=true]{{Book:{guide}}}")
c(f"setblock {P(13, 0, 9)} tfc:wood/workbench/oak")
sign(10, 10, ["Firma Medica", "Remedies in the", "chest. Field guide:", "Medicina"], rot=0)

# ---- herb garden: rows of every herb the remedies use
rows = [(3, f"{M}:wild_mint"), (6, f"{M}:wild_lavender"), (9, "tfc:plant/poppy"),
        (12, "tfc:plant/calendula"), (15, "tfc:plant/milfoil")]
fill(17, -1, 2, 30, -1, 16, "tfc:grass/mollisol")
for z, plant in rows[:-1]:
    fill(18, 0, z, 29, 0, z, plant)
# milfoil is a TFC fresh water plant and breaks off dry ground: grow it in a one block deep channel
fill(18, -1, 15, 29, -1, 15, "tfc:plant/milfoil[fluid=water]")
names = {3: "Mint", 6: "Lavender", 9: "Poppy", 12: "Calendula", 15: "Milfoil"}
for z, _ in rows:
    sign(17, z, [names[z]], rot=4)

# ---- a willow to strip bark from
LEAF = "tfc:wood/leaves/willow[persistent=true]"
TX, TZ = 24, 19
for dx in range(-3, 4):
    for dz in range(-3, 4):
        for dy in range(4, 8):
            # a rounded crown, widest at y 5
            if dx * dx + dz * dz + 2 * (dy - 5) ** 2 <= 11:
                c(f"setblock {P(TX + dx, dy, TZ + dz)} {LEAF}")
        r2 = dx * dx + dz * dz
        if 5 <= r2 <= 9 and (dx + dz) % 2 == 0:
            # drooping strands hanging from the rim of the crown
            low = 2 if (dx * 3 + dz) % 3 == 0 else 3
            fill(TX + dx, low, TZ + dz, TX + dx, 4, TZ + dz, LEAF)
fill(TX, 0, TZ, TX, 5, TZ, "tfc:wood/log/willow[axis=y,branch_direction=none]")
sign(22, 21, ["Willow", "Use a knife on", "the trunk for bark"], rot=0)

# ---- a pen with a hurt pig to treat
fill(2, 0, 14, 8, 0, 20, "tfc:wood/fence/oak")
fill(3, 0, 15, 7, 0, 19, "minecraft:air")
c(f"summon tfc:pig {X0 + 5.5} {Y0} {Z0 + 17.5} {{NoAI:1b,Health:4f,PersistenceRequired:1b}}")
sign(5, 21, ["A hurt sow.", "Use a salve or", "oil on her."], rot=0)

c("gamerule doMobSpawning false")
c("gamerule doWeatherCycle false")
c("weather clear")
c(f"setworldspawn {P(10, 0, 21)}")
c(f"tp @a {X0 + 10.5} {Y0} {Z0 + 21.5} 180 10")
c('tellraw @a {"text":"Firma Medica showcase built."}')

out.parent.mkdir(parents=True, exist_ok=True)
out.write_text("\n".join(L) + "\n", encoding="utf-8")
print(len(L), "commands")
