# Índice de evidencias · voz

- cierre.py lee los tres lotes anteriores y contrasta cada caja de las fotos
  con la corrida normal. cierre.txt conserva las ventanas originales y métricas.
- device.txt contiene la sesión en teléfono con la red habitual y umbrales
  congelados. El reloj es elapsedRealtime en ms, salvo inferencia_ms, calculada
  con nanoTime. decisiones contiene identificadores aceptados o abstención
  seguida de la probabilidad máxima. No incluye coordenadas ni imágenes.
- Ejecutar `python3 results/android_094/resumen.py results/android_094/device.txt`
  para producir device.csv con las duraciones y un resumen por consola.
  La etiqueta prueba indica el ejemplo manual. Las demás filas son de cámara.
  La cola se mide hasta la selección. onStart y onDone son eventos del motor.
- final-device.txt y panel.png documentan la repetición manual tras instalar
  la compilación definitiva. La captura se limita a los controles de voz.
- TEST-*.xml contiene 19 pruebas sintéticas y las trazas SYNTHETIC de orden,
  descarte por ausencia, repetición y caducidad. junit.log corresponde a la
  corrida aprobada. unit.log es el intento interrumpido por Gradle.
  Las pruebas de ausencia de voz y error simulan la entrada de la política.
  La prueba de pantalla y el análisis están en test.log y analyze.log.
- build.log, launch.txt y hashes.txt identifican compilación, arranque y entradas.
  El lote offline de voz se creará al ejecutar el script en una carpeta nueva.
  El rechazo por conectividad disponible se conserva en el log de ejecución.
