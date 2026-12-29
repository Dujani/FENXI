# FĒNXĪ Fase 212 — v1.11.6 Alfa

Notificación tipo multimedia como YouTube: la portada cubre toda la tarjeta.

## Origen
- Dujani, 2026-12-28 20:53 CST: «La notificación actual no se parece al diseño que me habías mostrado» + prompt maestro píxel por píxel + «busca la manera de que se quite el límite de Android y notificaciones».
- Imagen concepto aprobada: tarjeta industrial negra grafito con placas, relieve, contornos cian/cobre/ámbar cubriendo toda la notificación, FĒNXĪ · ahora dentro del fondo, ANÁLISIS IA · SENTIMIENTO, barra NEGATIVO/NEUTRAL/POSITIVO, MERCADOS AFECTADOS con variación y ENTRADA/OBJETIVO/STOP, pie IA UNIVERSAL · 50 ALGORITMOS · TODO EL MERCADO con barras ámbar.
- Captura actual 8:52: tiras cerradas en tarjeta gris, expandida metida pequeña con márgenes grises y letra diminuta, repetidas de sentimiento, porcentaje con ristra de decimales en XLM.

## Forense de la imagen concepto
- Lienzo 1216x1984; tarjeta aprox. x55..1160, y360..1620.
- Colores muestreados: fondo #0C0E10–#26313D, cian #19C8D8, cobre #D98A4A, ámbar #F5A623, azul título #3FA9D8, verde #2EE66B, rojo #F04B4B, crema #F5F7FA, gris #9AA7B4.
- Inventario en orden: cabecera FĒNXĪ · ahora + hora, título + pastilla IA UNIVERSAL, tono, barra segmentada con marcador, etiquetas NEGATIVO/NEUTRAL/POSITIVO, MERCADOS AFECTADOS, por mercado icono octogonal, símbolo, nombre, variación, ENTRADA, OBJETIVO, STOP, pie IA UNIVERSAL · 50 ALGORITMOS · TODO EL MERCADO, CALCULANDO EN SEGUNDO PLANO CON DATOS REALES..., barras ámbar.
- Tabla viva: `docs/FASE-212-tabla-viva.xlsx`.

## Implementación
- `Notificacion212`: MediaSessionCompat activa en pausa (sin fingir audio), metadatos título/artista/álbum y portada `placa212` 1920x1080 renderizada con los datos reales vivos del aviso, sin usar ninguna captura como fondo.
- `MediaStyle` con acciones reales ABRIR y CERRAR encima de la portada, visibles en compacta; receptor `Notificacion212Receiver` abre la app o cancela la vigente y copias con el mismo título, sin tocar silenciadas ni vigilancia.
- Sentimiento, impacto alto y noticia/mercado afectado con el mismo principio y su información completa; persistente igual.
- Id estable `id212`: una vigente por tipo (noticia/impacto una por símbolo), sin repetidas; `setOnlyAlertOnce`.
- Porcentajes redondeados a dos decimales en titular/descripción.
- Si la sesión multimedia falla, respaldo expandida fase 209 (BigPicture) sin declarar parecido.
- Captura CI: extra ejemplo + sección NOTIFICACION212 publica el ejemplo de la imagen concepto y el script abre la cortina en el emulador qemu para capturar la tarjeta real.

## Límite Android declarado
Android sigue mandando esquinas redondeadas, márgenes externos entre notificaciones, alto de la tarjeta multimedia y su presencia en controles multimedia del sistema. Dentro de la tarjeta, el fondo completo es la portada de FĒNXĪ. La comprobación en el RedMagic de Dujani manda; no se declara 1:1 sin medición de su captura.
