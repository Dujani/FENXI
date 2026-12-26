# FĒNXĪ fase 182 — Más Rust rápido

Versión 1.8.6 Alfa, versionCode 183, rama
`fase182-mas-rust` desde la fase 181 publicada.

## Qué se cambió a Rust aparte de lo ya cambiado

Ya estaba en Rust: algoritmos de mercado y noticias,
correlación, EMA, RSI, SMA, MACD, ATR, Bandas de
Bollinger, VWAP, puntuación Z de vigilancia y filtrado
y normalización de noticias.

En esta fase se movieron a Rust, por ser cálculos puros
seguros sin pantalla ni Android, con la misma
matemática, pruebas en Rust y en Kotlin, y respaldo
Kotlin si la librería nativa no carga:

1. Indicadores restantes: estocástico %K/%D, OBV, MFI,
   CCI y Williams %R sobre velas reales.
2. Consenso y familias: promedio ponderado; la
   puntuación de cada familia en Familias157 ya lo usa
   con pesos iguales, misma media que antes.
3. ANACRONÍA y máquina del tiempo: esperanza y R de la
   operación (probabilidad, ganancia y pérdida).
4. Aprendizaje: voto KNN ponderado por distancia y
   error de calibración ECE por tramos.
5. Impacto de noticias: impacto vivo con la misma
   resta por antigüedad y la misma confirmación
   reciente de la fase 172; impactoVivo172 ya lo usa.
6. Miedo/codicia cálculo propio: promedio ponderado de
   componentes disponible en el mismo motor.
7. Ballenas: puntuación logarítmica frente a umbral.
8. Ordenamiento y filtrado de mercado: índices de
   mayor a menor, NaN al final, estable en empates.
9. Compresión de velas OHLCV por factor entero.
10. Caché de cálculo: hash FNV-1a de la clave.

## Qué no se mueve a Rust y por qué

Pantalla y diseño industrial, red y fuentes externas,
base de datos Room, claves cifradas con Android
Keystore, notificaciones y segundo plano, lector QR y
cámara, modelos locales MLC/TVM con su librería propia,
Firebase y actualización de la aplicación: dependen de
Android o de la pantalla y moverlos pondría en riesgo
funciones que ya trabajan. Siguen en Kotlin intactos.
La red sigue mandando en la carga de datos; Rust
acelera el cálculo pesado, no la descarga.

## Cierre de la fase

Rama propia tras la fase 181 publicada, pruebas
Fase182 y pruebas Rust, compilación y pruebas en CI,
firma en Termux sin leer ni mostrar la contraseña,
publicación automática Latest con el commit junto, APK
entregada y nada instalado por Muse. Pendiente la
comprobación de Dujani en su RedMagic. Nunca
`emulator-5554`.
