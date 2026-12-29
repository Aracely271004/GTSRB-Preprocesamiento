
# Preprocesamiento del Dataset GTSRB

## 1. Descripción del proyecto

Proyecto académico del curso de Visión Computacional.

Se realiza el análisis exploratorio, validación y
preprocesamiento del German Traffic Sign Recognition
Benchmark (GTSRB), un conjunto de imágenes de señales
de tránsito alemanas.

El propósito es preparar imágenes estandarizadas para
el entrenamiento posterior de modelos de clasificación
mediante redes neuronales convolucionales (CNN).

## 2. Objetivos

- Analizar la distribución de las 43 clases.
- Evaluar dimensiones, brillo, contraste y nitidez.
- Comparar técnicas de procesamiento con OpenCV.
- Verificar la integridad de imágenes y etiquetas.
- Dividir los datos evitando compartir secuencias.
- Generar imágenes estandarizadas de 48x48 píxeles.

## 3. Características del dataset

| Característica | Valor |
|---|---|
| Dataset | GTSRB |
| Categorías | 43 |
| Imágenes originales | 51 839 |
| Entrenamiento oficial | 39 209 |
| Prueba oficial | 12 630 |
| Formato original | PPM |
| Lenguaje | Python 3.12 |

## 4. Tecnologías utilizadas

- Python
- OpenCV
- NumPy
- Pandas
- Matplotlib
- Seaborn
- scikit-learn
- Jupyter Notebook
- Visual Studio Code

## 5. Análisis exploratorio

Se realizaron análisis de:

- Distribución de imágenes por clase.
- Dimensiones y resoluciones.
- Brillo medio y contraste global.
- Nitidez mediante varianza del Laplaciano.
- Comparación de filtros Gaussiano, mediana y bilateral.
- Corrección gamma y ecualización CLAHE.
- Regiones de interés (ROI).

Se identificó un desbalance de clases y variaciones
considerables de iluminación y resolución.

## 6. Preprocesamiento implementado

El procedimiento final comprende:

1. Lectura de imágenes originales.
2. Recorte ROI con margen adicional del 10 %.
3. Redimensionamiento proporcional a 48x48 píxeles.
4. Relleno mediante replicación de bordes.
5. Conservación de tres canales de color.
6. Exportación a formato PNG.

Se conservaron las imágenes originales sin modificaciones.

No se aplicaron filtros ni CLAHE obligatoriamente.

La normalización al intervalo [0,1] se realizará
durante la carga de datos para entrenar los modelos.

## 7. Resultados obtenidos

| Conjunto | Imágenes |
|---|---:|
| Entrenamiento | 30 869 |
| Validación | 8 340 |
| Prueba | 12 630 |
| Total | 51 839 |

La división entrenamiento-validación se realizó
por secuencias para reducir fugas de información.

Se identificaron 1 307 grupos, sin grupos compartidos
entre entrenamiento y validación.

Las 51 839 imágenes originales superaron las
comprobaciones de integridad realizadas.

En el conjunto procesado se verificaron las rutas,
etiquetas y cantidades de todos los archivos. También
se comprobaron dimensiones, canales y tipo de dato
en una muestra de 129 imágenes.

## 8. Organización del proyecto

    GTSRB_Proyecto/
    ├── notebooks/
    │   └── 01_Analisis_Exploratorio_GTSRB.ipynb
    ├── data/
    │   └── splits/
    │       ├── train.csv
    │       └── val.csv
    ├── results/
    │   └── eda/
    ├── .gitignore
    ├── requirements.txt
    └── README.md

Los directorios data/raw, data/extracted,
data/processed y .venv están excluidos de Git.

## 9. Ejecución del proyecto

1. Instalar Python 3.12.
2. Clonar este repositorio.
3. Crear y activar un entorno virtual.
4. Instalar las dependencias de requirements.txt.
5. Descargar GTSRB desde su fuente oficial.
6. Ubicar los archivos originales en data/raw.
7. Extraerlos conservando la estructura esperada
   en data/extracted.
8. Abrir el notebook en VS Code con Jupyter.
9. Ejecutar las celdas en orden.

La ejecución completa puede tardar varios minutos.

## 10. Próximas actividades

- Implementar normalización para entrenamiento.
- Evaluar técnicas de aumento de datos.
- Entrenar una red neuronal convolucional.
- Evaluar accuracy, precisión, recall y F1-score.
- Construir una matriz de confusión.
- Comparar diferentes configuraciones de modelos.

## 11. Referencias

- German Traffic Sign Recognition Benchmark (GTSRB).
- Stallkamp et al. (2012). Man vs. Computer:
  Benchmarking Machine Learning Algorithms for
  Traffic Sign Recognition.
- Documentación oficial de OpenCV.
- Documentación oficial de scikit-learn.

## 12. Segunda unidad: entrenamiento y clasificación

