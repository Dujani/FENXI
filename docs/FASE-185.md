# Fase 185 — Demanda arriba y oferta abajo en la vela activa

Autorizada por Dujani el 2026-12-26 tras la fase 184, con la
captura 1000518571_163_60lt.jpg (Oferta 464.6 en rojo arriba y
Demanda 464.5 en verde abajo) y su corrección: que la demanda
esté arriba y la oferta esté abajo, o sea invertido, igual con
las cantidades de cuánto es lo que está valiendo en ese momento
la oferta y la demanda. Autorizó pese al aviso de seguridad la
fase 185 completa.

## Qué se implementó, todo detallado sin resumir

1. En la primera vela activa del lado derecho de la gráfica
   aparece la información de la captura en forma de diseño
   industrial con el mismo diseño de la aplicación: placa con
   relieve, sombra, contorno cobre y línea al cierre de la
   vela activa, pegada junto a esa vela sin taparla (a su
   derecha si cabe, a su izquierda si no, siempre dentro del
   contorno).
2. Invertido a la captura: la demanda va en verde ARRIBA y la
   oferta va en rojo ABAJO, para que al momento de que suba o
   baje se diga si es oferta o demanda.
3. Igual con las cantidades de cuánto está valiendo en ese
   momento cada una: los montos salen del libro de órdenes
   real que ya carga la gráfica cada 5 segundos. La demanda es
   el mejor precio de compra (bid más alto) con su cantidad
   real en ese nivel y la oferta es el mejor precio de venta
   (ask más bajo) con su cantidad real en ese nivel; al subir
   o bajar el precio los montos se actualizan con el libro.
4. Sin libro real no se inventa ningún monto: la placa declara
   el motivo exacto SIN LIBRO, SIN DEMANDA o SIN OFERTA.
5. Letra con la fuente elegida, ajustada al tamaño de la
   placa, sin cortarse ni ponerse vertical.

## Dónde

- `graficas/OfertaDemanda185.kt`: núcleo nuevo, mejor demanda
  y mejor oferta del libro real con cantidades y motivo exacto.
- `diseno/GraficoIndicadores121.kt`: dibujo de la placa
  industrial demanda verde arriba / oferta roja abajo junto a
  la primera vela activa del lado derecho.
- Pruebas `Fase185Test`.
