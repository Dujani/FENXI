// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

/**
 * Fase 246: motor automatico que detecta las APIs
 * faltantes de la aplicacion. Escanea apartados y
 * proveedores sin API o en PRÓXIMAMENTE, lista cada
 * faltante con su motivo exacto y la accion real:
 * API publica sin clave verificada respondiendo,
 * guardar tu clave en Keystore, o Descubrir API
 * (motor reverse245) solo en sitio tuyo o con
 * autorizacion documentada. Nunca inventa claves,
 * nunca salta login, captcha ni verificacion en
 * dos pasos, nunca hace scraping contra terminos.
 *
 * Verificacion en vivo 2027-01-01 (sin clave):
 * - Blockstream Esplora
 *   https://blockstream.info/api/blocks/tip/height
 *   respondio 200 con la altura real.
 * - Blockchair
 *   https://api.blockchair.com/bitcoin/stats
 *   respondio 200 con estadisticas reales
 *   (limite publico sin clave; clave solo sube cuota).
 * - Blockchain.com
 *   https://blockchain.info/q/getblockcount
 *   respondio 200 con el conteo real.
 * - Etherscan V2 sin clave respondio literal
 *   "Missing/Invalid API Key": pide tu clave.
 * - TronScan sin clave respondio 429 literal
 *   recomendando autenticar con API Key.
 */
object ApisFaltantes246Core {

    enum class EstadoApi246 {
        /** Publica sin clave, verificada respondiendo. */
        PUBLICA_SIN_CLAVE,
        /** API oficial existe pero pide tu clave. */
        FALTA_TU_CLAVE,
        /** Sin API publica oficial verificada. */
        SIN_API_PUBLICA
    }

    enum class AccionApi246 {
        USAR_PUBLICA_SIN_CLAVE,
        GUARDAR_CLAVE_KEYSTORE,
        DESCUBRIR_API_SITIO_AUTORIZADO
    }

    data class Proveedor246(
        val id: String,
        val nombre: String,
        val estado: EstadoApi246,
        /** Endpoint publico verificado, o "" si no hay. */
        val endpointPublico: String,
        val sitio: String,
        val anfitrion: String,
        val objetivo: String,
        val motivoExacto: String
    )

    data class Faltante246(
        val id: String,
        val nombre: String,
        val apartado: String,
        val estado: EstadoApi246,
        val accion: AccionApi246,
        val motivoExacto: String,
        val sitio: String,
        val anfitrion: String,
        val objetivo: String
    )

    /** Los 19 proveedores ballenas, uno por uno. */
    val proveedoresBallenas246: List<Proveedor246> = listOf(
        Proveedor246("arkham", "Arkham",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://arkm.com", "arkm.com",
            "Etiquetas de entidades y wallets de ballenas",
            "API oficial con tu clave; sin clave no se consulta"),
        Proveedor246("whalealert", "Whale Alert",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://whale-alert.io", "whale-alert.io",
            "Transferencias grandes multi-red",
            "Sin API gratuita; pide tu clave API"),
        Proveedor246("lookonchain", "Lookonchain",
            EstadoApi246.SIN_API_PUBLICA, "",
            "https://www.lookonchain.com", "lookonchain.com",
            "Smart money seguido por analistas",
            "Sin API publica oficial verificada; no se hace scraping"),
        Proveedor246("nansen", "Nansen",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://www.nansen.ai", "nansen.ai",
            "Smart money y flujos por wallet",
            "API oficial con tu clave; sin clave no se consulta"),
        Proveedor246("coinglass", "CoinGlass",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://www.coinglass.com", "coinglass.com",
            "Derivados, liquidaciones y flujos",
            "Sin tier gratuito de API; pide tu clave API"),
        Proveedor246("cryptoquant", "CryptoQuant",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://cryptoquant.com", "cryptoquant.com",
            "Flujos exchange y reservas on-chain",
            "On-chain pide tu clave API de plan superior"),
        Proveedor246("santiment", "Santiment",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://santiment.net", "santiment.net",
            "Ballenas, sentimiento y metricas sociales",
            "API oficial con tu clave; sin clave no se consulta"),
        Proveedor246("dexcheck", "DexCheck",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://dexcheck.ai", "dexcheck.ai",
            "Wallets DEX y rastreo on-chain",
            "Docs de API con clave; operatividad sin clave no verificada"),
        Proveedor246("glassnode", "Glassnode",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://glassnode.com", "glassnode.com",
            "Datos en cadena institucionales",
            "API oficial con tu clave; sin clave no se consulta"),
        Proveedor246("etherscan", "Etherscan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://etherscan.io", "etherscan.io",
            "Ethereum: bloques, wallets y contratos",
            "Verificado 2027-01-01: sin clave responde Missing/Invalid API Key"),
        Proveedor246("bscscan", "BscScan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://bscscan.com", "bscscan.com",
            "BNB Chain: bloques, wallets y contratos",
            "API Etherscan V2 con tu clave; sin clave no se consulta"),
        Proveedor246("polygonscan", "PolygonScan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://polygonscan.com", "polygonscan.com",
            "Polygon: bloques, wallets y contratos",
            "API Etherscan V2 con tu clave; sin clave no se consulta"),
        Proveedor246("arbiscan", "Arbiscan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://arbiscan.io", "arbiscan.io",
            "Arbitrum: bloques, wallets y contratos",
            "API Etherscan V2 con tu clave; sin clave no se consulta"),
        Proveedor246("basescan", "BaseScan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://basescan.org", "basescan.org",
            "Base: bloques, wallets y contratos",
            "API Etherscan V2 con tu clave; sin clave no se consulta"),
        Proveedor246("solscan", "Solscan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://solscan.io", "solscan.io",
            "Solana: cuentas, tokens y transacciones",
            "API oficial con tu clave; sin clave no se consulta"),
        Proveedor246("blockchair", "Blockchair",
            EstadoApi246.PUBLICA_SIN_CLAVE,
            "https://api.blockchair.com/bitcoin/stats",
            "https://blockchair.com", "blockchair.com",
            "Multi-red: BTC, ETH y mas",
            "Publica sin clave verificada 200 el 2027-01-01; clave solo sube cuota"),
        Proveedor246("blockchaincom", "Blockchain.com",
            EstadoApi246.PUBLICA_SIN_CLAVE,
            "https://blockchain.info/q/getblockcount",
            "https://www.blockchain.com/explorer",
            "blockchain.com",
            "Bitcoin y Ethereum, API publica",
            "Publica sin clave verificada 200 el 2027-01-01"),
        Proveedor246("blockstream", "Blockstream",
            EstadoApi246.PUBLICA_SIN_CLAVE,
            "https://blockstream.info/api/blocks/tip/height",
            "https://blockstream.info", "blockstream.info",
            "Bitcoin y Liquid, API publica Esplora",
            "Publica sin clave verificada 200 el 2027-01-01"),
        Proveedor246("tronscan", "TronScan",
            EstadoApi246.FALTA_TU_CLAVE, "",
            "https://tronscan.org", "tronscan.org",
            "Tron: cuentas, tokens y transacciones",
            "Verificado 2027-01-01: sin clave responde 429 y pide API Key")
    )

