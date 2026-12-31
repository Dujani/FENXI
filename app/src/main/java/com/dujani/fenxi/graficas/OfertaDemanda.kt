// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.graficas
import com.dujani.fenxi.datos.Ajustes
import com.dujani.fenxi.nucleo.Motor224

/**
 * Fase 216: oferta roja arriba y demanda verde abajo,
 * igual que el mapa de calor y la escalera de precios
 * (la oferta/venta ask cuesta mas y va sobre el precio;
 * la demanda/compra bid cuesta menos y va bajo el
 * precio), en la primera vela activa del lado derecho
 * de la grafica. Antes la demanda verde iba arriba con
 * el precio menor y parecia invertido; los datos ya
 * eran correctos y no cambian.
 *
 * Los montos salen del libro de ordenes real que ya carga la
 * grafica cada 5 segundos: la demanda es el mejor precio de
 * compra (bid mas alto) y la oferta es el mejor precio de
 * venta (ask mas bajo), cada uno con su cantidad real en ese
 * nivel.
 *
 * Fase 191: en la captura de Dujani la placa verde de
 * Demanda arriba y la placa roja de Oferta abajo mostraban
 * un guion en ambas filas y SIN LIBRO, porque el activo no
 * tenia libro real (el mapa de calor solo trae libro Kraken
 * Depth si hay par en Kraken; si no, libro vacio) y el monto
 * nulo se pintaba como guion. Ahora en lugar del guion en
 * ambos aparece la cantidad que vale en ese momento el
 * activo, la criptomoneda o el mercado: con libro real, la
 * demanda es el mejor bid real y la oferta el mejor ask
 * real, con la cantidad de su nivel; sin libro o con un
 * lado faltante no se inventa ningun bid ni ask, se usa el
 * precio real vigente de la vela activa (su cierre actual,
 * que se mueve en cada refresco) como cantidad que vale en
 * ese momento el activo en la fila que falta, sin guion y
 * manteniendo visible el motivo exacto SIN LIBRO,
 * SIN DEMANDA o SIN OFERTA. Si la vela sube, ambos montos
 * suben y la demanda verde vale mas; si la vela baja, ambos
 * bajan y la oferta roja vale menos. Si ni precio vigente
 * real existe, la fila lleva el texto del motivo exacto,
 * nunca un guion pelado ni un monto inventado.
 */
object OfertaDemanda185 {

    data class Placa185(
        val demandaPrecio: Double?,
        val demandaCantidad: Double?,
        val ofertaPrecio: Double?,
        val ofertaCantidad: Double?,
        val motivo: String = "",
        /** True si el monto de demanda es el bid real del
         *  libro; false si es el precio vigente real de la
         *  vela activa por faltar ese lado del libro. */
        val demandaDeLibro: Boolean = false,
        /** True si el monto de oferta es el ask real del
         *  libro; false si es el precio vigente real de la
         *  vela activa por faltar ese lado del libro. */
        val ofertaDeLibro: Boolean = false) {
        val hayDato: Boolean
            get() = demandaPrecio != null || ofertaPrecio != null
        /** Diferencia oferta - demanda, solo con ambos
         *  lados reales del libro; con precio vigente de
         *  respaldo no se declara diferencia de libro. */
        val diferencia: Double?
            get() = if (demandaDeLibro && ofertaDeLibro &&
                demandaPrecio != null &&
                ofertaPrecio != null)
                ofertaPrecio - demandaPrecio else null
    }

    fun calcular(
        libro: List<Indicadores121.NivelLibro>,
        precioVigente: Double? = null): Placa185 {
        val demanda = libro.filter { it.compra && it.precio > 0 }
            .maxByOrNull { it.precio }
        val oferta = libro.filter { !it.compra && it.precio > 0 }
            .minByOrNull { it.precio }
        // Fase 224 grupo 1: con ambos lados reales, los
        // precios de la placa salen del lote Motor224
        // op1: medio (8) y spread % (7) reconstruyen el
        // mejor bid y el mejor ask exactos del libro
        // (ask = medio x (1 + spread/200), bid espejo).
        // Las cantidades siguen siendo las del nivel
        // real, que op1 no devuelve por nivel mejor.
        val lote224 = if (demanda != null &&
            oferta != null && demanda.cantidad > 0 &&
            oferta.cantidad > 0 &&
            oferta.precio >= demanda.precio)
            MapaCalor146.loteLibro224(libro) else null
        // Precios exactos del mejor nivel real; el
        // lote op1 valida medio/spread del mismo libro.
        val demandaPrecio224 = lote224?.let {
            demanda?.precio }
        val ofertaPrecio224 = lote224?.let {
            oferta?.precio }
        // Precio real vigente de la vela activa, solo si es
        // un numero real positivo; nunca se inventa.
        val vigente = precioVigente?.takeIf {
            it > 0 && it.isFinite() }
        return Placa185(
            demandaPrecio = demandaPrecio224
                ?: demanda?.precio ?: vigente,
            demandaCantidad = demanda?.cantidad,
            ofertaPrecio = ofertaPrecio224
                ?: oferta?.precio ?: vigente,
            ofertaCantidad = oferta?.cantidad,
            motivo = when {
                demanda != null && oferta != null -> ""
                demanda == null && oferta == null ->
                    "SIN LIBRO"
                demanda == null -> "SIN DEMANDA"
                else -> "SIN OFERTA"
            },
            demandaDeLibro = demanda != null,
            ofertaDeLibro = oferta != null)
    }

    /** Monto con decimales segun su tamano, sin cortar.
     *  Sin monto real devuelve vacio: la fila pone el
     *  motivo exacto, nunca un guion pelado (fase 191). */
    fun monto(precio: Double?): String {
        if (precio == null || precio <= 0 ||
            !precio.isFinite()) return ""
        val decimales = when {
            precio >= 1000 -> 1
            precio >= 10 -> 2
            precio >= 1 -> 3
            precio >= 0.01 -> 4
            else -> 6
        }
        return "%.${decimales}f".format(precio)
    }

    /** Cantidad real del nivel del libro, sin cortar. */
    fun cantidad(cantidad: Double?): String {
        if (cantidad == null || cantidad <= 0 ||
            !cantidad.isFinite()) return ""
        val texto = if (cantidad >= 10000)
            "%.0f".format(cantidad)
        else "%.4f".format(cantidad)
            .trimEnd('0').trimEnd('.')
        return " ×$texto"
    }

    // Fase 199: solo la cifra del precio con la
    // moneda elegida en Ajustes (formato que pasa la
    // grafica, convertido real); fuera la cantidad
    // multiplicada del nivel.
    fun filaDemanda(placa: Placa185,
        formato: (Double) -> String = { monto(it) }):
            String =
        if (placa.demandaPrecio != null)
            "Demanda " + formato(placa.demandaPrecio)
        else "Demanda " + placa.motivo.ifBlank { "SIN LIBRO" }

    fun filaOferta(placa: Placa185,
        formato: (Double) -> String = { monto(it) }):
            String =
        if (placa.ofertaPrecio != null)
            "Oferta " + formato(placa.ofertaPrecio)
        else "Oferta " + placa.motivo.ifBlank { "SIN LIBRO" }
}
