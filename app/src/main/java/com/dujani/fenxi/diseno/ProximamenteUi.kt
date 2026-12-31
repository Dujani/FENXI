// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno


import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dujani.fenxi.Rojo
import com.dujani.fenxi.ajustes.Text

// Fase 19 (orden 2026-12-18 20:29): todo botón/menú/opción sin
// función real lleva «PRÓXIMAMENTE» en rojo debajo del nombre,
// presente y pulsable (no desactivado), y arriba dentro de su
// pantalla el motivo exacto. Sin leyenda si la función es real; al
// conectar la función, la leyenda se retira.

/** Leyenda roja bajo el nombre de lo aún no conectado. */
@Composable
fun LeyendaProximamente() {
    Text(
        "PRÓXIMAMENTE", color = Rojo, fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp
    )
}

