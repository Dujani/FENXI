# Fase 184 — Fila de datos bajo los puntos naranjas

Autorizada por Dujani el 2026-12-26 tras la fase 183, con las
capturas 1000518570_161_irm8.jpg (botones MÁX 24 H, MÍN 24 H,
VOLUMEN x0.31 y VARIACIÓN 1 H -0.43 %) y
1000518536_162_oj0g.jpg (gráfica MACD con los dos puntos
naranjas abajo a la izquierda y a la derecha).

## Qué se implementó, todo detallado sin resumir

1. Abajo de los dos puntos naranjas que están a la izquierda y
   a la derecha de la gráfica (los tornillos de cobre de abajo
   del contorno de la gráfica), dentro del mismo contorno
   industrial, va ahora la información de la primera imagen
   sin tipo botones, en forma de fila de izquierda a derecha:
   MAX 24 H: monto · MIN 24 H: monto · VOLUMEN: % ·
   VARIACIÓN: %.
2. Se quitaron los botones grandes MÁX 24 H, MÍN 24 H,
   VOLUMEN y VARIACIÓN 1 H de abajo de los indicadores; la
   información no se quitó, solo cambió de sitio y de forma.
3. Mismo dato real de la fase 180: velas reales de 15 minutos
   de las últimas 24 horas descargadas al momento, máximo,
   mínimo, volumen de la última hora contra la media previa y
   variación de 1 hora. El volumen se lee en porcentaje del
   mismo ratio real (x0.31 = 31 %).
4. Motivo exacto, nunca SIN DATO genérico: CARGANDO mientras
   descarga, FUENTE NO RESPONDIÓ si la fuente no responde,
   FUENTE SIN VOLUMEN o VOLUMEN INSUFICIENTE si no hay
   volumen comparable, sin inventar ningún dato.
5. Una sola línea de izquierda a derecha; la letra se achica
   sola para caber completa sin cortarse ni ponerse vertical.
   Diseño industrial y colores de siempre: etiquetas cobre,
   montos crema y variación verde o roja según su signo real.

## Dónde

- `PantallasPrincipales.kt`: `FilaDatos184` con el mismo
  cálculo y descarga de la fase 180; Detalle de Activo pasa la
  fila a la gráfica y ya no pinta los botones grandes.
- `PrimitivasPantallasUi.kt`: `Grafico43` recibe
  `filaBajoPuntos184` y la pinta justo debajo del lienzo de la
  gráfica, debajo de los dos puntos naranjas; las demás
  pantallas no pasan la fila y no aparece nada nuevo en ellas.
- `Botones180.kt`: `FilaDatos184` con el formato exacto de la
  fila y el volumen en porcentaje.
- Pruebas `Fase184Test` y complemento en `Fase173Test` y
  `Fase180Test`.
