// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

/** Fase 250: ANACRONIA en formato de botones como
 *  Secciones, tres columnas, mismo diseno de placas.
 *  Cada apartado es un boton separado, sin unificar
 *  ninguno (decision de Dujani del 2026-12-31): el
 *  boton muestra titulo y dato principal y al tocarlo
 *  se despliega el texto completo tal cual, sin
 *  resumir, sin quitar evidencias y sin cambiar
 *  numeros. Solo cambia la presentacion: calculos,
 *  decision, simulador y TradingAgents intactos. */
object Anacronia250Core {
    const val COLUMNAS250 = 3

    /** Titulo del boton: nombre sin los dos puntos
     *  finales de la placa ancha anterior. */
    fun titulo250(nombre: String): String =
        nombre.trim().removeSuffix(":").trim()

    /** Dato principal del boton: primer tramo del
     *  valor completo antes del separador, acotado
     *  para que quepa en tres columnas sin pared de
     *  texto; el texto entero va en el detalle. */
    fun principal250(valor: String): String {
        val primero = valor.substringBefore(" · ")
            .trim().ifBlank { valor.trim() }
        return if (primero.length <= 44) primero
        else primero.take(43).trimEnd() + "…"
    }

    /** Clave de icono industrial por apartado. */
    fun icono250(nombre: String): String =
        when (titulo250(nombre).uppercase()) {
            "DECISIÓN" -> "decision"
            "CONFIRMACIÓN DE ENTRADA" -> "confirmacion"
            "TU POSICIÓN EN PAPEL" -> "posicion"
            "DIRECCIÓN" -> "direccion"
            "OBJETIVO" -> "objetivo"
            "A FAVOR" -> "favor"
            "EN CONTRA" -> "contra"
            "INVALIDACIÓN" -> "invalidacion"
            "GANAS" -> "ganas"
            "PIERDES" -> "pierdes"
            "TOCÓ EL OBJETIVO" -> "toco"
            "NEUTRO" -> "neutro"
            "NO TOCÓ OBJETIVO" -> "noToco"
            "OPERACIÓN RECOMENDADA" -> "operacion"
            "CERRAR OPERACIÓN" -> "cerrar"
            "TAMAÑO CON TUS AJUSTES" -> "tamano"
            else -> "analisis"
        }
}
