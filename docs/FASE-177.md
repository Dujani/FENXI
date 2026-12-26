# FĒNXĪ fase 177 — Indicadores en su contorno, ANACRONÍA en medio y Rust

Versión 1.8.1 Alfa, versionCode 178, rama
`fase177-indicadores-anacronia-rust` desde la fase 176.

## 1. Indicadores dentro de su propio contorno

Todo, todo, todo lo que es RSI · ÍNDICE DE FUERZA
RELATIVA, MACD · CONVERGENCIA Y DIVERGENCIA DE MEDIAS
MÓVILES, ATR · RANGO VERDADERO MEDIO, EMA 21 · MEDIA
MÓVIL EXPONENCIAL, SMA · MEDIA MÓVIL SIMPLE, BB ·
BANDAS DE BOLLINGER y VWAP · PRECIO MEDIO PONDERADO
POR VOLUMEN, nombre completo y valor real, queda
rodeado por su propio contorno de indicadores, ajustado
al tamaño de la letra y de la fuente elegida, sin
contorno ancho ni alto de más, sin cortar palabras y
conservando cada valor real, cada barra y cada color.

## 2. ANACRONÍA justamente en medio

La palabra ANACRONÍA va en medio, no a la izquierda ni
a la derecha, justamente en medio de su apartado. La
temporalidad y el activo quedan aparte a la derecha sin
mover ANACRONÍA de en medio.

## 3. Contornos de ANACRONÍA a la mitad de altura

La altura o grosor de los contornos de arriesgas ganas,
arriesgas pierdes, historial tocó, historial no tocó,
análisis ganadora, análisis perdedora, operación
recomendada, cerrar operación, confirmación de entrada
y NO ENTRAR se reduce un cincuenta por ciento (base 56
a 28 y relleno vertical 11 a 5.5), ajustados a la letra
sin cortar texto ni montos; solo crece si el texto
envuelve a otra línea.

## 4. Historial en una sola línea

El historial tocó y el historial no tocó se ven en una
sola línea todo el texto, con las sesiones en la misma
línea; la letra se achica antes que partirse en dos
líneas, sin quitar información.

## 5. Textos de detalle y evidencia ocultos

Donde decía toca para el detalle de fuentes externas se
oculta ese texto y el contorno se ajusta chico; donde
decía evidencia Fondos/ETF y derivados se oculta todo
ese texto completo con peticiones, milisegundos,
fuentes, financiación, interés abierto, umbrales,
consultas y antigüedad. El detalle completo sigue
guardado y disponible al tocar, sin quitar datos.

## 6. Familias no repetidas

Verificado que Tendencia y Precio, Momento y
Osciladores, Volatilidad y Riesgo y las demás familias
no están repetidas en ningún apartado: se definen una
sola vez en Familias157, se pintan una sola vez por
panel de algoritmos y al pintar se quita cualquier
repetido por nombre de familia sin perder la familia
verdadera, sin doble voto y sin perder algoritmos.

## 7. Estado dentro del contorno de consenso

El estado presión compradora o vendedora probable con
sus peticiones en paralelo y su tiempo total va arriba
de consenso y algoritmos unificados, dentro del mismo
contorno, no fuera ni en contorno separado, conservando
su barra, su porcentaje y su detalle completo al tocar.

## 8. Datos que tardaban y detalle sin datos

Causa medida en el código: en COIN y otros activos no
seguidos, los indicadores usaban solo la serie guardada
de cierres, que puede venir vacía aunque la gráfica ya
descargó velas reales de la temporalidad; por eso RSI,
MACD, ATR, EMA, SMA y BB salían SIN DATO y solo VWAP
mostraba valor porque descarga su fuente automática.
Ahora, si la serie no alcanza para SMA 50, se descargan
de inmediato las velas reales de la temporalidad
elegida, la misma de la gráfica, y los siete
indicadores calculan de esos cierres y velas reales.
Sin respuesta de la fuente se declara SIN DATO sin
inventar datos. ANACRONÍA sin dato suficiente declara
el motivo exacto al tocar: sin cotización real, plan
roto, velas insuficientes o sesiones reales que faltan
traer, con el conteo real.

## 9. Apartados que se pueden mover a Rust y los que no

Sí se pueden mover a Rust, por ser cálculos puros
seguros sin pantalla ni Android: algoritmos de mercado
y noticias, correlación, EMA, RSI, puntuación Z de
vigilancia, filtrado y normalización de noticias (ya
estaban en Rust desde la fase 115) y ahora también SMA,
MACD, ATR, Bandas de Bollinger y VWAP, movidos en esta
fase con la misma matemática, pruebas en Rust y
respaldo Kotlin si la librería nativa no carga.

No se mueven a Rust en esta fase, porque dependen de
Android o de la pantalla y moverlos pondría en riesgo
funciones que ya trabajan: la interfaz Compose y el
diseño industrial, la red y las fuentes externas, la
base de datos Room, las claves cifradas con Android
Keystore, las notificaciones y el segundo plano, el
lector QR y la cámara, los modelos locales MLC/TVM con
su librería propia, Firebase y la actualización de la
aplicación. Esos apartados siguen en Kotlin con sus
funciones intactas.

## 10. Cierre de la fase

Rama propia tras la fase 176, pruebas Fase177 y de
Rust, compilación y pruebas en CI, firma en Termux sin
leer ni mostrar la contraseña, publicación automática
Latest con el commit junto, APK entregada y nada
instalado por Muse. Pendiente la comprobación de Dujani
en su RedMagic. Nunca `emulator-5554`.
