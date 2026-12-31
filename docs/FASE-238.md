# Fase 238 — Funciones de señales a Secciones

Versión 1.14.2-fase238, versionCode 239, rama
fase238-secciones desde la cabeza publicada de la
fase 237 (615b4fc61c9ddd78f5592d24e52dd0e53a145316).

## Qué se movió

Todo el apartado «Funciones de señales» (submenú de
la pantalla Señales) se movió completamente a
Secciones, con el mismo diseño de botones de
Secciones (BotonSeccion52, rejilla de 2 columnas
desplazable, altura completa por botón) y en orden
alfabético: Aciertos y fallos, Alertas, Anomalías,
Aprendizaje IA, Auto Trading, Ballenas, Calibración
IA, Consolidación, Contagio, Divergencias,
Escenarios, Evaluación IA, Evidencias IA, IA en la
nube (PRÓXIMAMENTE rojo), Inteligencia IA, Manual,
Modos de IA, Oportunidades, Riesgos, Señal
destacada IA, Simulador y Vulnerabilidades.

La pantalla Señales ya no muestra el submenú
«Funciones de señales»; sus funciones viven ahora
en Secciones sin perder ninguna.

## Repetidas verificadas

- Auto Trading (049): estaba en Secciones y en
  Funciones de señales con la misma funcionalidad;
  queda una sola.
- Oportunidad/Oportunidades (027): misma pantalla,
  subtítulo más corto en Secciones; queda una sola
  complementada: «Hipótesis con evidencias e
  invalidación».
- Señales/Señal destacada IA (005): misma pantalla;
  queda una sola complementada: «Oportunidades IA ·
  Entrada, objetivo y stop loss calculados».
- Secciones (043) dentro de Funciones de señales
  apuntaba a esta misma pantalla y ya está en la
  barra inferior: fuera, sin perder función.
- Mercado (003) sale de Secciones porque ya está en
  medio de la barra inferior. Inicio, Noticias,
  Secciones y Ajustes tampoco se repiten dentro.

## Letras verticales de miedo/codicia

Causa: tres textos largos (actualizado, en vivo/base
alternative.me/ajuste y «AYER 10») compartían una
sola fila; al no caber, cada texto se aplastaba a
unas pocas letras de ancho y salía vertical letra a
letra, cortado a la derecha. Corrección: líneas
horizontales completas a ancho completo, con
«AYER n» en la segunda línea junto al dato en vivo,
sin quitar información. Mismo patrón corregido en
el cálculo propio («ANTES n»).
