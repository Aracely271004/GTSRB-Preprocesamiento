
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
