# FĒNXĪ fase 216 — Auto Trading simple, IA usadas de verdad, temporalidad persistente y oferta/demanda corregida

Autorizada por Dujani el 2026-12-29 02:46–02:53 CST, pese al aviso de seguridad del clon, con los 13 puntos de la lista, el agregado de algoritmos/temporalidad y el agregado de oferta y demanda. Base: fase 215 publicada v1.11.9 Alfa, commit 79a15189fdc7d5b3aa5b36c9bd6a5c444ac76b8c. Versión v1.12.0 Alfa, 1.12.0-fase216, versionCode 217.

## Auditoría IA (fase 215) y corrección punto por punto

1. **FreeLLMAPI interno puerto 3002**: no se usaba para analizar el mercado; `MarketAlertsAIProvider.inferir()` no tenía ningún llamador, solo Ajustes/probar. Ahora `ejecutarIA` lo llama en cada análisis si hay modelo principal elegido; si no hay, el panel dice NO USADA con el motivo exacto.
2. **IA local MLC/llama.cpp/ONNX/ExecuTorch**: solo PROBAR/descarga. Ahora el modelo MLC descargado y listo infiere en el análisis con el prompt del activo, y el modelo local elegido como principal entra por `inferir()`.
3. **Modo Local**: era cálculo propio de indicadores. Sigue existiendo y se declara como CÁLCULO DE INDICADORES, ya no se presenta como modelo de IA.
4. **IA Online**: solo cambiaba el resumen. Ahora su voto declarado entra en la puntuación como una sola fuente, con clave, modelo, presupuesto y confirmación de envío.
5. **IA Nube**: igual que Online, con endpoint de servidor propio y confirmación.
6. **Automático**: de fábrica caía en Local y nunca elegía FreeLLMAPI ni modelo local. Ahora el enrutado detecta FreeLLMAPI interno y modelo local descargado y los incluye; Automático no es solo OpenAI, detecta y puede seleccionar cualquier modelo configurado de nube, local, FreeLLMAPI u online.
7. **68 algoritmos y familias**: cálculo propio; la IA solo entraba como análisis reciente de menos de 2 horas o sesgo propio. Ahora la puntuación del análisis ya lleva el voto de cada IA usada, y esa es la que leen algoritmos, complemento conjunto y ANACRONÍA como grupo IA, sin doble voto y sin convertir un BLOQUEA en PASA.
8. **Panel de IA usadas**: en Análisis IA y en Auto Trading, USADA AHORA con hora y voto, o NO USADA con motivo exacto y botón RESOLVER EN AJUSTES DE IA.
9. **Detección**: la aplicación detecta modelo principal/respaldo, repositorios, modelo MLC descargado y listo, clave Online, endpoint Nube y modo elegido; lo que falta se declara, no se inventa.

## Auto Trading simple

- Pared de texto del ticket oculta en el desplegable cerrado VER DETALLE COMPLETO DEL CÁLCULO, lógica y límites intactos.
- Tarjeta corta: activo y precio ahora, entrada, objetivo, corte de pérdida, resultado PUEDES ENTRAR EN PAPEL o NO ENTRAR TODAVÍA, motivo en una línea y un solo botón principal.
- Sin ceros cuando falta un dato: SIN DATO y motivo exacto.
- Cuatro acciones principales: SIMULAR, OPERAR EN PAPEL, ESTRATEGIAS e HISTORIAL; riesgo, conexiones, glosario, ayuda y los seis apartados en el desplegable AJUSTES Y AYUDA DE AUTO TRADING, sin quitar funciones.
- Selector SIMULADOR · SIN DINERO REAL / DINERO REAL · BLOQUEADO con motivo exacto y el mismo camino corto: 1 elige el activo, 2 revisa la decisión, 3 confirma el resumen corto, 4 se abre o se simula.
- ANACRONÍA sin resultado: línea corta SEÑAL AÚN SIN CALCULAR con botón CALCULAR AHORA.

## Temporalidad persistente global

Una sola fuente guardada (`TemporalidadPersistente143`): al elegir una temporalidad se guarda al momento y sobrevive cerrar, reabrir, detener la aplicación y actualizar, restaurada en gráfica, Detalle, ANACRONÍA, Auto Trading, Simulador, Enviar señales y análisis hasta elegir otra. Antes Simulador partía de 15M en memoria, Enviar señales de 1h en memoria y Auto Trading no la leía.

