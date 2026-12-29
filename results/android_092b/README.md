# 09.2B · Reproducción de la comparación

Z2465N ARM64, APK debug, ONNX Runtime Android 1.22.0 y OpenCV 4.11.0.
El protocolo externo declara OpenCV Python 5.1.0 y ORT 1.32.0.
Para el contraste local se usaron opencv-python-headless 5.1.0.95,
NumPy 2.6.0 y Pillow. La configuración IPP del generador histórico no
está registrada. El ensayo local alterna IPP en el mismo proceso.

Partir de los PNG privados de 09.2 y arrancar el APK instalado:

```bash
app=pe.edu.unsaac.viasegura_ai
adb shell am start -S -n "$app/.MainActivity" --ez fixtures true --ez probe true
# Esperar la actualización de files/run.json. Usar una carpeta nueva.
mkdir nueva
adb exec-out run-as "$app" tar cf - -C files probe run.json | tar xf - -C nueva
adb shell run-as "$app" cat files/area.txt
python check.py "$FIX" nueva
python ../../mobile/viasegura_ai/tool/comparar.py "$FIX" nueva/run.json
python perf.py
```

Ejecutar desde este directorio con FIX apuntando a fixtures_android.
Los subdirectorios probe se conservan localmente fuera de Git. El índice de
carpeta empieza en 1. Cada archivo RGB usa bytes HWC sin cabecera y el
tensor contiene float32 little endian CHW. Las parejas de stages.log indican
cantidad de componentes distintos y máximo absoluto. Se inspeccionó una
ejecución extra por escena antes del calentamiento. Las otras 30 por escena
verifican hashes y salidas. Para reconstruir baseline usar la ruta directa
Imgproc.resize sobre RGB8 también al ampliar, conservando el resto del código.
corrected y repeat usan FP32 solo al ampliar. El control de reducción se
añadió en repeat antes de los calentamientos. perf.py resume los lotes
guardados, con P95 por rango más próximo. Cada lote incluye tres
calentamientos excluidos del cálculo por foto.
