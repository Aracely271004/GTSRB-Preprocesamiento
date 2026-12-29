# Bitácora del proyecto — VíaSegura AI

## 26 de diciembre de 2026

### Actividades completadas

- Revisión de los contenidos de la tercera unidad.
- Análisis del proyecto de la primera y segunda unidad.
- Recopilación y revisión de diez antecedentes científicos.
- Definición preliminar de la problemática.
- Selección de Flutter con inferencia local.
- Obtención de permisos de colaborador en GitHub.
- Clonación del repositorio.
- Incorporación del notebook de la segunda unidad.
- Actualización del README.
- Publicación de la rama unidad-02.
- Creación y publicación de la rama unidad-03.

### Estado inicial del repositorio

| Rama | Commit inicial | Descripción |
|---|---|---|
| main | 5fb5bfd | Primera entrega |
| unidad-02 | f76bd82 | Segunda entrega |
| unidad-03 | f76bd82 | Base de la tercera entrega |

### Decisiones técnicas

- Entrenar los modelos mediante GPU de Google Colab.
- Conservar los checkpoints en Google Drive.
- Utilizar GitHub para código, documentación y métricas.
- Desarrollar el aplicativo Flutter mediante Codex.
- Ejecutar los modelos localmente en Android.
- Elaborar el artículo científico mediante LaTeX.
- Adaptar el reconocimiento al contexto peruano.
- Diferenciar degradación visual y deterioro físico.

### Limitaciones identificadas

- No se conservaron los checkpoints de la segunda unidad.
- Se requiere reentrenar las arquitecturas originales.
- Falta verificar la calidad y disponibilidad del dataset peruano.
- Falta validar el rendimiento de inferencia en un smartphone.

### Próximas actividades

- Preparar el entorno experimental.
- Recuperar los modelos mediante reentrenamiento.
- Guardar pesos y configuraciones.
- Evaluar el rendimiento bajo condiciones adversas.

## 28 de diciembre de 2026

### Consolidación de modelos

- Recuperación de los checkpoints históricos de CNN y ResNet18.
- Reproducción de sus métricas en el conjunto oficial de prueba.
- Reentrenamiento independiente de MobileNetV2.
- Consolidación de pesos, configuraciones y resultados.
- Separación de archivos científicos y archivos internos.

### Experimento 01: evaluación de robustez

- Identificador: 86ac3203dc644da7.
- GPU: NVIDIA Tesla T4.
- Nueve degradaciones y tres niveles de severidad.
- 168 evaluaciones modelo-condición.
- 1 761 480 inferencias del protocolo experimental.
- Bootstrap pareado con 1 000 repeticiones.
- Auditoría independiente de 186 archivos mediante SHA-256.
- Recalculo de métricas, matrices de confusión e intervalos.
- Incorporación del notebook y 16 archivos científicos.

### Resultados principales

- CNN personalizada: F1-macro degradado de 70,28 %.
- ResNet18: F1-macro degradado de 80,98 %.
- MobileNetV2: F1-macro degradado de 74,61 %.
- ResNet18 obtuvo la mejor robustez promedio.
- La oclusión y el deterioro superficial fueron las
  degradaciones más perjudiciales.
- Se identificaron errores con confianza softmax elevada.

### Decisiones

- Conservar las tres arquitecturas para los siguientes experimentos.
- Evaluar restauración tradicional y neuronal.
- Incorporar mecanismos de gestión de incertidumbre.
- Mantener los archivos de recuperación fuera del repositorio.
- Seleccionar los modelos móviles después de la evaluación integral.

### Siguiente actividad

Desarrollar el notebook 04_Restauracion_Imagenes_GTSRB.ipynb.

### Experimento 02: restauración de imágenes

- Identificador: 36353ad64cf88cd4.
- Entrenamiento de un autoencoder convolucional residual.
- Comparación con restauración clásica y clasificación directa.
- 370 947 parámetros y 15 épocas de entrenamiento.
- 504 evaluaciones modelo-condición.
- 5 284 440 inferencias de clasificación.
- Auditoría de 76 archivos mediante SHA-256.
- Recalculo de 504 métricas por condición.
- Verificación de 21 672 registros de métricas por clase.
- Compatibilidad completa con el experimento de robustez.
- Incorporación del notebook y 18 archivos científicos.

### Resultados principales de restauración

