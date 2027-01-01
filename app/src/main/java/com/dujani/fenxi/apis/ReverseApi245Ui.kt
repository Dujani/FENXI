// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.apis

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.dujani.fenxi.ajustes.Text
import com.dujani.fenxi.ballenas.BovedaProveedores
import com.dujani.fenxi.diseno.Ambar41
import com.dujani.fenxi.diseno.Boton43
import com.dujani.fenxi.diseno.Chip43
import com.dujani.fenxi.diseno.Crema42
import com.dujani.fenxi.diseno.Cuerpo43
import com.dujani.fenxi.diseno.Etiqueta43
import com.dujani.fenxi.diseno.PlacaAncha43
import com.dujani.fenxi.diseno.Rojo43
import com.dujani.fenxi.diseno.SinDato43
import com.dujani.fenxi.diseno.Suave43
import com.dujani.fenxi.diseno.altoMinContorno69
import com.dujani.fenxi.pantallas.Nav43
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

/** Apartado que pidio Descubrir API (cada uno en el
 *  suyo, fase 245 punto 8). */
object OrigenReverse245 {
    var apartado: String = "DESCUBRIR API"
    // Fase 246: prellenado del motor de faltantes;
    // el alcance sigue declarándolo el usuario.
    var objetivo: String = ""
    var url: String = ""
    var anfitrion: String = ""
}

@Composable
fun BotonDescubrirApi245(nav: Nav43, apartado: String) {
    Boton43("DESCUBRIR API · $apartado") {
        OrigenReverse245.apartado = apartado
        nav.ir("058")
    }
}

private fun dir245(ctx: Context): File =
    File(ctx.filesDir, "reverse245").apply { mkdirs() }

