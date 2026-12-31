// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.trading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.UiState
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.nucleo.AssetDef
import kotlin.math.abs

/**
 * Fase 237: metodologia TradingAgents adaptada a
 * FENXI (TauricResearch/TradingAgents, Apache 2.0,
 * citado en Acerca de; codigo propio, sin copiar
 * el suyo). Cuatro analistas con datos reales ya
 * cargados en la aplicacion, investigadores
 * alcista y bajista debatiendo con esa evidencia,
 * un juez que resuelve y entra en ANACRONIA como
 * UN SOLO voto de grupo sin doble voto, trader con
 * entrada/stop/objetivo de la senal real del
 * simulador, riesgo conservador/neutral/agresivo
 * debatiendo y gestor de portafolio con decision
 * final en Auto Trading y Detalle. Sin ejecutor de
 * ordenes reales: solo propuesta en papel. Sin
 * dato real, el analista declara SIN DATO y no
 * vota; nada se inventa.
 */
object TradingAgents237 {

    data class Analista237(val nombre: String,
        val puntuacion: Double?, val detalle: String)

    data class Resultado237(
        val analistas: List<Analista237>,
        val fuerzaAlcista: Double,
        val fuerzaBajista: Double,
        val juez: Double?,
        val dividido: Boolean,
        val decision: String,
        val trader: String,
        val riesgoConservador: String,
        val riesgoNeutral: String,
        val riesgoAgresivo: String,
        val gestor: String) {
        /** Un solo voto para ANACRONIA. */
        val votoAnacronia: Double? get() =
            if (dividido) 0.0 else juez
    }

    private fun fmt237(x: Double): String =
        "%+.0f".format(x)

