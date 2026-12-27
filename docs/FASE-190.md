# Fase 190: ocultar bloque de detalle en Noticias v1.9.4

Autorizada «Sí, fase 190 tras 189», captura
`1000518676_169_w3b1.jpg` (NVDA Congreso). Rama propia
desde la fase 189 publicada v1.9.3 Alfa Latest.

## Instrucción completa

En NVDA y en todas las noticias ocultar de la pantalla el
bloque ACTIVO nombre de empresa, TITULAR SP e importe
declarado, OPERACION/DECLARADO con días de atraso,
contexto y nunca señal al instante e informe presentado,
REACCION MEDIDA con volumen y movimiento fuerte, y los
textos equivalentes. Conservar titular, gráfica, PUBLICÓ,
DECLARA, correlación, tono, ENTRADA/OBJETIVO/STOP, botón
del informe oficial e impacto ordenado de mayor a menor.
Diseño industrial, sin inventar funciones.

## Implementación

- Congreso (`PanelCongreso155` en
  `noticias/SecCongreso155.kt`): detalle vacío; fuera
  ACTIVO, TITULAR e importe, OPCIONES/strike/vencimiento,
  OPERACION/DECLARADO/atraso/informe y REACCION MEDIDA.
  El consenso ya no menciona la reacción de arriba ni el
  atraso.
- SEC 8-K equivalente: detalle vacío; fuera apartado con
  explicación, TITULAR YAHOO/SIN TITULAR YAHOO y reacción.
  Quedan titular, gráfica, PUBLICÓ SEC EDGAR, DECLARA,
  correlación, tono, ENTRADA/OBJETIVO/STOP y botones
  ABRIR DOCUMENTO OFICIAL SEC / ABRIR TITULAR YAHOO.
- XBRL equivalente: fuera solo REACCION MEDIDA de la
  tarjeta; se conservan ingresos, márgenes, beneficio por
  acción y últimos doce meses, que son el resultado mismo.
- Noticias ordinarias ya no llevaban ese bloque; impacto
  vivo mayor a menor de la fase 186 intacto.
- `reaccionTexto155` sigue solo en su definición y en el
  resumen breve SEC de Análisis IA, fuera de Noticias.
- Versión 1.9.4-fase190, versionCode 191. Pruebas
  `Fase190Test` y heredadas actualizadas.