private fun auditar245(ctx: Context, accion: String) {
    // Auditoria sin secretos: solo accion y hora.
    runCatching {
        File(dir245(ctx), "auditoria.log").appendText(
            "${System.currentTimeMillis()} $accion\n")
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PantallaReverseApi245(nav: Nav43) {
    val ctx = LocalContext.current
    val alcance = rememberCoroutineScope()
    var objetivo by remember {
        mutableStateOf(OrigenReverse245.objetivo) }
    var url by remember {
        mutableStateOf(OrigenReverse245.url) }
    var anfitrion by remember {
        mutableStateOf(OrigenReverse245.anfitrion) }
    var alcanceOk by remember { mutableStateOf(false) }
    var credencial by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }
    var navegadorAbierto by remember { mutableStateOf(false) }
    var modoAgente by remember { mutableStateOf(false) }
    var aprobado by remember { mutableStateOf(false) }
    var cliente by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    val capturas = remember {
        mutableStateListOf<ReverseApi245Core.Captura245>() }
    var pasosAgente by remember { mutableStateOf(0) }
    val webRef = remember { mutableStateOf<WebView?>(null) }

    fun hosts() = setOf(anfitrion)
    fun registrar(c: ReverseApi245Core.Captura245) {
        if (!ReverseApi245Core.dentroDeAlcance245(c.url, hosts()))
            return
        if (capturas.size < 500) capturas.add(c)
    }

    Cuerpo43 {
        Etiqueta43("DESCUBRIR API · ${OrigenReverse245.apartado}",
            Ambar41, 13)
        SinDato43("MOTOR LOCAL EN KOTLIN DENTRO DE FĒNXĪ, " +
            "SIN SERVIDOR, SIN PYTHON NI NODE. OBSERVA LAS " +
            "PETICIONES REALES DETRAS DE LAS PAGINAS DE UN " +
            "SITIO TUYO O AUTORIZADO. " +
            ReverseApi245Core.FUENTE245)
        OutlinedTextField(objetivo, { objetivo = it },
            label = { Text("OBJETIVO: QUE QUIERES DE ESTE SITIO") },
            modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
        OutlinedTextField(url, { url = it },
            label = { Text("URL DEL SITIO AUTORIZADO") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
        OutlinedTextField(anfitrion, { anfitrion = it },
            label = { Text("ALCANCE AUTORIZADO: ANFITRION TUYO O CON PERMISO DOCUMENTADO") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(alcanceOk, { alcanceOk = it })
            Text("DECLARO QUE ES MI SITIO O TENGO AUTORIZACION " +
                "DOCUMENTADA DENTRO DE ESTE ALCANCE",
                color = Crema42, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
        if (aviso.isNotBlank()) Text(aviso, color = Ambar41,
            fontWeight = FontWeight.Bold, fontSize = 13.sp)

        fun validar(): Boolean {
            val u = if (url.startsWith("http")) url
                else "https://$url"
            url = u
            if (objetivo.isBlank()) {
                aviso = "ESCRIBE PRIMERO EL OBJETIVO."; return false }
            if (!alcanceOk || anfitrion.isBlank()) {
                aviso = "FALTA EL ALCANCE AUTORIZADO OBLIGATORIO."
                return false }
            if (!ReverseApi245Core.dentroDeAlcance245(u, hosts())) {
                aviso = "LA URL ESTA FUERA DEL ALCANCE AUTORIZADO DECLARADO."
                return false }
            return true
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip43("CAPTURA MANUAL", modifier = Modifier.weight(1f)) {
                if (validar()) {
                    modoAgente = false; navegadorAbierto = true
                    auditar245(ctx, "captura-manual $anfitrion")
                    aviso = "NAVEGA TU EN EL NAVEGADOR INTERNO; " +
                        "SE CAPTURA SOLO DENTRO DEL ALCANCE."
                }
            }
            Chip43("CAPTURA POR AGENTE", modifier = Modifier.weight(1f)) {
                if (validar()) {
                    modoAgente = true; pasosAgente = 0
                    navegadorAbierto = true
                    auditar245(ctx, "captura-agente $anfitrion")
                    aviso = "EL AGENTE NAVEGA SOLO SEGUN TU OBJETIVO, " +
                        "MAXIMO 5 PASOS DENTRO DEL ALCANCE."
                }
            }
        }

        if (navegadorAbierto) {
            PlacaAncha43 { Column {
                Text("NAVEGADOR INTERNO FĒNXĪ · CAPTURADAS " +
                    "${capturas.size}", color = Crema42,
                    fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                AndroidView(factory = { c ->
                    WebView(c).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun captura245(metodo: String, u: String,
                                           estado: Int, tipo: String,
                                           cuerpo: String) {
                                registrar(ReverseApi245Core.Captura245(
                                    metodo, u, emptyMap(), estado,
                                    tipo, cuerpo.take(200000),
                                    System.currentTimeMillis()))
                            }
                        }, "Fenxi245")
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView,
                                request: WebResourceRequest
                            ): android.webkit.WebResourceResponse? {
                                // Interceptacion real de peticiones
                                // del navegador interno; la carga
                                // sigue normal (null).
                                registrar(ReverseApi245Core.Captura245(
                                    request.method,
                                    request.url.toString(),
                                    request.requestHeaders ?: emptyMap(),
                                    0, "", "",
                                    System.currentTimeMillis()))
                                return null
                            }
                            override fun onPageFinished(
                                view: WebView, u: String) {
                                // Gancho fetch/XHR: respuestas reales
                                // con estado y cuerpo, redactadas al
                                // guardar. No salta login/captcha/2FA.
                                view.evaluateJavascript(
                                    """(function(){if(window.__f245)return;window.__f245=1;
                                    var of=window.fetch;window.fetch=function(){var a=arguments;
                                    return of.apply(this,a).then(function(r){try{var cl=r.clone();
                                    cl.text().then(function(t){Fenxi245.captura245(
                                    (a[1]&&a[1].method)||'GET',
                                    typeof a[0]==='string'?a[0]:a[0].url,r.status,
                                    r.headers.get('content-type')||'',t.slice(0,200000));});}catch(e){}
                                    return r;});};
                                    var oo=XMLHttpRequest.prototype.open;
                                    var os=XMLHttpRequest.prototype.send;
                                    XMLHttpRequest.prototype.open=function(m,u){this.__m=m;this.__u=u;
                                    return oo.apply(this,arguments);};
                                    XMLHttpRequest.prototype.send=function(){var x=this;
                                    x.addEventListener('load',function(){try{
                                    Fenxi245.captura245(x.__m||'GET',x.__u,x.status,
                                    x.getResponseHeader('content-type')||'',
                                    (x.responseText||'').slice(0,200000));}catch(e){}});
                                    return os.apply(this,arguments);};})();""",
                                    null)
                                if (modoAgente && pasosAgente < 5) {
                                    pasosAgente++
                                    val palabras = objetivo.lowercase()
                                        .split(Regex("[^a-z0-9áéíóúñ]+"))
                                        .filter { it.length > 3 }
                                    view.evaluateJavascript(
                                        """(function(){var ls=[].slice.call(document.querySelectorAll('a[href]'));
                                        return ls.map(function(a){return a.href+'|'+(a.textContent||'').trim().slice(0,80);}).join('\n');})();"""
                                    ) { enlaces ->
                                        val limpio = enlaces
                                            .trim('"')
                                            .replace("\\n", "\n")
                                        val elegido = limpio.lines()
                                            .map { it.split("|", limit = 2) }
                                            .firstOrNull { p ->
                                                p.size == 2 &&
                                                ReverseApi245Core
                                                    .dentroDeAlcance245(
                                                        p[0], hosts()) &&
                                                palabras.any { w ->
                                                    p[1].lowercase()
                                                        .contains(w) ||
                                                    p[0].lowercase()
                                                        .contains(w) }
                                            }
                                        if (elegido != null) {
                                            aviso = "AGENTE PASO " +
                                                "$pasosAgente: ${elegido[0]}"
                                            view.loadUrl(elegido[0])
                                        } else {
                                            aviso = "AGENTE: SIN ENLACE " +
                                                "DEL OBJETIVO DENTRO DEL " +
                                                "ALCANCE; CAPTURA MANUAL " +
                                                "DISPONIBLE."
                                            modoAgente = false
                                        }
                                    }
                                }
                            }
                        }
                        webRef.value = this
                        loadUrl(url)
                    }
                }, modifier = Modifier.fillMaxWidth().height(420.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip43("ATRAS", modifier = Modifier.weight(1f)) {
                        webRef.value?.goBack() }
                    Chip43("CERRAR NAVEGADOR",
                        modifier = Modifier.weight(1f)) {
                        navegadorAbierto = false; modoAgente = false }
                }
            } }
        }

        val endpoints = ReverseApi245Core.endpoints245(capturas)
        Etiqueta43("ENDPOINTS DESCUBIERTOS · ${endpoints.size} · " +
            "CAPTURAS ${capturas.size}", Ambar41, 13)
        if (endpoints.isEmpty()) SinDato43(
            "SIN ENDPOINTS TODAVIA: CAPTURA NAVEGANDO EL SITIO " +
            "AUTORIZADO. NO SE INVENTA NINGUNO.")
        endpoints.take(40).forEach { e ->
            PlacaAncha43 { Column {
                Text("${e.metodo} ${e.plantilla}", color = Crema42,
                    fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text("VISTO ${e.veces} · ESTADOS ${e.estados} · " +
                    "PARAMETROS ${e.parametros} · CABECERAS " +
                    "${e.cabeceras} · TIPOS ${e.tipos}",
                    color = Suave43, fontSize = 11.sp)
                Text(e.ejemploUrl, color = Suave43, fontSize = 11.sp)
            } }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip43("GUARDAR HAR LOCAL", modifier = Modifier.weight(1f)) {
                if (capturas.isEmpty()) {
                    aviso = "SIN CAPTURAS QUE GUARDAR."
                } else {
                    val f = File(dir245(ctx),
                        "captura-${System.currentTimeMillis()}.har")
                    f.writeText(ReverseApi245Core.har245(
                        capturas, objetivo))
                    auditar245(ctx, "har-guardado ${f.name}")
                    aviso = "HAR GUARDADO EN EL TELEFONO: ${f.name} " +
                        "(${f.length()} BYTES, CREDENCIALES REDACTADAS)."
                }
            }
            Chip43("GENERAR CLIENTE KOTLIN",
                modifier = Modifier.weight(1f)) {
                if (endpoints.isEmpty()) {
                    aviso = "SIN ENDPOINTS REALES NO SE GENERA CLIENTE."
                } else {
                    val host = runCatching {
                        URI(url).host ?: anfitrion
                    }.getOrDefault(anfitrion)
                    cliente = ReverseApi245Core.clienteKotlin245(
                        endpoints, host)
                    val f = File(dir245(ctx), "ClienteDescubierto245.kt")
                    f.writeText(cliente)
                    auditar245(ctx, "cliente-generado $host")
                    aviso = "CLIENTE KOTLIN TIPADO GENERADO Y " +
                        "GUARDADO; REVÍSALO Y APRUEBA ANTES DE EJECUTAR."
                }
            }
        }
        if (cliente.isNotBlank()) PlacaAncha43 { Column {
            Text("CLIENTE KOTLIN GENERADO (REVISAR ANTES DE EJECUTAR)",
                color = Crema42, fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp)
            Text(cliente.take(4000), color = Suave43, fontSize = 10.sp)
        } }

        OutlinedTextField(credencial, { credencial = it },
            label = { Text("CREDENCIAL OPCIONAL · KEYSTORE · NUNCA EN LOGS NI AL MODELO") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().altoMinContorno69(56f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip43("GUARDAR CONEXION", modifier = Modifier.weight(1f)) {
                if (anfitrion.isBlank() || endpoints.isEmpty()) {
                    aviso = "FALTA ANFITRION O ENDPOINTS DESCUBIERTOS."
                } else {
                    if (credencial.isNotBlank()) {
                        BovedaProveedores.guardar(ctx,
                            "reverse245_$anfitrion", credencial)
                        credencial = ""
                    }
                    File(dir245(ctx), "conexion-$anfitrion.json")
                        .writeText(ReverseApi245Core
                            .collectorJson245(capturas))
                    auditar245(ctx, "conexion-guardada $anfitrion")
                    aviso = "CONEXION GUARDADA PARA $anfitrion; " +
                        "CREDENCIAL EN KEYSTORE, OCULTA."
                }
            }
            Chip43("COLLECTOR JSON", modifier = Modifier.weight(1f)) {
                val f = File(dir245(ctx), "collector.json")
                f.writeText(ReverseApi245Core
                    .collectorJson245(capturas))
                auditar245(ctx, "collector-json")
                aviso = "COLLECTOR JSON GUARDADO: ${f.name} " +
                    "(${f.length()} BYTES) EN ${OrigenReverse245.apartado}."
            }
            Chip43("COLLECTOR CSV", modifier = Modifier.weight(1f)) {
                val f = File(dir245(ctx), "collector.csv")
                f.writeText(ReverseApi245Core
                    .collectorCsv245(capturas))
                auditar245(ctx, "collector-csv")
                aviso = "COLLECTOR CSV GUARDADO: ${f.name} " +
                    "(${f.length()} BYTES) EN ${OrigenReverse245.apartado}."
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(aprobado, { aprobado = it })
            Text("APROBACION HUMANA: HE REVISADO EL CLIENTE " +
                "GENERADO Y APRUEBO EJECUTAR LA VERIFICACION",
                color = Crema42, fontSize = 12.sp,
                fontWeight = FontWeight.Bold)
        }
        Boton43("VERIFICAR CLIENTE CONTRA EL SITIO AUTORIZADO") {
            val primero = endpoints.firstOrNull {
                it.metodo == "GET" }
            if (!aprobado) {
                aviso = "FALTA TU APROBACION HUMANA TRAS REVISAR EL CLIENTE."
            } else if (primero == null) {
                aviso = "SIN ENDPOINT GET REAL CAPTURADO QUE VERIFICAR."
            } else {
                alcance.launch {
                    resultado = withContext(Dispatchers.IO) {
                        runCatching {
                            val destino = primero.ejemploUrl
                                .replace("OCULTO", "")
                            val con = URL(destino)
                                .openConnection() as HttpURLConnection
                            con.connectTimeout = 15000
                            con.readTimeout = 30000
                            BovedaProveedores.leer(ctx,
                                "reverse245_$anfitrion")?.let {
                                con.setRequestProperty(
                                    "Authorization", "Bearer $it") }
                            val estado = con.responseCode
                            val cuerpo = runCatching {
                                (if (estado in 200..299)
                                    con.inputStream
                                 else con.errorStream)
                                    ?.bufferedReader()?.readText()
                                    ?: ""
                            }.getOrDefault("")
                            auditar245(ctx,
                                "verificacion ${primero.plantilla} $estado")
                            "ESTADO $estado · ${primero.metodo} " +
                                "${primero.plantilla}\n" +
                                cuerpo.take(1500)
                        }.getOrElse {
                            "MOTIVO EXACTO: ${it.javaClass.simpleName}" +
                                " ${it.message ?: "sin detalle"}"
                        }
                    }
                }
            }
        }
        if (resultado.isNotBlank()) PlacaAncha43 { Column {
            Text("RESULTADO DE LA VERIFICACION", color = Crema42,
                fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Text(resultado, color = Suave43, fontSize = 11.sp)
        } }

        Boton43("PURGE · BORRAR GRABACIONES Y CONVERSACIONES") {
            val n = dir245(ctx).listFiles()?.size ?: 0
            dir245(ctx).deleteRecursively()
            capturas.clear(); cliente = ""; resultado = ""
            aviso = "PURGE HECHO: $n ARCHIVOS DE GRABACION/" +
                "CONVERSACION BORRADOS DEL TELEFONO."
        }
        Etiqueta43("LIMITES HONESTOS", Rojo43, 13)
        ReverseApi245Core.limites245.forEach {
            Text("· $it", color = Suave43, fontSize = 12.sp)
        }
    }
}
