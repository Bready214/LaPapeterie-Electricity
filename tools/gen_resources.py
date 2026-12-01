"""Génère blockstates, modèles, loot tables, recettes, tags et langues."""
import json, os, sys
R = sys.argv[1]  # src/main/resources
A = f'{R}/assets/electricity'; D = f'{R}/data/electricity'
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)

# ---------- câbles ----------
CABLES = {'low_voltage_cable': 3, 'medium_voltage_cable': 4}
for name, r in CABLES.items():
    a, b = 8 - r, 8 + r
    side, end = f'electricity:block/{name}', f'electricity:block/{name}_end'
    tex = {'side': side, 'end': end, 'particle': side}
    def lng(l):  # face le long du bras (rotation 90 = rayure dans l'axe)
        return {'uv': [0, a, l, b], 'texture': '#side'}
    core = {'from': [a, a, a], 'to': [b, b, b], 'faces': {f: {'uv': [a, a, b, b], 'texture': '#end'} for f in ['north', 'south', 'east', 'west', 'up', 'down']}}
    w(f'{A}/models/block/{name}_core.json', {'textures': tex, 'elements': [core]})
    w(f'{A}/models/block/{name}_north.json', {'textures': tex, 'elements': [{'from': [a, a, 0], 'to': [b, b, a], 'faces': {
        'up': dict(lng(a), rotation=90), 'down': dict(lng(a), rotation=90), 'east': lng(a), 'west': lng(a),
        'north': {'uv': [a, a, b, b], 'texture': '#end', 'cullface': 'north'}}}]})
    w(f'{A}/models/block/{name}_up.json', {'textures': tex, 'elements': [{'from': [a, b, a], 'to': [b, 16, b], 'faces': {
        **{f: dict(lng(16 - b), rotation=90) for f in ['north', 'south', 'east', 'west']}, 'up': {'uv': [a, a, b, b], 'texture': '#end', 'cullface': 'up'}}}]})
    w(f'{A}/models/block/{name}_down.json', {'textures': tex, 'elements': [{'from': [a, 0, a], 'to': [b, a, b], 'faces': {
        **{f: dict(lng(a), rotation=90) for f in ['north', 'south', 'east', 'west']}, 'down': {'uv': [a, a, b, b], 'texture': '#end', 'cullface': 'down'}}}]})
    m = f'electricity:block/{name}'
    w(f'{A}/blockstates/{name}.json', {'multipart': [
        {'apply': {'model': m + '_core'}},
        {'when': {'north': 'true'}, 'apply': {'model': m + '_north'}},
        {'when': {'east': 'true'}, 'apply': {'model': m + '_north', 'y': 90}},
        {'when': {'south': 'true'}, 'apply': {'model': m + '_north', 'y': 180}},
        {'when': {'west': 'true'}, 'apply': {'model': m + '_north', 'y': 270}},
        {'when': {'up': 'true'}, 'apply': {'model': m + '_up'}},
        {'when': {'down': 'true'}, 'apply': {'model': m + '_down'}}]})
    w(f'{A}/models/item/{name}.json', {'parent': 'block/block', 'textures': tex, 'elements': [
        {'from': [0, a, a], 'to': [16, b, b], 'faces': {
            'up': {'uv': [0, a, 16, b], 'texture': '#side'}, 'down': {'uv': [0, a, 16, b], 'texture': '#side'},
            'north': {'uv': [0, a, 16, b], 'texture': '#side'}, 'south': {'uv': [0, a, 16, b], 'texture': '#side'},
            'east': {'uv': [a, a, b, b], 'texture': '#end'}, 'west': {'uv': [a, a, b, b], 'texture': '#end'}}}]})

# ---------- machines (OBJ Electrical Age) ----------
MACHINES = {  # nom: (texture particule, décalage de rotation y)
    'fuel_generator_50v': ('fuel_generator_50v_fuelgenerator50v', 0),
    'fuel_generator_200v': ('fuel_generator_200v_fuelgenerator200v', 0),
    'battery': ('battery_batterybase', 0),
    'solar_panel': ('solar_panel_smallsolarpannel', 0),
    'electric_furnace': ('electric_furnace_3dfurnace', 0),
}
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
for name, (part, off) in MACHINES.items():
    w(f'{A}/models/block/{name}.json', {'parent': 'block/block', 'loader': 'forge:obj',
        'model': f'electricity:models/block/obj/{name}.obj', 'flip_v': True, 'automatic_culling': False,
        'render_type': 'minecraft:cutout', 'textures': {'particle': f'electricity:block/eln/{part}'}})
    variants = {}
    for f, y in ROT.items():
        for lit in ('false', 'true'):
            v = {'model': f'electricity:block/{name}'}
            yy = (y + off) % 360
            if yy: v['y'] = yy
            variants[f'facing={f},lit={lit}'] = v
    w(f'{A}/blockstates/{name}.json', {'variants': variants})
    w(f'{A}/models/item/{name}.json', {'parent': f'electricity:block/{name}'})
