// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.alertas


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.Placa43
import com.dujani.fenxi.diseno.Rojo43

// Fase 59: eliminar una alerta creada exige confirmacion
// industrial previa. Cancelar conserva la alerta intacta;
// solo ELIMINAR ejecuta el borrado real en Room.
object EliminarAlertaCore {
    fun textoConfirmacion(descripcion: String): String =
        "¿ELIMINAR ESTA ALERTA?\n$descripcion\n" +
            "SE BORRARÁ DE LA LISTA Y DEJARÁ DE VIGILAR."

    fun debeBorrar(confirmado: Boolean): Boolean = confirmado
}

@Composable
fun ConfirmacionEliminar59(
    descripcion: String,
    alCancelar: () -> Unit,
    alConfirmar: () -> Unit
) {
    Dialog(onDismissRequest = alCancelar) {
        Placa43(Modifier.fillMaxWidth(), acento = Rojo43) {
            Column(Modifier.fillMaxWidth()) {
                Etiqueta43("ELIMINAR ALERTA", Rojo43, 15)
                Spacer(Modifier.height(10.dp))
                Text(
                    EliminarAlertaCore.textoConfirmacion(descripcion),
                    color = Crema42, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Chip43("CANCELAR", modifier = Modifier.weight(1f)) {
                        alCancelar()
                    }
                    Chip43(
                        "ELIMINAR", color = Rojo43,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (EliminarAlertaCore.debeBorrar(true)) alConfirmar()
                    }
                }
            }
        }
    }
}