- CNN personalizada: incremento de F1-macro de 1,89 pp.
- MobileNetV2: incremento de F1-macro de 1,17 pp.
- ResNet18: incremento de F1-macro de 0,60 pp.
- ResNet18 obtuvo un F1-macro degradado de 81,58 %.
- PSNR promedio del autoencoder: 24,2334 dB.
- SSIM promedio del autoencoder: 0,7966.
- Se corrigieron 14 793 predicciones y se introdujeron
  1 408 nuevos errores acumulados.

### Decisiones técnicas

- Conservar el autoencoder como estrategia complementaria.
- Evitar aplicar indiscriminadamente la restauración clásica.
- No afirmar que es posible recuperar toda la información
  perdida por oclusión o deterioro severo.
- Evaluar clasificadores entrenados directamente con
  degradaciones simuladas.
- Mantener los checkpoints y respaldos completos en Drive.
- Incorporar mecanismos de abstención ante incertidumbre.

### Siguiente actividad

Desarrollar el notebook 05_Entrenamiento_Robusto_GTSRB.ipynb
y comparar el reconocimiento directo de imágenes degradadas
frente a la restauración previa a la clasificación.

### Experimento 03: entrenamiento robusto

- Identificador: e83054c85a9b571a.
- Ajuste fino de CNN personalizada, MobileNetV2 y ResNet18.
- Aumentación dinámica mediante nueve familias de degradación.
- Conservación de las particiones originales de GTSRB.
- Selección de checkpoints mediante validación.
- 168 nuevas evaluaciones modelo-condición.
- 672 registros comparativos entre cuatro estrategias.
- 1 761 480 nuevas inferencias.
- Bootstrap pareado estratificado con 1 000 repeticiones.
- Auditoría independiente de 191 archivos mediante SHA-256.
- Recalculo de 7 224 registros de métricas por clase.
- Verificación de 37 254 registros de matrices de confusión.
- Reproducción de seis intervalos de confianza.
- Incorporación del notebook y 21 archivos científicos.

### Resultados principales del entrenamiento robusto

- CNN personalizada: F1-macro degradado de 81,42 %.
- MobileNetV2: F1-macro degradado de 85,68 %.
- ResNet18: F1-macro degradado de 92,84 %.
- ResNet18 obtuvo un F1-macro original de 98,49 %.
- ResNet18 alcanzó 90,13 % ante deterioro superficial severo.
- Reducción del error de alta confianza de ResNet18
  de 6,05 % a 0,57 %.
- Se corrigieron 124 061 predicciones y se introdujeron
  13 873 nuevos errores acumulados.

### Decisiones técnicas

- Priorizar el entrenamiento robusto como estrategia principal.
- Conservar la restauración como alternativa complementaria.
- Mantener las tres arquitecturas como candidatas móviles.
- No seleccionar definitivamente el modelo sin evaluar
  latencia, tamaño y rendimiento en Android.
- Incorporar mecanismos de calibración y abstención.
- Validar posteriormente sobre señales de tránsito locales.
- Conservar checkpoints y respaldos completos en Drive.

### Próximas actividades

- Evaluación de calibración, incertidumbre y abstención.
- Detección de señales en escenas completas.
- Adaptación experimental a señales de tránsito peruanas.
- Exportación e integración de modelos móviles.

## Calibración e incertidumbre - 28/12/2026

### Participación

- Aracely Fiorela Corampa Palacios:
  implementación del notebook 06, auditoría
  preliminar, pruebas sintéticas y publicación
  en la rama feature/calibracion.
- Timoteo Quispe Merma:
  ejecución en Google Colab, diagnóstico de
  precisión numérica, interpretación científica
  y consolidación de resultados.

Commit inicial de implementación: `326ae88`.

### Ejecución experimental

- GPU Tesla T4.
- Seis clasificadores congelados.
- 28 condiciones experimentales.
- 3 522 960 inferencias principales.
- Val-A y Val-B separadas por secuencias.
- Decisiones congeladas antes de evaluar test.

### Enmienda metodológica: FP32 y FP16

Durante el control de compatibilidad de validación
se encontraron diferencias numéricas respecto
a los experimentos anteriores, realizados con
precisión mixta FP16.

En CNN robusta, bajo iluminación severa,
la concordancia FP32 fue de 99,2446 %.

La inferencia complementaria mediante FP16
reprodujo las predicciones históricas con una
concordancia del 100 %.

Antes de evaluar test se incorporó un control
complementario para verificar estas discrepancias.

Se conservaron los logits FP32 y las tolerancias
originales de accuracy y F1-macro.

La enmienda no modificó el identificador del
experimento ni las reglas de selección de
temperaturas y umbrales.

