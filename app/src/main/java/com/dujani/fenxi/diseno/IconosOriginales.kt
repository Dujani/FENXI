// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as LienzoAndroid
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Fase 227: iconos originales de todo el mercado.
 *  Cadena de fuentes publicas verificadas por catalogo:
 *  Parqet/Elbstream (acciones, ETF, cripto, divisas y
 *  materias primas por simbolo), CoinCap (cripto) y
 *  Financial Modeling Prep (acciones/ETF). Divisas con
 *  bandera original de flagcdn. Cache en memoria y en
 *  disco: cada icono se descarga una vez. */
object IconosOriginales227 {
    private val memoria = ConcurrentHashMap<String, ImageBitmap>()
    // Fase 236: fallo con hora; a los 5 minutos se
    // reintenta, un corte de red no deja siglas
    // para toda la sesion.
    private val fallos = ConcurrentHashMap<String, Long>()

    private val banderas = mapOf(
        "USD" to "us", "EUR" to "eu", "GBP" to "gb",
        "JPY" to "jp", "MXN" to "mx", "CAD" to "ca",
        "AUD" to "au", "CHF" to "ch", "CNY" to "cn",
        "BRL" to "br", "KRW" to "kr", "INR" to "in",
        "NZD" to "nz", "CNY" to "cn", "TRY" to "tr",
        "SGD" to "sg", "HKD" to "hk", "PLN" to "pl",
        "THB" to "th", "IDR" to "id", "PHP" to "ph",
        "CLP" to "cl", "COP" to "co", "PEN" to "pe",
        "ARS" to "ar", "VND" to "vn", "NGN" to "ng",
        "KES" to "ke", "ZAR" to "za")

    // Sin logo de empresa posible: marca vectorial ya
    // dibujada (gota WTI, indices, Au/Ag quimicos).
    private val vectoriales = setOf(
        "WTI", "PETROLEO", "OIL", "NASDAQ", "NDX",
        "SP500", "S&P 500", "DOW", "VIX", "FTSE",
        "NIKKEI", "HANG SENG", "IPC", "ORO", "GOLD",
        "PLATA", "SILVER", "COBRE", "PLATINO", "GAS",
        "MAIZ", "TRIGO", "US10Y", "US5Y", "US30Y", "US3M")

    // Fase 236: nombres completos a simbolo, para
    // que «Bitcoin» no pida un icono inexistente.
    private val alias236 = mapOf(
        "BITCOIN" to "BTC", "ETHEREUM" to "ETH",
        "SOLANA" to "SOL", "STELLAR" to "XLM",
        "HEDERA" to "HBAR", "ZCASH" to "ZEC",
        "TETHER" to "USDT", "CARDANO" to "ADA",
        "DOGECOIN" to "DOGE", "LITECOIN" to "LTC",
        "POLKADOT" to "DOT", "CHAINLINK" to "LINK",
        "AVALANCHE" to "AVAX", "COSMOS" to "ATOM",
        "UNISWAP" to "UNI", "TRON" to "TRX",
        "XXBT" to "BTC", "XBT" to "BTC",
        "XXBTZUSD" to "BTC", "XETHZUSD" to "ETH")

    // Fase 236: criptomonedas conocidas. Para ellas
    // CoinCap va PRIMERO: verificado en vivo el
    // 2026-12-31 que Parqet devuelve para BTC el
    // logo de Grayscale (la «G» que vio Dujani),
    // no el icono oficial de Bitcoin.
    private val cripto236 = setOf(
        "BTC", "ETH", "SOL", "XRP", "XLM", "HBAR",
        "ZEC", "USDT", "USDC", "ADA", "DOGE", "LTC",
        "BNB", "DOT", "LINK", "AVAX", "ATOM", "UNI",
        "NEAR", "ARB", "OP", "SUI", "INJ", "POL",
        "MATIC", "TRX", "TON", "SHIB", "PEPE", "DAI",
        "BCH", "ETC", "FIL", "APT", "ICP", "VET",
        "GRT", "ALGO", "FTM", "SAND", "MANA", "AXS",
        "AAVE", "MKR", "SNX", "CRV", "LDO", "IMX",
        "SEI", "TIA", "WLD", "PYTH", "JUP", "WIF",
        "BONK", "FLOKI", "ENA", "ONDO", "RENDER",
        "FET", "TAO", "KAS", "STX", "THETA", "EOS",
        "XTZ", "FLOW", "CHZ", "MINA", "ROSE", "KAVA")

