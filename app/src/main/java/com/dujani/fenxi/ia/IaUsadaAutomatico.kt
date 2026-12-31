// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ia

import androidx.compose.foundation.layout.*
import com.dujani.fenxi.nucleo.AssetDef
import com.dujani.fenxi.ajustes.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import com.dujani.fenxi.UiState
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.datos.Ajustes

/** Fase 216: toda la IA configurada analiza el
 *  mercado de verdad. Auditoria fase 215: FreeLLMAPI
 *  interno 3002 y los modelos locales solo se usaban
 *  en Ajustes/probar, Automático nunca los elegia y
 *  Online/Nube solo cambiaban el resumen sin votar.
 *  Ahora cada fuente configurada y disponible se
 *  llama en el analisis, su voto declarado entra
 *  como una sola fuente sin doble voto y el panel
 *  dice USADA AHORA con hora o NO USADA con el
 *  motivo exacto. Sin clave, modelo, servidor o
 *  consentimiento no se inventa ningun uso. */

data class EstadoFuente216(
    val nombre: String,
    val usada: Boolean,
    val motivo: String,
    val horaMs: Long = 0L,
    val voto: Int? = null
)

object Fase216Core {
    /** Cuatro acciones principales de Auto Trading. */
    val acciones216 = listOf(
        "SIMULAR" to "PROBAR SIN ABRIR NADA",
        "OPERAR EN PAPEL" to
            "POSICIONES FALSAS CON PRECIO EN VIVO",
        "ESTRATEGIAS" to
            "REGLAS AUTOMÁTICAS ACTIVAR O PAUSAR",
        "HISTORIAL" to
            "LO QUE YA PASÓ Y CUÁNTO GANASTE O PERDISTE")

    /** Apartado real que abre cada accion: SIMULAR y
     *  OPERAR EN PAPEL viven en Ejecucion (2),
     *  ESTRATEGIAS en 1 e HISTORIAL en 5. Ninguna
     *  funcion se quita; riesgo, conexiones, glosario
     *  y ayuda quedan en el desplegable de ajustes. */
    fun apartadoDeAccion216(accion: Int): Int =
        listOf(2, 2, 1, 5).getOrElse(accion) { 0 }

    /** Mismo camino corto en simulador y dinero real. */
    val pasos216 = listOf(
        "1 ELIGE EL ACTIVO",
        "2 REVISA LA DECISIÓN",
        "3 CONFIRMA EL RESUMEN CORTO",
        "4 SE ABRE O SE SIMULA")

    const val MOTIVO_REAL_BLOQUEADO216 =
        "DINERO REAL · BLOQUEADO: TODAVÍA NO EXISTE " +
            "EJECUTOR SEGURO CON BACKEND, CLAVES SIN " +
            "RETIRO Y TU AUTORIZACIÓN POR EXCHANGE; " +
            "EL CAMINO ES EL MISMO QUE EN SIMULADOR"

    /** Pide el voto declarado en la primera linea
     *  para que entre en la puntuacion, no solo en
     *  el resumen. */
    fun promptVoto216(promptBase: String): String =
        promptBase + "\n\nResponde en español, breve. " +
            "Primera línea exacta: VOTO: <entero entre " +
            "-100 y 100, negativo bajista, positivo " +
            "alcista, 0 neutral>. Segunda línea: " +
            "DIRECCION: ALCISTA, BAJISTA o NEUTRAL. " +
            "Después el resumen con evidencias, " +
            "riesgos e invalidación. No inventes datos " +
            "ni des certezas de compra o venta."

