# Fase 193: quitar USD duplicado en CONFIRMACIÓN DE ENTRADA v1.9.7

Autorizada por Dujani el 2026-12-26 19:39 CST con «Sí,
fase 193 tras 192 quitar USD duplicado». Orden estricto
sin duplicar: fase 191 publicada v1.9.5 y fase 192
publicada v1.9.6 Latest antes de implementar la 193.
Su captura 1000518746_182_3ilg.jpg muestra
CONFIRMACIÓN DE ENTRADA: VENDER/CORTO $ 14.54 USD USD,
con la moneda repetida dos veces.

## Causa

formatoPrecio es el formateador monetario central y ya
devuelve símbolo, monto convertido y código de la moneda
elegida una sola vez, por ejemplo $ 14.54 USD o
$ 14.54 MXN. La fila de confirmación de la fase 189 le
agregaba además " USD" fijo, duplicando la moneda y
mintiendo cuando la moneda elegida no es USD.

## Corrección y auditoría de equivalentes

1. CONFIRMACIÓN DE ENTRADA deja solamente
   VENDER/CORTO $ monto moneda o COMPRAR/LARGO $ monto
   moneda, una sola moneda, la elegida en Ajustes, en
   todas las monedas sin duplicar símbolo ni código.
2. TamanoTicket150.usd150 tenía el mismo duplicado
   formatoPrecio + " USD" y quedó igual de limpio.
3. Avisos externos, vigilancia, reglas de alerta y el
   panel principal agregaban la unidad del activo tras
   formatoPrecio: con unidad USD duplicaban la moneda.
   Ahora usan codigoActivo, que deja vacío en USD y
   conserva cualquier otra unidad, sin quitar información.
4. Portafolio anteponía "$" a formatoPrecio, que ya
   trae su símbolo, duplicándolo en el precio, en P/L y
   en el precio medio; se quitó el símbolo antepuesto
   conservando el signo + o - del P/L.
5. Los textos con número crudo más " USD" (sin pasar por
   formatoPrecio) no duplican y no se tocaron. Diseño
   industrial intacto, sin inventar funciones.

Versión 1.9.7-fase193, versionCode 194. Pruebas
Fase193Test y heredadas de versión actualizadas.
