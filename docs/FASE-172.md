# FĒNXĪ fase 172 — Impacto vivo real y bloques ocultos

Versión 1.7.6 Alfa, versionCode 173, rama
`fase172-impacto-vivo` desde la fase 171. Autorizada por
Dujani el 2026-12-26 11:04 CST con capturas de trimestres
NVDA viejos en 9.0/10 tras más de 12 horas.

## 1. Impacto vivo baja por antigüedad
Causa medida: tarjetas XBRL con impacto fijo 9.0 y panel
SEC separado tras la lista; el recálculo 15/60 s de
Noticias no tocaba esas tarjetas. Ahora impactoVivo172
resta por antigüedad real de la fecha (tras 12 h ya no
9.0, tras meses cae a impacto bajo) y reacción/volumen
actuales solo confirman si es reciente, sin resucitar
lo viejo. Aplica a XBRL, 8-K y Congreso.

## 2. Una sola lista mezclada por impacto
Noticias mezcla por bandas de impacto vivo estricto
(10-7, 7-5, 5-3, 3-0) noticias y tarjetas oficiales
SEC/Congreso ordenadas de mayor a menor en su banda,
sin bloques SEC/Congreso separando la lista.

## 3. Bloques ocultos sin perder datos
Oculto el bloque Resultados oficiales SEC XBRL con su
título y explicación y oculto el bloque últimos doce
meses suma de cuatro trimestres en Noticias; ese dato
queda en el detalle de la tarjeta del último trimestre
y en la ficha, sin perder información.

## 4. Cierre de la fase
Rama propia tras la fase 171, compilación y pruebas,
firma en Termux sin leer ni mostrar la contraseña,
publicación automática Latest con el commit junto, APK
entregada, nada instalado y comprobación de Dujani en
su RedMagic bajando por Noticias.
