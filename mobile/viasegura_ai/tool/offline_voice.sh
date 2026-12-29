#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")/../../.."
app=pe.edu.unsaac.viasegura_ai
adb_usb() { adb -d "$@"; }
private() { adb_usb shell run-as "$app" "$@"; }
fail() { echo "ERROR: $*" >&2; exit 1; }
[[ $(adb_usb get-state) == device ]] || fail "Comprueba ADB USB y autorización"
mkdir -p results/android_094
out=$(mktemp -d "results/android_094/offline-$(date +%Y%m%d-%H%M%S)-XXXX")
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
command -v python3 >/dev/null || fail "Falta python3"
echo "Prueba estacionaria en interiores. No conduzcas. Las capturas incluirán la vista de la cámara."
echo "Usa una lámina de prueba sin personas ni datos personales. Mantén el teléfono desbloqueado."
adb_usb shell am force-stop "$app"
# Separate previous sessions without deleting any app diagnostics.
if private test -f files/alerts94.txt; then
    private mv files/alerts94.txt "files/$(basename "$out").txt"
fi
pull_events() {
    adb_usb exec-out run-as "$app" cat files/alerts94.txt > "$out/alerts.txt"
}
adb_usb shell am start -W -n "$app/.MainActivity"
pid=$(adb_usb shell pidof "$app")
[[ -n $pid ]] || fail "No se pudo iniciar la app"
echo "Pulsa Activar voz local, luego Probar voz. Espera a que termine e inicia el reconocimiento."
echo "Muestra una señal fija, después dos señales y luego una foto degradada. Retíralas al final."
deadline=$((SECONDS+240))
start=0
while (( SECONDS<deadline )); do
    check_network
    [[ $(adb_usb shell pidof "$app") == "$pid" ]] || fail "Se interrumpió el proceso"
    if private test -f files/alerts94.txt; then
    pull_events
    fi
    if grep -q 'fallo ' "$out/alerts.txt" 2>/dev/null; then
        adb_usb exec-out screencap -p > "$out/error.png"
        fail "Voz no disponible o error de síntesis; revisa alerts.txt"
    fi
    if [[ $start == 0 ]] && grep -q 'reconocimiento true' "$out/alerts.txt" 2>/dev/null; then
        start=$SECONDS
        [[ $(grep -c 'reconocimiento true' "$out/alerts.txt") == 1 ]] || fail "Reinicio de reconocimiento"
        echo "Registro activo durante 65 segundos. Mantén la app visible."
        adb_usb exec-out screencap -p > "$out/inicio.png"
    fi
    if ((start>0)) && grep -Eq 'reconocimiento false|sonido false' "$out/alerts.txt"; then
        fail 'Se detuvo la cámara o se desactivó el sonido antes de terminar'
    fi
    if ((start>0 && SECONDS-start>=65)); then
        adb_usb exec-out screencap -p > "$out/final.png"
        break
    fi
    sleep 2
done
((start>0 && SECONDS-start>=65)) || fail "No se completó el intervalo de cámara"
echo "Pulsa Detener y luego Silenciar ahora."
for i in {1..25}; do
    check_network
    pull_events
    if grep -q 'reconocimiento false' "$out/alerts.txt" && grep -q 'sonido false' "$out/alerts.txt"; then break; fi
    sleep 2
done
check_network
awk '/sonido true/{onSound=1} /fin_tts prueba-/{if(onSound) tested=1} /reconocimiento true/{if(tested) ok=1} END{exit !ok}' "$out/alerts.txt" || fail "Vuelve a probar la voz antes de iniciar"
python3 results/android_094/resumen.py "$out/alerts.txt"
grep -q 'voz motor=.*red=false' "$out/alerts.txt" || fail "Falta evidencia de voz local"
grep -q 'fin_tts prueba-' "$out/alerts.txt" || fail "Falta prueba de voz completa"
grep -q 'sonido true' "$out/alerts.txt" || fail "No se habilitó la voz"
grep -q 'reconocimiento false' "$out/alerts.txt" || fail "Falta Detener"
grep -q 'sonido false' "$out/alerts.txt" || fail "Falta silenciar"
[[ $(grep -c 'inferencia_ms=' "$out/alerts.txt") -ge 30 ]] || fail 'Muestras insuficientes'
read -r -p "¿Oíste claramente la prueba de voz? (sí/no/no sé): " heard
echo "$heard" > "$out/audicion.txt"
read -r -p "¿Qué alertas en vivo oíste y qué señales había? " note
echo "$note" >> "$out/audicion.txt"
echo "Registro terminado. Ya puedes restablecer Internet. Revisa $out"
