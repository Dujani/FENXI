# Fase 231 — IA que razona en inglés ya no queda NO USADA

Sobre la cabeza publicada de la fase 230 (v1.13.4),
sin cambiar diseño ni información salvo esta
corrección. Versión 1.13.5-fase231, versionCode 232.

Problema de la captura: en Noticias la IA respondía
razonamiento en inglés («WE NEED ANSWER
CLASSIFICATION...») en vez de las líneas
N|ACTIVO|SECTOR|SENTIMIENTO|IMPACTO pedidas, el
parser solo aceptaba el formato exacto, el mapa
quedaba vacío y la app decía «IA NO USADA EN
NOTICIAS» volcando el razonamiento en inglés.

Correcciones:

- Noticias (`NoticiasClasificacionIa.kt`): el parser
  rescata líneas numeradas con separadores variados
  (|, -, :, ;, comas) y extrae sentimiento e impacto
  en inglés o español (positive/negative/neutral →
  POSITIVO/NEGATIVO/NEUTRO; high/medium/low →
  ALTO/MEDIO/BAJO; bullish/bearish incluidos) y
  activo/sector solo si la respuesta los nombra; no
  se inventa ninguno. El formato exacto sigue igual.
- Reintento único en `clasificarNoticiasIa217`: si el
  primer parseo queda vacío y la respuesta no es un
  error, se reintenta una vez con prompt reforzado
  «responde SOLO líneas formato, sin razonamiento».
- Si de verdad no hay clasificación aprovechable, el
  estado dice el motivo exacto en español (sin texto,
  error de la IA, o razonamiento sin clasificación
  tras reintento) y sigue la clasificación local por
  algoritmos declarada. El razonamiento en inglés
  nunca se muestra como resultado ni como motivo.
- Cada apartado IA (análisis principal, modelos extra
  de Automático, modelo local, MLC, Online y Nube):
  `votoDeTexto216` rescata también VOTE: y
  DIRECTION/SENTIMENT/BIAS en inglés; el resumen y el
  texto mostrado no enseñan razonamiento en inglés,
  queda una nota en español con el voto aprovechado
  o el motivo. Auditoría: los únicos parsers de
  respuesta IA son clasificación de Noticias, voto
  216 y fusión remota Online/Nube; los tres quedan
  cubiertos. Sin modelo, clave, servidor o
  confirmación, cada fuente sigue declarando su
  motivo exacto como antes (no se inventa uso).

Pruebas: `Fase231Test` con la respuesta exacta de la
captura, formato exacto, motivo en español sin volcar
inglés, voto en inglés y cableado del reintento.
