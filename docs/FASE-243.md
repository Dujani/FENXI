# Fase 243 — Scroll de Auto Trading

Versión 1.14.7-fase243, versionCode 244, rama
fase243-scroll-autotrading desde la cabeza
publicada de la fase 242
(2fce1d24060b571dd344d4081d51d96ea02e8621).

Auditoría ADB/Shizuku en el RedMagic con
v1.14.6: scroll ya cargado con 79,10 % de
frames con tirón, p90 de 3.150 ms e hilo
principal al 100 %. Causa: Column no perezosa
que componía, medía y dibujaba todo el panel y
cada tick recomponía el árbol completo.

Corrección: Auto Trading pasa a LazyColumn por
apartados (CuerpoPerezoso243, solo bloques del
apartado abierto), senalIA39 y el ticket con
remember por activo/serie/campos/precio, plan
guardado recordado, paneles pesados fuera de
pantalla no se componen y relieve reducido en
la lista perezosa (sombra menor, sin textura ni
marco extra) para no retener superficies GPU.
Sin quitar información ni cambiar el diseño.

Su comprobación en el RedMagic manda.
