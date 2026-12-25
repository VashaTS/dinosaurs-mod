#!/usr/bin/env python3
"""Generates lang files, loot tables, item models, recipes, advancements and Trinkets data."""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from book_lang import BOOK_LANG
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src/main/resources/assets/dinosaurs")
D = os.path.join(ROOT, "src/main/resources/data/dinosaurs")

MOBS = {  # id: (English, Polish, bones min, bones max, bone meal max)
    "t_rex": ("Tyrannosaurus Rex", "Tyranozaur", 4, 8, 3),
    "velociraptor": ("Velociraptor", "Welociraptor", 0, 2, 0),
    "spinosaurus": ("Spinosaurus", "Spinozaur", 4, 7, 2),
    "triceratops": ("Triceratops", "Triceratops", 2, 5, 1),
    "stegosaurus": ("Stegosaurus", "Stegozaur", 2, 5, 1),
    "ankylosaurus": ("Ankylosaurus", "Ankylozaur", 2, 5, 1),
    "brachiosaurus": ("Brachiosaurus", "Brachiozaur", 5, 9, 3),
    "parasaurolophus": ("Parasaurolophus", "Parazaurolof", 1, 3, 0),
    "megalodon": ("Megalodon", "Megalodon", 3, 6, 2),
    "pteranodon": ("Pteranodon", "Pteranodon", 0, 2, 0),
}

def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False); f.write("\n")

