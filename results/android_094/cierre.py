import json,csv,statistics as s
from pathlib import Path
root=Path(__file__).resolve().parent.parent/'android_093'
ref=json.loads((root/'photos.json').read_text())
for f in [root/'live.csv',*sorted(root.glob('offline-*/camera.csv'))]:
    data=[row for row in csv.reader(f.open()) if row[2]=='true']
    print(f.parent.name,len(data), 'sin inferencia',sum(float(r[4])==0 for r in data))
    for i in [3,4,5]:
        v=[float(r[i]) for r in data if i!=5 or float(r[4])>0]
        print(i,s.mean(v),s.median(v),min(v),max(v))
    if f.name=='camera.csv':
        log=(f.parent/'ejecucion.log').read_text()
        print('network',log.count('Active default network:'),log.count('1'+chr(10)+'Wifi is disabled'+chr(10)+'Active default network: none'),log[-90:])
    d=json.loads((f.parent/'photos.json').read_text())
    print('init',d['init_ms'])
    t=[]
    for name,rows in d.items():
        if name.endswith('.png'):
            print(name,len(rows),[(b['class'],b['score'],b['accepted']) for b in rows[0]['boxes']])
            assert all(r['boxes']==r0['boxes'] for r,r0 in zip(rows,ref[name],strict=True))
            t.extend(row['total'] for row in rows)
    print(len(t),s.mean(t),s.median(t),sorted(t)[113])
