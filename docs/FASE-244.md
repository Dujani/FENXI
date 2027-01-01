# Fase 244 — Tirón que queda en Auto Trading

Versión 1.14.8-fase244, versionCode 245, rama
fase244-scroll-fondo desde la cabeza publicada
de la fase 243
(f95fcd13071cbff8b7f87f76b4e32a5d3788dc7c).

Auditoría ADB/Shizuku en el RedMagic con
v1.14.7: 13,17–27,38 % de frames con tirón,
p50 26–30 ms, p90 36–57 ms, frames sueltos de
segundos, CPU 195 % con DefaultDispatcher
95,6/35,3/19,6 % y HeapTaskDaemon 40,6 %.

Corrección: una sola carga Auto Trading a la
vez con semáforo, cancelando la anterior al
cambiar de activo; velas, ballenas y flujos
secuenciales limitados y la IA diferida tras
pintar; vaciado de ticks con un solo mapa por
lote sin copiar mapa/serie/velas por tick ni
actualizar estado sin cambio; señal y
senalIA39 fuera de la composición en un hilo
limitado, fusionadas por cubo de 15 s y
cancelables conservando el resultado visible;
panel IA/fuentes diferido 1,2 s; en lista
perezosa sin textura, marco ni shader AGSL
por placa/chip, solo degradado metálico.
Sin quitar información ni cambiar el diseño.

Su comprobación en el RedMagic manda.
