// © 2026 Dujani. Todos los derechos reservados.
//! Fase 115: nucleo Rust de FENXI, puntos 1 a 4 aprobados.
//! 1. Algoritmos de mercado y noticias (media/desviacion de series).
//! 2. Calculos de mercado, senales y riesgo (EMA, RSI, correlacion).
//! 3. Procesamiento y filtrado de noticias (palabra con frontera).
//! 4. Vigilancia y alertas (puntuacion Z de anomalias).
//! Misma matematica y mismas reglas que el codigo Kotlin anterior:
//! sin dato suficiente se devuelve NaN/vacio y la app lo declara,
//! nunca se inventa un numero. La interfaz no cambia.

use jni::objects::{JClass, JDoubleArray, JObject, JString};
use jni::sys::{jboolean, jdouble, jint, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;

pub mod apartados;

// ---------- Matematica pura (probada con cargo test) ----------

pub fn media(v: &[f64]) -> f64 {
    if v.is_empty() {
        0.0
    } else {
        v.iter().sum::<f64>() / v.len() as f64
    }
}

/// Desviacion poblacional, igual que el Kotlin anterior (divide /n).
pub fn desviacion(v: &[f64]) -> f64 {
    if v.len() < 2 {
        return 0.0;
    }
    let m = media(v);
    (v.iter().map(|x| (x - m) * (x - m)).sum::<f64>() / v.len() as f64).sqrt()
}

/// Correlacion de Pearson sobre las ultimas n muestras comunes.
/// None si menos de 20 o denominador cero (se declara sin dato).
pub fn correlacion(a: &[f64], b: &[f64]) -> Option<f64> {
    let n = a.len().min(b.len());
    if n < 20 {
        return None;
    }
    let x = &a[a.len() - n..];
    let y = &b[b.len() - n..];
    let mx = media(x);
    let my = media(y);
    let num: f64 = x.iter().zip(y).map(|(xi, yi)| (xi - mx) * (yi - my)).sum();
    let den = (x.iter().map(|xi| (xi - mx).powi(2)).sum::<f64>()
        * y.iter().map(|yi| (yi - my).powi(2)).sum::<f64>())
    .sqrt();
    if den == 0.0 {
        None
    } else {
        Some(num / den)
    }
}

/// Serie EMA completa: k = 2/(periodo+1), semilla = SMA del periodo.
pub fn serie_ema(cierres: &[f64], periodo: usize) -> Vec<f64> {
    if periodo == 0 || cierres.len() < periodo {
        return Vec::new();
    }
    let k = 2.0 / (periodo as f64 + 1.0);
    let mut ema = media(&cierres[..periodo]);
    let mut salida = Vec::with_capacity(cierres.len() - periodo + 1);
    salida.push(ema);
    for &c in &cierres[periodo..] {
        ema = c * k + ema * (1.0 - k);
        salida.push(ema);
    }
    salida
}

/// RSI de Wilder; None sin muestras suficientes.
pub fn rsi(cierres: &[f64], periodo: usize) -> Option<f64> {
    if periodo == 0 || cierres.len() < periodo + 1 {
        return None;
    }
    let mut ganancia = 0.0;
    let mut perdida = 0.0;
    for i in 1..=periodo {
        let cambio = cierres[i] - cierres[i - 1];
        if cambio >= 0.0 {
            ganancia += cambio;
        } else {
            perdida -= cambio;
        }
    }
    ganancia /= periodo as f64;
    perdida /= periodo as f64;
    for i in periodo + 1..cierres.len() {
        let cambio = cierres[i] - cierres[i - 1];
        ganancia = (ganancia * (periodo as f64 - 1.0) + cambio.max(0.0)) / periodo as f64;
        perdida = (perdida * (periodo as f64 - 1.0) + (-cambio).max(0.0)) / periodo as f64;
    }
    if perdida == 0.0 {
        return Some(if ganancia == 0.0 { 50.0 } else { 100.0 });
    }
    let rs = ganancia / perdida;
    Some(100.0 - 100.0 / (1.0 + rs))
}

/// Puntuacion Z del valor actual frente a su historial (vigilancia).
/// None con menos de 5 muestras o desviacion cero/NaN.
pub fn puntuacion_z(historial: &[f64], actual: f64) -> Option<f64> {
    if historial.len() < 5 {
        return None;
    }
    let m = media(historial);
    let varianza =
        historial.iter().map(|x| (x - m) * (x - m)).sum::<f64>() / historial.len() as f64;
    let desv = varianza.sqrt();
    if desv <= 0.0 || desv.is_nan() {
        return None;
    }
    Some((actual - m) / desv)
}

fn es_palabra(c: u8) -> bool {
    c.is_ascii_lowercase() || c.is_ascii_digit()
}

/// True si alguna palabra aparece con frontera [a-z0-9] a ambos
/// lados, igual que el regex (?<![a-z0-9])palabra(?![a-z0-9])
/// anterior sobre texto ya normalizado sin acentos en minusculas.
pub fn contiene_palabra(texto: &str, palabras: &[&str]) -> bool {
    let t = texto.as_bytes();
    palabras.iter().any(|p| {
        if p.is_empty() || p.len() > t.len() {
            return false;
        }
        let pb = p.as_bytes();
        (0..=t.len() - pb.len()).any(|i| {
            &t[i..i + pb.len()] == pb
                && (i == 0 || !es_palabra(t[i - 1]))
                && (i + pb.len() == t.len() || !es_palabra(t[i + pb.len()]))
        })
    })
}

/// Minusculas sin acentos para noticias: quita diacriticos
/// latinos y marcas combinantes, igual que Normalizer NFD +
/// quitar Mn en el Kotlin anterior para texto de noticias.
pub fn sin_acentos(texto: &str) -> String {
    let mut salida = String::with_capacity(texto.len());
    for c in texto.chars() {
        for m in c.to_lowercase() {
            match m {
                '\u{0300}'..='\u{036f}' => {}
                'á' | 'à' | 'ä' | 'â' | 'ã' | 'å' | 'ā' => salida.push('a'),
                'é' | 'è' | 'ë' | 'ê' | 'ē' => salida.push('e'),
                'í' | 'ì' | 'ï' | 'î' | 'ī' => salida.push('i'),
                'ó' | 'ò' | 'ö' | 'ô' | 'õ' | 'ō' => salida.push('o'),
                'ú' | 'ù' | 'ü' | 'û' | 'ū' => salida.push('u'),
                'ñ' => salida.push('n'),
                'ç' => salida.push('c'),
                'ý' | 'ÿ' => salida.push('y'),
                _ => salida.push(m),
            }
        }
    }
    salida
}


// ---------- Fase 177: indicadores puros en Rust ----------
// Apartados ya implementados movidos a Rust por ser
// calculos puros seguros: SMA, MACD, ATR, Bandas de
// Bollinger y VWAP, misma matematica que el Kotlin
// anterior y respaldo Kotlin si la libreria no carga.

/// SMA de los ultimos periodo cierres; None sin muestras.
pub fn sma(cierres: &[f64], periodo: usize) -> Option<f64> {
    if periodo == 0 || cierres.len() < periodo {
        return None;
    }
    Some(media(&cierres[cierres.len() - periodo..]))
}

/// MACD 12/26/9: linea, senal e histograma.
pub fn macd(cierres: &[f64]) -> Option<[f64; 3]> {
    let rapida = serie_ema(cierres, 12);
    let lenta = serie_ema(cierres, 26);
    if rapida.is_empty() || lenta.is_empty() {
        return None;
    }
    let desfase = rapida.len() - lenta.len();
    let linea_serie: Vec<f64> = lenta
        .iter()
        .enumerate()
        .map(|(i, l)| rapida[i + desfase] - l)
        .collect();
    let senal = *serie_ema(&linea_serie, 9).last()?;
    let linea = *linea_serie.last()?;
    Some([linea, senal, linea - senal])
}

/// ATR de Wilder sobre velas reales.
pub fn atr(maximos: &[f64], minimos: &[f64], cierres: &[f64], periodo: usize) -> Option<f64> {
    let n = cierres.len().min(maximos.len()).min(minimos.len());
    if periodo == 0 || n < periodo + 1 {
        return None;
    }
    let rango = |i: usize| {
        let prev = cierres[i - 1];
        (maximos[i] - minimos[i])
            .max((maximos[i] - prev).abs())
            .max((minimos[i] - prev).abs())
    };
    let mut atr: f64 = (1..=periodo).map(rango).sum::<f64>() / periodo as f64;
    for i in periodo + 1..n {
        atr = (atr * (periodo as f64 - 1.0) + rango(i)) / periodo as f64;
    }
    Some(atr)
}

/// Bollinger: superior, media, inferior y posicion %.
pub fn bollinger(cierres: &[f64], periodo: usize, desviaciones: f64) -> Option<[f64; 4]> {
    if periodo == 0 || cierres.len() < periodo {
        return None;
    }
    let tramo = &cierres[cierres.len() - periodo..];
    let m = media(tramo);
    let sd = desviacion(tramo);
    let superior = m + desviaciones * sd;
    let inferior = m - desviaciones * sd;
    let posicion = if superior > inferior {
        (cierres[cierres.len() - 1] - inferior) / (superior - inferior) * 100.0
    } else {
        50.0
    };
    Some([superior, m, inferior, posicion])
}

/// VWAP con volumen real por vela; None sin volumen.
pub fn vwap(maximos: &[f64], minimos: &[f64], cierres: &[f64], volumenes: &[f64]) -> Option<f64> {
    let n = cierres
        .len()
        .min(maximos.len())
        .min(minimos.len())
        .min(volumenes.len());
    let mut suma = 0.0;
    let mut total = 0.0;
    for i in 0..n {
        if volumenes[i] > 0.0 {
            suma += (maximos[i] + minimos[i] + cierres[i]) / 3.0 * volumenes[i];
            total += volumenes[i];
        }
    }
    if total <= 0.0 {
        None
    } else {
        Some(suma / total)
    }
}


// ---------- Fase 182: mas calculos puros en Rust ----------
// Indicadores restantes, consenso/familias, ANACRONIA/
// maquina del tiempo, aprendizaje KNN/calibracion,
// impacto noticias, miedo/codicia propio, ballenas,
// ordenamiento/filtrado mercado, compresion de velas
// y hash de clave de cache de calculo. Misma matematica
// que el Kotlin anterior y respaldo Kotlin si la
// libreria no carga; sin dato, NaN/vacio declarado.

/// Estocastico %K y %D (media de %K) sobre velas reales.
pub fn estocastico(maximos:&[f64],minimos:&[f64],cierres:&[f64],periodo:usize,suavizado:usize)->Option<[f64;2]>{
 let n=cierres.len().min(maximos.len()).min(minimos.len());
 if periodo==0||suavizado==0||n<periodo+suavizado-1{return None;}
 let mut ks=Vec::new();
 for fin in periodo-1..n{
  let ini=fin+1-periodo;
  let alto=maximos[ini..=fin].iter().cloned().fold(f64::MIN,f64::max);
  let bajo=minimos[ini..=fin].iter().cloned().fold(f64::MAX,f64::min);
  ks.push(if alto>bajo{(cierres[fin]-bajo)/(alto-bajo)*100.0}else{50.0});
 }
 let k=*ks.last()?;
 let d=media(&ks[ks.len()-suavizado..]);
 Some([k,d])
}

/// OBV acumulado final con volumen real.
pub fn obv(cierres:&[f64],volumenes:&[f64])->Option<f64>{
 let n=cierres.len().min(volumenes.len());
 if n<2{return None;}
 let mut total=0.0;
 for i in 1..n{
  if cierres[i]>cierres[i-1]{total+=volumenes[i];}
  else if cierres[i]<cierres[i-1]{total-=volumenes[i];}
 }
 Some(total)
}

/// MFI (flujo de dinero) de Wilder simplificado clasico.
pub fn mfi(maximos:&[f64],minimos:&[f64],cierres:&[f64],volumenes:&[f64],periodo:usize)->Option<f64>{
 let n=cierres.len().min(maximos.len()).min(minimos.len()).min(volumenes.len());
 if periodo==0||n<periodo+1{return None;}
 let tipico=|i:usize|(maximos[i]+minimos[i]+cierres[i])/3.0;
 let mut positivo=0.0; let mut negativo=0.0;
 for i in n-periodo..n{
  let flujo=tipico(i)*volumenes[i];
  if tipico(i)>tipico(i-1){positivo+=flujo;}
  else if tipico(i)<tipico(i-1){negativo+=flujo;}
 }
 if negativo==0.0{return Some(if positivo==0.0{50.0}else{100.0});}
 Some(100.0-100.0/(1.0+positivo/negativo))
}

/// CCI clasico sobre precio tipico.
pub fn cci(maximos:&[f64],minimos:&[f64],cierres:&[f64],periodo:usize)->Option<f64>{
 let n=cierres.len().min(maximos.len()).min(minimos.len());
 if periodo==0||n<periodo{return None;}
 let tipicos:Vec<f64>=(n-periodo..n).map(|i|(maximos[i]+minimos[i]+cierres[i])/3.0).collect();
 let m=media(&tipicos);
 let desv=tipicos.iter().map(|x|(x-m).abs()).sum::<f64>()/periodo as f64;
 if desv==0.0{return Some(0.0);}
 Some((tipicos[periodo-1]-m)/(0.015*desv))
}

/// Williams %R clasico.
pub fn williams_r(maximos:&[f64],minimos:&[f64],cierres:&[f64],periodo:usize)->Option<f64>{
 let n=cierres.len().min(maximos.len()).min(minimos.len());
 if periodo==0||n<periodo{return None;}
 let alto=maximos[n-periodo..n].iter().cloned().fold(f64::MIN,f64::max);
 let bajo=minimos[n-periodo..n].iter().cloned().fold(f64::MAX,f64::min);
 if alto<=bajo{return Some(-50.0);}
 Some((alto-cierres[n-1])/(alto-bajo)*-100.0)
}

/// Promedio ponderado (consenso, familias, miedo propio).
pub fn promedio_ponderado(valores:&[f64],pesos:&[f64])->Option<f64>{
 let n=valores.len().min(pesos.len());
 if n==0{return None;}
 let mut suma=0.0; let mut total=0.0;
 for i in 0..n{if pesos[i]>0.0&&valores[i].is_finite(){suma+=valores[i]*pesos[i];total+=pesos[i];}}
 if total<=0.0{None}else{Some(suma/total)}
}

/// ANACRONIA: esperanza y R de la operacion.
pub fn esperanza_r(probabilidad:f64,ganancia:f64,perdida:f64)->Option<[f64;2]>{
 if !(0.0..=1.0).contains(&probabilidad)||perdida<=0.0{return None;}
 Some([probabilidad*ganancia-(1.0-probabilidad)*perdida,ganancia/perdida])
}

/// KNN: voto ponderado 1/(1+distancia) de los k vecinos.
pub fn knn_voto(distancias:&[f64],etiquetas:&[f64],k:usize)->Option<f64>{
 let n=distancias.len().min(etiquetas.len());
 if n==0||k==0{return None;}
 let mut pares:Vec<(f64,f64)>=(0..n).map(|i|(distancias[i],etiquetas[i])).collect();
 pares.sort_by(|a,b|a.0.partial_cmp(&b.0).unwrap_or(std::cmp::Ordering::Equal));
 let mut suma=0.0; let mut total=0.0;
 for (d,e) in pares.iter().take(k.min(n)){
  let peso=1.0/(1.0+d.abs()); suma+=e*peso; total+=peso;
 }
 if total<=0.0{None}else{Some(suma/total)}
}

/// Calibracion ECE ponderada por n en tramos iguales.
pub fn calibracion_ece(predichas:&[f64],reales:&[f64],tramos:usize)->Option<f64>{
 let n=predichas.len().min(reales.len());
 if n==0||tramos==0{return None;}
 let mut ece=0.0;
 for t in 0..tramos{
  let ini=t as f64/tramos as f64; let fin=(t+1) as f64/tramos as f64;
  let mut sp=0.0; let mut sr=0.0; let mut c=0usize;
  for i in 0..n{
   let p=predichas[i].clamp(0.0,1.0);
   if p>=ini&&(p<fin||(t==tramos-1&&p<=fin)){sp+=p;sr+=reales[i].clamp(0.0,1.0);c+=1;}
  }
  if c>0{ece+=(c as f64/n as f64)*((sp/c as f64)-(sr/c as f64)).abs();}
 }
 Some(ece)
}

/// Impacto vivo noticias: misma resta por antiguedad y
/// misma confirmacion reciente que impactoVivo172.
pub fn impacto_vivo(base:f64,edad_horas:f64,variacion24h:f64,volumen_ratio:f64)->f64{
 let edad=if edad_horas.is_nan()||edad_horas<0.0{24.0*365.0}else{edad_horas};
 let resta=if edad<=2.0{0.0}else if edad<=6.0{0.6}else if edad<=12.0{1.4}
  else if edad<=24.0{2.2}else if edad<=72.0{3.4}else if edad<=168.0{4.4}
  else if edad<=720.0{5.6}else{6.8};
 let confirma=if edad<=72.0{
  variacion24h.abs().min(10.0)/20.0+(volumen_ratio-1.0).max(0.0).min(2.0)/4.0
 }else{0.0};
 ((base-resta+confirma).clamp(0.5,10.0)*10.0).round()/10.0
}

/// Ballenas: puntuacion logaritmica frente a umbral.
pub fn ballena_puntuacion(monto:f64,umbral:f64)->Option<f64>{
 if monto<=0.0||umbral<=0.0{return None;}
 Some((monto/umbral).log10().clamp(-3.0,3.0))
}

/// Ordenamiento mercado: indices de mayor a menor valor,
/// NaN al final, estable en empates por indice.
pub fn ordenar_indices_desc(valores:&[f64])->Vec<f64>{
 let mut idx:Vec<usize>=(0..valores.len()).collect();
 idx.sort_by(|&a,&b|{
  let va=if valores[a].is_nan(){f64::NEG_INFINITY}else{valores[a]};
  let vb=if valores[b].is_nan(){f64::NEG_INFINITY}else{valores[b]};
  vb.partial_cmp(&va).unwrap_or(std::cmp::Ordering::Equal).then(a.cmp(&b))
 });
 idx.iter().map(|&i|i as f64).collect()
}

/// Compresion de velas OHLCV por factor entero: salida
/// aplanada [apertura,maximo,minimo,cierre,volumen] x n.
pub fn comprimir_velas(aperturas:&[f64],maximos:&[f64],minimos:&[f64],cierres:&[f64],volumenes:&[f64],factor:usize)->Vec<f64>{
 let n=cierres.len().min(aperturas.len()).min(maximos.len()).min(minimos.len()).min(volumenes.len());
 if factor==0||n==0{return Vec::new();}
 let mut salida=Vec::new();
 let mut ini=0;
 while ini<n{
  let fin=(ini+factor).min(n);
  salida.push(aperturas[ini]);
  salida.push(maximos[ini..fin].iter().cloned().fold(f64::MIN,f64::max));
  salida.push(minimos[ini..fin].iter().cloned().fold(f64::MAX,f64::min));
  salida.push(cierres[fin-1]);
  salida.push(volumenes[ini..fin].iter().sum());
  ini=fin;
 }
 salida
}

/// Hash FNV-1a de clave de cache de calculo.
pub fn clave_cache_hash(texto:&str)->f64{
 let mut h:u64=0xcbf29ce484222325;
 for b in texto.as_bytes(){h^=*b as u64;h=h.wrapping_mul(0x100000001b3);}
 (h%9_007_199_254_740_991) as f64
}

// ---------- Puente JNI (MotorRust115) ----------

fn leer(env: &JNIEnv<'_>, arr: &JDoubleArray<'_>) -> Vec<f64> {
    let n = env.get_array_length(arr).unwrap_or(0).max(0) as usize;
    let mut buf = vec![0.0f64; n];
    if n > 0 {
        let _ = env.get_double_array_region(arr, 0, &mut buf);
    }
    buf
}

fn escribir<'a>(env: &mut JNIEnv<'a>, valores: &[f64]) -> JObject<'a> {
    match env.new_double_array(valores.len() as i32) {
        Ok(arr) => {
            let _ = env.set_double_array_region(&arr, 0, valores);
            arr.into()
        }
        Err(_) => JObject::null(),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_mediaDesviacionRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    valores: JDoubleArray<'local>,
) -> JObject<'local> {
    let v = leer(&env, &valores);
    escribir(&mut env, &[media(&v), desviacion(&v)])
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_correlacionRust(
    env: JNIEnv,
    _clase: JClass,
    a: JDoubleArray,
    b: JDoubleArray,
) -> jdouble {
    correlacion(&leer(&env, &a), &leer(&env, &b)).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_serieEmaRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    cierres: JDoubleArray<'local>,
    periodo: jint,
) -> JObject<'local> {
    let v = leer(&env, &cierres);
    let salida = if periodo <= 0 {
        Vec::new()
    } else {
        serie_ema(&v, periodo as usize)
    };
    escribir(&mut env, &salida)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_rsiRust(
    env: JNIEnv,
    _clase: JClass,
    cierres: JDoubleArray,
    periodo: jint,
) -> jdouble {
    if periodo <= 0 {
        return f64::NAN;
    }
    rsi(&leer(&env, &cierres), periodo as usize).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_puntuacionZRust(
    env: JNIEnv,
    _clase: JClass,
    historial: JDoubleArray,
    actual: jdouble,
) -> jdouble {
    puntuacion_z(&leer(&env, &historial), actual).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_contienePalabraRust(
    mut env: JNIEnv,
    _clase: JClass,
    texto: JString,
    palabras_unidas: JString,
) -> jboolean {
    let texto: String = env.get_string(&texto).map(Into::into).unwrap_or_default();
    let unidas: String = env
        .get_string(&palabras_unidas)
        .map(Into::into)
        .unwrap_or_default();
    let palabras: Vec<&str> = unidas.split('\n').collect();
    if contiene_palabra(&texto, &palabras) {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_sinAcentosRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    texto: JString<'local>,
) -> JObject<'local> {
    let texto: String = env.get_string(&texto).map(Into::into).unwrap_or_default();
    match env.new_string(sin_acentos(&texto)) {
        Ok(s) => s.into(),
        Err(_) => JObject::null(),
    }
}


#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_smaRust(
    env: JNIEnv,
    _clase: JClass,
    cierres: JDoubleArray,
    periodo: jint,
) -> jdouble {
    if periodo <= 0 {
        return f64::NAN;
    }
    sma(&leer(&env, &cierres), periodo as usize).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_macdRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    cierres: JDoubleArray<'local>,
) -> JObject<'local> {
    match macd(&leer(&env, &cierres)) {
        Some(v) => escribir(&mut env, &v),
        None => escribir(&mut env, &[f64::NAN]),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_atrRust(
    env: JNIEnv,
    _clase: JClass,
    maximos: JDoubleArray,
    minimos: JDoubleArray,
    cierres: JDoubleArray,
    periodo: jint,
) -> jdouble {
    if periodo <= 0 {
        return f64::NAN;
    }
    atr(
        &leer(&env, &maximos),
        &leer(&env, &minimos),
        &leer(&env, &cierres),
        periodo as usize,
    )
    .unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_bollingerRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    cierres: JDoubleArray<'local>,
    periodo: jint,
    desviaciones: jdouble,
) -> JObject<'local> {
    if periodo <= 0 {
        return escribir(&mut env, &[f64::NAN]);
    }
    match bollinger(&leer(&env, &cierres), periodo as usize, desviaciones) {
        Some(v) => escribir(&mut env, &v),
        None => escribir(&mut env, &[f64::NAN]),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_vwapRust(
    env: JNIEnv,
    _clase: JClass,
    maximos: JDoubleArray,
    minimos: JDoubleArray,
    cierres: JDoubleArray,
    volumenes: JDoubleArray,
) -> jdouble {
    vwap(
        &leer(&env, &maximos),
        &leer(&env, &minimos),
        &leer(&env, &cierres),
        &leer(&env, &volumenes),
    )
    .unwrap_or(f64::NAN)
}


#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_estocasticoRust<'local>(mut env:JNIEnv<'local>,_c:JClass<'local>,a:JDoubleArray<'local>,b:JDoubleArray<'local>,c:JDoubleArray<'local>,p:jint,s:jint)->JObject<'local>{
 if p<=0||s<=0{return escribir(&mut env,&[f64::NAN]);}
 match estocastico(&leer(&env,&a),&leer(&env,&b),&leer(&env,&c),p as usize,s as usize){
  Some(v)=>escribir(&mut env,&v),None=>escribir(&mut env,&[f64::NAN])}}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_obvRust(env:JNIEnv,_c:JClass,c:JDoubleArray,v:JDoubleArray)->jdouble{
 obv(&leer(&env,&c),&leer(&env,&v)).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_mfiRust(env:JNIEnv,_c:JClass,a:JDoubleArray,b:JDoubleArray,c:JDoubleArray,v:JDoubleArray,p:jint)->jdouble{
 if p<=0{return f64::NAN;} mfi(&leer(&env,&a),&leer(&env,&b),&leer(&env,&c),&leer(&env,&v),p as usize).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_cciRust(env:JNIEnv,_c:JClass,a:JDoubleArray,b:JDoubleArray,c:JDoubleArray,p:jint)->jdouble{
 if p<=0{return f64::NAN;} cci(&leer(&env,&a),&leer(&env,&b),&leer(&env,&c),p as usize).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_williamsRust(env:JNIEnv,_c:JClass,a:JDoubleArray,b:JDoubleArray,c:JDoubleArray,p:jint)->jdouble{
 if p<=0{return f64::NAN;} williams_r(&leer(&env,&a),&leer(&env,&b),&leer(&env,&c),p as usize).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_promedioPonderadoRust(env:JNIEnv,_c:JClass,v:JDoubleArray,p:JDoubleArray)->jdouble{
 promedio_ponderado(&leer(&env,&v),&leer(&env,&p)).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_esperanzaRRust<'local>(mut env:JNIEnv<'local>,_c:JClass<'local>,p:jdouble,g:jdouble,pe:jdouble)->JObject<'local>{
 match esperanza_r(p,g,pe){Some(v)=>escribir(&mut env,&v),None=>escribir(&mut env,&[f64::NAN])}}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_knnVotoRust(env:JNIEnv,_c:JClass,d:JDoubleArray,e:JDoubleArray,k:jint)->jdouble{
 if k<=0{return f64::NAN;} knn_voto(&leer(&env,&d),&leer(&env,&e),k as usize).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_calibracionEceRust(env:JNIEnv,_c:JClass,p:JDoubleArray,r:JDoubleArray,t:jint)->jdouble{
 if t<=0{return f64::NAN;} calibracion_ece(&leer(&env,&p),&leer(&env,&r),t as usize).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_impactoVivoRust(_env:JNIEnv,_c:JClass,base:jdouble,edad:jdouble,var:jdouble,vol:jdouble)->jdouble{
 impacto_vivo(base,edad,var,vol)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_ballenaPuntuacionRust(_env:JNIEnv,_c:JClass,m:jdouble,u:jdouble)->jdouble{
 ballena_puntuacion(m,u).unwrap_or(f64::NAN)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_ordenarIndicesRust<'local>(mut env:JNIEnv<'local>,_c:JClass<'local>,v:JDoubleArray<'local>)->JObject<'local>{
 let valores=leer(&env,&v); escribir(&mut env,&ordenar_indices_desc(&valores))}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_comprimirVelasRust<'local>(mut env:JNIEnv<'local>,_c:JClass<'local>,a:JDoubleArray<'local>,b:JDoubleArray<'local>,c:JDoubleArray<'local>,d:JDoubleArray<'local>,e:JDoubleArray<'local>,f:jint)->JObject<'local>{
 if f<=0{return escribir(&mut env,&[]);}
 let salida=comprimir_velas(&leer(&env,&a),&leer(&env,&b),&leer(&env,&c),&leer(&env,&d),&leer(&env,&e),f as usize);
 escribir(&mut env,&salida)}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_claveCacheHashRust(mut env:JNIEnv,_c:JClass,texto:JString)->jdouble{
 let t:String=env.get_string(&texto).map(Into::into).unwrap_or_default(); clave_cache_hash(&t)}

// Fase 224: entrada JNI en lote (arreglos) y texto en lote.
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_Motor224_lote224Rust<'local>(
    mut env: JNIEnv<'local>, _c: JClass<'local>, op: jint,
    datos: JDoubleArray<'local>) -> JObject<'local> {
    let entrada = leer(&env, &datos);
    escribir(&mut env, &apartados::lote224(op, &entrada))
}
#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_Motor224_texto224Rust<'local>(
    mut env: JNIEnv<'local>, _c: JClass<'local>, op: jint,
    textos: jni::objects::JObjectArray<'local>) -> JObject<'local> {
    let n = env.get_array_length(&textos).unwrap_or(0).max(0);
    let mut lista: Vec<String> = Vec::with_capacity(n as usize);
    for i in 0..n {
        match env.get_object_array_element(&textos, i) {
            Ok(obj) => {
                let s: String = env.get_string(&JString::from(obj))
                    .map(Into::into).unwrap_or_default();
                lista.push(s);
            }
            Err(_) => lista.push(String::new()),
        }
    }
    escribir(&mut env, &apartados::texto224(op, &lista))
}

#[cfg(test)]
mod pruebas {
    use super::*;

    #[test]
    fn media_y_desviacion() {
        assert_eq!(media(&[]), 0.0);
        assert_eq!(media(&[1.0, 2.0, 3.0]), 2.0);
        assert!((desviacion(&[2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0]) - 2.0).abs() < 1e-9);
        assert_eq!(desviacion(&[5.0]), 0.0);
    }

    #[test]
    fn correlacion_perfecta_y_sin_dato() {
        let a: Vec<f64> = (0..30).map(|i| i as f64).collect();
        let b: Vec<f64> = a.iter().map(|x| x * 2.0 + 1.0).collect();
        assert!((correlacion(&a, &b).unwrap() - 1.0).abs() < 1e-9);
        assert!(correlacion(&a[..10], &b[..10]).is_none());
        assert!(correlacion(&vec![1.0; 30], &b).is_none());
    }

    #[test]
    fn ema_y_rsi() {
        let c: Vec<f64> = (1..=30).map(|i| i as f64).collect();
        let ema = serie_ema(&c, 12);
        assert_eq!(ema.len(), 19);
        assert!((ema[0] - 6.5).abs() < 1e-9);
        assert!(serie_ema(&c[..5], 12).is_empty());
        assert_eq!(rsi(&c, 14), Some(100.0));
        assert_eq!(rsi(&vec![10.0; 30], 14), Some(50.0));
        assert!(rsi(&c[..10], 14).is_none());
    }

    #[test]
    fn z_vigilancia() {
        let h = vec![1.0, 2.0, 3.0, 4.0, 5.0];
        let z = puntuacion_z(&h, 5.0).unwrap();
        assert!((z - 2.0 / 2f64.sqrt()).abs() < 1e-9);
        assert!(puntuacion_z(&h[..4], 5.0).is_none());
        assert!(puntuacion_z(&vec![3.0; 6], 3.0).is_none());
    }

    #[test]
    fn sin_acentos_noticias() {
        assert_eq!(sin_acentos("Fútbol y BIENESTAR ñandú"),
            "futbol y bienestar nandu");
        assert_eq!(sin_acentos("cafe\u{0301}"), "cafe");
    }

    #[test]
    fn filtro_noticias_frontera() {
        assert!(contiene_palabra("el futbol de hoy", &["futbol"]));
        assert!(!contiene_palabra("futbolero total", &["futbol"]));
        assert!(contiene_palabra("salida a bolsa de kraken", &["salida a bolsa"]));
        assert!(!contiene_palabra("bitcoin sube", &["futbol", "yoga"]));
        assert!(contiene_palabra("gol en el minuto 90", &["gol"]));
        assert!(!contiene_palabra("goleada historica", &["gol"]));
    }

    #[test]
    fn indicadores_fase177() {
        let c: Vec<f64> = (1..=60).map(|i| i as f64).collect();
        assert_eq!(sma(&c, 50), Some(35.5));
        assert!(sma(&c[..10], 50).is_none());
        let m = macd(&c).unwrap();
        assert!((m[2] - (m[0] - m[1])).abs() < 1e-9);
        assert!(macd(&c[..10]).is_none());
        let maximos: Vec<f64> = c.iter().map(|x| x + 1.0).collect();
        let minimos: Vec<f64> = c.iter().map(|x| x - 1.0).collect();
        assert!((atr(&maximos, &minimos, &c, 14).unwrap() - 2.0).abs() < 1e-9);
        assert!(atr(&maximos[..5], &minimos[..5], &c[..5], 14).is_none());
        let b = bollinger(&vec![10.0; 30], 20, 2.0).unwrap();
        assert_eq!(b, [10.0, 10.0, 10.0, 50.0]);
        let vol = vec![2.0; 60];
        let v = vwap(&maximos, &minimos, &c, &vol).unwrap();
        assert!((v - 30.5).abs() < 1e-9);
        assert!(vwap(&maximos, &minimos, &c, &vec![0.0; 60]).is_none());
    }

    #[test]
    fn fase182_indicadores_restantes() {
        let c: Vec<f64> = (1..=30).map(|i| i as f64).collect();
        let maximos: Vec<f64> = c.iter().map(|x| x + 1.0).collect();
        let minimos: Vec<f64> = c.iter().map(|x| x - 1.0).collect();
        let vol = vec![10.0; 30];
        let e = estocastico(&maximos, &minimos, &c, 14, 3).unwrap();
        assert!(e[0] > 90.0 && e[1] > 90.0);
        assert_eq!(obv(&c, &vol), Some(290.0));
        assert_eq!(mfi(&maximos, &minimos, &c, &vol, 14), Some(100.0));
        assert!(cci(&maximos, &minimos, &c, 20).unwrap() > 100.0);
        assert!(williams_r(&maximos, &minimos, &c, 14).unwrap() > -10.0);
        assert!(estocastico(&maximos[..5], &minimos[..5], &c[..5], 14, 3).is_none());
    }

    #[test]
    fn fase182_consenso_anacronia_aprendizaje() {
        assert_eq!(promedio_ponderado(&[10.0, 20.0], &[1.0, 3.0]), Some(17.5));
        assert!(promedio_ponderado(&[], &[]).is_none());
        assert_eq!(esperanza_r(0.5, 2.0, 1.0), Some([0.5, 2.0]));
        assert!(esperanza_r(1.5, 2.0, 1.0).is_none());
        let voto = knn_voto(&[0.1, 0.2, 5.0], &[1.0, 1.0, -1.0], 2).unwrap();
        assert_eq!(voto, 1.0);
        let ece = calibracion_ece(&[0.9, 0.1], &[1.0, 0.0], 10).unwrap();
        assert!((ece - 0.1).abs() < 1e-9);
    }

    #[test]
    fn fase182_impacto_ballenas_orden_velas_cache() {
        assert_eq!(impacto_vivo(9.0, 1.0, 0.0, 1.0), 9.0);
        assert!(impacto_vivo(9.0, 13.0, 0.0, 1.0) < 9.0);
        assert_eq!(impacto_vivo(9.0, 24.0 * 365.0, 10.0, 3.0), 2.2);
        assert_eq!(ballena_puntuacion(1_000_000.0, 100_000.0), Some(1.0));
        assert_eq!(ordenar_indices_desc(&[1.0, 9.0, f64::NAN, 9.0]),
            vec![1.0, 3.0, 0.0, 2.0]);
        let v = comprimir_velas(&[1.0,2.0,3.0,4.0],&[2.0,3.0,4.0,5.0],
            &[0.5,1.5,2.5,3.5],&[1.5,2.5,3.5,4.5],&[10.0,20.0,30.0,40.0],2);
        assert_eq!(v, vec![1.0,3.0,0.5,2.5,30.0,3.0,5.0,2.5,4.5,70.0]);
        assert_eq!(clave_cache_hash("BTC-4H"), clave_cache_hash("BTC-4H"));
        assert_ne!(clave_cache_hash("BTC-4H"), clave_cache_hash("ETH-4H"));
    }
}
