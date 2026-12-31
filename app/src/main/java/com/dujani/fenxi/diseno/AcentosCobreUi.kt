// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno


import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dujani.fenxi.Fondo

// Fase 47: acentos globales del prompt maestro. Los nombres
// historicos se conservan para no tocar llamadas ni acciones:
// Cobre41 ahora es el azul tecnico y Ambar41 la advertencia.
val Cobre41 = IndustrialRetrofuturistaCore.azulTecnico
val Ambar41 = IndustrialRetrofuturistaCore.ambarAdvertencia

/** Fondo industrial negro/grafito/acero, misma firma y sitio. */
@Composable
fun FondoCobre41(modifier: Modifier = Modifier) = FondoIndustrial47(modifier)