def item_entry(name, lo, hi, modifier_key):
    # 26.3+: "modifier": [{"type": ...}]   26.2: "functions": [{"function": ...}]
    tkey = "type" if modifier_key == "modifier" else "function"
    return {"type": "minecraft:item", "name": name, modifier_key: [
        {tkey: "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
        {tkey: "minecraft:enchanted_count_increase", "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}, "enchantment": "minecraft:looting"},
    ]}

# Unique drops: mob -> (item, min, max). Count is uniform(min, max) + up to 1 per Looting level.
DROPS = {
    "t_rex": ("t_rex_tooth", 1, 2),
    "velociraptor": ("raptor_claw", 0, 1),
    "megalodon": ("megalodon_tooth", 1, 3),
    "brachiosaurus": ("brachiosaurus_hide", 1, 3),
    "parasaurolophus": ("parasaurolophus_crest", 0, 1),
}

# Rare drops (killed by a player only): mob -> (item, chance without Looting, chance with Looting I, + per extra level).
# T-Rex Skull: 20% normally; Looting I/II/III: 30/40/50%.
RARE_DROPS = {
    "t_rex": ("t_rex_skull", 0.20, 0.30, 0.10),
}

# Dinosaur Armor pieces with trimmed item models (1.7.2), and the vanilla trim materials in vanilla's order.
TRIMMED_PIECES = {"dinosaur_chestplate": "chestplate", "dinosaur_leggings": "leggings", "dinosaur_boots": "boots"}
TRIM_MATERIALS = ["quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst", "resin"]

# Items with a hand-made 3D model (written by gen_skull.py), not a flat item/generated one.
CUSTOM_MODELS = {"t_rex_skull", "t_rex_skull_helmet", "dinosaur_bone_bow"}
# Worn on the fist: flat icon in the GUI, on the ground and in item frames, the 3D gauntlet (tools/gen_claw.py) in the hands.
WORN_ON_FIST = {"dinosaur_claw"}

# Large dinosaurs drop Dinosaur Bones (min, max; + up to 1 per Looting level) instead of vanilla bones.
# Velociraptor and Pteranodon keep vanilla bones; the Megalodon is a shark (a cartilage skeleton) and keeps vanilla bones too.
DINO_BONES = {
    "t_rex": (2, 4), "spinosaurus": (2, 4), "brachiosaurus": (2, 5), "triceratops": (1, 3),
    "stegosaurus": (1, 3), "ankylosaurus": (1, 3), "parasaurolophus": (1, 2),
}

def bow_item_definition():
    """Like vanilla items/bow.json; use_duration scaled to the 15-tick draw (1/15 per tick)."""
    m = lambda name: {"type": "minecraft:model", "model": f"dinosaurs:item/{name}"}
    return {"model": {"type": "minecraft:condition", "property": "minecraft:using_item",
                      "on_false": m("dinosaur_bone_bow"),
                      "on_true": {"type": "minecraft:range_dispatch", "property": "minecraft:use_duration", "scale": round(1 / 15, 6),
                                  "entries": [{"threshold": 0.65, "model": m("dinosaur_bone_bow_pulling_1")},
                                              {"threshold": 0.9, "model": m("dinosaur_bone_bow_pulling_2")}],
                                  "fallback": m("dinosaur_bone_bow_pulling_0")}}}

def rare_pool(item, base, looting, per_level, modifier_key):
    chance = {"enchanted_chance": {"type": "minecraft:linear", "base": looting, "per_level_above_first": per_level},
              "enchantment": "minecraft:looting", "unenchanted_chance": base}
    entries = [{"type": "minecraft:item", "name": f"dinosaurs:{item}"}]
    if modifier_key == "modifier":  # 26.3: one "condition" object
        return {"rolls": 1, "condition": {"type": "minecraft:all_of", "terms": [
            {"type": "minecraft:killed_by_player"}, {"type": "minecraft:random_chance_with_enchanted_bonus", **chance}]}, "entries": entries}
    return {"rolls": 1, "conditions": [  # 26.2: list of "conditions"
        {"condition": "minecraft:killed_by_player"}, {"condition": "minecraft:random_chance_with_enchanted_bonus", **chance}], "entries": entries}

ITEMS = {  # id: (English, Polish)
    "t_rex_tooth": ("T-Rex Tooth", "Ząb tyranozaura"),
    "raptor_claw": ("Raptor Claw", "Pazur raptora"),
    "megalodon_tooth": ("Megalodon Tooth", "Ząb megalodona"),
    "amulet_of_dino_protection": ("Amulet of Dino Protection", "Amulet ochrony przed dinozaurami"),
    "brachiosaurus_hide": ("Brachiosaurus Hide", "Skóra brachiozaura"),
    "parasaurolophus_crest": ("Parasaurolophus Crest", "Grzebień parazaurolofa"),
    "dinosaur_saddle": ("Dinosaur Saddle", "Siodło na dinozaura"),
    "dino_collar": ("Dino Collar", "Obroża na dinozaura"),
    "guide_book": ("Dinosaur Field Guide", "Przewodnik po dinozaurach"),
    "t_rex_skull": ("T-Rex Skull", "Czaszka tyranozaura"),
    "t_rex_skull_helmet": ("T-Rex Skull Helmet", "Hełm z czaszki tyranozaura"),
    "dinosaur_bones": ("Dinosaur Bones", "Kości dinozaura"),
    "dinosaur_bone_bow": ("Dinosaur Bone Bow", "Łuk z kości dinozaura"),
    "dinosaur_upgrade_smithing_template": ("Dinosaur Upgrade", "Dinozaurowe ulepszenie"),
    "dinosaur_chestplate": ("Dinosaur Chestplate", "Dinozaurowy napierśnik"),
    "dinosaur_leggings": ("Dinosaur Leggings", "Dinozaurowe nogawice"),
    "dinosaur_boots": ("Dinosaur Boots", "Dinozaurowe buty"),
    "dinosaur_claw": ("Dinosaur Claw", "Dinozaurowy pazur"),
    "tab_icon": ("Dinosaurs", "Dinozaury"),
}

EXTRA_LANG = {  # key: (English, Polish)
    "item.dinosaurs.amulet_of_dino_protection.desc": ("Hostile dinosaurs ignore you until you attack them", "Wrogie dinozaury ignorują cię, dopóki ich nie zaatakujesz"),
    "item.dinosaurs.dino_collar.desc": ("Use on a T-Rex while carrying the amulet", "Użyj na tyranozaurze, mając przy sobie amulet"),
    "item.dinosaurs.dino_collar.desc2": ("It will follow you and fight for you", "Będzie za tobą chodził i walczył dla ciebie"),
    "message.dinosaurs.dino_collar.need_amulet": (
        "You need the Amulet of Dino Protection to collar a T-Rex", "Potrzebujesz amuletu ochrony przed dinozaurami, by założyć obrożę"),
    "message.dinosaurs.dino_collar.collared": ("The T-Rex is yours now!", "Ten tyranozaur jest teraz twój!"),
    "message.dinosaurs.dino_collar.has_owner": ("This T-Rex already has an owner", "Ten tyranozaur ma już właściciela"),
    "message.dinosaurs.dino_collar.already_yours": ("This T-Rex already wears your collar", "Ten tyranozaur nosi już twoją obrożę"),
    "message.dinosaurs.dino_collar.sit": ("T-Rex: sit and stay", "Tyranozaur: siad i zostań"),
    "message.dinosaurs.dino_collar.follow": ("T-Rex: follow me", "Tyranozaur: za mną"),
    "item.dinosaurs.dinosaur_saddle.desc": ("Use on a Triceratops to ride it", "Użyj na triceratopsie, aby na nim jeździć"),
    "item.dinosaurs.t_rex_skull.desc": ("Rare T. rex trophy. Place it, or craft a helmet", "Rzadkie trofeum z tyranozaura. Postaw ją albo zrób hełm"),
    "item.dinosaurs.t_rex_skull.desc2": ("Floor or wall, like a Dragon Head", "Na ziemi lub na ścianie, jak smocza głowa"),
    "block.dinosaurs.t_rex_skull": ("T-Rex Skull", "Czaszka tyranozaura"),
    "block.dinosaurs.t_rex_wall_skull": ("T-Rex Skull", "Czaszka tyranozaura"),
    "item.dinosaurs.dinosaur_bones.desc": ("From large dinosaurs. Bone bow, or 4 bone meal", "Z dużych dinozaurów. Na łuk lub 4 mączki kostne"),
    "item.dinosaurs.dinosaur_bone_bow.desc": ("Draws faster, hits harder. Infinity + Mending OK", "Szybciej naciąga, mocniej bije. Nieskończoność + Naprawa"),
    "item.dinosaurs.t_rex_skull_helmet.desc": ("Stronger than netherite. Fire resistant", "Mocniejszy niż netheryt. Odporny na ogień"),
    "item.dinosaurs.dinosaur_claw.desc": ("Clawed gauntlet: hits hard, shorter reach", "Szponiasta rękawica: mocny cios, krótszy zasięg"),
    "item.dinosaurs.dinosaur_armor.desc": ("Stronger than netherite. Fire resistant", "Mocniejsza niż netheryt. Odporna na ogień"),
    "item.dinosaurs.smithing_template.dinosaur_upgrade.applies_to": ("Netherite Armor", "Netherytowa zbroja"),
    "item.dinosaurs.smithing_template.dinosaur_upgrade.ingredients": ("Dinosaur Trophies", "Trofea z dinozaurów"),
    "item.dinosaurs.smithing_template.dinosaur_upgrade.base_slot_description": (
        "Add a netherite chestplate, leggings or boots", "Dodaj netherytowy napierśnik, nogawice lub buty"),
    "item.dinosaurs.smithing_template.dinosaur_upgrade.additions_slot_description": (
        "Add Megalodon Tooth, Parasaurolophus Crest or Raptor Claw", "Dodaj ząb megalodona, grzebień parazaurolofa lub pazur raptora"),
    "config.dinosaurs.title": ("Dinosaurs", "Dinozaury"),
    "config.dinosaurs.category.spawning": ("Spawning", "Pojawianie się"),
    "config.dinosaurs.hostile_daylight": ("Hostile dinosaurs spawn in daylight", "Wrogie dinozaury pojawiają się za dnia"),
    "config.dinosaurs.hostile_daylight.tooltip": (
        "When OFF, T-Rex, Velociraptor, Spinosaurus and Megalodon only spawn at night, in darkness (light level 7 or less).",
        "Gdy WYŁĄCZONE, tyranozaur, welociraptor, spinozaur i megalodon pojawiają się tylko w nocy, w ciemności (poziom światła 7 lub mniej)."),
    "config.dinosaurs.spawn": ("Spawn: %s", "Pojawianie się: %s"),
    "config.dinosaurs.category.frequency": ("Spawn frequency", "Częstotliwość pojawiania"),
    "config.dinosaurs.frequency": ("All dinosaurs: %", "Wszystkie dinozaury: %"),
    "config.dinosaurs.frequency.tooltip": (
        "Multiplies every species' spawn weight (100% = default, 200% = twice as common, 0% = no natural spawns). Applies after re-joining the world or restarting the server.",
        "Mnoży wagę pojawiania każdego gatunku (100% = domyślnie, 200% = dwa razy częściej, 0% = brak naturalnego pojawiania). Działa po ponownym wejściu do świata lub restarcie serwera."),
    "config.dinosaurs.weight": ("Weight: %s", "Waga: %s"),
    "config.dinosaurs.weight.tooltip": (
        "How often this dinosaur spawns in its biomes, compared with other mobs there (cow, sheep, pig: 10-12; default %s; 0 = never). Applies after re-joining the world or restarting the server.",
        "Jak często ten dinozaur pojawia się w swoich biomach w porównaniu z innymi mobami (krowa, owca, świnia: 10-12; domyślnie %s; 0 = nigdy). Działa po ponownym wejściu do świata lub restarcie serwera."),
    "config.dinosaurs.restart_note": (
        "Weights apply after re-joining the world (or restarting the server). The on/off switches work at once.",
        "Wagi działają po ponownym wejściu do świata (lub restarcie serwera). Przełączniki wł./wył. działają od razu."),
    "config.dinosaurs.spawn.tooltip": (
        "Natural spawning of this dinosaur. Spawn eggs, spawners and /summon always work.",
        "Naturalne pojawianie się tego dinozaura. Jaja przywołania, spawnery i /summon działają zawsze."),
    "advancements.dinosaurs.amulet.title": ("Dino Whisperer", "Zaklinacz dinozaurów"),
    "advancements.dinosaurs.amulet.description": ("Get an Amulet of Dino Protection", "Zdobądź amulet ochrony przed dinozaurami"),
    "advancements.dinosaurs.collar_t_rex.title": ("Who's a Good Rex?", "Kto tu jest grzecznym rexem?"),
    "advancements.dinosaurs.collar_t_rex.description": ("Put a Dino Collar on a T-Rex", "Załóż obrożę tyranozaurowi"),
    "advancements.dinosaurs.ride_triceratops.title": ("Three Horns, One Rider", "Trzy rogi, jeden jeździec"),
    "advancements.dinosaurs.ride_triceratops.description": ("Ride a saddled Triceratops", "Pojedź na osiodłanym triceratopsie"),
    "modmenu.descriptionTranslation.dinosaurs": (
        "Adds well-known dinosaurs as new mobs. Each species spawns in its own biomes; carnivores are hostile, herbivores are passive or neutral. Craft an Amulet of Dino Protection, a saddle to ride a Triceratops, a T-Rex Skull Helmet, a Dinosaur Bone Bow, Dinosaur Armor, the Dinosaur Claw gauntlet and a Dino Collar that makes a T-Rex your companion.",
        "Dodaje znane dinozaury jako nowe moby. Każdy gatunek pojawia się w swoich biomach; mięsożercy są wrodzy, roślinożercy pokojowi lub neutralni. Wytwórz amulet ochrony przed dinozaurami, siodło, by jeździć na triceratopsie, hełm z czaszki tyranozaura, łuk z kości dinozaura, dinozaurową zbroję, szponiastą rękawicę (dinozaurowy pazur) i obrożę, z którą tyranozaur zostaje twoim towarzyszem."),
}

RECIPES = {
    # Bow in the middle, 3 Dinosaur Bones around it, Netherite Ingot below (no vanilla recipe uses this grid).
    "dinosaur_bone_bow": dict(pattern=[" B ", "BWB", " N "], key={"B": "dinosaurs:dinosaur_bones", "W": "minecraft:bow", "N": "minecraft:netherite_ingot"}, category="equipment", unlock="dinosaurs:dinosaur_bones", keep_components_from="minecraft:bow"),
    "amulet_of_dino_protection": dict(pattern=["SGS", "RTR", " M "], key={"S": "minecraft:string", "G": "minecraft:gold_ingot", "R": "dinosaurs:raptor_claw", "T": "dinosaurs:t_rex_tooth", "M": "dinosaurs:megalodon_tooth"}, category="equipment", unlock="dinosaurs:t_rex_tooth"),
    "dinosaur_saddle": dict(pattern=["HLH", "SCS", " I "], key={"H": "dinosaurs:brachiosaurus_hide", "L": "minecraft:leather", "S": "minecraft:string", "C": "dinosaurs:parasaurolophus_crest", "I": "minecraft:iron_ingot"}, category="equipment", unlock="dinosaurs:brachiosaurus_hide"),
    # Dinosaur Claw gauntlet: Raptor Claw, T-Rex Tooth, Raptor Claw / Netherite Ingot, Dinosaur Bones, Netherite Ingot / stick.
    "dinosaur_claw": dict(pattern=["CTC", "NBN", " S "], key={"C": "dinosaurs:raptor_claw", "T": "dinosaurs:t_rex_tooth", "N": "minecraft:netherite_ingot", "B": "dinosaurs:dinosaur_bones", "S": "minecraft:stick"}, category="equipment", unlock="dinosaurs:raptor_claw"),
    # Dino Collar (1.7.0): 3 T-Rex Teeth / Leather, Dinosaur Bones, Leather / Iron Chain.
    "dino_collar": dict(pattern=["TTT", "LBL", " C "], key={"T": "dinosaurs:t_rex_tooth", "L": "minecraft:leather", "B": "dinosaurs:dinosaur_bones", "C": "minecraft:iron_chain"}, category="equipment", unlock="dinosaurs:t_rex_tooth"),
    # Netherite Upgrade surrounded by 8 Dinosaur Bones -> Dinosaur Upgrade.
    "dinosaur_upgrade_smithing_template": dict(pattern=["BBB", "BTB", "BBB"], key={"B": "dinosaurs:dinosaur_bones", "T": "minecraft:netherite_upgrade_smithing_template"}, category="misc", unlock="dinosaurs:dinosaur_bones"),
    # Duplication like vanilla's (template on top, 7 of the material, the cheap block in the middle): 2 templates.
    "dinosaur_upgrade_smithing_template_duplication": dict(pattern=["BTB", "BCB", "BBB"], key={"B": "dinosaurs:dinosaur_bones", "T": "dinosaurs:dinosaur_upgrade_smithing_template", "C": "minecraft:bone_block"}, category="misc", unlock="dinosaurs:dinosaur_upgrade_smithing_template", result="dinosaurs:dinosaur_upgrade_smithing_template", count=2),
}

# Smithing table: Dinosaur Upgrade + netherite piece + trophy -> dinosaur piece (keeps enchantments, trims, name, damage).
SMITHING = {  # result: (base, addition)
    "dinosaur_chestplate": ("minecraft:netherite_chestplate", "dinosaurs:megalodon_tooth"),
    "dinosaur_leggings": ("minecraft:netherite_leggings", "dinosaurs:parasaurolophus_crest"),
    "dinosaur_boots": ("minecraft:netherite_boots", "dinosaurs:raptor_claw"),
}
ARMOR = list(SMITHING)

def equipment_asset():
    """Worn textures (tools/gen_armor.py): textures/entity/equipment/<layer>/dinosaur.png."""
    return {"layers": {layer: [{"texture": "dinosaurs:dinosaur"}] for layer in ("humanoid", "humanoid_baby", "humanoid_leggings")}}

SHAPELESS = {  # id: (ingredients, result, count, unlock item or #tag[, category])
    "bone_meal_from_dinosaur_bones": (["dinosaurs:dinosaur_bones"], "minecraft:bone_meal", 4, "dinosaurs:dinosaur_bones"),
    "leather_from_brachiosaurus_hide": (["dinosaurs:brachiosaurus_hide"], "minecraft:leather", 2, "dinosaurs:brachiosaurus_hide"),
    # Book + Leather alone is left free for other mods' guide books; the dinosaur trophy makes this one unique.
    "guide_book": (["minecraft:book", "minecraft:leather", "#dinosaurs:guide_book_trophies"], "dinosaurs:guide_book", 1, "#dinosaurs:guide_book_trophies"),
    # No vanilla or other dinosaurs recipe uses skull + leather + netherite ingot (checked by the server game test).
    "t_rex_skull_helmet": (["dinosaurs:t_rex_skull", "minecraft:leather", "minecraft:netherite_ingot"], "dinosaurs:t_rex_skull_helmet", 1, "dinosaurs:t_rex_skull", "equipment"),
}

# Any unique dinosaur drop works as the third guide-book ingredient.
TROPHIES = ["dinosaurs:parasaurolophus_crest", "dinosaurs:brachiosaurus_hide", "dinosaurs:raptor_claw", "dinosaurs:t_rex_tooth", "dinosaurs:megalodon_tooth"]

# Xaero's Minimap radar icons (head icons like vanilla mobs; without these Xaero can't find the head of the
# T-Rex, Raptor, Spinosaurus, Brachiosaurus and Parasaurolophus, whose head hangs off the neck, and shows the name).
# Read by Xaero from any resource pack; ignored when Xaero isn't installed. id: (baseScale, rotationY, rotationX)
XAERO_ICONS = {  # long snouts and crests are turned three-quarter so they show; scale evens out the head sizes
    "t_rex": (0.9, 0, 0), "velociraptor": (1.6, 35, 0), "spinosaurus": (0.75, 35, 0), "triceratops": (0.6, 0, 0),
    "stegosaurus": (1.2, 35, 0), "ankylosaurus": (1.1, 0, 0), "brachiosaurus": (1.5, 25, 0), "parasaurolophus": (0.9, 35, 0),
    "megalodon": (0.85, 35, 0), "pteranodon": (0.85, 35, 0),
}

def xaero_icon(mid):
    scale, ry, rx = XAERO_ICONS[mid]
    cfg = {"baseScale": scale, "rotationY": ry, "rotationX": rx,
           # DinoModel.head: the head part (with its jaw, horns, crest...) of every species.
           "modelMainPartFieldAliases": ["net.vsh33.dinosaurs.client.DinoModel;head"],
           "modelPartsFields": [], "renderingFullModel": False, "modelPartsRotationReset": True, "layersAllowed": False}
    return {"variants": {"default": "model:0"}, "modelConfigs": [cfg]}

def riding_predicate(modifier_key):
    if modifier_key == "modifier":  # 26.3
        return {"type": "minecraft:entity_properties", "entity": "this", "predicate": {"minecraft:vehicle": {"minecraft:entity_type": "dinosaurs:triceratops"}}}
    return [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"minecraft:vehicle": {"minecraft:entity_type": "dinosaurs:triceratops"}}}]

