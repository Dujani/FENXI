// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias


import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Color
import com.dujani.fenxi.Ambar
import com.dujani.fenxi.Cian
import com.dujani.fenxi.Rojo
import com.dujani.fenxi.TextoSuave
import com.dujani.fenxi.UiState
import com.dujani.fenxi.Verde
import com.dujani.fenxi.nucleo.PuntoGrafico

fun colorEstado(estado: EstadoVerificacion): Color = when (estado) {
    EstadoVerificacion.CONFIRMADA -> Verde
    EstadoVerificacion.PARCIAL -> Cian
    EstadoVerificacion.EN_DESARROLLO -> Ambar
    EstadoVerificacion.NO_VERIFICADA -> TextoSuave
    EstadoVerificacion.DESMENTIDA -> Rojo
}

/** Reacción medida del primer activo enlazado con serie en caché. */
fun reaccionDeExpediente(state: UiState, e: Expediente): Double? {
    val noticiaEn = e.items.minOfOrNull {
        if (it.publicadoEn > 0) it.publicadoEn else it.primeraVistaEn
    } ?: return null
    for (assetId in e.activos) {
        val velas = state.quotes[assetId]?.velas ?: continue
        if (velas.size < 2) continue
        val serie = velas.map { PuntoGrafico(it.tiempoEn, it.cierre) }
        reaccionPrecio(serie, noticiaEn)?.let { return it }
    }
    return null
}

