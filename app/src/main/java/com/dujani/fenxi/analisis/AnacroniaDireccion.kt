// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis
import com.dujani.fenxi.Texto

/**
 * Fase 207: NEUTRO en amarillo y DIRECCIÓN siempre
 * alcista o bajista, por orden de Dujani con su
 * captura del 2026-12-28. TRADING ya dice ENTRAR o
 * NO ENTRAR ahorita; DIRECCIÓN dice hacia dónde va
 * la operación según la fuente única de ANACRONÍA
 * (simulación, indicadores, 68 algoritmos por
 * familias, noticias, aprendizaje, IA, sesiones,
 * miedo y codicia y flujo masivo, un voto por
 * grupo sin doble voto). Aunque el consenso sea
 * débil o las fuentes estén divididas y TRADING
 * diga NO ENTRAR, si existe dirección predominante
 * se declara COMPRAR/LARGO o VENDER/CORTO. Solo
 * sin dirección predominante (consenso cero) o sin
 * dato suficiente se dice PRÓXIMAMENTE en rojo con
 * el motivo exacto, sin inventar compra ni venta.
 */
object Anacronia207 {

    /** Dirección predominante de la decisión con
     *  todo; null honesto si no la hay. */
    fun predominante207(
        r: Anacronia203.Resultado203):
        Anacronia203.Direccion203? = when (r.direccion) {
        Anacronia203.Direccion203.LARGO ->
            Anacronia203.Direccion203.LARGO
        Anacronia203.Direccion203.CORTO ->
            Anacronia203.Direccion203.CORTO
        Anacronia203.Direccion203.NO_ENTRAR -> {
            val c = r.consenso
            when {
                c == null || c == 0.0 -> null
                c > 0 -> Anacronia203.Direccion203.LARGO
                else -> Anacronia203.Direccion203.CORTO
            }
        }
    }

    /** Texto de la fila DIRECCIÓN: solo la operación
     *  predominante, o PRÓXIMAMENTE con motivo. */
    fun textoDireccion207(
        r: Anacronia203.Resultado203): String =
        when (predominante207(r)) {
            Anacronia203.Direccion203.LARGO ->
                "COMPRAR/LARGO"
            Anacronia203.Direccion203.CORTO ->
                "VENDER/CORTO"
            else -> "PRÓXIMAMENTE · " + r.motivo
                .removePrefix("NO ENTRAR · ")
        }
}
