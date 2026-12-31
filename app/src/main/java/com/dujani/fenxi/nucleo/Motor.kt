// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.nucleo

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sign
import kotlin.math.sqrt
import com.dujani.fenxi.noticias.sinAcentos

/**
 * Fase 224: calculos puros en lote en Rust
 * (rust/fenxi-core/src/fase224.rs) con respaldo Kotlin
 * de la misma matematica. Una sola llamada JNI por
 * lote con arreglos; si la libreria no carga o Rust
 * devuelve invalido/vacio habiendo respaldo, se usa
 * Kotlin sin fingir que Rust se uso. Sin cambiar
 * diseno ni informacion: Android descarga y dibuja,
 * aqui solo se calcula.
 *
 * Operaciones: 1 libro/mapa calor, 2 ichimoku/
 * fibonacci/pivotes/soportes/canal, 3 patrones/ICT,
 * 4 escaner, 5 backtest/Monte Carlo, 6 decision papel,
 * 7 ticket/riesgo, 8 ANACRONIA, 9 intermercado,
 * 10 anomalias/derivados, 11 ballenas, 12 relevancia
 * noticias, 13 SEC/Congreso, 14 aprendizaje,
 * 15 consenso, 16 buscador (texto), 17 LTTB grafica,
 * 18 normalizacion velas, 19 compresion serie,
 * 20 alertas lote, 21 portafolio, 22 miedo/codicia
 * propio, 23 descompresion, 24 impacto vivo continuo.
 */
object Motor224 {

    val rustActivo: Boolean = MotorRust115.rustActivo

    private external fun lote224Rust(op: Int,
        datos: DoubleArray): DoubleArray
    private external fun texto224Rust(op: Int,
        textos: Array<String>): DoubleArray

    /** Lote numerico con respaldo y validacion. */
    fun lote(op: Int, datos: DoubleArray): DoubleArray {
        if (rustActivo) {
            val r = runCatching { lote224Rust(op, datos) }
                .getOrNull()
            if (r != null && r.isNotEmpty() &&
                r.all { it.isFinite() }) return r
        }
        return respaldo(op, datos)
    }

    /** Lote de texto (buscador/similitud) con respaldo. */
    fun texto(op: Int, textos: Array<String>): DoubleArray {
        if (textos.size < 2) return DoubleArray(0)
        if (rustActivo) {
            val r = runCatching { texto224Rust(op, textos) }
                .getOrNull()
            if (r != null && r.size == textos.size - 1 &&
                r.all { it.isFinite() }) return r
        }
        return respaldoTexto(op, textos)
    }


    /** Fase 229: indices radar100 por |variacion| en
     *  Rust (op 25) con respaldo Kotlin identico. */
    fun radar100229(variaciones: List<Double>): List<Int> {
        if (variaciones.isEmpty()) return emptyList()
        val datos = DoubleArray(1 + variaciones.size)
        datos[0] = variaciones.size.toDouble()
        variaciones.forEachIndexed { i, v -> datos[1 + i] = v }
        val r = lote(25, datos)
        if (r.size < 3) return variaciones.indices
            .sortedByDescending { abs(variaciones[it]) }
            .take(100)
        val na = r[0].toInt(); val nb = r[1 + na].toInt()
        val nr = r[2 + na + nb].toInt()
        val idx = (0 until nr).map { r[3 + na + nb + it].toInt() }
        return if (idx.all { it in variaciones.indices }) idx
        else variaciones.indices
            .sortedByDescending { abs(variaciones[it]) }
            .take(100)
    }

    /** Fase 229: valida icono en Rust (op 30); descarga
     *  y decodificacion siguen en Android. */
    fun iconoValido229(ancho: Int, alto: Int,
            bytes: Int): Boolean {
        val r = lote(30, doubleArrayOf(0.0, 1.0,
            ancho.toDouble(), alto.toDouble(),
            bytes.toDouble()))
        return r.size >= 2 && r[1] == 1.0
    }

    /** Fase 230: texto en lote ops 31/32 (catalogos
     *  y noticias) en Rust con respaldo identico. */
    fun texto230(op: Int, textos: Array<String>):
            DoubleArray {
        if (textos.isEmpty()) return DoubleArray(0)
        val esperado = if (op == 31) textos.size
            else 3 * textos.size
        if (rustActivo) {
            val r = runCatching { texto224Rust(op, textos) }
                .getOrNull()
            if (r != null && r.size == esperado &&
                r.all { it.isFinite() }) return r
        }
        return respaldoTexto230(op, textos)
    }

    /** Fase 230: representantes tras unir/deduplicar
     *  catalogos siete exchanges (op 31). */
    fun deduplicarCatalogo230(claves: List<String>):
            List<Int> {
        if (claves.isEmpty()) return emptyList()
        val r = texto230(31, claves.toTypedArray())
        val reps = r.map { it.toInt() }
        return if (reps.size == claves.size &&
            reps.all { it in claves.indices }) reps
        else claves.indices.toList()
    }

    // ---------- ayudas ----------
    private fun f(x: Double) = if (x.isFinite()) x else 0.0
    private fun clamp(x: Double, a: Double, b: Double) =
        f(x).coerceIn(a, b)
    private fun media(v: List<Double>) =
        if (v.isEmpty()) 0.0 else v.sumOf { f(it) } / v.size
    private fun desv(v: List<Double>): Double {
        if (v.size < 2) return 0.0
        val m = media(v)
        return sqrt(v.sumOf { (f(it) - m) * (f(it) - m) } / v.size)
    }
    private fun perc(v: List<Double>, p: Double): Double {
        if (v.isEmpty()) return 0.0
        val s = v.map { f(it) }.sorted()
        return s[round((s.size - 1) * clamp(p, 0.0, 1.0)).toInt()]
    }
    private fun corr(a: List<Double>, b: List<Double>): Double {
        val n = min(a.size, b.size)
        if (n < 3) return 0.0
        val x = a.takeLast(n); val y = b.takeLast(n)
        val mx = media(x); val my = media(y)
        val num = x.indices.sumOf { (f(x[it]) - mx) * (f(y[it]) - my) }
        val den = sqrt(x.sumOf { (f(it) - mx) * (f(it) - mx) } *
            y.sumOf { (f(it) - my) * (f(it) - my) })
        return if (den == 0.0) 0.0 else clamp(num / den, -1.0, 1.0)
    }
    private fun at(d: DoubleArray, i: Int) =
        if (i in d.indices) f(d[i]) else 0.0
    private fun cnt(d: DoubleArray, i: Int): Int {
        val v = at(d, i)
        return if (v <= 0) 0 else min(v.toInt(), 100_000)
    }