Se entrenaron tres arquitecturas de aprendizaje profundo
utilizando Google Colab con aceleración GPU:

- CNN personalizada.
- ResNet18.
- MobileNetV2.

### Resultados sobre el conjunto independiente de prueba

| Arquitectura | Parámetros | Accuracy | F1-macro |
|---|---:|---:|---:|
| CNN personalizada | 99 243 | 95,68 % | 93,98 % |
| ResNet18 | 11 190 891 | 98,12 % | 97,53 % |
| MobileNetV2 | 2 278 955 | 95,59 % | 93,10 % |

ResNet18 obtuvo el mejor rendimiento general.
La CNN personalizada destacó por su reducido número
de parámetros.

Se utilizaron 12 630 imágenes independientes de prueba
y se realizaron análisis estadísticos mediante bootstrap
pareado y la prueba de McNemar con corrección de Holm.

### Notebook

[02 - Entrenamiento y clasificación GTSRB](notebooks/02_Entrenamiento_Clasificacion_GTSRB.ipynb)

## 13. Tercera unidad: evaluación de robustez

Se evaluaron tres arquitecturas sobre imágenes de GTSRB
sometidas a nueve tipos de degradaciones visuales con tres
niveles de severidad y un grupo de control.

El protocolo comprendió 168 evaluaciones modelo-condición
y 1 761 480 inferencias sobre validación y prueba.

### Resultados sobre imágenes degradadas de prueba

| Modelo | F1-macro original | F1-macro medio degradado | Caída media (pp) |
|---|---:|---:|---:|
| CNN personalizada | 93,98 % | 70,28 % | 23,69 |
| ResNet18 | 97,53 % | 80,98 % | 16,55 |
| MobileNetV2 | 92,52 % | 74,61 % | 17,90 |

ResNet18 presentó el mayor rendimiento promedio bajo
el protocolo de degradaciones simuladas.

Las oclusiones severas y el deterioro superficial fueron
las condiciones más perjudiciales para el reconocimiento.

También se identificaron predicciones incorrectas con
confianza elevada, lo que evidencia la necesidad de
evaluar mecanismos de incertidumbre y abstención.

### Reproducibilidad

- CNN personalizada: checkpoint histórico, época 38.
- ResNet18: checkpoint histórico, época 13.
- MobileNetV2: nuevo entrenamiento, mejor época 19.
- Semilla experimental: 42.
- Identificador del experimento: 86ac3203dc644da7.
- Bootstrap pareado: 1 000 repeticiones.

Se verificó independientemente la coherencia de las métricas,
matrices de confusión e intervalos de confianza mediante
las predicciones individuales almacenadas.

Las degradaciones son simuladas sobre recortes de 48 x 48.
Los resultados no constituyen una validación en carreteras reales.

### Recursos

- [Notebook de robustez](notebooks/03_Evaluacion_Robustez_GTSRB.ipynb)
- [Configuración experimental](results/robustez/config/)
- [Resultados cuantitativos](results/robustez/results/)
- [Figuras experimentales](results/robustez/figures/)

El respaldo completo de predicciones individuales se conserva
en Google Drive bajo el nombre robustez_86ac3203dc644da7.zip.

## 14. Tercera unidad: restauración de imágenes

Se compararon tres estrategias de procesamiento:

- Clasificación sin restauración.
- Restauración clásica mediante gamma, CLAHE y realce de nitidez.
- Restauración mediante un autoencoder convolucional residual.

Los tres clasificadores permanecieron congelados durante
el entrenamiento del restaurador.

El protocolo comprendió 504 evaluaciones modelo-condición
y 5 284 440 inferencias de clasificación.

### Rendimiento sobre imágenes degradadas de prueba

| Modelo | Sin restaurar | Clásica | Autoencoder |
|---|---:|---:|---:|
| CNN personalizada | 70,28 % | 71,22 % | 72,17 % |
| MobileNetV2 | 74,61 % | 74,41 % | 75,78 % |
| ResNet18 | 80,98 % | 79,73 % | 81,58 % |

Los valores corresponden al F1-macro promedio sobre
las 27 condiciones degradadas.

### Calidad de reconstrucción

| Método | PSNR (dB) | SSIM |
|---|---:|---:|
| Sin restauración | 23,1988 | 0,7556 |
| Restauración clásica | 14,2915 | 0,5851 |
| Autoencoder | 24,2334 | 0,7966 |

El autoencoder presentó sus mayores mejoras ante
condiciones de baja iluminación.

La recuperación de información visual perdida por
oclusiones y deterioro superficial fue limitada.

### Reproducibilidad

- Identificador experimental: 36353ad64cf88cd4.
- Parámetros del autoencoder: 370 947.
- Semilla experimental: 42.
- Épocas ejecutadas: 15.
- Mejor época: 15.
- Mejor pérdida L1 de validación: 0,063986.
- GPU: NVIDIA Tesla T4.

