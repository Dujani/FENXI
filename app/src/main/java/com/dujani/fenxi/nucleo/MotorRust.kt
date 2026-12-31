// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.nucleo

import kotlin.math.sqrt
import com.dujani.fenxi.analisis.mediaDesviacion
import com.dujani.fenxi.analisis.puntuacionZ
import com.dujani.fenxi.ia.ema
import com.dujani.fenxi.ia.rsi
import com.dujani.fenxi.ia.serieEma
import com.dujani.fenxi.noticias.contieneAlguna
import com.dujani.fenxi.noticias.sinAcentos

/**
 * Fase 115: nucleo Rust por dentro, puntos 1 a 4 aprobados por
 * Dujani (algoritmos, calculos/senales/riesgo, filtrado de
 * noticias y vigilancia/alertas), sin cambiar pantalla, diseno,
 * apartados ni informacion. La libreria nativa libfenxi_rust.so
 * se compila en CI desde rust/fenxi-core para ARM64 y x86_64.
 * Si la libreria no carga (pruebas en JVM, arquitectura sin
 * .so), se usa el respaldo Kotlin con la misma matematica y
 * las mismas reglas: sin dato suficiente, null declarado,
 * nunca un numero inventado.
 */
object MotorRust115 {
    val rustActivo: Boolean = try {
        System.loadLibrary("fenxi_rust")
        true
    } catch (_: Throwable) {
        false
    }

    private external fun mediaDesviacionRust(
        valores: DoubleArray): DoubleArray
    private external fun correlacionRust(
        a: DoubleArray, b: DoubleArray): Double
    private external fun serieEmaRust(
        cierres: DoubleArray, periodo: Int): DoubleArray
    private external fun rsiRust(
        cierres: DoubleArray, periodo: Int): Double
    private external fun puntuacionZRust(
        historial: DoubleArray, actual: Double): Double
    private external fun contienePalabraRust(
        texto: String, palabrasUnidas: String): Boolean
    private external fun sinAcentosRust(texto: String): String
    private external fun smaRust(
        cierres: DoubleArray, periodo: Int): Double
    private external fun macdRust(
        cierres: DoubleArray): DoubleArray
    private external fun atrRust(maximos: DoubleArray,
        minimos: DoubleArray, cierres: DoubleArray,
        periodo: Int): Double
    private external fun bollingerRust(cierres: DoubleArray,
        periodo: Int, desviaciones: Double): DoubleArray
    private external fun vwapRust(maximos: DoubleArray,
        minimos: DoubleArray, cierres: DoubleArray,
        volumenes: DoubleArray): Double

    private external fun estocasticoRust(a: DoubleArray,
        b: DoubleArray, c: DoubleArray, p: Int,
        s: Int): DoubleArray
    private external fun obvRust(c: DoubleArray,
        v: DoubleArray): Double
    private external fun mfiRust(a: DoubleArray,
        b: DoubleArray, c: DoubleArray, v: DoubleArray,
        p: Int): Double
    private external fun cciRust(a: DoubleArray,
        b: DoubleArray, c: DoubleArray, p: Int): Double
    private external fun williamsRust(a: DoubleArray,
        b: DoubleArray, c: DoubleArray, p: Int): Double
    private external fun promedioPonderadoRust(
        v: DoubleArray, p: DoubleArray): Double
    private external fun esperanzaRRust(p: Double,
        g: Double, pe: Double): DoubleArray
    private external fun knnVotoRust(d: DoubleArray,
        e: DoubleArray, k: Int): Double
    private external fun calibracionEceRust(
        p: DoubleArray, r: DoubleArray, t: Int): Double
    private external fun impactoVivoRust(base: Double,
        edad: Double, variacion: Double,
        volumen: Double): Double
    private external fun ballenaPuntuacionRust(
        monto: Double, umbral: Double): Double
    private external fun ordenarIndicesRust(
        v: DoubleArray): DoubleArray
    private external fun comprimirVelasRust(
        a: DoubleArray, b: DoubleArray, c: DoubleArray,
        d: DoubleArray, e: DoubleArray,
        f: Int): DoubleArray
    private external fun claveCacheHashRust(
        texto: String): Double

