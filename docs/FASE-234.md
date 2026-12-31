# Fase 234 — Algoritmos con velas reales, Estado y ANACRONÍA sin repetidos

Versión 1.13.8-fase234, versionCode 235, sobre la cabeza publicada
de la fase 233 v1.13.7.

## Causa raíz (capturas AVGO de Dujani)

La serie del Detalle tenía entre 48 y 59 puntos: Transformer
profundo (umbral 48) votaba y Refuerzo profundo Q (umbral 60) no.
Backtesting/Kelly pedían 60, Walk-forward 120, GARCH 50, HMM y
Clustering 60, Fourier 64, Random Forest/XGBoost/Red neuronal/
Regresión+KNN 40 filas ML, LSTM/Transformer 60, Reinforcement 80
y Genético 80: todos salían «PRÓXIMAMENTE · FALTAN VELAS» pese a
haber velas reales del mismo activo y temporalidad, y el panel
solo traía respaldo si la serie bajaba de 30 o las velas de 52.

## Corrección

- El panel trae respaldo real si serie o velas bajan de 140 y usa
  la serie/velas reales más largas traídas; Indicadores pide las
  velas de la temporalidad elegida (240) si la serie baja de 140
  y usa sus cierres si son más largos.
- Umbrales adaptados a la serie real disponible sin inventar:
  Backtesting/Kelly 36, Walk-forward 64 con ventanas 48/32/16,
  GARCH 30, HMM 36, Clustering 36, Fourier 32, ML 20 filas,
  LSTM/Transformer 36, Reinforcement 40, Genético 48,
  Refuerzo profundo Q y avanzados 36. Con 52 velas calculan
  Kelly, GARCH, HMM, Clustering, Fourier, Backtesting, Random
  Forest, XGBoost, LSTM, Transformer, Reinforcement, Genético,
  Red neuronal y Regresión logística + KNN (Fase234Test).
- Aprendizaje y Memoria: Casos parecidos (KNN) y Aprendizaje por
  temporalidad (Walk-forward) votan con esos cálculos; Máquina
  del tiempo e Historial votan con el último resultado real
  guardado de ANACRONÍA o declaran el motivo exacto.
- Noticias/Sentimiento/Oficiales: SEC EDGAR y Congreso votan
  aquí con el expediente oficial real del activo o motivo exacto;
  Noticias relevantes sigue excluida declarada por misma
  evidencia, sin doble voto.
- Estado: dentro del contorno de Consenso y Algoritmos, arriba
  de Consenso; la etiqueta ESTADO · TOCA PARA ABRIR fuera del
  contorno interno de Estado, que empieza encima de
  ESTADO: SIN DATO... con barra y datos; fuera la palabra TOTAL.
- ANACRONÍA: fuera GANADORA, queda solo TOCÓ EL OBJETIVO.
  Auditoría de repetidos (solo informe, sin unificar por orden
  de Dujani botón por botón): A FAVOR x2 y EN CONTRA x2 con
  valores distintos, CON TODO y DIRECCIÓN mismo valor. Fuera el
  botón CON TODO por su orden; queda DIRECCIÓN. Los demás
  botones quedan separados tal cual hasta que decida cada uno;
  DECISIÓN, CONFIRMACIÓN, OBJETIVO, INVALIDACIÓN, GANAS,
  PIERDES, TOCÓ EL OBJETIVO, NEUTRO, NO TOCÓ
  OBJETIVO, OPERACIÓN RECOMENDADA y CERRAR OPERACIÓN salen una
  sola vez cada una. DECISIÓN intacta, diseño intacto.

- Fuera el botón TOCÓ EL PRECIO PARA ENTRAR (92 de 92 sesiones)
  por orden de Dujani; quedan TOCÓ EL OBJETIVO, NEUTRO y
  NO TOCÓ OBJETIVO.

## Auditoría botón por botón ANACRONÍA (captura ZEC 4H)

- MAX/MIN 24H: velas 15M reales últimas 24 h (Botones180).
- VOL: ratio volumen última hora contra media previa real.
- VARIACIÓN: variación 1 h real contra vela de hace una hora.
- DECISIÓN: Anacronia225, NO ENTRAR manda si dividido; intacta.
- CONFIRMACIÓN: precio de entrada vivo del simulador Motor52.
- TU POSICIÓN EN PAPEL: almacén papel real o ninguna abierta.
- DIRECCIÓN: predominante/activa concordante con DECISIÓN.
- OBJETIVO: takeProfit Motor52 (distancia x2), monto azul.
- A FAVOR x2: media corta/larga y momentum 7 de la serie real.
- EN CONTRA x2: volatilidad 20 real y SIMULADOR confianza
  (fórmula Motor52) · R/B 2.0 (objetivo 2x distancia, stop 1x).
- INVALIDACIÓN: STOP LOSS O EL DATO CADUCA, texto ordenado.
- GANAS/PIERDES: montos TamanoTicket150 con ajustes reales.
- TOCÓ EL OBJETIVO/NEUTRO/NO TOCÓ: sesiones reales
  MaquinaTiempo149 sobre disparadas; neutro = 100-objetivo-stop.
- OPERACIÓN RECOMENDADA/CERRAR: duración mediana real de
  sesiones que llegaron a objetivo o stop y su fecha.
Sin valores fijos inventados; R/B 2.0 sale de la geometría
real del plan (objetivo al doble de distancia que el stop).

## Fluidez Secciones

Causa: la clave de cálculo incluía actualizadoEn, así que cada
tick de cotización recalculaba los 50 algoritmos y ML y
recomponía; además Complemento128, indicadores, casos de
memoria y Familias157.votar corrían en el hilo principal en
cada recomposición al entrar y al hacer scroll.
Corrección: clave sin actualizadoEn (la vela real ya la cambia)
y remember por clave para indicadores, complemento, casos y
familias. Sin quitar información, funciones ni diseño.
