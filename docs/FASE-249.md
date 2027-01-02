# FĒNXĪ fase 249 — Reglas de alerta en Secciones

Versión 1.14.13-fase249, versionCode 250.

## Qué se implementó

- Botón nuevo REGLAS DE ALERTA (007) en Secciones,
  mismo diseño de placas en tres columnas, orden
  alfabético vigente, descripción «CONFIGURA CUANDO
  AVISARTE». Abre la sección completa de la primera
  captura de Dujani: selector de mercado, condición
  precio supera / cae por debajo / cambio en 1 h,
  confirmación IA con confianza mínima, tipo de aviso
  push/sonido/vibración, repetir cada y silencio.
- Abajo de REPETIR CADA y SILENCIO, dentro de Reglas
  de alerta, los botones de la segunda captura bien
  implementados: filtros TODAS, ACTIVAS, DISPARADAS y
  PAUSADAS reales; placas ACTIVAS, HOY y CRÍTICAS con
  conteos reales; aviso «SIN REGLAS EN ESTE FILTRO.
  CREA LA PRIMERA CON NUEVA ALERTA.» cuando el filtro
  queda vacío; lista de reglas guardadas filtrada con
  interruptor activa/pausada y ELIMINAR con
  confirmación; ELIMINAR TODAS LAS REGLAS con
  confirmación; NUEVA ALERTA reinicia el formulario
  para crear otra regla.
- GUARDAR REGLA conservado y funcionando: guarda
  mercado, condición, umbral y enfriamiento, y la
  regla aparece en la lista de la misma pantalla.
- Quitado del apartado Alertas (006), por orden
  expresa de Dujani con su corrección «no Ajustes»:
  filtros, placas ACTIVAS/HOY/CRÍTICAS, aviso sin
  reglas, lista de reglas y botón NUEVA ALERTA. El
  resto de Alertas no se tocó: alertas disparadas,
  avisos externos, segundo plano, planes y redes
  siguen ahí. Sin duplicados: el bloque vive solo en
  Reglas de alerta de Secciones. No se borraron
  reglas guardadas ni cambió el aviso interno.

## Pruebas

- Nueva `Fase249Test`: versión, botón 007 en
  Secciones alfabético sin duplicar y bloque de la
  segunda imagen solo dentro de P007 abajo de
  repetir/silencio, fuera de P006.
- Heredadas actualizadas y declaradas: versión
  1.14.13/vc250 en VersionActual y pruebas de
  versión; `Fase239Test` conteo Secciones 25 a 26
  por el botón nuevo.
