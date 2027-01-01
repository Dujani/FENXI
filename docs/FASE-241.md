# Fase 241 — Auto Trading carga rápido sin congelar

Versión 1.14.5-fase241, versionCode 242, rama
fase241-autotrading-carga-rapida desde la cabeza
publicada de la fase 240
(eba595a21d72cf36a39bb5625a51da8173967ac6).

## Auditoría Shizuku en el RedMagic real

Medido con Shizuku rish (uid 2000), sin instalar
nada, nunca emulator-5554: 1.180 frames, 15,00 %
con tirón (56,44 % legacy), p50 25 ms, p90 42 ms,
p95 73 ms, p99 150 ms, hilo UI lento 99 veces,
comandos de dibujo lentos 172, latencia de
entrada alta 1.781; GPU p50 8 ms (bien): el
cuello es CPU/hilo principal. CPU 0 % en reposo
en esta medición, PSS nativo ~221 MB.

## Causa y corrección

cargarAutoTrading217 cargaba en serie velas ->
ballenas -> flujos -> prepararIA -> ejecutarIA
(todas las IA en cadena), y la pantalla esperaba
350 ms antes de empezar y 500 ms para el panel
IA; cada resultado recomponía todo el panel y
precios() reconstruía el mapa en cada llamada.
Ahora: velas, ballenas y flujos en paralelo en
segundo plano, reutilizando lo fresco (velas
<60 s, ballenas/flujos <5 min, análisis IA
<2 min del mismo activo), sin esperas antes de
pintar/cargar, panel IA a los 120 ms y precios
recordados por cotizaciones. Sin quitar
información ni funciones. Su comprobación en
el RedMagic manda.
