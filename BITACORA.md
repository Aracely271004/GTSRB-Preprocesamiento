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