Se verificaron 76 archivos mediante SHA-256 y se
recalcularon 504 métricas por condición y 21 672
registros de métricas por clase.

Las predicciones y los valores de confianza de los
grupos de referencia coincidieron con los del
experimento de robustez.

### Recursos

- [Notebook de restauración](notebooks/04_Restauracion_Imagenes_GTSRB.ipynb)
- [Configuración experimental](results/restauracion/config/)
- [Resultados cuantitativos](results/restauracion/results/)
- [Figuras experimentales](results/restauracion/figures/)

El respaldo completo se conserva en Google Drive bajo
el nombre restauracion_36353ad64cf88cd4.zip.

## 15. Tercera unidad: entrenamiento robusto

Se realizó el ajuste fino de los tres clasificadores
originales mediante degradaciones visuales simuladas.

Durante el entrenamiento se utilizaron probabilidades
del 35 % para imágenes originales y del 65 % para
imágenes degradadas.

La selección de checkpoints se realizó exclusivamente
mediante las métricas de validación.

### Comparación de estrategias

| Modelo | Sin restaurar | Clásica | Autoencoder | Robusto |
|---|---:|---:|---:|---:|
| CNN personalizada | 70,28 % | 71,22 % | 72,17 % | 81,42 % |
| MobileNetV2 | 74,61 % | 74,41 % | 75,78 % | 85,68 % |
| ResNet18 | 80,98 % | 79,73 % | 81,58 % | 92,84 % |

Los valores corresponden al F1-macro promedio sobre
las 27 condiciones degradadas de prueba.

### Rendimiento sobre imágenes originales

| Modelo | F1-macro original | F1-macro robusto |
|---|---:|---:|
| CNN personalizada | 93,98 % | 96,24 % |
| MobileNetV2 | 92,52 % | 94,31 % |
| ResNet18 | 97,53 % | 98,49 % |

El entrenamiento robusto mejoró el rendimiento sobre
imágenes originales y degradadas.

### Validación estadística

| Modelo | Incremento accuracy (pp) | IC 95 % |
|---|---:|---|
| CNN personalizada | 10,0827 | [9,9026; 10,2554] |
| MobileNetV2 | 10,8674 | [10,6313; 11,0985] |
| ResNet18 | 11,3621 | [11,1829; 11,5347] |

Se aplicó bootstrap pareado estratificado por clase
con 1 000 repeticiones.

### Reproducibilidad

- Identificador experimental: e83054c85a9b571a.
- Semilla: 42.
- GPU: NVIDIA Tesla T4.
- Optimizador: AdamW.
- Learning rate: 0,0003.
- Batch size: 64.
- Mejor época CNN personalizada: 7.
- Mejor época MobileNetV2: 11.
- Mejor época ResNet18: 11.
- Evaluaciones nuevas: 168.
- Registros comparativos: 672.
- Inferencias nuevas: 1 761 480.

Se verificaron 191 archivos mediante SHA-256 y se
recalcularon las métricas de clasificación, matrices de
confusión e intervalos de confianza.

### Limitaciones

Las degradaciones fueron simuladas sobre recortes de GTSRB.

La oclusión severa continúa representando una limitación,
incluso después del entrenamiento robusto.

No se incluyó un grupo de control con ajuste fino
exclusivamente sobre imágenes limpias.

Se requiere validación externa, calibración de confianza
y evaluación de rendimiento en dispositivos móviles.

### Recursos

- [Notebook de entrenamiento robusto](notebooks/05_Entrenamiento_Robusto_GTSRB.ipynb)
- [Configuración experimental](results/entrenamiento_robusto/config/)
- [Resultados cuantitativos](results/entrenamiento_robusto/results/)
- [Figuras experimentales](results/entrenamiento_robusto/figures/)

El respaldo completo se conserva en Google Drive bajo
el nombre entrenamiento_robusto_e83054c85a9b571a.zip.

## Tercera unidad: clasificación selectiva

### Calibración, incertidumbre y abstención

Se evaluaron seis clasificadores congelados
(CNN personalizada, ResNet18 y MobileNetV2,
en versiones originales y robustas) mediante
Temperature Scaling y mecanismos de abstención.

El protocolo empleó 28 condiciones experimentales,
incluyendo imágenes limpias y nueve familias de
degradaciones con tres severidades.

La validación se dividió en Val-A y Val-B,
con 4 170 imágenes y 139 secuencias cada una,
sin secuencias compartidas.

Las temperaturas se ajustaron en Val-A.
Las puntuaciones de certeza y los umbrales
se seleccionaron en Val-B, antes de evaluar test.

### Resultados de calibración en prueba

Mezcla experimental: 35 % imágenes limpias
y 65 % imágenes degradadas.

