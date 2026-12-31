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
  Auditoría de repetidos: A FAVOR se repetía por valor (x2 en la
  captura) y EN CONTRA también (x2): ahora una sola fila cada
  una agrupando sus valores sin quitar información. CON TODO y
  DIRECCIÓN muestran el mismo valor por orden de la fase 233
  (ambas simples VENDER/CORTO o COMPRAR/LARGO) y se conservan;
  DECISIÓN, CONFIRMACIÓN, OBJETIVO, INVALIDACIÓN, GANAS,
  PIERDES, TOCÓ EL OBJETIVO, NEUTRO, NO TOCÓ
  OBJETIVO, OPERACIÓN RECOMENDADA y CERRAR OPERACIÓN salen una
  sola vez cada una. DECISIÓN intacta, diseño intacto.

- Fuera el botón TOCÓ EL PRECIO PARA ENTRAR (92 de 92 sesiones)
  por orden de Dujani; quedan TOCÓ EL OBJETIVO, NEUTRO y
  NO TOCÓ OBJETIVO.