### Resultados

- ResNet18 robusta: cobertura 93,81 %,
  riesgo selectivo 0,67 %.
- CNN robusta: cobertura 75,95 %,
  riesgo selectivo 0,67 %.
- MobileNetV2 robusta: cobertura 83,14 %,
  riesgo selectivo 0,91 %.

Se identificaron limitaciones importantes
ante oclusión y deterioro severos.

### Almacenamiento

Run ID: `ade1474f124136e5`.

El experimento completo se conserva en Google Drive.

Se incorporaron 47 archivos al directorio
results/calibracion, incluido el inventario original.
Los logits y los identificadores individuales
permanecen en el almacenamiento experimental.

Los notebooks 01 al 05 permanecen sin modificaciones.

## Detección y entrenamiento robusto - 28/12/2026

### Notebook 07

- Implementación de YOLOv8n sobre GTSDB.
- Particiones de 480, 120 y 300 escenas.
- Detector de una clase.
- Corrección de una anotación duplicada exacta.
- Selección del umbral de confianza mediante validación.
- Evaluación de robustez frente a cinco degradaciones.
- Run ID: `aaa114b5c642b2d5`.

### Notebook 07B

- Ajuste fino del detector mediante degradaciones.
- Entrenamiento con 960 imágenes, incluyendo aumentación.
- Validación interna con 240 imágenes.
- GPU Tesla T4.
- 16 épocas ejecutadas.
- Mejor época: 8.
- Tiempo de entrenamiento: aproximadamente 13,15 minutos.
- Run ID: `601ad1f144927893`.

### Resultados experimentales

- AP50 degradado medio: 85,24 % a 89,74 %.
- Recall degradado medio: 77,65 % a 84,62 %.
- F1 mixto: 86,79 % a 90,37 %.
- AP50 severo medio: 74,01 % a 83,21 %.
- Recall severo medio: 65,15 % a 76,12 %.
- Mejora del AP50 en movimiento severo: 30,61 pp.
- Mejora del AP50 en ruido severo: 13,92 pp.

### Decisión experimental

YOLOv8n robusto fue seleccionado mediante validación,
con umbral de confianza de 0,60.

El checkpoint original se conservó sin modificaciones.

### Consolidación de evidencias

- Detector original: 42 archivos experimentales verificados.
- Detector robusto: 60 archivos experimentales verificados.
- Inventarios originales conservados.
- Total de evidencias verificadas: 102.
- Errores de integridad: 0.

Los checkpoints y las predicciones individuales
permanecen en Google Drive.

### Siguiente actividad

Exportación ONNX, cuantización de clasificadores,
verificación de equivalencia y comparación de latencia
y tamaño de los modelos candidatos.

## Exportación y paridad ONNX - 29/12/2026

### Notebook 08

- Run ID: `fda64364a3d3f7b1`.
- Exportación y evaluación de modelos ONNX.
- Selección de ResNet18 robusta FP32.
- Concordancia del detector limpio: 92,05 %.
- Paquete móvil: NO APTO.

### Notebook 08B

- Run ID: `cbf6d7ccaffd8b2f`.
- Auditoría independiente del detector ONNX.
- Implementación alternativa de NMS mediante NumPy.
- Reproducción del resultado anterior.
- Identificación de 12 cajas discordantes en seis escenas.
- Paquete móvil: NO APTO.

### Notebook 08C

- Run ID: `373fa3982b8b8aea`.
- Evaluación de 56 formulaciones geométricas.
- 672 comprobaciones sintéticas.
- Selección de escalado efectivo independiente por eje.
- Reproducción de 315 de 315 cajas operativas.
- Concordancia del 100 % en las tres condiciones.
- Nueve controles obligatorios superados.
- Resolución de las discrepancias geométricas.
- Paquete móvil: APTO para integración experimental.

### Integridad y reproducibilidad

Se incorporaron tres notebooks ejecutados y
55 archivos experimentales, conservando además
los tres inventarios de origen.

Los modelos originales permanecen sin modificaciones.

No se utilizaron imágenes de test ni se realizó
reentrenamiento durante estas auditorías.

El paquete móvil definitivo se conserva fuera
del repositorio como artefacto de despliegue:

`geometria_movil_373fa3982b8b8aea.zip`

### Decisión

Se cierra la etapa experimental de exportación
y paridad ONNX.

La siguiente etapa corresponde al desarrollo
del prototipo móvil offline mediante Flutter.