| Modelo | Temperatura | ECE antes | ECE después |
|---|---:|---:|---:|
| CNN original | 1,6703 | 4,93 % | 3,31 % |
| ResNet18 original | 2,2827 | 6,57 % | 2,22 % |
| MobileNetV2 original | 2,0935 | 9,14 % | 0,28 % |
| CNN robusta | 1,0267 | 1,82 % | 2,13 % |
| ResNet18 robusta | 1,4622 | 0,71 % | 0,82 % |
| MobileNetV2 robusta | 1,3061 | 1,82 % | 0,70 % |

Temperature Scaling no modificó ninguna de las
clases predichas en validación ni en prueba.

### Resultados de clasificación selectiva

Objetivo experimental: riesgo del 1 % entre
predicciones aceptadas.

| Modelo | Umbral | Cobertura test | Riesgo test |
|---|---:|---:|---:|
| CNN original | 0,86 | 63,18 % | 0,70 % |
| ResNet18 original | 0,79 | 78,52 % | 1,21 % |
| MobileNetV2 original | 0,94 | 64,99 % | 0,76 % |
| CNN robusta | 0,87 | 75,95 % | 0,67 % |
| ResNet18 robusta | 0,67 | 93,81 % | 0,67 % |
| MobileNetV2 robusta | 0,88 | 83,14 % | 0,91 % |

ResNet18 robusta presentó el mejor compromiso
experimental entre riesgo y cobertura.

MobileNetV2 robusta constituye un candidato para
la implementación móvil, sujeto a las pruebas de
exportación, latencia y recursos del dispositivo.

Ningún modelo mantuvo puntualmente el objetivo
del 1 % sobre el conjunto de degradaciones severas.

### Limitaciones

El riesgo experimental no constituye una garantía
estadística generalizable ni una garantía de
seguridad vial.

La calibración no recupera información destruida
por degradaciones severas.

Se requiere validación externa con señales
peruanas y evaluación integrada del detector,
clasificador y mecanismo de abstención.

### Notebook y evidencias

- [Notebook 06: calibración e incertidumbre](notebooks/06_Calibracion_Incertidumbre_GTSRB.ipynb)
- [Resultados experimentales](results/calibracion/)
- [Configuración móvil](results/calibracion/config/calibracion_movil.json)
- [Curvas de riesgo-cobertura](results/calibracion/figures/06_riesgo_cobertura_test.png)

Identificador experimental: `ade1474f124136e5`.

## Tercera unidad: detección de señales de tránsito

### Detección y entrenamiento robusto con YOLOv8n

Se implementó un detector YOLOv8n de una clase
(traffic_sign) utilizando German Traffic Sign
Detection Benchmark (GTSDB).

El detector permite localizar las señales antes
de realizar su clasificación mediante los modelos
entrenados con GTSRB.

### Distribución del dataset GTSDB

| Conjunto | Escenas | Señales anotadas |
|---|---:|---:|
| Entrenamiento | 480 | 693 |
| Validación | 120 | 158 |
| Prueba | 300 | 361 |
| Total | 900 | 1212 |

Se conservaron las mismas particiones para comparar
el detector original y el detector robusto.

### Entrenamiento robusto

Se utilizaron cinco familias de degradaciones:

- Baja iluminación.
- Desenfoque de movimiento.
- Niebla.
- Lluvia.
- Ruido gaussiano.

Cada familia se evaluó en tres niveles de severidad,
obteniendo dieciséis condiciones experimentales,
incluyendo las imágenes limpias.

El entrenamiento robusto se realizó a partir del
checkpoint original, utilizando 480 imágenes limpias
y 480 imágenes aumentadas.

Se ejecutaron 16 épocas, seleccionando el checkpoint
de la época 8 mediante validación.

### Resultados sobre el conjunto de prueba

| Métrica | Original | Robusto |
|---|---:|---:|
| AP50 limpio | 95,43 % | 95,39 % |
| mAP50-95 limpio | 78,95 % | 79,13 % |
| Recall limpio | 91,41 % | 93,07 % |
| F1 limpio | 91,29 % | 93,07 % |
| AP50 degradado medio | 85,24 % | 89,74 % |
| Recall degradado medio | 77,65 % | 84,62 % |
| F1 degradado medio | 82,29 % | 87,67 % |
| F1 mixto | 86,79 % | 90,37 % |
| AP50 severo medio | 74,01 % | 83,21 % |
| Recall severo medio | 65,15 % | 76,12 % |

El F1 mixto pondera en partes iguales la condición
limpia y el promedio de las condiciones degradadas.

### Resultados ante degradaciones severas

| Condición | AP50 original | AP50 robusto |
|---|---:|---:|
| Baja iluminación | 91,77 % | 93,11 % |
| Desenfoque de movimiento | 26,00 % | 56,61 % |
| Niebla | 93,15 % | 93,03 % |
| Lluvia | 94,82 % | 95,08 % |
| Ruido gaussiano | 64,33 % | 78,25 % |