w(f'{A}/models/item/multimeter.json', {'parent': 'item/handheld', 'textures': {'layer0': 'electricity:item/multimeter'}})

# ---------- loot tables ----------
for name in list(CABLES) + list(MACHINES):
    entry = {'type': 'minecraft:item', 'name': f'electricity:{name}'}
    if name == 'battery':
        entry['functions'] = [{'function': 'minecraft:copy_nbt', 'source': 'block_entity',
                               'ops': [{'source': 'Energy', 'target': 'BlockEntityTag.Energy', 'op': 'replace'}]}]
    w(f'{D}/loot_tables/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [
        {'rolls': 1, 'entries': [entry], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
w(f'{R}/data/minecraft/tags/blocks/mineable/pickaxe.json', {'replace': False, 'values': [f'electricity:{m}' for m in MACHINES]})

# ---------- recettes ----------
def shaped(name, pattern, keys, count=1):
    w(f'{D}/recipes/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': 'redstone', 'pattern': pattern,
        'key': {k: {'item': v} for k, v in keys.items()}, 'result': {'item': f'electricity:{name}', 'count': count}})
shaped('low_voltage_cable', ['KKK', 'CCC', 'KKK'], {'K': 'minecraft:dried_kelp', 'C': 'minecraft:copper_ingot'}, 12)
shaped('medium_voltage_cable', ['WWW', 'LLL', 'WWW'], {'W': 'minecraft:black_wool', 'L': 'electricity:low_voltage_cable'}, 3)
shaped('fuel_generator_50v', ['III', 'CFC', 'IRI'], {'I': 'minecraft:iron_ingot', 'C': 'minecraft:copper_ingot', 'F': 'minecraft:furnace', 'R': 'minecraft:redstone'})
shaped('fuel_generator_200v', ['IGI', 'CBC', 'IGI'], {'I': 'minecraft:iron_ingot', 'G': 'minecraft:gold_ingot', 'C': 'minecraft:copper_block', 'B': 'electricity:fuel_generator_50v'})
shaped('battery', ['ICI', 'RCR', 'IRI'], {'I': 'minecraft:iron_ingot', 'C': 'minecraft:copper_ingot', 'R': 'minecraft:redstone'})
shaped('solar_panel', ['GGG', 'LDL', 'ICI'], {'G': 'minecraft:glass', 'L': 'minecraft:lapis_lazuli', 'D': 'minecraft:daylight_detector', 'I': 'minecraft:iron_ingot', 'C': 'minecraft:copper_ingot'})
shaped('electric_furnace', ['ICI', 'CFC', 'IRI'], {'I': 'minecraft:iron_ingot', 'C': 'minecraft:copper_ingot', 'F': 'minecraft:furnace', 'R': 'minecraft:redstone'})
shaped('multimeter', ['IGI', 'CRC', 'III'], {'I': 'minecraft:iron_ingot', 'G': 'minecraft:glass_pane', 'C': 'minecraft:copper_ingot', 'R': 'minecraft:redstone'})

# ---------- langues ----------
FR = {
 'itemGroup.electricity': 'Electricity Age',
 'block.electricity.low_voltage_cable': 'Câble basse tension (50 V)',
 'block.electricity.medium_voltage_cable': 'Câble moyenne tension (200 V)',
 'block.electricity.fuel_generator_50v': 'Générateur à combustible 50 V',
 'block.electricity.fuel_generator_200v': 'Générateur à combustible 200 V',
 'block.electricity.battery': 'Batterie 50 V',
 'block.electricity.solar_panel': 'Petit panneau solaire 50 V',
 'block.electricity.electric_furnace': 'Four électrique 50 V',
 'item.electricity.multimeter': 'Multimètre',
 'tooltip.electricity.multimeter': 'Clic droit sur un câble ou une machine pour mesurer',
 'gui.electricity.nominal': 'Nominal %s V',
 'gui.electricity.charging': 'En charge',
 'gui.electricity.discharging': 'Décharge',
 'gui.electricity.idle': 'Au repos',
 'gui.electricity.sunlight': 'Soleil %s %%',
 'gui.electricity.fuel_left': 'Réserve : %s kJ',
 'msg.electricity.multimeter.cable': 'Câble : %s V | %s A / %s A max | échauffement %s %%',
 'msg.electricity.multimeter.device': '%s V | %s A | %s W (%s)',
 'msg.electricity.produces': 'produit', 'msg.electricity.consumes': 'consomme', 'msg.electricity.idle': 'au repos',
}
EN = {
 'itemGroup.electricity': 'Electricity Age',
 'block.electricity.low_voltage_cable': 'Low Voltage Cable (50 V)',
 'block.electricity.medium_voltage_cable': 'Medium Voltage Cable (200 V)',
 'block.electricity.fuel_generator_50v': '50 V Fuel Generator',
 'block.electricity.fuel_generator_200v': '200 V Fuel Generator',
 'block.electricity.battery': '50 V Battery',
 'block.electricity.solar_panel': 'Small 50 V Solar Panel',
 'block.electricity.electric_furnace': '50 V Electric Furnace',
 'item.electricity.multimeter': 'Multimeter',
 'tooltip.electricity.multimeter': 'Right-click a cable or machine to measure',
 'gui.electricity.nominal': 'Rated %s V',
 'gui.electricity.charging': 'Charging', 'gui.electricity.discharging': 'Discharging', 'gui.electricity.idle': 'Idle',
 'gui.electricity.sunlight': 'Sun %s %%',
 'gui.electricity.fuel_left': 'Reserve: %s kJ',
 'msg.electricity.multimeter.cable': 'Cable: %s V | %s A / %s A max | heat %s %%',
 'msg.electricity.multimeter.device': '%s V | %s A | %s W (%s)',
 'msg.electricity.produces': 'producing', 'msg.electricity.consumes': 'consuming', 'msg.electricity.idle': 'idle',
}
w(f'{A}/lang/fr_fr.json', FR); w(f'{A}/lang/en_us.json', EN)
print('resources ok')


# ================= v0.2 : câbles fins + dynamo Create =================
SUP = ['down', 'up', 'north', 'south', 'west', 'east']
AXIS = {'down': 'y', 'up': 'y', 'north': 'z', 'south': 'z', 'west': 'x', 'east': 'x'}
def core_box(s, r):
    a, b, h = 8 - r, 8 + r, max(1, 2 * r)
    return {'down': [a, 0, a, b, h, b], 'up': [a, 16 - h, a, b, 16, b], 'north': [a, a, 0, b, b, h],
            'south': [a, a, 16 - h, b, b, 16], 'west': [0, a, a, h, b, b], 'east': [16 - h, a, a, 16, b, b]}[s]
def arm_box(c, d):
    c = list(c)
    if d == 'down': c[1], c[4] = 0, c[1]
    if d == 'up': c[1], c[4] = c[4], 16
    if d == 'north': c[2], c[5] = 0, c[2]
    if d == 'south': c[2], c[5] = c[5], 16
    if d == 'west': c[0], c[3] = 0, c[0]
    if d == 'east': c[0], c[3] = c[3], 16
    return c
def elem(c, cull=None):
    faces = {}
    for f in SUP:
        face = {'texture': '#side'}
        if f == cull: face['cullface'] = f
        faces[f] = face
    return {'from': c[:3], 'to': c[3:], 'faces': faces}
THIN = {'thin_low_voltage_cable': 1, 'thin_medium_voltage_cable': 1.5}
for name, r in THIN.items():
    tex = {'side': f'electricity:block/{name}', 'particle': f'electricity:block/{name}'}
    parts = []
    for s in SUP:
        core = core_box(s, r)
        w(f'{A}/models/block/thin/{name}_{s}.json', {'textures': tex, 'elements': [elem(core, s)]})
        parts.append({'when': {'support': s}, 'apply': {'model': f'electricity:block/thin/{name}_{s}'}})
        for d in SUP:
            if AXIS[d] == AXIS[s]: continue
            w(f'{A}/models/block/thin/{name}_{s}_{d}.json', {'textures': tex, 'elements': [elem(arm_box(core, d), s)]})
            parts.append({'when': {'support': s, d: 'true'}, 'apply': {'model': f'electricity:block/thin/{name}_{s}_{d}'}})
    w(f'{A}/blockstates/{name}.json', {'multipart': parts})
    a, b = 8 - r * 2, 8 + r * 2  # icône un peu grossie
    w(f'{A}/models/item/{name}.json', {'parent': 'block/block', 'textures': tex, 'elements': [
        elem([0, 7, a, 16, 7 + 4 * r, b]), elem([a, 7, 0, b, 7 + 4 * r, a]), elem([a, 7, b, b, 7 + 4 * r, 16])]})
    w(f'{D}/loot_tables/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1,
        'entries': [{'type': 'minecraft:item', 'name': f'electricity:{name}'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

def shapeless(name, items, count):
    w(f'{D}/recipes/{name}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'redstone',
        'ingredients': [{'item': i} for i in items], 'result': {'item': f'electricity:{name}', 'count': count}})
shapeless('thin_low_voltage_cable', ['minecraft:copper_ingot', 'minecraft:dried_kelp'], 8)
shapeless('thin_medium_voltage_cable', ['minecraft:copper_ingot', 'minecraft:copper_ingot', 'minecraft:black_wool'], 6)

# Dynamo : carter Create (andésite / laiton) + bobinage cuivre ; l'arbre sort côté nord (FACING).
def dynamo(name, casing, ring):
    tex = {'casing': casing, 'coil': 'minecraft:block/cut_copper', 'ring': ring, 'particle': casing}
    def box(f, t, texk, cull=()):
        return {'from': f, 'to': t, 'faces': {d: dict({'texture': texk}, **({'cullface': d} if d in cull else {})) for d in SUP}}
    els = [
        box([1, 1, 3], [15, 15, 15], '#casing'),                 # corps
        box([0, 2, 6], [16, 14, 12], '#coil'),                   # bobinage cuivre
        box([2, 0, 6], [14, 16, 12], '#coil'),
        box([2, 2, 1], [14, 14, 3], '#ring'),                    # flasque avant
        box([4, 4, 15], [12, 12, 16], '#ring', ('south',)),      # bornier arrière
    ]
    w(f'{A}/models/block/{name}.json', {'parent': 'block/block', 'textures': tex, 'elements': els})
    rot = {'north': {}, 'south': {'y': 180}, 'east': {'y': 90}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
    w(f'{A}/blockstates/{name}.json', {'variants': {f'facing={f}': dict({'model': f'electricity:block/{name}'}, **v) for f, v in rot.items()}})
    w(f'{A}/models/item/{name}.json', {'parent': f'electricity:block/{name}'})
    w(f'{D}/loot_tables/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1,
        'entries': [{'type': 'minecraft:item', 'name': f'electricity:{name}'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
dynamo('dynamo_50v', 'create:block/andesite_casing', 'minecraft:block/iron_block')
dynamo('dynamo_200v', 'create:block/brass_casing', 'minecraft:block/gold_block')
w(f'{R}/data/minecraft/tags/blocks/mineable/pickaxe.json', {'replace': False, 'values': [f'electricity:{m}' for m in list(MACHINES) + ['dynamo_50v', 'dynamo_200v']]})
shaped('dynamo_50v', [' S ', 'ACA', 'IRI'], {'S': 'create:shaft', 'A': 'create:andesite_casing', 'C': 'minecraft:copper_block', 'I': 'minecraft:iron_ingot', 'R': 'minecraft:redstone'})
shaped('dynamo_200v', [' S ', 'BDB', 'GEG'], {'S': 'create:shaft', 'B': 'create:brass_casing', 'D': 'electricity:dynamo_50v', 'G': 'minecraft:gold_ingot', 'E': 'create:electron_tube'})

FR.update({
 'block.electricity.thin_low_voltage_cable': 'Câble fin 50 V',
 'block.electricity.thin_medium_voltage_cable': 'Câble fin 200 V',
 'block.electricity.dynamo_50v': 'Dynamo 50 V',
 'block.electricity.dynamo_200v': 'Dynamo 200 V',
 'goggles.electricity.dynamo': 'Sortie électrique :',
 'goggles.electricity.output': '%s V / %s V (pleine tension à 64 tr/min)',
})
EN.update({
 'block.electricity.thin_low_voltage_cable': 'Thin 50 V Cable',
 'block.electricity.thin_medium_voltage_cable': 'Thin 200 V Cable',
 'block.electricity.dynamo_50v': '50 V Dynamo',
 'block.electricity.dynamo_200v': '200 V Dynamo',
 'goggles.electricity.dynamo': 'Electrical output:',
 'goggles.electricity.output': '%s V / %s V (full voltage at 64 RPM)',
})
w(f'{A}/lang/fr_fr.json', FR); w(f'{A}/lang/en_us.json', EN)
print('v0.2 ok')
