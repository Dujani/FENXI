# FĒNXĪ fase 236 — IA en Noticias, idioma, iconos oficiales y fluidez

Versión 1.14.0-fase236, versionCode 237, rama
`fase236-noticias-ia-fluidez` desde la cabeza
publicada de la fase 235
`fac24466a8e651c448210d29ff9bce254fb4ed84`.

## Causas reales encontradas y corregidas

1. **IA NO USADA EN NOTICIAS**: la inferencia
   reutilizaba `extraerTexto58`, vista previa de
   «probar modelo» recortada a 80 caracteres en
   mayúsculas. Ninguna línea de clasificación
   llegaba al parser, ni en el intento ni en el
   reintento. Corregido con
   `extraerTextoCompleto236`: texto completo,
   `content` como texto o lista de partes, fuera
   bloques `<think>`, rescate de la cola de
   `reasoning_content`, `max_tokens` 1536 y
   temperatura 0. Además Noticias ahora prueba
   en cadena toda la IA disponible hasta que una
   clasifique: principal, demás elegidos y de
   otros repositorios, modelo local descargado
   y, según el modo de Ajustes, Online con clave
   y Nube con servidor. Parser ampliado: viñetas,
   tabla markdown, JSON simple, segmentos dentro
   del párrafo de razonamiento, vocabulario
   `moderate/positively/negatively` y lista sin
   numerar si el conteo cuadra. Clasificación
   pintada en cada tarjeta y también tras
   actualizar, no solo al cargar caché.
2. **Noticias en inglés**: el titular del
   expediente quedaba congelado al agrupar, antes
   de traducir, y una noticia `SIN_TRADUCIR`
   nunca se reintentaba sola. Ahora titular y
   resumen extenso usan el ítem actual traducido
   al idioma de Ajustes, se prefieren resúmenes
   traducidos, lo no traducido se declara y
   `SIN_TRADUCIR` se reintenta una vez por sesión
   con recientes primero de verdad.
3. **Bitcoin con una G**: verificado en vivo el
   2026-12-31 que Parqet devuelve para BTC el
   logo de Grayscale (G sobre fondo oscuro,
   610 bytes) y la caché `iconos227` lo guardaba.
   Ahora cripto pide CoinCap primero (icono
   oficial), alias nombre→símbolo
   (BITCOIN→BTC…), caché nueva `iconos236` y
   reintento de fallo a los 5 minutos.
4. **Traba al cargar**: cada tick WebSocket
   actualizaba todo el UiState y recomponía la
   pantalla entera varias veces por segundo.
   Ticks agrupados cada 300 ms en un solo lote.

## Lista de fluidez uno por uno

1. Hilo principal libre, segundo plano con
   cancelación: ya estaba (IO/Default,
   `calculoSegundoPlano92`, trabajos por
   pantalla); implementado además el agrupado
   de ticks.
2. Carga por partes visible primero en lotes:
   ya estaba (caché primero, expedientes en
   segundo plano, traducción por tandas de 8).
3. Listas virtuales con claves estables:
   motivo — las pantallas usan Column con
   scroll y diseño aprobado; pasar a LazyColumn
   cambiaría alturas y captura completa de
   compartir. Se limita el coste con ticks
   agrupados y cálculos en segundo plano.
4. Ticks agrupados 250-500 ms solo número
   cambiado: implementado (300 ms, un lote).
5. Caché memoria y disco con caducidad y
   refresco en fondo: ya estaba (Room, iconos,
   traducción por huella, actualización
   periódica).
6. Iconos oficiales cacheados a tamaño exacto:
   ya estaba en memoria/disco; implementada
   caché nueva sin la G y reintento de fallo.
7. Gráficas con puntos al ancho de pantalla en
   Canvas sin objetos por frame: ya estaba en
   gráficas principales (Canvas, serie
   recortada); motivo parcial en mini gráficas
   de tarjeta, que ya limitan la serie.
8. Efectos relieve, Haze y AGSL con pausa fuera
   de pantalla y modo fluidez: implementada la
   medición y el modo fluidez declarado en
   Autodiagnóstico; motivo: pausar Haze/AGSL
   por visibilidad exige tocar cada efecto sin
   cambiar el diseño aprobado, queda medido.
9. Memoria con límites sin fugas ni duplicados:
   ya estaba (serie 96, caché iconos 20 MB,
   historial cierres 10, mapa clasificación por
   enlace).
10. Red con petición compartida, reintentos con
    espera y timeout: ya estaba (timeouts,
    rotación 223, reconexión WebSocket).
11. IA y algoritmos con cola de prioridad
    visible, resultados parciales y cancelar lo
    no visible: implementada la cadena IA de
    Noticias con estado visible de qué IA se usó
    y cuántas llamadas; ya estaba el inventario
    de IA usada con motivo.
12. Base de datos con índices, paginación y
    escrituras agrupadas: ya estaba en parte
    (Room, guardado WS con freno 30 s);
    motivo: paginar cambiaría apartados que
    muestran todo el mercado.
13. Arranque con último dato guardado y motores
    después: ya estaba (caché primero, motores
    en segundo plano).
14. Medición de frames trabados en diagnóstico:
    implementado (`Fluidez236`, Choreographer,
    visible en Autodiagnóstico).
15. Cierre seguro con error por apartado, motivo
    y reintento sin cerrar: ya estaba el registro
    de último cierre con memoria y patrón, y
    `runCatching` por carga; motivo: Compose no
    tiene límite de error por apartado sin
    reescribir el enrutado aprobado.

5. **Miedo/codicia en vivo cada minuto**:
   Binance bajo de 15 a 14 en dos minutos y
   FENXI mostraba 19 diario de alternative.me
   (verificado en vivo 2026-12-31: hoy 19, ayer
   10; el bapi de Binance fear-greed devuelve
   404, no hay API oficial sin clave). Ahora
   refresco visible cada 60 s y al abrir con
   fuente oficial fresca sin cache vieja y
   ajuste intradia calibrado: amplitud del
   mercado 40 %, momentum BTC 40 % y
   volatilidad 20 %, limitado a +-15; aguja,
   numero, etiqueta, ayer y hora real salen del
   mismo dato y la base oficial con su ajuste
   se declara en pantalla.

## Pruebas

`Fase236Test`: respuesta de la captura con
razonamiento, lista sin numerar, sin recorte de
80 en inferencia, cadena IA, icono Bitcoin,
resumen extenso traducido sin inglés de la
fuente y parser con carga pesada de 12
noticias. Nada instalado en el RedMagic; su
comprobación manda.
