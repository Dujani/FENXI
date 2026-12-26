# Fase 186 — Letras horizontales en toda la aplicación y Noticias ordenadas por impacto vivo

Autorizada por Dujani el 2026-12-26 tras la fase 185, con las
capturas 1000518607_164_qm9x.jpg y 1000518606_165_956h.jpg
(Detalle de Activo con MÁQUINA DEL TIEMPO, ENTRADA / OBJETIVO,
SEC EDGAR 8-K y RESULTADOS XBRL letra a letra en vertical) y
1000518605_166_j30j.jpg (Noticias con la tarjeta 8-K de impacto
0.5 arriba y la tarjeta XBRL de impacto 2.2 abajo). Autorizó
pese al aviso de seguridad procesar el clon, commit y push de
la rama, compilar, firmar, publicar y entregar, sin instalar.

## Qué se implementó, todo detallado sin resumir

1. Letras verticales corregidas en toda la aplicación donde
   salían letra a letra una debajo de otra: la causa era que
   en el detalle desplegable de cada familia de algoritmos
   (`analisis/Familias157.kt`) el nombre del algoritmo y su
   valor o motivo PRÓXIMAMENTE iban en la misma fila, y el
   motivo largo reclamaba casi todo el ancho aplastando el
   nombre a una letra por línea. Ahora el nombre va en
   horizontal ancho completo en su línea y el valor o motivo
   va en horizontal ancho completo debajo, sin quitar ninguna
   información. Así MÁQUINA DEL TIEMPO, ENTRADA / OBJETIVO,
   SEC EDGAR 8-K y RESULTADOS XBRL se leen en horizontal.
2. La misma corrección en las evidencias de fuentes externas
   (`analisis/Algoritmos31.kt`), donde la fuente y su resultado
   compartían fila con un valor largo sin peso. Auditadas las
   demás filas de etiqueta más texto largo de la aplicación:
   las de Alertas, catálogo de APIs y administradores de IA ya
   van en columna con peso y no se aplastan, así que no se
   tocaron diseños que ya estaban bien.
3. Noticias ordenadas por nivel de impacto vivo de mayor a
   menor en una sola lista mezclada: antes la pantalla pintaba
   por bandas de impacto y dentro de cada banda primero los
   titulares, después el bloque SEC (primero todos los 8-K y
   después todos los XBRL) y después el Congreso, por eso el
   8-K de impacto 0.5 salía encima del XBRL de impacto 2.2.
   Ahora titulares, formularios 8-K, resultados XBRL y
   Congreso se mezclan en una única lista ordenada de mayor a
   menor impacto vivo y, a igual impacto, lo más reciente
   primero: 2.2 va arriba y 0.5 va abajo, sin bandas ni
   bloques por tipo. La noticia principal destacada entra
   también en la mezcla conservando su estilo destacado donde
   caiga según su impacto, y se mantienen la placa ANÁLISIS IA
   y el botón VER MÁS NOTICIAS POR IMPACTO sin quitar
   información.
4. Publicación automática en el repositorio como más reciente
   con el commit junto, resumen solamente en el mensaje del
   commit y en las notas de actualización, sin esperar otra
   orden y sin instalar nada en el teléfono.

Versión 1.9.0-fase186, código interno 187. Rama propia desde la
cabeza publicada de la fase 185. Pendiente la comprobación de
Dujani en su RedMagic: letras horizontales en Detalle de
Activo y en toda la aplicación, y Noticias de mayor a menor
impacto con 2.2 encima de 0.5. No perfecto ni 1:1 hasta su
captura.
