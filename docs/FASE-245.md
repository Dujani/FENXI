# FĒNXĪ fase 245 — motor local reverse API

Versión 1.14.9-fase245, versionCode 246, rama
`fase245-reverse-api` desde la cabeza publicada de la
fase 244 `9fff73235c225348244d220059b41c09cfebace2`
(v1.14.8 Alfa Latest).

Fuente verificada antes de portar lógica:
https://github.com/kalil0321/reverse-api-engineer,
licencia MIT, Copyright (c) 2025 kalil0321, cabeza
verificada `36cc4d4394fd6572b2ea5d6cf6bc339ce8c94b63`.
La lógica se adapta en Kotlin propio dentro de la APK;
no se copia su código Python. Cita y aviso MIT en
Acerca de, como pide su licencia.

Puntos implementados tal cual la lista de Dujani:

1. Motor local en Kotlin dentro de la APK, sin
   servidor, sin Python ni Node.
2. Navegador interno con interceptación de peticiones
   (`shouldInterceptRequest`) y gancho fetch/XHR para
   respuestas reales; captura manual navegando el
   usuario y captura por agente (máximo 5 pasos)
   navegando solo según el objetivo descrito.
3. Grabación HAR 1.2 local en el teléfono, con purge
   para borrar grabaciones y conversaciones.
4. Endpoints descubiertos reales agrupados por método
   y plantilla, con parámetros, cabeceras, estados y
   tipos; ninguno inventado.
5. Cliente Kotlin tipado generado desde la captura,
   revisable, con aprobación humana obligatoria antes
   de verificarlo contra el sitio autorizado y ejemplo
   de uso en el propio código generado.
6. Collector JSON y CSV de los datos estructurados
   capturados, guardado dentro del apartado que lo pidió.
7. Botón Descubrir API con objetivo y URL, alcance
   autorizado obligatorio, captura, endpoints, cliente,
   guardar conexión, collector y purge en los apartados
   que piden API: Claves API y proveedores (014),
   Servidor y API (034), Fuentes y conexiones (037) y
   entrada propia Descubrir API (058) en Secciones.
8. Apartados que no piden API quedan tal cual sin
   botón inventado.
9. Credenciales ocultas al modelo, guardadas en
   Keystore (BovedaProveedores), redactadas en HAR,
   URL y collector, nunca en logs; solo sitios del
   usuario o con autorización documentada dentro del
   alcance; auditoría de captura, generación,
   verificación y purge sin secretos.
10. Límites honestos declarados en pantalla: captura
    solo el navegador interno de FĒNXĪ, no tráfico de
    otras aplicaciones, no inventa claves, no salta
    inicios de sesión, captchas ni verificación en dos
    pasos; bloqueo de automatización se declara con el
    motivo exacto.

Auditoría completa anterior pausada por Dujani: no se
reanuda en esta fase. Nada instalado por Muse; su
comprobación en el RedMagic manda.
