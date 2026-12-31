# Fase 232 — Algoritmos e IA entrelazados sin excepción

Sobre la cabeza publicada de la fase 231 (v1.13.5),
sin cambiar diseño ni información salvo esta
corrección. Versión 1.13.6-fase232, versionCode 233.

Orden de Dujani: que todos los algoritmos sin
excepción y todas las IA sin excepción se unan y
se entrelacen usándose entre sí, que todos los
apartados utilicen los algoritmos y las IA, y que
el modo Automático detecte todas las IA y todos
los algoritmos y se usen de verdad.

Estado auditado antes de la fase: Automático ya
llamaba cada fuente configurada (FreeLLMAPI,
modelos elegidos, local, MLC, Online y Nube) con
un voto por fuente desde la fase 216, y los 68
algoritmos votaban por familias desde la 157;
pero el inventario visible agrupaba «ALGORITMOS Y
FAMILIAS (68)» en una sola línea y, sin análisis,
toda la IA se escondía tras un «IA DISPONIBLE»
genérico. Configurado no constaba usado ni no
usado uno por uno.

Correcciones:

- Nuevo `Entrelazado232.kt`: inventario real uno
  por uno. Cada algoritmo del catálogo auditado
  (50 + 18 extras = 68 únicos) sale con su familia,
  su puntuación calculada ahora o su motivo exacto
  sin dato en español; los extras con el dato que
  los alimenta (noticias, SEC, Congreso, IA) o su
  motivo. Ninguno se inventa usado sin cálculo.
- Cada fuente de IA sale una por una con usada y
  voto o no usada y motivo exacto; sin análisis,
  cada fuente conocida (indicadores, FreeLLMAPI,
  modelos elegidos, local, MLC, Online, Nube) sale
  con su motivo, sin genérico que las esconda.
- Cada apartado sale declarado: Inicio, Señales,
  Mercado, Ballenas, Noticias, Alertas, Auto
  Trading, Simulador y Evaluación usan algoritmos
  e IA del análisis compartido; Manual y Ajustes
  declaran que no analizan mercado.
- Sin doble voto: nombre repetido en algoritmos o
  IA cuenta una sola vez y el duplicado se declara
  excluido; equivalentes de gráfica siguen votando
  una sola vez en su familia.
- Cableado en `InventarioAutomatico216`: calcula
  los algoritmos del activo con su serie y velas
  reales y alimenta el inventario expandido que ya
  muestran Detalle y Auto Trading; Automático sigue
  llamando todas las IA disponibles y sus votos
  entran en la misma puntuación que leen
  algoritmos, ANACRONÍA y Auto Trading.

Pruebas: `Fase232Test` catálogo completo 68 sin
excepción, calculado usado con puntuación, sin
dato motivo exacto, cada IA con motivo sin
análisis, duplicada sin doble voto y todos los
apartados declarados.