### Fase 09 · Inferencia Android experimental

Base 51cb2cb, rama feature/prototipo-movil. Run 373fa3982b8b8aea,
8/8 hashes verificados. Flutter analyze limpio, flutter test 1/1, APK debug
arm64 instalado en Z2465N. Diagnóstico nativo en el teléfono con ORT CPU
1.22.0 y OpenCV 4.11.0 como dependencia de imagen. Geometría 12/12,
tres cajas, máximo absoluto conjunto de cajas y confianza 6.1035156e-5,
salida cruda 0.0043945312 (informativa), logits 3.8146973e-6.
Clase 0 en ambos ejemplos con 0.9961719153410254 y 0.9990054654171564,
ambos aceptados. Abstención comprobada con logits uniformes artificiales.
Pendientes foto local desde selector, modo avión y validación externa.

### Fase 09.2 · Validación de PNG en Z2465N

27 archivos verificados por SHA-256. El control Python 00054 indica tres
cajas y errores cero respecto al histórico. Corrección Kotlin del margen
flotante antes de floor/ceil. ORT 1.22.0 CPU, OpenCV Android 4.11.0.
Primera medición opencv411, contraste opencv510 y repetición normal
con la versión 4.11.0. Con 5.1.0 se observaron diferencias de hasta
0.09048 px y dos recortes distintos. Se conserva 4.11.0.
APK debug compilado e instalado, flutter analyze limpio y flutter test 1/1.
La corrida normal tardó 637.91 ms en inicializar sesiones. Las 120 muestras
reprodujeron conteos, clases y decisiones. Tres ROI ampliadas incumplen
paridad de logits. Comprobación sin red completada en la entrada siguiente.

### 09.2 · Revisión del lote offline del 29 de diciembre de 2026

El intento 01:23:34 se detuvo con red 183 activa. El lote
results/android_092/offline-20261229-012455-L81s registró arranque COLD
y 22 controles entre 01:24:55 y 01:25:48 (-05:00). En todos, modo avión
activo, Wi-Fi deshabilitado y red predeterminada ausente. Intervalo máximo
8 s. Las capturas inicio e informe y el XML corroboran el diagnóstico.
La dirección 127.0.0.1 del servicio debug es local.

anterior.json y normal.json tienen el mismo SHA-256. Se cotejaron las
120 listas de cajas completas por escena e iteración, incluidos hashes RGB,
logits y decisiones, con igualdad exacta. Se recalcularon las 20 filas
por corrida desde JSON y se verificaron ambos CSV. Inicialización normal
637,91 ms y offline 586,35 ms. Se conserva la limitación frente a Python.

### 09.2B · 29 de diciembre de 2026 · Paridad numérica

Python OpenCV 5.1.0 y Android 4.11.0. Se instrumentaron bajo el extra
debug probe los recortes RGB, resize sin bordes, padding y tensores.
La discrepancia se observó primero en INTER_CUBIC sobre uint8. En Python
sin IPP se reprodujeron las ampliaciones Android salvo un componente.
Con IPP se reprodujeron las referencias. Se desconoce el backend original.
En ruido sintético 13×17, centros de medio píxel y redondeo al entero más
cercano dieron cero diferencias; truncar dio 1106 y alinear esquinas 2253.
Los bordes sintéticos dieron valores fuera de 0–255 antes de saturar.
La evidencia localiza el error en la ruta de interpolación de 8 bits,
sin aislar una instrucción CPU concreta.

Tras ampliar en FP32 se obtuvo igualdad de tensores y paridad de salidas
en corrected y repeat. Detector idéntico en cajas y confianza. El control
sintético INTER_AREA 96×72 pasó en el dispositivo. La ROI real 48×45
mantiene tamaño. La media integrada pasó de 304,12 ms en baseline a
310,35 y 307,92 ms; postproceso de 3,39 a 3,44 y 3,49 ms. La variación
del detector también contribuye. Faltan corridas intercaladas con control
térmico para estimar el coste causal. APK debug instalado, análisis limpio,
prueba Flutter 1/1. Evidencias en results/android_092b. La prueba en modo
avión de 09.2 corresponde al APK anterior.

### 09.3 · Cámara trasera · Z2465N · Android 16

