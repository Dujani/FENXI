// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import android.graphics.BitmapFactory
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
    private val fallos = ConcurrentHashMap.newKeySet<String>()

    private val banderas = mapOf(
        "USD" to "us", "EUR" to "eu", "GBP" to "gb",
        "JPY" to "jp", "MXN" to "mx", "CAD" to "ca",
        "AUD" to "au", "CHF" to "ch", "CNY" to "cn",
        "BRL" to "br", "KRW" to "kr", "INR" to "in")

    // Sin logo de empresa posible: marca vectorial ya
    // dibujada (gota WTI, indices, Au/Ag quimicos).
    private val vectoriales = setOf(
        "WTI", "PETROLEO", "OIL", "NASDAQ", "NDX",
        "SP500", "S&P 500", "DOW", "VIX", "FTSE",
        "NIKKEI", "HANG SENG", "IPC", "ORO", "GOLD",
        "PLATA", "SILVER", "COBRE", "PLATINO", "GAS",
        "MAIZ", "TRIGO", "US10Y", "US5Y", "US30Y", "US3M")

    fun clave227(simbolo: String): String = simbolo.uppercase()
        .removeSuffix("/USDT").removeSuffix("/USD")
        .removeSuffix("-USDT").removeSuffix("-USD")
        .substringBefore("·").trim()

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
        return listOf(
            "https://assets.parqet.com/logos/symbol/$limpio?format=png",
            "https://assets.coincap.io/assets/icons/" +
                "${limpio.lowercase()}@2x.png",
            "https://images.financialmodelingprep.com/symbol/$limpio.png")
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

    suspend fun cargar227(
        ctx: android.content.Context, simbolo: String): ImageBitmap? {
        val clave = clave227(simbolo)
        memoria[clave]?.let { return it }
        if (clave in fallos) return null
        val urls = urls227(simbolo)
        if (urls.isEmpty()) return null
        return withContext(Dispatchers.IO) {
            val dir = File(ctx.filesDir, "iconos227").apply { mkdirs() }
            limpiarCache230(dir)
            val archivo = File(dir,
                clave.replace(Regex("[^A-Z0-9]"), "_") + ".png")
            val deDisco = runCatching {
                if (archivo.exists() && archivo.length() > 200)
                    BitmapFactory.decodeFile(archivo.path) else null
            }.getOrNull()
            if (deDisco != null && deDisco.width >= 16) {
                val bmp = deDisco.asImageBitmap()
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
                val img = bmp.asImageBitmap()
                memoria[clave] = img
                return@withContext img
            }
            fallos.add(clave)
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
