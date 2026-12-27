# FĒNXĪ fase 198 — Historial a la izquierda, sesiones a la derecha en azul

© 2026 Dujani. Todos los derechos reservados.

## Orden de Dujani (2026-12-27 01:51–01:52 CST)

Con su captura `1000518870_193_e15f.jpg`: las dos placas historial del
Detalle de Activo mostraban a la izquierda en azul «91 SESIONES» y a la
derecha en blanco «HISTORIAL: 72 VECES TOCÓ EL PRECIO PARA ENTRAR» y
«HISTORIAL: 19 VECES NO TOCÓ EL PRECIO PARA ENTRAR». Preguntó si el
historial debería ir del lado izquierdo y las noventa y un sesiones del
lado derecho en ese color azul, y ordenó mover historial al lado
izquierdo y las sesiones al lado derecho. Autorizó tocando «Sí, fase 198
historial a la izquierda y 91 sesiones a la derecha en azul».

## Causa

Desde la fase 189 la fila de una línea (`unaLinea177`) pintaba primero
el valor (sesiones, azul `Cobre41` = azul técnico) a la izquierda y
después el nombre (historial, blanco `Crema42`) a la derecha.

## Cambio

- En la fila de una línea de `MaquinaTiempo149.kt` se intercambian los
  lados: historial completo a la izquierda en blanco con su ajuste de
  tamaño de letra, y «N SESIONES» a la derecha en azul alineado al fin.
- Mismo número real de sesiones calculado, mismos conteos de veces que
  tocó o no tocó el precio para entrar, en cualquier activo y
  temporalidad donde aparezcan las dos placas.
- Sin tocar valores ni las demás filas (ARRIESGAS, ANÁLISIS, OPERACIÓN
  RECOMENDADA, CERRAR OPERACIÓN, NO ENTRAR, CONFIRMACIÓN DE ENTRADA,
  INDICADORES), sin botones ni apartados nuevos, diseño industrial de
  placas con relieve y contorno azulado intacto.
- Prueba propia `Fase198Test` del intercambio de lados y colores, y
  pruebas heredadas de versión actualizadas.

## Versión

v1.10.2 Alfa, nombre interno `1.10.2-fase198`, versionCode 199, rama
`fase198-historial-izquierda` tras la fase 197 publicada v1.10.1 Alfa.
Publicación automática Latest con APK y `update.json`, firmada en
Termux sin leer ni mostrar la contraseña, nada instalado por Muse.
Pendiente comprobación de Dujani en su RedMagic: historial a la
izquierda, sesiones a la derecha en azul y el resto como estaba. Su
captura manda; no perfecto ni 1:1 hasta su comprobación.
