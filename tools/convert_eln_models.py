"""Convertit les modèles OBJ d'Electrical Age (CC BY-NC-SA 3.0) pour le loader OBJ de Forge 1.20.1.
Décale le centre (0,0,0) -> (0.5,0.5,0.5), ne garde que certains objets, remappe les textures."""
import os, shutil, sys
SRC = sys.argv[1]  # .../assets/eln
DST = sys.argv[2]  # .../assets/electricity
MOD = 'electricity'
JOBS = {
  # nom: (dossier, obj, objets gardés, {materiau: fichier png})
  'fuel_generator_50v': ('FuelGenerator50V', 'FuelGenerator50V.obj', ['main', 'switch'], {'None': 'FuelGenerator50V.png'}),
  'fuel_generator_200v': ('FuelGenerator200V', 'FuelGenerator200V.obj', ['main', 'switch'], {'None': 'FuelGenerator200V.png'}),
  'electric_furnace': ('ElectricFurnace', 'ElectricFurnace.obj', ['furnace'], {'Material': '3DFURNACE.png'}),
  'battery': ('BatteryBig', 'BatteryBig.obj', ['main', 'plugMinus', 'plugPlus', 'battery_lowcost'],
              {'None_BatteryBase.png': 'BatteryBase.png', 'None_BatteryHiVoltage.png': 'LowCostBattery.png'}),
  'solar_panel': ('smallsolarpannel', 'smallsolarpannel.obj', ['main'], {'None': 'smallsolarpannel.png'}),
}
os.makedirs(f'{DST}/models/block/obj', exist_ok=True)
os.makedirs(f'{DST}/textures/block/eln', exist_ok=True)
for name, (folder, objf, keep, mats) in JOBS.items():
    out = []; cur = None; verts = []; extra = []
    for line in open(f'{SRC}/model/{folder}/{objf}', errors='ignore'):
        if line.startswith('mtllib'): out.append(f'mtllib {name}.mtl\n'); continue
        if line.startswith('o '): cur = line[2:].strip(); out.append(line); continue
        if line.startswith('v '):
            x, y, z = map(float, line.split()[1:4]); verts.append((x, y, z)); out.append(f'v {x+0.5:.6f} {y+0.5:.6f} {z+0.5:.6f}\n'); continue
        if line.startswith(('f ', 'usemtl', 's ')) and cur not in keep: continue
        if line.startswith('f ') and any(p.count('/') < 2 for p in line.split()[1:]):
            # Forge exige v/vt/vn : on calcule une normale plate pour la face (fichiers sans normales).
            parts = [p.split('/') for p in line.split()[1:]]
            if len(parts) < 3: continue
            vs = [verts[int(p[0]) - 1] for p in parts]
            u = [vs[1][k] - vs[0][k] for k in range(3)]
            v = [vs[2][k] - vs[0][k] for k in range(3)]
            n = (u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0])
            l = sum(c * c for c in n) ** 0.5 or 1
            extra.append('vn %.5f %.5f %.5f\n' % tuple(c / l for c in n))
            out.append('f ' + ' '.join(f"{p[0]}/{p[1] if len(p) > 1 else ''}/{len(extra)}" for p in parts) + '\n')
            continue
        out.append(line)
    out = extra + out  # fichiers concernés sans aucune normale : indices 1..n
    open(f'{DST}/models/block/obj/{name}.obj', 'w').writelines(out)
    mtl = []
    for m, png in mats.items():
        tex = f'{name}_{os.path.splitext(png)[0].lower()}'
        shutil.copy(f'{SRC}/model/{folder}/{png}', f'{DST}/textures/block/eln/{tex}.png')
        mtl.append(f'newmtl {m}\nKd 1 1 1\nmap_Kd {MOD}:block/eln/{tex}\n\n')
    open(f'{DST}/models/block/obj/{name}.mtl', 'w').writelines(mtl)
    print('ok', name)
for c in ['lowvoltagecable', 'mediumvoltagecable']:
    shutil.copy(f'{SRC}/textures/blocks/{c}.png', f'{DST}/textures/block/eln/{c}.png')