El detector robusto mejoró el AP50 medio bajo
degradaciones severas en 9,20 puntos porcentuales
y el recall medio en 10,97 puntos porcentuales.

La mejora del F1 mixto fue de 3,58 puntos porcentuales,
con un intervalo de confianza pareado del 95 %
de [2,50; 4,76] puntos porcentuales.

El bootstrap utilizó 1500 réplicas por escenas.

### Detector seleccionado

El protocolo de validación seleccionó YOLOv8n robusto
como candidato principal para su exportación.

| Característica | Valor |
|---|---|
| Resolución de entrada | 640 x 640 |
| Clases de detección | 1 |
| Parámetros | 3 138 003 |
| Tamaño del checkpoint | 6,18 MiB |
| Umbral de confianza | 0,60 |
| IoU de NMS | 0,70 |

### Limitaciones

La mejora corresponde al procedimiento completo de
entrenamiento robusto y selección del umbral.

El conjunto de prueba ya había sido evaluado en el
experimento original, por lo que las comparaciones
estadísticas se interpretan como exploratorias.

Las métricas de detección y clasificación no equivalen
al rendimiento del sistema integrado.

Se requiere validación externa con señalización peruana
y evaluación en dispositivos móviles.

### Notebooks y evidencias

- [Notebook 07: detección de señales](notebooks/07_Deteccion_Senales_Transito.ipynb)
- [Notebook 07B: entrenamiento robusto](notebooks/07B_Entrenamiento_Robusto_YOLOv8n_GTSDB.ipynb)
- [Resultados del detector original](results/deteccion/)
- [Resultados del detector robusto](results/deteccion_robusta/)
- [Comparación bajo degradaciones](results/deteccion_robusta/figures/04_curvas_test.png)
- [Mejoras ante degradaciones severas](results/deteccion_robusta/figures/05_mejora_severa_test.png)

Identificadores experimentales:

- Notebook 07: `aaa114b5c642b2d5`.
- Notebook 07B: `601ad1f144927893`.

## Exportación y paridad ONNX

Se exportaron los clasificadores candidatos y el
detector robusto YOLOv8n para su ejecución local
mediante ONNX Runtime.

El protocolo evaluó la conservación de métricas,
tamaño, latencia, calibración y abstención.

### Modelos seleccionados

| Componente | Modelo | Formato |
|---|---|---|
| Detector | YOLOv8n robusto | ONNX FP32 |
| Clasificador | ResNet18 robusta | ONNX FP32 |

### Corrección del postprocesamiento

Los notebooks 08 y 08B identificaron una concordancia
del 92,05 % de las cajas en imágenes limpias,
inferior al criterio mínimo del 98 %.

El notebook 08C identificó diferencias en la
transformación inversa del letterbox.

Se implementaron factores efectivos de escalado
independientes para los ejes horizontal y vertical,
conservando el padding entero y las coordenadas
en precisión flotante.

La formulación seleccionada reprodujo correctamente
los 12 casos geométricos sintéticos.

### Resultados definitivos de paridad

| Condición | Cajas coincidentes | Total | Concordancia |
|---|---:|---:|---:|
| Limpia | 151 | 151 | 100 % |
| Movimiento severo | 67 | 67 | 100 % |
| Ruido gaussiano severo | 97 | 97 | 100 % |
| Total | 315 | 315 | 100 % |

Se superaron los nueve controles obligatorios
frente a las referencias histórica, PyTorch CPU
y ONNX nativo.

### Rendimiento del detector exportado

| Métrica | Limpia | Movimiento severo | Ruido severo |
|---|---:|---:|---:|
| AP50 | 94,51 % | 42,28 % | 66,81 % |
| mAP50-95 | 74,79 % | 20,13 % | 49,85 % |
| Precisión | 94,04 % | 67,16 % | 93,81 % |
| Recall | 89,87 % | 28,48 % | 57,59 % |
| F1-score | 91,91 % | 40,00 % | 71,37 % |

Se conservaron las métricas del detector histórico
dentro de las tolerancias experimentales.

### Configuración móvil

| Parámetro | Valor |
|---|---|
| Detector | YOLOv8n robusto FP32 |
| Clasificador | ResNet18 robusta FP32 |
| Entrada del detector | 640x640 |
| Entrada del clasificador | 48x48 |
| Clases GTSRB | 43 |
| Umbral de detección | 0,60 |
| IoU de NMS | 0,70 |
| Temperatura | 1,4622 |
| Umbral de clasificación selectiva | 0,67 |
| Paquete comprimido | 50,82 MiB |

El paquete se aprobó para integración experimental
con el identificador `373fa3982b8b8aea`.

Los modelos y vectores de prueba se conservan como
artefactos externos de despliegue.

### Notebooks y evidencias

