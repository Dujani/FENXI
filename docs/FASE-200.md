# Fase 200 — limpiar y organizar el código (2026-12-27)

Skill limpiar_organizar_codigo, autorizada pese al aviso
de seguridad. Tanda segura verificable; diseño y
comportamiento intactos, nada instalado.

## Inventario antes de tocar
- app/src: 442 archivos, 387 Kotlin (187 producción,
  200 pruebas), 195 con nombre de fase (191 pruebas).
- Producción por paquete: diseno 44, analisis 18,
  graficas 15, pantallas 15, ia 12, noticias 12,
  trading 12, alertas 10, ajustes 9, actualizacion 8,
  radar 7, mercados 4, seguridad 4, ballenas 3,
  datos 3, nucleo 3, apis 2, senales 2, servidor 2,
  compartir 1, raíz 1 (MainActivity).
- Gigantes: BaseDatosLocal 2.625 líneas, MainActivity
  2.580, PantallasPrincipales 2.498, SecCongreso155
  1.991, Carinosa104 1.853.
- Duplicados: 0 archivos idénticos; 219 líneas largas
  repetidas (placas/filas Compose ×10, preferencias
  ×8); 51 archivos de producción con sufijo numérico;
  102 definiciones sin uso fuera de su archivo (muchas
  son tipos internos de su propio archivo o lógica
  oculta de fases 195/196: no se borran sin prueba).
- Versión en pruebas: 204 literales en 103 archivos.

## Qué salió, qué se movió, dónde quedó
1. graficas/Fase197.kt → graficas/IdentidadSerieGrafica.kt
   (object IdentidadSerieGrafica), referencias actualizadas.
2. graficas/Fase199.kt → graficas/LibroCompatibleGrafica.kt
   (object LibroCompatibleGrafica).
3. trading/Fase192.kt → trading/VelasActivoAbierto.kt
   (object VelasActivoAbierto).
4. trading/Fase196.kt → trading/CalendarioFundamental.kt
   (object CalendarioFundamental).
5. datos/BaseDatosLocal.kt (2.625) partido por función:
   BaseDatosLocal.kt 774 (entidades, DAO, base Room),
   AjustesRepo.kt 355 (Ajustes + AjustesRepo DataStore),
   RedDescargas.kt 1.618 (ResultadoRed + object Red).
   Pruebas que leían la parte de red apuntan a
   RedDescargas.kt (Fase92/93/96/117/119/123/181/191/
   194/197). Mismo paquete, misma lógica.
6. Versión de pruebas en una sola fuente:
   test VersionActual.kt; 103 archivos ya no llevan el
   literal, cada fase se cambia en un solo sitio.

## Qué no se tocó y por qué (siguientes tandas)
- PantallasPrincipales/MainActivity sin partir: 39 y 9
  pruebas leen su texto por pantalla; partirlos exige
  migrar esas lecturas pantalla por pantalla.
- 47 archivos con sufijo numérico restantes y líneas
  Compose repetidas: renombrarlos/fusionarlos en masa
  arriesga referencias de texto de las pruebas; tanda
  por paquete con CI verde entre cada una.
- 102 definiciones sin uso externo: auditar una por una
  (tipos internos, ocultos 195/196, servicios Android
  declarados en manifiesto) antes de borrar ninguna.
- Diseño industrial, icono, nombre, paquete, firma,
  actualización, donaciones e identificación cifradas,
  motores y datos reales: intactos.

Versión 1.10.4-fase200, versionCode 201. Nada instalado.
Pendiente comprobación de Dujani en su RedMagic: la app
se ve y funciona como la 1.10.3, ninguna función perdida.
