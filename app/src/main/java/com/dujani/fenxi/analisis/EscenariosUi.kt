// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis
import com.dujani.fenxi.UiState
import com.dujani.fenxi.noticias.Expediente
import com.dujani.fenxi.nucleo.ACTIVOS
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.diseno.BarraSegmentada22
import com.dujani.fenxi.diseno.Rejilla22
import com.dujani.fenxi.diseno.Subtarjetas22
import com.dujani.fenxi.diseno.TrioStats22



// ---------- Fase 8 UI: clon de fase08-*.webp ----------
// Fase 22: filas densas badge/mini-velas, TrioStats22,
// Subtarjetas22 Evidencias|Invalidación, Rejilla22 de 3 col
// en Simulador/Informes y BarraSegmentada22 de niveles.
// Escenarios (ALCISTA/NEUTRAL/BAJISTA con PROBABILIDAD estimada,
// Evidencias, Invalidación y Objetivo), Oportunidades y Riesgos con
// SCORE/RIESGO y mini-velas, Simulador (Parámetros, Capital, Riesgo
// Conservador/Moderado/Agresivo, Horizonte, Resultado por escenario,
// Ejecutar simulación) e Informes y memoria histórica (DIARIO/
// SEMANAL/IA, Historial de escenarios, Investigación profunda,
// Iniciar investigación). Datos reales; la imagen es concepto.

private fun defsConPrecio(state: UiState): List<AssetDef> {
    val extra = state.ajustes.seguidosExtraDefs()
    return (ACTIVOS + extra).distinctBy { it.id }
        .filter { state.quotes.containsKey(it.id) }
}

private fun cierresDe(state: UiState, assetId: String): List<Double> =
    state.series.firstOrNull { it.assetId == assetId }
        ?.puntos?.sortedBy { it.diaEn }?.map { it.cierre } ?: emptyList()

private fun expedientesDe(state: UiState, def: AssetDef): List<Expediente> =
    state.expedientes.filter { e ->
        def.id in e.activos || def.simbolo in e.activos
    }

// ---------- Simulador ----------

// ---------- Informes, memoria e investigación ----------