- [08 - Exportación y optimización](notebooks/08_Exportacion_Optimizacion_Modelos_ViaSeguraAI.ipynb)
- [08B - Auditoría de paridad](notebooks/08B_Verificacion_Paridad_Detector_ONNX_ViaSeguraAI.ipynb)
- [08C - Corrección geométrica](notebooks/08C_Correccion_Geometrica_Paridad_ONNX_ViaSeguraAI.ipynb)

Directorios experimentales:

- [Resultados de exportación](results/exportacion/)
- [Resultados de paridad](results/paridad_detector/)
- [Resultados de corrección geométrica](results/geometria_detector/)
- [Contrato móvil aprobado](results/geometria_detector/config/modelo_movil.json)

### Limitaciones

La paridad experimental se verificó sobre validación
conocida y no constituye una garantía de desempeño
en Android, detección perfecta o seguridad vial.

Se requiere evaluar el sistema integrado y realizar
una validación externa con señalización peruana.

### Fase 09 · Diagnóstico Android

Desde `mobile/viasegura_ai`, ejecutar con Python 3.10+ y el paquete descomprimido:

```bash
python3 tool/importar.py ../../../artefactos_movil/373fa3982b8b8aea
flutter pub get
flutter analyze
flutter test
flutter build apk --debug --target-platform android-arm64
adb -d install -r build/app/outputs/flutter-apk/app-debug.apk
```

El importador contrasta ocho SHA-256 con el inventario local y extrae los tensores
FP32 del NPZ para Android. Los assets se generan localmente y se incluyen en el APK.
Flutter 3.50.1 y Dart 3.14.0 usan MethodChannel para ejecutar Kotlin en un hilo
de trabajo con ONNX Runtime Android 1.22.0 CPU y OpenCV 4.11.0.

En el teléfono, pulsar «Verificar paridad» y consultar `adb logcat -s ViaSegura`.
Se comparan coordenadas a 0,002 px, confianza del detector a 1e-6 y probabilidades
a 1e-5 como criterios locales de diagnóstico. Los logits usan la tolerancia del paquete.
«Elegir imagen» procesa una foto local. La ROI usa piso y techo para cubrir la caja
continua y redondea el margen por eje al par. Los vectores empiezan en tensores
preprocesados, por lo que la equivalencia desde fotografías requiere otra prueba.

Para automatizar la misma prueba en debug, iniciar con
`adb -d shell am start -S -n pe.edu.unsaac.viasegura_ai/.MainActivity --ez smoke true`
y leer el informe tras finalizar con
`adb -d shell run-as pe.edu.unsaac.viasegura_ai cat files/paridad.txt`.

### Fase 09.2 · Lote Android experimental

Usar APK debug arm64 y ADB USB. Desde la raíz, definir FIX con la ruta
externa de fixtures_android y ejecutar con Bash y Python 3 con Pillow:

```bash
app=pe.edu.unsaac.viasegura_ai
for f in "$FIX"/imagenes/*.png; do
  adb shell -T run-as "$app" sh -c "'cat > files/$(basename "$f")'" < "$f"
done
adb shell am start -S -n "$app/.MainActivity" --ez fixtures true
# Esperar a que cambie la fecha de files/run.json antes de extraer.
adb exec-out run-as "$app" cat files/run.json > normal.json
python mobile/viasegura_ai/tool/comparar.py "$FIX" normal.json
```

Tres calentamientos y 30 muestras por PNG en orden alfabético. Tiempo
monotónico en ms desde decodificación hasta decisión, excluye lectura del
archivo y dibujo. pre incluye RGB y letterbox, det y cls incluyen creación
de tensores ORT y lectura de salidas, post incluye NMS, ROI, hashes RGB,
normalización y calibración. cls suma todas las ROI y vale cero sin cajas.
P50 mediana y P95 rango 29 de 30. Inicialización de sesiones aparte.

La ejecución normal en Z2465N (OpenCV Android 4.11.0) produjo 1 caja en
00041, 3 en 00054 original y cero en movimiento severo y 00331.
Máximos en las 30 repeticiones por escena frente a Python:
0.00005829 px (límite 0.002), confianza 2.707e-7 (1e-6),
logits 0.0219191 (0.005) y probabilidades 0.00029774 (1e-5).
Los cuatro recortes coinciden por SHA-256 RGB. Solo uno coincide tras
redimensionar a 48. Las tres ampliaciones cúbicas requieren diagnóstico.
Las cuatro clasificaciones fueron aceptadas. Sin cajas no se ejecuta
clasificación. Estas imágenes conocidas de GTSDB no acreditan seguridad vial.
Ver results/android_092 para muestras JSON, tiempos CSV y errores por ROI.

#### Ejecución sin red · Z2465N