    fun votoDeTexto216(texto: String): Int? {
        val m = Regex(
            "(?i)VOTO\\s*[:=]?\\s*([+-]?\\d{1,3})")
            .find(texto)
        if (m != null)
            return m.groupValues[1].toIntOrNull()
                ?.coerceIn(-100, 100)
        // Fase 231: la IA a veces responde el voto en
        // ingles dentro de su razonamiento; se rescata
        // igual que en espanol, sin mostrar ese
        // razonamiento como resultado.
        val v = Regex(
            "(?i)\\bVOTE\\s*[:=]\\s*([+-]?\\d{1,3})")
            .find(texto)
        if (v != null)
            return v.groupValues[1].toIntOrNull()
                ?.coerceIn(-100, 100)
        val d = Regex(
            "(?i)DIRECCI[ÓO]N\\s*[:=]?\\s*" +
                "(ALCISTA|BAJISTA|NEUTRAL)")
            .find(texto)
        if (d != null)
            return when (d.groupValues[1].uppercase()) {
                "ALCISTA" -> 50
                "BAJISTA" -> -50
                else -> 0
            }
        val e = Regex(
            "(?i)\\b(?:DIRECTION|SENTIMENT|BIAS)\\s*" +
                "[:=]\\s*(BULLISH|BEARISH|NEUTRAL|" +
                "POSITIVE|NEGATIVE)")
            .find(texto) ?: return null
        return when (e.groupValues[1].uppercase()) {
            "BULLISH", "POSITIVE" -> 50
            "BEARISH", "NEGATIVE" -> -50
            else -> 0
        }
    }

    /** Fase 231: texto dominado por palabras inglesas
     *  de razonamiento («WE NEED ANSWER...», «let's
     *  think...»); no se muestra como resultado, solo
     *  se aprovecha el voto o clasificacion que
     *  contenga. */
    fun esRazonamientoIngles231(texto: String): Boolean {
        val t = " " + texto.lowercase() + " "
        val ingles = listOf(" we need ", " let's ",
            " let us ", " the user ", " we should ",
            " i think ", " first, ", " answer ",
            " classification ", " reasoning ",
            " the market ", " this is ", " because ",
            " however ", " therefore ", " need to ")
            .count { it in t }
        val espanol = listOf(" el ", " la ", " los ",
            " las ", " porque ", " mercado ",
            " según ", " riesgo ", " evidencia ")
            .count { it in t }
        return ingles >= 2 && ingles > espanol
    }

    /** Fase 231: nota en espanol que sustituye al
     *  razonamiento en ingles en pantalla. */
    fun notaRazonamiento231(voto: Int?): String =
        if (voto != null)
            "La IA respondió con razonamiento en " +
                "inglés; se aprovechó su voto " +
                "declarado (" +
                (if (voto >= 0) "+" else "") + voto +
                ") sin mostrar el razonamiento."
        else "La IA respondió con razonamiento en " +
            "inglés sin voto aprovechable; sigue el " +
            "cálculo local por algoritmos."

    /** Las respuestas de error de los motores locales
     *  e interno llegan como texto; se declaran como
     *  NO USADA con ese motivo, nunca como analisis. */
    fun esError216(texto: String): Boolean {
        val t = texto.trim().uppercase()
        if (t.isBlank()) return true
        val inicios = listOf(
            "SIN MODELO", "SIN PESOS", "SIN DESCARGAR",
            "SIN ALCANCE", "SIN MEMORIA", "ERROR",
            "PAUSADO", "DETENIDO", "PRÓXIMAMENTE",
            "PROXIMAMENTE", "MOTOR INTEGRADO NO",
            "MODELO LOCAL YA NO", "REPOSITORIO PRINCIPAL",
            "INFERENCIA CANCELADA",
            "EL MOTOR RESPONDIO SIN",
            "EL MOTOR RESPONDIÓ SIN",
            "FORMATO ", "ARCHIVO NO ENCONTRADO")
        return inicios.any { t.startsWith(it) } ||
            "SIN RUNTIME" in t ||
            "NO INCLUIDA EN ESTA APK" in t
    }

    fun sesgoDePuntuacion216(p: Int): String = when {
        p >= 25 -> "SESGO ALCISTA"
        p <= -25 -> "SESGO BAJISTA"
        else -> "SESGO NEUTRAL"
    }

