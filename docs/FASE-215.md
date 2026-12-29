# Fase 215 — Auto Trading y simulación claros (v1.11.9 Alfa)

Autorizada por Dujani el 2026-12-29 00:48 CST («Sí, fase 215 después de la 214 con todo eso tal cual») y pese al aviso de seguridad del clon a las 00:50 CST, tras cerrar y publicar la fase 214 v1.11.8 Alfa.

## Qué se implementó (19 puntos tal cual)

1. Causa de la confusión declarada: Auto Trading mezclaba elegir activo, señal, estrategias, orden, riesgo, exchanges, posiciones e historial con palabras técnicas sin explicar; la simulación mezclaba probar una operación, probar con el pasado y operar en papel en vivo.
2. Tres pasos numerados arriba: 1 ELIGE EL ACTIVO, 2 REVISA QUÉ DICE LA IA, 3 SIMULA U OPERA EN PAPEL, con el paso actual encendido y los completados con palomita.
3. Pantalla principal limpia: tarjeta del activo, decisión en palabras claras (COMPRAR A LARGO / VENDER EN CORTO / ESPERAR CONFIRMACIÓN), cuánto falta subir o bajar hasta la entrada, tu posición en papel y un solo botón principal (SIMULAR ESTA OPERACIÓN o VER MI POSICIÓN).
4. Los seis apartados reales de la fase 213 con explicación de una línea cada uno, dos por fila; en el Panel van al final y en los demás apartados arriba para poder volver.
5. Palabras técnicas traducidas donde aparecen conservando el término: glosario PALABRAS EXPLICADAS (paper, ticket, kill switch, exposición, margen, apalancamiento CON NX, liquidación, stop-loss, take-profit, long/short, backtest, spot, futuros, drawdown, win rate).
6. Estado siempre visible: MODO PAPEL SIN DINERO REAL, ESTRATEGIAS ACTIVAS con número real o NINGUNA ESTRATEGIA ACTIVA, DETENER TODO APAGADO/ACTIVADO.
7. Simulación separada en tres modos con nombre claro: PROBAR UNA OPERACIÓN, PROBAR CON EL PASADO y OPERAR EN PAPEL EN VIVO, con el modo actual repetido en el título.
8. Simulación guiada una pregunta por pantalla, PASO x DE 5: activo, dirección con «gano si sube/baja», cuánto meter con cantidades y campo, máximo que aceptas perder y resumen.
9. Valores llenos desde la señal marcados VALOR DE LA SEÑAL o CAMBIADO POR TI, con VOLVER A LOS VALORES DE LA SEÑAL.
10. Resultado en palabras claras antes que números: SI LLEGA AL OBJETIVO GANAS… SI LLEGA AL CORTE PIERDES… CON NX, y detalle desplegable con tamaño exacto, margen apartado, comisión estimada en papel, liquidación estimada y qué límite decidió.
11. Fuente de cada resultado declarada siempre visible; sin dato real, PRÓXIMAMENTE en rojo con motivo exacto, sin inventar.
12. Simulaciones guardadas para comparar (VER, REPETIR CON OTROS NÚMEROS, BORRAR con confirmación exacta), separadas del historial de posiciones.
13. Un botón principal por pantalla; acciones peligrosas separadas en rojo con confirmación que dice exactamente qué pasará (detener todo, cerrar posición, eliminar estrategia, reiniciar papel, borrar simulación).
14. Ayuda ¿QUÉ ES ESTO? dentro de cada apartado con ejemplo marcado como EJEMPLO, sin perder lo elegido.
15. Sin quitar ninguna función, apartado, límite, botón de detener todo, ticket, posiciones, historial, estrategias, menú completo de activo de la fase 213 ni lógica en papel. Dinero real bloqueado, en papel primero.

## Archivos

- `trading/Fase215Core.kt`: lógica pura (pasos, estado, explicaciones, glosario, decisión, modos, cálculo sin inventar, guardadas, ayuda).
- `trading/Fase215Ui.kt`: barra de estado, pasos, menú con explicaciones, ayuda/glosario y simulación guiada completa.
- `trading/AutoTradingUi.kt`: integración en Panel y Ejecución, decisión clara, botón principal y confirmaciones exactas.
- `Fase215Test.kt`: pasos/estado, apartados/glosario, decisión, tres modos con fuente, cálculo, guardadas, ayuda y versión.
- Versión 1.11.9-fase215, versionCode 216.

## Pendiente

Comprobación de Dujani en su RedMagic: que Auto Trading se entienda con sus tres pasos, estado y apartados explicados, y que la simulación se entienda con sus tres modos, guía paso a paso y resultado en palabras claras. Nada instalado por Muse.
