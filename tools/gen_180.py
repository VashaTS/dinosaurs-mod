#!/usr/bin/env python3
"""1.8.0 assets and data: Dilophosaurus, Pachycephalosaurus, Therizinosaurus, Quetzalcoatlus, Venom Sac, Therizinosaurus Claw,
Claw Scythe, Flying Saddle I-III, Venom Arrows.

Run from the repository root:  python3 tools/gen_180.py <fmt>
  fmt = 26   (26.x: recipe/, loot_table/, tags/item/, items/*.json item model definitions)
        1211 (1.21.1: recipe/, loot_table/, tags/item/, {"item": ...} ingredients, models/item only)
        1201 (1.20.1: recipes/, loot_tables/, tags/items/, advancements/, models/item only)
Entity models / textures / spawn egg textures come from tools/gen_assets.py (SPECIES). Loot tables are derived from this
branch's own Triceratops / Stegosaurus / Velociraptor / Pteranodon tables so the format always matches the branch.
"""
import copy, json, os, random, sys
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import gen_items
from gen_items import Canvas, bezier, shade

FMT = sys.argv[1] if len(sys.argv) > 1 else "26"
RES = os.path.join(ROOT, "src/main/resources")
ASSETS = os.path.join(RES, "assets/dinosaurs")
DATA = os.path.join(RES, "data")
ITEM_TEX = os.path.join(ASSETS, "textures/item")
ENTITY_TEX = os.path.join(ASSETS, "textures/entity")

def write_json(path, obj, indent=2):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=indent, ensure_ascii=False)
        f.write("\n")

# ------------------------------------------------------------------------------------------- item textures
def venom_sac():
    c = Canvas(); rng = random.Random("venom_sac")
    c.fill(Canvas.ellipse(8.0, 9.5, 5.2, 5.0), (112, 186, 64), rng, outline=0.45)
    c.fill(Canvas.ellipse(8.0, 3.6, 1.6, 1.8), (96, 70, 52), rng, outline=0.55)        # duct
    for x, y in ((5, 7), (6, 6), (6, 7), (7, 6)):
        c.put(x, y, (206, 246, 150))                                                    # shine
    for x, y in ((9, 10), (10, 11), (7, 12), (10, 8)):
        c.put(x, y, (226, 214, 72))                                                     # yellow venom blotches
    c.put(8, 15, (150, 214, 80))                                                        # drip
    return c

def therizinosaurus_claw():
    c = Canvas(); rng = random.Random("therizino_claw")
    pts = bezier((3.0, 13.5), (4.5, 3.0), (13.5, 2.0), 2.4, 0.6, 16)
    c.fill(c.disc_line(pts), (234, 228, 206), rng, outline=0.58)
    c.fill(c.disc_line(pts[:2]), (122, 94, 66), rng, outline=0.55)                      # root / knuckle
    for x, y in ((5, 8), (5, 7), (6, 5), (7, 4)):
        c.put(x, y, (255, 252, 238))
    return c

def claw_scythe():
    c = Canvas(); rng = random.Random("claw_scythe")
    c.fill(c.disc_line([(4.0, 14.6, 0.95), (11.6, 3.6, 0.95)]), (112, 80, 50), rng, outline=0.6)       # handle
    blade = bezier((11.4, 3.4), (6.0, -0.6), (1.2, 6.2), 2.1, 0.55, 18)
    c.fill(c.disc_line(blade), (234, 228, 210), rng, outline=0.56)                                   # big claw blade
    blade2 = bezier((10.8, 5.6), (7.6, 4.0), (5.4, 8.0), 1.1, 0.5, 12)
    c.fill(c.disc_line(blade2), (214, 206, 182), rng, outline=0.55)                                  # second claw
    c.fill(Canvas.ellipse(11.4, 4.2, 1.5, 1.5), (84, 214, 206), rng, outline=0.5)                    # diamond binding
    for x, y in ((8, 2), (7, 2), (6, 2), (5, 3)):
        c.put(x, y, (255, 252, 240))
    return c

TIER_TRIM = {1: (176, 188, 214), 2: (236, 190, 60), 3: (176, 96, 226)}

