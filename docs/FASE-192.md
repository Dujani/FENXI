# Fase 192: backtest oculto, ICT y Patrones con velas reales de la grafica, nombres reales sin clave interna, Day Trading por renglones v1.9.6

Autorizada por Dujani el 2026-12-26 18:45 CST con «Si, fase
192 tras 191», con su aclaracion de las 18:43 CST que manda
sobre la propuesta anterior de compactar el backtest: si
solamente es informacion, ocultarlo. Orden estricto sin
duplicar: 188, 189, 190 y 191 publicadas en ese orden antes
de implementar la 192. Capturas suyas de las 18:42 CST en
Detalle de Activo de la v1.9.1: INVESTIGACION Y BACKTEST
AUDITADO como pared de texto con 146 activos, claves
internas M54 y duplicados; ICT diciendo COIN sin velas
(0, minimo 12) con la grafica en 4H y 164 velas reales y
151 activos cargados; PATRONES diciendo serie insuficiente
(0, minimo 30); DAY TRADING como parrafo corrido con
claves M54 terminando en «sin ordenes reales».

## Instruccion completa, sin resumir

1. Ocultar completo el apartado INVESTIGACION Y BACKTEST
   AUDITADO · TODO EL MERCADO de Detalle de Activo porque
   solamente es informacion: no compra, no vende, no vota
   en el consenso, no cambia la senal y no abre pantalla.
   Ocultar el titulo y la lista entera de 146 activos. No
   tocar ANACRONIA, Maquina del Tiempo, consenso ni
   senales.
2. Corregir ICT DINERO INTELIGENTE para que reciba las
   velas reales del activo abierto que ya cargo la grafica
   y calcule bloque de ordenes, hueco de valor justo,
   liquidez y zona prima o descuento para todo el mercado
   sin excepcion al abrir o buscar cualquier activo. Si de
   verdad faltan velas, motivo exacto con cuantas hay y
   cuantas faltan; nunca cero cuando la grafica muestra
   velas.
3. Corregir PATRONES DE GRAFICA igual: recibir la serie
   real del activo abierto y detectar hombro-cabeza-hombro,
   triangulo y bandera con evidencia, o motivo exacto.
4. Nombres reales sin clave interna M54-ACCIONES-,
   M54-ETF-, M54-CRIPTO-, M54-MATERIAS-, M54-REITS-,
   M54-INDICES-, M54-FOREX-, M54-BONOS- ni M54-DERIVADOS-
   en ICT, Patrones, Day Trading y cualquier lista visible
   de estos apartados; sin duplicados del mismo activo
   (NVDA, PLATA, NASDAQ y SP500 se veian duplicados).
5. Day Trading: cada activo en su renglon o placa
   industrial, nombre real, variacion 1 h verde o roja y
   volumen real; conservar el texto de rupturas y scalping
   solo con temporalidades reales y puerta de disciplina
   pasada, sin ordenes reales: solo mira y avisa, no
   compra ni vende y el dinero real sigue bloqueado.
6. Diseno industrial de placas, relieve y colores, sin
   inventar botones ni secciones, sin quitar informacion
   salvo el backtest oculto por orden suya, letras
   horizontales completas sin cortarse ni ponerse
   verticales.
7. Rama propia de fase 192 desde la cabeza publicada de la
   191, version siguiente, pruebas propias y heredadas
   actualizadas, CI, corregir fallos en la misma rama,
   firmar en Termux sin leer ni mostrar la contrasena,
   publicar Latest no pre-release con APK y update.json,
   APK en la carpeta de entregas del objetivo, actualizar
   GOAL.md y nada instalado en su telefono.

## Causa del cero en ICT y Patrones

- `diseno/PrimitivasPantallasUi.kt` (`Grafico43`): las
  velas reales de la temporalidad elegida se descargaban y
  vivian solo dentro de la grafica (`velasReales` local).
- `trading/Complementos187.kt`: ICT leia
  `quotes[def.id]?.velas`, que en la cotizacion de mercado
  viene vacio, y Patrones leia `quotes[def.id]?.serie`,
  tambien vacia para el activo abierto desde el catalogo.
  Por eso ambos decian 0 aunque la grafica mostrara 164
  velas reales y hubiera 151 activos cargados.
- Los nombres salian de `assetId.uppercase()`, es decir la
  clave interna `M54-ACCIONES-NVDA`, y el mismo activo
  entraba dos veces por dos caminos (catalogo propio y
  diez mercados), de ahi los duplicados.

## Implementacion

- Nuevo `trading/Fase192.kt`: puente `VelasGrafica192`
  (estado observable id -> temporalidad y velas reales que
  la grafica ya cargo), `nombreReal192` (simbolo real del
  catalogo, nunca la clave M54), deduplicacion por activo
  real, `ict192` y `patrones192` con las velas o serie de
  la grafica del activo abierto y motivo exacto de cuantas
  hay y cuantas faltan si de verdad faltan, y filas de Day
  Trading sin duplicados.
- `Grafico43` entrega sus velas reales al puente cada vez
  que cambian, para cualquier activo de todo el mercado al
  abrirlo o buscarlo y en la temporalidad elegida.
- Backtest: fuera la llamada y el composable visible en
  Detalle de Activo; la logica queda dentro sin mostrarse.
  ANACRONIA, Maquina del Tiempo, consenso y senales sin
  tocar.
- Day Trading: placa industrial con un renglon-placa por
  activo, nombre real, variacion 1 h en verde o rojo y
  volumen real o VOLUMEN SIN DATO, y el texto de rupturas
  y scalping con puerta de disciplina y sin ordenes
  reales conservado.
- Swing tambien muestra nombre real sin clave interna y
  sin duplicados, porque es lista visible de estos
  apartados.
- Pruebas `Fase192Test` y heredadas actualizadas a
  v1.9.6 vc193; la de la fase 187 ahora exige que el
  backtest ya no se muestre.
