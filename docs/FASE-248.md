# FĒNXĪ fase 248 — solo mercados unificados listados

Versión 1.14.12-fase248, versionCode 249.

## Qué se implementó

- Solo los mercados del archivo de Dujani
  `Mercados_niveles_con_cripto_13_ecjk.md`: diez mercados
  (Cripto, Acciones, Forex, Materias Primas, Índices,
  Bonos, ETF, Derivados, REITs y Mercado Monetario),
  814 entradas en total, niveles ULTRA, ALTO, MEDIO y BAJO.
- Cripto puestos 1 a 520 tal cual las capturas del ZIP
  `Screenshots_11_xrzq.zip`: ULTRA 1-10, ALTO 11-50,
  MEDIO 51-200, BAJO 201-520.
- Corrección expresa de Dujani: fuera el nivel BAJO de
  Acciones (small caps y empresas sin liquidez). Acciones
  queda ULTRA 10 + ALTO 20 + MEDIO 26 = 56. Todo lo demás
  tal cual la lista, nada más.
- La aplicación solamente detecta estos: catálogo
  CoinGecko, catálogo de los siete exchanges, buscador
  cripto, screener y buscador Yahoo se filtran contra la
  lista (`filtrarCatalogo248`). Lo no listado no aparece.
- Diez Mercados (057) y módulos Bonos/ETF/Derivados/
  REITs/Monetario muestran la lista completa por mercado
  con su nivel, buscador sobre todo el mercado y
  «MOSTRAR MAS» de 60 en 60 para no congelar; la carga de
  precios prioriza ULTRA/ALTO (máximo 160 por tanda).

## Iconos oficiales

- Cripto: icono oficial original de cada criptomoneda
  recortado del ZIP de capturas de Dujani por puesto
  (OCR del puesto en cada fila, cobertura 520/520),
  guardado en `assets/iconos248/cripto/<puesto>.png` y
  cargado antes que cualquier fuente de red.
- Demás mercados: logo oficial de empresa/ETF/REIT
  (Parqet/FMP), bandera original en Forex (flagcdn, con
  todas las divisas listadas) y marca del índice/materia;
  sin siglas como icono definitivo, el glifo es solo
  respaldo mientras carga.

## Límites honestos

- Entradas genéricas listadas sin activo cotizable directo
  (por ejemplo bonos municipales o CFD de nicho) se
  muestran tal cual con SIN DATO si la fuente no responde;
  no se inventa precio ni clave.
- Sin comprobación en el RedMagic todavía: la captura de
  Dujani manda. Visual/scroll de CI clase E, sin 1:1.
