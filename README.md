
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