[Informe visual](results/android_092/offline-20261229-012455-L81s/informe.png) ·
[Registro](results/android_092/offline-20261229-012455-L81s/ejecucion.log) ·
[Datos offline](results/android_092/offline-20261229-012455-L81s/offline.json) ·
[Etapas offline](results/android_092/offline-20261229-012455-L81s/offline.csv) ·
[Etapas normales](results/android_092/normal.csv).

Las 22 consultas ADB observaron modo avión activo, Wi-Fi apagado y ausencia
de red predeterminada. La verificación fue periódica, con intervalos de
hasta 8 s. La app inicializó los modelos desde un arranque en frío y procesó
los cuatro PNG locales. Las 120 salidas coincidieron exactamente con la
corrida normal, incluidas las 120 clasificaciones aceptadas sobre 60 fotos
con detecciones. Las otras 60 ejecuciones terminaron sin cajas.

| Latencia integrada en ms | Media normal | Media offline | P50 normal | P50 offline | P95 normal | P95 offline |
|---|---:|---:|---:|---:|---:|---:|
| Una señal | 314,88 | 309,01 | 311,27 | 305,16 | 349,28 | 312,47 |
| Movimiento severo | 251,31 | 252,62 | 250,37 | 252,08 | 258,10 | 256,24 |
| Original 00054 | 424,98 | 415,68 | 422,37 | 416,58 | 453,72 | 424,00 |
| Sin anotaciones | 260,82 | 262,92 | 261,49 | 264,05 | 263,68 | 270,34 |
| 120 muestras por condición | 313,00 | 310,06 | 285,53 | 287,74 | 431,67 | 417,86 |

Percentiles globales calculados agrupando las muestras individuales.
La diferencia media de −0,94 % es descriptiva. Una corrida por condición
no permite atribuir el cambio de rendimiento al modo avión.

### 09.2B · Paridad del clasificador en Android

La corrección sustituye la ampliación bicúbica RGB8 directa por INTER_CUBIC
sobre FP32 en escala 0–255 y conversión saturada a RGB8 al final del resize.
Se aplica solo al ampliar ROI. Se conservan normalización, pesos y criterios.
Los resultados de 09.2 corresponden a la versión previa.

Los cuatro recortes originales coincidieron byte a byte. Antes del padding
las tres ampliaciones diferían en 296, 231 y 137 componentes por un nivel.
Al replicar bordes pasaron a 307, 231 y 144. La normalización de los bytes
Android tuvo error cero. Tras el cambio coinciden los cuatro RGB de 48×48
y los cuatro tensores NCHW con las referencias Python.

Dos lotes corregidos de 120 muestras reprodujeron clases, decisiones y
cajas del detector. Máximos de logits 4,134e-6 y probabilidades 7,653e-9
frente a límites 0,005 y 1e-5. La comprobación cubre cuatro escenas conocidas
en un teléfono. Ver [metodología y reproducción](results/android_092b/README.md)
y [latencias en ms](results/android_092b/performance.csv).

### Fase 09.3 · Reconocimiento local con cámara trasera

En Android, conceder cámara y pulsar **Iniciar reconocimiento**. Detener
mantiene la vista previa. El icono de galería abre el selector y el
diagnóstico al liberar la cámara. Verde indica aceptación y ámbar
abstención. La cifra junto a una caja es la probabilidad máxima calibrada
de la clase, incluso al abstenerse. Sin cajas no hay clasificación.
Prototipo experimental en interiores o vehículo detenido. Se requiere
atención del conductor y validación externa con señalización peruana.

Flutter integra PreviewView de CameraX 1.6.2 como AndroidView. La vista y
el análisis comparten ViewPort centrado. ImageProxy.toBitmap convierte
YUV, se aplica cropRect, conversión RGB y giro de rotationDegrees. Las cajas
flotantes invertidas se proyectan proporcionalmente desde la imagen
orientada al área visible. Cada cambio de tamaño invalida respuestas en
vuelo. El ejecutor serial comparte Vision con fotografías. KEEP_ONLY_LATEST
y un indicador atómico descartan imágenes durante el trabajo. El recorrido
de cámara no guarda fotografías.

