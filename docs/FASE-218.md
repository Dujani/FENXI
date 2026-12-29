# Fase 218 — Solo notificación multimedia

Autorizada por Dujani el 2026-12-29: verificar qué intervenía para que siguiera saliendo la notificación anterior sin el estilo ni la transparencia de su imagen multimedia, borrar los tipos anteriores y dejar solo el de media, sin barra de progreso ni botones de reproducir.

## Causa verificada en código (fase 217)

1. El respaldo de la fase 209 seguía en el código: si la vía multimedia lanzaba cualquier excepción, `aplicarDatos` caía a `aplicarRespaldo209`, vista personalizada colapsada/flotante más imagen grande expandida. Ese es el tipo anterior que seguía saliendo.
2. La multimedia declaraba duración de una hora en los metadatos y posición 0 en reproducción: el sistema pintaba la barra de progreso de izquierda a derecha.
3. La multimedia llevaba acciones ABRIR/CERRAR, botón de cancelar y acciones de reproducir/pausar/detener en el estado: el sistema pintaba botones encima de la portada.
4. Quedaban estilos de texto grande en llamadores (muertos, porque la multimedia los sobrescribía, pero presentes), layouts de tarjeta anterior y notificaciones viejas vivas en la cortina con canales viejos.

## Corrección

- Borrados: respaldo 209 completo, `placaResumen133`, layouts `notificacion_tarjeta114/131`, estilos de texto grande e imagen grande y vistas personalizadas en todo el código principal. Una sola vía: multimedia.
- Si la multimedia falla, reintento multimedia mínimo (`aplicarMinima218`) y motivo exacto en el diagnóstico visible; nunca sale la anterior.
- Sin duración en metadatos, posición desconocida y sin acciones de reproducción: sin barra y sin botones de reproducir/pausar/detener/siguiente. Sin acciones ABRIR/CERRAR ni cancelar: tocando se abre, deslizando se cierra.
- Portada completa de borde a borde con transparencia oscura encima para que el título grande y el subtítulo del sistema se lean, como la imagen de Dujani.
- Al abrir la aplicación: se cancelan las notificaciones vivas que no sean multimedia ni de servicio en primer plano y se borran canales viejos sin uso.
- Servicios en primer plano (vigilancia, motor interno, descarga con su progreso 0–100) conservan su notificación de servicio, que no es un aviso de alerta.

Android sigue mandando esquinas, márgenes externos, alto de tarjeta y controles del sistema. Clase E sin medición; no perfecto ni 1:1. La captura de Dujani en su RedMagic manda.
