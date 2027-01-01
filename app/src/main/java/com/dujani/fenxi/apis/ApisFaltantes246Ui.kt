// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43
import com.dujani.fenxi.pantallas.Nav43

/**
 * Fase 246: panel del motor automatico de APIs
 * faltantes. Escanea el catalogo completo de la
 * aplicacion y los 19 proveedores ballenas contra
 * las claves guardadas en Keystore (solo presencia,
 * nunca se lee ni se muestra el valor aqui) y lista
 * cada faltante con motivo exacto y accion real:
 * guardar clave en Keystore o Descubrir API con
 * objetivo, URL y alcance prellenados, solo para
 * sitio tuyo o autorizado. Las publicas sin clave
 * verificadas se declaran en verde con su endpoint.
 */
@Composable
fun PanelApisFaltantes246(nav: Nav43) {
    val ctx = LocalContext.current
    val claves = remember {
        (CatalogoApis.catalogo.map { it.id } +
            ApisFaltantes246Core.proveedoresBallenas246
                .map { it.id })
            .distinct()
            .filter { BovedaProveedores.tiene(ctx, it) }
            .toSet()
    }
    val faltantesCatalogo = remember(claves) {
        ApisFaltantes246Core.escanearCatalogo246(
            CatalogoApis.catalogo.map {
                listOf(it.id, it.nombre, it.categoria,
                    it.pideClave.toString(), it.docs)
            }, claves)
    }
    val faltantesBallenas = remember(claves) {
        ApisFaltantes246Core.detectarBallenas246(claves)
    }
    val publicas = ApisFaltantes246Core
        .proveedoresBallenas246.filter {
            it.estado ==
                ApisFaltantes246Core.EstadoApi246
                    .PUBLICA_SIN_CLAVE
        }
    PlacaAncha43 { Column {
        Etiqueta43("MOTOR AUTOMÁTICO · APIs FALTANTES",
            Ambar41, 13)
        Text("ESCANEO DE TODA LA APLICACIÓN: " +
            "${CatalogoApis.catalogo.size} APIs DEL CATÁLOGO + " +
            "19 PROVEEDORES BALLENAS. FALTAN " +
            "${faltantesCatalogo.size} DEL CATÁLOGO Y " +
            "${faltantesBallenas.size} DE BALLENAS SIN CLAVE " +
            "GUARDADA. PÚBLICAS SIN CLAVE VERIFICADAS: " +
            publicas.joinToString(", ") { it.nombre } + ".",
            color = Crema42, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        publicas.forEach { p ->
            Text("✓ ${p.nombre.uppercase()} · API PÚBLICA " +
                "SIN CLAVE · ${p.endpointPublico}",
                color = Verde43, fontSize = 11.sp,
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text("FALTANTES DE BALLENAS, UNO POR UNO:",
            color = Ambar41, fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold)
        if (faltantesBallenas.isEmpty())
            Text("NINGÚN FALTANTE: TODAS CON CLAVE GUARDADA " +
                "O PÚBLICAS SIN CLAVE.",
                color = Verde43, fontSize = 12.sp)
        faltantesBallenas.forEach { f ->
            Spacer(Modifier.height(6.dp))
            Text("${f.nombre.uppercase()} · " +
                when (f.accion) {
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
                Chip43("DESCUBRIR API · ${f.nombre.uppercase()}",
                    modifier = Modifier.weight(1f)) {
                    OrigenReverse245.apartado =
                        "PROVEEDORES BALLENAS"
                    OrigenReverse245.objetivo = f.objetivo
                    OrigenReverse245.url = f.sitio
                    OrigenReverse245.anfitrion = f.anfitrion
                    nav.ir("058")
                }
                Spacer(Modifier.width(8.dp))
                Chip43("CLAVES API", modifier = Modifier.weight(1f)) {
                    nav.ir("014")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        ApisFaltantes246Core.limites246.forEach { limite ->
            Text("· " + limite.uppercase(),
                color = Rojo43, fontSize = 11.sp)
        }
    } }
}
