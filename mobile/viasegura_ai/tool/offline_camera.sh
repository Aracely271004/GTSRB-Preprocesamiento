#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")/../../.."
app=pe.edu.unsaac.viasegura_ai
adb_usb() { adb -d "$@"; }
private() { adb_usb shell run-as "$app" "$@"; }
fail() { echo "ERROR: $*" >&2; exit 1; }
[[ $(adb_usb get-state) == device ]] || fail "Comprueba ADB USB y autorización"
mkdir -p results/android_093
out=$(mktemp -d "results/android_093/offline-$(date +%Y%m%d-%H%M%S)-XXXX")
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
[[ $(private ls files | grep -c '\.png$') == 4 ]] || fail 'Se necesitan las cuatro fotos de validación'
start=$(private cat files/live93.csv 2>/dev/null | wc -l || true)
echo "Mantén el teléfono desbloqueado y quieto, cámara trasera hacia una escena de prueba."
adb_usb shell am start -S -W -n "$app/.MainActivity"
echo "Pulsa Iniciar reconocimiento. Esperando 30 ventanas activas de dos segundos."
deadline=$((SECONDS+180))
pid=$(adb_usb shell pidof "$app")
while (( SECONDS<deadline )); do
    check_network
    [[ $(adb_usb shell pidof "$app") == "$pid" ]] || fail 'Proceso interrumpido'
    if ! private test -f files/live93.csv; then sleep 2; continue; fi
    private cat files/live93.csv | tail -n "+$((start+1))" > "$out/camera.csv"
    count=$(grep -c ',true,' "$out/camera.csv" || true)
    if ((count>=30)); then
        grep -q ',true,' "$out/camera.csv"
        break
    fi
    sleep 2
done
((count>=30)) || fail "Tiempo agotado"
awk -F, '$3=="true" && $4>0 && $5>0 && $6>0 {ok++} END{exit !(ok>=25)}' "$out/camera.csv" || fail "Comprueba la vista y la inferencia"
check_network
echo "Detén el reconocimiento. Iniciando el control de fotos en 5 segundos."
sleep 5
check_network
if private test -s files/run.json; then private mv files/run.json "files/prev93-$(date +%s).json"; fi
adb_usb shell am start -S -W -n "$app/.MainActivity" --ez fixtures true
deadline=$((SECONDS+600))
while (( SECONDS<deadline )); do
    check_network
    adb_usb exec-out run-as "$app" cat files/run.json > "$out/photos.json"
    if python3 - "$out/photos.json" <<'PY'
import json,sys
try:
    data=json.load(open(sys.argv[1]))
    data.pop("init_ms")
    assert len(data)==4 and all(len(rows)==30 for rows in data.values())
except (ValueError,KeyError,AssertionError):
    sys.exit(1)
PY
    then
        check_network
        echo "Prueba completa: $out"
        exit 0
    fi
    sleep 3
done
fail "No se completó el lote"
