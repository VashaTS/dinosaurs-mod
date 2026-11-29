"""1.7.3 lang changes. python3 tools/lang_173.py <lang dir>"""
import json, sys
D = sys.argv[1]
CH = {
 "en_us": {
  "item.dinosaurs.triceratops_horn": "Triceratops Horn",
  "item.dinosaurs.triceratops_horn.desc": "Triceratops trophy. Repairs the Dragon Skull Helmet",
  "item.dinosaurs.dragon_skull_helmet": "Dragon Skull Helmet",
  "item.dinosaurs.dragon_skull_helmet.desc": "Stronger than the T-Rex Skull Helmet. Fire resistant",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.applies_to": "Netherite Armor, T-Rex Skull Helmet",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.ingredients": "Dinosaur Trophies, Dragon Head",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.base_slot_description": "Add a netherite chestplate, leggings, boots or a T-Rex Skull Helmet",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.additions_slot_description": "Add Megalodon Tooth, Parasaurolophus Crest, Raptor Claw or Dragon Head",
  "book.dinosaurs.item.guide_book": "This book. Shapeless: Book + Leather + any dinosaur trophy (tooth, claw, hide, crest or horn). Right-click to read.",
  "book.dinosaurs.item.t_rex_skull_helmet": "Wear a T. rex skull on your head. Fire resistant like netherite. Repair it with a Netherite Ingot or a T-Rex Skull. Upgrade it with a Dragon Head.",
  "book.dinosaurs.item.dinosaur_upgrade_smithing_template": "Turns netherite chestplate, leggings and boots into Dinosaur Armor, and the T-Rex Skull Helmet into the Dragon Skull Helmet. Used up. 7 Dinosaur Bones and a Bone Block copy it.",
  "book.dinosaurs.item.dragon_skull_helmet": "T-Rex Skull Helmet + Dragon Head on the smithing table. Enchantments stay. Fire resistant. Repair: Netherite Ingot or Triceratops Horn.",
  "book.dinosaurs.item.triceratops_horn": "20% of Triceratops killed by a player drop one, up to 35% with Looting. Repairs the Dragon Skull Helmet; a trophy for the guide book.",
  "book.dinosaurs.item.dinosaur_armor": "Enchantments stay. Better than netherite in every stat. Repair: Dinosaur Bones. Helmet: T-Rex or Dragon Skull Helmet.",
 },
 "pl_pl": {
  "item.dinosaurs.triceratops_horn": "Róg triceratopsa",
  "item.dinosaurs.triceratops_horn.desc": "Trofeum z triceratopsa. Naprawia smoczy hełm z czaszki",
  "item.dinosaurs.dragon_skull_helmet": "Smoczy hełm z czaszki",
  "item.dinosaurs.dragon_skull_helmet.desc": "Mocniejszy niż hełm z czaszki tyranozaura. Odporny na ogień",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.applies_to": "Netherytowa zbroja, hełm z czaszki tyranozaura",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.ingredients": "Trofea z dinozaurów, smocza głowa",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.base_slot_description": "Dodaj netherytowy napierśnik, nogawice, buty lub hełm z czaszki tyranozaura",
  "item.dinosaurs.smithing_template.dinosaur_upgrade.additions_slot_description": "Dodaj ząb megalodona, grzebień parazaurolofa, pazur raptora lub smoczą głowę",
  "book.dinosaurs.item.guide_book": "Ta książka. Wytwarzanie bez kształtu: książka + skóra + dowolne trofeum dinozaura (ząb, pazur, skóra, grzebień lub róg). PPM, by czytać.",
  "book.dinosaurs.item.t_rex_skull_helmet": "Czaszka tyranozaura na głowę. Odporny na ogień. Naprawa: sztabka netherytu lub czaszka. Ulepsz go smoczą głową.",
  "book.dinosaurs.index_hint": "Kliknij przedmiot w recepturze, by go otworzyć. Dinozaura obrócisz myszą.",
  "book.dinosaurs.item.dinosaur_upgrade_smithing_template": "Zmienia netherytowy napierśnik, nogawice i buty w dinozaurową zbroję, a hełm z czaszki tyranozaura w smoczy hełm. Zużywa się. 7 kości dinozaura i blok kości go powielą.",
  "book.dinosaurs.item.dragon_skull_helmet": "Hełm z czaszki tyranozaura + smocza głowa na stole kowalskim. Zaklęcia zostają. Odporny na ogień. Naprawa: sztabka netherytu lub róg triceratopsa.",
  "book.dinosaurs.item.triceratops_horn": "Wypada z 20% triceratopsów zabitych przez gracza, do 35% z Grabieżą. Naprawia smoczy hełm; trofeum do przewodnika.",
  "book.dinosaurs.item.dinosaur_armor": "Zaklęcia zostają. Lepsza od netherytu we wszystkim. Naprawa: kości dinozaura. Hełm: z czaszki tyranozaura lub smoczy.",
 }}
MOD = {"en_us": ("a T-Rex Skull Helmet,", "a T-Rex Skull Helmet and its Dragon Skull upgrade,"),
       "pl_pl": ("hełm z czaszki tyranozaura,", "hełm z czaszki tyranozaura i jego smocze ulepszenie,")}
NEW = ("item.dinosaurs.triceratops_horn", "item.dinosaurs.dragon_skull", "book.dinosaurs.item.dragon", "book.dinosaurs.item.triceratops")
for lang, ch in CH.items():
    p = f"{D}/{lang}.json"
    d = json.load(open(p, encoding="utf-8"))
    for k, v in ch.items():
        if k not in d and not k.startswith(NEW):
            print("WARN new key", lang, k)
        d[k] = v
    key = "modmenu.descriptionTranslation.dinosaurs"
    if key in d and MOD[lang][1] not in d[key]:
        d[key] = d[key].replace(*MOD[lang])
    with open(p, "w", encoding="utf-8") as f:
        json.dump(d, f, indent=2, ensure_ascii=False)
        f.write("\n")
