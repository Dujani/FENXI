// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.datos

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.Motor224
import com.dujani.fenxi.nucleo.MotorRust115
import com.dujani.fenxi.nucleo.PuntoGrafico
import java.util.concurrent.ConcurrentHashMap
import com.dujani.fenxi.Fondo
import com.dujani.fenxi.nucleo.campo

/**
 * Fase 181: carga rapida de datos.
 *
 * 1. Cache primero: el ultimo dato guardado con su hora
 *    se devuelve al instante y se actualiza detras, sin
 *    pantalla vacia ni SIN DATO si hay dato guardado.
 * 2. Paralelo: las fuentes se lanzan a la vez con
 *    limite de tiempo por fuente y manda la primera
 *    respuesta valida; las demas se cancelan.
 * 3. Menos peticiones: una sola descarga compartida
 *    por clave (single-flight) y cache con vigencia,
 *    para no pedir el mismo dato desde varios apartados.
 * 4. Prioridad visible: la pantalla abierta va primero;
 *    la precarga de fondo se cancela al abrir un detalle
 *    y las peticiones de una pantalla cerrada se cancelan
 *    con su corrutina.
 */
object CargaRapida181 {

    data class Entrada181<T>(val valor: T, val guardadoEn: Long) {
        fun edadMs(ahora: Long): Long = ahora - guardadoEn
        fun vigente(ttlMs: Long, ahora: Long): Boolean =
            edadMs(ahora) in 0..ttlMs
    }

    private val cache181 = ConcurrentHashMap<String, Entrada181<*>>()
    private val enCurso181 =
        ConcurrentHashMap<String, Deferred<*>>()
    private val ambito181 =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Fondo limitado a 2 a la vez; lo visible no espera.
    private val permisoFondo181 = Semaphore(2)
    @Volatile private var trabajoPrecarga181: Job? = null

    // Fase 224 grupo 19: clave interna con hash
    // FNV-1a en Rust (claveCacheHash182) delante de
    // la clave completa, sin colisiones entre claves.
    private fun claveInterna224(clave: String): String =
        MotorRust115.claveCacheHash182(clave).toLong()
            .toString() + "|" + clave

    /** Serie guardada comprimida en lote (op 19):
     *  un campo por magnitud, bytes reales. */
    private class SerieComprimida224(
        val esVela: Boolean, val n: Int,
        val campos: List<Pair<Double, ByteArray>>)

    private fun comprimirCampo224(
            valores: DoubleArray): Pair<Double, ByteArray>? {
        val r = Motor224.lote(19,
            doubleArrayOf(valores.size.toDouble()) + valores)
        if (r.size < 2 || r[0].toInt() != valores.size)
            return null
        // Solo se guarda comprimido si la vuelta
        // (op 23) reproduce el campo exacto; si la
        // precision de 1e-6 cambiara un precio, se
        // guarda el objeto tal cual, sin perder dato.
        val vuelta = Motor224.lote(23, r)
        if (!vuelta.contentEquals(valores)) return null
        val bytes = ByteArray(r.size - 2) {
            r[it + 2].toInt().toByte() }
        return r[1] to bytes
    }

    private fun descomprimirCampo224(n: Int,
            campo: Pair<Double, ByteArray>): DoubleArray? {
        val datos = DoubleArray(2 + campo.second.size)
        datos[0] = n.toDouble(); datos[1] = campo.first
        campo.second.forEachIndexed { i, b ->
            datos[2 + i] = (b.toInt() and 0xff).toDouble() }
        val r = Motor224.lote(23, datos)
        return if (r.size == n) r else null
    }

    private fun comprimirSerie224(valor: Any?):
            SerieComprimida224? {
        val lista = valor as? List<*> ?: return null
        if (lista.isEmpty()) return null
        val camposValores: List<DoubleArray>
        val esVela: Boolean
        when {
            lista.all { it is PuntoGrafico } -> {
                esVela = false
                @Suppress("UNCHECKED_CAST")
                val puntos = lista as List<PuntoGrafico>
                camposValores = listOf(
                    DoubleArray(puntos.size) {
                        puntos[it].tiempoEn.toDouble() },
                    DoubleArray(puntos.size) {
                        puntos[it].precio })
            }
            lista.all { it is Vela } -> {
                esVela = true
                @Suppress("UNCHECKED_CAST")
                val velas = lista as List<Vela>
                camposValores = listOf(
                    DoubleArray(velas.size) {
                        velas[it].tiempoEn.toDouble() },
                    DoubleArray(velas.size) {
                        velas[it].apertura },
                    DoubleArray(velas.size) {
                        velas[it].maximo },
                    DoubleArray(velas.size) {
                        velas[it].minimo },
                    DoubleArray(velas.size) {
                        velas[it].cierre },
                    DoubleArray(velas.size) {
                        velas[it].volumen })
            }
            else -> return null
        }
        val campos = camposValores.map {
            comprimirCampo224(it) ?: return null }
        return SerieComprimida224(esVela, lista.size, campos)
    }

    private fun descomprimirSerie224(
            serie: SerieComprimida224): Any? {
        val campos = serie.campos.map {
            descomprimirCampo224(serie.n, it) ?: return null }
        return if (!serie.esVela) {
            (0 until serie.n).map {
                PuntoGrafico(campos[0][it].toLong(),
                    campos[1][it]) }
        } else {
            (0 until serie.n).map {
                Vela(campos[0][it].toLong(), campos[1][it],
                    campos[2][it], campos[3][it],
                    campos[4][it], campos[5][it]) }
        }
    }

