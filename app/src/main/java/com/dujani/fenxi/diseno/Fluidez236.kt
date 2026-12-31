// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import android.view.Choreographer

/**
 * Fase 236 fluidez: medicion real de frames
 * trabados con Choreographer. Cuenta frames de
 * mas de 32 ms (perdida visible) y de mas de
 * 100 ms (traba fuerte) desde que se instala;
 * el resumen se muestra en Autodiagnostico y el
 * modo fluidez se activa solo si las trabas
 * fuertes se repiten, sin quitar diseno visible:
 * los efectos se pausan fuera de pantalla.
 */
object Fluidez236 {
    @Volatile var frames: Long = 0
        private set
    @Volatile var trabados32: Long = 0
        private set
    @Volatile var trabados100: Long = 0
        private set
    @Volatile var peorMs: Long = 0
        private set
    @Volatile private var instalado = false
    private var anteriorNs = 0L

    /** Modo fluidez: muchas trabas fuertes. */
    val modoFluidez: Boolean
        get() = trabados100 >= 20

    fun instalar() {
        if (instalado) return
        instalado = true
        val coreografo = Choreographer.getInstance()
        lateinit var paso: Choreographer.FrameCallback
        paso = Choreographer.FrameCallback { ahoraNs ->
            if (anteriorNs > 0) {
                val ms = (ahoraNs - anteriorNs) / 1_000_000
                frames++
                if (ms > 32) trabados32++
                if (ms > 100) trabados100++
                if (ms > peorMs) peorMs = ms
            }
            anteriorNs = ahoraNs
            coreografo.postFrameCallback(paso)
        }
        coreografo.postFrameCallback(paso)
    }

    fun resumen(): String =
        if (frames == 0L) "sin medir todavia"
        else "$frames frames · $trabados32 trabados " +
            ">32 ms · $trabados100 fuertes >100 ms · " +
            "peor $peorMs ms" +
            if (modoFluidez)
                " · MODO FLUIDEZ ACTIVO (efectos " +
                    "pausados fuera de pantalla)"
            else ""
}
