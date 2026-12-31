# FĒNXĪ fase 237 — Metodología TradingAgents

Versión 1.14.1-fase237, versionCode 238, rama
`fase237-tradingagents` desde la cabeza publicada
de la fase 236
`af2ea458b90b627c63457f37028a1bbf02b5cb73`
(v1.14.0 Alfa). Autorizada por Dujani el
2026-12-31 13:42 CST procesando el clon pese al
aviso de seguridad. ai-hedge-fund y AI-Trader
cancelados, no implementados.

## Qué se implementó

Metodología de TauricResearch/TradingAgents
(https://github.com/TauricResearch/TradingAgents,
licencia Apache 2.0 verificada, artículo
arXiv:2412.20138) adaptada con código propio,
citada en Ajustes → Acerca de junto a
tradermonty MIT y SKE-Labs Apache 2.0. Sin
copiar su código.

1. **Analistas con datos reales ya cargados**:
   fundamental (variación 24 h, volumen frente a
   su media y eventos macro próximos como riesgo,
   fórmula declarada), sentimiento (miedo/codicia
   real y flujo neto de ballenas cargadas),
   noticias (clasificación IA ya hecha en
   Noticias para el activo) y técnico (medias y
   momentum de los cierres reales de la gráfica).
   Sin dato real: SIN DATO con motivo, no vota.
2. **Investigadores alcista y bajista**
   debatiendo con esa evidencia (fuerza de cada
   lado visible) y **juez** que resuelve: entra
   en ANACRONÍA como UN SOLO voto de grupo
   (`TRADINGAGENTS · DEBATE CON JUEZ`, peso 1.0),
   sin doble voto. Debate dividido (ambos lados
   fuertes y juez sin ventaja): vota 0 y manda
   NO ENTRAR.
3. **Trader** con entrada, stop y objetivo de la
   señal real del simulador, **riesgo
   conservador (0,5 %), neutral (1 %) y agresivo
   (2 %)** debatiendo con exigencias declaradas y
   **gestor de portafolio** con decisión final:
   propuesta en papel solo si juez y simulador
   coinciden; si no, NO ENTRAR con motivo.
4. Visible en **Auto Trading** y en
   **Detalle/ANACRONÍA**. Sin ejecutor de órdenes
   reales.

## Pruebas

`Fase237Test`: versión, alcista con datos,
debate dividido NO ENTRAR con voto 0, sin datos
no inventa, juez contra simulador NO ENTRAR,
cableado en ANACRONÍA/Auto Trading y licencia
en Acerca de.
