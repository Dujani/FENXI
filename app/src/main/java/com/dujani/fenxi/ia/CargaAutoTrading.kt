// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

/** Fase 217: inventario oculto con resumen vivo,
 *  carga al entrar y simulador visible. Accion real
 *  de resolucion para cada recurso no usado. */
object Fase217Core {
    fun resumen217(usados: Int, total: Int): String =
        "$usados USADOS · ${total - usados} NO USADOS"

    fun accionResolver217(nombre: String): String = when {
        nombre.startsWith("ANACRON") ->
            "CALCULAR AHORA"
        nombre.startsWith("IA") ||
            nombre.contains("FREELLMAPI") ||
            nombre.contains("MODELO LOCAL") ||
            nombre.contains("ONLINE") ||
            nombre.contains("NUBE") ->
            "RESOLVER EN AJUSTES DE IA"
        nombre.startsWith("INDICADORES") ->
            "CARGAR VELAS AHORA"
        nombre.startsWith("BALLENAS") ->
            "CARGAR BALLENAS AHORA"
        nombre.startsWith("FLUJOS") ->
            "CARGAR FLUJOS AHORA"
        nombre.startsWith("NOTICIAS") ->
            "IR A NOTICIAS"
        nombre.startsWith("CALENDARIO") ->
            "CARGAR CALENDARIO AHORA"
        nombre.startsWith("MIEDO") ->
            "RECARGAR AHORA"
        else -> "RECALCULAR AHORA"
    }
}
