// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.actualizacion.FormatoActualizacionCore
import com.dujani.fenxi.ajustes.LocalTema48
import com.dujani.fenxi.ajustes.TemaAjustesCore
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Cobre41
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.Fila43
import com.dujani.fenxi.diseno.FondoShaderOmega
import com.dujani.fenxi.diseno.IndustrialRetrofuturistaCore
import com.dujani.fenxi.diseno.MarcoMetal44
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.TexturaMetal44
import com.dujani.fenxi.diseno.forma42
import com.dujani.fenxi.diseno.forma42Chica
import com.dujani.fenxi.diseno.rellenoContorno69
import com.dujani.fenxi.diseno.tamanoContorno69
import com.dujani.fenxi.senales.EnviarCopiarSenalesCore
import com.dujani.fenxi.datos.Ajustes

// Fase 46: submenu con nombre de cada apartado. Sin numeros:
// cada opcion, funcion, menu y submenu en el apartado que le
// corresponde segun el diseno de su imagen.
fun icono46(numero: String): ImageVector = when (numero) {
    "001" -> Icons.Filled.Home; "002" -> Icons.Filled.Radar
    "003" -> Icons.Filled.CandlestickChart; "004" -> Icons.Filled.ShowChart
    "005" -> Icons.Filled.Psychology; "006" -> Icons.Filled.Notifications
    "007" -> Icons.Filled.Tune; "008" -> Icons.Filled.NotificationsActive
    "009" -> Icons.Filled.TrackChanges; "010" -> Icons.Filled.Newspaper
    "011" -> Icons.Filled.FolderOpen; "012" -> Icons.Filled.Campaign
    "013" -> Icons.Filled.Waves; "014" -> Icons.Filled.Key
    "015" -> Icons.Filled.Hub; "016" -> Icons.Filled.GridOn
    "017" -> Icons.Filled.CallSplit; "018" -> Icons.Filled.Coronavirus
    "019" -> Icons.Filled.Warning; "020" -> Icons.Filled.Sensors
    "021" -> Icons.Filled.WaterfallChart; "022" -> Icons.Filled.CalendarMonth
    "023" -> Icons.Filled.SmartToy; "024" -> Icons.Filled.SettingsSuggest
    "025" -> Icons.Filled.FactCheck; "026" -> Icons.Filled.AltRoute
    "027" -> Icons.Filled.Lightbulb; "028" -> Icons.Filled.Science
    "029" -> Icons.Filled.Assessment; "030" -> Icons.Filled.History
    "031" -> Icons.Filled.Tune; "032" -> Icons.Filled.ModelTraining
    "033" -> Icons.Filled.Radar; "034" -> Icons.Filled.Dns
    "035" -> Icons.Filled.Notifications; "036" -> Icons.Filled.MonitorHeart
    "037" -> Icons.Filled.Source; "038" -> Icons.Filled.Settings
    "039" -> Icons.Filled.SystemUpdate; "040" -> Icons.Filled.Security
    "041" -> Icons.Filled.MenuBook; "042" -> Icons.Filled.Compress
    "043" -> Icons.Filled.GridView; "044" -> Icons.Filled.Cloud
    "045" -> Icons.Filled.AccountBalance; "046" -> Icons.Filled.Public
    "047" -> Icons.Filled.Event; "049" -> Icons.Filled.SmartToy
    "050" -> Icons.Filled.BugReport; "051" -> Icons.Filled.PieChart
    "052" -> Icons.Filled.AccountBalance; "053" -> Icons.Filled.PieChart
    "054" -> Icons.Filled.SwapHoriz; "055" -> Icons.Filled.HomeWork
    "056" -> Icons.Filled.AccountBalance; "057" -> Icons.Filled.Public
    "058" -> Icons.Filled.Api
    else -> Icons.Filled.Bolt
}

/** Submenu del apartado: sus funciones por nombre, sin la actual. */
@Composable
fun Submenu46(apartadoNumero: String, nav: Nav43) {
    val apartado = ApartadosCore.apartados.firstOrNull { it.numero == apartadoNumero }
        ?: return
    // Fase 57: en Ajustes no repetir Actualizacion ni
    // Seguridad, que ya tienen su fila principal.
    val funciones = apartado.funciones.filter {
        FormatoActualizacionCore.mostrarEnSubmenu57(apartadoNumero, it.numero) &&
            EnviarCopiarSenalesCore.mostrarEnSubmenu70(apartadoNumero, it.numero) &&
            // Fase 239: Radar en vivo y Seguimiento
            // viven ahora en Secciones, no en Inicio.
            !(apartadoNumero == "001" &&
                it.numero in setOf("002", "009")) }
    if (funciones.isEmpty()) return
    Etiqueta43("FUNCIONES DE ${apartado.titulo.uppercase()}", TemaAjustesCore.naranja, 13)
    funciones.forEach { f ->
        Fila43(icono46(f.numero), f.nombre, f.detalle,
            if (f.proximamente) "PRÓXIMAMENTE" else "",
            if (f.proximamente) Rojo43 else Ambar41,
            alTocar = { nav.ir(f.numero) })
    }
}

/**
 * Botón de Secciones con el MISMO diseño de la barra inferior
 * (orden Dujani fase 52): misma forma octogonal, mismo fondo
 * degradado metalOscuro -> fondoSecundario, mismo contorno
 * 1.4 dp bordeMetalico, misma textura acero al 70 % y mismo
 * marco mecanizado con hebillas/tornillos que da el relieve.
 * Sin shader ni degradados distintos de la barra.
 */
