# FĒNXĪ fase 217 — v1.12.1 Alfa

Sobre la fase 216 publicada (v1.12.0 Alfa Latest).

## Inventario oculto y carga al entrar

- El inventario completo de recursos de Auto Trading
  queda oculto en un desplegable cerrado con resumen
  vivo real de usados/no usados; al tocarlo se abre
  completo, sin quitar información, y cada NO USADO
  tiene su botón real para calcular, cargar o ir al
  ajuste que lo resuelve.
- Al entrar a Auto Trading (y al cambiar activo o
  temporalidad persistente) se cargan solas las velas
  reales del activo en esa temporalidad, los
  movimientos grandes de ballenas y los flujos, y se
  calcula ANACRONÍA/IA solo con FreeLLMAPI interno y
  modelo local descargado, sin enviar datos fuera.
  En línea y nube no se llaman sin confirmación de
  envío y quedan declaradas NO USADA con ese motivo.
- Ballenas y flujos sin datos declaran la hora de la
  última comprobación; nada se inventa.

## Simulador visible y simplificación

- Causa verificada: el selector SIMULADOR solo
  cambiaba un estado sin abrir nada y la acción
  SIMULAR cambiaba de apartado conservando el
  desplazamiento guardado de la pantalla, de modo que
  el simulador quedaba fuera de la zona visible y se
  veía la gráfica/ticket sin nada del simulador.
- Ahora activar el simulador lo abre visible de
  inmediato arriba, con activo, precio real,
  temporalidad persistente, gráfica pequeña dentro de
  la misma pantalla y entrada/objetivo/corte de la
  señal si existen, y botón para volver a Auto
  Trading tal como estaba. Al cambiar de apartado la
  pantalla vuelve arriba.
- Guía/ayuda, el camino siempre y las simulaciones
  guardadas quedan en desplegables cerrados sin
  borrar funciones; una sola decisión visible y las
  cuatro acciones primero, dinero real bloqueado.

## Correcciones menores: IA en toda la app y Noticias

- Verificado apartado por apartado: el análisis
  (Detalle, Auto Trading, ANACRONÍA, algoritmos)
  llama a FreeLLMAPI/repositorio principal, modelo
  local MLC descargado y, con clave/servidor y
  confirmación, Online/Nube; cada voto entra una
  sola vez por grupo/familia, sin doble voto, sin
  saltarse el riesgo ni convertir NO ENTRAR en
  entrada. Lo no usado se declara con motivo exacto.
- Noticias clasifica además con la IA disponible que
  no envía datos fuera (FreeLLMAPI/modelo local):
  activo o mercado nombrado, sector, sentimiento e
  impacto, sin inventar activo ni causalidad; si no
  responde se declara y sigue la clasificación local
  por algoritmos (impacto vivo, orden estricto,
  verificación, deduplicación y traducción).
- Hackeos y robos entran solo si son referentes al
  mercado (exchange, protocolo, puente, billetera de
  empresa del mercado, fondos de una plataforma,
  activo o empresa cotizada); un robo común queda
  fuera. Sin inventar monto ni activo.

Sin instalar nada en el RedMagic. Clase E sin
medición; no perfecto, no 1:1. Su captura manda.
