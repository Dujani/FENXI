# Fase 228 — Limpiar y organizar el código

Skill `limpiar_organizar_codigo` sobre la cabeza publicada de la
fase 227 (v1.13.1), sin cambiar diseño, interfaz, navegación,
textos ni funcionalidad. Ninguna función ni información se pierde.

## Tanda 1: imports y literales de versión
- 2.992 imports comodín propios (`import com.dujani.fenxi.*` y de
  cada subpaquete, copiados en 165 archivos) sustituidos por
  1.521 imports explícitos de lo que cada archivo usa de verdad.
- 82 imports sin uso quitados en 11 archivos.
- Literales de versión sueltos en pruebas sustituidos por
  `VersionActual`; la versión vive solo en `app/build.gradle.kts`
  y `VersionActual.kt`: 1.13.2-fase228, versionCode 229.
- `Fase228Test`: versión y cero imports comodín propios.

## No tocado
Diseño, interfaz, navegación, textos visibles, iconos launcher
(duplicado exigido por Android), PRÓXIMAMENTE rojos, donaciones e
identificación cifradas, firma, actualización, Room/migraciones,
Keystore, notificaciones, cámara/QR, Firebase, modelos locales y
FreeLLMAPI interno.

## Tanda 2: renombrados, muerto, Compose, backend y Rust
- 65 archivos renombrados por función sin sufijo de fase
  (60 con número + 5 FaseNNN), referencias de pruebas
  actualizadas; declaraciones intactas.
- Código muerto confirmado borrado: Etiqueta27, TarjetaDensa32,
  Tag32, IconoHex32, VelasDensas32, EtiquetaQuienPublico67,
  EtiquetaVerificada67 y MenuApartadosAutoTrading70 (solo existía
  su declaración). ServicioPushFcm se queda: lo usa el manifiesto.
- Patrón Compose repetido 165 veces fusionado en PlacaAncha43,
  mismo diseño sin cambiar un píxel.
- Backend: trading.py (1.527 líneas) partido en trading.py (736)
  y senales.py (830), mismas rutas y números.
- Rust: fase224.rs renombrado a apartados.rs, mismo respaldo
  Kotlin y mismos números.
- TODO: son texto visible en español, no marcadores; no se tocan.
  @Suppress: necesarios (deprecación, casts, lecturas que fuerzan
  recomposición); clasificados y conservados.
- Archivos de más de 1.000 líneas: varios son un solo objeto o
  composable enorme (RedDescargas, Notificaciones) y 146 pruebas
  leen el código como texto; partirlos en esta tanda arriesgaba
  romper comprobaciones sin beneficio visible. Quedan para tanda
  por paquete con CI verde entre cada una, como en la fase 200.