def entity_type_predicate(entity_type, modifier_key):
    if modifier_key == "modifier":  # 26.3
        return {"type": "minecraft:entity_properties", "entity": "this", "predicate": {"minecraft:entity_type": entity_type}}
    return [{"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"minecraft:entity_type": entity_type}}]

def data_files(modifier_key):
    rkey = "recipes" if modifier_key == "modifier" else "recipe"
    for rid, (base, addition) in SMITHING.items():
        name = f"{rid}_smithing"
        w(f"{D}/recipe/{name}.json", {"type": "minecraft:smithing_transform", "addition": addition, "base": base,
                                       "result": {"id": f"dinosaurs:{rid}"}, "template": "dinosaurs:dinosaur_upgrade_smithing_template"})
        w(f"{D}/advancement/recipes/equipment/{name}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_template": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "dinosaurs:dinosaur_upgrade_smithing_template"}]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {rkey: f"dinosaurs:{name}"}},
            },
            "requirements": [["has_the_recipe", "has_template"]],
            "rewards": {"recipes": [f"dinosaurs:{name}"]},
        })
    w(f"{D}/tags/item/repairs_dinosaur_armor.json", {"replace": False, "values": ["dinosaurs:dinosaur_bones"]})
    # Dinosaur Claw: a clawed gauntlet that fights like a sword (sweeping, every sword enchantment), repaired with Dinosaur Bones.
    w(f"{D}/tags/item/repairs_dinosaur_claw.json", {"replace": False, "values": ["dinosaurs:dinosaur_bones"]})
    w(os.path.join(ROOT, "src/main/resources/data/minecraft/tags/item/swords.json"), {"replace": False, "values": ["dinosaurs:dinosaur_claw"]})
    for tag, item in (("chest_armor", "dinosaur_chestplate"), ("leg_armor", "dinosaur_leggings"), ("foot_armor", "dinosaur_boots")):
        w(os.path.join(ROOT, f"src/main/resources/data/minecraft/tags/item/{tag}.json"), {"replace": False, "values": [f"dinosaurs:{item}"]})
    w(f"{A}/equipment/dinosaur.json", equipment_asset())
    for mid in MOBS:
        w(os.path.join(ROOT, f"src/main/resources/assets/xaerominimap/entity/icon/definition/dinosaurs/{mid}.json"), xaero_icon(mid))
    for rid, r in RECIPES.items():
        if "keep_components_from" in r:
            # Shaped, but the result keeps the bow's enchantments, name, repair cost and (scaled) damage.
            w(f"{D}/recipe/{rid}.json", {"type": "dinosaurs:crafting_shaped_keep_components", "category": r["category"], "key": r["key"], "pattern": r["pattern"],
                                         "source": r["keep_components_from"], "result": {"id": f"dinosaurs:{rid}"}})
        else:
            res = {"id": r.get("result", f"dinosaurs:{rid}")}
            if r.get("count", 1) != 1:
                res["count"] = r["count"]
            w(f"{D}/recipe/{rid}.json", {"type": "minecraft:crafting_shaped", "category": r["category"], "key": r["key"], "pattern": r["pattern"], "result": res})
        w(f"{D}/advancement/recipes/{'misc' if r['category'] == 'misc' else 'equipment'}/{rid}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_ingredient": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": r["unlock"]}]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {("recipes" if modifier_key == "modifier" else "recipe"): f"dinosaurs:{rid}"}},
            },
            "requirements": [["has_the_recipe", "has_ingredient"]],
            "rewards": {"recipes": [f"dinosaurs:{rid}"]},
        })
    for rid, (ingredients, result, count, unlock, *rest) in SHAPELESS.items():
        category = rest[0] if rest else "misc"
        res = {"id": result, "count": count} if count != 1 else {"id": result}
        w(f"{D}/recipe/{rid}.json", {"type": "minecraft:crafting_shapeless", "category": category, "ingredients": ingredients, "result": res})
        w(f"{D}/advancement/recipes/{category}/{rid}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_ingredient": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": unlock}]}},
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {("recipes" if modifier_key == "modifier" else "recipe"): f"dinosaurs:{rid}"}},
            },
            "requirements": [["has_the_recipe", "has_ingredient"]],
            "rewards": {"recipes": [f"dinosaurs:{rid}"]},
        })
    w(f"{D}/tags/item/guide_book_trophies.json", {"replace": False, "values": TROPHIES})
    # The skull helmet: repaired with netherite or another skull, enchantable like any helmet.
    w(f"{D}/tags/item/repairs_t_rex_skull_helmet.json", {"replace": False, "values": ["minecraft:netherite_ingot", "dinosaurs:t_rex_skull"]})
    # 1.7.2: not in #minecraft:head_armor, which feeds #minecraft:trimmable_armor: the helmet is drawn as its 3D model, so a
    # trim would never show. It gets the helmet enchanting tags directly instead.
    for tag in ("enchantable/head_armor", "enchantable/equippable"):
        w(os.path.join(ROOT, f"src/main/resources/data/minecraft/tags/item/{tag}.json"), {"replace": False, "values": ["dinosaurs:t_rex_skull_helmet"]})
    # The bone bow takes every bow enchantment (Power, Punch, Flame, Infinity) and Unbreaking / Mending.
    w(os.path.join(ROOT, "src/main/resources/data/minecraft/tags/item/enchantable/bow.json"), {"replace": False, "values": ["dinosaurs:dinosaur_bone_bow"]})
    w(os.path.join(ROOT, "src/main/resources/data/minecraft/tags/item/enchantable/durability.json"), {"replace": False,
      "values": ["dinosaurs:dinosaur_bone_bow", "dinosaurs:t_rex_skull_helmet"]})
    w(f"{D}/advancement/amulet.json", {
        "parent": "minecraft:adventure/root",
        "criteria": {"amulet": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "dinosaurs:amulet_of_dino_protection"}]}}},
        "display": {"icon": {"id": "dinosaurs:amulet_of_dino_protection"}, "title": {"translate": "advancements.dinosaurs.amulet.title"}, "description": {"translate": "advancements.dinosaurs.amulet.description"}, "frame": "goal"},
        "requirements": [["amulet"]],
    })
    w(f"{D}/advancement/collar_t_rex.json", {
        "parent": "dinosaurs:amulet",
        "criteria": {"collar": {"trigger": "minecraft:player_interacted_with_entity", "conditions": {
            "item": {"items": "dinosaurs:dino_collar"}, "entity": entity_type_predicate("dinosaurs:t_rex", modifier_key)}}},
        "display": {"icon": {"id": "dinosaurs:dino_collar"}, "title": {"translate": "advancements.dinosaurs.collar_t_rex.title"}, "description": {"translate": "advancements.dinosaurs.collar_t_rex.description"}, "frame": "goal"},
        "requirements": [["collar"]],
    })
    w(f"{D}/advancement/ride_triceratops.json", {
        "parent": "minecraft:husbandry/root",
        "criteria": {"ride": {"trigger": "minecraft:started_riding", "conditions": {"player": riding_predicate(modifier_key)}}},
        "display": {"icon": {"id": "dinosaurs:dinosaur_saddle"}, "title": {"translate": "advancements.dinosaurs.ride_triceratops.title"}, "description": {"translate": "advancements.dinosaurs.ride_triceratops.description"}},
        "requirements": [["ride"]],
    })
    # Trinkets / Trinkets Updated (optional): the amulet fits the necklace slot, which we enable for players.
    T = os.path.join(ROOT, "src/main/resources/data/trinkets")
    w(f"{T}/tags/item/chest/necklace.json", {"replace": False, "values": ["dinosaurs:amulet_of_dino_protection"]})
    w(f"{T}/entities/dinosaurs.json", {"entities": ["player"], "slots": ["chest/necklace"]})

