"""Uso: python comparar.py fixtures_android normal.json"""
import csv
import hashlib
import json
import math
import statistics
import sys
from pathlib import Path
from PIL import Image

root, path = map(Path, sys.argv[1:])
for row in csv.DictReader((root/'inventario_fixtures.csv').open()):
    if hashlib.sha256((root/row['archivo']).read_bytes()).hexdigest()!=row['sha256']:
        raise ValueError(row['archivo'])

def digest(name):
    with Image.open(root/name) as im:
        return hashlib.sha256(im.convert('RGB').tobytes()).hexdigest()

def diff(a,b):
    return max(abs(x-y) for x,y in zip(a,b,strict=True))

run=json.loads(path.read_text())
print('init_ms',run.pop('init_ms'))
assert set(run)=={p.name for p in (root/'imagenes').glob('*.png')}
metrics = ['px','confidence','roi_px','crop_mismatch','input48_mismatch','logits','probabilities','score','class_mismatch','decision_mismatch']
limits=[.002,1e-6,0,0,0,.005,1e-5,1e-5,0,0]
summary={'limits':dict(zip(metrics,limits)), 'scenes':{}}
with path.with_suffix('.csv').open('w', newline='') as out:
    table=csv.writer(out)
    table.writerow(['scene','stage_ms','mean','p50','p95'])
    for name,rows in run.items():
        assert len(rows)==30
        ref=json.loads((root/'referencias'/(Path(name).stem+'.json')).read_text())['detecciones']
        scene={'count':len(ref),'comparisons':[]}
        summary['scenes'][name]=scene
        print(name,len(ref))
        for stage in ['pre','det','post','cls','total']:
            values=sorted(r[stage] for r in rows)
            table.writerow([name,stage,statistics.mean(values),statistics.median(values),values[28]])
        assert all(len(r["boxes"])==len(ref) for r in rows)
        for i,target in enumerate(ref):
            boxes=[r['boxes'][i] for r in rows]
            crop=digest(target['recorte'])
            small=digest(target['roi_48x48'])
            def errors(b):
                z=b['logits']
                weights=[math.exp((v-max(z))/1.4622) for v in z]
                return (diff(b['box'][:4],target['xyxy']),
                        abs(b['box'][4]-target['confianza_detector']),
                        diff(b['roi'],target['roi_xyxy_exclusivo']),
                        int(b['rgb']!=crop),int(b['rgb48']!=small),
                        diff(z,target['logits']),
                        diff([v/sum(weights) for v in weights],target['probabilidades']),
                        abs(b['score']-target['confianza_calibrada']),
                        int(b['class']!=target['class_id']),int(b['accepted']!=target['aceptada']))
            maxima=list(map(max,zip(*map(errors,boxes))))
            scene['comparisons'].append(dict(zip(metrics,maxima)))
            print(i,boxes[0]['class'],boxes[0]['score'],boxes[0]['accepted'],maxima,all(x<=y for x,y in zip(maxima,limits)))
path.with_suffix('.errors.json').write_text(json.dumps(summary,indent=2)+'\n')
