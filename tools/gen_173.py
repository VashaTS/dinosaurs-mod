"""1.7.3 textures: Triceratops Horn item and the Dragon Skull Helmet (recoloured T-Rex Skull Helmet + horn texture).
Run from the repo root: python3 tools/gen_173.py <assets/dinosaurs/textures/item dir>"""
import sys, colorsys
from PIL import Image

OUT = sys.argv[1] if len(sys.argv) > 1 else "src/main/resources/assets/dinosaurs/textures/item"

HORN = [
    "................",
    "..............o.",
    ".............oto",
    "............otto",
    "...........olko.",
    "..........olkko.",
    ".........olkkdo.",
    "........olkkkdo.",
    ".......olkkkdo..",
    "......olkkkddo..",
    ".....olkkkddo...",
    "...ooBBBBBBo....",
    "..oBbbbbbbbBo...",
    "..oBbbsbbsbBo...",
    "...oBBBBBBBo....",
    "....ooooooo.....",
]
COL = {
    "o": (0x4a, 0x3c, 0x2e), "t": (0x5e, 0x50, 0x40), "l": (0xe6, 0xdb, 0xbd), "k": (0xc4, 0xb4, 0x92),
    "d": (0x9a, 0x88, 0x6a), "B": (0x8e, 0x88, 0x76), "b": (0xd8, 0xcf, 0xb0), "s": (0xb4, 0xa9, 0x8a),
}


def horn():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(HORN):
        for x, c in enumerate(row):
            if c in COL:
                r, g, b = COL[c]
                # a little noise so it does not look flat
                n = ((x * 7 + y * 13) % 5 - 2) * 3 if c in "kdb" else 0
                im.putpixel((x, y), (max(0, min(255, r + n)), max(0, min(255, g + n)), max(0, min(255, b + n)), 255))
    return im


def recolor(src, dark, light, sat_boost=0.0):
    """Keeps the source's light/shade pattern, maps it onto a dark-to-light gradient."""
    im = Image.open(src).convert("RGBA")
    px = [im.getpixel((x, y)) for y in range(16) for x in range(16)]
    lums = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in px if p[3]]
    lo, hi = min(lums), max(lums)
    out = Image.new("RGBA", (16, 16))
    for i, p in enumerate(px):
        t = 0.5 if hi == lo else (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] - lo) / (hi - lo)
        c = tuple(int(dark[k] + (light[k] - dark[k]) * t) for k in range(3))
        out.putpixel((i % 16, i // 16), c + (p[3],))
    return out


def gradient(top, bottom):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            t = y / 15
            n = ((x * 5 + y * 11) % 7 - 3) * 2
            im.putpixel((x, y), tuple(max(0, min(255, int(top[k] + (bottom[k] - top[k]) * t) + n)) for k in range(3)) + (255,))
    return im


if __name__ == "__main__":
    horn().save(f"{OUT}/triceratops_horn.png")
    # Dragon Skull Helmet: ender-dragon black scales with a purple sheen, glowing purple eye sockets, pale teeth.
    recolor(f"{OUT}/t_rex_skull_bone.png", (0x16, 0x12, 0x1c), (0x4a, 0x3e, 0x5a)).save(f"{OUT}/dragon_skull_bone.png")
    recolor(f"{OUT}/t_rex_skull_jaw.png", (0x10, 0x0d, 0x15), (0x3a, 0x30, 0x48)).save(f"{OUT}/dragon_skull_jaw.png")
    recolor(f"{OUT}/t_rex_skull_dark.png", (0x9c, 0x1e, 0xd8), (0xe6, 0x7c, 0xff)).save(f"{OUT}/dragon_skull_eye.png")
    recolor(f"{OUT}/t_rex_skull_leather.png", (0x22, 0x0c, 0x30), (0x6a, 0x2c, 0x8c)).save(f"{OUT}/dragon_skull_leather.png")
    gradient((0xd6, 0xcf, 0xdc), (0x3a, 0x32, 0x44)).save(f"{OUT}/dragon_skull_horn.png")


DRAGON_SLOT = [
    "................",
    "................",
    "..#.............",
    "..##............",
    "...##...........",
    "...######.......",
    "..###########...",
    "..############..",
    "..#.###########.",
    "..#############.",
    "..#####.........",
    "..###########...",
    "..##########....",
    "...########.....",
    "................",
    "................",
]


def dragon_slot(path):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(DRAGON_SLOT):
        for x, c in enumerate(row):
            if c == "#":
                im.putpixel((x, y), (85, 85, 85, 255))
    im.save(path)


if __name__ == "__main__" and len(sys.argv) > 2:
    dragon_slot(sys.argv[2])
