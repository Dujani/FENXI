# FĒNXĪ fase 195 — Ocultar esos apartados de la vista

Versión 1.9.9 Alfa, versionCode 196, rama
`fase195-ocultar-apartados` desde la fase 194
publicada v1.9.8.

## Orden de Dujani

Autorizada el 2026-12-26 20:12 CST: «Sí, fase 195
tras 194 ocultar esos apartados», con su orden
«En esa que se vean estos apartados estos botones
si no son necesarios a la vista pues solamente
ocúltalos» y capturas
1000518773_184_ame7.jpg a 1000518769_188_w8tw.jpg:
INVESTIGACIÓN Y BACKTEST AUDITADO pared de 147
activos con claves M54 y duplicados, ICT DINERO
INTELIGENTE BTC bloque de órdenes 49,404, hueco
49,154-49,182, liquidez 51,340, prima 67.82 %,
151 activos; PATRONES DE GRÁFICA BTC triángulo
detectado; DAY TRADING TEMPORALIDADES lista corrida
con claves M54.

Esperadas en orden 192 v1.9.6, 193 v1.9.7 y 194
v1.9.8 publicadas Latest sin duplicar corridas.

## Cambios

- Ocultos de la vista de Detalle de Activo:
  INVESTIGACIÓN Y BACKTEST AUDITADO (ya oculto
  completo en la fase 192), ICT DINERO
  INTELIGENTE, PATRONES DE GRÁFICA y DAY TRADING
  TEMPORALIDADES. Se retiran sus llamadas
  `Ict187`, `Patrones187` y `DayTrading187` de
  `pantallas/PantallasPrincipales.kt`.
- Su lógica queda dentro sin mostrarse
  (`trading/Complementos187.kt`, `Fase192.kt`):
  no se borra ninguna función.
- ANACRONÍA, Máquina del Tiempo, consenso y
  señales sin tocar. Sin inventar botones ni
  secciones. Diseño industrial del resto intacto.
- Pruebas `Fase195Test`; pruebas heredadas de las
  fases 187 y 192 actualizadas a oculto de la
  vista; versión 1.9.9-fase195 versionCode 196.

## Cierre de la fase

Rama propia tras la fase 194 publicada, pruebas
Fase195, compilación y pruebas en CI, firma en
Termux sin leer ni mostrar la contraseña,
publicación automática Latest con el commit junto,
APK entregada y nada instalado por Muse.

Pendiente la comprobación de Dujani en su RedMagic:
que esos cuatro apartados ya no se vean en
Detalle de Activo y el resto quede como estaba.
Nunca `emulator-5554`.