    /** Punto 1: media y desviacion poblacional de una serie. */
    fun mediaDesviacion(valores: List<Double>): Pair<Double, Double> {
        if (rustActivo) {
            val r = mediaDesviacionRust(valores.toDoubleArray())
            return r[0] to r[1]
        }
        if (valores.isEmpty()) return 0.0 to 0.0
        val media = valores.average()
        if (valores.size < 2) return media to 0.0
        val desv = sqrt(valores.sumOf {
            (it - media) * (it - media) } / valores.size)
        return media to desv
    }

    fun media(valores: List<Double>): Double =
        mediaDesviacion(valores).first

    fun desviacion(valores: List<Double>): Double =
        mediaDesviacion(valores).second

    /** Punto 2: correlacion Pearson, null sin dato suficiente. */
    fun correlacion(a: List<Double>, b: List<Double>): Double? {
        if (rustActivo) {
            val r = correlacionRust(
                a.toDoubleArray(), b.toDoubleArray())
            return if (r.isNaN()) null else r
        }
        val n = minOf(a.size, b.size)
        if (n < 20) return null
        val x = a.takeLast(n); val y = b.takeLast(n)
        val mx = x.average(); val my = y.average()
        val num = x.indices.sumOf { (x[it] - mx) * (y[it] - my) }
        val den = sqrt(x.sumOf { (it - mx) * (it - mx) } *
            y.sumOf { (it - my) * (it - my) })
        return if (den == 0.0) null else num / den
    }

    /** Punto 2: serie EMA completa, semilla SMA del periodo. */
    fun serieEma(cierres: List<Double>, periodo: Int): List<Double> {
        if (rustActivo) return serieEmaRust(
            cierres.toDoubleArray(), periodo).toList()
        if (cierres.size < periodo || periodo <= 0) return emptyList()
        val k = 2.0 / (periodo + 1)
        var ema = cierres.take(periodo).average()
        val salida = ArrayList<Double>(cierres.size - periodo + 1)
        salida += ema
        for (i in periodo until cierres.size) {
            ema = cierres[i] * k + ema * (1 - k)
            salida += ema
        }
        return salida
    }

