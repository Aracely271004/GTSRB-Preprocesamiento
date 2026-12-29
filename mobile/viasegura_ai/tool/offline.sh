#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")/../../.."
app=pe.edu.unsaac.viasegura_ai
adb_usb() { adb -d "$@"; }
private() { adb_usb shell run-as "$app" "$@"; }
fail() { echo "ERROR: $*" >&2; exit 1; }
[[ $(adb_usb get-state) == device ]] || fail "Comprueba ADB USB y autorización"
mkdir -p results/android_092
out=$(mktemp -d "results/android_092/offline-$(date +%Y%m%d-%H%M%S)-XXXX")
echo "Evidencias: $PWD/$out"
exec > >(tee "$out/ejecucion.log") 2>&1
check_network() {
    local state
    state=$(adb_usb shell 'settings get global airplane_mode_on
cmd wifi status | head -1
dumpsys connectivity | grep -E "Active default network:|^  NetworkAgentInfo\{" | cut -c1-85')
    date -Is
    echo "$state"
    [[ $state == $'1\nWifi is disabled\nActive default network: none' || $state == $'1\nWifi is disabled\nActive default network: null' || $state == $'1\nWifi is disabled\nActive default network: -1' ]] ||
        fail "Se requiere modo avión, Wi-Fi apagado y ausencia de redes activas. Se detuvo la prueba."
}
check_network
private ls files | grep -E '\.png$' | sort > "$out/lista.txt"
cat > "$out/hashes.txt" <<'EOF'
7d451ee06ed2809bc7360d9622f22d1045bea62f9f5cc401aed7147f64e7c0b5  00041_una_senal.png
a58f21fb5162eeccee8a56116108f61f87586f51e32d90f55354a75348087ed5  00054_movimiento_severo.png
eed3dccf4784d0b3121cf2e147e47f2df08b205cdd2dacb275572a2dd36191a4  00054_original.png
3b4e70cd703132dfcb8359a685392b230547883e6b6cb2e6b41dacba2af93b26  00331_sin_anotaciones.png
EOF
diff -u <(awk '{print $2}' "$out/hashes.txt") "$out/lista.txt"
while read -r hash file; do
    [[ $(private sha256sum "files/$file") == "$hash  files/$file" ]] || fail "$file: SHA-256"
done < "$out/hashes.txt"
adb_usb shell am force-stop "$app"
if private test -f files/run.json; then
    adb_usb exec-out run-as "$app" cat files/run.json > "$out/anterior.json"
    [[ -s $out/anterior.json ]] || fail "Copia previa vacía"
    private rm files/run.json
fi
check_network
adb_usb shell am start -W -n "$app/.MainActivity" --ez fixtures true
pid=$(adb_usb shell pidof "$app")
[[ -n $pid ]] || fail "Proceso ausente"
deadline=$((SECONDS+600))
until private test -s files/run.json; do
    (( SECONDS < deadline )) || fail "Tiempo agotado"
    [[ $(adb_usb shell pidof "$app") == "$pid" ]] || fail "Proceso interrumpido"
    sleep 2
    check_network
done
sleep 1
check_network
adb_usb exec-out run-as "$app" cat files/run.json > "$out/offline.json"
adb_usb logcat -d --pid="$pid" -v threadtime > "$out/app.log"
python3 - "$out" <<'PY'
import csv,json,statistics,sys
from pathlib import Path
folder=Path(sys.argv[1])
data=json.loads((folder/'offline.json').read_text())
print('Inicialización ms:',data.pop('init_ms'))
if set(data)!=set((folder/'lista.txt').read_text().splitlines()):
    sys.exit('Lote incompleto')
with (folder/'offline.csv').open('w',newline='') as f:
    writer=csv.writer(f)
    writer.writerow(['scene','stage_ms','mean','p50','p95'])
    for scene,rows in data.items():
        if len(rows)!=30:
            sys.exit('Faltan mediciones en '+scene)
        print(scene,len(rows),'ejecuciones, cajas:',sorted({len(r['boxes']) for r in rows}))
        for key in ('pre','det','post','cls','total'):
            values=sorted(r[key] for r in rows)
            writer.writerow([scene,key,statistics.mean(values),statistics.median(values),values[28]])
PY
# Solo pulsar el control identificado dentro de la aplicación.
xml=/data/local/tmp/via92-$$.xml
trap 'adb_usb shell rm -f "$xml"' EXIT
dump() {
    adb_usb shell uiautomator dump "$xml" >/dev/null
    adb_usb exec-out cat "$xml" > "$out/ui.xml"
}
dump
read -r x y < <(python3 - "$out/ui.xml" <<'PY'
import re,sys,xml.etree.ElementTree as ET
for node in ET.parse(sys.argv[1]).iter('node'):
    if node.get('package')=='pe.edu.unsaac.viasegura_ai' and node.get('content-desc')=='Último lote local':
        a,b,c,d=map(int,re.findall(r'\d+',node.get('bounds')))
        print((a+c)//2,(b+d)//2)
        break
else:
    sys.exit('Desbloquea la pantalla y mantén la aplicación visible')
PY
)
adb_usb exec-out screencap -p > "$out/inicio.png"
adb_usb shell input tap "$x" "$y"
sleep 2
dump
grep -q 'pe.edu.unsaac.viasegura_ai' "$out/ui.xml" || fail "La aplicación perdió el foco"
adb_usb exec-out screencap -p > "$out/informe.png"
check_network
echo "PRUEBA COMPLETA · 120 mediciones · $PWD/$out"
