# Fase 194: Mapa de Calor que no aparecia, zonas de liquidez reales visibles o motivo exacto v1.9.8

## Instruccion de Dujani (2026-12-26 19:40 CST)

Captura con el boton MAPA DE CALOR activo en rojo, leyenda
MAPA DE CALOR / BOLLINGER %B 89% / VWAP 96.64 / ICHIMOKU
BAJO LA NUBE / FIBONACCI CERCA 38.2%, mini ventanas COMPRA
MINORISTA y fondo oscuro rojizo sin zonas de liquidez:
«No aparece el mapa de calor». Autorizo «Si, fase 194 tras
193 corregir Mapa de Calor» y despues «Autorizo pese aviso
seguridad fase 194 completa».

## Causa exacta

1. El libro de ordenes solo venia de Kraken Depth y solo
   para 16 simbolos fijos (`parKraken119`). Un activo sin
   par en esa lista (acciones como COIN y la mayoria de
   criptomonedas) quedaba con libro vacio: el mapa no se
   pintaba y la grafica no decia el motivo; el fondo
   oscuro rojizo de la captura era la nube Ichimoku.
2. Cuando si habia libro, el resplandor difuminado tenia
   alfa maxima 0,15, casi invisible sobre el fondo.

## Correccion

- Libro real buscado en orden, todo publico sin clave y
  verificado en vivo el 2026-12-26: Kraken Depth (par
  conocido y par dinamico SIMBOLOUSD, por ejemplo PEPEUSD
  que no estaba en la lista fija), OKX
  `market/books?instId=SIMBOLO-USDT` y Coinbase Exchange
  `products/SIMBOLO-USD/book?level=2`. La primera fuente
  con libro real manda y queda declarada.
- Con libro real: zonas de liquidez difuminadas con
  colores sobre la grafica (verde compra, rojo venta,
  amarillo neutro) con alfa visible 0,12..0,52 segun la
  intensidad real de cada fila y nucleo de fila en su
  precio exacto, detras de las velas sin taparlas.
- Sin libro real de ninguna fuente, o con libro fuera
  del tramo visible: placa industrial en la grafica con
  el motivo exacto (sin libro publico sin clave en
  Kraken, OKX ni Coinbase para ese activo; cargando
  libro real; o libro fuera del tramo visible), en
  lugar del fondo vacio. Nunca liquidez inventada ni
  manchas falsas.
- Se conservan Bollinger, VWAP, Ichimoku, Fibonacci,
  Volumen y las mini ventanas tal cual, con diseno
  industrial de placas, relieve y colores.

## Cambios exactos

- Nuevo `graficas/MapaCalor194.kt`: resultado con libro,
  fuente y motivo; alfa visible; pares dinamicos Kraken,
  OKX y Coinbase; parsers de libro OKX y Coinbase;
  motivo exacto sin zonas.
- `datos/BaseDatosLocal.kt`: `mapaCalor194` con la
  cadena de fuentes reales en orden; `mapaCalor121`
  queda como envoltura para los demas usos.
- `diseno/GraficoIndicadores121.kt`: alfa visible,
  nucleo de fila y placa industrial de motivo exacto
  cuando el Mapa de Calor esta activo sin zonas.
- `diseno/PrimitivasPantallasUi.kt`: estado del motivo
  y llamada a `mapaCalor194` en el refresco del libro.
- Prueba `Fase194Test`, version 1.9.8-fase194
  versionCode 195 y pruebas heredadas de version
  actualizadas.

## Limites honestos

Acciones, indices, divisas y materias primas no tienen
libro de ordenes publico sin clave en Kraken, OKX ni
Coinbase: para esos activos la grafica declara el motivo
exacto en lugar de pintar calor inventado. Pendiente la
comprobacion de Dujani en su RedMagic: zonas visibles con
libro real y motivo exacto sin libro. Nada instalado por
Muse.
