# FĒNXĪ fase 222 — Temporalidades pequeñas 15S a 1MES y temporizador de cierre de vela

Autorizada por Dujani el 2026-12-29 con dos capturas: Auto Trading con temporalidades anchas 1M a 1S sobre la gráfica con Oferta/Demanda, y el diseño de botones octogonales 15S, 30S, 1M, 5M, 15M, 30M, 1H.

- Diseño de temporalidades como la segunda imagen: botones octogonales de placa con relieve y contorno de la personalización, un poquito más pequeños y ajustados al tamaño de la letra (ancho según el texto, alto 32), en orden 15S, 30S, 1M, 5M, 15M, 30M, 1H, 4H, 12H, 1D, 1S y 1MES. Una sola temporalidad persistente en Auto Trading, sin volver la fila repetida de la gráfica; la fila de la gráfica en las demás pantallas usa el mismo botón pequeño.
- Temporizador entre Oferta y Demanda en la placa de la gráfica: fila del medio «CIERRA EN mm:ss · temporalidad» con cuánto falta para que concluya la vela en curso según la temporalidad elegida, actualizado con el reloj de la gráfica y alineado al límite real con el que se agrupan las velas; a cero la vela cierra, abre la siguiente y la cuenta reinicia (15S cada quince segundos y así hasta 1MES).
- Velas e indicadores acordes a la temporalidad: se descargan/agregan velas reales de esa temporalidad (operaciones Kraken para 15S/30S, OHLC Kraken/Yahoo/CoinGecko y reagrupación real a 4H/12H/1S/1MES) y mapa de calor, Bollinger, VWAP, Ichimoku, Fibonacci, volumen y RSI se calculan de esas velas.
- Mismo diseño industrial y personalización en superficies, contornos y letras, sin excepción.
- Versión 1.12.6-fase222, versionCode 223. Clase E sin medición 1:1; comprobación de Dujani en su RedMagic pendiente.
