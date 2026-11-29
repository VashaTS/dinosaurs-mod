"""1.7.3: Dragon Skull Helmet model = T-Rex Skull Helmet model with dragon textures and two swept-back dragon horns.
Run from assets/dinosaurs: python3 gen_173_model.py <models/item dir>"""
import json, sys, copy
D = sys.argv[1] if len(sys.argv) > 1 else "models/item"
m = json.load(open(f"{D}/t_rex_skull_helmet.json"))
m = copy.deepcopy(m)
m["textures"] = {
    "bone": "dinosaurs:item/dragon_skull_bone", "jaw": "dinosaurs:item/dragon_skull_jaw", "dark": "dinosaurs:item/dragon_skull_eye",
    "tooth": "dinosaurs:item/t_rex_skull_tooth", "netherite": "dinosaurs:item/t_rex_skull_netherite",
    "leather": "dinosaurs:item/dragon_skull_leather", "horn": "dinosaurs:item/dragon_skull_horn", "particle": "dinosaurs:item/dragon_skull_bone"}

def box(f, t, v0, v1):
    faces = {}
    for name in ("north", "south", "east", "west", "up", "down"):
        faces[name] = {"uv": [0, v0, 16, v1] if name not in ("up", "down") else [4, v0, 12, v0 + 4], "texture": "#horn"}
    return {"from": f, "to": t, "faces": faces}

segs = [([1.5, 18.8, 0.5], [4.5, 20.8, 4.5], 11, 16), ([2.0, 20.0, 3.5], [4.0, 22.0, 7.5], 6, 11), ([2.5, 21.5, 7.0], [3.5, 23.0, 11.0], 1, 6),
        ([2.75, 22.5, 10.5], [3.25, 23.5, 13.0], 0, 2)]
for f, t, v0, v1 in segs:
    m["elements"].append(box(f, t, v0, v1))
    m["elements"].append(box([16 - t[0], f[1], f[2]], [16 - f[0], t[1], t[2]], v0, v1))
json.dump(m, open(f"{D}/dragon_skull_helmet.json", "w"), indent=1)
