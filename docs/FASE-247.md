# FĒNXĪ fase 247 — ingeniería API inversa automática en toda la aplicación

Versión 1.14.11-fase247, versionCode 248.
Rama desde la cabeza publicada de la fase 246
(`132b132bd3484d42af7f816f88b75e99b713c442`).

## Qué pidió Dujani

Que el motor de ingeniería API inversa integrado
sea automático en todos los apartados, no solo en
Ballenas: Noticias (fuentes que requieren API),
Mercado y demás, y que cada fuente nueva que se
agregue entre sola al escaneo.

## Qué hace el motor 247

- Escanea en vivo los registros reales de fuentes:
  catálogo de APIs, APIs personalizadas agregadas
  por el usuario, los 19 proveedores ballenas y
  las fuentes de Noticias (`Red.fuentesNoticias247`).
  Fuente nueva en cualquier registro = entra sola.
- Apartados vigilados uno por uno: INICIO, RADAR,
  NOTICIAS, BALLENAS, MERCADO, ALERTAS,
  AUTO TRADING, SIMULADOR, ANACRONÍA, IA,
  SECCIONES y AJUSTES, con conteo de faltantes
  por apartado.
- Panel completo en Noticias, Mercado, Ballenas
  (014, sustituye al panel solo-ballenas de la
  246) y Fuentes; botón compacto con conteo real
  en Inicio, Radar, Alertas, IA, Ballenas,
  Auto Trading, ANACRONÍA, Simulador, Secciones
  y Ajustes (escaneo recordado una vez por
  pantalla, sin trabar el scroll).
- Noticias: RSS público sin clave = API pública
  verificada con su endpoint; página oficial HTML
  sin RSS (Anthropic, JPMorganChase) = sin API
  pública, Descubrir API solo en sitio tuyo o
  autorizado.
- Cada faltante uno por uno con motivo exacto y
  acción real: guardar tu clave en Keystore o
  Descubrir API (captura, endpoints, cliente
  Kotlin y collector del motor reverse245) con
  objetivo, URL y alcance prellenados; la
  declaración de alcance sigue siendo manual.

## Límites honestos

No inventa claves ni endpoints, no salta inicios
de sesión, captchas ni verificación en dos pasos,
no hace scraping contra términos. Sin clave donde
la API la pide: PRÓXIMAMENTE rojo con motivo
exacto. Claves solo en Keystore, nunca en logs.
