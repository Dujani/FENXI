# Fase 204 — CONSENSO botón, NEUTRO, TRADING, confirmación EN y dirección por color

Autorizada por Dujani el 2026-12-28 13:41 CST con sus tres capturas
(`1000519704_214_p52t.jpg`, `1000519682_215_ia6r.jpg`,
`1000519681_216_vlpj.jpg`) y pese al aviso de seguridad a las 13:46 CST.
Versión v1.10.8 Alfa, versionName `1.10.8-fase204`, versionCode 205,
rama `fase204-consenso-neutro-trading` tras la cabeza publicada de la
fase 203 `4670c52779ab6a76292aab01a8f610b4179cd0a3`.

## Cambios

1. **CONSENSO Y ALGORITMOS UNIFICADOS botón**: en
   `PanelEvidenciaConsenso174` (`analisis/Algoritmos31.kt`) el título y
   el panel van dentro de una `Placa43` con `alTocar`, igual que ESTADO;
   el título dice TOCA PARA ABRIR/CERRAR, toque despliega la información
   completa y otro toque la cierra. Abierto por defecto para no quitar
   el cálculo en segundo plano ni su barra mientras calcula.
2. **NEUTRO blanco**: fila nueva entre GANADORA y PERDEDORA en
   `analisis/MaquinaTiempo149.kt`, letras blancas (Crema42) y a la
   derecha el porcentaje de activadas que no llegaron ni a ganadora ni
   a perdedora con denominador de activadas, de las sesiones reales
   (`Anacronia204.pctNeutro204` = 100 − ganadora − perdedora).
3. **TRADING**: la fila NO ENTRAR se renombra TRADING; a la derecha
   solo NO ENTRAR en rojo o ENTRAR en verde, fuera consenso y ventaja.
4. **Confirmación**: sin NO ENTRAR; sin dirección solo FALTA BAJAR o
   FALTA SUBIR con porcentaje; con dirección COMPRAR/LARGO EN cantidad
   en verde o VENDER/CORTO EN cantidad en rojo, fuera CUANDO LA VELA
   LLEGUE A.
5. **DIRECCIÓN**: solo COMPRAR/LARGO en verde, VENDER/CORTO en rojo o
   NO ENTRAR en rojo, fuera el texto largo de grupos y consenso.
6. Resto intacto: GANAS/PIERDES con CON NX y recálculo, tocó/no tocó
   con sesiones en azul, ganadora/perdedora con denominador, operación
   recomendada con cantidad y unidad, cerrar operación, Resumen IA.

Nuevo `analisis/Anacronia204.kt`, pruebas `Fase204Test` y heredadas
168/189/193/199/200/201/202/203 actualizadas a los textos y versión
204 sin borrar comprobaciones. Nada instalado por Muse; comprobación
de Dujani en su RedMagic pendiente, su captura manda.
