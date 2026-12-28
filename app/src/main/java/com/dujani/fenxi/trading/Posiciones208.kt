// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import com.dujani.fenxi.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.nucleo.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.max

/** Fase 208: Posiciones/Activos en el sitio de las seis
 *  tarjetas del panel, con el acomodo de la captura de
 *  Dujani y datos paper reales de la posicion abierta.
 *  Margen = monto nocional / apalancamiento (la misma
 *  fuente de margenUsado); ROI = PNL no realizado /
 *  margen; tasa de margen = margen / (margen + PNL) x
 *  100, declarada en la tarjeta; liquidacion estimada
 *  con el calculo ya existente de Posicion52. Sin
 *  posicion no se inventa ningun numero. */
object Posiciones208 {
    fun margen208(p: Posicion52): Double =
        p.montoUsd / max(1, p.apalancamiento)
    fun roi208(p: Posicion52, marca: Double): Double? {
        val m = margen208(p)
        return if (m > 0) p.pnl(marca) / m * 100.0 else null
    }
    fun tasaMargen208(p: Posicion52, marca: Double): Double? {
        val m = margen208(p)
        val saldo = m + p.pnl(marca)
        return if (saldo > 0) m / saldo * 100.0 else 100.0
    }
    fun par208(p: Posicion52): String {
        val def = ACTIVOS.firstOrNull { it.simbolo == p.simbolo }
        return if (def?.categoria == Categoria.CRIPTO)
            p.simbolo + "USDT" else p.simbolo
    }
    fun tipoMercado208(p: Posicion52): String = when (p.mercado) {
        Mercado52.FUTUROS -> "Perp."
        Mercado52.SPOT -> "Spot"
        Mercado52.MARGEN -> "Margen"
    }
    fun margenTipo208(tipo: String): String =
        if (tipo == "CROSS") "Cruzado" else "Aislado"
}