APK debug ARM64 instalado. Se corrigió el fallo UnsatisfiedLinkError del
primer inicio cargando OpenCV antes de construir Mat. Tras la corrección
hubo 48 ventanas activas (94,736 s entre primer y último cierre) con dos
rotaciones por ADB, vertical a horizontal y vuelta a la orientación original.
Media de ventanas 27,08 FPS de vista, 2,70 inferencias/s y 358,93 ms de
procesamiento. Mediana de latencias medias 311,80 ms y máximo 1007,80 ms.
Se observó variabilidad. La prueba breve no mide estabilidad térmica prolongada.
Se comprobó Detener y ausencia de clientes activos al pasar al diagnóstico.
Solicitud Android observada y permiso concedido. Rechazo y ajustes se
ejercitaron con mocks de Flutter. Análisis limpio, tres pruebas aprobadas.

Fotos: 120 mediciones, 1/0/3/0 cajas en orden alfabético y cuatro tensores
conformes. Error máximo de logits 4,134e-6 y de probabilidades 7,653e-9.
En la proyección de fotos de referencia, IoU máxima con anotación por caja
entre 0,7503 y 0,8978. Dos cajas quedan fuera del recorte vertical centrado.
Esta prueba matemática no comprueba físicamente la transformación del sensor.
La vista en vivo inspeccionada indicó sin detecciones. Falta verificar
señales visibles en vivo, abstención real y funcionamiento offline del APK
nuevo. El script se detuvo con red activa como se esperaba. Evidencias
separadas en results/android_093. Sin cambios a modelos ni calibración.

### Cierre 09.3 · Segunda sesión sin red y contraste

Se conservaron ambos subdirectorios de pruebas completadas y la interrupción
inicial con red activa. El análisis de solo lectura se reproduce con
`python3 results/android_094/cierre.py`. Los registros originales conservan
sus fechas y rutas. No se dispone de muestreo de red equivalente para la
sesión normal. El prototipo registró estas medias de ventanas activas:

| Sesión | Ventanas | Sin inferencias | FPS vista | inf/s | Media ms con actividad | Mediana ms | Media fotos ms |
|---|---:|---:|---:|---:|---:|---:|---:|
| Normal | 48 | 0 | 27,08 | 2,70 | 358,93 | 311,80 | 370,55 |
| Offline 01:59 | 30 | 2 | 29,37 | 3,00 | 286,93 | 280,35 | 353,33 |
| Offline 02:15 | 30 | 1 | 29,63 | 3,10 | 294,19 | 291,56 | 352,38 |

Cada control de red registró modo avión activo, Wi-Fi desactivado y ausencia
de red predeterminada, 71/71 y 47/47 respectivamente. Son observaciones
periódicas. Los conteos de cámara corresponden al intervalo extraído por
el script, que puede incluir solo el comienzo de una sesión más larga.
El segundo lote tuvo 29 ventanas con inferencia de 30 activas, frente a
28/30 en el primero. Las sesiones finalizaron; la duración, temperatura,
orientación y contenido de escena no están igualados entre condiciones.
La latencia es una media de promedios por ventana, sin los ceros de ventanas
sin inferencia. No puede atribuirse una mejora de velocidad a la desconexión.

Los JSON de fotos sí permiten comparar predicciones. Se verificó igualdad
exacta de las listas completas de cajas en 120 pares por lote frente al
normal. En 00041 aparece clase 38 (paso por derecha, p=0,999733).
En 00054 original aparecen 27 (peatones, 0,999582), 0 (20 km/h, 0,956709)
y 38 (paso por derecha, 0,999996). Las cuatro ROI fueron aceptadas en
cada repetición. Movimiento severo y la escena sin anotaciones dieron
cero cajas. En cada lote hubo 120 aceptaciones, cero abstenciones y 60
ejecuciones sin clasificar. Los CSV en vivo de 09.3 carecen de predicciones,
así que no acreditan clases, abstenciones ni ajuste visual del overlay.

### 09.4 · Voz local y política temporal

Se mantuvieron detector, clasificador, geometría, bicúbica FP32, umbrales y
temperatura. Se añadió una política Kotlin y un adaptador de síntesis Android
controlado desde Flutter. APK debug ARM64 instalado por ADB en Z2465N.
Análisis limpio, tres pruebas Flutter y 19 pruebas JVM aprobadas. Hubo un
primer fallo de memoria en Gradle. La prueba aislada con un trabajador y
compilación Kotlin en proceso pasó. Se repitió la compilación del APK
en serie tras un problema de metadatos de Gradle.

