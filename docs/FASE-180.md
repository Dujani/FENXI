# FĒNXĪ fase 180 — Botones 40 % menos y dato real

Versión 1.8.4 Alfa, versionCode 181, rama
`fase180-botones-dato-real` desde la fase 179.

## 1. Alto y ancho 40 % menos

MÁX 24 H, MÍN 24 H, VOLUMEN y VARIACIÓN 1 H con
alto y ancho 40 % menos: cada botón 30 % del ancho
de la fila en vez de 50 %, altura base 33.6 en vez
de 56, rellenos 6.6/7.8 en vez de 11/13, letra
ajustada al nuevo tamaño sin cortarse, diseño
industrial placas, relieve y colores de siempre.

## 2. Dato real o motivo exacto

Los cuatro botones calculan de las velas reales de
15 minutos de las últimas 24 horas descargadas al
momento (máximo, mínimo, volumen última hora
contra media previa y variación 1 h), no solo de
la cotización guardada que en activos no seguidos
dejaba SIN DATO. Mientras descarga dice CARGANDO;
si la fuente no responde, FUENTE NO RESPONDIÓ; si
no da volumen, FUENTE SIN VOLUMEN. Nunca SIN DATO
genérico ni dato inventado.

## 3. Cierre de la fase

Rama propia tras la fase 179 publicada, pruebas
Fase180, compilación y pruebas en CI, firma en
Termux sin leer ni mostrar la contraseña,
publicación automática Latest con el commit junto,
APK entregada y nada instalado por Muse. Pendiente
la comprobación de Dujani en su RedMagic. Nunca
`emulator-5554`.
