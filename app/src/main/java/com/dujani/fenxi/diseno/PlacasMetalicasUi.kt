// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno


import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset

// Fase 47: las primitivas de placa delegan en el acero industrial
// de MaterialesIndustrialesUi (cepillado, marco mecanizado, tornillos). Nombres y
// firmas intactos: solo cambia la capa visual de las 48 pantallas.

val CobreClaro44 = IndustrialRetrofuturistaCore.biselIluminado

/** Fase 47: acero cepillado sutil en cada placa (antes textura cobre). */
@Composable
fun BoxScope.TexturaMetal44(alpha: Float = .5f) {
    // Fase 244: en lista perezosa no se dibuja
    // textura en cada placa/chip al hacer scroll.
    if (!LocalRelieveReducido243.current)
        TexturaAcero47(alpha) }

/** Fase 47: marco mecanizado doble con hebillas y tornillos de acero. */
@Composable
fun BoxScope.MarcoMetal44(forma: FormaOctogonal42 = forma42) {
    if (!LocalRelieveReducido243.current)
        MarcoMecanizado47(forma) }

/** Fase 47: tornillo de acero pavonado. */
fun androidx.compose.ui.graphics.drawscope.DrawScope.tornillo44(c: Offset, r: Float) =
    tornillo47(c, r)