    /** Punto 2: RSI de Wilder, null sin muestras suficientes. */
    fun rsi(cierres: List<Double>, periodo: Int = 14): Double? {
        if (rustActivo) {
            val r = rsiRust(cierres.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        if (cierres.size < periodo + 1 || periodo <= 0) return null
        var ganancia = 0.0
        var perdida = 0.0
        for (i in 1..periodo) {
            val cambio = cierres[i] - cierres[i - 1]
            if (cambio >= 0) ganancia += cambio else perdida -= cambio
        }
        ganancia /= periodo
        perdida /= periodo
        for (i in periodo + 1 until cierres.size) {
            val cambio = cierres[i] - cierres[i - 1]
            ganancia = (ganancia * (periodo - 1) +
                maxOf(cambio, 0.0)) / periodo
            perdida = (perdida * (periodo - 1) +
                maxOf(-cambio, 0.0)) / periodo
        }
        if (perdida == 0.0)
            return if (ganancia == 0.0) 50.0 else 100.0
        val rs = ganancia / perdida
        return 100.0 - 100.0 / (1.0 + rs)
    }

    /** Punto 4: puntuacion Z de vigilancia, null sin historial. */
    fun puntuacionZ(historial: List<Double>, actual: Double): Double? {
        if (rustActivo) {
            val r = puntuacionZRust(historial.toDoubleArray(), actual)
            return if (r.isNaN()) null else r
        }
        if (historial.size < 5) return null
        val media = historial.average()
        val desv = sqrt(historial.sumOf {
            (it - media) * (it - media) } / historial.size)
        if (desv <= 0.0 || desv.isNaN()) return null
        return (actual - media) / desv
    }

    /**
     * Punto 3: palabra con frontera [a-z0-9] en texto ya
     * normalizado, igual que el regex anterior de relevancia.
     */
    fun contienePalabra(texto: String, palabras: List<String>): Boolean {
        if (rustActivo) return contienePalabraRust(
            texto, palabras.joinToString("\n"))
        // Fase 116: respaldo sin compilar patrones.
        return Patrones116.contieneAlguna(texto, palabras)
    }

    // Fase 177: apartados ya implementados movidos a
    // Rust por ser calculos puros seguros (SMA, MACD,
    // ATR, Bandas de Bollinger y VWAP), misma matematica
    // y respaldo Kotlin si la libreria no carga; sin
    // dato suficiente, null declarado, sin inventar.

    /** SMA de los ultimos [periodo] cierres, en Rust. */
    fun sma177(cierres: List<Double>, periodo: Int): Double? {
        if (rustActivo) {
            val r = smaRust(cierres.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        if (cierres.size < periodo || periodo <= 0) return null
        return cierres.takeLast(periodo).average()
    }

    /** MACD 12/26/9: linea, senal e histograma, en Rust. */
    fun macd177(cierres: List<Double>): DoubleArray? {
        if (rustActivo) {
            val r = macdRust(cierres.toDoubleArray())
            return if (r.size == 3 && !r[0].isNaN()) r else null
        }
        val rapida = serieEma(cierres, 12)
        val lenta = serieEma(cierres, 26)
        if (rapida.isEmpty() || lenta.isEmpty()) return null
        val desfase = rapida.size - lenta.size
        val lineaSerie = lenta.indices.map {
            rapida[it + desfase] - lenta[it] }
        val senal = serieEma(lineaSerie, 9).lastOrNull()
            ?: return null
        val linea = lineaSerie.last()
        return doubleArrayOf(linea, senal, linea - senal)
    }

    /** ATR de Wilder sobre velas reales, en Rust. */
    fun atr177(maximos: List<Double>, minimos: List<Double>,
               cierres: List<Double>, periodo: Int): Double? {
        if (rustActivo) {
            val r = atrRust(maximos.toDoubleArray(),
                minimos.toDoubleArray(),
                cierres.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        if (cierres.size < periodo + 1 || periodo <= 0)
            return null
        fun rango(i: Int): Double {
            val prev = cierres[i - 1]
            return maxOf(maximos[i] - minimos[i],
                maxOf(kotlin.math.abs(maximos[i] - prev),
                    kotlin.math.abs(minimos[i] - prev)))
        }
        var atr = (1..periodo).sumOf { rango(it) } / periodo
        for (i in periodo + 1 until cierres.size)
            atr = (atr * (periodo - 1) + rango(i)) / periodo
        return atr
    }

    /** Bollinger: superior, media, inferior, posicion %. */
    fun bollinger177(cierres: List<Double>, periodo: Int,
                     desviaciones: Double): DoubleArray? {
        if (rustActivo) {
            val r = bollingerRust(cierres.toDoubleArray(),
                periodo, desviaciones)
            return if (r.size == 4 && !r[0].isNaN()) r else null
        }
        if (cierres.size < periodo || periodo <= 0) return null
        val tramo = cierres.takeLast(periodo)
        val media = tramo.average()
        val sd = sqrt(tramo.sumOf {
            (it - media) * (it - media) } / periodo)
        val superior = media + desviaciones * sd
        val inferior = media - desviaciones * sd
        val posicion = if (superior > inferior)
            (cierres.last() - inferior) /
                (superior - inferior) * 100 else 50.0
        return doubleArrayOf(superior, media, inferior,
            posicion)
    }

    /** VWAP con volumen real por vela, en Rust. */
    fun vwap177(maximos: List<Double>, minimos: List<Double>,
                cierres: List<Double>,
                volumenes: List<Double>): Double? {
        if (rustActivo) {
            val r = vwapRust(maximos.toDoubleArray(),
                minimos.toDoubleArray(),
                cierres.toDoubleArray(),
                volumenes.toDoubleArray())
            return if (r.isNaN()) null else r
        }
        var suma = 0.0; var total = 0.0
        for (i in cierres.indices) {
            if (volumenes.getOrElse(i) { 0.0 } > 0) {
                suma += (maximos[i] + minimos[i] +
                    cierres[i]) / 3 * volumenes[i]
                total += volumenes[i]
            }
        }
        return if (total <= 0) null else suma / total
    }

    /** Punto 3: minusculas sin acentos para noticias, en Rust. */
    fun sinAcentos(texto: String): String {
        if (rustActivo) return sinAcentosRust(texto)
        return java.text.Normalizer.normalize(
            texto.lowercase(java.util.Locale.ROOT),
            java.text.Normalizer.Form.NFD)
            .replace(Patrones116.marcasMn, "")
    }

    // Fase 182: mas calculos puros en Rust (indicadores
    // restantes, consenso/familias, ANACRONIA/maquina
    // del tiempo, aprendizaje KNN/calibracion, impacto
    // noticias, miedo/codicia propio, ballenas,
    // ordenamiento/filtrado mercado, compresion de
    // velas y hash de clave de cache), misma matematica
    // y respaldo Kotlin si la libreria no carga.

    fun estocastico182(maximos: List<Double>,
            minimos: List<Double>, cierres: List<Double>,
            periodo: Int = 14,
            suavizado: Int = 3): DoubleArray? {
        if (rustActivo) {
            val r = estocasticoRust(maximos.toDoubleArray(),
                minimos.toDoubleArray(),
                cierres.toDoubleArray(), periodo, suavizado)
            return if (r.size == 2 && !r[0].isNaN()) r
                else null
        }
        val n = minOf(cierres.size, maximos.size,
            minimos.size)
        if (periodo <= 0 || suavizado <= 0 ||
            n < periodo + suavizado - 1) return null
        val ks = (periodo - 1 until n).map { fin ->
            val ini = fin + 1 - periodo
            val alto = maximos.subList(ini, fin + 1).max()
            val bajo = minimos.subList(ini, fin + 1).min()
            if (alto > bajo) (cierres[fin] - bajo) /
                (alto - bajo) * 100 else 50.0 }
        return doubleArrayOf(ks.last(),
            ks.takeLast(suavizado).average())
    }

    fun obv182(cierres: List<Double>,
            volumenes: List<Double>): Double? {
        if (rustActivo) {
            val r = obvRust(cierres.toDoubleArray(),
                volumenes.toDoubleArray())
            return if (r.isNaN()) null else r
        }
        val n = minOf(cierres.size, volumenes.size)
        if (n < 2) return null
        var total = 0.0
        for (i in 1 until n) {
            if (cierres[i] > cierres[i - 1])
                total += volumenes[i]
            else if (cierres[i] < cierres[i - 1])
                total -= volumenes[i]
        }
        return total
    }

    fun mfi182(maximos: List<Double>,
            minimos: List<Double>, cierres: List<Double>,
            volumenes: List<Double>,
            periodo: Int = 14): Double? {
        if (rustActivo) {
            val r = mfiRust(maximos.toDoubleArray(),
                minimos.toDoubleArray(),
                cierres.toDoubleArray(),
                volumenes.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        val n = minOf(cierres.size, maximos.size,
            minimos.size, volumenes.size)
        if (periodo <= 0 || n < periodo + 1) return null
        fun tipico(i: Int) =
            (maximos[i] + minimos[i] + cierres[i]) / 3
        var positivo = 0.0; var negativo = 0.0
        for (i in n - periodo until n) {
            val flujo = tipico(i) * volumenes[i]
            if (tipico(i) > tipico(i - 1)) positivo += flujo
            else if (tipico(i) < tipico(i - 1))
                negativo += flujo
        }
        if (negativo == 0.0)
            return if (positivo == 0.0) 50.0 else 100.0
        return 100 - 100 / (1 + positivo / negativo)
    }

    fun cci182(maximos: List<Double>,
            minimos: List<Double>, cierres: List<Double>,
            periodo: Int = 20): Double? {
        if (rustActivo) {
            val r = cciRust(maximos.toDoubleArray(),
                minimos.toDoubleArray(),
                cierres.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        val n = minOf(cierres.size, maximos.size,
            minimos.size)
        if (periodo <= 0 || n < periodo) return null
        val tipicos = (n - periodo until n).map {
            (maximos[it] + minimos[it] + cierres[it]) / 3 }
        val media = tipicos.average()
        val desv = tipicos.sumOf {
            kotlin.math.abs(it - media) } / periodo
        if (desv == 0.0) return 0.0
        return (tipicos.last() - media) / (0.015 * desv)
    }

    fun williams182(maximos: List<Double>,
            minimos: List<Double>, cierres: List<Double>,
            periodo: Int = 14): Double? {
        if (rustActivo) {
            val r = williamsRust(maximos.toDoubleArray(),
                minimos.toDoubleArray(),
                cierres.toDoubleArray(), periodo)
            return if (r.isNaN()) null else r
        }
        val n = minOf(cierres.size, maximos.size,
            minimos.size)
        if (periodo <= 0 || n < periodo) return null
        val alto = maximos.subList(n - periodo, n).max()
        val bajo = minimos.subList(n - periodo, n).min()
        if (alto <= bajo) return -50.0
        return (alto - cierres[n - 1]) / (alto - bajo) * -100
    }

    /** Consenso/familias/miedo propio: promedio ponderado. */
    fun promedioPonderado182(valores: List<Double>,
            pesos: List<Double>): Double? {
        if (rustActivo) {
            val r = promedioPonderadoRust(
                valores.toDoubleArray(), pesos.toDoubleArray())
            return if (r.isNaN()) null else r
        }
        var suma = 0.0; var total = 0.0
        for (i in 0 until minOf(valores.size, pesos.size)) {
            if (pesos[i] > 0 && valores[i].isFinite()) {
                suma += valores[i] * pesos[i]
                total += pesos[i]
            }
        }
        return if (total <= 0) null else suma / total
    }

    /** ANACRONIA: esperanza y R de la operacion. */
    fun esperanzaR182(probabilidad: Double,
            ganancia: Double, perdida: Double): DoubleArray? {
        if (rustActivo) {
            val r = esperanzaRRust(probabilidad, ganancia,
                perdida)
            return if (r.size == 2 && !r[0].isNaN()) r
                else null
        }
        if (probabilidad !in 0.0..1.0 || perdida <= 0)
            return null
        return doubleArrayOf(probabilidad * ganancia -
            (1 - probabilidad) * perdida, ganancia / perdida)
    }

    /** Aprendizaje: voto KNN ponderado 1/(1+distancia). */
    fun knnVoto182(distancias: List<Double>,
            etiquetas: List<Double>, k: Int): Double? {
        if (rustActivo) {
            val r = knnVotoRust(distancias.toDoubleArray(),
                etiquetas.toDoubleArray(), k)
            return if (r.isNaN()) null else r
        }
        val n = minOf(distancias.size, etiquetas.size)
        if (n == 0 || k <= 0) return null
        val pares = (0 until n).map {
            distancias[it] to etiquetas[it] }
            .sortedBy { it.first }.take(minOf(k, n))
        var suma = 0.0; var total = 0.0
        for ((d, e) in pares) {
            val peso = 1 / (1 + kotlin.math.abs(d))
            suma += e * peso; total += peso
        }
        return if (total <= 0) null else suma / total
    }

    /** Aprendizaje: error de calibracion ECE. */
    fun calibracionEce182(predichas: List<Double>,
            reales: List<Double>, tramos: Int = 10): Double? {
        if (rustActivo) {
            val r = calibracionEceRust(
                predichas.toDoubleArray(),
                reales.toDoubleArray(), tramos)
            return if (r.isNaN()) null else r
        }
        val n = minOf(predichas.size, reales.size)
        if (n == 0 || tramos <= 0) return null
        var ece = 0.0
        for (t in 0 until tramos) {
            val ini = t.toDouble() / tramos
            val fin = (t + 1).toDouble() / tramos
            val casos = (0 until n).filter {
                val p = predichas[it].coerceIn(0.0, 1.0)
                p >= ini && (p < fin ||
                    (t == tramos - 1 && p <= fin)) }
            if (casos.isNotEmpty()) ece +=
                casos.size.toDouble() / n *
                kotlin.math.abs(casos.map {
                    predichas[it].coerceIn(0.0, 1.0) }
                    .average() - casos.map {
                    reales[it].coerceIn(0.0, 1.0) }
                    .average())
        }
        return ece
    }

    /** Impacto vivo noticias, misma formula fase 172. */
    fun impactoVivo182(base: Double, edadHoras: Double,
            variacion24h: Double,
            volumenRatio: Double): Double {
        if (rustActivo) return impactoVivoRust(base,
            edadHoras, variacion24h, volumenRatio)
        val edad = if (edadHoras.isNaN() || edadHoras < 0)
            24.0 * 365 else edadHoras
        val resta = when {
            edad <= 2 -> 0.0; edad <= 6 -> 0.6
            edad <= 12 -> 1.4; edad <= 24 -> 2.2
            edad <= 72 -> 3.4; edad <= 168 -> 4.4
            edad <= 720 -> 5.6; else -> 6.8 }
        val confirma = if (edad <= 72)
            minOf(kotlin.math.abs(variacion24h), 10.0) / 20 +
            minOf(maxOf(volumenRatio - 1, 0.0), 2.0) / 4
            else 0.0
        return kotlin.math.round(
            (base - resta + confirma).coerceIn(0.5, 10.0) *
                10) / 10.0
    }

    /** Ballenas: puntuacion logaritmica frente a umbral. */
    fun ballenaPuntuacion182(monto: Double,
            umbral: Double): Double? {
        if (rustActivo) {
            val r = ballenaPuntuacionRust(monto, umbral)
            return if (r.isNaN()) null else r
        }
        if (monto <= 0 || umbral <= 0) return null
        return kotlin.math.log10(monto / umbral)
            .coerceIn(-3.0, 3.0)
    }

    /** Ordenamiento mercado: indices mayor a menor. */
    fun ordenarIndices182(valores: List<Double>): List<Int> {
        if (rustActivo) return ordenarIndicesRust(
            valores.toDoubleArray()).map { it.toInt() }
        return valores.indices.sortedWith(
            compareByDescending<Int> {
                if (valores[it].isNaN())
                    Double.NEGATIVE_INFINITY
                else valores[it] }.thenBy { it })
    }

    /** Compresion velas OHLCV aplanada por factor. */
    fun comprimirVelas182(aperturas: List<Double>,
            maximos: List<Double>, minimos: List<Double>,
            cierres: List<Double>, volumenes: List<Double>,
            factor: Int): DoubleArray {
        if (rustActivo) return comprimirVelasRust(
            aperturas.toDoubleArray(), maximos.toDoubleArray(),
            minimos.toDoubleArray(), cierres.toDoubleArray(),
            volumenes.toDoubleArray(), factor)
        val n = listOf(cierres.size, aperturas.size,
            maximos.size, minimos.size,
            volumenes.size).min()
        if (factor <= 0 || n == 0) return DoubleArray(0)
        val salida = ArrayList<Double>()
        var ini = 0
        while (ini < n) {
            val fin = minOf(ini + factor, n)
            salida += aperturas[ini]
            salida += maximos.subList(ini, fin).max()
            salida += minimos.subList(ini, fin).min()
            salida += cierres[fin - 1]
            salida += volumenes.subList(ini, fin).sum()
            ini = fin
        }
        return salida.toDoubleArray()
    }

    /** Hash FNV-1a de clave de cache de calculo. */
    fun claveCacheHash182(texto: String): Double {
        if (rustActivo) return claveCacheHashRust(texto)
        var h = 0xcbf29ce484222325uL
        for (b in texto.encodeToByteArray()) {
            h = h xor b.toUByte().toULong()
            h *= 0x100000001b3uL
        }
        return (h % 9007199254740991uL).toDouble()
    }
}
