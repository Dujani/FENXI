# FĒNXĪ fase 246 — Anomalías igual que Radar + APIs ballenas + motor automático de faltantes

Versión 1.14.10-fase246, versionCode 247, desde la cabeza
publicada de la fase 245
`7e11c1345dfce85ca272b8658cab89a36d2613b2` (v1.14.9 Alfa).

## Anomalías mismo diseño que Radar en vivo

- Causa raíz: Anomalías (020) usaba el radar reducido
  (escala 54) y Radar en vivo (002) el completo
  `completo226`; además el icono del radar pedía 15 y
  `IconoOficial50` lo forzaba a 48, así que 100 placas
  enormes se amontonaban tapándose (capturas de Dujani
  2027-01-01: Radar y Anomalías con siglas y placas
  encimadas).
- Corrección: Anomalías con `completo226 = true`, mismo
  diseño pantalla completa que Radar en vivo; icono
  menor que 48 se respeta (radar 15, placa pequeña con
  punto verde/rojo e icono oficial); desplazamiento de
  placa ajustado a su tamaño real; placas actualizadas
  a ~30 fps en vez de cada fotograma, scroll fluido.
- Información conservada sin quitar nada: sin anomalías
  sobre el umbral Z, filas de anomalías, ANOMALÍAS,
  CRÍTICAS, RIESGO MERCADO y CREAR ALERTA DE ANOMALÍA,
  debajo del radar con scroll.

## Proveedores ballenas uno por uno (19)

Verificación en vivo sin clave el 2027-01-01:

- Públicas sin clave verificadas 200: Blockchair
  `https://api.blockchair.com/bitcoin/stats`,
  Blockchain.com `https://blockchain.info/q/getblockcount`,
  Blockstream Esplora
  `https://blockstream.info/api/blocks/tip/height`.
  Blockchair pasa de «falta clave» a pública sin clave
  (la clave solo sube cuota).
- Piden tu clave (PRÓXIMAMENTE rojo con motivo exacto,
  campo para guardarla en Keystore): Arkham, Whale
  Alert, Nansen, CoinGlass, CryptoQuant, Santiment,
  DexCheck, Glassnode, Etherscan (verificado literal
  «Missing/Invalid API Key» sin clave), BscScan,
  PolygonScan, Arbiscan, BaseScan, Solscan y TronScan
  (verificado 429 sin clave pidiendo API Key).
- Sin API pública oficial: Lookonchain; no se hace
  scraping. Acción: Descubrir API solo en sitio tuyo
  o con autorización documentada.

## Motor automático de APIs faltantes

- `ApisFaltantes246Core`: escanea el catálogo completo
  de la aplicación y los 19 proveedores ballenas contra
  las claves guardadas en Keystore (solo presencia con
  `BovedaProveedores.tiene`, nunca se lee el valor) y
  lista cada faltante con motivo exacto y acción real:
  usar pública sin clave, guardar clave en Keystore o
  Descubrir API (reverse245) con objetivo, URL y
  alcance prellenados, captura/endpoints/cliente/
  collector como en la fase 245.
- Panel «MOTOR AUTOMÁTICO · APIs FALTANTES» en
  Proveedores Ballenas (014), con conteos reales,
  públicas verificadas en verde con su endpoint y
  faltantes uno por uno en rojo con botón Descubrir API.
- Límites honestos: no inventa claves ni endpoints, no
  salta login/captcha/2FA, Descubrir API solo sitio
  tuyo o autorizado, claves en Keystore nunca en logs.