    /** Fusiona la respuesta de una IA de modelo con
     *  el calculo local: el voto declarado entra en
     *  la puntuacion como una sola fuente (media con
     *  el calculo de indicadores, sin doble voto) y
     *  queda como evidencia declarada. Esa misma
     *  puntuacion es la que leen algoritmos,
     *  complemento conjunto y ANACRONIA como grupo
     *  IA; ningun voto puede saltarse el riesgo ni
     *  convertir un BLOQUEA en un PASA. */
    fun fusionarVoto216(local: AnalisisIA, texto: String,
                        fuente: String, modelo: String,
                        ahoraMs: Long): AnalisisIA {
        val voto = votoDeTexto216(texto)
        val puntuacion = if (voto == null)
            local.puntuacion
        else ((local.puntuacion + voto) / 2.0)
            .roundToInt().coerceIn(-100, 100)
        val primera = texto.lineSequence()
            .map { it.trim().trim('#', '*', ' ') }
            .firstOrNull {
                it.length > 20 &&
                    !it.uppercase().startsWith("VOTO") &&
                    !it.uppercase()
                        .startsWith("DIRECCI") &&
                    !esRazonamientoIngles231(it) }
        val evidencia = EvidenciaIA(
            "VOTO IA · " + fuente,
            if (voto == null)
                "La IA respondió sin voto declarado; " +
                    "su texto entra en el resumen y " +
                    "la puntuación sigue siendo la " +
                    "del cálculo de indicadores."
            else "Voto declarado " +
                (if (voto >= 0) "+" else "") + voto +
                " de -100 a 100; entra en la " +
                "puntuación como una sola fuente " +
                "junto al cálculo de indicadores (" +
                local.puntuacion + "), sin doble " +
                "voto y sin saltarse ningún límite " +
                "de riesgo.",
            voto?.let { if (it == 0) null else it > 0 },
            fuente + " · " + modelo, ahoraMs)
        return local.copy(
            puntuacion = puntuacion,
            sesgo = sesgoDePuntuacion216(puntuacion),
            resumen = (primera ?: local.resumen) +
                " (Resumen de " + fuente +
                " sobre las evidencias medidas; " +
                "estimación, no recomendación.)",
            evidencias = local.evidencias + evidencia,
            modoUsado = fuente,
            proveedor = fuente,
            modelo = modelo,
            generadoEn = ahoraMs,
            textoRemoto =
                if (esRazonamientoIngles231(texto))
                    notaRazonamiento231(voto)
                else texto)
    }

    /** Una sola fuente por IA, sin doble voto: la
     *  puntuacion final es la media del calculo de
     *  indicadores y el voto declarado de cada IA
     *  usada, cada una contando una sola vez. */
    fun puntuacionConVotos216(localPuntuacion: Int,
                               votos: List<Int>): Int =
        if (votos.isEmpty()) localPuntuacion
        else ((localPuntuacion + votos.sum()).toDouble() /
            (votos.size + 1)).roundToInt()
            .coerceIn(-100, 100)

    fun hora216(ms: Long): String =
        if (ms <= 0) "SIN HORA"
        else SimpleDateFormat("HH:mm",
            Locale("es", "MX")).format(Date(ms))

    /** Fase 219: configurada y lista pero aun no
     *  llamada en este analisis = DISPONIBLE, no
     *  NO USADA como si faltara configurarla. */
    fun disponible219(motivo: String): Boolean {
        val m = motivo.uppercase()
        return "CONFIRMACIÓN DE ENVÍO" in m ||
            "AUTOMÁTICO RESOLVIÓ A OTRA FUENTE" in m ||
            "MODO LOCAL ELEGIDO" in m
    }

