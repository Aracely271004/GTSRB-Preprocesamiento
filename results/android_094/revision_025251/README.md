# Revisión de la prueba de voz offline · 29 de diciembre, 02:52:51

**Resultado funcional parcial.** El participante informó después de la
ejecución que oyó claramente «Posible paso obligatorio por la izquierda»
en modo avión, sin Wi-Fi ni datos móviles. Es testimonio posterior por chat.
El script se detuvo antes de preguntar y no produjo audicion.txt.

## Trazabilidad

Se analizaron los cuatro archivos originales en modo lectura. auditoria.txt
contiene sus SHA-256 y los resultados exclusivos de la carpeta. Al leer por
USB el registro de la app se comprobó con startswith sobre bytes que sus
primeros 29 935 bytes coincidían exactamente con alerts.txt. Se extrajeron
solo los 1720 bytes siguientes hasta el primer sonido false, sin inicio de
otra sesión. Se conservaron en continuacion.txt. completo.txt cubre los dos
tramos juntos. Los números de cámara corresponden al lote completo de la
app, que incluye el tiempo de espera del script tras pedir Detener.
Los relojes de la laptop y los ms desde arranque del teléfono tienen orígenes
distintos. No se asigna un control de red individual a cada frase.

Reproducción desde esta carpeta con Python 3, sin teléfono ni conexión:

```bash
python3 auditar.py ../offline-*9jix
python3 auditar.py ../offline-*9jix --completo
```

## Por qué falló el protocolo

La condición awk de offline_voice.sh exige sonido true → fin_tts prueba-…
→ reconocimiento true. La app solo acepta la prueba manual con el sonido
activo, sin reconocimiento y sin otra locución pendiente. En alerts.txt:3
se inició el reconocimiento, y en la línea 19 se activó el sonido 7379 ms
después. No se registró la prueba manual. El control pasó al lote de cámara
al encontrar reconocimiento true y comprobó la secuencia al final. Se
reprodujo su código de salida 1 con ambos conjuntos. La prueba manual es
distinta de los avisos de pista y el validador exige su identificador.

El script consultó hasta 25 veces la detención y el silencio, y evaluó el
orden de la prueba antes de los controles finales. El último control de red
no vuelve a copiar alerts.txt. En la copia local faltaban los dos eventos
de cierre. El suplemento confirma que ocurrieron en el teléfono, con una
separación de 12 103 ms. La interfaz inicial muestra el altavoz
silenciado y el botón Detener. En la captura final se lee «Sin detecciones»
y aún se ofrece Detener. Ambas capturas son instantes puntuales.

## Lo que se puede validar

- Los 57 controles ADB de 02:52:51 a 02:55:01 (-05:00) coinciden con modo
  avión, Wi-Fi deshabilitado y ausencia de red predeterminada. Máximo 4 s
  entre consultas. El observador confirma también datos móviles apagados.
  Motor com.google.android.tts, es-ES-language, red=false. No hubo captura
  continua de tráfico ni se interrogó el interruptor de datos por separado.
- La copia inicial contiene 15 inicios y 14 finales. El suplemento completa
  track61-15 y muestra track63-16 con inicio y cancelación por Detener
  tras 2262 ms, sin fin_tts. Los 16 mensajes son iguales, clase 39.
  Se emparejaron 15 inicios y finales por identificador, sin solapamiento.
  El primer ciclo, track3-1, empezó en 740907777 y terminó en 740911311 ms.
  El primero tuvo 930 ms de confirmación y 327 ms de speak a onStart.
  Para las 16 solicitudes las medianas de confirmación, espera en cola y
  speak a onStart fueron 871,5 ms, 0 ms y 19 ms. Ningún callback prueba
  por sí solo el volumen ni la comprensión.
- En 296 inferencias hubo 44 cuadros sin cajas, 254 cajas aceptadas y
  38 abstenciones. Aceptadas por clase: 39 (244), 33 (8), 41 (1),
  13 (1). Al sumar ambos tramos son 244 + 8 + 1 + 1 = 254 aceptaciones.
  Las 38 abstenciones tuvieron p máxima de 0,244932 a 0,647410.
  No se conservó su clase candidata. Las clases distintas de 39 no
  alcanzaron confirmación para la cola. Las primeras inferencias se
  registraron con sonido apagado.
- Se confirmaron 16 pistas de clase 39 con p entre 0,971598 y 0,997118 en
  el cuadro de confirmación. La pista 3 mostró 0,991125, 0,972131 y
  0,971598. El testimonio no identifica una pista ni una probabilidad única.
  Las puntuaciones corresponden al clasificador, no al detector. En cada
  cuadro de confirmación hay una sola puntuación de la categoría correspondiente.
  No hay cajas ni ID por observación para reconstruir independientemente IoU.
- Dos abstenciones persistentes, pistas 31 y 36, se confirmaron tras 1440
  y 1406 ms. Las puntuaciones al confirmar fueron 0,279321 y 0,352825.
  Ambas salieron de la cola por ausencia antes de hablar. La 31 coincidió
  con la 33, de clase 39, que salió primero. Hubo además 13 supresiones
  de repetición. El mismo mensaje volvió a solicitarse en pistas distintas.
  La pausa de 20 s opera por pista y clase. No permite concluir que se
  vieran 16 señales físicas distintas. Conviene evaluar fragmentación del
  seguimiento y fatiga auditiva antes de cambiar la política.
- La captura inicial y la final no acreditan que hubiera una señal de la
  clase 39 en cada instante. Se mantiene pendiente la evaluación con anotación
  del objetivo, encuadre y orientación sincronizados. La identificación
  escuchada no demuestra exactitud ni seguridad vial.

Para obtener un cierre automático válido basta repetir el procedimiento
de voz en un nuevo directorio con la secuencia exigida y conservar USB hasta
que el script pida la confirmación humana. No se necesita repetir 09.3.