def flying_saddle(tier):
    c = gen_items.dinosaur_saddle()
    trim = TIER_TRIM[tier]
    rng = random.Random("flying_saddle_%d" % tier)
    # pommel/crest pixels in the tier colour
    for y, row in enumerate(gen_items.SADDLE):
        for x, ch in enumerate(row):
            if ch == "c":
                c.put(x, y, shade(trim, 1.05 + rng.uniform(-0.05, 0.05)))
    # small membrane wings on both sides of the seat
    wing = (150, 116, 96) if tier == 1 else shade(trim, 0.8)
    for x, y in ((0, 6), (0, 7), (1, 8), (15, 6), (15, 7), (14, 8), (0, 5), (15, 5)):
        c.put(x, y, wing)
    # rocket sparks: one star per tier along the bottom right
    for i in range(tier):
        x = 12 + i if i < 2 else 13
        y = 12 if i < 2 else 10
        c.put(x, y, (255, 236, 140))
    return c

def venom_spit():
    c = Canvas(); rng = random.Random("venom_spit")
    c.fill(Canvas.ellipse(8.0, 8.0, 3.2, 3.2), (126, 200, 70), rng, outline=0.5)
    c.put(7, 7, (214, 250, 160))
    return c

ITEM_TEXTURES = {
    "venom_sac": venom_sac, "therizinosaurus_claw": therizinosaurus_claw, "claw_scythe": claw_scythe,
    "flying_saddle": lambda: flying_saddle(1), "flying_saddle_ii": lambda: flying_saddle(2), "flying_saddle_iii": lambda: flying_saddle(3),
    "venom_spit": venom_spit,
}