    fun proveedor246(id: String): Proveedor246? =
        proveedoresBallenas246.firstOrNull { it.id == id }

    /**
     * Detecta faltantes de ballenas: publica sin clave
     * no es faltante; con clave guardada en Keystore
     * tampoco; el resto es faltante con accion real.
     */
    fun detectarBallenas246(
        clavesGuardadas: Set<String>
    ): List<Faltante246> =
        proveedoresBallenas246.mapNotNull { p ->
            when {
                p.estado == EstadoApi246.PUBLICA_SIN_CLAVE ->
                    null
                p.id in clavesGuardadas -> null
                p.estado == EstadoApi246.SIN_API_PUBLICA ->
                    Faltante246(p.id, p.nombre,
                        "PROVEEDORES BALLENAS", p.estado,
                        AccionApi246.DESCUBRIR_API_SITIO_AUTORIZADO,
                        p.motivoExacto, p.sitio,
                        p.anfitrion, p.objetivo)
                else -> Faltante246(p.id, p.nombre,
                    "PROVEEDORES BALLENAS", p.estado,
                    AccionApi246.GUARDAR_CLAVE_KEYSTORE,
                    p.motivoExacto, p.sitio,
                    p.anfitrion, p.objetivo)
            }
        }

    /**
     * Escaneo automatico de toda la aplicacion: recibe
     * el catalogo (id, nombre, apartado, pideClave,
     * sitio) y las claves guardadas; devuelve cada
     * API faltante con motivo y accion. Las publicas
     * sin clave y las ya guardadas no son faltantes.
     */
    fun escanearCatalogo246(
        catalogo: List<List<String>>,
        clavesGuardadas: Set<String>
    ): List<Faltante246> = catalogo.mapNotNull { fila ->
        val id = fila.getOrElse(0) { "" }
        val nombre = fila.getOrElse(1) { id }
        val apartado = fila.getOrElse(2) { "" }
        val pideClave = fila.getOrElse(3) { "false" } == "true"
        val sitio = fila.getOrElse(4) { "" }
        when {
            !pideClave -> null
            id in clavesGuardadas -> null
            else -> Faltante246(id, nombre, apartado,
                EstadoApi246.FALTA_TU_CLAVE,
                AccionApi246.GUARDAR_CLAVE_KEYSTORE,
                "PRÓXIMAMENTE · FALTA TU CLAVE API de $nombre; " +
                    "guardala en Keystore o usa Descubrir API " +
                    "solo en sitio tuyo o autorizado",
                sitio,
                sitio.removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore("/"),
                "Datos de $nombre para $apartado")
        }
    }

    val limites246 = listOf(
        "No inventa claves ni endpoints.",
        "No salta inicios de sesion, captchas ni verificacion en dos pasos.",
        "Descubrir API solo en sitio tuyo o con autorizacion documentada.",
        "Sin clave donde la API la pide: PRÓXIMAMENTE rojo con motivo exacto.",
        "Las claves viven en Keystore, nunca en logs ni repositorio."
    )
}