@Composable
fun PosicionesActivos208(e: EstadoTrading52,
                         precios: Map<String, Double>,
                         pestana: String,
                         alElegir: (String) -> Unit) {
    Placa43(Modifier.fillMaxWidth()) { Column {
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            listOf("POSICIONES", "ACTIVOS").forEach { nombre ->
                val activa = pestana == nombre
                Column(Modifier.clickable { alElegir(nombre) }) {
                    Text(nombre, color = if (activa) Crema42 else Suave43,
                        fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(3.dp))
                    Box(Modifier.width(86.dp).height(3.dp)
                        .background(if (activa) Ambar41
                            else Suave43.copy(alpha = 0.25f)))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (pestana == "ACTIVOS") {
            // Saldos paper de la misma fuente unica, sin
            // repetir las seis tarjetas ni dinero real.
            FilaSaldo208("USD · DISPONIBLE PAPER",
                dinero52(e.disponible) + " USD")
            FilaSaldo208("USD · MARGEN USADO PAPER",
                dinero52(e.margenUsado()) + " USD")
            e.posiciones.forEach { p ->
                FilaSaldo208(p.simbolo + " · EN POSICIÓN PAPER",
                    formatoNumero(p.cantidad, 6) + " " + p.simbolo)
            }
            if (e.posiciones.isEmpty()) Text(
                "SIN POSICIONES PAPER: SOLO SALDO USD PAPER.",
                color = Suave43, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        } else if (e.posiciones.isEmpty()) {
            Text("SIN POSICIONES PAPER ABIERTAS",
                color = Ambar41, fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold)
            Text("Cuando abras una operación Paper aparecerá " +
                "aquí con su PNL, ROI, tamaño, margen, tasa " +
                "de margen, entrada, marca y liquidación. " +
                "Dinero real bloqueado.",
                color = Suave43, fontSize = 12.sp)
        } else {
            e.posiciones.forEach { p ->
                TarjetaPosicion208(p, precios[p.simbolo], e.margenTipo)
                Spacer(Modifier.height(10.dp))
            }
        }
    } }
}

@Composable
private fun FilaSaldo208(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, color = Suave43, fontSize = 12.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(valor, color = Crema42, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun DatoPos208(etiqueta: String, valor: String,
                       color: androidx.compose.ui.graphics.Color,
                       modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(etiqueta, color = Suave43, fontSize = 11.sp,
            fontWeight = FontWeight.Bold)
        Text(valor, color = color, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun TarjetaPosicion208(p: Posicion52, marca: Double?,
                       margenTipo: String) {
    val ctx = LocalContext.current
    val pnl = marca?.let { p.pnl(it) }
    val roi = marca?.let { Posiciones208.roi208(p, it) }
    val tasa = marca?.let { Posiciones208.tasaMargen208(p, it) }
    val colorPnl = when {
        pnl == null -> Rojo43
        pnl >= 0 -> Verde43
        else -> Rojo43
    }
    val colorTasa = when {
        tasa == null -> Rojo43
        tasa >= 90.0 -> Rojo43
        tasa >= 50.0 -> Ambar41
        else -> Verde43
    }
    val def = ACTIVOS.firstOrNull { it.simbolo == p.simbolo }
    val decimales = def?.decimales ?: 2
    fun precio208(v: Double?): String = v?.let {
        formatoNumero(it, max(decimales, 2)) } ?: "SIN DATO"
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoActivo43(p.simbolo)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(Posiciones208.par208(p) + "  " +
                    Posiciones208.tipoMercado208(p),
                    color = Crema42, fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(Posiciones208.margenTipo208(margenTipo) +
                    "  " + p.apalancamiento + "x · " +
                    p.lado.name + " · PAPER",
                    color = Suave43, fontSize = 12.sp,
                    fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Filled.Warning, null, tint = colorTasa,
                modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Filled.Share, "Compartir posición",
                tint = Ambar41,
                modifier = Modifier.size(24.dp).clickable {
                    val texto = "FĒNXĪ · Posición Paper " +
                        Posiciones208.par208(p) + " " +
                        Posiciones208.tipoMercado208(p) + " " +
                        Posiciones208.margenTipo208(margenTipo) +
                        " " + p.apalancamiento + "x " + p.lado.name +
                        "\nPNL no realizado (USD): " +
                        (pnl?.let { dinero52(it) } ?: "SIN DATO") +
                        "\nROI: " + (roi?.let {
                            "%+.2f %%".format(it) } ?: "SIN DATO") +
                        "\nEntrada: " + precio208(p.precioEntrada) +
                        " · Marca: " + precio208(marca)
                    runCatching {
                        ctx.startActivity(android.content.Intent
                            .createChooser(
                                android.content.Intent(
                                    android.content.Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(android.content.Intent
                                        .EXTRA_TEXT, texto),
                                "Compartir posición Paper"))
                    }
                })
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("PNL no realizado (USD)", color = Suave43,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(pnl?.let { dinero52(it) }
                    ?: "PRÓXIMAMENTE · SIN MARCA",
                    color = colorPnl, fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("ROI", color = Suave43, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
                Text(roi?.let { "%+.2f %%".format(it) } ?: "SIN DATO",
                    color = colorPnl, fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatoPos208("Tamaño (" + p.simbolo + ")",
                formatoNumero(abs(p.cantidad), 6), Crema42,
                Modifier.weight(1f))
            DatoPos208("Margen (USD)",
                formatoNumero(Posiciones208.margen208(p), 2),
                Crema42, Modifier.weight(1f))
            DatoPos208("Tasa de margen",
                tasa?.let { "%.2f %%".format(it) } ?: "SIN DATO",
                colorTasa, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatoPos208("Precio de entrada (USD)",
                precio208(p.precioEntrada), Crema42,
                Modifier.weight(1f))
            DatoPos208("Precio de marca", precio208(marca),
                if (marca == null) Rojo43 else Crema42,
                Modifier.weight(1f))
            DatoPos208("Precio liq. (USD)",
                p.precioLiquidacion()?.let { precio208(it) }
                    ?: "SIN LIQ. 1x",
                Ambar41, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Text("CÁLCULO PAPER: MARGEN = MONTO / APALANCAMIENTO · " +
            "ROI = PNL / MARGEN · TASA = MARGEN / (MARGEN + PNL) · " +
            "LIQ. ESTIMADA SEGÚN LADO Y APALANCAMIENTO. " +
            "DINERO REAL BLOQUEADO.",
            color = Suave43, fontSize = 10.sp,
            fontWeight = FontWeight.Bold)
    }
}
