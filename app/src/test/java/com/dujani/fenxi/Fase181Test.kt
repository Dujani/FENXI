// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.datos.CargaRapida181
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

class Fase181Test {
    @Before fun limpiar() = CargaRapida181.limpiar181()

    @Test fun cachePrimeroDevuelveGuardadoAlInstante() =
        runBlocking {
            CargaRapida181.guardar181("velas181:btc:4H:240",
                listOf(1.0, 2.0),
                System.currentTimeMillis() - 60_000L)
            val valor = CargaRapida181.cachePrimero181(
                "velas181:btc:4H:240", 10_000L) {
                delay(5_000L); listOf(9.0)
            }
            // Guardado al instante, sin esperar la red.
            assertEquals(listOf(1.0, 2.0), valor)
            val entrada = CargaRapida181
                .enCache181<List<Double>>(
                    "velas181:btc:4H:240")!!
            assertTrue(entrada.guardadoEn > 0L)
        }

    @Test fun descargaCompartidaUnaSolaPeticion() =
        runBlocking {
            val llamadas = AtomicInteger(0)
            val a = async {
                CargaRapida181.compartido181("precio181:btc",
                    2_000L) {
                    llamadas.incrementAndGet()
                    delay(200L); 100.0
                }
            }
            val b = async {
                CargaRapida181.compartido181("precio181:btc",
                    2_000L) {
                    llamadas.incrementAndGet()
                    delay(200L); 200.0
                }
            }
            assertEquals(100.0, a.await(), 0.0)
            assertEquals(100.0, b.await(), 0.0)
            assertEquals(1, llamadas.get())
        }

    @Test fun primeraValidaEnParaleloConLimite() =
        runBlocking {
            val inicio = System.currentTimeMillis()
            val valor = CargaRapida181.primeraValida181(
                listOf<suspend () -> List<Double>>(
                    { delay(5_000L); listOf(1.0, 2.0) },
                    { delay(100L); listOf(3.0, 4.0) },
                    { emptyList() }
                ), timeoutMs = 4_500L) { it.size >= 2 }
            assertEquals(listOf(3.0, 4.0), valor)
            assertTrue(System.currentTimeMillis() - inicio
                < 3_000L)
        }

    @Test fun prioridadVisibleCancelaPrecarga() =
        runBlocking {
            var termino = false
            val trabajo = async {
                delay(5_000L); termino = true
            }
            CargaRapida181.registrarPrecarga181(trabajo)
            CargaRapida181.prioridadVisible181()
            delay(300L)
            assertTrue(trabajo.isCancelled)
            assertFalse(termino)
        }

    @Test fun integracionYVersion181() {
        fun leer(ruta: String) =
            File("src/main/java/com/dujani/fenxi/$ruta")
                .readText()
        val red = leer("datos/RedDescargas.kt")
        assertTrue(red.contains("cachePrimero181"))
        assertTrue(red.contains("primeraValida181"))
        assertTrue(red.contains("precio181:"))
        val vm = leer("MainActivity.kt")
        assertTrue(vm.contains("precargar181()"))
        assertTrue(vm.contains("Prioridad181.FONDO"))
        val detalle = leer("diseno/PrimitivasPantallasUi.kt")
        assertTrue(detalle.contains("prioridadVisible181()"))
        // Rust indicadores con respaldo Kotlin (fase 177).
        val rust = leer("nucleo/MotorRust115.kt")
        assertTrue(rust.contains("sma177"))
        assertTrue(rust.contains("vwap177"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
