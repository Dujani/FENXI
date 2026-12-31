# Fase 230 — Rust puntos 1 al 5

Sobre la cabeza publicada de la fase 229 (v1.13.3), sin
cambiar diseño, información ni números. Cada cálculo
nuevo vive en Rust (`rust/fenxi-core/src/apartados.rs`,
ops 31-35) con respaldo Kotlin idéntico en `Motor.kt`;
si la librería no carga, Kotlin da el mismo resultado
sin fingir que Rust se usó.

- 31 Catálogos siete exchanges (texto): unir,
  deduplicar y resolver mismo símbolo en Rust
  (BTCUSDT/BTC-USDT/BTCUSD = BTC; ids con exchange
  distintos). Cableado en `Exchanges.parsear`
  sustituyendo distinctBy con el mismo resultado.
  Red/descarga en Kotlin.
- 32 Noticias (texto): agrupar duplicados de fuentes
  distintas por Jaccard >= 0,45 contra representante,
  detectar entidades mercados/empresas/personas del
  diccionario común e impacto de entidades. Descarga
  en Kotlin; agrupación de expedientes existente no
  cambia sus números.
- 33 Geometría completa gráfica: coordenadas Y de
  Fibonacci, Ichimoku, canal de regresión +-2 desv,
  soporte/resistencia e intensidades mapa de calor
  10 filas en Rust. Dibujo Compose en Kotlin.
- 34 Caché iconos: comprimir (estimado 35 % si
  > 200 KB), validar y limpiar (inválidos y más
  viejos hasta 20 MB) en Rust. Cableado en la carga
  de iconos originales: re-codifica PNG si queda más
  pequeño y borra lo marcado. Descarga/decodificación
  en Android.
- 35 Lectura datos grandes: validar/limpiar series
  de exchanges, velas, libro y noticias con resumen
  (válidos, inválidos, min, max, media, desviación,
  suma, último) en Rust. Conexión en Kotlin.

No pasado a Rust: backend Python, Compose, permisos,
Room, Keystore, notificaciones, cámara/QR, Firebase,
actualización, modelos ni FreeLLMAPI interno.
