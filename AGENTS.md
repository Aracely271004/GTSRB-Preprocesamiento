# AGENTS.md — Proyecto de Visión por Computador

## 1. Contexto académico

- Universidad: Universidad Nacional de San Antonio Abad del Cusco.
- Curso: Visión por Computador.
- Docente: Hans Harley Ccacyahuillca Bejar.
- Integrantes:
  - Aracely Fiorela Corampa Palacios.
  - Timoteo Quispe Merma.
- Nombre tentativo del proyecto: VíaSegura AI.

## 2. Objetivo del proyecto

Desarrollar y evaluar un prototipo móvil para la detección,
restauración y reconocimiento de señales de tránsito peruanas
en condiciones adversas mediante aprendizaje profundo
e inferencia local.

El sistema contempla dos funcionalidades:

- Alternativa A: asistencia al conductor mediante reconocimiento
  de señales y alertas de voz.
- Alternativa B: inspección vial mediante identificación de
  posibles daños físicos y registro georreferenciado.

## 3. Avances anteriores

### Primera unidad

- Análisis exploratorio del dataset GTSRB.
- Validación de integridad.
- Preprocesamiento de imágenes.
- Separación de entrenamiento y validación por secuencias.
- Redimensionamiento a 48 x 48 píxeles.

### Segunda unidad

Entrenamiento y evaluación de:

| Modelo | Parámetros | Accuracy | F1-macro |
|---|---:|---:|---:|
| CNN personalizada | 99243 | 95.68% | 93.98% |
| ResNet18 | 11190891 | 98.12% | 97.53% |
| MobileNetV2 | 2278955 | 95.59% | 93.10% |

Los resultados anteriores son históricos.
No se dispone de los checkpoints entrenados.

## 4. Herramientas

- Google Colab: entrenamiento y experimentación con GPU.
- Python y PyTorch: desarrollo de modelos.
- GitHub: control de versiones y resultados.
- Flutter y Dart: aplicación móvil.
- LiteRT/TensorFlow Lite: opción inicial para inferencia local.
- SQLite: almacenamiento local de inspecciones.
- ChatGPT: análisis científico y elaboración del artículo.
- Codex: implementación, integración y pruebas de software.
- LaTeX: artículo científico final.

## 5. Requisitos del prototipo

- Funcionamiento sin conexión a internet.
- Captura mediante la cámara del dispositivo.
- Detección y clasificación de señales.
- Restauración cuando exista evidencia de que mejora el reconocimiento.
- Alertas de voz locales.
- Identificación de posibles daños físicos.
- Registro de fotografía original, fecha y coordenadas GPS.
- Gestión de predicciones inciertas.
- Posibilidad de exportar registros de inspección.

El prototipo es experimental y no sustituye la responsabilidad
del conductor ni la evaluación de las autoridades viales.

No emitir alertas específicas ante predicciones insuficientemente
fiables. Una imagen reconstruida no constituye evidencia de
que la información generada sea correcta.

## 6. Arquitecturas candidatas

- CNN personalizada.
- ResNet18.
- MobileNetV2.
- YOLOv8n para detección.
- ViT o MobileViT para experimentación con Transformers.
- Autoencoder convolucional o GAN para restauración.
- CNN o f-AnoGAN para evaluación de anomalías.
- Stable Diffusion para generación experimental de datos.

La selección definitiva dependerá de los resultados.
No es obligatorio desplegar todas las arquitecturas.

## 7. Reglas de reproducibilidad

- Conservar intactos los notebooks de las unidades 01 y 02.
- Documentar las versiones de las dependencias.
- Registrar semillas e hiperparámetros.
- Guardar los checkpoints de entrenamiento en Google Drive.
- Exportar métricas y resultados experimentales.
- Separar entrenamiento, validación y prueba.
- Evitar fugas de información entre secuencias y señales.
- No utilizar el conjunto de prueba para ajustar hiperparámetros.
- Aplicar aumentación exclusivamente a los datos de entrenamiento,
  salvo experimentos de evaluación controlada.
- Mantener una prueba independiente con imágenes peruanas reales.
- No inventar métricas, evidencias ni resultados.

## 8. Evaluación

Detección:
- Precision, Recall, mAP@50 y mAP@50:95.

Clasificación:
- Accuracy, Precision, Recall y F1-macro.
- Matrices de confusión y resultados por clase.

Restauración:
- PSNR y SSIM cuando exista una referencia válida.
- Rendimiento de clasificación antes y después de restaurar.
- Errores semánticos introducidos por la reconstrucción.

Inferencia móvil:
- Latencia, FPS, memoria y tamaño de modelos.
- Pruebas en Android físico.
- Verificación en modo avión.

## 9. Control de versiones

- main: primera unidad.
- unidad-02: segunda unidad.
- unidad-03: desarrollo del proyecto final.

No modificar las ramas anteriores sin autorización.
No realizar commits, pushes o merges sin autorización explícita.

Mantener actualizados README.md y BITACORA.md.
No versionar credenciales, API keys ni archivos personales.
Verificar licencias de datasets y recursos externos.

## 10. Entregables

- Artículo científico en LaTeX y PDF.
- Repositorio GitHub reproducible.
- Prototipo móvil y código fuente.
- Notebooks, métricas y evidencias experimentales.

El alcance obligatorio solicitado por el docente es el artículo
en PDF y el repositorio. El prototipo y las evidencias respaldan
la contribución experimental.