    /** Respaldo Kotlin: misma matematica que fase224.rs. */
    fun respaldo(op: Int, d: DoubleArray): DoubleArray =
        when (op) {
            1 -> libro(d); 2 -> niveles(d); 3 -> patrones(d)
            4 -> escaner(d); 5 -> backtest(d); 6 -> decision(d)
            7 -> ticket(d); 8 -> anacronia(d)
            9 -> intermercado(d); 10 -> anomalias(d)
            11 -> ballenas(d); 12 -> relevancia(d)
            13 -> sec(d); 14 -> aprendizaje(d)
            15 -> consenso(d); 17 -> lttb(d)
            18 -> normalizar(d); 19 -> comprimir(d)
            20 -> alertas(d); 21 -> portafolio(d)
            22 -> miedo(d); 23 -> descomprimir(d)
            24 -> impactoContinuo(d)
            25 -> catalogos229(d)
            26 -> alertasVencimientos229(d)
            27 -> noticiasOrden229(d)
            28 -> portafolioRiesgo229(d)
            29 -> geometriaGrafica229(d)
            30 -> iconosValidar229(d)
            33 -> geometriaCompleta230(d)
            34 -> cacheIconos230(d)
            35 -> lecturaDatos230(d)
            else -> DoubleArray(0)
        }

    private fun libro(d: DoubleArray): DoubleArray {
        val nb = cnt(d, 1)
        if (nb == 0 || d.size < 2 + 2 * nb + 1) return DoubleArray(0)
        val ns = cnt(d, 2 + 2 * nb)
        if (ns == 0 || d.size < 3 + 2 * nb + 2 * ns) return DoubleArray(0)
        var tb = 0.0; var ts = 0.0
        var pb = 0.0; var qb = -1.0; var ps = 0.0; var qs = -1.0
        val acumB = ArrayList<Double>(); val acumS = ArrayList<Double>()
        for (i in 0 until nb) {
            val p = at(d, 2 + 2 * i); val q = abs(at(d, 3 + 2 * i))
            tb += abs(p) * q
            if (q > qb) { qb = q; pb = p }
            acumB += tb
        }
        for (i in 0 until ns) {
            val p = at(d, 3 + 2 * nb + 2 * i)
            val q = abs(at(d, 4 + 2 * nb + 2 * i))
            ts += abs(p) * q
            if (q > qs) { qs = q; ps = p }
            acumS += ts
        }
        val mejorB = at(d, 2); val mejorS = at(d, 3 + 2 * nb)
        val mid = if (mejorB > 0 && mejorS > 0)
            (mejorB + mejorS) / 2 else at(d, 0)
        val spread = if (mid > 0) abs(mejorS - mejorB) / mid * 100 else 0.0
        val deseq = if (tb + ts > 0) (tb - ts) / (tb + ts) else 0.0
        val liquidez = clamp(log10(tb + ts) / 12.0, 0.0, 1.0)
        return (listOf(deseq, tb, ts, pb, max(qb, 0.0), ps,
            max(qs, 0.0), spread, mid, liquidez) + acumB + acumS)
            .toDoubleArray()
    }

