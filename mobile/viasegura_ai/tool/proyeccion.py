"""Compara anotaciones GTSDB y detecciones en el mismo viewport centrado."""
import json
import sys
from pathlib import Path

root, run = map(Path, sys.argv[1:])
data=json.loads(run.read_text())

def project(box,w,h,W,H):
    scale=max(W/w,H/h)
    return [value*scale + ((H-h*scale) if i%2 else (W-w*scale))/2
            for i,value in enumerate(box)]

def iou(a,b):
    def area(box):
        return (box[2]-box[0])*(box[3]-box[1])
    overlap=1
    for i in (0,1):
        overlap*=max(0,min(a[i+2],b[i+2])-max(a[i],b[i]))
    return overlap/(area(a)+area(b)-overlap)

for name,rows in data.items():
    if not name.endswith('.png'):
        continue
    ref=json.loads((root/'referencias'/(Path(name).stem+'.json')).read_text())
    w,h=ref['dimensiones_wh']
    for W,H in [(1080,1343),(1267,964)]:
        for b in rows[0]['boxes']:
            box=project(b['box'][:4],w,h,W,H)
            visible=box[2]>0 and box[3]>0 and box[0]<W and box[1]<H
            overlap=max(iou(box,project(gt['xyxy'],w,h,W,H)) for gt in ref['anotaciones_gt'])
            print(name,W,H,b['class'],visible,round(overlap,4))