    fun analizar237(
        simbolo: String,
        precio: Double?,
        variacion24h: Double?,
        volumenRatio: Double?,
        eventosMacroProximos: Int?,
        miedoCodicia: Int?,
        ballenasCompraUsd: Double,
        ballenasVentaUsd: Double,
        noticiasPositivas: Int,
        noticiasNegativas: Int,
        noticiasNeutras: Int,
        serie: List<Double>,
        senal: Senal52?): Resultado237 {
        // Analista fundamental: mercado y calendario
        // reales cargados (variacion, volumen frente
        // a su media y eventos macro proximos como
        // riesgo declarado). Formula visible.
        val fundamental = if (precio == null ||
                precio <= 0 || variacion24h == null)
            Analista237("ANALISTA FUNDAMENTAL", null,
                "SIN DATO · SIN PRECIO REAL DE " +
                simbolo + " CARGADO TODAVIA")
        else {
            val base = (variacion24h.coerceIn(-10.0, 10.0) * 5)
            val vol = volumenRatio?.let {
                ((it - 1.0).coerceIn(-1.0, 2.0) * 15) } ?: 0.0
            val cal = eventosMacroProximos?.let {
                -minOf(it, 3) * 5.0 } ?: 0.0
            Analista237("ANALISTA FUNDAMENTAL",
                (base + vol + cal).coerceIn(-100.0, 100.0),
                "VARIACION 24H REAL " +
                "%.2f".format(variacion24h) + " % · " +
                (volumenRatio?.let {
                    "VOLUMEN %.2fX SU MEDIA".format(it) }
                    ?: "SIN VOLUMEN REAL") + " · " +
                (eventosMacroProximos?.let {
                    it.toString() +
                    " EVENTO(S) MACRO PROXIMO(S) " +
                    "COMO RIESGO" }
                    ?: "CALENDARIO SIN DATO") +
                " · FORMULA DECLARADA, NO CERTEZA")
        }
        // Analista de sentimiento: miedo/codicia real
        // y flujo neto de ballenas reales cargadas.
        val sentimiento = if (miedoCodicia == null &&
                ballenasCompraUsd + ballenasVentaUsd <= 0)
            Analista237("ANALISTA DE SENTIMIENTO", null,
                "SIN DATO · SIN MIEDO/CODICIA NI " +
                "BALLENAS DE " + simbolo + " CARGADOS")
        else {
            val mc = miedoCodicia?.let {
                (it - 50) * 1.6 } ?: 0.0
            val totalB = ballenasCompraUsd +
                ballenasVentaUsd
            val flujo = if (totalB > 0)
                (ballenasCompraUsd - ballenasVentaUsd) /
                    totalB * 60 else 0.0
            Analista237("ANALISTA DE SENTIMIENTO",
                (mc + flujo).coerceIn(-100.0, 100.0),
                (miedoCodicia?.let {
                    "MIEDO/CODICIA REAL " + it }
                    ?: "MIEDO/CODICIA SIN DATO") +
                " · BALLENAS COMPRA/VENTA REALES " +
                "CARGADAS, FLUJO NETO " + fmt237(flujo))
        }
        // Analista de noticias: clasificacion real
        // ya hecha en Noticias para este activo.
        val totalN = noticiasPositivas +
            noticiasNegativas + noticiasNeutras
        val noticias = if (totalN == 0)
            Analista237("ANALISTA DE NOTICIAS", null,
                "SIN DATO · SIN NOTICIAS DE " + simbolo +
                " CLASIFICADAS TODAVIA")
        else Analista237("ANALISTA DE NOTICIAS",
            ((noticiasPositivas - noticiasNegativas)
                .toDouble() / totalN * 100)
                .coerceIn(-100.0, 100.0),
            noticiasPositivas.toString() +
            " POSITIVA(S), " + noticiasNegativas +
            " NEGATIVA(S), " + noticiasNeutras +
            " NEUTRA(S) DE " + simbolo +
            " CLASIFICADAS EN NOTICIAS")
        // Analista tecnico: medias y momentum de la
        // serie real de la grafica.
        val tecnico = if (serie.size < 20)
            Analista237("ANALISTA TECNICO", null,
                "SIN DATO · SOLO " + serie.size +
                " CIERRES REALES, FALTAN 20")
        else {
            val corta = serie.takeLast(5).average()
            val larga = serie.takeLast(20).average()
            val mom = (serie.last() /
                serie[serie.size - 10] - 1) * 100
            val cruces = if (larga > 0)
                (corta / larga - 1) * 1000 else 0.0
            Analista237("ANALISTA TECNICO",
                (cruces + mom * 4)
                    .coerceIn(-100.0, 100.0),
                "MEDIA CORTA/LARGA Y MOMENTUM DE " +
                serie.size + " CIERRES REALES DE " +
                "LA GRAFICA · MOMENTUM " +
                "%.2f".format(mom) + " %")
        }
        val analistas = listOf(fundamental,
            sentimiento, noticias, tecnico)
        val conDato = analistas.mapNotNull {
            it.puntuacion }
        val alcista = conDato.filter { it > 0 }.sum()
        val bajista = conDato.filter { it < 0 }
            .sumOf { abs(it) }
        val juez = if (conDato.isEmpty()) null
            else conDato.average()
                .coerceIn(-100.0, 100.0)
        val dividido = juez != null &&
            alcista >= 40 && bajista >= 40 &&
            abs(juez) < 25
        val decision = when {
            juez == null ->
                "NO ENTRAR · SIN ANALISTAS CON " +
                "DATO REAL TODAVIA"
            dividido ->
                "NO ENTRAR · DEBATE DIVIDIDO " +
                "ALCISTA " + fmt237(alcista) +
                " CONTRA BAJISTA " +
                fmt237(-bajista) +
                ", EL JUEZ NO FUERZA ENTRADA"
            juez >= 25 ->
                "JUEZ ALCISTA " + fmt237(juez) +
                " · COMPRAR/LARGO SI ANACRONIA " +
                "Y EL SIMULADOR COINCIDEN"
            juez <= -25 ->
                "JUEZ BAJISTA " + fmt237(juez) +
                " · VENDER/CORTO SI ANACRONIA " +
                "Y EL SIMULADOR COINCIDEN"
            else ->
                "NO ENTRAR · JUEZ SIN VENTAJA " +
                "CLARA " + fmt237(juez) }
        val trader = if (senal == null)
            "TRADER: SIN SERIE SUFICIENTE PARA " +
            "PROPUESTA · PRÓXIMAMENTE"
        else "TRADER: ENTRADA " +
            dinero52(senal.entrada) + " · STOP " +
            dinero52(senal.stopLoss) +
            " · OBJETIVO " +
            dinero52(senal.takeProfit) +
            " · SIMULADOR " + senal.confianza +
            "% · R/B " +
            "%.1f".format(senal.riesgoBeneficio) +
            " · SIN ORDEN REAL"
        fun riesgo(nombre: String, pct: String,
            exigencia: String): String =
            nombre + ": ARRIESGAR " + pct +
            " DEL CAPITAL EN PAPEL, " + exigencia
        val gestor = when {
            juez == null || dividido ||
                abs(juez) < 25 ->
                "GESTOR DE PORTAFOLIO: NO ENTRAR, " +
                "SE ESPERA EVIDENCIA; NADA SE " +
                "EJECUTA"
            senal == null ->
                "GESTOR DE PORTAFOLIO: SIN " +
                "PROPUESTA DEL TRADER TODAVIA"
            (juez > 0) != (senal.direccion == "LONG") ->
                "GESTOR DE PORTAFOLIO: NO ENTRAR, " +
                "JUEZ Y SIMULADOR NO COINCIDEN"
            else ->
                "GESTOR DE PORTAFOLIO: PROPUESTA " +
                "EN PAPEL APROBADA PARA TU " +
                "DECISION, SIN ORDEN REAL" }
        return Resultado237(analistas, alcista,
            bajista, juez, dividido, decision,
            trader,
            riesgo("RIESGO CONSERVADOR", "0.5 %",
                "SOLO CON JUEZ Y SIMULADOR " +
                "COINCIDIENDO"),
            riesgo("RIESGO NEUTRAL", "1 %",
                "CON CONFIRMACION DE ENTRADA"),
            riesgo("RIESGO AGRESIVO", "2 %",
                "ACEPTA MAS RUIDO, STOP " +
                "OBLIGATORIO"),
            gestor)
    }

