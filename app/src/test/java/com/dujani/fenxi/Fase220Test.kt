// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ajustes.Carinosa104
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 220: donaciones sin monto, tarjeta de moneda
 *  como la XRP, solo cripto Binance con destino ya
 *  subido y PayPal sin monto mas llamativo. */
class Fase220Test {
    private fun leer(ruta: String): String {
        val f = listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }
        return f?.readText() ?: ""
    }

    @Test fun sinMontoEnPantalla220() {
        val c = leer("src/main/java/com/dujani/fenxi/" +
            "ajustes/Carinosa104.kt")
        assertFalse(c.contains("MONTO SUGERIDO"))
        assertFalse(c.contains("MONTO LIBRE"))
        assertFalse(c.contains("Escribe el monto"))
        assertFalse(c.contains("FIJA EL MONTO EN MXN"))
        assertTrue(c.contains("TOCA PARA ELEGIR MONEDA"))
        assertTrue(c.contains("BUSCAR MONEDA"))
        assertTrue(c.contains("QR SIN MONTO"))
        assertTrue(c.contains("ELIGES EL MONTO DENTRO DE PAYPAL"))
        assertTrue(c.contains("redesConDestino220"))
    }

    @Test fun qrEnCadenaSinMonto220() {
        val xrp = Carinosa104.red("xrp-ripple")
        val qr = Carinosa104.qrDonacion(xrp, "rDestino220",
            12.5, "123456", sinMonto220 = true)
        assertFalse(qr.contains("amount="))
        assertTrue(qr.contains("dt=123456"))
        val btc = Carinosa104.red("btc-bitcoin")
        assertFalse(Carinosa104.qrDonacion(btc, "1Destino220",
            0.5, null, sinMonto220 = true).contains("amount="))
        val eth = Carinosa104.red("eth-erc20")
        assertFalse(Carinosa104.qrDonacion(eth,
            "0x0000000000000000000000000000000000000001",
            1.5, null, sinMonto220 = true).contains("value="))
    }

    @Test fun paypalSinMonto220() {
        assertEquals("https://www.paypal.me/usuario",
            Carinosa104.urlPayPalSinMonto220(
                "https://www.paypal.me/usuario/100.00MXN"))
        assertEquals("https://www.paypal.me/usuario",
            Carinosa104.urlPayPalSinMonto220("usuario"))
        assertNull(Carinosa104.urlPayPalSinMonto220(
            "https://ejemplo.com/pago"))
        assertNull(Carinosa104.urlPayPalSinMonto220(""))
    }

    @Test fun soloConDestino220() {
        val conDestino = Carinosa104.redesConDestino220(
            Carinosa104.redes, emptyMap())
        assertTrue(conDestino.isNotEmpty())
        assertTrue(conDestino.all {
            Carinosa104.destinoRed(emptyMap(), it) != null })
        assertTrue(conDestino.any { it.simbolo == "XRP" })
        assertTrue(conDestino.any { it.simbolo == "TRX" })
        assertFalse(conDestino.any { it.simbolo == "DOGE" })
        assertFalse(conDestino.any { it.simbolo == "LTC" })
    }

    @Test fun precioTexto220() {
        assertEquals("SIN PRECIO",
            Carinosa104.precioTexto220(null))
        assertEquals("$ 0.7700 USD",
            Carinosa104.precioTexto220(0.77))
        assertTrue(Carinosa104.precioTexto220(49054.52)
            .endsWith("USD"))
    }

    @Test fun version220() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
