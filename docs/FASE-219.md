# Fase 219 — Auto Trading simple, IA y fuentes, miedo/codicia aparte

Autorizada por Dujani el 2026-12-29 con ocho capturas de Auto Trading, dos de FreeLLMAPI y una de miedo/codicia: simplificar Auto Trading, quitar SIGUE ESTOS TRES PASOS y sus cinco botones poniendo buscar activo como la tarjeta XRP, detectar modelos configurados/elegidos/descargados sin repetir IA, y miedo/codicia por temporalidad aparte de las gráficas con orden 15S izquierda hasta 1MES derecha. Los mensajes de commit de esta fase se llaman nada más «correcciones».

## Causas verificadas en código

1. FreeLLMAPI: Ajustes guarda el modelo ELEGIDO en `sel.<repo>` y ELEGIR TODOS en `selTodos.<repo>`, pero Auto Trading leía otra clave, `principal`, que solo se llenaba con el botón PRINCIPAL. Por eso Ajustes decía ELEGIDO: AGNES-2.5-FLASH (379 de 379) y Auto Trading decía SIN MODELO PRINCIPAL ELEGIDO.
2. Miedo/codicia: su temporalidad era la misma global de las gráficas (`TemporalidadPersistente143`), así que tocar ahí cambiaba las gráficas; solo volatilidad y volumen usan la ventana y caían a la variación de 1 h cuando no había velas de la ventana, dando lo mismo en 15S..30M que en 1H; y cada cambio redesargaba dominancia y tendencias de CoinGecko antes de recalcular, dejando «CALCULANDO PROPIO…» con la aguja en 50.
3. El mismo NO USADO salía en IA USADAS, INVENTARIO AUTOMÁTICO e IA Y ALGORITMOS PERSISTENTES, con cuatro botones ANALIZAR / IR A AJUSTES DE IA iguales y nombres «IA ONLINE»/«IA NUBE» que se leían IA IA.

## Corrección

- Fuera SIGUE ESTOS TRES PASOS, sus cinco botones y EL MISMO CAMINO SIEMPRE; ayuda y palabras dentro de AJUSTES Y AYUDA cerrado. En su lugar, buscar activo como tarjeta XRP arriba, temporalidad compacta persistente, gráfica, decisión y ticket en una tarjeta, acción, modos y mercado compactos, posiciones en una línea si no hay ninguna, IA Y FUENTES cerrado, control según estado con KILL SWITCH cerrado y ajustes cerrado.
- Una sola fuente de verdad FreeLLMAPI: elegir o elegir todos deja el modelo como principal y, si principal quedó vacío de antes, se detecta el ELEGIDO del motor integrado 3002 al leer. DISPONIBLE cuando está configurada y aún no llamada; USADA solo tras llamada real con hora y voto. Nombres FREELLMAPI, MODELO LOCAL, ONLINE, NUBE · SERVIDOR PROPIO, sin IA IA.
- Alertas redes: PRÓXIMAMENTE una sola línea roja por red.
- Miedo/codicia: temporalidad propia guardada aparte (`temporalidad_miedo219`), no toca gráficas/Auto Trading/simulador ni viceversa; orden 15S, 30S, 1M, 5M, 15M, 30M, 1H, 4H, 12H, 1D, 1S, 1MES; dominancia/tendencias con caché de 10 minutos; sin velas de la ventana el componente queda sin dato declarado, sin caer a 1 h; ANTES es el último valor de esa temporalidad. alternative.me tal cual, sin mezclar.
- Dinero real bloqueado, paper primero. Nada instalado en el RedMagic por Muse; su captura manda, clase E sin medición.

## Agregado donaciones y PRÓXIMAMENTE
- Conversión: espejo público de datos Binance, Kraken y Coinbase de respaldo con fuente y hora; último precio real guardado por moneda con antigüedad declarada; reintentos acotados y botón REINTENTAR PRECIO, sin REINTENTANDO eterno.
- Binance Pay no fija moneda ni monto y así se declara en todos los textos; en cadena sí fija moneda, red, memo y monto cuando el formato lo lleva.
- Enlace Binance Pay no se muestra en claro; copiar lleva el destino exacto. Solo dominios Binance/PayPal esperados; un enlace de otro dominio no sustituye el destino.
- QR verificado decodificando y comprobando destino y, según vía, dominio Binance Pay o dirección/red/memo/monto.
- Botón PayPal limpio y centrado, declara que fija el monto en MXN. Monto solo numérico mayor que cero.
- PRÓXIMAMENTE auditado: quedan solo con motivo exacto cuando falta clave/sesión/token/servidor o dato real; lo cargado e implementable se detecta y se usa.
