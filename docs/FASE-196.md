# FĒNXĪ fase 196 — Ocultar Régimen y arreglar Fundamental

Versión 1.10.0 Alfa, versionCode 197, rama
`fase196-regimen-oculto-fundamental` desde la
fase 195 publicada v1.9.9.

## Orden de Dujani

Autorizada el 2026-12-26 20:14 CST: «Sí, fase 196
tras 195 ocultar Régimen y arreglar Fundamental»,
capturas 1000518774_189_rsqd.jpg (RÉGIMEN DE
MERCADO Y EXPOSICIÓN: amplitud 55.63 %, tendencia
72.85 %, techo 65 %, régimen mixto; «si no es
indispensable a la vista, pues ocultalo») y
1000518775_190_rze3.jpg (FUNDAMENTAL Y CALENDARIO:
calendario económico sin dato cargado todavía,
sentimiento 6 alcistas y 6 bajistas de 300
noticias, ganancias PRÓXIMAMENTE falta fuente sin
clave verificada y duplicado cargando fuentes sin
clave y con clave gratuita; «Eso qué significa.
Cómo se puede arreglar.»).

Esperadas en orden 192 v1.9.6, 193 v1.9.7, 194
v1.9.8 y 195 v1.9.9 publicadas Latest sin duplicar
corridas.

## Cambios

- RÉGIMEN DE MERCADO Y EXPOSICIÓN oculto de la
  vista (ya no se pinta Regimen187 en Mercado),
  sin quitar la lógica: el techo de exposición se
  sigue calculando dentro y sigue bloqueando o
  permitiendo Oportunidad (Swing187) y disciplina
  (Disciplina187).
- Causa del calendario sin dato: las fuentes
  oficiales sin clave ya existían (Reserva
  Federal FOMC, Banco Central Europeo y BEA,
  verificadas en vivo el 2026-12-26 respondiendo
  200 sin clave), pero cargarCalendario() solo se
  disparaba en la sección Calendario y pantallas
  022/047, nunca al abrir Noticias (010), donde
  vive FUNDAMENTAL Y CALENDARIO. Ahora también se
  carga al abrir Noticias.
- La placa muestra los próximos eventos reales
  con organismo, título, fecha y hora en la hora
  del teléfono; cargando mientras descarga; o el
  motivo exacto de cada fuente oficial si ninguna
  responde. Nunca «sin dato cargado todavía».
- Ganancias por empresa en un solo texto, el de la
  fase 188: dato real Nasdaq sin clave si responde
  (verificado el 2026-12-26: no respondió en casi
  un minuto), o Alpha Vantage con la clave
  gratuita guardada en Ajustes, APIs, o
  PRÓXIMAMENTE rojo pulsable con motivo exacto y
  dónde guardar la clave. Fuera el duplicado
  PRÓXIMAMENTE de la fase 183 más CARGANDO eterno.
- Sentimiento por titulares, conteo declarado,
  conservado. Diseño industrial sin inventar.

Nuevo `trading/Fase196.kt`, pruebas `Fase196Test`.
