"""Génère les textures pixel-art du mod (câbles, multimètre) sans dépendance."""
import zlib, struct, random, os, sys
OUT = sys.argv[1]
def png(path, w, h, px):
    raw = b''.join(b'\x00' + bytes(sum((px(x, y) for x in range(w)), ())) for y in range(h))
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'wb').write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(raw)) + chunk(b'IEND', b''))
def shade(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)
def cable(name, col, stripe):
    random.seed(name)
    noise = [[random.uniform(0.9, 1.08) for _ in range(16)] for _ in range(16)]
    def side(x, y):
        # bandes longitudinales (axe x), légère ombre en haut/bas, liseré coloré au centre
        f = noise[y][x] * (0.75 if y in (0, 15) else 0.9 if y in (1, 14) else 1.0)
        c = stripe if y in (7, 8) else col
        if x % 8 == 0: f *= 0.92
        return shade(c, f) + (255,)
    png(f'{OUT}/{name}.png', 16, 16, side)
    def end(x, y):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        if d < 3.2: return shade((214, 120, 60), noise[y][x] * (1.15 if (x + y) % 3 == 0 else 1)) + (255,)  # cuivre
        if d < 4.0: return shade(col, 0.55) + (255,)
        return shade(col, noise[y][x]) + (255,)
    png(f'{OUT}/{name}_end.png', 16, 16, end)
cable('block/low_voltage_cable', (52, 52, 56), (70, 190, 80))
cable('block/medium_voltage_cable', (44, 44, 50), (60, 130, 230))
# multimètre 16x16
M = {'.': None, 'k': (25, 25, 28), 'y': (240, 190, 40), 'Y': (200, 150, 20), 'g': (120, 200, 140), 'G': (60, 120, 80), 'r': (210, 50, 50), 'b': (30, 30, 34), 'w': (220, 220, 220)}
art = [
"....kkkkkkkk....",
"...kyyyyyyyyk...",
"...kyGGGGGGyk...",
"...kyGggggGyk...",
"...kyGgwgwGyk...",
"...kyGGGGGGyk...",
"...kyyyyyyyyk...",
"...kyyykkyyyk...",
"...kyykbbkyyk...",
"...kyykbbkyyk...",
"...kyyykkyyyk...",
"...kyYyyyyYyk...",
"...kyrkyykbyk...",
"...kYYYYYYYYk...",
"....kkkkkkkk....",
"................"]
def mm(x, y):
    c = M[art[y][x]]
    return (0, 0, 0, 0) if c is None else c + (255,)
png(f'{OUT}/item/multimeter.png', 16, 16, mm)
print('textures ok')


# ---- câbles fins : couleur unie discrète, différente par tension ----
def thin(name, col):
    random.seed(name)
    png(f'{OUT}/block/{name}.png', 16, 16, lambda x, y: shade(col, random.uniform(0.88, 1.06) * (0.85 if y % 4 == 0 else 1)) + (255,))
thin('thin_low_voltage_cable', (58, 58, 62))     # gris anthracite : 50 V
thin('thin_medium_voltage_cable', (40, 70, 150))  # bleu : 200 V
