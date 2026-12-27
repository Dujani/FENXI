# Fase 191: demanda y oferta sin guion, cantidad que vale en ese momento el activo v1.9.5

Autorizada por Dujani con «Si» en el chat principal tras la
fase 190 publicada v1.9.4 Alfa Latest, con la captura
`1000518677_171_78o6.jpg`: la placa de Demanda verde arriba
y Oferta roja abajo muestra un guion «—» en ambas filas y
SIN LIBRO. Orden estricto 187, 188, 189, 190 y despues 191,
sin duplicar corridas.

## Instruccion completa, sin resumir

En lugar del guion en ambos debera aparecer la cantidad que
vale en ese momento el activo, la criptomoneda o el
mercado; si la vela sube la demanda valdria mas, si baja la
oferta roja valdria menos; dos cantidades reales visibles al
mismo tiempo, demanda cantidad y oferta cantidad, sin guion
y sin inventar. Libro real o motivo exacto si falta, diseno
industrial de placas con relieve y colores.

## Causa del guion y del SIN LIBRO

- `graficas/OfertaDemanda185.kt`: el monto nulo se pintaba
  como «—» y las filas solo llevaban el precio bid o ask,
  sin la cantidad del nivel.
- `diseno/GraficoIndicadores121.kt`: dibuja la placa con el
  libro que ya carga la grafica, sin pasarle el precio
  vigente de la vela activa.
- `datos/BaseDatosLocal.kt`: `mapaCalor121` solo trae libro
  real de Kraken Depth si el activo tiene par en Kraken; si
  no hay par, el libro queda vacio y la placa declaraba
  SIN LIBRO con guion en ambas filas.

## Implementacion honesta

- Con libro real: Demanda verde arriba es el mejor bid real
  y Oferta roja abajo es el mejor ask real, cada uno con la
  cantidad real de su nivel visible sin cortar, dos
  cantidades reales al mismo tiempo.
- Sin libro o con un lado faltante: no se inventa ningun
  bid ni ask. En la fila que falta va el precio real
  vigente de la vela activa, su cierre actual, que se mueve
  en cada refresco, como cantidad que vale en ese momento
  el activo, la criptomoneda o el mercado, sin guion y
  manteniendo visible el motivo exacto SIN LIBRO,
  SIN DEMANDA o SIN OFERTA debajo de la placa. Si la vela
  sube, ambos montos suben y la demanda verde vale mas; si
  la vela baja, ambos montos bajan y la oferta roja vale
  menos.
- Si ni precio vigente real existe: motivo exacto y texto
  del motivo en las filas, nunca un guion pelado ni un
  monto inventado. La diferencia oferta menos demanda solo
  se declara con ambos lados reales del libro.
- Diseno industrial intacto: placa verde de demanda arriba
  y placa roja de oferta abajo con relieve, sombra, contorno
  cobre y linea al cierre de la vela activa, en la primera
  vela activa del lado derecho sin taparla.

## Archivos

- `graficas/OfertaDemanda185.kt`: calculo con precio vigente
  real de respaldo, cantidades del nivel, filas sin guion.
- `diseno/GraficoIndicadores121.kt`: pasa el cierre real de
  la vela activa a la placa.
- Pruebas `Fase191Test` (libro real bid y ask con cantidad,
  sin libro usa el cierre real en ambas sin guion y se mueve
  al subir y bajar la vela, lado faltante, sin precio motivo
  exacto) y `Fase185Test` heredada actualizada.
- Version 1.9.5-fase191, versionCode 192, pruebas heredadas
  de version actualizadas como en las fases anteriores.

Pendiente la comprobacion de Dujani en su RedMagic: demanda
y oferta sin guion, montos vivos al subir y bajar la vela, y
motivo exacto sin libro. No perfecto ni 1:1 hasta su captura.