Las etiquetas en Signs.kt siguen los índices 0–42 contrastados con
[la tabla GTSRB](https://huggingface.co/spaces/Manni-HUB-2/Traffic-Sign-Predictor/blob/main/app.py#L101).
La traducción describe categorías alemanas. Evidencia en
[results/android_093](results/android_093/). live.csv registra fecha en ms,
generación, reconocimiento activo, FPS de vista estimados por timestamps
distintos de TextureView por refresco, inferencias/s, ms medios desde
conversión hasta decisión y dimensiones de vista. Ventanas de unos 2 s.
La primera puede incluir carga de sesiones. La medición de vista no cuenta
fotogramas presentados por el compositor físico.

Prueba sin conexión desde la raíz con el APK debug instalado, los cuatro
PNG privados de 09.2 y USB autorizado. Activar manualmente el modo avión,
apagar Wi-Fi y mantener la pantalla desbloqueada. Ejecutar:

```bash
bash mobile/viasegura_ai/tool/offline_camera.sh
```

Pulsar Iniciar reconocimiento cuando lo indique el script y mantener la
app en primer plano. Tras 30 ventanas, detener cuando lo solicite. Se
reinicia el lote local de fotos. Esperar el mensaje de finalización antes de
reconectar. El script muestrea la red. Contrastar después photos.json con
tool/comparar.py de la app y el directorio externo fixtures_android.

### 09.4 · Asistencia auditiva experimental en español

En interiores y con el vehículo detenido, toca el altavoz de la pantalla
principal. El sonido comienza desactivado. Con el reconocimiento detenido,
**Probar voz** emite un ejemplo que comienza con «Prueba de voz local».
Inicia el reconocimiento para habilitar los avisos por cámara. Detener,
silenciar o salir de cámara cancela la síntesis y vacía la cola.
El prototipo no sustituye la señalización física ni la atención del conductor.

Se usa el motor TTS predeterminado de Android. Speech.kt selecciona solo
voces españolas que declaran no requerir red, excluye voces marcadas como
no instaladas, verifica la selección antes de cada solicitud y solicita
síntesis integrada. No selecciona voces de red ni solicita descargar datos.
Si falta una voz, hay un error o se superan 12 s por mensaje, se desactiva
el audio y se informa en pantalla. Instalar previamente una voz española
desde los ajustes de Android y volver a entrar en la cámara para reintentar.
El motor reside en otro proceso. Su declaración de capacidad local se
debe corroborar con el equipo aislado.

#### Política de incertidumbre

El detector conserva 0,60, la temperatura 1,4622 y la aceptación 0,67.
Una caja aceptada puede producir una identificación tentativa equivocada.
En una abstención solo se conserva para voz la categoría desconocida.
Sin cajas se mantiene silencio y se eliminan las pendientes ausentes.
La calibración carece de garantías para señales desconocidas o fuera
de las 43 clases de GTSRB. Las fotos de diagnóstico no generan avisos.

AlertPolicy.kt define el catálogo por índice y los parámetros experimentales
de AlertConfig. El seguimiento asocia por mayor IoU desde 0,25, una caja
por pista y cuadro. Se requieren tres cuadros seguidos y 450 ms de clase
estable, o 1200 ms para el aviso genérico. Un cuadro ausente reinicia la
confirmación y una separación mayor a 1400 ms pierde la identidad. Pueden
confundirse objetos que se cruzan o señales que reaparecen tras una pérdida.
La cola prioriza peligro (4), prioridad de paso (3), restricciones (2),
obligación (1) y desconocidas (0), en orden de entrada dentro del grupo.
La síntesis actual puede acabar mientras se descartan pendientes por pérdida,
cambio o caducidad a los 4 s. Cada pista y clase espera 20 s para repetirse.
El aviso genérico tiene además una pausa global de 30 s. Dos cajas separadas
de la misma clase pueden anunciarse consecutivamente. Son hipótesis de diseño,
sin validación como política de seguridad vial para carreteras interprovinciales.

#### Repetición sin Internet

Con el APK debug instalado, autorizar ADB por USB, comprobar previamente
la voz, dejar el dispositivo desbloqueado, activar manualmente modo avión
y apagar Wi-Fi y datos móviles. Desde la raíz ejecutar:

```bash
bash mobile/viasegura_ai/tool/offline_voice.sh
```

Mantener la cámara hacia material de ensayo sin información personal.
El script registra capturas de cámara y estados de red, pide probar la voz,
iniciar, detener y silenciar, y recoge la percepción del observador. Usa
Bash, ADB y Python 3 local. Conservar USB y esperar a que termine antes
de restablecer Internet. Ver [mediciones](results/android_094/device.csv).

#### 09.4 · Resultado de voz en modo avión

En la sesión de las 02:52:51 se registraron 57 controles sin red
predeterminada y el observador confirmó haber oído claramente «Posible paso
obligatorio por la izquierda». Se verificó que el registro privado continuaba
después de la copia del script. Hubo 16 inicios de la clase 39, 15 finales y
una cancelación al detener. Dos avisos genéricos se descartaron por ausencia.
Quedan pendientes la correspondencia visual con la señal y el cierre
automatizado de la prueba manual. [Auditoría](results/android_094/revision_025251/README.md).

Para repetir el protocolo de voz mantén **detenido** el reconocimiento.
Primero activa el sonido, pulsa **Probar voz** y espera **Prueba finalizada**.
Solo entonces pulsa **Iniciar reconocimiento**. Al recibir el aviso en la
terminal, pulsa **Detener** y luego **Silenciar** dentro de la espera del
script. Responde a las dos preguntas antes de restablecer Internet.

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