    /** Desde el estado real ya cargado. */
    fun desdeEstado237(state: UiState,
        def: AssetDef, serie: List<Double>,
        senal: Senal52?): Resultado237 {
        val q = state.quotes[def.id]
        val ahora = System.currentTimeMillis()
        val eventos = if (state.eventosMacro.isEmpty())
            null else state.eventosMacro.count {
                it.instanteEn >= ahora }
        val ballenas = state.movimientosBallenas
            .filter { it.assetId == def.id }
        val compra = ballenas.filter {
            it.tipo.name == "COMPRA_GRANDE" ||
            it.tipo.name == "DESDE_EXCHANGE" }
            .sumOf { it.valorUsd ?: it.cantidad }
        val venta = ballenas.filter {
            it.tipo.name == "VENTA_GRANDE" ||
            it.tipo.name == "HACIA_EXCHANGE" }
            .sumOf { it.valorUsd ?: it.cantidad }
        val relacionadas = state.news.filter { n ->
            val t = (n.titulo + " " + n.resumen)
                .uppercase()
            def.simbolo.uppercase() in t ||
                def.nombre.uppercase() in t }
        var pos = 0; var neg = 0; var neu = 0
        relacionadas.forEach { n ->
            val c = state.clasificacionNoticiasIa217[
                n.enlace]?.uppercase() ?: ""
            when {
                "POSITIV" in c -> pos++
                "NEGATIV" in c -> neg++
                c.isNotBlank() -> neu++
            }
        }
        return analizar237(def.simbolo, q?.precio,
            q?.variacion24h, q?.volumenRatio,
            eventos, state.miedoCodicia?.valor,
            compra, venta, pos, neg, neu,
            serie.ifEmpty { q?.serie ?: emptyList() },
            senal)
    }
}

@Composable
fun PanelTradingAgents237(state: UiState,
    def: AssetDef, serie: List<Double>,
    senal: Senal52?) {
    // Fase 239 fluidez: resultado recordado por
    // activo/serie/senal; antes se recalculaba
    // en cada recomposicion (cada tick).
    val r = androidx.compose.runtime.remember(
        def.id, serie, senal,
        state.miedoCodicia?.valor,
        state.clasificacionNoticiasIa217.size) {
        TradingAgents237.desdeEstado237(
            state, def, serie, senal) }
    Placa43(Modifier.fillMaxWidth(),
        acento = Ambar41) { Column {
        Text("TRADINGAGENTS · FIRMA DE ANALISIS",
            color = Crema42, fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold)
        r.analistas.forEach { a ->
            Text(a.nombre + ": " +
                (a.puntuacion?.let {
                    "%+.0f".format(it) }
                    ?: "SIN DATO") + " · " + a.detalle,
                color = when {
                    a.puntuacion == null -> Rojo43
                    a.puntuacion > 10 -> Verde43
                    a.puntuacion < -10 -> Rojo43
                    else -> Suave43 },
                fontSize = 12.sp)
        }
        Text("INVESTIGADOR ALCISTA: FUERZA " +
            "%+.0f".format(r.fuerzaAlcista) +
            " CON LA EVIDENCIA DE ARRIBA",
            color = Verde43, fontSize = 12.sp)
        Text("INVESTIGADOR BAJISTA: FUERZA " +
            "%+.0f".format(-r.fuerzaBajista) +
            " CON LA EVIDENCIA DE ARRIBA",
            color = Rojo43, fontSize = 12.sp)
        Text("JUEZ: " + r.decision,
            color = if (r.dividido ||
                r.juez == null) Rojo43
                else if (r.juez > 0) Verde43
                else Rojo43,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold)
        Text(r.trader, color = Suave43,
            fontSize = 12.sp)
        Text(r.riesgoConservador, color = Suave43,
            fontSize = 12.sp)
        Text(r.riesgoNeutral, color = Suave43,
            fontSize = 12.sp)
        Text(r.riesgoAgresivo, color = Suave43,
            fontSize = 12.sp)
        Text(r.gestor, color = Crema42,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold)
        Text("UN SOLO VOTO EN ANACRONIA, SIN " +
            "DOBLE VOTO · SIN ORDENES REALES",
            color = Suave43, fontSize = 11.sp)
    } }
}
