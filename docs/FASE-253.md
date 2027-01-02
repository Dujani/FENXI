# FĒNXĪ fase 253 — Aciertos, Evaluación y Contagio

Versión 1.14.17-fase253, versionCode 254, desde la
cabeza publicada fase 252.

## Causa raíz (capturas de Dujani)

- Los casos salían solo de alertas e historial IA
  del activo analizado: por eso todo era BTC.
- La gráfica de precisión era la de velas sin
  activo: hueco negro con chips decorativos.
- Placas sin ordenar e icono de fallo también en
  sin resultado.
- Rutas de Contagio: solo 4 por intensidad
  empatada y auto-ruta BTC -> BTC de entidad.

## Qué se implementó

- Casos reales de alertas, IA y escenarios de los
  mercados listados (814, diez mercados),
  recientes primero, sin duplicados.
- Precio posterior real: cotización actual o
  histórico 1D real tras el horizonte 24 h;
  sin precio verificable, motivo exacto y
  reintento, sin inventar.
- Placas con mercado, tipo, dirección, precio de
  señal, precio posterior, variación y resultado
  con icono que coincide.
- Gráfica de precisión propia visible en
  Aciertos y Evaluación: temporalidades e
  indicadores tocables que cambian ventana y
  vista, mapa de calor por mercado/tipo con
  denominador, curva acumulada con ejes/puntos y
  declaración honesta sin casos cerrados.
- Conteos iguales Aciertos = Evaluación;
  Última evaluación abre Aciertos y Ver informe
  completo abre Consolidación.
- Contagio igual en diseño; rutas verificadas sin
  auto-ruta ni duplicados, diversidad de origen
  y hasta 12 rutas reales con cobertura declarada.
