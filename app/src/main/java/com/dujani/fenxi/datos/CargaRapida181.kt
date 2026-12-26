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
import java.util.concurrent.ConcurrentHashMap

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

    fun <T> enCache181(clave: String): Entrada181<T>? {
        @Suppress("UNCHECKED_CAST")
        return cache181[clave] as Entrada181<T>?
    }

    fun <T> guardar181(clave: String, valor: T,
        ahora: Long = System.currentTimeMillis()) {
        if (cache181.size > 400) {
            // Poda simple: fuera lo mas viejo.
            cache181.entries.minByOrNull {
                it.value.guardadoEn
            }?.let { cache181.remove(it.key) }
        }
        cache181[clave] = Entrada181(valor, ahora)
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
