// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas

/**
 * Fase 185: demanda arriba y oferta abajo, invertido a la
 * captura de Dujani, en la primera vela activa del lado
 * derecho de la grafica, con las cantidades de cuanto esta
 * valiendo en ese momento la oferta y la demanda.
 *
 * Los montos salen del libro de ordenes real que ya carga la
 * grafica cada 5 segundos: la demanda es el mejor precio de
 * compra (bid mas alto) y la oferta es el mejor precio de
 * venta (ask mas bajo), cada uno con su cantidad real en ese
 * nivel. Sin libro real no se inventa ningun monto: se
 * declara el motivo exacto.
 */
object OfertaDemanda185 {

    data class Placa185(
        val demandaPrecio: Double?,
        val demandaCantidad: Double?,
        val ofertaPrecio: Double?,
        val ofertaCantidad: Double?,
        val motivo: String = "") {
        val hayDato: Boolean
            get() = demandaPrecio != null || ofertaPrecio != null
        /** Diferencia oferta - demanda, solo con ambos reales. */
        val diferencia: Double?
            get() = if (demandaPrecio != null &&
                ofertaPrecio != null)
                ofertaPrecio - demandaPrecio else null
    }

    fun calcular(
        libro: List<Indicadores121.NivelLibro>): Placa185 {
        val demanda = libro.filter { it.compra && it.precio > 0 }
            .maxByOrNull { it.precio }
        val oferta = libro.filter { !it.compra && it.precio > 0 }
            .minByOrNull { it.precio }
        return Placa185(
            demandaPrecio = demanda?.precio,
            demandaCantidad = demanda?.cantidad,
            ofertaPrecio = oferta?.precio,
            ofertaCantidad = oferta?.cantidad,
            motivo = when {
                demanda != null && oferta != null -> ""
                libro.isEmpty() -> "SIN LIBRO"
                demanda == null -> "SIN DEMANDA"
                else -> "SIN OFERTA"
            })
    }

    /** Monto con decimales segun su tamano, sin cortar. */
    fun monto(precio: Double?): String {
        if (precio == null || precio <= 0) return "—"
        val decimales = when {
            precio >= 1000 -> 1
            precio >= 10 -> 2
            precio >= 1 -> 3
            precio >= 0.01 -> 4
            else -> 6
        }
        return "%.${decimales}f".format(precio)
    }

    fun filaDemanda(placa: Placa185): String =
        "Demanda " + monto(placa.demandaPrecio)

    fun filaOferta(placa: Placa185): String =
        "Oferta " + monto(placa.ofertaPrecio)
}