    private fun niveles(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n < 10 || d.size < 1 + 4 * n) return DoubleArray(0)
        val h = (0 until n).map { at(d, 1 + 4 * it + 1) }
        val l = (0 until n).map { at(d, 1 + 4 * it + 2) }
        val c = (0 until n).map { at(d, 1 + 4 * it + 3) }
        fun mid(p: Int): Double {
            val s = max(0, n - p)
            return (h.subList(s, n).max() + l.subList(s, n).min()) / 2
        }
        val tenkan = mid(9); val kijun = mid(26)
        val hi = h.max(); val lo = l.min(); val rango = hi - lo
        val fib = listOf(0.0, 0.236, 0.382, 0.5, 0.618, 0.786, 1.0)
            .map { hi - rango * it }
        val ph = h[n - 1]; val pl = l[n - 1]; val pc = c[n - 1]
        val piv = (ph + pl + pc) / 3; val pr = ph - pl
        var soporte = lo; var resistencia = hi
        val tol = rango * 0.01 + 1e-12
        var mejorS = -1.0; var mejorR = -1.0
        for (i in 0 until n) {
            val cs = l.count { abs(it - l[i]) <= tol }.toDouble()
            if (l[i] < pc && cs > mejorS) { mejorS = cs; soporte = l[i] }
            val cr = h.count { abs(it - h[i]) <= tol }.toDouble()
            if (h[i] > pc && cr > mejorR) { mejorR = cr; resistencia = h[i] }
        }
        val xs = (0 until n).map { it.toDouble() }
        val mx = media(xs); val my = media(c)
        val den = xs.sumOf { (it - mx) * (it - mx) }
        val pendiente = if (den == 0.0) 0.0 else
            xs.indices.sumOf { (xs[it] - mx) * (c[it] - my) } / den
        val centro = my + pendiente * ((n - 1) - mx)
        val residuos = xs.indices.map { c[it] - (my + pendiente * (xs[it] - mx)) }
        val ancho = 2 * desv(residuos)
        val tendencia = if (pc == 0.0) 0.0 else pendiente * n / pc * 100
        return (listOf(tenkan, kijun, (tenkan + kijun) / 2, mid(52),
            c.last()) + fib + listOf(piv, 2 * piv - pl, piv + pr,
            ph + 2 * (piv - pl), 2 * piv - ph, piv - pr,
            pl - 2 * (ph - piv), pc + pr * 1.1 / 12, pc + pr * 1.1 / 6,
            pc - pr * 1.1 / 12, pc - pr * 1.1 / 6, soporte,
            resistencia, pendiente, centro + ancho, centro - ancho,
            tendencia)).toDoubleArray()
    }

    private fun patrones(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n < 5 || d.size < 1 + 4 * n) return DoubleArray(0)
        fun g(i: Int, k: Int) = at(d, 1 + 4 * i + k)
        val o = g(n - 1, 0); val h = g(n - 1, 1)
        val l = g(n - 1, 2); val c = g(n - 1, 3)
        val cuerpo = abs(c - o); val rango = max(h - l, 1e-12)
        val mechaSup = h - max(o, c); val mechaInf = min(o, c) - l
        val po = g(n - 2, 0); val pc = g(n - 2, 3)
        val patron = when {
            cuerpo / rango < 0.1 -> 5.0
            mechaInf > 2 * cuerpo && mechaSup < cuerpo -> 1.0
            mechaSup > 2 * cuerpo && mechaInf < cuerpo -> 2.0
            pc < po && c > o && c >= po && o <= pc -> 3.0
            pc > po && c < o && c <= po && o >= pc -> 4.0
            else -> 0.0
        }
        val hiPrev = (0 until n - 1).maxOf { g(it, 1) }
        val loPrev = (0 until n - 1).minOf { g(it, 2) }
        val bos = if (c > hiPrev) 1.0 else if (c < loPrev) -1.0 else 0.0
        val mitad = n / 2
        val hi1 = (0 until mitad).maxOf { g(it, 1) }
        val lo1 = (0 until mitad).minOf { g(it, 2) }
        val choch = if (bos != 0.0 && ((bos > 0 && c > hi1) ||
            (bos < 0 && c < lo1))) bos else 0.0
        val fvgA = if (n >= 3 && g(n - 1, 2) > g(n - 3, 1))
            g(n - 1, 2) - g(n - 3, 1) else 0.0
        val fvgB = if (n >= 3 && g(n - 1, 1) < g(n - 3, 2))
            g(n - 3, 2) - g(n - 1, 1) else 0.0
        var ob = 0.0
        for (i in n - 2 downTo 0) {
            if ((c > o && g(i, 3) < g(i, 0)) ||
                (c < o && g(i, 3) > g(i, 0))) { ob = g(i, 3); break }
        }
        val tol = rango * 0.5
        val eqH = (0 until n).count { abs(g(it, 1) - hiPrev) <= tol }.toDouble()
        val eqL = (0 until n).count { abs(g(it, 2) - loPrev) <= tol }.toDouble()
        val pd = if (hiPrev > loPrev) (c - loPrev) / (hiPrev - loPrev) else 0.5
        val barrido = if (h > hiPrev && c < hiPrev) -1.0
            else if (l < loPrev && c > loPrev) 1.0 else 0.0
        val score = clamp(bos * 0.4 + barrido * 0.3 +
            when (patron) { 1.0, 3.0 -> 0.3; 2.0, 4.0 -> -0.3; else -> 0.0 } +
            (0.5 - pd) * 0.2, -1.0, 1.0)
        return doubleArrayOf(score, patron, clamp(cuerpo / rango, 0.0, 1.0),
            bos, choch, fvgA, fvgB, ob, eqH, eqL, clamp(pd, 0.0, 1.0),
            barrido)
    }

    private fun escaner(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 7 * n) return DoubleArray(0)
        val out = ArrayList<Double>()
        for (i in 0 until n) {
            val b = 1 + 7 * i
            val score = clamp(0.35 * clamp(at(d, b), -1.0, 1.0) +
                0.25 * clamp(at(d, b + 1), -1.0, 1.0) +
                0.15 * clamp(at(d, b + 3) - 1, -1.0, 1.0) -
                0.15 * clamp(at(d, b + 2), 0.0, 1.0) +
                0.10 * clamp(1 - abs(at(d, b + 4)), -1.0, 1.0), -1.0, 1.0)
            val p = at(d, b + 5)
            val dir = if (score >= 0) 1.0 else -1.0
            val atr = abs(at(d, b + 6))
            val riesgo = if (atr > 0) atr else abs(p) * 0.01
            out += listOf(score, p, p + dir * 2 * riesgo,
                p - dir * riesgo, clamp(abs(score), 0.0, 1.0))
        }
        return out.toDoubleArray()
    }

    private fun backtest(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n < 5 || d.size < 1 + n + 2) return DoubleArray(0)
        val r = (0 until n).map { at(d, 1 + it) }
        var capital = 1.0; var pico = 1.0; var dd = 0.0
        var ganancias = 0.0; var perdidas = 0.0
        var racha = 0.0; var rachaMax = 0.0
        for (x in r) {
            capital *= 1 + x
            if (capital > pico) pico = capital
            if (pico > 0) dd = max(dd, (pico - capital) / pico)
            if (x > 0) { ganancias += x; racha = 0.0 }
            else { perdidas -= x; racha += 1; rachaMax = max(rachaMax, racha) }
        }
        val pf = if (perdidas > 0) ganancias / perdidas
            else if (ganancias > 0) 99.0 else 0.0
        val sims = cnt(d, 1 + n).coerceIn(10, 5000)
        var estado = max(abs(at(d, 2 + n)).toLong(), 1L)
        val finales = ArrayList<Double>()
        repeat(sims) {
            var cap = 1.0
            repeat(n) {
                estado = estado * 6364136223846793005L +
                    1442695040888963407L
                val idx = ((estado ushr 33) % n).toInt()
                cap *= 1 + r[idx]
            }
            finales += cap - 1
        }
        val mitad = n / 2
        val wf = if (media(r.subList(0, mitad)) == 0.0) 0.0
            else media(r.subList(mitad, n)) /
                abs(media(r.subList(0, mitad)))
        return doubleArrayOf(capital - 1, dd, pf, media(r), rachaMax,
            perc(finales, 0.05), perc(finales, 0.25), perc(finales, 0.5),
            perc(finales, 0.75), perc(finales, 0.95), wf)
    }

    private fun decision(d: DoubleArray): DoubleArray {
        if (d.size < 10) return DoubleArray(0)
        val senal = clamp(at(d, 0), -1.0, 1.0)
        val conf = clamp(at(d, 1), 0.0, 1.0)
        val motivo = when {
            at(d, 2) > 0 -> 1.0
            at(d, 4) > 0 && at(d, 3) >= at(d, 4) -> 2.0
            at(d, 6) > 0 && at(d, 5) >= at(d, 6) -> 3.0
            at(d, 8) > 0 && at(d, 7) > at(d, 8) -> 4.0
            conf < 0.55 || abs(senal) < 0.15 -> 5.0
            at(d, 9) > 0 -> 6.0
            else -> 0.0
        }
        return doubleArrayOf(if (motivo == 0.0) sign(senal) else 0.0,
            motivo, if (motivo == 0.0) conf else 0.0)
    }

    private fun ticket(d: DoubleArray): DoubleArray {
        if (d.size < 7) return DoubleArray(0)
        val cap = abs(at(d, 0)); val rp = abs(at(d, 1))
        val e = at(d, 2); val s = at(d, 3); val o = at(d, 4)
        val apal = max(abs(at(d, 5)), 1.0)
        val dir = if (at(d, 6) < 0) -1.0 else 1.0
        val distancia = abs(e - s)
        if (cap == 0.0 || e == 0.0 || distancia == 0.0)
            return DoubleArray(0)
        val riesgo = cap * rp / 100
        val cantidad = riesgo / distancia
        val nocional = cantidad * abs(e)
        val ganancia = cantidad * abs(o - e)
        return doubleArrayOf(cantidad, nocional, nocional / apal,
            riesgo, ganancia, if (riesgo > 0) ganancia / riesgo else 0.0,
            e * (1 - dir / apal * 0.9), e + dir * distancia,
            e + dir * 2 * distancia, e + dir * distancia * 0.5)
    }

    private fun anacronia(d: DoubleArray): DoubleArray {
        if (d.size < 5) return DoubleArray(0)
        val p = at(d, 0); val vol = abs(at(d, 1))
        val deriva = at(d, 2); val impacto = clamp(at(d, 3), -1.0, 1.0)
        val nh = cnt(d, 4)
        if (p <= 0 || nh == 0 || d.size < 5 + nh) return DoubleArray(0)
        val mu = deriva + impacto * vol * 0.5
        val out = ArrayList<Double>()
        for (i in 0 until nh) {
            val h = max(abs(at(d, 5 + i)), 0.01)
            val sigma = vol * sqrt(h)
            val z = if (sigma > 0) mu * h / sigma else 0.0
            out += listOf(clamp(0.5 + 0.5 * (z / (1 + abs(z))), 0.01, 0.99),
                p * (1 + mu * h), p * (1 + mu * h - 1.645 * sigma),
                p * (1 + mu * h + 1.645 * sigma), p * (1 - 2 * sigma))
        }
        out += listOf(p * 0.01, p * vol, p * impacto * vol * 0.5)
        return out.toDoubleArray()
    }

    private fun intermercado(d: DoubleArray): DoubleArray {
        val ns = cnt(d, 0); val np = cnt(d, 1)
        if (ns < 2 || np < 5 || d.size < 2 + ns * np)
            return DoubleArray(0)
        fun serie(i: Int) = (0 until np).map { at(d, 2 + i * np + it) }
        val out = ArrayList<Double>()
        for (i in 0 until ns) for (j in 0 until ns)
            out += if (i == j) 1.0 else corr(serie(i), serie(j))
        val base = serie(0); val varBase = desv(base) * desv(base)
        for (i in 0 until ns) {
            val s = serie(i)
            val cov = s.indices.sumOf {
                (s[it] - media(s)) * (base[it] - media(base)) } / np
            out += if (varBase > 0) cov / varBase else 0.0
        }
        for (i in 0 until ns)
            out += corr(base.subList(0, np - 1), serie(i).subList(1, np))
        return out.toDoubleArray()
    }

    private fun anomalias(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n < 5 || d.size < 1 + n + 6) return DoubleArray(0)
        val r = (0 until n).map { at(d, 1 + it) }
        fun z(actual: Double, hist: List<Double>): Double {
            val s = desv(hist)
            return if (s > 0) (actual - media(hist)) / s else 0.0
        }
        val zr = z(r.last(), r.subList(0, n - 1))
        val vols = r.map { abs(it) }
        val zv = z(at(d, 1 + n), vols); val zrg = z(at(d, 2 + n), vols)
        val score = clamp((abs(zr) + abs(zv) + abs(zrg)) / 9, 0.0, 1.0)
        val sesgo = clamp(clamp(at(d, 4 + n) * 100, -1.0, 1.0) * 0.4 +
            clamp(at(d, 5 + n) - 1, -1.0, 1.0) * 0.3 +
            clamp(at(d, 6 + n), -1.0, 1.0) * 0.3, -1.0, 1.0)
        return doubleArrayOf(zr, zv, zrg, score, sesgo)
    }

    private fun ballenas(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 3 * n) return DoubleArray(0)
        val montos = (0 until n).map { abs(at(d, 1 + it)) }
        val total = montos.sum()
        var entradas = 0.0; var salidas = 0.0
        for (i in 0 until n)
            if (at(d, 1 + n + i) >= 0) entradas += montos[i]
            else salidas += montos[i]
        val mayor = montos.max()
        var repetidos = 0.0
        for (i in 0 until n) for (j in i + 1 until n)
            if (montos[i] > 0 &&
                abs(montos[i] - montos[j]) / montos[i] < 0.001)
                repetidos += 1
        val inusual = if (desv(montos) > 0)
            (mayor - media(montos)) / desv(montos) else 0.0
        val clasificacion = when {
            mayor >= 1e8 -> 3.0; mayor >= 1e7 -> 2.0
            mayor >= 1e6 -> 1.0; else -> 0.0
        }
        return doubleArrayOf(total, entradas, salidas,
            entradas - salidas,
            if (total > 0) mayor / total else 0.0,
            repetidos, inusual, clasificacion)
    }

    private fun relevancia(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 4 * n) return DoubleArray(0)
        val scores = (0 until n).map { i ->
            val b = 1 + 4 * i
            at(d, b) * exp(-abs(at(d, b + 1)) / 72) +
                at(d, b + 2) * 0.2 + at(d, b + 3) * 0.1
        }
        val idx = (0 until n).sortedByDescending { scores[it] }
        return (idx.map { it.toDouble() } + scores).toDoubleArray()
    }

    private fun sec(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 3 * n) return DoubleArray(0)
        var compras = 0.0; var ventas = 0.0
        val out = ArrayList<Double>()
        for (i in 0 until n) {
            val b = 1 + 3 * i
            val monto = abs(at(d, b)); val dias = abs(at(d, b + 1))
            val tipo = at(d, b + 2)
            if (tipo >= 0) compras += monto else ventas += monto
            out += clamp((log10(max(monto, 1.0)) - 3) / 5, 0.0, 1.0) *
                exp(-dias / 90) * if (tipo >= 0) 1.0 else -1.0
        }
        out += listOf(compras, ventas,
            if (compras + ventas > 0)
                (compras - ventas) / (compras + ventas) * 100 else 0.0)
        return out.toDoubleArray()
    }

    private fun aprendizaje(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0); val nf = cnt(d, 1)
        if (n < 10 || nf == 0 || nf > 32 || d.size < 2 + n * nf + n)
            return DoubleArray(0)
        fun x(i: Int, j: Int) = at(d, 2 + i * nf + j)
        fun y(i: Int) = clamp(at(d, 2 + n * nf + i), 0.0, 1.0)
        val w = DoubleArray(nf); var sesgo = 0.0
        repeat(200) {
            val gw = DoubleArray(nf); var gb = 0.0
            for (i in 0 until n) {
                val z = (0 until nf).sumOf { w[it] * x(i, it) } + sesgo
                val p = 1 / (1 + exp(-clamp(z, -30.0, 30.0)))
                val e = p - y(i)
                for (j in 0 until nf) gw[j] += e * x(i, j)
                gb += e
            }
            for (j in 0 until nf) w[j] -= 0.1 * (gw[j] / n + 0.01 * w[j])
            sesgo -= 0.1 * gb / n
        }
        fun acierto(desde: Int, hasta: Int): Double {
            if (hasta <= desde) return 0.0
            var ok = 0.0
            for (i in desde until hasta) {
                val z = (0 until nf).sumOf { w[it] * x(i, it) } + sesgo
                val p = 1 / (1 + exp(-clamp(z, -30.0, 30.0)))
                if ((p >= 0.5) == (y(i) >= 0.5)) ok += 1
            }
            return ok / (hasta - desde)
        }
        val mitad = n / 2
        val reciente = acierto(mitad, n); val anterior = acierto(0, mitad)
        return (w.toList() + listOf(sesgo, acierto(0, n), reciente,
            reciente - anterior, if (n >= 30) 1.0 else 0.0))
            .toDoubleArray()
    }

    private fun consenso(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 3 * n) return DoubleArray(0)
        var suma = 0.0; var pesos = 0.0
        var positivos = 0.0; var negativos = 0.0
        for (i in 0 until n) {
            val b = 1 + 3 * i
            val v = clamp(at(d, b), -1.0, 1.0)
            val c = clamp(at(d, b + 1), 0.0, 1.0)
            val p = abs(at(d, b + 2))
            suma += v * c * p; pesos += c * p
            if (v > 0.1) positivos += c * p
            if (v < -0.1) negativos += c * p
        }
        val score = if (pesos > 0) suma / pesos else 0.0
        val total = positivos + negativos
        val desacuerdo = if (total > 0)
            1 - abs(positivos - negativos) / total else 0.0
        val noEntrar = if (desacuerdo > 0.6 || abs(score) < 0.15) 1.0 else 0.0
        return doubleArrayOf(sign(score), clamp(abs(score), 0.0, 1.0),
            desacuerdo, noEntrar, score)
    }

    private fun lttb(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n < 3 || d.size < 1 + 2 * n + 1) return DoubleArray(0)
        val objetivo = cnt(d, 1 + 2 * n).coerceIn(3, n)
        fun px(i: Int) = at(d, 1 + 2 * i)
        fun py(i: Int) = at(d, 2 + 2 * i)
        val elegidos = arrayListOf(0)
        val cubeta = (n - 2).toDouble() / (objetivo - 2)
        var a = 0
        for (i in 0 until objetivo - 2) {
            val ini = min((i * cubeta).toInt() + 1, n - 1)
            val fin = min(((i + 1) * cubeta).toInt() + 1, n - 1)
            val sigFin = min(((i + 2) * cubeta).toInt() + 1, n)
            var ax = 0.0; var ay = 0.0; var cuenta = 0.0
            for (j in fin until sigFin) { ax += px(j); ay += py(j); cuenta += 1 }
            if (cuenta > 0) { ax /= cuenta; ay /= cuenta }
            var mejor = ini; var mejorArea = -1.0
            for (j in ini until max(fin, ini + 1)) {
                val area = abs((px(a) - ax) * (py(j) - py(a)) -
                    (px(a) - px(j)) * (ay - py(a))) / 2
                if (area > mejorArea) { mejorArea = area; mejor = j }
            }
            elegidos += mejor; a = mejor
        }
        elegidos += n - 1
        val ys = (0 until n).map { py(it) }
        return (elegidos.map { it.toDouble() } +
            listOf(ys.min(), ys.max())).toDoubleArray()
    }

    private fun normalizar(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 6 * n) return DoubleArray(0)
        val filas = (0 until n).map { i ->
            val b = 1 + 6 * i
            doubleArrayOf(at(d, b), at(d, b + 1), at(d, b + 2),
                at(d, b + 3), at(d, b + 4), at(d, b + 5))
        }.sortedBy { it[0] }
        val ok = ArrayList<DoubleArray>(); var descartadas = 0.0
        for (fila in filas) {
            val valida = fila[0] >= 0 && fila[1] > 0 && fila[4] > 0 &&
                fila[2] >= max(fila[1], fila[4]) &&
                fila[3] <= min(fila[1], fila[4]) &&
                fila[3] > 0 && fila[5] >= 0
            if (!valida) { descartadas += 1; continue }
            if (ok.isNotEmpty() && ok.last()[0] == fila[0]) {
                descartadas += 1; continue
            }
            ok += fila
        }
        var huecos = 0.0
        if (ok.size > 2) {
            val deltas = ok.zipWithNext { a, b -> b[0] - a[0] }
            val paso = perc(deltas, 0.5)
            if (paso > 0) huecos = deltas.count { it > paso * 1.5 }.toDouble()
        }
        val out = arrayListOf(ok.size.toDouble(), descartadas, huecos)
        ok.forEach { out += it.toList() }
        return out.toDoubleArray()
    }

    private fun comprimir(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + n) return DoubleArray(0)
        val bytes = ArrayList<Double>(); var previo = 0L
        for (i in 0 until n) {
            val v = round(at(d, 1 + i) * 1e6).toLong()
            val delta = v - previo; previo = v
            var zz = (delta shl 1) xor (delta shr 63)
            while (true) {
                var b = (zz and 0x7f).toInt(); zz = zz ushr 7
                if (zz != 0L) b = b or 0x80
                bytes += b.toDouble()
                if (zz == 0L) break
            }
        }
        var hash = -3750763034362895579L
        for (b in bytes) {
            hash = hash xor b.toLong()
            hash *= 1099511628211L
        }
        val hashMod = ((hash % 9007199254740991L) +
            9007199254740991L) % 9007199254740991L
        return (listOf(n.toDouble(), hashMod.toDouble()) + bytes)
            .toDoubleArray()
    }

    private fun descomprimir(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 3) return DoubleArray(0)
        val out = ArrayList<Double>(); var previo = 0L; var i = 2
        while (out.size < n && i < d.size) {
            var zz = 0L; var shift = 0
            while (true) {
                if (i >= d.size || shift > 63) return DoubleArray(0)
                val b = at(d, i).toLong(); i += 1
                zz = zz or ((b and 0x7f) shl shift); shift += 7
                if (b and 0x80L == 0L) break
            }
            val delta = (zz ushr 1) xor -(zz and 1L)
            previo += delta
            out += previo / 1e6
        }
        return if (out.size == n) out.toDoubleArray() else DoubleArray(0)
    }

    private fun alertas(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 5 * n) return DoubleArray(0)
        val out = ArrayList<Double>(); var prioridadMax = 0.0
        for (i in 0 until n) {
            val b = 1 + 5 * i
            val dispara = at(d, b + 3) <= 0 &&
                ((at(d, b) >= 0 && at(d, b + 2) >= at(d, b + 1)) ||
                    (at(d, b) < 0 && at(d, b + 2) <= at(d, b + 1)))
            if (dispara) {
                out += i.toDouble()
                prioridadMax = max(prioridadMax, at(d, b + 4))
            }
        }
        out += prioridadMax
        return out.toDoubleArray()
    }

    private fun portafolio(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 2 * n + 1) return DoubleArray(0)
        val valores = (0 until n).map { abs(at(d, 1 + 2 * it)) }
        val total = valores.sum()
        val concentracion = if (total > 0)
            valores.sumOf { (it / total) * (it / total) } else 0.0
        val ns = cnt(d, 1 + 2 * n)
        val serie = if (ns >= 2 && d.size >= 2 + 2 * n + ns)
            (0 until ns).map { at(d, 2 + 2 * n + it) } else emptyList()
        val rendimientos = serie.zipWithNext()
            .filter { it.first > 0 }
            .map { it.second / it.first - 1 }
        val sharpe = if (desv(rendimientos) > 0)
            media(rendimientos) / desv(rendimientos) * sqrt(252.0) else 0.0
        val negativos = rendimientos.filter { it < 0 }
        val sortino = if (desv(negativos) > 0)
            media(rendimientos) / desv(negativos) * sqrt(252.0) else 0.0
        var pico = 0.0; var dd = 0.0
        for (v in serie) {
            if (v > pico) pico = v
            if (pico > 0) dd = max(dd, (pico - v) / pico)
        }
        return doubleArrayOf(total, total, concentracion, sharpe,
            sortino, -perc(rendimientos, 0.05), dd)
    }

    private fun miedo(d: DoubleArray): DoubleArray {
        if (d.size < 10) return DoubleArray(0)
        val comp = listOf(clamp(100 - at(d, 0), 0.0, 100.0),
            clamp(50 + at(d, 1) * 5, 0.0, 100.0),
            clamp(at(d, 2), 0.0, 100.0),
            clamp(100 - at(d, 3), 0.0, 100.0),
            clamp(at(d, 4), 0.0, 100.0))
        var suma = 0.0; var pesos = 0.0
        for (i in 0 until 5) {
            val p = abs(at(d, 5 + i)); suma += comp[i] * p; pesos += p
        }
        val score = if (pesos > 0) suma / pesos else media(comp)
        return (listOf(clamp(score, 0.0, 100.0)) + comp).toDoubleArray()
    }

    private fun impactoContinuo(d: DoubleArray): DoubleArray {
        if (d.size < 4) return DoubleArray(0)
        val base = clamp(at(d, 0), 0.0, 10.0)
        val edad = if (d[1].isFinite() && d[1] >= 0) d[1]
            else 24.0 * 365
        val decaimiento = exp(-edad / 240.0)
        val confirma = if (edad <= 72)
            clamp(abs(at(d, 2)), 0.0, 10.0) / 20 +
                clamp(at(d, 3) - 1, 0.0, 2.0) / 4 else 0.0
        return doubleArrayOf(
            clamp(base * decaimiento + confirma * decaimiento,
                0.001, 10.0))
    }


    // Fase 229: respaldo Kotlin identico a Rust
    // (apartados.rs ops 25-30).
    private fun catalogos229(d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + n) return DoubleArray(0)
        val v = (0 until n).map { at(d, 1 + it) }
        val alc = (0 until n).filter { v[it] > 0 }
            .sortedByDescending { v[it] }
        val baj = (0 until n).filter { v[it] < 0 }
            .sortedBy { v[it] }
        val radar = (0 until n)
            .sortedByDescending { abs(v[it]) }.take(100)
        return (listOf(alc.size.toDouble()) +
            alc.map { it.toDouble() } +
            listOf(baj.size.toDouble()) +
            baj.map { it.toDouble() } +
            listOf(radar.size.toDouble()) +
            radar.map { it.toDouble() }).toDoubleArray()
    }

    private fun alertasVencimientos229(
            d: DoubleArray): DoubleArray {
        val n = cnt(d, 1)
        if (n == 0 || d.size < 2 + 6 * n) return DoubleArray(0)
        val ahora = at(d, 0); val out = ArrayList<Double>()
        for (i in 0 until n) {
            val b = 2 + 6 * i
            val vencida = at(d, b + 3) > 0 && ahora >= at(d, b + 3)
            val cruza = if (at(d, b + 2) >= 0)
                at(d, b) >= at(d, b + 1)
            else at(d, b) <= at(d, b + 1)
            val enfriando = at(d, b + 4) > 0 &&
                at(d, b + 5) > 0 &&
                ahora - at(d, b + 4) < at(d, b + 5)
            out.add(if (cruza && !vencida && !enfriando) 1.0 else 0.0)
            out.add(if (vencida) 1.0 else 0.0)
            out.add(if (at(d, b + 3) > 0)
                max(at(d, b + 3) - ahora, 0.0) else -1.0)
        }
        return out.toDoubleArray()
    }

    private fun noticiasOrden229(d: DoubleArray): DoubleArray {
        val n = cnt(d, 1)
        if (n == 0 || d.size < 2 + 2 * n) return DoubleArray(0)
        val ahora = at(d, 0)
        val puntos = (0 until n).map { i ->
            clamp(at(d, 2 + 2 * i), 0.0, 10.0) *
                exp(-max((ahora - at(d, 3 + 2 * i)) / 3600.0,
                    0.0) / 240.0)
        }
        val idx = (0 until n).sortedByDescending { puntos[it] }
        return (idx.map { it.toDouble() } +
            idx.map { puntos[it] }).toDoubleArray()
    }

    private fun portafolioRiesgo229(
            d: DoubleArray): DoubleArray {
        val n = cnt(d, 0)
        if (n == 0 || d.size < 1 + 2 * n) return DoubleArray(0)
        val valores = (0 until n).map { abs(at(d, 1 + 2 * it)) }
        val total = valores.sum()
        if (total <= 0) return DoubleArray(0)
        val pesos = valores.map { it / total }
        val vol = (0 until n).sumOf {
            pesos[it] * abs(at(d, 2 + 2 * it)) }
        return doubleArrayOf(total,
            (pesos.maxOrNull() ?: 0.0) * 100,
            clamp(vol / 100, 0.0, 1.0), vol,
            pesos.sumOf { it * it })
    }

    private fun geometriaGrafica229(
            d: DoubleArray): DoubleArray {
        val ancho = at(d, 0); val alto = at(d, 1)
        val n = cnt(d, 2)
        if (ancho <= 0 || alto <= 0 || n == 0 ||
            d.size < 3 + 4 * n) return DoubleArray(0)
        var min = Double.MAX_VALUE; var max = -Double.MAX_VALUE
        for (i in 0 until n) {
            min = min(min, at(d, 3 + 4 * i + 2))
            max = max(max, at(d, 3 + 4 * i + 1))
        }
        if (max <= min) max = min + 1
        val out = arrayListOf(min, max)
        for (i in 0 until n) out.add(
            if (n == 1) ancho / 2
            else ancho * i / (n - 1))
        for (i in 0 until n) out.add(
            alto - (at(d, 3 + 4 * i + 3) - min) /
                (max - min) * alto)
        return out.toDoubleArray()
    }

    private fun iconosValidar229(d: DoubleArray): DoubleArray {
        val limite = at(d, 0); val n = cnt(d, 1)
        if (n == 0 || d.size < 2 + 3 * n) return DoubleArray(0)
        var mejor = -1.0; var mejorPuntos = -1.0
        val validos = ArrayList<Double>()
        val escalas = ArrayList<Double>()
        for (i in 0 until n) {
            val w = at(d, 2 + 3 * i); val h = at(d, 3 + 3 * i)
            val bytes = at(d, 4 + 3 * i)
            val valido = w >= 16 && h >= 16 && bytes >= 200 &&
                (limite <= 0 || bytes <= limite)
            validos.add(if (valido) 1.0 else 0.0)
            escalas.add(if (w > 0)
                clamp(160.0 / w, 0.1, 4.0) else 0.0)
            if (valido) {
                val cuadrado = 1 - min(
                    abs(w - h) / max(w, h), 1.0)
                val puntos = cuadrado * 1000 + min(w, 512.0)
                if (puntos > mejorPuntos) {
                    mejorPuntos = puntos; mejor = i.toDouble()
                }
            }
        }
        return (listOf(mejor) + validos + escalas).toDoubleArray()
    }


    // Fase 230: respaldo Kotlin identico a Rust
    // (apartados.rs ops 31-35).
    private val entidades230 = listOf(
        listOf("bitcoin", "btc"), listOf("ethereum", "eth"),
        listOf("solana", "sol"), listOf("xrp", "ripple"),
        listOf("nvidia", "nvda"), listOf("apple", "aapl"),
        listOf("microsoft", "msft"), listOf("tesla", "tsla"),
        listOf("binance"), listOf("coinbase"),
        listOf("kraken"), listOf("bybit"), listOf("bitget"),
        listOf("bingx"), listOf("bitso"), listOf("okx"),
        listOf("mexc"), listOf("blackrock"),
        listOf("fed", "reserva federal"), listOf("sec"),
        listOf("trump"), listOf("musk"),
        listOf("horizen", "zen"), listOf("dash"),
        listOf("monero", "xmr"),
        listOf("hyperliquid", "hype"),
        listOf("oro", "gold"),
        listOf("petroleo", "oil", "wti"), listOf("nasdaq"))

    fun respaldoTexto230(op: Int,
            textos: Array<String>): DoubleArray {
        if (textos.isEmpty()) return DoubleArray(0)
        return if (op == 31) catalogoUnir230(textos)
            else noticiasGrupos230(textos)
    }

    private fun catalogoUnir230(
            textos: Array<String>): DoubleArray {
        fun base(s: String): String {
            val limpio = MotorRust115.sinAcentos(s)
                .filter { it.isLetterOrDigit() &&
                    it.code < 128 }.uppercase()
            for (q in listOf("USDT", "USDC", "USD")) {
                if (limpio.length > q.length &&
                    limpio.endsWith(q))
                    return limpio.removeSuffix(q)
            }
            return limpio
        }
        val reps = ArrayList<Pair<String, Int>>()
        return textos.mapIndexed { i, t ->
            val b = base(t)
            if (b.isEmpty()) i.toDouble() else {
                val r = reps.firstOrNull { it.first == b }
                if (r != null) r.second.toDouble() else {
                    reps += b to i; i.toDouble()
                }
            }
        }.toDoubleArray()
    }

    private fun noticiasGrupos230(
            textos: Array<String>): DoubleArray {
        val vacias = setOf("the", "and", "for", "con",
            "del", "los", "las", "una", "por", "para", "que")
        fun tokens(s: String) = MotorRust115.sinAcentos(s)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in vacias }
            .toSet()
        val toks = textos.map { tokens(it) }
        val reps = ArrayList<Int>()
        val out = ArrayList<Double>()
        for (i in textos.indices) {
            var grupo = i
            for (r in reps) {
                val comunes = toks[i].intersect(toks[r]).size
                    .toDouble()
                val union = toks[i].size + toks[r].size - comunes
                if (union > 0 && comunes / union >= 0.45) {
                    grupo = r; break
                }
            }
            if (grupo == i) reps += i
            val plano = " " + MotorRust115.sinAcentos(textos[i])
                .replace(Regex("[^a-z0-9]+"), " ") + " "
            val nEnt = entidades230.count { alias ->
                alias.any { " $it " in plano } }.toDouble()
            out += grupo.toDouble(); out += nEnt
            out += min(2.0 * nEnt, 10.0)
        }
        return out.toDoubleArray()
    }

    private fun geometriaCompleta230(
            d: DoubleArray): DoubleArray {
        val ancho = at(d, 0); val alto = at(d, 1)
        val n = cnt(d, 2)
        if (ancho <= 0 || alto <= 0 || n < 10 ||
            d.size < 3 + 4 * n) return DoubleArray(0)
        val h = (0 until n).map { at(d, 3 + 4 * it + 1) }
        val l = (0 until n).map { at(d, 3 + 4 * it + 2) }
        val c = (0 until n).map { at(d, 3 + 4 * it + 3) }
        val max = h.max(); val min = l.min()
        if (max <= min) return DoubleArray(0)
        fun y(p: Double) = alto - (p - min) / (max - min) * alto
        fun mid(p: Int): Double {
            val s = max(n - p, 0)
            return (h.drop(s).max() + l.drop(s).min()) / 2
        }
        val tenkan = mid(9); val kijun = mid(26)
        val out = arrayListOf(min, max)
        for (r in listOf(0.0, 0.236, 0.382, 0.5, 0.618,
                0.786, 1.0)) out += y(max - (max - min) * r)
        out += y(tenkan); out += y(kijun)
        out += y((tenkan + kijun) / 2); out += y(mid(52))
        val mx = (n - 1) / 2.0; val my = media(c)
        val num = (0 until n).sumOf { (it - mx) * (c[it] - my) }
        val den = (0 until n).sumOf { (it - mx) * (it - mx) }
        val pend = if (den == 0.0) 0.0 else num / den
        val base0 = my - pend * mx
        val banda = 2 * desv((0 until n).map {
            c[it] - (base0 + pend * it) })
        out += y(base0 + banda)
        out += y(base0 + pend * (n - 1) + banda)
        out += y(base0 - banda)
        out += y(base0 + pend * (n - 1) - banda)
        out += y(l.drop(max(n - 20, 0)).min())
        out += y(h.drop(max(n - 20, 0)).max())
        val calor = DoubleArray(10)
        for (i in 0 until n) {
            val fila = round((c[i] - min) / (max - min) * 9)
                .toInt().coerceIn(0, 9)
            calor[fila] += 1
        }
        val tope = calor.max()
        for (v in calor) out += if (tope > 0) v / tope else 0.0
        return out.toDoubleArray()
    }

    private fun cacheIconos230(d: DoubleArray): DoubleArray {
        val limite = at(d, 0); val n = cnt(d, 2)
        if (n == 0 || d.size < 3 + 3 * n) return DoubleArray(0)
        val accion = DoubleArray(n); val tras = DoubleArray(n)
        for (i in 0 until n) {
            val bytes = max(at(d, 3 + 3 * i), 0.0)
            val valido = at(d, 5 + 3 * i) >= 1 && bytes >= 200
            when {
                !valido -> { accion[i] = 2.0; tras[i] = 0.0 }
                bytes > 200_000 -> {
                    accion[i] = 1.0
                    tras[i] = round(bytes * 0.35)
                }
                else -> tras[i] = bytes
            }
        }
        var total = tras.sum()
        if (limite > 0 && total > limite) {
            val orden = (0 until n).filter { accion[it] != 2.0 }
                .sortedBy { at(d, 4 + 3 * it) }
            for (i in orden) {
                if (total <= limite) break
                total -= tras[i]; tras[i] = 0.0; accion[i] = 2.0
            }
        }
        return accion + tras + doubleArrayOf(total)
    }

    private fun lecturaDatos230(d: DoubleArray): DoubleArray {
        val tipo = at(d, 0).toInt(); val n = cnt(d, 1)
        if (n == 0 || d.size < 2 + n) return DoubleArray(0)
        val limpios = (0 until n).map { d[2 + it] }
            .filter { v -> v.isFinite() && when (tipo) {
                1 -> v > 0; 2 -> v >= 0
                3 -> v in 0.0..10.0; else -> true
            } }
        if (limpios.isEmpty()) return DoubleArray(0)
        return doubleArrayOf(limpios.size.toDouble(),
            (n - limpios.size).toDouble(), limpios.min(),
            limpios.max(), media(limpios), desv(limpios),
            limpios.sum(), limpios.last()) +
            limpios.toDoubleArray()
    }

    private fun respaldoTexto(op: Int,
            textos: Array<String>): DoubleArray {
        fun tokens(s: String) = MotorRust115.sinAcentos(s)
            .split(Regex("[^a-z0-9]+")).filter { it.length > 1 }
        val consulta = MotorRust115.sinAcentos(textos[0])
        val qt = tokens(textos[0])
        return textos.drop(1).map { t ->
            val nt = MotorRust115.sinAcentos(t)
            if (op == 16) {
                when {
                    consulta.isEmpty() -> 0.0
                    nt == consulta -> 100.0
                    nt.startsWith(consulta) -> 90.0
                    nt.contains(consulta) -> 80.0
                    qt.isEmpty() -> 0.0
                    else -> qt.count { it in tokens(t) }
                        .toDouble() / qt.size * 60
                }
            } else {
                val tt = tokens(t)
                val comunes = qt.count { it in tt }.toDouble()
                val union = qt.size + tt.size - comunes
                if (union <= 0) 0.0 else comunes / union
            }
        }.toDoubleArray()
    }

}

private fun List<Double>.toDoubleArray(): DoubleArray {
    val out = DoubleArray(size)
    for (i in indices) out[i] = this[i]
    return out
}
