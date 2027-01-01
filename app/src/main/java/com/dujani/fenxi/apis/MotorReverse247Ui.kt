// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.ballenas.BovedaProveedores
import com.dujani.fenxi.datos.Red
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Boton43
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.pantallas.Nav43

/**
 * Fase 247: panel y boton del motor automatico de
 * ingenieria API inversa en TODA la aplicacion.
 * El escaneo se hace una sola vez por pantalla
 * (remember) sobre los registros vivos: catalogo
 * de APIs, APIs personalizadas que agregues,
 * proveedores ballenas y fuentes de Noticias.
 * Cada fuente nueva entra sola al escaneo. Solo
 * se comprueba la presencia de claves en Keystore,
 * nunca se lee ni se muestra su valor aqui.
 */
@Composable
private fun resumen247():
        MotorReverse247Core.Resumen247 {
    val ctx = LocalContext.current
    return remember {
        val catalogo = CatalogoApis.catalogo +
            CatalogoApis.personalizadas(ctx)
        val fuentes =
            catalogo.map {
                MotorReverse247Core.desdeCatalogo247(
                    it.id, it.nombre, it.categoria,
                    it.urlVerificacion, it.pideClave,
                    it.docs, it.aporta)
            } + ApisFaltantes246Core
                .proveedoresBallenas246.map {
                    MotorReverse247Core
                        .desdeBallenas247(it)
                } + Red.fuentesNoticias247.map {
                    MotorReverse247Core
                        .desdeNoticias247(it.nombre,
                            it.url, it.categoria,
                            it.tipo96)
                }
        val claves = fuentes.map { it.id }.distinct()
            .filter { BovedaProveedores.tiene(ctx, it) }
            .toSet()
        MotorReverse247Core.escanear247(fuentes, claves)
    }
}

private fun abrirDescubrir247(
    nav: Nav43, apartado: String,
    f: MotorReverse247Core.Fuente247?
) {
    OrigenReverse245.apartado = apartado
    OrigenReverse245.objetivo = f?.objetivo ?: ""
    OrigenReverse245.url = f?.url ?: ""
    OrigenReverse245.anfitrion = f?.anfitrion ?: ""
    nav.ir("058")
}

/** Boton compacto para apartados con scroll
 *  delicado (Inicio, Radar, Auto Trading...):
 *  conteo real de faltantes de ese apartado. */
@Composable
fun BotonMotorReverse247(nav: Nav43, apartado: String) {
    val resumen = resumen247()
    val faltan = resumen.faltantesDe(apartado).size
    Boton43("MOTOR AUTOMÁTICO APIs · $apartado · " +
        if (faltan == 0) "SIN FALTANTES"
        else "$faltan FALTANTES") {
        abrirDescubrir247(nav, apartado,
            resumen.faltantesDe(apartado)
                .firstOrNull()?.fuente)
    }
}

/** Panel completo: resumen de toda la aplicacion,
 *  conteo apartado por apartado y faltantes del
 *  apartado actual uno por uno con su accion. */
@Composable
fun PanelMotorReverse247(nav: Nav43, apartado: String) {
    val resumen = resumen247()
    val delApartado = resumen.faltantesDe(apartado)
    PlacaAncha43 { Column {
        Etiqueta43("MOTOR AUTOMÁTICO · INGENIERÍA " +
            "API INVERSA · TODA LA APLICACIÓN",
            Ambar41, 13)
        Text("ESCANEO AUTOMÁTICO DE " +
            "${resumen.total} FUENTES REALES (CATÁLOGO, " +
            "PERSONALIZADAS, BALLENAS Y NOTICIAS): " +
            "${resumen.publicas} PÚBLICAS SIN CLAVE, " +
            "${resumen.conClaveGuardada} CON TU CLAVE " +
            "EN KEYSTORE Y ${resumen.faltantes.size} " +
            "FALTANTES. CADA FUENTE NUEVA ENTRA SOLA " +
            "AL ESCANEO.",
            color = Crema42, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        MotorReverse247Core.apartados247.forEach { ap ->
            val n = resumen.faltantesDe(ap).size
            Text("· $ap: " + if (n == 0)
                "SIN FALTANTES" else "$n FALTANTES",
                color = if (n == 0) Verde43 else Rojo43,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text("FALTANTES DE $apartado, UNO POR UNO:",
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
        if (delApartado.isEmpty())
            Text("NINGÚN FALTANTE EN $apartado: TODO " +
                "PÚBLICO SIN CLAVE O CON CLAVE GUARDADA.",
                color = Verde43, fontSize = 12.sp)
        delApartado.forEach { faltante ->
            val f = faltante.fuente
            Spacer(Modifier.height(6.dp))
            Text("${f.nombre.uppercase()} · " +
                when (faltante.accion) {
                    ApisFaltantes246Core.AccionApi246
                        .GUARDAR_CLAVE_KEYSTORE ->
                        "PRÓXIMAMENTE · FALTA TU CLAVE API"
                    ApisFaltantes246Core.AccionApi246
                        .DESCUBRIR_API_SITIO_AUTORIZADO ->
                        "PRÓXIMAMENTE · SIN API PÚBLICA"
                    else -> "API PÚBLICA SIN CLAVE"
                },
                color = Rojo43, fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold)
            Text(f.motivoExacto.uppercase(),
                color = Suave43, fontSize = 11.sp)
            Row {
                Chip43("DESCUBRIR API · " +
                    f.nombre.uppercase(),
                    modifier = Modifier.weight(1f)) {
                    abrirDescubrir247(nav, apartado, f)
                }
                Spacer(Modifier.width(8.dp))
                Chip43("CLAVES API",
                    modifier = Modifier.weight(1f)) {
                    nav.ir("014")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        MotorReverse247Core.limites247.forEach { limite ->
            Text("· " + limite.uppercase(),
                color = Rojo43, fontSize = 11.sp)
        }
    } }
}
