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
