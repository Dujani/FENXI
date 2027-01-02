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

/** Fase 248 (capturas 18:37): el panel y los botones
 *  MOTOR AUTOMATICO con conteos de faltantes y botones
 *  DESCUBRIR API / CLAVES API repetidos quedan OCULTOS
 *  DE LA VISTA en Noticias y en todos los apartados.
 *  Ocultar no es quitar: el motor reverse automatico
 *  sigue escaneando por dentro en cada apartado
 *  (resumen247 sobre catalogo, personalizadas,
 *  ballenas y Noticias; cada fuente nueva entra sola)
 *  y usando las APIs publicas o con clave guardada.
 *  Descubrir API sigue en su apartado 058 de
 *  Secciones y Claves API en el 014, una sola vez. */
@Composable
fun BotonMotorReverse247(nav: Nav43, apartado: String) {
    // Escaneo interno vivo, sin nada en pantalla.
    resumen247()
}

@Composable
fun PanelMotorReverse247(nav: Nav43, apartado: String) {
    // Escaneo interno vivo, sin nada en pantalla.
    resumen247()
}
