# FĒNXĪ fase 174 — Análisis IA propio, resumen extenso arriba y botón publicó

Versión 1.7.8 Alfa, versionCode 175, rama
`fase174-analisis-ia-resumen-extenso` desde la fase
173. Solo local: sin push, sin publicar, sin firmar y
nada instalado.

## 1. Todo Análisis IA al mismo tamaño de fuente
Sesgo, confianza, fuerza, resumen noticia del activo
y resumen SEC/8-K a 12 sp, el mismo tamaño que el
resumen noticia del activo, en Detalle de Activo,
Señales, alerta, noticia, selector y secundarias.
Fuera los textos de Análisis IA a 13/14/15/16 sp que
se veían más grandes que el resto.

## 2. Análisis IA contorno propio aparte
`AnalisisIa10_95` ya solo contiene sesgo/confianza/
fuerza, resumen noticia y resumen SEC/8-K. El botón
de Análisis IA ya no agarra dentro de su contorno el
estado neutro de OKX/Hyperliquid ni el consenso de
algoritmos: la evidencia de derivados y el consenso
van en `PanelEvidenciaConsenso174`, en su propio
contorno aparte, en todas las pantallas que muestran
Análisis IA, sin quitar información.

## 3. RESUMEN IA EXTENSO arriba de Análisis IA
En Detalle de Activo y Señales, arriba de Análisis
IA, `ResumenIaExtenso174` con el mismo formato de la
imagen: título RESUMEN IA EXTENSO a la izquierda,
estado de verificación a la derecha (ejemplo NO
VERIFICADA en verde), párrafos del expediente real
del activo (qué pasó, detalle de las fuentes, mercado
afectado, quién lo publicó, verificación y tono) y
sin inventar noticia si no hay expediente real del
activo, declarándolo. En la ficha de noticia el
resumen extenso ya estaba arriba y no se mueve.

## 4. Botón publicó con quién lo publicó
Dentro del resumen extenso, donde corresponde, botón
PUBLICÓ con la fuente real del expediente (ejemplo
PUBLICÓ: EL PAÍS ECONOMÍA cuando esa es la fuente),
desde `NoticiasUniversalesCore.quienPublico`, sin
mover el resumen extenso a otro sitio.

## 5. Cierre de la fase
Rama propia tras la fase 173, pruebas Fase174,
commit local. Sin Java local no se compiló aquí:
queda compilar y probar en CI y la comprobación de
Dujani en su RedMagic. Nada instalado, nunca
`emulator-5554`.