    fun <T> enCache181(clave: String): Entrada181<T>? {
        val entrada = cache181[claveInterna224(clave)]
            ?: return null
        val guardado = entrada.valor
        if (guardado is SerieComprimida224) {
            val valor = descomprimirSerie224(guardado)
                ?: return null
            @Suppress("UNCHECKED_CAST")
            return Entrada181(valor as T, entrada.guardadoEn)
        }
        @Suppress("UNCHECKED_CAST")
        return entrada as Entrada181<T>?
    }

    fun <T> guardar181(clave: String, valor: T,
        ahora: Long = System.currentTimeMillis()) {
        if (cache181.size > 400) {
            // Poda simple: fuera lo mas viejo.
            cache181.entries.minByOrNull {
                it.value.guardadoEn
            }?.let { cache181.remove(it.key) }
        }
        // Fase 224 grupo 19: las series de puntos/velas
        // se guardan comprimidas en lote (op 19) solo
        // cuando la vuelta op 23 es exacta.
        val aGuardar: Any? = comprimirSerie224(valor) ?: valor
        cache181[claveInterna224(clave)] =
            Entrada181(aGuardar, ahora)
    }

    /**
     * Descarga compartida: si varios apartados piden la
     * misma clave a la vez, solo sale una peticion y
     * todos reciben el mismo resultado. Con cache
     * vigente no sale ninguna peticion.
     */
    suspend fun <T> compartido181(
        clave: String,
        ttlMs: Long,
        cargar: suspend () -> T
    ): T {
        val ahora = System.currentTimeMillis()
        enCache181<T>(clave)?.takeIf { it.vigente(ttlMs, ahora) }
            ?.let { return it.valor }
        @Suppress("UNCHECKED_CAST")
        val existente = enCurso181[clave] as Deferred<T>?
        if (existente != null) return existente.await()
        val nuevo = ambito181.async {
            try {
                val valor = cargar()
                guardar181(clave, valor)
                valor
            } finally {
                enCurso181.remove(clave)
            }
        }
        @Suppress("UNCHECKED_CAST")
        val previo = enCurso181.putIfAbsent(
            clave, nuevo as Deferred<*>) as Deferred<T>?
        if (previo != null) {
            nuevo.cancel()
            return previo.await()
        }
        return nuevo.await()
    }

    /**
     * Cache primero con actualizacion detras: si hay
     * dato guardado se devuelve ya, aunque este viejo,
     * y si paso el tiempo de refresco se actualiza en
     * segundo plano para la siguiente lectura. Sin
     * guardado, espera la descarga compartida.
     */
    suspend fun <T> cachePrimero181(
        clave: String,
        refrescarTrasMs: Long,
        cargar: suspend () -> T
    ): T {
        val guardado = enCache181<T>(clave)
            ?.takeUnless {
                it.valor is Collection<*> &&
                    (it.valor as Collection<*>).isEmpty()
            }
        if (guardado != null) {
            if (!guardado.vigente(refrescarTrasMs,
                    System.currentTimeMillis())) {
                ambito181.launch {
                    runCatching {
                        compartido181(clave, 0L, cargar)
                    }
                }
            }
            return guardado.valor
        }
        return compartido181(clave, refrescarTrasMs, cargar)
    }

    /**
     * Fuentes en paralelo con limite por fuente: manda
     * la primera respuesta valida y se cancelan las
     * demas. Sin ninguna valida devuelve null honesto.
     */
    suspend fun <T> primeraValida181(
        intentos: List<suspend () -> T>,
        timeoutMs: Long,
        esValida: (T) -> Boolean
    ): T? {
        if (intentos.isEmpty()) return null
        val ganador = CompletableDeferred<T?>()
        val trabajos = intentos.map { intento ->
            ambito181.launch {
                val valor = try {
                    withTimeoutOrNull(timeoutMs) { intento() }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
                if (valor != null && esValida(valor)) {
                    ganador.complete(valor)
                }
            }
        }
        ambito181.launch {
            trabajos.forEach { it.join() }
            ganador.complete(null)
        }
        return try {
            ganador.await()
        } finally {
            // Pantalla cerrada o ganadora: fuera las
            // demas fuentes, sin peticiones huerfanas.
            trabajos.forEach { it.cancel() }
        }
    }

    enum class Prioridad181 { VISIBLE, FONDO }

    /** Lo visible no espera; el fondo va de 2 en 2. */
    suspend fun <T> conPrioridad181(
        prioridad: Prioridad181,
        bloque: suspend () -> T
    ): T = if (prioridad == Prioridad181.VISIBLE) {
        bloque()
    } else {
        permisoFondo181.withPermit { bloque() }
    }

    /** La precarga de fondo queda registrada para
     *  poder cancelarla cuando se abre un detalle. */
    fun registrarPrecarga181(trabajo: Job) {
        trabajoPrecarga181?.cancel()
        trabajoPrecarga181 = trabajo
    }

    /** Pantalla visible manda: fuera la precarga. */
    fun prioridadVisible181() {
        trabajoPrecarga181?.cancel()
        trabajoPrecarga181 = null
    }

    fun limpiar181() {
        cache181.clear()
        enCurso181.clear()
        prioridadVisible181()
    }
}
