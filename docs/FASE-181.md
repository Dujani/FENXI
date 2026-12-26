# FĒNXĪ fase 181 — Carga rápida de datos

Versión 1.8.5 Alfa, versionCode 182, rama
`fase181-carga-rapida` desde la fase 180.

## Cómo se implementó, punto por punto

1. **Caché primero** — El último precio, las velas
   de cada temporalidad, la serie y las velas del
   detalle y las noticias guardadas se muestran al
   instante con su hora de guardado y se actualizan
   detrás (`CargaRapida181.cachePrimero181`, refresco
   de velas a los 10 s y de detalle a los 60 s), sin
   pantalla vacía ni SIN DATO si hay dato guardado.
   La caché de precios/noticias/miedo en Room ya
   existía y sigue pintando primero.
2. **Paralelo** — Las fuentes de velas de un activo
   se lanzan a la vez con límite de 4,5 s por fuente
   y manda la primera respuesta válida, cancelando
   las demás (`primeraValida181`), en vez de esperar
   una tras otra. Precios, miedo/codicia y noticias
   ya iban en paralelo; el límite por fuente bajó a
   4 s de conexión y 6 s de lectura y el reintento
   de noticias a 600 ms.
3. **Precarga** — Al abrir, en fondo y con prioridad
   baja, se precargan las velas 4H y 24H de los
   activos seguidos y visibles (8) y se precalcula
   el impacto de las noticias ya descargadas, para
   que el detalle abra con dato sin esperar red.
4. **Rust** — Los indicadores y algoritmos ya
   calculan en Rust con respaldo Kotlin (SMA, MACD,
   ATR, Bandas de Bollinger, VWAP, RSI, EMA y
   algoritmos desde las fases 115 y 177); con las
   velas precargadas el cálculo no espera red.
5. **Menos peticiones** — Una sola descarga
   compartida por clave (`compartido181`): gráfica,
   indicadores, ANACRONÍA y detalle reutilizan las
   mismas velas y el mismo precio en vez de pedir
   el mismo dato varias veces; la caché vigente
   evita repetir la petición.
6. **Prioridad visible** — La pantalla abierta va
   primero: al abrir un detalle se cancela la
   precarga de fondo, el fondo va de 2 en 2 y las
   peticiones de una pantalla cerrada se cancelan
   con su corrutina.

## Cierre de la fase

Rama propia tras la fase 180, pruebas Fase181 de
caché, descarga compartida, primera válida y
prioridad, compilación y pruebas en CI, firma en
Termux sin leer ni mostrar la contraseña,
publicación automática Latest con el commit junto,
APK entregada y nada instalado por Muse. Pendiente
la comprobación de Dujani en su RedMagic. Nunca
`emulator-5554`.
