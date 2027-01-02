# FĒNXĪ fase 252 — Anomalías botones 200

Versión 1.14.16-fase252, versionCode 253.

## Qué se implementó

- Solo Anomalías (captura de Dujani 2027-01-02):
  Radar en vivo, Contagio y Vigilancia quedan
  como estaban.
- Botoncitos flotantes del panel DETECCIÓN EN
  VIVO un 30 % más anchos (32 dp → 41,6 dp),
  mismo alto, contorno octogonal cobre, icono
  oficial y punto de estado rojo/verde (gris
  honesto sin cotización).
- Unos 200 botones visibles repartidos por el
  panel, intercalándose cada 5 segundos en
  grupos de 200 que envuelven al final de la
  lista: desplazamientos 0, 200, 400, 600 y
  800; la ventana de 800 muestra 800..813 y
  0..185, siempre 200, sin grupo corto de 14.
- Pasan todos los mercados listados de la fase
  248: diez mercados, 814 entradas, solo los
  listados por Dujani y en su orden.
- Cotizaciones del grupo visible cargadas en
  segundo plano por tandas acotadas para el
  punto de estado; detector Z y umbral reales,
  aviso «SIN ANOMALÍAS SOBRE EL UMBRAL Z»
  conservado, sin inventar anomalías.
- Cada botoncito abre su mercado al tocarlo.
- Fuera los números de grados 0°, 90° y 270°
  de los bordes del panel de Anomalías.

## Límites honestos

- Sin comprobación en el RedMagic todavía: la
  captura de Dujani manda. Clase E, sin 1:1.