def quetz_saddle_overlay(tier):
    """Saddle painted over the Quetzalcoatlus body box (same UV packing as the generated texture)."""
    import gen_assets
    sp = gen_assets.SPECIES["quetzalcoatlus"]
    tw, th = gen_assets.pack(sp["parts"])
    body = sp["parts"][0]["boxes"][0]
    w, h, d = body["s"]; u, v = body["uv"]
    w, h, d = int(w), int(h), int(d)
    img = Image.new("RGBA", (tw, th), (0, 0, 0, 0)); px = img.load()
    rng = random.Random("quetz_saddle_%d" % tier)
    leather, dark, iron = (140, 92, 54), (78, 50, 30), (200, 200, 206)
    trim = TIER_TRIM[tier]
    def put(x, y, col):
        n = rng.randint(-6, 6)
        px[x, y] = tuple(max(0, min(255, k + n)) for k in col) + (255,)
    z0, z1 = d // 2 - 3, d // 2 + 2
    for row in range(z0, z1 + 1):
        for col in range(w):
            colr = leather
            if row in (z0, z1) or col in (0, w - 1):
                colr = trim
            elif 1 <= col <= w - 2 and z0 + 1 <= row <= z1 - 1 and (row + col) % 3 == 0:
                colr = shade(leather, 0.85)
            put(u + d + col, v + row, colr)
    for col in (w // 2 - 1, w // 2):
        put(u + d + col, v + z1, dark)
    for fx in (u, u + d + w):
        for col in range(z0, z1 + 1):
            cc = col if fx == u else d - 1 - col
            put(fx + cc, v + d, trim if col in (z0, z1) else leather)
            put(fx + cc, v + d + 1, leather if col not in (z0, z1) else dark)
        mid = (z0 + z1) // 2
        cc = mid if fx == u else d - 1 - mid
        for row in range(2, h):
            put(fx + cc, v + d + row, dark)
        put(fx + cc, v + d + 3, iron)
    for col in range(w):
        put(u + d + w + col, v + (z0 + z1) // 2, dark)
    return img

# ------------------------------------------------------------------------------------------- item models
NEW_ITEMS = ["venom_sac", "therizinosaurus_claw", "claw_scythe", "flying_saddle", "flying_saddle_ii", "flying_saddle_iii", "venom_spit"]
NEW_DINOS = ["dilophosaurus", "pachycephalosaurus", "therizinosaurus", "quetzalcoatlus"]

def item_models():
    for name in NEW_ITEMS + [d + "_spawn_egg" for d in NEW_DINOS]:
        parent = "minecraft:item/handheld" if name == "claw_scythe" else "minecraft:item/generated"
        write_json(os.path.join(ASSETS, "models/item", name + ".json"), {"parent": parent, "textures": {"layer0": "dinosaurs:item/" + name}})
        if FMT == "26":
            write_json(os.path.join(ASSETS, "items", name + ".json"), {"model": {"type": "minecraft:model", "model": "dinosaurs:item/" + name}})

# ------------------------------------------------------------------------------------------- xaero minimap icons
XAERO = {"dilophosaurus": (0.8, 0), "pachycephalosaurus": (0.8, 0), "therizinosaurus": (0.9, 0), "quetzalcoatlus": (0.7, 35)}

def xaero():
    for name, (scale, rot) in XAERO.items():
        write_json(os.path.join(RES, "assets/xaerominimap/entity/icon/definition/dinosaurs", name + ".json"), {
            "variants": {"default": "model:0"},
            "modelConfigs": [{"baseScale": scale, "rotationY": rot, "rotationX": 0,
                              "modelMainPartFieldAliases": ["net.vsh33.dinosaurs.client.DinoModel;head"],
                              "modelPartsFields": [], "renderingFullModel": False, "modelPartsRotationReset": True, "layersAllowed": False}]})

# ------------------------------------------------------------------------------------------- data
def d(*parts):
    return os.path.join(DATA, *parts)

RECIPE_DIR = "recipes" if FMT == "1201" else "recipe"
LOOT_DIR = "loot_tables" if FMT == "1201" else "loot_table"
TAG_ITEM_DIR = "items" if FMT == "1201" else "item"
ADV_DIR = "advancements" if FMT == "1201" else "advancement"

def ing(item):
    if isinstance(item, dict):
        return item
    return item if FMT == "26" else {"item": item}

def rocket(n):
    return {"fabric:type": "dinosaurs:firework_rocket", "flight_duration": n}

def result(item, count=1, components=None):
    if FMT == "1201":
        r = {"item": item}
    else:
        r = {"id": item}
    if count != 1:
        r["count"] = count
    if components:
        r["components"] = components
    return r

def shaped(name, category, pattern, key, res):
    r = {"type": "minecraft:crafting_shaped", "category": category, "key": {k: ing(v) for k, v in key.items()}, "pattern": pattern, "result": res}
    write_json(d("dinosaurs", RECIPE_DIR, name + ".json"), r)

def advancement(name, category, unlock_item):
    tpl = json.load(open(d("dinosaurs", ADV_DIR, "recipes/equipment/dinosaur_claw.json")))
    s = json.dumps(tpl).replace("dinosaurs:dinosaur_claw", "dinosaurs:" + name).replace("dinosaurs:raptor_claw", unlock_item)
    write_json(d("dinosaurs", ADV_DIR, "recipes", category, name + ".json"), json.loads(s))

VENOM_COLOR = 0x7FBF3F

def recipes():
    shaped("claw_scythe", "equipment", ["CCD", " S ", " S "],
           {"C": "dinosaurs:therizinosaurus_claw", "D": "minecraft:diamond", "S": "minecraft:stick"}, result("dinosaurs:claw_scythe"))
    advancement("claw_scythe", "equipment", "dinosaurs:therizinosaurus_claw")
    shaped("flying_saddle", "misc", ["RMR", "MSM", "RMR"],
           {"R": rocket(1), "M": "minecraft:phantom_membrane", "S": "dinosaurs:dinosaur_saddle"}, result("dinosaurs:flying_saddle"))
    advancement("flying_saddle", "misc", "dinosaurs:dinosaur_saddle")
    shaped("flying_saddle_ii", "misc", [" R ", "RSR", " R "], {"R": rocket(2), "S": "dinosaurs:flying_saddle"}, result("dinosaurs:flying_saddle_ii"))
    advancement("flying_saddle_ii", "misc", "dinosaurs:flying_saddle")
    shaped("flying_saddle_iii", "misc", [" R ", "RSR", " R "], {"R": rocket(3), "S": "dinosaurs:flying_saddle_ii"}, result("dinosaurs:flying_saddle_iii"))
    advancement("flying_saddle_iii", "misc", "dinosaurs:flying_saddle_ii")
    effects = [{"id": "minecraft:poison", "duration": 800}, {"id": "minecraft:blindness", "duration": 480}]
    if FMT == "26":
        comps = {"minecraft:potion_contents": {"custom_color": VENOM_COLOR, "custom_effects": effects, "custom_name": "dinosaurs_venom"}}
        shaped("venom_arrow", "equipment", ["AAA", "AVA", "AAA"], {"A": "minecraft:arrow", "V": "dinosaurs:venom_sac"},
               result("minecraft:tipped_arrow", 8, comps))
    elif FMT == "1211":
        comps = {"minecraft:potion_contents": {"custom_color": VENOM_COLOR, "custom_effects": effects},
                 "minecraft:item_name": json.dumps({"translate": "item.dinosaurs.venom_arrow"})}
        shaped("venom_arrow", "equipment", ["AAA", "AVA", "AAA"], {"A": "minecraft:arrow", "V": "dinosaurs:venom_sac"},
               result("minecraft:tipped_arrow", 8, comps))
    else:
        # 1.20.1: vanilla shaped results cannot carry NBT; dinosaurs:venom_arrow is a shaped recipe whose result is
        # replaced in code (ModItems.venomArrows(8)).
        r = {"type": "dinosaurs:venom_arrow", "category": "equipment", "key": {"A": ing("minecraft:arrow"), "V": ing("dinosaurs:venom_sac")},
             "pattern": ["AAA", "AVA", "AAA"], "result": result("minecraft:tipped_arrow", 8)}
        write_json(d("dinosaurs", RECIPE_DIR, "venom_arrow.json"), r)
    advancement("venom_arrow", "equipment", "dinosaurs:venom_sac")

def tags():
    for tag, values in ((("minecraft", "swords"), ["dinosaurs:claw_scythe"]), (("dinosaurs", "repairs_claw_scythe"), ["dinosaurs:therizinosaurus_claw"])):
        path = d(tag[0], "tags", TAG_ITEM_DIR, tag[1] + ".json")
        cur = json.load(open(path)) if os.path.exists(path) else {"replace": False, "values": []}
        for v in values:
            if v not in cur["values"]:
                cur["values"].append(v)
        write_json(path, cur)

def load_loot(name):
    return json.load(open(d("dinosaurs", LOOT_DIR, "entities", name + ".json")))

def set_seq(t, name):
    if "random_sequence" in t:
        t["random_sequence"] = "dinosaurs:entities/" + name

def retune_chance(pool, unenchanted, per_level):
    """Rewrites the killed-by-player chance condition of a trophy pool (format of this branch)."""
    s = json.dumps(pool)
    obj = json.loads(s)
    def walk(o):
        if isinstance(o, dict):
            if o.get("type") == "minecraft:random_chance_with_enchanted_bonus" or o.get("condition") == "minecraft:random_chance_with_enchanted_bonus":
                o["unenchanted_chance"] = unenchanted
                o["enchanted_chance"] = {"type": "minecraft:linear", "base": round(unenchanted + per_level, 4), "per_level_above_first": per_level}
            if o.get("condition") == "minecraft:random_chance_with_looting":
                o["chance"] = unenchanted
                o["looting_multiplier"] = per_level
            for v in o.values():
                walk(v)
        elif isinstance(o, list):
            for v in o:
                walk(v)
    walk(obj)
    return obj

def trophy_pool(item, unenchanted, per_level):
    tri = load_loot("triceratops")
    pool = copy.deepcopy(tri["pools"][2])
    pool = json.loads(json.dumps(pool).replace("dinosaurs:triceratops_horn", item))
    return retune_chance(pool, unenchanted, per_level)

def loot():
    # Therizinosaurus = Triceratops (Dinosaur Bones, bone meal) with the claw instead of the horn: 25%, +10% per Looting level.
    t = load_loot("triceratops")
    t["pools"][2] = trophy_pool("dinosaurs:therizinosaurus_claw", 0.25, 0.1)
    set_seq(t, "therizinosaurus")
    write_json(d("dinosaurs", LOOT_DIR, "entities/therizinosaurus.json"), t)
    # Pachycephalosaurus = Stegosaurus (Dinosaur Bones, bone meal).
    t = load_loot("stegosaurus"); set_seq(t, "pachycephalosaurus")
    write_json(d("dinosaurs", LOOT_DIR, "entities/pachycephalosaurus.json"), t)
    # Dilophosaurus = bones like the Velociraptor + Venom Sac (killed by a player: 35%, +10% per Looting level).
    t = load_loot("velociraptor")
    t["pools"] = [t["pools"][0], trophy_pool("dinosaurs:venom_sac", 0.35, 0.1)]
    set_seq(t, "dilophosaurus")
    write_json(d("dinosaurs", LOOT_DIR, "entities/dilophosaurus.json"), t)
    # Quetzalcoatlus = Pteranodon bones, 1-3.
    t = load_loot("pteranodon")
    s = json.dumps(t)
    t = json.loads(s.replace('"min": 0, "max": 2', '"min": 1, "max": 3').replace('"min": 0.0, "max": 2.0', '"min": 1.0, "max": 3.0'))
    set_seq(t, "quetzalcoatlus")
    write_json(d("dinosaurs", LOOT_DIR, "entities/quetzalcoatlus.json"), t)

# ------------------------------------------------------------------------------------------- lang
EN = {
    "entity.dinosaurs.dilophosaurus": "Dilophosaurus",
    "entity.dinosaurs.pachycephalosaurus": "Pachycephalosaurus",
    "entity.dinosaurs.therizinosaurus": "Therizinosaurus",
    "entity.dinosaurs.quetzalcoatlus": "Quetzalcoatlus",
    "entity.dinosaurs.venom_spit": "Venom Spit",
    "item.dinosaurs.dilophosaurus_spawn_egg": "Dilophosaurus Spawn Egg",
    "item.dinosaurs.pachycephalosaurus_spawn_egg": "Pachycephalosaurus Spawn Egg",
    "item.dinosaurs.therizinosaurus_spawn_egg": "Therizinosaurus Spawn Egg",
    "item.dinosaurs.quetzalcoatlus_spawn_egg": "Quetzalcoatlus Spawn Egg",
    "item.dinosaurs.venom_sac": "Venom Sac",
    "item.dinosaurs.venom_sac.desc": "Dilophosaurus trophy. 8 arrows around it make Venom Arrows",
    "item.dinosaurs.venom_spit": "Venom Spit",
    "item.dinosaurs.venom_arrow": "Venom Arrow",
    "item.minecraft.tipped_arrow.effect.dinosaurs_venom": "Venom Arrow",
    "item.dinosaurs.therizinosaurus_claw": "Therizinosaurus Claw",
    "item.dinosaurs.therizinosaurus_claw.desc": "Therizinosaurus trophy. Crafts and repairs the Claw Scythe",
    "item.dinosaurs.claw_scythe": "Claw Scythe",
    "item.dinosaurs.claw_scythe.desc": "Longer reach; every hit sweeps the mobs around the target",
    "item.dinosaurs.claw_scythe.desc2": "Sword enchantments; Sweeping Edge makes the sweep stronger",
    "item.dinosaurs.flying_saddle": "Flying Saddle",
    "item.dinosaurs.flying_saddle_ii": "Flying Saddle II",
    "item.dinosaurs.flying_saddle_iii": "Flying Saddle III",
    "item.dinosaurs.flying_saddle.tier": "Tier %s: %s blocks/s",
    "item.dinosaurs.flying_saddle.tier.1": "I",
    "item.dinosaurs.flying_saddle.tier.2": "II",
    "item.dinosaurs.flying_saddle.tier.3": "III",
    "item.dinosaurs.flying_saddle.desc": "Use on your tamed Quetzalcoatlus to fly it",
    "message.dinosaurs.quetzalcoatlus.need_amulet": "Only someone carrying the Amulet of Dino Protection can tame a Quetzalcoatlus",
    "message.dinosaurs.quetzalcoatlus.tamed": "The Quetzalcoatlus trusts you now!",
    "message.dinosaurs.quetzalcoatlus.tame_first": "Tame it first: feed it fish while carrying the amulet",
    "message.dinosaurs.quetzalcoatlus.not_yours": "This Quetzalcoatlus belongs to someone else",
    "message.dinosaurs.quetzalcoatlus.need_saddle": "Put a Flying Saddle on it to fly",
    "book.dinosaurs.title.flying_saddle": "Flying Saddles",
    "book.dinosaurs.dino.dilophosaurus": "Hostile. Spreads its frill and spits venom from up to 12 blocks: Poison and Blindness. Bites up close.",
    "book.dinosaurs.habitat.dilophosaurus": "Jungle, Sparse Jungle and Swamp. Alone or in pairs. Not on Peaceful.",
    "book.dinosaurs.dino.pachycephalosaurus": "Neutral. Hit one and the herd lowers their domed heads and charges: the headbutt throws you far back and up.",
    "book.dinosaurs.habitat.pachycephalosaurus": "Savanna, Meadow and Cherry Grove. Herds of 2-4 on grass, in bright light.",
    "book.dinosaurs.dino.therizinosaurus": "Neutral giant with huge scythe claws. Calm until hit, then slashes very hard.",
    "book.dinosaurs.habitat.therizinosaurus": "Flower Forest, Cherry Grove and Bamboo Jungle. Alone or in pairs, rare.",
    "book.dinosaurs.dino.quetzalcoatlus": "Peaceful giant pterosaur. Tame it with fish while carrying the amulet, saddle it with a Flying Saddle and fly.",
    "book.dinosaurs.habitat.quetzalcoatlus": "Savanna Plateau, Windswept Savanna and all Badlands. 1-2 under open sky.",
    "book.dinosaurs.item.claw_scythe": "Reach 4.25 (sword: 3). Every hit also cuts the mobs around the target. Sword enchantments; Sweeping Edge adds to the sweep.",
    "book.dinosaurs.item.flying_saddle": "On a tamed Quetzalcoatlus: W/S fly where you look, Jump up, Sprint down; it hovers when idle. No stamina, no fall damage. I: 9, II: 13, III: 17 blocks/s. Tier III is made with duration-3 rockets.",
    "book.dinosaurs.item.venom_sac": "35% of Dilophosaurus killed by a player drop one, more with Looting. 8 arrows around it: 8 Venom Arrows (Poison and Blindness).",
    "book.dinosaurs.item.therizinosaurus_claw": "25% of Therizinosaurus killed by a player drop one, more with Looting. Two make a Claw Scythe; it also repairs it.",
}
PL = {
    "entity.dinosaurs.dilophosaurus": "Dilofozaur",
    "entity.dinosaurs.pachycephalosaurus": "Pachycefalozaur",
    "entity.dinosaurs.therizinosaurus": "Terizinozaur",
    "entity.dinosaurs.quetzalcoatlus": "Quetzalcoatlus",
    "entity.dinosaurs.venom_spit": "Jadowita ślina",
    "item.dinosaurs.dilophosaurus_spawn_egg": "Jajo przywołania: Dilofozaur",
    "item.dinosaurs.pachycephalosaurus_spawn_egg": "Jajo przywołania: Pachycefalozaur",
    "item.dinosaurs.therizinosaurus_spawn_egg": "Jajo przywołania: Terizinozaur",
    "item.dinosaurs.quetzalcoatlus_spawn_egg": "Jajo przywołania: Quetzalcoatlus",
    "item.dinosaurs.venom_sac": "Gruczoł jadowy",
    "item.dinosaurs.venom_sac.desc": "Trofeum z dilofozaura. Otocz go 8 strzałami, by zrobić jadowite strzały",
    "item.dinosaurs.venom_spit": "Jadowita ślina",
    "item.dinosaurs.venom_arrow": "Jadowita strzała",
    "item.minecraft.tipped_arrow.effect.dinosaurs_venom": "Jadowita strzała",
    "item.dinosaurs.therizinosaurus_claw": "Pazur terizinozaura",
    "item.dinosaurs.therizinosaurus_claw.desc": "Trofeum z terizinozaura. Do wytworzenia i naprawy kosy z pazurów",
    "item.dinosaurs.claw_scythe": "Kosa z pazurów",
    "item.dinosaurs.claw_scythe.desc": "Dłuższy zasięg; każdy cios tnie też moby wokół celu",
    "item.dinosaurs.claw_scythe.desc2": "Zaklęcia miecza; Szerokie ostrze wzmacnia cięcie",
    "item.dinosaurs.flying_saddle": "Latające siodło",
    "item.dinosaurs.flying_saddle_ii": "Latające siodło II",
    "item.dinosaurs.flying_saddle_iii": "Latające siodło III",
    "item.dinosaurs.flying_saddle.tier": "Poziom %s: %s bloków/s",
    "item.dinosaurs.flying_saddle.tier.1": "I",
    "item.dinosaurs.flying_saddle.tier.2": "II",
    "item.dinosaurs.flying_saddle.tier.3": "III",
    "item.dinosaurs.flying_saddle.desc": "Użyj na oswojonym quetzalcoatlusie, by na nim latać",
    "message.dinosaurs.quetzalcoatlus.need_amulet": "Quetzalcoatlusa oswoi tylko ktoś z amuletem ochrony przed dinozaurami",
    "message.dinosaurs.quetzalcoatlus.tamed": "Quetzalcoatlus ci zaufał!",
    "message.dinosaurs.quetzalcoatlus.tame_first": "Najpierw go oswój: karm rybami, mając amulet",
    "message.dinosaurs.quetzalcoatlus.not_yours": "Ten quetzalcoatlus należy do kogoś innego",
    "message.dinosaurs.quetzalcoatlus.need_saddle": "Załóż mu latające siodło, by latać",
    "book.dinosaurs.title.flying_saddle": "Latające siodła",
    "book.dinosaurs.dino.dilophosaurus": "Wrogi. Rozkłada kryzę i pluje jadem z 12 bloków: trucizna i ślepota. Z bliska gryzie.",
    "book.dinosaurs.habitat.dilophosaurus": "Dżungla, Rzadka dżungla i Bagno. Pojedynczo lub w parach. Nie na poziomie Pokojowym.",
    "book.dinosaurs.dino.pachycephalosaurus": "Neutralny. Uderz jednego, a stado pochyla kopulaste głowy i szarżuje: cios głową odrzuca daleko i w górę.",
    "book.dinosaurs.habitat.pachycephalosaurus": "Sawanna, Łąka i Wiśniowy gaj. Stada po 2-4 na trawie, w jasnym miejscu.",
    "book.dinosaurs.dino.therizinosaurus": "Neutralny olbrzym z wielkimi pazurami jak kosy. Spokojny, dopóki go nie uderzysz, wtedy tnie bardzo mocno.",
    "book.dinosaurs.habitat.therizinosaurus": "Kwiecisty las, Wiśniowy gaj i Bambusowa dżungla. Pojedynczo lub w parach, rzadko.",
    "book.dinosaurs.dino.quetzalcoatlus": "Pokojowy olbrzymi pterozaur. Oswój go rybami, mając amulet, załóż latające siodło i leć.",
    "book.dinosaurs.habitat.quetzalcoatlus": "Płaskowyż sawanny, Wyżynna sawanna i wszystkie badlandy. 1-2 pod otwartym niebem.",
    "book.dinosaurs.settings.legend": "Zielony: włączony, czerwony: nie.",
    "book.dinosaurs.item.claw_scythe": "Zasięg 4,25 (miecz: 3). Każdy cios tnie też moby wokół celu. Zaklęcia miecza; Szerokie ostrze wzmacnia cięcie.",
    "book.dinosaurs.item.flying_saddle": "Na oswojonym quetzalcoatlusie: W/S lot tam, gdzie patrzysz, skok w górę, sprint w dół; bez ruchu wisi w miejscu. Bez staminy i obrażeń od upadku. I: 9, II: 13, III: 17 bloków/s. Poziom III wymaga rakiet o czasie lotu 3.",
    "book.dinosaurs.item.venom_sac": "Wypada z 35% dilofozaurów zabitych przez gracza, więcej z Grabieżą. 8 strzał wokół niego: 8 jadowitych strzał (trucizna i ślepota).",
    "book.dinosaurs.item.therizinosaurus_claw": "Wypada z 25% terizinozaurów zabitych przez gracza, więcej z Grabieżą. Z dwóch powstaje kosa z pazurów; naprawia ją.",
}
MODMENU_EN = ("Adds well-known dinosaurs as new mobs. Each species spawns in its own biomes; carnivores are hostile, herbivores are passive or neutral. "
              "Craft an Amulet of Dino Protection, a saddle to ride a Triceratops, a T-Rex Skull Helmet and its Dragon Skull upgrade, a Dinosaur Bone Bow, "
              "Dinosaur Armor, the Dinosaur Claw gauntlet, the sweeping Claw Scythe, Venom Arrows and a Dino Collar that makes a T-Rex your companion. "
              "Tame a Quetzalcoatlus and fly it with a Flying Saddle.")
MODMENU_PL = ("Dodaje znane dinozaury jako nowe moby. Każdy gatunek pojawia się w swoich biomach; mięsożercy są wrodzy, roślinożercy pokojowi lub neutralni. "
              "Wytwórz amulet ochrony przed dinozaurami, siodło, by jeździć na triceratopsie, hełm z czaszki tyranozaura i jego smocze ulepszenie, łuk z kości dinozaura, "
              "dinozaurową zbroję, szponiastą rękawicę (dinozaurowy pazur), tnącą kosę z pazurów, jadowite strzały i obrożę, z którą tyranozaur zostaje twoim towarzyszem. "
              "Oswój quetzalcoatlusa i lataj na nim z latającym siodłem.")
DAYLIGHT_EN = "When OFF, T-Rex, Velociraptor, Spinosaurus, Megalodon and Dilophosaurus only spawn at night, in darkness (light level 7 or less)."
DAYLIGHT_PL = "Gdy WYŁĄCZONE, tyranozaur, welociraptor, spinozaur, megalodon i dilofozaur pojawiają się tylko w nocy, w ciemności (poziom światła 7 lub mniej)."

def lang():
    for code, table, mm, dl in (("en_us", EN, MODMENU_EN, DAYLIGHT_EN), ("pl_pl", PL, MODMENU_PL, DAYLIGHT_PL)):
        path = os.path.join(ASSETS, "lang", code + ".json")
        cur = json.load(open(path, encoding="utf-8"))
        cur.update(table)
        if "modmenu.descriptionTranslation.dinosaurs" in cur:
            cur["modmenu.descriptionTranslation.dinosaurs"] = mm
        if "config.dinosaurs.hostile_daylight.tooltip" in cur:
            cur["config.dinosaurs.hostile_daylight.tooltip"] = dl
        write_json(path, cur)

def main():
    os.makedirs(ITEM_TEX, exist_ok=True)
    for name, fn in ITEM_TEXTURES.items():
        fn().save(os.path.join(ITEM_TEX, name + ".png"))
    for tier in (1, 2, 3):
        quetz_saddle_overlay(tier).save(os.path.join(ENTITY_TEX, "quetzalcoatlus_saddle_%d.png" % tier))
    item_models(); xaero(); recipes(); tags(); loot(); lang()
    if "--preview" in sys.argv:
        names = list(ITEM_TEXTURES) + [n + "_spawn_egg" for n in NEW_DINOS]
        sheet = Image.new("RGBA", (len(names) * 144, 144), (60, 60, 60, 255))
        for i, name in enumerate(names):
            im = Image.open(os.path.join(ITEM_TEX, name + ".png")).resize((128, 128), Image.NEAREST)
            sheet.alpha_composite(im, (i * 144 + 8, 8))
        sheet.save("/workspace/dino-180/items_preview.png")
    print("ok", FMT)

if __name__ == "__main__":
    main()
