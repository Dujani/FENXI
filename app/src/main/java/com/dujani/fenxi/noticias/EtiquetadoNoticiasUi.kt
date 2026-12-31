// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.noticias


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Barra43
import com.dujani.fenxi.diseno.Cobre41
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.Verde43

/** Fase 67: etiqueta de quien publico, esquina superior
 *  derecha dentro del contorno, mismo tamano de letra que la
 *  etiqueta verificada/no verificada de abajo a la derecha. */
@Composable
fun EtiquetaQuienPublico67(e: Expediente) {
    val quien = e.clasificacion.quien?.takeIf { it.isNotBlank() }
    Column(horizontalAlignment = Alignment.End,
        modifier = Modifier.width(118.dp)) {
        Text("PUBLICÓ: " + e.fuentes.joinToString(" · ")
            .ifBlank { "SIN FUENTE" },
            modifier = Modifier.fillMaxWidth(),
            color = Ambar41,
            fontSize = EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
        if (quien != null) Text("DECLARA: $quien", color = Cobre41,
            fontSize = EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
    }
}

@Composable
fun EtiquetaVerificada67(e: Expediente) {
    val noVerificada = e.estado.etiqueta.uppercase()
        .startsWith("NO")
    Text(e.estado.etiqueta, color = if (noVerificada) Rojo43
        else Verde43,
        fontSize = EtiquetadoNoticiasCore.tamanoEtiquetaNoticia67.sp,
        fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
}

/** Tarjeta de noticia fase 67: titulo completo sin recorte,
 *  quien publico arriba a la derecha dentro del contorno y
 *  verificada/no verificada abajo a la derecha. */

// Fase 68: fuera el diseno dorado de la primera imagen que
// la fase 67 puso en Inteligencia IA (orden de Dujani).

/**
 * Fase 91: noticias mismo diseno y colores que el resto,
 * barra de impacto con semaforo: rojo afecta mas, ambar
 * afecta menos, verde tono positivo confirmado. El impacto
 * sale de afectados y fuentes reales del expediente.
 */
@Composable fun BarraImpactoNoticia91(e: Expediente) {
    val af = NoticiasUniversalesCore.afectados(e)
    val puntos = af.maxOfOrNull { it.puntos } ?: 0
    val impacto = ((puntos * 12) + e.fuentes.size * 8 +
        if (e.estado.name == "CONFIRMADA") 20 else 0)
        .coerceIn(5, 100)
    val color = when {
        e.tono == "Positivo" &&
            e.estado.name == "CONFIRMADA" -> Verde43
        af.firstOrNull()?.semaforo == "ROJO" -> Rojo43
        else -> Ambar41
    }
    val semaforo = when (color) {
        Verde43 -> "🟢 IMPACTO POSITIVO CONFIRMADO"
        Rojo43 -> "🔴 IMPACTO ALTO"
        else -> "🟡 IMPACTO MEDIO"
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(semaforo, color = color, fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f))
            Text("IMPACTO $impacto/100 · TONO " +
                e.tono.uppercase(), color = Suave43,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Barra43(impacto / 100f, color)
        Spacer(Modifier.height(6.dp))
    }
}
