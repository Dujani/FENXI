# FĒNXĪ fase 214 — multimedia real y letras adaptativas

Autorizada por Dujani el 2026-12-28 22:07 CST («Sí, fase 214 después de
la 213 para que salga multimedia de verdad tal cual»), con el añadido de
letras y números adaptativos al tamaño de la notificación sin encimarse
ni amontonarse ni unos más grandes que otros, y pese al aviso de
seguridad del clon a las 22:27 CST con la fórmula completa.

## Causa verificada (captura 10:06, USD/MXN impacto alto)

La fase 212 creaba la sesión multimedia en pausa, sin reproducción
real, sin servicio en primer plano tipo `mediaPlayback` y sin audio.
El sistema no le daba trato multimedia y la notificación caía al
respaldo expandido de la fase 209, metido en tarjeta gris con márgenes,
sin portada cubriendo toda la tarjeta y sin controles multimedia.
Además la placa de noticia dibujaba `PUBLICÓ:` encima de la
descripción, `CORRELACIÓN NOTICIA-PRECIO` encima de `IMPACTO` y el
icono cortaba `USD/MXN` en `USD/`.

## Corrección

- `ServicioMultimedia214`: servicio en primer plano
  `mediaPlayback` con reproducción real de silencio generado por la
  propia aplicación a volumen cero (AudioTrack 8 kHz mono) mientras el
  aviso esté vigente; la misma notificación multimedia es la
  notificación del servicio. Sesión en `STATE_PLAYING` en todas las
  rutas (sentimiento, impacto alto, noticia y persistente, que pasan
  por `aplicarDatos`). CERRAR, la pausa del sistema o deslizar detienen
  el servicio y liberan la sesión.
- Batería: el silencio a volumen cero consume poco, pero es continuo
  mientras el aviso siga vigente; al cerrarlo deja de consumir.
- Si el sistema no deja arrancar el servicio desde segundo plano, la
  notificación multimedia ya va construida; no se cae en silencio al
  respaldo 209 ni se declara parecido lo no visto.
- Letras y números adaptativos: `bloqueAdaptativo214` reduce la letra
  del bloque hasta caber en sus líneas y ancho, con puntos suspensivos
  antes que solapar; jerarquía uniforme (etiqueta, valor y titular con
  tamaños únicos por nivel) y un solo tamaño para todos los niveles
  ENTRADA/OBJETIVO/STOP de todos los mercados y columnas.
- `PUBLICÓ:` y `DECLARA:` en su propio bloque bajo la correlación;
  rejilla de la placa multimedia de noticia con descripción adaptativa
  y columnas variación / impacto+correlación / publicó+declara sin
  encimarse; el glifo del icono se ajusta al octógono (`USD/MXN`
  completo).

## Medición y límite honesto

La captura de cortina en emulador CI (sección NOTIFICACION212) y la
medición MAE/PSNR/SSIM contra la imagen concepto quedan declaradas en
el informe de cierre según lo que la CI entregue; si el trabajo visual
falla, no se declara parecido. Android sigue mandando esquinas
redondeadas, márgenes externos, alto de la tarjeta multimedia y
controles multimedia del sistema. No perfecto ni 1:1; la captura de
Dujani en su RedMagic manda.
