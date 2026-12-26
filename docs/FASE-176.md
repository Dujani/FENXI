# FĒNXĪ fase 176 — Compra de derivados y novedades limpias

Versión 1.8.0 Alfa, versionCode 177, rama
`fase176-compra-derivados-novedades` desde la fase 175.

## 1. Compra de derivados

La mini ventana de la gráfica se titula COMPRA DE
DERIVADOS cuando la presión probable es compradora y
VENTA DE DERIVADOS cuando es vendedora. Debajo ya no
aparecen los nombres de las fuentes consultadas: queda
solo la puntuación probable y hace cuántos segundos se
consultó, por ejemplo «Puntuación 1.03 probable · hace
0 s». COMPRA MINORISTA y las demás mini ventanas quedan
igual. El detalle técnico completo conserva su
información al tocar, sin quitarla.

## 2. Novedades limpias en español

Las notas de actualización se muestran en texto español
limpio en el diálogo y en la pantalla de actualización.
Ya no aparecen etiquetas CODE, BR, P ni H2, ni marcas
Markdown, ni el nombre interno de la rama, ni la frase
antigua que decía que el trabajo era solo local y no
estaba publicado. La causa era el orden de limpieza:
se quitaban primero las etiquetas reales del Atom de
GitHub y después se desescapaba el HTML, así que las
etiquetas escapadas aparecían escritas. Ahora se
desescapa primero, se convierten saltos y párrafos y
después se quitan HTML y Markdown, conservando los
cambios reales detallados.

## 3. Cierre de la fase

Rama propia tras la fase 175, pruebas Fase176,
compilación y pruebas en CI, firma en Termux sin leer
ni mostrar la contraseña, publicación automática
Latest con el commit junto, APK entregada y nada
instalado por Muse. Pendiente la comprobación de
Dujani en su RedMagic. Nunca `emulator-5554`.
