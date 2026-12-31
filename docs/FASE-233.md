# Fase 233 — ANACRONÍA y Detalle tal cual capturas

Sobre la cabeza publicada de la fase 232 (v1.13.6),
sin tocar la DECISIÓN ni la lógica del simulador.
Versión 1.13.7-fase233, versionCode 234.

Cambios tal cual las capturas de Dujani (ZEC 4H):

- MAX, MIN, VOL y VARIACIÓN centrados en medio
  debajo de la gráfica, no a la izquierda.
- DECISIÓN intacta, sin tocarla.
- CON TODO solo VENDER/CORTO en rojo o
  COMPRAR/LARGO en verde.
- CONFIRMACIÓN DE ENTRADA solo el precio de
  entrada vivo, actualizándose con la señal.
- DIRECCIÓN solo VENDER/CORTO en rojo o
  COMPRAR/LARGO en verde.
- Fila de niveles sin ENTRADA, STOP ni USD:
  OBJETIVO a la izquierda y monto azul a la
  derecha.
- A FAVOR y EN CONTRA como estaban, salvo la
  línea «la confianza informativa no es
  probabilidad de beneficio», que ahora dice
  SIMULADOR porcentaje · R/B con valores reales
  de la señal.
- INVALIDACIÓN solo «STOP LOSS O EL DATO CADUCA».
- GANADORA TOCÓ EL OBJETIVO, NEUTRO sin historial
  y NO TOCÓ OBJETIVO.
- Fuera la fila HISTORIAL completa y fuera la
  fila TRADING completa.

Pruebas: `Fase233Test` textos simples con el
ejemplo de la captura, DECISIÓN NO ENTRAR intacta
y panel sin filas HISTORIAL ni TRADING; pruebas
heredadas 175, 199, 204, 207 y 225 actualizadas a
los textos nuevos.