    fun textoEstado216(e: EstadoFuente216): String =
        if (e.usada) "USADA AHORA · " + hora216(e.horaMs) +
            (e.voto?.let {
                " · VOTO " + (if (it >= 0) "+" else "") + it
            } ?: " · SIN VOTO DECLARADO")
        else if (disponible219(e.motivo))
            "DISPONIBLE · " + e.motivo
        else "NO USADA · " + e.motivo

    /** Motivo corto y exacto cuando falta un dato del
     *  plan; sin ceros que parezcan resultado. */
    fun motivoSinDato216(entrada: Double?,
                         objetivo: Double?,
                         corte: Double?): String? {
        val faltan = mutableListOf<String>()
        if (entrada == null) faltan += "LA ENTRADA"
        if (objetivo == null) faltan += "EL OBJETIVO"
        if (corte == null) faltan += "EL CORTE DE PÉRDIDA"
        if (faltan.isEmpty()) return null
        return "FALTA " + faltan.joinToString(" Y ") +
            " DE LA SEÑAL"
    }

    fun resultadoCorto216(pasa: Boolean): String =
        if (pasa) "PUEDES ENTRAR EN PAPEL"
        else "NO ENTRAR TODAVÍA"
}

/** Panel visible: que IA se usaron en este analisis
 *  y cuales no, con motivo exacto y boton para
 *  resolverlo en Ajustes. */
