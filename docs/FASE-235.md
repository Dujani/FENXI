# Fase 235 — Auto Trading sin textos viejos y scroll fluido

Versión 1.13.9-fase235, versionCode 236, desde la cabeza
publicada de la fase 234 v1.13.8
(765c261b2dc6d5a7d1b59b76c811bba49088e42c).
Origen: video de Dujani de Auto Trading XRP y su orden de
verificar por qué se traba el scroll en Auto Trading y otras
secciones.

## Auto Trading

- Fuera la línea «CON TODO · ANACRONÍA» de Auto Trading,
  igual que en ANACRONÍA Detalle en la fase 234; queda
  DIRECCIÓN.
- Fuera «CONFIANZA INFORMATIVA» y «LA CONFIANZA
  INFORMATIVA NO ES PROBABILIDAD DE BENEFICIO»; queda solo
  «SIMULADOR porcentaje · R/B» con valores reales de la
  señal (Motor52), también en la explicación del ticket
  (TamanoTicket).
- DIRECCIÓN sin NEUTRAL visible: predominante real por
  media corta/larga y momentum de la serie,
  COMPRAR/LARGO en verde o VENDER/CORTO en rojo. La
  DECISIÓN sigue intacta: si media y momentum no
  concuerdan, ESPERAR CONFIRMACIÓN · NO ENTRAR TODAVÍA,
  y AUTO PAPER sigue sin operar en ese caso.

## Auditoría botón por botón Auto Trading

- DECISIÓN: Fase215Core.decision215 desde la dirección
  real de Motor52.senal; NEUTRAL interno = NO ENTRAR.
- CONFIRMACIÓN: distancia real precio-entrada en %.
- TU POSICIÓN EN PAPEL: almacén paper real
  (AlmacenTrading), ganancia/pérdida con precio real.
- DIRECCIÓN: predominante235 real, SIMULADOR confianza
  y R/B 2.0 de Motor52 (objetivo al doble del stop).
- ENTRADA/STOP/OBJETIVO: precio real y distancia por
  volatilidad 20 periodos real de la serie.
- A FAVOR: media corta/larga y momentum 7 reales.
- EN CONTRA: volatilidad 20 real y SIMULADOR % · R/B.
- USAR STOP/OBJETIVO IA: copia stop/objetivo reales de
  la señal a los campos; sin señal no hace nada.
- SEMI: PREPARAR ORDEN: prepara campos y declara que
  falta el sí expreso; no abre orden.
- AUTO PAPER: EVALUAR: exige modo AUTOMÁTICO y señal
  concordante; si no, motivo exacto y no opera.
- SIMULADOR · SIN DINERO REAL: abre el simulador paper.
- DINERO REAL · BLOQUEADO: muestra el motivo exacto de
  bloqueo (Fase216Core), nunca opera dinero real.
Sin valores fijos inventados; lo que falta se declara.

## Fluidez de scroll (Auto Trading y demás apartados)

Causas reales encontradas en código:
1. `key(tick)` en Auto Trading destruía el remember de
   todos los hijos en cada actualización.
2. `SelectorMercadoCore.universo71()` reconstruía el
   universo completo en cada recomposición.
3. `cierres43` y `Motor52.senal` corrían en cada
   recomposición (cada tick de precio).
4. `Cuerpo43.onGloballyPositioned` reasignaba el rect
   de compartir en cada frame de scroll en todos los
   apartados que lo usan.
Correcciones sin quitar información, funciones ni diseño:
tick leído sin key(), universo cacheado una sola vez
(lazy), serie y señal con remember por clave, y rect
guardado solo si cambia. La fluidez real se comprueba en
el RedMagic de Dujani; no se declara perfecta por CI.