## Oferta y demanda contra el mapa de calor

Auditoría: los datos ya eran correctos — demanda es el mejor bid (compra, precio menor) y oferta el mejor ask (venta, precio mayor) del libro real; por eso la oferta cuesta más que la demanda, como en cualquier libro. Lo invertido era el orden visual: la demanda verde iba arriba con el precio menor y la oferta roja abajo con el precio mayor, al revés de la escalera de precios y del mapa de calor, donde la venta roja está sobre el precio y la compra verde bajo el precio. Corregido: oferta roja arriba y demanda verde abajo, con los colores exactos del mapa de calor (venta 0xFFEA3943, compra 0xFF16C784), también en las mini ventanas compra/venta. Sin libro real no se inventa bid ni ask: precio vigente real y motivo SIN LIBRO visible.

Dinero real bloqueado, en papel primero. Nada instalado en el RedMagic por Muse; su captura manda.

## Agregado persistencia IA y algoritmos

Causa de que FreeLLMAPI dejara de funcionar en
segundo plano: el servicio era START_NOT_STICKY y
supervisaba una sola corrida; si el proceso Node
moría, el servicio se detenía y nada lo rearrancaba
hasta abrir Ajustes o analizar. Ahora: estado
encendido guardado, START_STICKY, bucle de
rearranque automático con espera creciente,
vigilancia de salud del motor que ya responde,
comprobación periódica cada 15 minutos que
rearranca motor y vigilancia de algoritmos,
restauración al abrir, al encender el teléfono y
al actualizar, y panel de estado persistente.
Límite honesto: forzar detención en Ajustes impide
autoarrancar hasta abrir la aplicación. Modelos
locales disponibles sin cargar todos a la vez en
memoria; online/nube solo con clave y confirmación.

## Agregado Automático detecta todo

Inventario vivo de recursos: algoritmos y familias,
toda la IA disponible, toda ANACRONÍA, noticias de
impacto, indicadores, sesiones, miedo/codicia,
libro/mapa de calor/derivados, ballenas, calendario
macro, anomalías, flujos, aprendizaje/memoria y
vigilancia en segundo plano. Cada recurso usado o
no usado con motivo exacto, un voto por
grupo/familia sin doble voto, correlación no es
causalidad, sin inventar dato ausente. Panel
completo en Auto Trading y en el análisis IA.

## Corrección 2026-12-29: notificación en modo normal y botones de apartados

Capturas de Dujani 11:05/11:08 CST: la notificación se veía en modo
normal (tarjeta personalizada colapsada + imagen grande expandida con
cabecera repetida dentro, sin controles ABRIR/CERRAR), no multimedia
como YouTube. Esa vista es el respaldo de la fase 209, así que la vía
multimedia no estaba llegando al sistema como multimedia. Causas
verificadas en el código: cada aviso iba como hijo de un grupo sin
notificación resumen jamás publicada (el sistema agrupa esos hijos y
les quita el trato multimedia), los llamadores ponían categoría de
alarma sobre la plantilla multimedia, la portada 1920×1080 en crudo
(~8 MB de bitmap) iba tal cual como icono grande y arte de la sesión
dentro del parcel, el arranque del servicio mediaPlayback desde
segundo plano puede ser rechazado por Android y el fallo se tragaba en
silencio, y la caída al respaldo 209 tampoco dejaba ningún motivo
visible. Corrección: sin grupo, categoría transporte, portada
entregada a 1280×720, sin cabecera repetida dentro de la portada,
diagnóstico visible del último intento multimedia (resultado, hora y
motivo exacto) en el panel de notificaciones ya existente, y
porcentajes de notificación a dos decimales también con datos armados
directo (la captura mostraba -2.4496699921981564 %). Android sigue
mandando esquinas, márgenes externos, alto de tarjeta y controles;
no se declara parecido hasta la comprobación de Dujani en su RedMagic.

Botones de APARTADOS DE AUTO TRADING: mismo Chip43 que USAR
STOP/OBJETIVO IA, SEMI: PREPARAR ORDEN y AUTO PAPER: EVALUAR, ancho
uniforme y menor con margen lateral parejo en dos columnas iguales,
alto uniforme, sin descripciones, solo el título principal centrado,
elegido marcado con el estado del propio chip, sin quitar funciones
ni deshacer las cuatro acciones de la fase 216.