def main(modifier_key):
    en = {"itemGroup.dinosaurs.dinosaurs": "Dinosaurs"}
    pl = {"itemGroup.dinosaurs.dinosaurs": "Dinozaury"}
    for mid, (e, p, lo, hi, bm) in MOBS.items():
        en[f"entity.dinosaurs.{mid}"] = e
        pl[f"entity.dinosaurs.{mid}"] = p
        en[f"item.dinosaurs.{mid}_spawn_egg"] = f"{e} Spawn Egg"
        pl[f"item.dinosaurs.{mid}_spawn_egg"] = f"Jajo przywołania: {p}"
        if mid in DINO_BONES:
            pools = [{"rolls": 1, "entries": [item_entry("dinosaurs:dinosaur_bones", *DINO_BONES[mid], modifier_key)]}]
        else:
            pools = [{"rolls": 1, "entries": [item_entry("minecraft:bone", lo, hi, modifier_key)]}]
        if bm:
            pools.append({"rolls": 1, "entries": [item_entry("minecraft:bone_meal", 0, bm, modifier_key)]})
        if mid in DROPS:
            item, dlo, dhi = DROPS[mid]
            pools.append({"rolls": 1, "entries": [item_entry(f"dinosaurs:{item}", dlo, dhi, modifier_key)]})
        if mid in RARE_DROPS:
            pools.append(rare_pool(*RARE_DROPS[mid], modifier_key))
        w(f"{D}/loot_table/entities/{mid}.json", {"type": "minecraft:entity", "pools": pools, "random_sequence": f"dinosaurs:entities/{mid}"})
        w(f"{A}/items/{mid}_spawn_egg.json", {"model": {"type": "minecraft:model", "model": f"dinosaurs:item/{mid}_spawn_egg"}})
        w(f"{A}/models/item/{mid}_spawn_egg.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"dinosaurs:item/{mid}_spawn_egg"}})
    for iid, (e, p) in ITEMS.items():
        en[f"item.dinosaurs.{iid}"] = e
        pl[f"item.dinosaurs.{iid}"] = p
        if iid == "dinosaur_bone_bow":
            w(f"{A}/items/{iid}.json", bow_item_definition())
            w(f"{A}/models/item/{iid}.json", {"parent": "minecraft:item/bow", "textures": {"layer0": f"dinosaurs:item/{iid}"}})
            for i in range(3):
                w(f"{A}/models/item/{iid}_pulling_{i}.json", {"parent": "minecraft:item/bow", "textures": {"layer0": f"dinosaurs:item/{iid}_pulling_{i}"}})
            continue
        if iid in WORN_ON_FIST:
            m = lambda name: {"type": "minecraft:model", "model": f"dinosaurs:item/{name}"}
            w(f"{A}/items/{iid}.json", {"model": {"type": "minecraft:select", "property": "minecraft:display_context",
                                                  "cases": [{"when": ["gui", "ground", "fixed", "on_shelf"], "model": m(iid)}],
                                                  "fallback": m(f"{iid}_held")}})
        elif iid in TRIMMED_PIECES:
            # 1.7.2: trimmed icons like vanilla armor: the vanilla trim overlay (paletted per material) as layer1.
            piece = TRIMMED_PIECES[iid]
            for mat in TRIM_MATERIALS:
                w(f"{A}/models/item/{iid}_{mat}_trim.json", {"parent": "minecraft:item/generated", "textures": {
                    "layer0": f"dinosaurs:item/{iid}", "layer1": f"minecraft:trims/items/{piece}_trim_{mat}"}})
            w(f"{A}/items/{iid}.json", {"model": {"type": "minecraft:select", "property": "minecraft:trim_material",
                "cases": [{"when": f"minecraft:{mat}", "model": {"type": "minecraft:model", "model": f"dinosaurs:item/{iid}_{mat}_trim"}} for mat in TRIM_MATERIALS],
                "fallback": {"type": "minecraft:model", "model": f"dinosaurs:item/{iid}"}}})
        else:
            w(f"{A}/items/{iid}.json", {"model": {"type": "minecraft:model", "model": f"dinosaurs:item/{iid}"}})
        if iid not in CUSTOM_MODELS:
            w(f"{A}/models/item/{iid}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"dinosaurs:item/{iid}"}})
    for k, (e, p) in list(EXTRA_LANG.items()) + list(BOOK_LANG.items()):
        en[k] = e
        pl[k] = p
    data_files(modifier_key)
    w(f"{A}/lang/en_us.json", en)
    w(f"{A}/lang/pl_pl.json", pl)

if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "functions")  # 26.2 uses "functions", 26.3 uses "modifier"
