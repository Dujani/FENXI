# FĒNXĪ fase 197 — Gráfica en todas las temporalidades

Versión 1.10.1 Alfa, versionCode 198, rama
`fase197-grafica-temporalidades` desde la fase 196
publicada v1.10.0.

## Orden de Dujani

2026-12-26 22:18 CST, con video de su RedMagic:
«Pero hija ¿Por qué no aparece la gráfica y
corrige? Ya que debería aparecer la gráfica en
toda la temporalidades». Autorizada pese al aviso
de seguridad el 2026-12-26 22:37 CST, fase 197
completa tras la 196.

En el video, Detalle BTC/USDT declara 164 velas
reales 4H y 128 velas 12H y precio $49,290.30
USD, pero la gráfica se ve casi vacía con velas
aplastadas abajo, MAX 24 H $22.08, MIN 24 H
$20.69 y VWAP de 20 a 23.

## Causa raíz comprobada

Al descargar las velas de la temporalidad se
prueban varias fuentes en paralelo y manda la
primera respuesta válida (fase 181). Entre los
símbolos Yahoo a probar iba el símbolo pelado
«BTC» (`simbolosYahoo119` agregaba clave, símbolo
tal cual y SIMBOLO-USD), y en Yahoo Finance «BTC»
no es Bitcoin sino un fondo cotizado NYSE Arca de
unos $21.92 con máximo del día $22.075,
exactamente el $22.08 del video. Cuando esa
respuesta llegaba primero, gráfica, MAX/MIN, VWAP
y Bollinger calculaban con velas de 20 a 23
dólares y luego la vela activa se actualizaba con
el precio real de $49,290, estirando la escala de
20 a 49,290 y aplastando las velas anteriores.
No faltaban velas: eran de otro instrumento.

## Cambios

- Nuevo `graficas/Fase197.kt`: símbolos Yahoo
  seguros e identidad de escala. Cripto solo
  SIMBOLO-USD junto a Kraken y CoinGecko con su
  identificador correcto; nunca el símbolo pelado,
  nunca la clave Kraken ni el id CoinGecko.
  Tradicional solo su clave oficial del catálogo
  (GC=F, ^IXIC, MXN=X, CSCO); nunca el pelado si
  difiere de la clave (NASDAQ, ORO, WTI, USD
  pelados son otros instrumentos), en todo el
  mercado sin excepción.
- `TemporalidadVelasCore.simbolosYahoo119(def)`
  delega en Fase197; llamadores actualizados en
  `BaseDatosLocal` (gráfica y máquina del tiempo)
  y `EscanerSetups153`.
- Validación de identidad por activo +
  temporalidad + fuente: en la carrera de fuentes
  una serie cuya escala sea incompatible con el
  precio real del activo abierto se rechaza y
  manda la siguiente fuente
  (`escalaCompatible197`, factor 4). La gráfica
  y la fila MAX/MIN 24 H pasan su precio real
  como referencia, así escala Y, MAX 24 H,
  MIN 24 H, VWAP, Bollinger, Ichimoku, Fibonacci,
  volumen y mini ventanas salen de la misma
  serie del activo abierto.
- Claves de caché nuevas (`velas197:`, histórico
  `197|`) para no servir velas guardadas de otro
  instrumento.
- `GraficosVelas.actualizarEnCurso` ya no inyecta
  el precio vivo en una serie de otra escala y
  `Sincronia129.fusionarVelas` no conserva la
  vela activa envenenada: al llegar la descarga
  correcta manda entera sin mezclar series.
- Estado de carga de la gráfica con clave activo
  + temporalidad, como las velas, para no encimar
  textos ni mezclar la temporalidad anterior al
  cambiar. Mini ventanas por tercios, mapa de
  calor detrás de las velas o motivo exacto,
  demanda verde arriba y oferta roja abajo con
  cantidades reales y diseño industrial quedan
  como estaban, ahora sobre velas visibles.
- ANACRONÍA «PRÓXIMAMENTE · SIN DATO SUFICIENTE»
  pese a las velas declaradas queda como pendiente
  separado declarado, sin mezclarlo en esta fase.
- Pruebas `Fase197Test` que reproducen el fallo
  del video; heredada `Fase119Test` actualizada
  (ya no espera el símbolo pelado) y pruebas de
  versión actualizadas a 1.10.1-fase197 vc198.

## Cierre de la fase

Rama propia tras la fase 196 publicada, pruebas
Fase197, compilación y pruebas en CI, firma en
Termux sin leer ni mostrar la contraseña,
publicación automática Latest con el commit junto,
APK entregada y nada instalado por Muse.

Pendiente la comprobación de Dujani en su RedMagic
en todas las temporalidades: gráfica visible con
velas del activo abierto en cada una, MAX/MIN y
VWAP en su escala real y sin textos encimados al
cambiar de temporalidad. Nunca `emulator-5554`.
