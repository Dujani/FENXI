# Fase 240 — IA Noticias, Fundamental fuera, 7.1/10, TradingAgents en ANACRONÍA, scroll

Versión 1.14.4-fase240, versionCode 241, rama
fase240-noticias-anacronia-scroll desde la cabeza
publicada de la fase 239
(66ef73181cd17e1630db5068be2598b04775b8f8).

## Por qué seguía IA NO USADA EN NOTICIAS

La captura decía 14 llamadas: 2 de la principal
+ 12 del rescate una por una. Es decir, la cadena
solo probaba la principal: extras salía vacío
(catálogo de modelos nunca cargado en prefs),
online/nube sin clave/servidor, y los estados del
motor (MOTOR INTEGRADO NO RESPONDIO, SIN MODELO,
PAUSADO, sin alcance, respuesta sin texto) no
eran reintentables, así que no rotaba a las demás
IA disponibles; encima el motivo disfrazaba esos
estados de «razonamiento sin clasificación» y el
extractor devolvía «RESPUESTA RECIBIDA» para
respuestas choices.text/delta. Corrección: estados
reintentables con rotación a respaldo/elegidos,
catálogo /v1/models en vivo si está vacío,
rescate una por una también con las demás IA,
extractor completo y motivo exacto real. Todas
las IA disponibles sin excepción; motivo exacto
solo si ninguna responde.

## Fundamental y calendario fuera de Noticias

FUNDAMENTAL Y CALENDARIO sale solo del apartado
Noticias; ya aparece en su apartado (Calendario)
y la información no se pierde.

## 7.1 / 10 a la izquierda

Los números pasan al lado izquierdo de la barra
roja de cuadritos en la tarjeta de noticia y en
la oficial, sin cambiar valor ni barra.

## TradingAgents complementario de ANACRONÍA

La firma ya no va sola en Auto Trading; vive
dentro de ANACRONÍA/Detalle como complemento,
un solo voto sin doble voto, sin órdenes reales.

## Auditoría Shizuku y scroll

Medido en el RedMagic real con Shizuku rish
(uid 2000), sin instalar nada: 5.641 frames,
25,92 % con tirón (56,28 % legacy), p50 27 ms,
p90 53 ms, p99 117 ms, hilo UI lento 715 veces,
comandos de dibujo lentos 1.451, latencia de
entrada alta 7.814; GPU bien (p50 10 ms): el
cuello es CPU/hilo principal, no GPU. CPU de
FĒNXĪ 68 % incluso en segundo plano
(DefaultDispatch 92,8 %, GC HeapTaskDaemon
50 %, 8:18 de CPU), PSS 401 MB. Motivos: Column
con scroll no perezosa que compone todo el panel,
cada tick recompone el árbol, claves de lista
construidas en cada recomposición y paneles
pesados en Auto Trading. Corrección: fuera el
panel TradingAgents de Auto Trading, clave de
Noticias con remember por cubo/filtro/lista y
paneles pesados diferidos (239). Su comprobación
en el RedMagic manda.
