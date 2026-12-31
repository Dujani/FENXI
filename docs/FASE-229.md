# Fase 229 — Rust lo que faltaba recomendado

Sobre la cabeza publicada de la fase 228, sin cambiar diseño,
información ni números. Cada cálculo nuevo vive en Rust
(`rust/fenxi-core/src/apartados.rs`, ops 25-30) con respaldo
Kotlin idéntico en `Motor.kt`; si la librería no carga, Kotlin
da el mismo resultado sin fingir que Rust se usó.

- 25 Catálogos siete exchanges: unir/deduplicar ya en Kotlin,
  ordenar alcistas/bajistas y radar 100 en Rust. Cableado en
  el radar de ComponentesPanelUi (radar100229).
- 26 Reglas de alertas: cruces, vencimientos y enfriamiento
  en lote; notificación sigue en Android.
- 27 Noticias: puntuar impacto con decaimiento y ordenar por
  fecha/hora en Rust; descarga en Kotlin, duplicados/entidades
  ya en texto op 12/16.
- 28 Portafolio/riesgo: exposición, drawdown estimado,
  volatilidad ponderada y concentración HHI.
- 29 Geometría gráfica: puntos de velas normalizados al
  lienzo; dibujo Compose sigue en Kotlin.
- 30 Iconos: elegir/validar tamaño y escala en Rust,
  cableado en la carga de iconos originales; descarga,
  decodificación y caché siguen en Android.

No pasado a Rust: Compose, permisos, Room, Keystore,
notificaciones, cámara/QR, Firebase, actualización, modelos,
FreeLLMAPI ni backend Python.