En cámara 09.4 se registraron 135 inferencias, media 344,01 ms y mediana
325,15 ms. Quince cajas aceptadas y 19 abstenciones son observaciones por
cuadro. La pista 5 mantuvo clase 39 con puntuaciones 0,996933, 0,975781 y
0,993230. La pista 8 produjo solo el aviso genérico tras abstenciones
0,635083, 0,539539, 0,568730 y 0,524093. Se comprobó el paso de estados
en cámara, sin anotación física del encuadre. No se acreditan clase correcta,
alineación visual ni audición. Las decisiones de descarte con etiquetas
SYNTHETIC son pruebas JVM, no sucesos de conducción.

| Evento | Confirmación ms | Cola ms | speak a onStart ms | Primera observación a onStart ms |
|---|---:|---:|---:|---:|
| Prueba manual | — | — | 211 | — |
| Clase 39 | 745 | 1 | 134 | 944 |
| Genérica | 1212 | 0 | 138 | 1414 |

Los tiempos son monotónicos, en ms. Confirmación empieza al terminar la
primera inferencia de la pista. Cola termina cuando se elige la alerta.
La preparación y verificación del motor ocurren antes de speak. El callback
se procesa en el hilo principal; no mide la salida acústica. Hubo inicio y
fin del motor en los tres casos, sin solapamiento. Tras reinstalar el APK
final se repitió la prueba manual con 166 ms hasta el callback y 3599 ms
hasta fin desde el inicio. Motor com.google.android.tts, es-ES-language,
red=false. No se midió tráfico del motor ni hubo verificación auditiva por
un observador. El script detuvo el intento conectado. Queda pendiente la
prueba en modo avión para voz y el contraste visual de campo en interiores.

Datos y procedimientos en results/android_094. Mantener separados el
diagnóstico sintético, los callbacks físicos y la observación humana.

### 09.4 · Auditoría de voz offline · 29/12/2026, 02:52:51 −05:00

Se conservaron los cuatro archivos originales. El control awk dio salida 1:
el reconocimiento empezó 7379 ms antes del sonido, sin fin de la prueba
manual previo al inicio. La copia de la laptop terminó durante la locución 15.
Por USB se verificó identidad byte a byte del prefijo y se guardó la
continuación hasta silenciar en results/android_094/revision_025251.
La alerta 15 terminó; la 16 fue cancelada al detener. Hay 15 fines del
motor, sin solapamiento observado, y 57/57 controles de red compatibles
con aislamiento. El usuario confirmó que oyó claramente el aviso de clase
39; no identificó el número de pista ni aportó anotación visual sincronizada.
El lote completo contiene 254 aceptaciones y 38 abstenciones. Las dos pistas
genéricas confirmadas desaparecieron antes de salir de cola. Se registraron
13 supresiones de repetición. El resultado funcional de voz offline cuenta
con confirmación humana y trazas. La validación automática de la secuencia
manual sigue pendiente. Véase el informe de revisión y completo.txt.

### Estado final del prototipo móvil

VíaSegura AI se entrega como prototipo académico funcional experimental
para Android, con detección YOLOv8n, clasificación ResNet18 mediante ONNX,
reconocimiento por cámara, análisis de fotografías y asistencia auditiva local.

#### Verificaciones finales

- Flutter analyze: sin incidencias.
- Flutter test: 3/3 pruebas aprobadas.
- Pruebas unitarias Android: BUILD SUCCESSFUL.
- APK debug: versión 1.0.0+1.
- Paquete: pe.edu.unsaac.viasegura_ai.
- Tamaño del APK: 296632242 bytes.
- Integridad y firma del APK verificadas.
- Modelos ONNX contrastados con los recursos integrados en el APK.

#### Segunda prueba offline

- 59/59 controles compatibles con aislamiento de red.
- 162 inferencias.
- 127 cajas aceptadas y 12 abstenciones.
- 13 síntesis solicitadas, iniciadas y finalizadas.
- Latencia media: 722,39 ms.
- Latencia mediana: 740,03 ms.
- Latencia máxima: 938,30 ms.

El protocolo automático quedó incompleto por una omisión manual
del paso Detener. No se confirmó un fallo del botón.

#### Limitaciones y trabajo futuro

- Optimizar la latencia de inferencia.
- Evaluar la fragmentación del seguimiento espacial.
- Reducir posibles repeticiones entre pistas.
- Validar la correspondencia entre predicciones y señales físicas.
- Completar el protocolo automatizado de cierre offline.
- Verificar la compilación desde una copia limpia.
- Revisar las licencias de distribución de modelos y dependencias.

El prototipo no constituye un sistema certificado de seguridad vial
ni sustituye la atención del conductor.
