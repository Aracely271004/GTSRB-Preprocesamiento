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
