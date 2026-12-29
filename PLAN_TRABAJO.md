# Plan de trabajo — Tercera unidad

## Fase 1. Organización

- [x] Revisión de antecedentes científicos.
- [x] Incorporación de la segunda unidad.
- [x] Creación de la rama unidad-03.
- [x] Consolidación de la documentación técnica.

## Fase 2. Recuperación de modelos

- [x] Reconstruir el entorno de Google Colab.
- [x] Recuperar la separación original del dataset GTSRB.
- [x] Recuperar y verificar CNN personalizada.
- [x] Recuperar y verificar ResNet18.
- [x] Reentrenar MobileNetV2.
- [x] Guardar checkpoints en Google Drive.
- [x] Exportar métricas y configuraciones.

Criterio de aceptación:
Los tres modelos pueden cargarse y evaluarse sin repetir
el entrenamiento.

## Fase 3. Evaluación de robustez

- [x] Evaluar imágenes originales.
- [x] Simular lluvia, neblina y oscuridad.
- [x] Simular desenfoque y oclusión parcial.
- [x] Establecer niveles de severidad.
- [x] Comparar el rendimiento de las arquitecturas.

Criterio de aceptación:
Identificar cuantitativamente cómo afectan las degradaciones
a los modelos previamente entrenados.

## Fase 4. Adaptación al Perú

- [ ] Revisar datasets peruanos disponibles.
- [ ] Verificar clases mediante el manual oficial del MTC.
- [ ] Registrar fuentes y licencias.
- [ ] Construir un dataset experimental.
- [ ] Realizar Transfer Learning.
- [ ] Evaluar sobre imágenes reales independientes.

Criterio de aceptación:
Modelo adaptado a un conjunto definido de señales peruanas,
con resultados reales y limitaciones documentadas.

## Fase 5. Detección, restauración y deterioro

- [ ] Entrenar YOLO para detectar señales.
- [x] Evaluar métodos básicos de restauración.
- [x] Experimentar con autoencoders.
- [ ] Experimentar con GAN si aporta mejoras medibles.
- [x] Comparar clasificación con y sin restauración.
- [x] Evaluar deterioro superficial simulado.
- [x] Entrenar clasificadores robustos ante degradaciones.
- [x] Comparar entrenamiento robusto frente a restauración.
- [ ] Evaluar calibración, incertidumbre y abstención.
- [ ] Evaluar el deterioro físico.
- [ ] Experimentar con Transformers si los recursos lo permiten.
- [ ] Evaluar Stable Diffusion para aumentación de datos.

Criterio de aceptación:
Seleccionar las técnicas que proporcionan mejoras medibles,
sin incrementar innecesariamente la complejidad.

## Fase 6. Aplicación móvil

- [ ] Seleccionar los modelos definitivos.
- [ ] Exportar y verificar modelos móviles.
- [ ] Crear proyecto Flutter.
- [ ] Integrar cámara e inferencia local.
- [ ] Implementar alertas de voz.
- [ ] Implementar registro de inspecciones.
- [ ] Realizar pruebas en Android físico.
- [ ] Verificar funcionamiento en modo avión.

Criterio de aceptación:
Prototipo funcional con procesamiento local y resultados
reproducibles en el dispositivo evaluado.

## Fase 7. Artículo científico

- [ ] Introducción y problema.
- [ ] Trabajos relacionados.
- [ ] Materiales y métodos.
- [ ] Arquitectura propuesta.
- [ ] Resultados experimentales.
- [ ] Discusión y limitaciones.
- [ ] Conclusiones.
- [ ] Referencias bibliográficas.
- [ ] Compilación del artículo PDF.
- [ ] Verificación final del repositorio.

## Estado actualizado al 28/12/2026

Este estado actualiza la planificación previa de
la tercera unidad.

| Etapa | Estado |
|---|---|
| 01. Análisis exploratorio | Completado |
| 02. Entrenamiento y clasificación | Completado |
| 03. Evaluación de robustez | Completado |
| 04. Restauración de imágenes | Completado |
| 05. Entrenamiento robusto | Completado |
| 06. Calibración e incertidumbre | Ejecutado y consolidado |
| 07. Detección de señales | En ejecución |
| 08. Exportación y optimización | Pendiente |
| 09. Prototipo móvil offline | Pendiente |
| 10. Validación externa en Perú | Pendiente |
| 11. Artículo científico LaTeX | Pendiente |

### Actividades siguientes

- Evaluar YOLOv8n con GTSDB.
- Analizar la robustez del detector.
- Exportar y optimizar los modelos candidatos.
- Comparar tamaño, latencia y rendimiento.
- Integrar detección, clasificación y abstención.
- Implementar cámara y alertas de voz en Flutter.
- Evaluar el sistema integrado.
- Elaborar el artículo científico.

## Actualización posterior a la detección robusta

| Etapa | Estado |
|---|---|
| 01. Análisis exploratorio | Completado |
| 02. Entrenamiento y clasificación | Completado |
| 03. Evaluación de robustez | Completado |
| 04. Restauración de imágenes | Completado |
| 05. Entrenamiento robusto | Completado |
| 06. Calibración e incertidumbre | Completado |
| 07. Detección YOLOv8n | Completado |
| 07B. Entrenamiento robusto YOLOv8n | Completado |
| 08. Exportación y optimización | En desarrollo experimental |
| 09. Prototipo móvil offline | Pendiente |
| 10. Validación externa | Pendiente |
| 11. Artículo científico LaTeX | Pendiente |

### Actividades siguientes

- Exportar YOLOv8n robusto a ONNX FP32.
- Exportar los tres clasificadores robustos.
- Evaluar cuantización INT8 de los clasificadores.
- Verificar equivalencia de predicciones y abstención.
- Comparar tamaño y latencia en CPU.
- Seleccionar los candidatos para integración móvil.
- Implementar inferencia local mediante Flutter.
- Evaluar el rendimiento del sistema integrado.
- Consolidar resultados para el artículo científico.

## Estado actualizado al 29/12/2026

Esta sección sustituye el estado de planificación
registrado anteriormente.

| Etapa | Estado |
|---|---|
| 01. Análisis exploratorio | Completado |
| 02. Entrenamiento y clasificación | Completado |
| 03. Evaluación de robustez | Completado |
| 04. Restauración de imágenes | Completado |
| 05. Entrenamiento robusto | Completado |
| 06. Calibración e incertidumbre | Completado |
| 07. Detección de señales | Completado |
| 07B. Entrenamiento robusto YOLOv8n | Completado |
| 08. Exportación y optimización | Completado |
| 08B. Auditoría de paridad | Completado |
| 08C. Corrección geométrica | Completado |
| 09. Prototipo móvil offline | Pendiente |
| 10. Evaluación del sistema integrado | Pendiente |
| 11. Artículo científico LaTeX | Pendiente de consolidación |

### Próxima etapa: prototipo móvil

- Configurar el proyecto Flutter para Android.
- Integrar ONNX Runtime.
- Incorporar los modelos aprobados.
- Reproducir los vectores de prueba del paquete móvil.
- Implementar preprocesamiento y postprocesamiento.
- Integrar detección, clasificación y abstención.
- Incorporar cámara y alertas de voz en español.
- Verificar funcionamiento offline.
- Medir latencia y recursos en dispositivos reales.
- Evaluar el sistema integrado y su alcance experimental.
