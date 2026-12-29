"""Uso: python3 auditar.py directorio_original. Solo lee la evidencia."""
from pathlib import Path
from collections import Counter, defaultdict
from datetime import datetime
import hashlib,re,statistics,sys

folder=Path(sys.argv[1])
for f in sorted(folder.iterdir()):
    if f.is_file():
        print(hashlib.sha256(f.read_bytes()).hexdigest(),f.name)
log=(folder/'ejecucion.log').read_text().splitlines()
samples=[]
for i,line in enumerate(log):
    if re.match(r'^\d{4}-\d\d-\d\dT',line):
        samples.append(datetime.fromisoformat(line))
        assert log[i+1:i+4]==['1','Wifi is disabled','Active default network: none']
print('controles',len(samples),samples[0],samples[-1],'intervalo máximo s',max((b-a).total_seconds() for a,b in zip(samples,samples[1:])))
lines=(folder/'alerts.txt').read_text().splitlines()
if '--completo' in sys.argv:
    suffix=Path(__file__).with_name('continuacion.txt').read_bytes()
    print('SHA256 suplemento',hashlib.sha256(suffix).hexdigest())
    lines.extend(suffix.decode().splitlines())
frames={}
stats=defaultdict(list)
counts=Counter()
active=None
spoken={}
starts={}
ends={}
for row in lines:
    if not row.strip(): continue
    stamp,key,*parts=row.split()
    ts=int(stamp)
    counts[key.split('=')[0]]+=1
    if key.startswith("inferencia_ms="):
        values=re.findall(r'(\w+):([0-9.]+)',row)
        assert len(values)==int(parts[0].split('=')[1])
        frames[ts]=values
        for k,v in values:
            assert (float(v)>=.67)==(k!='abstencion')
            stats[k].append(float(v))
    if key=='speak':
        assert parts[0] not in spoken
        spoken[parts[0]]=' '.join(parts[1:])
    if key=='inicio_tts':
        assert active is None and parts[0] in spoken
        active=parts[0]
        starts[active]=ts
    if key=='fin_tts':
        assert active==parts[0]
        ends[active]=ts
        active=None
print(counts,Counter(len(v) for v in frames.values()))
print('intervalo entre cuadros extremos, s',(max(frames)-min(frames))/1000)
for k,v in stats.items(): print(k,len(v),min(v),max(v))
for item in ('delay_ms','wait_ms','desde_solicitud_ms'):
    v=[int(m) for r in lines if 'category=null' not in r for m in re.findall(r'\b'+item+r'=(\d+)',r)]
    print(item,len(v),min(v),statistics.median(v),max(v))
print('mensajes',Counter(spoken.values()),'sin_fin_tts',set(starts)-set(ends))
print('pista clase delay_ms espera_ms id inicio_ms fin_ms puntuaciones_del_cuadro_de_confirmacion')
for row in lines:
    if ' confirmada ' not in row: continue
    track,category,first,confirmed=re.search(r'track=(\d+), category=(\w+), first=(\d+), confirmed=(\d+)',row).groups()
    values=[v for k,v in frames[int(confirmed)] if k==('abstencion' if category=='null' else category)]
    ident=next((k for k in starts if k.startswith('track'+track+'-')),None)
    wait=next((r.split()[2] for r in lines if ' solicitud ' in r and 'track='+track+',' in r),'-')
    print(track,category,row.split()[2],wait,ident,starts.get(ident),ends.get(ident),values)
for l in lines:
    if ' descartada ' in l or ' sonido ' in l or ' reconocimiento ' in l:print(l)
