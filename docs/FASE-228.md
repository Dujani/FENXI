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
