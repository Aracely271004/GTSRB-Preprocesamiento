import csv, hashlib, shutil, sys, zipfile
from pathlib import Path

app = Path(__file__).resolve().parents[1]
source = Path(sys.argv[1])
with (app/'tool/inventario.csv').open() as inventory:
    for row in csv.DictReader(inventory):
        path = source / row['archivo']
        if hashlib.sha256(path.read_bytes()).hexdigest() != row['sha256']:
            raise ValueError(path)
assets = app/'assets'
for folder in ('modelos','smoke'):
    shutil.copytree(source/folder, assets/folder, dirs_exist_ok=True)
with zipfile.ZipFile(source/'smoke/vectores_prueba.npz') as vectors:
    for name in ('clasificador_entrada','clasificador_logits','detector_entrada','detector_salida_raw','detector_cajas_operativas'):
        data = vectors.read(name+'.npy')
        offset = 10 + int.from_bytes(data[8:10], 'little')
        (assets/'smoke'/name).write_bytes(data[offset:])