@Composable
fun PanelFuentesIa216(fuentes: List<EstadoFuente216>,
                      alResolver: () -> Unit = {}) {
    if (fuentes.isEmpty()) return
    PlacaAncha43 { Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Etiqueta43("IA USADAS EN ESTE ANÁLISIS", Ambar41, 13)
        fuentes.forEach { f ->
            Text(f.nombre + ": " +
                Fase216Core.textoEstado216(f),
                color = if (f.usada) Verde43 else Rojo43,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
        if (fuentes.any { !it.usada })
            Chip43("RESOLVER EN AJUSTES DE IA",
                modifier = Modifier.fillMaxWidth()) {
                alResolver() }
    } }
}

/** Fase 216: inventario vivo del modo Automático.
 *  Detecta todos los recursos de la aplicación sin
 *  excepción: algoritmos y familias, toda la IA
 *  disponible, toda ANACRONÍA, noticias de impacto,
 *  indicadores, sesiones, miedo/codicia, derivados,
 *  libro, mapa de calor, ballenas, calendario,
 *  anomalías, flujos y aprendizaje/memoria. Cada
 *  recurso queda usado o no usado con motivo
 *  exacto; un voto por grupo/familia sin doble
 *  voto; correlación no es causalidad y ningún
 *  dato ausente se inventa. */
data class Recurso216(
    val nombre: String,
    val usado: Boolean,
    val motivo: String
)

object InventarioAutomatico216 {
    fun hora217(ms: Long): String =
        if (ms <= 0L) " (AÚN SIN COMPROBAR)"
        else " (" + java.text.SimpleDateFormat(
            "HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(ms)) + ")"

    fun inventario216(state: UiState,
                      def: AssetDef?,
                      ia: AnalisisIA?): List<Recurso216> {
        val ahora = System.currentTimeMillis()
        val serie = def?.let { d ->
            state.series.firstOrNull { it.assetId == d.id } }
        // Fase 217: velas cargadas al entrar cuentan
        // tambien desde la cotizacion del activo.
        val velas = maxOf(serie?.puntos?.size ?: 0,
            def?.let { state.quotes[it.id]?.velas?.size }
                ?: 0)
        val iaReciente = ia != null && def != null &&
            ia.assetId == def.id &&
            ahora - ia.generadoEn < 2 * 60 * 60 * 1000L
        val lista = mutableListOf<Recurso216>()
        // Fase 232: inventario sin excepción, uno por
        // uno: cada algoritmo del catálogo (68), cada
        // IA y cada apartado, usado o motivo exacto.
        val cot232 = def?.let { state.quotes[it.id] }
        val resultados232 = if (cot232 != null &&
                cot232.serie.isNotEmpty())
            runCatching {
                com.dujani.fenxi.analisis.Algoritmos31
                    .calcular(cot232.serie, cot232.velas,
                        state.miedoCodicia?.valor,
                        state.quotes.values
                            .filter { it.assetId !=
                                cot232.assetId }
                            .map { it.serie }.take(6))
            }.getOrDefault(emptyList())
        else emptyList()
        val extras232 = mutableMapOf<String, String>()
        if (state.news.isNotEmpty()) {
            extras232["Noticias relevantes del activo"] =
                state.news.size.toString() +
                    " NOTICIAS CARGADAS · VOTA EN " +
                    "NOTICIAS IMPACTO, SIN REPETIR"
            extras232["SEC EDGAR 8-K y resultados XBRL"] =
                "VOTA EN NOTICIAS COMO TARJETA " +
                    "OFICIAL · SIN REPETIR CONSENSO"
            extras232["Rastreador del Congreso " +
                "House Clerk"] =
                "VOTA EN NOTICIAS COMO TARJETA " +
                    "OFICIAL · SIN REPETIR CONSENSO"
        }
        if (iaReciente)
            extras232["IA local/online/nube/automático"] =
                "ANÁLISIS IA RECIENTE DEL ACTIVO · " +
                    "UN SOLO GRUPO IA, SIN DOBLE VOTO"
        lista += Entrelazado232.lineasAlgoritmos232(
            resultados232, extras232)
        lista += Recurso216("ANACRONÍA", iaReciente,
            if (iaReciente)
                "RESULTADO RECIENTE DEL ACTIVO " +
                    "INCLUIDO COMO UN SOLO GRUPO"
            else "SEÑAL AÚN SIN CALCULAR PARA ESTE " +
                    "ACTIVO · PULSA CALCULAR AHORA")
        lista += Entrelazado232.lineasIa232(
            ia?.fuentesIa216 ?: emptyList())
        lista += Entrelazado232.lineasApartados232(
            iaReciente)
        lista += Recurso216("NOTICIAS DE IMPACTO",
            state.news.isNotEmpty(),
            if (state.news.isNotEmpty())
                state.news.size.toString() +
                    " NOTICIAS CARGADAS · IMPACTO " +
                    "DECLARADO, CORRELACIÓN NO ES " +
                    "CAUSALIDAD"
            else "SIN NOTICIAS CARGADAS TODAVÍA")
        lista += Recurso216("INDICADORES Y VELAS",
            velas > 0,
            if (velas > 0) "$velas VELAS DEL ACTIVO " +
                "PARA RSI, EMA, SMA, MACD Y VOLATILIDAD"
            else "SIN VELAS DEL ACTIVO CARGADAS")
        lista += Recurso216("SESIONES DE MERCADO", true,
            "HORA Y SESIÓN ACTUALES DECLARADAS EN " +
                "LA GRÁFICA Y EL PLAN")
        lista += Recurso216("MIEDO Y CODICIA",
            state.miedoCodicia != null,
            state.miedoCodicia?.let {
                "VALOR REAL " + it.valor +
                    " DE LA FUENTE" }
                ?: "SIN DATO REAL DE LA FUENTE " +
                    "TODAVÍA · NO SE INVENTA")
        lista += Recurso216(
            "LIBRO, MAPA DE CALOR Y DERIVADOS",
            state.quotes.isNotEmpty(),
            if (state.quotes.isNotEmpty())
                "PRECIOS CARGADOS · LIBRO Y MAPA SE " +
                    "CARGAN DEL PROVEEDOR EN DETALLE; " +
                    "SIN LIBRO REAL SE DECLARA SIN " +
                    "LIBRO, NO SE INVENTA"
            else "SIN PRECIOS CARGADOS TODAVÍA")
        lista += Recurso216("BALLENAS",
            state.movimientosBallenas.isNotEmpty(),
            if (state.movimientosBallenas.isNotEmpty())
                state.movimientosBallenas.size
                    .toString() +
                    " MOVIMIENTOS GRANDES REALES " +
                    "CARGADOS"
            else "SIN MOVIMIENTOS GRANDES EN LA " +
                "ÚLTIMA COMPROBACIÓN" +
                hora217(state.ballenasComprobadoEn217) +
                " · NO SE INVENTAN")
        lista += Recurso216("CALENDARIO MACRO",
            state.eventosMacro.isNotEmpty(),
            if (state.eventosMacro.isNotEmpty())
                state.eventosMacro.size.toString() +
                    " EVENTOS CARGADOS"
            else "SIN EVENTOS MACRO CARGADOS")
        lista += Recurso216("ANOMALÍAS",
            state.anomalias.isNotEmpty(),
            if (state.anomalias.isNotEmpty())
                state.anomalias.size.toString() +
                    " ANOMALÍAS DETECTADAS"
            else "NINGUNA ANOMALÍA DETECTADA AHORA")
        lista += Recurso216("FLUJOS", state.flujos != null,
            if (state.flujos != null)
                "FLUJOS CARGADOS DE LA FUENTE"
            else "SIN FLUJOS DE LA FUENTE EN LA " +
                "ÚLTIMA COMPROBACIÓN" +
                hora217(state.flujosComprobadoEn217) +
                " · NO SE INVENTAN")
        val memoria = state.ajustesAprendizaje.size +
            state.memoriaFase8.size +
            state.evaluaciones.size
        lista += Recurso216("APRENDIZAJE Y MEMORIA",
            memoria > 0,
            if (memoria > 0)
                "$memoria REGISTROS DE APRENDIZAJE, " +
                    "MEMORIA Y EVALUACIÓN MEDIDOS"
            else "AÚN SIN REGISTROS MEDIDOS · NO " +
                "SE INVENTA APRENDIZAJE")
        lista += Recurso216("VIGILANCIA Y ALGORITMOS " +
            "EN SEGUNDO PLANO",
            Persistencia216.algoritmosDeseados(
                contexto216Inventario),
            if (Persistencia216.algoritmosDeseados(
                    contexto216Inventario))
                "ENCENDIDOS Y GUARDADOS · SIGUEN EN " +
                    "TODOS LOS APARTADOS"
            else "APAGADOS POR TI EN EL PANEL " +
                "PERSISTENTE")
        return lista
    }

    // Contexto fijado por el panel antes de pedir
    // el inventario; sin el, el recurso se declara
    // no usado con motivo, nunca se inventa.
    @Volatile var contexto216Inventario:
        android.content.Context? = null
}

@Composable
fun PanelInventario216(state: UiState, def: AssetDef?,
                       ia: AnalisisIA?,
                       alResolver217: (String) -> Unit = {}) {
    val ctx = androidx.compose.ui.platform
        .LocalContext.current
    InventarioAutomatico216.contexto216Inventario = ctx
    val recursos = InventarioAutomatico216
        .inventario216(state, def, ia)
    val usados = recursos.count { it.usado }
    val noUsados = recursos.size - usados
    // Fase 217: inventario oculto en desplegable
    // cerrado con resumen corto vivo; el detalle
    // completo solo se abre al tocar, sin quitar nada.
    var abierto217 by remember { mutableStateOf(false) }
    Chip43((if (abierto217) "INVENTARIO AUTOMÁTICO · " +
            "CERRAR · " else
            "INVENTARIO AUTOMÁTICO · ABRIR · ") +
        "$usados USADOS · $noUsados NO USADOS",
        elegido = abierto217,
        color = if (noUsados == 0) Verde43 else Ambar41,
        modifier = Modifier.fillMaxWidth()) {
        abierto217 = !abierto217 }
    if (!abierto217) return
    PlacaAncha43 { Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Etiqueta43("AUTOMÁTICO · TODO LO DETECTADO " +
            "($usados DE ${recursos.size} EN USO)",
            Ambar41, 13)
        val acciones223 = mutableSetOf<String>()
        recursos.forEach { r ->
            Text((if (r.usado) "USADO ✓ " else
                "NO USADO · ") + r.nombre,
                color = if (r.usado) Verde43 else Rojo43,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            Text(r.motivo, color = Suave43,
                fontSize = 12.sp)
            // Fase 223: sin botones repetidos; cada
            // accion de resolucion sale una sola vez.
            if (!r.usado && acciones223.add(
                    Fase217Core.accionResolver217(r.nombre)))
                Chip43(Fase217Core.accionResolver217(r.nombre),
                    color = Ambar41,
                    modifier = Modifier.fillMaxWidth()) {
                    alResolver217(r.nombre) }
        }
        Text("UN VOTO POR GRUPO/FAMILIA, SIN DOBLE " +
            "VOTO · CORRELACIÓN NO ES CAUSALIDAD · " +
            "NINGÚN DATO AUSENTE SE INVENTA",
            color = Suave43, fontSize = 12.sp)
    } }
}

/** Fase 219: IA usadas, IA y algoritmos persistentes
 *  e inventario automatico en UNA sola linea cerrada
 *  IA Y FUENTES; al abrir, el detalle completo una
 *  sola vez, sin repetir el mismo NO USADO en tres
 *  bloques ni cuatro botones iguales. Las fuentes IA
 *  no se repiten en el inventario de abajo. */
@Composable
fun PanelIaFuentes219(state: UiState, def: AssetDef?,
                      ia: AnalisisIA?,
                      alResolver219: () -> Unit = {},
                      alRecargar219: (String) -> Unit = {}) {
    val ctx = androidx.compose.ui.platform
        .LocalContext.current
    InventarioAutomatico216.contexto216Inventario = ctx
    val recursos = InventarioAutomatico216
        .inventario216(state, def, ia)
    val usados = recursos.count { it.usado }
    var abierto219 by remember { mutableStateOf(false) }
    Chip43((if (abierto219) "IA Y FUENTES · CERRAR · "
            else "IA Y FUENTES · ABRIR · ") +
        "$usados DE ${recursos.size} EN USO",
        elegido = abierto219,
        color = if (usados == recursos.size) Verde43
            else Ambar41,
        modifier = Modifier.fillMaxWidth()) {
        abierto219 = !abierto219 }
    if (!abierto219) return
    ia?.fuentesIa216?.takeIf { it.isNotEmpty() }?.let {
        PanelFuentesIa216(it, alResolver219) }
    PanelPersistencia216()
    PlacaAncha43 { Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Etiqueta43("AUTOMÁTICO · TODO LO DETECTADO " +
            "($usados DE ${recursos.size} EN USO)",
            Ambar41, 13)
        val acciones223b = mutableSetOf<String>()
        recursos.filter {
            !it.nombre.startsWith("IA ·") &&
                it.nombre != "IA DISPONIBLE" }
            .forEach { r ->
            Text((if (r.usado) "USADO ✓ " else
                "NO USADO · ") + r.nombre,
                color = if (r.usado) Verde43 else Rojo43,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
            Text(r.motivo, color = Suave43,
                fontSize = 12.sp)
            if (!r.usado && acciones223b.add(
                    Fase217Core.accionResolver217(r.nombre)))
                Chip43(Fase217Core.accionResolver217(r.nombre),
                    color = Ambar41,
                    modifier = Modifier.fillMaxWidth()) {
                    alRecargar219(r.nombre) }
        }
        Text("UN VOTO POR GRUPO/FAMILIA, SIN DOBLE " +
            "VOTO · CORRELACIÓN NO ES CAUSALIDAD · " +
            "NINGÚN DATO AUSENTE SE INVENTA",
            color = Suave43, fontSize = 12.sp)
    } }
}
