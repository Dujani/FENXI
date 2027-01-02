# Fase 255 — Iconos originales centrados y adaptados al contorno

- Todo el mercado listado (819 entradas, 525 criptomonedas) con su icono
  original oficial en todos los apartados que muestran icono.
- Cada bitmap se normaliza al cargarlo: se recorta el margen
  transparente, el dibujo real se escala sin deformar a un cuadrado
  comun de 160 con el mismo aire de 8 a izquierda, derecha, arriba y
  abajo, centrado horizontal y verticalmente. Mismo tamano visual en
  el mismo contorno, sin salirse, sin recortar el logo y sin quedar
  diminuto en una esquina.
- Padding proporcional al contorno en IconoOficial50, IconoActivo24
  e IconoVolumen22.
- Sin siglas como icono, ni mientras carga ni como definitivo:
  fuera S&P y MXN en IconoOficial50, fuera simbolo.take(3) en
  IconoActivo24 e IconoVolumen22 (que ahora carga el icono
  original) y fuera las siglas en notificaciones. Sin logo oficial
  posible, marca vectorial honesta sin letras.
- Cache de iconos nueva iconos255 para no reutilizar bitmaps sin
  normalizar.
- Version 1.14.19-fase255, versionCode 256.
