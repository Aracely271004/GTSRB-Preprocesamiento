"""Procesar el log privado descargado por ADB. Solo biblioteca estándar."""
from pathlib import Path
from statistics import mean,median
import sys,re,csv

path=Path(sys.argv[1])
rows=path.read_text().splitlines()
times=[]
detections=[]
pending={}
confirmation=wait=None
with path.with_suffix('.csv').open('w',newline='') as out:
    table=csv.writer(out)
    table.writerow(['id','confirmacion_ms','cola_ms','speak_a_onStart_ms','observacion_a_onStart_ms','onStart_a_onDone_ms','mensaje'])
    for line in rows:
        raw,event,*rest=line.split()
        t=int(raw)
        if event.startswith('inferencia_ms='):
            times.append(float(event.split('=')[1]))
            detections.extend(re.findall(r'(\d+|abstencion):[0-9.]+',line))
        elif event=='solicitud':
            first,confirmed=map(int,re.search(r'first=(\d+), confirmed=(\d+)',line).groups())
            confirmation=confirmed-first
            wait=int(rest[0].split('=')[1])
        elif event=='speak':
            pending[rest[0]]=(confirmation,wait,first if confirmation!=None else None,' '.join(rest[1:]))
            confirmation=wait=None
        elif event=='inicio_tts' and rest[0] in pending:
            pending[rest[0]]+= (t,int(rest[1].split('=')[1]))
        elif event=='fin_tts' and rest[0] in pending:
            delay,q,origin,text,start,tts=pending.pop(rest[0])
            table.writerow([rest[0],delay,q,tts,start-origin if origin!=None else None,t-start,text])
print('Inferencias:',len(times))
if times:
    print('Media, mediana, máximo (ms):',mean(times),median(times),max(times))
print('Cajas aceptadas:',len(detections)-detections.count('abstencion'),'abstenciones:',detections.count('abstencion'))
print('TTS pendientes o interrumpidas:',list(pending))
