# FĒNXĪ fase 250 — ANACRONÍA en botones tres columnas

Versión 1.14.14-fase250, versionCode 251.

## Qué se implementó

- ANACRONÍA pasa de placas anchas una debajo de otra
  a rejilla de tres columnas con el mismo formato de
  Secciones: `BotonSeccion52` e `IconoIndustrial55`,
  mismo alto y ancho, grafito con relieve, borde
  cobre/ámbar, contorno octogonal, icono industrial
  arriba centrado, título en mayúsculas centrado y
  dato principal centrado en su color, texto
  horizontal sin cortar y sin pared de texto.
- Título ANACRONÍA con temporalidad y activo arriba
  conservado tal cual.
- Cada apartado botón separado, sin unificar ninguno
  (decisión de Dujani del 2026-12-31), en el orden de
  sus capturas: DECISIÓN, CONFIRMACIÓN DE ENTRADA,
  TU POSICIÓN EN PAPEL, DIRECCIÓN, OBJETIVO,
  A FAVOR, segundo A FAVOR separado, EN CONTRA,
  segundo EN CONTRA separado, INVALIDACIÓN, GANAS,
  PIERDES, TOCÓ EL OBJETIVO, NEUTRO,
  NO TOCÓ OBJETIVO, OPERACIÓN RECOMENDADA,
  CERRAR OPERACIÓN y TAMAÑO CON TUS AJUSTES como
  botón de cierre con margen, posición,
  apalancamiento y cantidad sin perder el dato.
- Información completa sin perder: el botón muestra
  título y dato principal; al tocarlo se despliega
  debajo de la rejilla el texto completo tal cual,
  sin resumir, sin quitar evidencias y sin cambiar
  números. Tocar el mismo botón cierra el detalle.
- Colores conservados: verde alcista/a favor, rojo
  bajista/en contra/pierdes/NO ENTRAR, azul
  objetivo/trader, ámbar cerrar/avisos y neutro.
- Aplica en el único panel ANACRONÍA
  (`PanelMaquinaTiempo149`), que alimenta Detalle de
  activo, Señal destacada, Expediente y Simulador:
  ningún sitio queda con placas anchas y otro con
  botones.
- Solo presentación: cálculos, decisión, simulador
  y TradingAgents intactos; sin apartados nuevos.

## Pruebas

- Nueva `Fase250Test`: versión, núcleo de tres
  columnas, formato Secciones, orden de apartados,
  texto completo al tocar y fuera placas anchas.
- Heredadas actualizadas y declaradas: versión
  1.14.14/vc251 y `Fase175Test` al nuevo formato de
  botones (ya no altura de placa ancha fase 177).
