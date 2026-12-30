# FĒNXĪ fase 226 — Radar completo, exchanges y todo el mercado

Autorizaciones de Dujani, 2026-12-30 17:01, 17:03 y 17:05 CST:
radar completo 100 mercados iconos 30 % más pequeños sin
botones 10/8-14/174 % ni movimientos detectados, fuera
VER RADAR, tipo de mercado bajo confianza, todas las
cripto de Binance, Bybit, Bitget, BingX, Bitso, OKX y MEXC
listadas y detectadas en Mercados y Noticias, alcistas y
bajistas de todo el mercado rotando cinco y cinco, compila,
firma en Termux y publica v1.13.0 Alfa Latest sin instalar.

Base: fase 225 publicada, cabeza
`6cb0b9365267ec100edc3300ca8f0edd9b942258`, v1.12.9 Alfa.
Rama `fase226-radar-exchanges`, versión 1.13.0-fase226,
versionCode 227.

## Radar en vivo completo

P002 es solo el radar: desde debajo de ESCANEO DEL MERCADO
EN TIEMPO REAL hasta arriba de la barra inferior, ocupando
el espacio de los botones 10, 8/14 y 174 % y de
MOVIMIENTOS DETECTADOS, que salen. 100 mercados reales en
movimiento, iconos mismo diseño octogonal 30 % más
pequeños (22 → 15), punto verde alcista y rojo bajista.
Pool: diez mercados + seguidos + cripto de los siete
exchanges con cotización real.

## Inicio y tipo de mercado

Fuera el botón VER RADAR de Inicio (queda RADAR EN VIVO en
Funciones). Debajo de CONFIANZA en SEÑAL DESTACADA IA y en
cada tarjeta de Mercados va el tipo de mercado real:
CRIPTOMONEDA (con exchange), ACCIÓN, DIVISA, MATERIA
PRIMA, ÍNDICE, BONO, ETF, DERIVADO, REIT o MERCADO
MONETARIO.

## Siete exchanges dentro de la aplicación

Catálogo público sin clave de Binance, Bybit, Bitget,
BingX, Bitso, OKX y MEXC (una llamada de tickers por
exchange en paralelo, caché 5 minutos, pares contra
USDT/USDC/USD con precio real). Buscables en Mercados
(ZEN y DASH incluidos), con precio y fuente, en el
universo de alcistas/bajistas y en el radar. Cobertura
real por exchange declarada en Mercados con conteo o
motivo si una fuente no responde; sin prometer cobertura
no verificada. Noticias detecta ZEN/Horizen, DASH, AXL,
MELANIA, TRUMP, HYPE, GRAM, XMR, FDUSD y demás alias, y
las entidades Binance/Bybit/Bitget/BingX/Bitso/OKX/MEXC.

## Alcistas y bajistas de todo el mercado

Universo completo con cotización real (cripto de los
siete exchanges, acciones, ETF, divisas, materias primas,
índices, bonos, derivados, REITs y monetario), intercalado
por tipo de mercado para que la rotación de cinco
alcistas y cinco bajistas recorra todos los mercados y no
solo materias primas ni siempre los mismos.

## Pruebas

`Fase226Test`: parsers de los siete exchanges con ZEN y
DASH, buscador, alias de noticias, tipo de mercado, radar
100 e iconos menores, intercalado por mercado, P002 sin
botones ni movimientos, sin VER RADAR y versión.
