# Fase 239 — Secciones tres columnas, IA Noticias, fluidez Auto Trading

Versión 1.14.3-fase239, versionCode 240, rama
fase239-secciones-tres-columnas desde la cabeza
publicada de la fase 238
(92070b0a0cb1727b24fc1e69bf140a1120f828ba).

## Radar en vivo y Seguimiento a Secciones

Radar en vivo (002) y Seguimiento (009) salen de
Funciones de Inicio y se mueven a Secciones con el
mismo formato de botones de Secciones, en orden
alfabético con las demás entradas (24 en total),
sin perder funcionalidad ni información.

## Tres columnas, letra e iconos adaptados

Los botones de Secciones dejan de estar en dos
columnas y pasan a tres columnas. El tamaño de
letra de título y subtítulo se adapta según la
longitud para entrar completo en cada contorno
sin salirse, sin cortarse y sin letras
verticales; los iconos se hacen más pequeños
(34 en vez de 58) adaptados al contorno.

## IA en Noticias: causa raíz y corrección

La captura de Dujani decía «IA NO USADA EN
NOTICIAS… SE PROBARON 14 LLAMADA(S) IA · SIGUE LA
CLASIFICACIÓN LOCAL POR ALGORITMOS». Causa raíz en
el código: los modelos de razonamiento responden
prosa (muchas veces en inglés) sin las líneas
numeradas pedidas, y el parser exigía el número
de noticia para rescatar sentimiento e impacto;
la cadena probaba las 14 IA disponibles y ninguna
dejaba clasificación aprovechable. Corrección:
prompt mínimo de una noticia que pide solo dos
palabras (SENTIMIENTO|IMPACTO) en el rescate una
por una con la IA interna integrada y todas las
disponibles, y el parser rescata el
sentimiento/impacto nombrado en cualquier parte
de la respuesta cuando se pidió una sola noticia
(sin inventar correspondencia). Lo mismo aplica
en todos los apartados junto con los algoritmos;
motivo exacto solo si ninguna IA responde.

## Auto Trading lento: causa raíz y corrección

Causa raíz en el código: Cuerpo43 es una Column
con scroll (no perezosa), así que Auto Trading
compone, mide y dibuja TODO el panel de una vez
en el hilo principal al entrar, y cada tick de
precio recompone el árbol entero porque recibe
el estado completo; además la serie se
invalidaba con state.series entero (cualquier
activo) y TradingAgents se recalculaba en cada
recomposición. Corrección: la serie solo depende
de la cotización del activo abierto,
TradingAgents recuerda su resultado por
activo/serie/señal, y los paneles pesados de
abajo (TradingAgents, IA y fuentes) entran
diferidos 500 ms tras pintar lo visible, sin
quitar información ni funciones. Su comprobación
en el RedMagic manda para declarar si dejó de
congelarse.
