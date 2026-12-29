# VíaSegura AI

Prototipo académico de visión por computador para el reconocimiento
de señales de tránsito en dispositivos Android.

## Funcionalidades

- Detección de señales mediante YOLOv8n.
- Clasificación de las 43 categorías GTSRB mediante ResNet18.
- Inferencia local mediante modelos ONNX.
- Reconocimiento mediante cámara y fotografías.
- Calibración de probabilidades y mecanismo de abstención.
- Seguimiento espacial y confirmación temporal.
- Alertas auditivas en español sin conexión a Internet.

## Tecnologías

- Flutter y Dart.
- Kotlin y Android SDK.
- ONNX Runtime.
- OpenCV.
- Android Text-to-Speech.

## Instalación y compilación

Se requiere Flutter, Android SDK y los recursos experimentales
enumerados en tool/inventario.csv.

Consultar el README principal del repositorio para conocer
los procedimientos de preparación de recursos y ejecución.

Los modelos ONNX no están incluidos directamente en Git.
La compilación desde una copia limpia todavía no ha sido validada.

## Verificaciones

- Flutter analyze: sin incidencias.
- Flutter test: 3/3 pruebas aprobadas.
- Pruebas unitarias Android: aprobadas.
- Funcionamiento offline: verificado experimentalmente.

## Limitaciones

Prototipo académico experimental. Presenta limitaciones de latencia,
seguimiento espacial y repetición de alertas.

No sustituye la atención del conductor ni constituye un sistema
certificado de seguridad vial.
