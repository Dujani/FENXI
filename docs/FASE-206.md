# Fase 206 — Auto Trading unificado (v1.11.0 Alfa)

Autorizada por Dujani el 2026-12-28 pese al aviso de
seguridad, con los 23 puntos de la auditoría de Auto
Trading (lista de quince más lista de ocho), después de
la fase 205.

## Qué cambia

1. Nueve apartados reales: cada botón abre solo su
   contenido (Panel general, Estrategias IA, Ejecución
   automática, Enviar y copiar señales, Administrador
   de riesgo, Conexiones de exchanges, Estadísticas y
   rendimiento, Historial de operaciones,
   Configuración). Fuera la bajada única con todo
   apilado.
2. Panel general: resumen capital/disponible/
   exposición/P/L/comisiones, control principal, kill
   switch, mercado spot/futuros/margen, buscador de
   símbolo y señal IA.
3. Estrategias IA: estrategias con crear, duplicar,
   activar, pausar, detener, eliminar y probar/
   backtest interno; fuera EDITAR CAPITAL +100; por
   qué este plan y complemento IA unificados en un
   desplegable.
4. Ejecución automática: operaciones paper, órdenes
   básicas visibles y avanzadas (stop limit, trailing,
   OCO) en desplegable, ticket de tamaño exacto con
   resumen ANACRONÍA (TRADING, DIRECCIÓN,
   CONFIRMACIÓN) y toque a Detalle de Activo, un solo
   camino abrir según lado TICKET LONG/SHORT, cerrar,
   cerrar parcial, cancelar pendientes, configurar
   stop/take, trailing y posiciones abiertas.
5. ANACRONÍA completa fuera de Auto Trading: vive en
   Detalle de Activo con la misma fuente única.
6. Administrador de riesgo: disciplina, capital,
   perfiles, riesgo por operación, pérdida diaria,
   exposición, apalancamiento con límite global e
   isolated/cross (una sola fuente que también manda
   en ANACRONÍA y el ticket), límites editables del
   ticket y reglas de riesgo/ventana/calendario/day
   trader en desplegable. Reiniciar paper y restaurar
   riesgo piden confirmación.
7. Conexiones de exchanges: exchanges y credenciales
   cifradas solo ahí, sin mezclarse con paper.
8. Estadísticas y rendimiento: cerradas, win rate y
   rendimiento paper, sin dinero real mezclado.
9. Historial de operaciones: órdenes, tickets con el
   sí expreso y registro de actividad.
10. Configuración: modos manual/semiautomático/
    automático/paper, dinero real bloqueado en
    desplegable con motivo completo (fuera el botón
    ORDEN REAL visible) y seguridad huella/PIN/copia.
11. Buscador de símbolo por texto sobre los activos
    con precio real cargado, no desplegable fijo BTC.
12. Menú de apartados dos por fila para que ningún
    nombre se corte.

## Qué no cambia

Motor de riesgo, kill switch, ticket y tamaño exacto,
límites, posiciones, historial, estadísticas,
conexiones seguras, modos y dinero real bloqueado
hasta backend, claves sin retiro, autorización
expresa por exchange/modalidad y pruebas críticas.