@Composable
fun BotonSeccion52(modifier: Modifier = Modifier, alTocar: () -> Unit,
                   contenido: @Composable () -> Unit) {
    Box(modifier.clip(forma42)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.metalOscuro,
            IndustrialRetrofuturistaCore.superficieElevada,
            IndustrialRetrofuturistaCore.fondoSecundario)))
        // Fase 78: contorno naranja como las demas opciones.
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno),
            TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42)
        .clickable { alTocar() }) {
        TexturaMetal44()
        FondoShaderOmega(forma42, Cobre41)
        MarcoMetal44()
        Box(Modifier.padding(horizontal = 7.dp).rellenoContorno69(11f)) { contenido() }
    }
}

/** Secciones 043 fase 86: rejilla uniforme 2 columnas x 3
 *  filas cubriendo la pantalla, mismo diseno en los seis.
 *  Seguridad sale de Secciones sin quitar sus funciones: sigue
 *  en Ajustes -> Seguridad (040). Manual con el mismo diseno
 *  que los demas apartados. */
/** Fase 103: apartados de Secciones en orden alfabetico:
 *  Alertas, Auto Trading, Ballenas, Manual, Mercado,
 *  Oportunidad y Senales. Noticias pasa a la barra
 *  inferior en el lugar de Oportunidad (fase 103). */
val apartadosSecciones98 = listOf(
    Triple("006", "ALERTAS", "REGLAS Y AVISOS EXTERNOS"),
    Triple("049", "AUTO TRADING", "PAPER PRIMERO · REAL BLOQUEADO"),
    Triple("013", "BALLENAS", "GRANDES MOVIMIENTOS"),
    Triple("041", "MANUAL", "GUÍA DE USO"),
    Triple("003", "MERCADO", "PRECIOS EN VIVO"),
    Triple("027", "OPORTUNIDAD", "HIPÓTESIS CON EVIDENCIAS"),
    Triple("005", "SEÑALES", "OPORTUNIDADES IA")
)

@Composable
fun Secciones46(nav: Nav43) {
    // Fase 238: Funciones de señales movidas por
    // completo aquí, mismo diseño de botones de
    // Secciones, orden alfabético, sin repetidas y
    // sin Mercado (ya está en la barra inferior).
    // Rejilla de 2 columnas desplazable: cada botón
    // conserva su altura completa sin aplastarse.
    // Fase 239: Radar en vivo y Seguimiento
    // tambien aqui, tres columnas, letra e
    // iconos adaptados a cada contorno.
    val apartados = Secciones239Core.secciones239
    Column(Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Fase 247: motor automatico APIs en Secciones.
        com.dujani.fenxi.apis.BotonMotorReverse247(nav, "SECCIONES")
        apartados.chunked(Secciones239Core.COLUMNAS239)
            .forEach { fila ->
            Row(Modifier.height(
                    Secciones239Core.ALTO_BOTON239.dp)
                    .fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)) {
                fila.forEach { seccion ->
                    BotonSeccion52(Modifier.weight(1f)
                        .fillMaxHeight(),
                        alTocar = { nav.ir(seccion.numero) }) {
                        Column(Modifier.fillMaxSize(),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.Center) {
                            IconoIndustrial55(
                                icono46(seccion.numero),
                                Secciones239Core.ICONO239)
                            Spacer(Modifier.height(5.dp))
                            Text(seccion.titulo,
                                color = Crema42,
                                fontSize = Secciones239Core
                                    .tamanoTitulo239(
                                        seccion.titulo).sp,
                                lineHeight = (Secciones239Core
                                    .tamanoTitulo239(
                                        seccion.titulo) + 2f).sp,
                                fontWeight =
                                    FontWeight.ExtraBold,
                                maxLines = 3,
                                textAlign =
                                    androidx.compose.ui.text
                                        .style.TextAlign.Center)
                            Text(seccion.subtitulo,
                                color = Suave43,
                                fontSize = Secciones239Core
                                    .tamanoSubtitulo239(
                                        seccion.subtitulo).sp,
                                lineHeight = (Secciones239Core
                                    .tamanoSubtitulo239(
                                        seccion.subtitulo) + 1.5f).sp,
                                maxLines = 4,
                                textAlign =
                                    androidx.compose.ui.text
                                        .style.TextAlign.Center)
                            if (seccion.proximamente) Text(
                                "PRÓXIMAMENTE",
                                color = Rojo43,
                                fontSize = 8.sp,
                                fontWeight =
                                    FontWeight.ExtraBold,
                                maxLines = 1)
                        }
                    }
                }
                repeat(Secciones239Core.COLUMNAS239 -
                    fila.size) {
                    Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Fase 55: icono de Secciones con diseno industrial de la app:
 *  placa octogonal, textura de acero, marco mecanizado con
 *  tornillos (relieve) y colores cobre/ambar, sin excepcion. */
@Composable
fun IconoIndustrial55(icono: ImageVector, tam: Int = 58) {
    Box(Modifier.tamanoContorno69(tam).clip(forma42Chica)
        .background(Brush.verticalGradient(listOf(
            IndustrialRetrofuturistaCore.superficieElevada, IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(1.2.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica),
        contentAlignment = Alignment.Center) {
        TexturaMetal44(.65f)
        MarcoMetal44(forma42Chica)
        Icon(icono, null, tint = TemaAjustesCore.naranja,
            modifier = Modifier.size((tam * 0.62f).dp))
    }
}