    fun clave227(simbolo: String): String {
        val limpia = simbolo.uppercase()
            .removeSuffix("/USDT").removeSuffix("/USD")
            .removeSuffix("-USDT").removeSuffix("-USD")
            .substringBefore("·").trim()
        return alias236[limpia] ?: limpia
    }

    fun urls227(simbolo: String): List<String> {
        val clave = clave227(simbolo)
        if (clave.isBlank() || clave in vectoriales) return emptyList()
        val base = clave.substringBefore("/")
        banderas[base]?.let { pais ->
            if (clave.contains("/") || clave.length == 3)
                return listOf(
                    "https://flagcdn.com/w160/$pais.png",
                    "https://assets.parqet.com/logos/symbol/$base?format=png")
        }
        val limpio = clave.replace(".", "-").replace(" ", "")
        val parqet =
            "https://assets.parqet.com/logos/symbol/$limpio?format=png"
        val coincap = "https://assets.coincap.io/assets/icons/" +
            "${limpio.lowercase()}@2x.png"
        val fmp =
            "https://images.financialmodelingprep.com/symbol/$limpio.png"
        // Fase 236: cripto con CoinCap primero (icono
        // oficial de la moneda); acciones/ETF con
        // Parqet primero (logo de la empresa).
        return if (clave in cripto236 ||
            com.dujani.fenxi.mercados.MercadosUnificados248
                .esCriptoListada248(clave))
            listOf(coincap, fmp, parqet)
        else listOf(parqet, coincap, fmp)
    }

    /** Fase 230: comprimir/validar/limpiar cache en
     *  Rust (op 34, respaldo Kotlin); descarga y
     *  decodificacion siguen en Android. Limite 20 MB:
     *  borra invalidos y mas viejos, re-codifica PNG
     *  los grandes si quedan mas pequenos. */
    private fun limpiarCache230(dir: File) {
        runCatching {
            val archivos = dir.listFiles()
                ?.filter { it.isFile } ?: return
            if (archivos.isEmpty()) return
            val datos = DoubleArray(3 + 3 * archivos.size)
            datos[0] = 20_000_000.0
            datos[1] = System.currentTimeMillis() / 1000.0
            datos[2] = archivos.size.toDouble()
            archivos.forEachIndexed { i, a ->
                datos[3 + 3 * i] = a.length().toDouble()
                datos[4 + 3 * i] = a.lastModified() / 1000.0
                datos[5 + 3 * i] =
                    if (a.length() >= 200) 1.0 else 0.0
            }
            val r = com.dujani.fenxi.nucleo.Motor224
                .lote(34, datos)
            if (r.size < 2 * archivos.size + 1) return
            archivos.forEachIndexed { i, a ->
                when (r[i].toInt()) {
                    2 -> a.delete()
                    1 -> {
                        val bmp = BitmapFactory
                            .decodeFile(a.path)
                        if (bmp != null) {
                            val salida = java.io
                                .ByteArrayOutputStream()
                            bmp.compress(
                                android.graphics.Bitmap
                                    .CompressFormat.PNG,
                                100, salida)
                            val bytes = salida.toByteArray()
                            if (bytes.size in 200 until
                                a.length().toInt())
                                a.writeBytes(bytes)
                        }
                    }
                }
            }
        }
    }


