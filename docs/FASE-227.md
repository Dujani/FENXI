# FĒNXĪ fase 227 — iconos originales todo el mercado

Rama fase227-iconos-originales, versión 1.13.1-fase227,
versionCode 228, sobre v1.13.0 publicada.

Todo mercado que aparece en la aplicación (Inicio,
Noticias, Mercados, Secciones, radar, señal destacada,
detalle, alertas) carga su icono/logo original dentro
del contorno, completo sin recorte ni deformación
(ContentScale.Fit con margen), nada de letras como
siglas mientras carga ni cuando el logo existe.

Fuentes públicas por catálogo: Parqet/Elbstream por
símbolo (acciones, ETF, cripto, divisas, materias
primas), CoinCap (cripto), Financial Modeling Prep
(acciones/ETF) y flagcdn (banderas de divisas).
Caché en memoria y disco (filesDir/iconos227): cada
icono se descarga una vez, sin parpadeo en listas ni
en el radar de 100.

Sin logo de empresa posible (WTI gota, índices,
Au/Ag químicos, bonos por plazo) se conserva la marca
vectorial ya dibujada, sin siglas inventadas. Si las
tres fuentes fallan para un símbolo, respaldo honesto
con la marca anterior y motivo: fuente no respondió.

ZEN, DASH y demás de las capturas de Binance quedan
con URL de icono original en la cadena de fuentes.
