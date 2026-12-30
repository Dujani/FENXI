# FĒNXĪ fase 224 — apartados recomendados en Rust

Autorización de Dujani, 2026-12-30 14:03 CST: «Sí, implementa en la
siguiente fase de FĒNXĪ todos los apartados recomendados para Rust
que listaste, sin cambiar diseño ni información, con respaldo
Kotlin, CI verde, firma en Termux y publicación automática, sin
instalar nada en mi RedMagic».

Agregado autorizado, 2026-12-30 14:09 CST: «Sí, mete en la fase
224 antes de publicar que las noticias viejas de NVDA y demás
bajen de verdad por fecha, hora e impacto vivo, sin tarjetas
históricas fijas ni repetidas en Noticias».

## Qué se mueve a Rust (cálculo puro en lote)

Núcleo: `rust/fenxi-core/src/fase224.rs`, una entrada JNI en lote
con arreglos (`Motor224.lote/texto`) y respaldo Kotlin de la misma
matemática en `nucleo/Motor224.kt`. Si la librería no carga o Rust
devuelve inválido, se usa Kotlin sin fingir que Rust se usó.
Android sigue descargando datos y dibujando; diseño e información
no cambian.

1. Mapa de calor, libro de órdenes, oferta y demanda: agrupación
   por niveles, profundidad acumulada, paredes, desequilibrio,
   intensidad/liquidez.
2. Ichimoku, Fibonacci, pivotes clásicos y Camarilla, soportes y
   resistencias por extremos repetidos, canal de regresión y
   tendencia.
3. Patrones de velas, ICT, estructura y liquidez: BOS, CHOCH,
   barridos, FVG, order blocks, máximos/mínimos iguales,
   premium/discount, posición/fuerza.
4. Escáner de configuraciones en lote: tendencia, momento,
   volatilidad, volumen, distancia a soporte/resistencia,
   calidad, entrada, objetivo y stop.
5. Backtest, simulador, Monte Carlo y validación por ventanas:
   capital, trayectorias, drawdown, profit factor, esperanza,
   rachas, percentiles y walk-forward.
6. Núcleo de decisión de Auto Trading y modo papel: condiciones,
   enfriamiento, límites de riesgo, máximo de operaciones,
   pérdida diaria, apalancamiento y estado. Sin ejecutor real.
7. Tamaño de posición, ticket, riesgo, apalancamiento,
   liquidación estimada, ganancia/pérdida, objetivos parciales,
   stop móvil y plan de salida.
8. ANACRONÍA: trayectorias, probabilidades por horizonte,
   sensibilidad a precio/volatilidad/noticias e invalidación.
9. Intermercado: matriz completa, beta, contagio/ruptura vía
   correlación y adelanto/retraso.
10. Anomalías, flujos, liquidez y derivados con datos reales
    existentes: rendimiento, volumen, rango, volatilidad,
    interés abierto, funding, long/short y presión.
11. Ballenas: agrupación, entradas/salidas, concentración,
    repetidos, comparación e inusual.
12. Noticias: duplicados/similitud, relevancia y orden por
    impacto (entidades/tema siguen en su apartado).
13. SEC, Congreso y EDGAR: procesar documentos descargados,
    montos, fechas, tipo de operación, cambios y puntuación.
14. Aprendizaje: regresión logística local, aciertos por
    tramo/familia, cambio de comportamiento y muestra suficiente
    declarada, sin sustituir modelos IA descargados.
15. Consenso por familias en lote: un voto por grupo, sin doble
    voto, confianza, desacuerdo, dirección y NO ENTRAR si están
    divididas.
16. Buscador universal: puntuación de coincidencia sin acentos y
    orden por coincidencia.
17. Preparación de gráfica: reducción LTTB que conserva extremos,
    mínimos/máximos visibles y escala; dibujo Compose en Android.
18. Normalización y validación de velas/datos: duplicados, orden
    por hora real, precios imposibles y huecos, sin inventar.
19. Caché y compresión binaria de series con integridad; Room en
    Android.
20. Alertas y vigilancia en lote: reglas, enfriamiento,
    prioridades y agrupación; notificaciones en Kotlin.
21. Portafolio: rendimiento, drawdown, Sharpe, Sortino, VaR,
    exposición y concentración.
22. Miedo/codicia propio: componentes restantes normalizados;
    alternative.me tal cual, separado.

Ya estaba en Rust y se audita su conexión: media, desviación,
correlación, EMA, RSI, puntuación Z, contiene palabra, sin
acentos, SMA, MACD, ATR, Bollinger, VWAP, estocástico, OBV, MFI,
CCI, Williams %R, promedio ponderado, esperanza R, voto KNN,
calibración ECE, impacto vivo, puntuación logarítmica de
ballenas, ordenar índices, comprimir velas por factor y hash de
caché.

No se mueve: pantalla, diseño, navegación, botones, permisos,
Room, Keystore, notificaciones, cámara, QR, Firebase,
descarga/instalación de actualización, modelos MLC/TVM ni
FreeLLMAPI interno.

## Agregado noticias viejas NVDA

- Una sola lista mezclada con todas las noticias cargadas antes
  de cortar por tandas; VER MÁS después del orden global.
- Orden por impacto vivo continuo que sigue bajando con la
  antigüedad sin clavarse en 0.5, con fecha y hora reales de
  publicación como criterio siguiente.
- Sin tarjetas históricas fijas ni repetidas en Noticias;
  deduplicación por documento/titular/activo/fecha.
- Trimestres XBRL viejos fuera de tarjetas fijas de Noticias,
  conservados en historial/detalle del activo; en Noticias solo
  resultado oficial reciente cuando de verdad es noticia.
- Fecha/hora reales de presentación SEC si la fuente las da; si
  no hay hora exacta se declara sin inventarla y el fin de
  trimestre no se usa como publicación.
- Reorden al abrir/refrescar/llegar noticia nueva, sin mover la
  pantalla mientras se lee.

## Pruebas

- Rust: `cargo test` en CI (pruebas de fase224.rs).
- Kotlin: `Fase224Test` (respaldo en JVM, conexión en apartados,
  impacto continuo NVDA, compresión ida y vuelta, consenso
  dividido NO ENTRAR, versión).
- CI build + backend verdes obligatorios; visual/desplazamiento
  se reportan con su estado real.
- Fidelidad visual clase E; la comprobación en el RedMagic de
  Dujani manda. Nada instalado por Muse. Oracle intacto.

## Agregado ANACRONÍA concordante con el simulador

Autorización 2026-12-30 14:35 CST: quitar la fila repetida de
temporalidad de abajo y corregir ANACRONÍA de Noticias y Mercado
con la misma información del simulador de Auto Trading,
complementando apartados con el mismo diseño sin modificar el
simulador. Una sola fila persistente 15S–1MES; ANACRONÍA debajo
de las gráficas usa la misma fuente del simulador (activo,
temporalidad, entrada, stop, objetivo, dirección, confianza,
consenso, grupos, confirmación, papel, R/B, a favor/en contra e
invalidación), complementada con los apartados faltantes con el
mismo diseño de botones/placas y sin quitar los existentes.