    /** Fase 255: icono original centrado y adaptado
     *  al contorno. Recorta el margen transparente,
     *  escala el dibujo real a un cuadrado comun de
     *  160 con el mismo aire (8) a izquierda, derecha,
     *  arriba y abajo, sin deformar ni recortar el
     *  logo: todos ocupan el mismo tamano visual en
     *  el mismo contorno. */
    fun normalizar255(origen: Bitmap): Bitmap {
        val w = origen.width; val h = origen.height
        if (w <= 0 || h <= 0) return origen
        val pixeles = IntArray(w * h)
        origen.getPixels(pixeles, 0, w, 0, 0, w, h)
        var izq = w; var der = -1; var arr = h; var aba = -1
        for (y in 0 until h) for (x in 0 until w) {
            if ((pixeles[y * w + x] ushr 24) > 16) {
                if (x < izq) izq = x
                if (x > der) der = x
                if (y < arr) arr = y
                if (y > aba) aba = y
            }
        }
        if (der < izq || aba < arr) return origen
        val lado = 160; val aire = 8f
        val destino = Bitmap.createBitmap(
            lado, lado, Bitmap.Config.ARGB_8888)
        val anchoUtil = (der - izq + 1).toFloat()
        val altoUtil = (aba - arr + 1).toFloat()
        val escala = minOf(
            (lado - 2 * aire) / anchoUtil,
            (lado - 2 * aire) / altoUtil)
        val dw = anchoUtil * escala; val dh = altoUtil * escala
        val dx = (lado - dw) / 2f; val dy = (lado - dh) / 2f
        LienzoAndroid(destino).drawBitmap(
            origen, Rect(izq, arr, der + 1, aba + 1),
            RectF(dx, dy, dx + dw, dy + dh),
            Paint(Paint.ANTI_ALIAS_FLAG or
                Paint.FILTER_BITMAP_FLAG))
        return destino
    }

    suspend fun cargar227(
        ctx: android.content.Context, simbolo: String): ImageBitmap? {
        val clave = clave227(simbolo)
        memoria[clave]?.let { return it }
        // Fase 248: icono oficial original recortado
        // del ZIP de capturas de Dujani, por puesto
        // 1 a 525, antes que cualquier fuente de red.
        com.dujani.fenxi.mercados.MercadosUnificados248
            .puestoCripto248(clave)?.let { puesto ->
                val deAsset = runCatching {
                    ctx.assets.open(
                        "iconos248/cripto/$puesto.png")
                        .use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
                if (deAsset != null) {
                    val img = normalizar255(deAsset).asImageBitmap()
                    memoria[clave] = img
                    return img
                }
            }
        val falloEn = fallos[clave]
        if (falloEn != null &&
            System.currentTimeMillis() - falloEn < 300_000)
            return null
        val urls = urls227(simbolo)
        if (urls.isEmpty()) return null
        return withContext(Dispatchers.IO) {
            // Fase 236: carpeta nueva; la cache vieja
            // guardaba la «G» de Grayscale como BTC.
            val dir = File(ctx.filesDir, "iconos255").apply { mkdirs() }
            limpiarCache230(dir)
            val archivo = File(dir,
                clave.replace(Regex("[^A-Z0-9]"), "_") + ".png")
            val deDisco = runCatching {
                if (archivo.exists() && archivo.length() > 200)
                    BitmapFactory.decodeFile(archivo.path) else null
            }.getOrNull()
            if (deDisco != null && deDisco.width >= 16) {
                val bmp = normalizar255(deDisco).asImageBitmap()
                memoria[clave] = bmp
                return@withContext bmp
            }
            for (url in urls) {
                val bytes = runCatching {
                    val con = URL(url).openConnection()
                        as HttpURLConnection
                    con.connectTimeout = 6000
                    con.readTimeout = 6000
                    con.setRequestProperty("User-Agent", "FENXI/1.13.7")
                    if (con.responseCode != 200) null
                    else con.inputStream.use { it.readBytes() }
                }.getOrNull() ?: continue
                if (bytes.size < 200) continue
                val bmp = BitmapFactory.decodeByteArray(
                    bytes, 0, bytes.size) ?: continue
                if (!com.dujani.fenxi.nucleo.Motor224
                    .iconoValido229(bmp.width, bmp.height,
                        bytes.size)) continue
                runCatching { archivo.writeBytes(bytes) }
                val img = normalizar255(bmp).asImageBitmap()
                memoria[clave] = img
                return@withContext img
            }
            fallos[clave] = System.currentTimeMillis()
            null
        }
    }
}

/** Estado del icono original: null cargando/fallo,
 *  segundo valor true si ya fallo (respaldo honesto). */
@Composable
fun recordarIconoOriginal227(
    simbolo: String): Pair<ImageBitmap?, Boolean> {
    val ctx = LocalContext.current
    var bmp by remember(simbolo) { mutableStateOf<ImageBitmap?>(null) }
    var fallo by remember(simbolo) { mutableStateOf(false) }
    LaunchedEffect(simbolo) {
        val img = IconosOriginales227.cargar227(ctx, simbolo)
        if (img != null) bmp = img else fallo = true
    }
    return bmp to fallo
}
