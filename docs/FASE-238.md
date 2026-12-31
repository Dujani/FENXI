# Fase 238 — Funciones de señales a Secciones

Versión 1.14.2-fase238, versionCode 239, rama
fase238-secciones desde la cabeza publicada de la
fase 237 (615b4fc61c9ddd78f5592d24e52dd0e53a145316).

## Qué se movió

Todo el apartado «Funciones de señales» (submenú de
la pantalla Señales) se movió completamente a
Secciones, con el mismo diseño de botones de
Secciones (BotonSeccion52, rejilla de 2 columnas
desplazable, altura completa por botón) y en orden
alfabético: Aciertos y fallos, Alertas, Anomalías,
Aprendizaje IA, Auto Trading, Ballenas, Calibración
IA, Consolidación, Contagio, Divergencias,
Escenarios, Evaluación IA, Evidencias IA, IA en la
nube (PRÓXIMAMENTE rojo), Inteligencia IA, Manual,
Modos de IA, Oportunidades, Riesgos, Señal
destacada IA, Simulador y Vulnerabilidades.

La pantalla Señales ya no muestra el submenú
«Funciones de señales»; sus funciones viven ahora
en Secciones sin perder ninguna.

## Repetidas verificadas

- Auto Trading (049): estaba en Secciones y en
  Funciones de señales con la misma funcionalidad;
  queda una sola.
- Oportunidad/Oportunidades (027): misma pantalla,
  subtítulo más corto en Secciones; queda una sola
  complementada: «Hipótesis con evidencias e
  invalidación».
- Señales/Señal destacada IA (005): misma pantalla;
  queda una sola complementada: «Oportunidades IA ·
  Entrada, objetivo y stop loss calculados».
- Secciones (043) dentro de Funciones de señales
  apuntaba a esta misma pantalla y ya está en la
  barra inferior: fuera, sin perder función.
- Mercado (003) sale de Secciones porque ya está en
  medio de la barra inferior. Inicio, Noticias,
  Secciones y Ajustes tampoco se repiten dentro.

## Letras verticales de miedo/codicia

Causa: tres textos largos (actualizado, en vivo/base
alternative.me/ajuste y «AYER 10») compartían una
sola fila; al no caber, cada texto se aplastaba a
unas pocas letras de ancho y salía vertical letra a
letra, cortado a la derecha. Corrección: líneas
horizontales completas a ancho completo, con
«AYER n» en la segunda línea junto al dato en vivo,
sin quitar información. Mismo patrón corregido en
el cálculo propio («ANTES n»).

## Miedo/codicia 19 frente a Binance 14

Causa: la base oficial alternative.me del día era
19 (ayer 10) y el ajuste intradía de la fase 236
salía +0 por escala débil y cancelación al
redondear; Binance marcaba 14 intradía con su
propia metodología, que no publica por API oficial
sin clave (verificado 2026-12-31: bapi 404). Ayer,
semana, mes y año tampoco coinciden entre fuentes
por metodología distinta; no se inventa el número
de Binance. Ajuste reforzado con todos los
algoritmos disponibles: amplitud 35 %, momentum
BTC 35 %, variación media 15 % y volatilidad
15 %, límite ±20, cada minuto, base y ajuste
declarados en pantalla.

## Fluidez anti-trabas

Causa raíz: cada tick (300 ms) y cada vela
WebSocket actualizaban el estado global y
recomponían la pantalla visible entera; Auto
Trading recalculaba la señal con cada tick y
cargaba velas/ballenas/flujos/ANACRONIA al entrar
antes de pintar. Correcciones sin quitar
información ni funciones: ticks y velas agrupados
en lote de un segundo, señal de Auto Trading solo
al cambiar activo o serie, carga pesada de Auto
Trading diferida 350 ms tras pintar, medición de
frames de la fase 236 intacta en Autodiagnóstico.

## Simulador solo en Secciones

El simulador de Auto Trading (panel con activo,
precio real, temporalidad, entrada/objetivo/corte
y simulación guiada en tres modos) se quitó de
Auto Trading y complementa el botón Simulador de
Secciones (028), junto a capital/riesgo/
apalancamiento y ventanas históricas que ya tenía.
Una sola entrada Simulador, sin perder
funcionalidad: operar en papel sigue ejecutando la
orden paper con su confirmación. El selector
«SIMULADOR · SIN DINERO REAL» de Auto Trading
ahora lleva a Secciones -> Simulador.

## IA en Noticias con todas las disponibles

Causa de «IA NO USADA EN NOTICIAS» con solo 2
llamadas: la cadena probaba la principal y su
reintento, y los extras solo eran elegidos/
seleccionado/locales instalados; sin modelo local
descargado ni elegidos, la cadena se acababa y
quedaba la clasificación local por algoritmos.
Ahora, sin excepción: integrada FreeLLMAPI, todas
las IA de Ajustes (nube, local, API, repositorios
y catálogos completos), todos los proveedores
online con clave empezando por el elegido, nube
con servidor y, si aún falta, una por una con la
integrada. Si no descargó modelo local, Automático
no se queda en local. Motivo exacto solo si
ninguna responde clasificación aprovechable.
