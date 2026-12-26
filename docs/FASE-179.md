# FĒNXĪ fase 179 — Detección de actualización corregida

Versión 1.8.3 Alfa, versionCode 180, rama
`fase179-deteccion-actualizacion` desde la fase 178.

## Motivo medido de que no se detectara

Verificado contra el repositorio real el 2026-12-26:
Latest v1.8.2-alfa, Atom con v1.8.2/v1.8.1/v1.8.0 y
update.json corto válido; la lógica de comparación
sobre 1.8.1 sí daba nueva. Las causas que dejaban la
actualización invisible eran de la aplicación: la
detección dependía únicamente del Atom de releases
(si llegaba cacheado, tardaba o cambiaba de formato,
no se detectaba aunque Latest ya fuera más nuevo),
solo se comparaba el nombre de versión sin el código
interno, el diálogo solo salía si era otra versión
distinta de la ya vista en la sesión y con Avisarme
desactivado no se veía ni diálogo ni tarjeta.

## Corrección

Primero se consulta directo el update.json de la
release Latest sin caché y con reintento; después el
Atom más el update.json de esa etiqueta como respaldo.
Es nueva si la versión publicada es mayor o si su
versionCode interno es mayor que el instalado.
Comprobación al abrir, al volver a primer plano sin
freno de 45 segundos, al cambiar de pantalla y cada
60 segundos en primer plano. La tarjeta de aviso se
ve siempre que hay versión nueva; el diálogo sale al
abrir si Avisarme está activo y no se descartó esa
misma versión en la sesión. Diagnóstico visible en
Actualización: última revisión, instalada, código y
resultado. Descarga solo si acepta, progreso 0–100,
instalación encima sin perder datos.

## Cierre de la fase

Rama propia tras la fase 178, pruebas Fase179 contra
el update.json real publicado, compilación y pruebas
en CI, firma en Termux sin leer ni mostrar la
contraseña, publicación automática Latest con el
commit junto, APK entregada y nada instalado por
Muse. Pendiente la comprobación de Dujani en su
RedMagic. Nunca `emulator-5554`.
