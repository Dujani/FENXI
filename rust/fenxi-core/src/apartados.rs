// © 2026 Dujani. Todos los derechos reservados.
//! Fase 224: calculos puros en lote de los apartados
//! recomendados para Rust. Una sola entrada JNI por
//! lote (arreglos), misma matematica que el respaldo
//! Kotlin de Motor224 y sin inventar datos: entrada
//! vacia/invalida devuelve vacio y la app lo declara.

fn f(x: f64) -> f64 { if x.is_finite() { x } else { 0.0 } }
fn clamp(x: f64, a: f64, b: f64) -> f64 { f(x).max(a).min(b) }
fn media(v: &[f64]) -> f64 {
    if v.is_empty() { 0.0 } else { v.iter().map(|x| f(*x)).sum::<f64>() / v.len() as f64 }
}
fn desv(v: &[f64]) -> f64 {
    if v.len() < 2 { return 0.0; }
    let m = media(v);
    (v.iter().map(|x| (f(*x) - m).powi(2)).sum::<f64>() / v.len() as f64).sqrt()
}
fn perc(v: &[f64], p: f64) -> f64 {
    if v.is_empty() { return 0.0; }
    let mut s: Vec<f64> = v.iter().map(|x| f(*x)).collect();
    s.sort_by(|a, b| a.partial_cmp(b).unwrap());
    let i = ((s.len() - 1) as f64 * clamp(p, 0.0, 1.0)).round() as usize;
    s[i]
}
fn corr(a: &[f64], b: &[f64]) -> f64 {
    let n = a.len().min(b.len());
    if n < 3 { return 0.0; }
    let (x, y) = (&a[a.len() - n..], &b[b.len() - n..]);
    let (mx, my) = (media(x), media(y));
    let num: f64 = x.iter().zip(y).map(|(i, j)| (f(*i) - mx) * (f(*j) - my)).sum();
    let den = (x.iter().map(|i| (f(*i) - mx).powi(2)).sum::<f64>()
        * y.iter().map(|j| (f(*j) - my).powi(2)).sum::<f64>()).sqrt();
    if den == 0.0 { 0.0 } else { clamp(num / den, -1.0, 1.0) }
}
fn at(d: &[f64], i: usize) -> f64 { d.get(i).map(|x| f(*x)).unwrap_or(0.0) }
fn cnt(d: &[f64], i: usize) -> usize {
    let v = at(d, i);
    if v <= 0.0 { 0 } else { (v as usize).min(100_000) }
}

/// Despachador en lote. Operaciones 1..24 documentadas
/// en Motor224.kt (Kotlin) con el mismo contrato.
pub fn lote224(op: i32, d: &[f64]) -> Vec<f64> {
    match op {
        1 => libro(d),
        2 => niveles(d),
        3 => patrones(d),
        4 => escaner(d),
        5 => backtest(d),
        6 => decision(d),
        7 => ticket(d),
        8 => anacronia(d),
        9 => intermercado(d),
        10 => anomalias(d),
        11 => ballenas(d),
        12 => relevancia(d),
        13 => sec(d),
        14 => aprendizaje(d),
        15 => consenso(d),
        17 => lttb(d),
        18 => normalizar(d),
        19 => comprimir(d),
        20 => alertas(d),
        21 => portafolio(d),
        22 => miedo(d),
        23 => descomprimir(d),
        24 => impacto_continuo(d),
        25 => catalogos(d),
        26 => alertas_vencimientos(d),
        27 => noticias_orden(d),
        28 => portafolio_riesgo(d),
        29 => geometria_grafica(d),
        30 => iconos_validar(d),
        33 => geometria_completa(d),
        34 => cache_iconos(d),
        35 => lectura_datos(d),
        _ => Vec::new(),
    }
}

// 1 Libro: [ref,nB,p,q..,nS,p,q..] ->
// [deseq,totalB,totalS,paredBp,paredBq,paredSp,paredSq,
//  spreadPct,mid,liquidez, acumB.., acumS..] (acum por nivel)
fn libro(d: &[f64]) -> Vec<f64> {
    let nb = cnt(d, 1);
    if nb == 0 || d.len() < 2 + 2 * nb + 1 { return Vec::new(); }
    let ns = cnt(d, 2 + 2 * nb);
    if ns == 0 || d.len() < 3 + 2 * nb + 2 * ns { return Vec::new(); }
    let (mut tb, mut ts) = (0.0, 0.0);
    let (mut pb, mut qb, mut ps, mut qs) = (0.0, -1.0, 0.0, -1.0);
    let mut acum_b = Vec::with_capacity(nb);
    let mut acum_s = Vec::with_capacity(ns);
    for i in 0..nb {
        let (p, q) = (at(d, 2 + 2 * i), at(d, 3 + 2 * i).abs());
        tb += p.abs() * q;
        if q > qb { qb = q; pb = p; }
        acum_b.push(tb);
    }
    for i in 0..ns {
        let (p, q) = (at(d, 3 + 2 * nb + 2 * i), at(d, 4 + 2 * nb + 2 * i).abs());
        ts += p.abs() * q;
        if q > qs { qs = q; ps = p; }
        acum_s.push(ts);
    }
    let mejor_b = at(d, 2);
    let mejor_s = at(d, 3 + 2 * nb);
    let mid = if mejor_b > 0.0 && mejor_s > 0.0 { (mejor_b + mejor_s) / 2.0 } else { at(d, 0) };
    let spread = if mid > 0.0 { (mejor_s - mejor_b).abs() / mid * 100.0 } else { 0.0 };
    let deseq = if tb + ts > 0.0 { (tb - ts) / (tb + ts) } else { 0.0 };
    let liquidez = clamp((tb + ts).log10() / 12.0, 0.0, 1.0);
    let mut out = vec![deseq, tb, ts, pb, qb.max(0.0), ps, qs.max(0.0), spread, mid, liquidez];
    out.extend(acum_b);
    out.extend(acum_s);
    out
}

// 2 Niveles: [n,o,h,l,c..] -> ichimoku(5), fibonacci(7),
// pivotes clasicos(7), camarilla(4), soporte, resistencia,
// canal pendiente/sup/inf, tendencia
fn niveles(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n < 10 || d.len() < 1 + 4 * n { return Vec::new(); }
    let h: Vec<f64> = (0..n).map(|i| at(d, 1 + 4 * i + 1)).collect();
    let l: Vec<f64> = (0..n).map(|i| at(d, 1 + 4 * i + 2)).collect();
    let c: Vec<f64> = (0..n).map(|i| at(d, 1 + 4 * i + 3)).collect();
    let mid = |p: usize| -> f64 {
        let s = n.saturating_sub(p);
        let hi = h[s..].iter().cloned().fold(f64::MIN, f64::max);
        let lo = l[s..].iter().cloned().fold(f64::MAX, f64::min);
        (hi + lo) / 2.0
    };
    let (tenkan, kijun) = (mid(9), mid(26));
    let senkou_a = (tenkan + kijun) / 2.0;
    let senkou_b = mid(52);
    let chikou = *c.last().unwrap();
    let hi = h.iter().cloned().fold(f64::MIN, f64::max);
    let lo = l.iter().cloned().fold(f64::MAX, f64::min);
    let rango = hi - lo;
    let fib: Vec<f64> = [0.0, 0.236, 0.382, 0.5, 0.618, 0.786, 1.0]
        .iter().map(|r| hi - rango * r).collect();
    let (ph, pl, pc) = (h[n - 1], l[n - 1], c[n - 1]);
    let piv = (ph + pl + pc) / 3.0;
    let pr = ph - pl;
    let cam = |k: f64| pc + pr * k;
    // Soporte/resistencia: extremos repetidos (conteo por cercania)
    let mut soporte = lo;
    let mut resistencia = hi;
    let tol = rango * 0.01 + 1e-12;
    let mut mejor_s = -1.0f64;
    let mut mejor_r = -1.0f64;
    for i in 0..n {
        let cs = l.iter().filter(|x| (*x - l[i]).abs() <= tol).count() as f64;
        if l[i] < pc && cs > mejor_s { mejor_s = cs; soporte = l[i]; }
        let cr = h.iter().filter(|x| (*x - h[i]).abs() <= tol).count() as f64;
        if h[i] > pc && cr > mejor_r { mejor_r = cr; resistencia = h[i]; }
    }
    // Canal de regresion sobre cierres
    let xs: Vec<f64> = (0..n).map(|i| i as f64).collect();
    let (mx, my) = (media(&xs), media(&c));
    let den: f64 = xs.iter().map(|x| (x - mx).powi(2)).sum();
    let pendiente = if den == 0.0 { 0.0 } else {
        xs.iter().zip(&c).map(|(x, y)| (x - mx) * (y - my)).sum::<f64>() / den
    };
    let centro = my + pendiente * ((n - 1) as f64 - mx);
    let residuos: Vec<f64> = xs.iter().zip(&c)
        .map(|(x, y)| y - (my + pendiente * (x - mx))).collect();
    let ancho = 2.0 * desv(&residuos);
    let tendencia = if pc == 0.0 { 0.0 } else { pendiente * n as f64 / pc * 100.0 };
    let mut out = vec![tenkan, kijun, senkou_a, senkou_b, chikou];
    out.extend(fib);
    out.extend([piv, 2.0 * piv - pl, piv + pr, ph + 2.0 * (piv - pl),
        2.0 * piv - ph, piv - pr, pl - 2.0 * (ph - piv),
        cam(1.1 / 12.0), cam(1.1 / 6.0), cam(-1.1 / 12.0), cam(-1.1 / 6.0),
        soporte, resistencia, pendiente, centro + ancho, centro - ancho, tendencia]);
    out
}

// 3 Patrones/ICT: [n,o,h,l,c..] -> [score,patron,fuerza,
// bos,choch,fvgArriba,fvgAbajo,orderBlock,eqHigh,eqLow,
// premiumDiscount,barrido]
fn patrones(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n < 5 || d.len() < 1 + 4 * n { return Vec::new(); }
    let g = |i: usize, k: usize| at(d, 1 + 4 * i + k);
    let (o, h, l, c) = (g(n - 1, 0), g(n - 1, 1), g(n - 1, 2), g(n - 1, 3));
    let cuerpo = (c - o).abs();
    let rango = (h - l).max(1e-12);
    let mecha_sup = h - o.max(c);
    let mecha_inf = o.min(c) - l;
    // patron: 1 martillo,2 estrella fugaz,3 envolvente alcista,
    // 4 envolvente bajista,5 doji,0 ninguno
    let (po, pc) = (g(n - 2, 0), g(n - 2, 3));
    let patron = if cuerpo / rango < 0.1 { 5.0 }
        else if mecha_inf > 2.0 * cuerpo && mecha_sup < cuerpo { 1.0 }
        else if mecha_sup > 2.0 * cuerpo && mecha_inf < cuerpo { 2.0 }
        else if pc < po && c > o && c >= po && o <= pc { 3.0 }
        else if pc > po && c < o && c <= po && o >= pc { 4.0 }
        else { 0.0 };
    let fuerza = clamp(cuerpo / rango, 0.0, 1.0);
    let hi_prev = (0..n - 1).map(|i| g(i, 1)).fold(f64::MIN, f64::max);
    let lo_prev = (0..n - 1).map(|i| g(i, 2)).fold(f64::MAX, f64::min);
    let bos = if c > hi_prev { 1.0 } else if c < lo_prev { -1.0 } else { 0.0 };
    let mitad = n / 2;
    let hi_1 = (0..mitad).map(|i| g(i, 1)).fold(f64::MIN, f64::max);
    let lo_1 = (0..mitad).map(|i| g(i, 2)).fold(f64::MAX, f64::min);
    let choch = if bos != 0.0 && ((bos > 0.0 && c > hi_1) || (bos < 0.0 && c < lo_1)) { bos } else { 0.0 };
    let fvg_arriba = if n >= 3 && g(n - 1, 2) > g(n - 3, 1) { g(n - 1, 2) - g(n - 3, 1) } else { 0.0 };
    let fvg_abajo = if n >= 3 && g(n - 1, 1) < g(n - 3, 2) { g(n - 3, 2) - g(n - 1, 1) } else { 0.0 };
    // Order block: ultima vela contraria antes del impulso
    let mut ob = 0.0;
    for i in (0..n - 1).rev() {
        if (c > o && g(i, 3) < g(i, 0)) || (c < o && g(i, 3) > g(i, 0)) { ob = g(i, 3); break; }
    }
    let tol = rango * 0.5;
    let eq_high = (0..n).filter(|&i| (g(i, 1) - hi_prev).abs() <= tol).count() as f64;
    let eq_low = (0..n).filter(|&i| (g(i, 2) - lo_prev).abs() <= tol).count() as f64;
    let pd = if hi_prev > lo_prev { (c - lo_prev) / (hi_prev - lo_prev) } else { 0.5 };
    let barrido = if h > hi_prev && c < hi_prev { -1.0 }
        else if l < lo_prev && c > lo_prev { 1.0 } else { 0.0 };
    let score = clamp(bos * 0.4 + barrido * 0.3
        + if patron == 1.0 || patron == 3.0 { 0.3 } else if patron == 2.0 || patron == 4.0 { -0.3 } else { 0.0 }
        + (0.5 - pd) * 0.2, -1.0, 1.0);
    vec![score, patron, fuerza, bos, choch, fvg_arriba, fvg_abajo, ob,
        eq_high, eq_low, clamp(pd, 0.0, 1.0), barrido]
}

// 4 Escaner: [n, tendencia,momento,vol,volRatio,distSR,precio,atr ..]
// -> por activo [score,entrada,objetivo,stop,calidad]
fn escaner(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 7 * n { return Vec::new(); }
    let mut out = Vec::with_capacity(5 * n);
    for i in 0..n {
        let b = 1 + 7 * i;
        let (t, m, v, vr, dsr, p, atr) =
            (at(d, b), at(d, b + 1), at(d, b + 2), at(d, b + 3), at(d, b + 4), at(d, b + 5), at(d, b + 6).abs());
        let score = clamp(0.35 * clamp(t, -1.0, 1.0) + 0.25 * clamp(m, -1.0, 1.0)
            + 0.15 * clamp(vr - 1.0, -1.0, 1.0) - 0.15 * clamp(v, 0.0, 1.0)
            + 0.10 * clamp(1.0 - dsr.abs(), -1.0, 1.0), -1.0, 1.0);
        let dir = if score >= 0.0 { 1.0 } else { -1.0 };
        let riesgo = if atr > 0.0 { atr } else { p.abs() * 0.01 };
        out.extend([score, p, p + dir * 2.0 * riesgo, p - dir * riesgo,
            clamp(score.abs(), 0.0, 1.0)]);
    }
    out
}

// 5 Backtest/Monte Carlo: [n,retornos..,nSims,semilla] ->
// [total,drawdown,profitFactor,esperanza,racha,p5,p25,p50,
//  p75,p95,walkForward]
fn backtest(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n < 5 || d.len() < 1 + n + 2 { return Vec::new(); }
    let r: Vec<f64> = (0..n).map(|i| at(d, 1 + i)).collect();
    let (mut capital, mut pico, mut dd) = (1.0f64, 1.0f64, 0.0f64);
    let (mut ganancias, mut perdidas) = (0.0, 0.0);
    let (mut racha, mut racha_max) = (0.0f64, 0.0f64);
    for x in &r {
        capital *= 1.0 + x;
        if capital > pico { pico = capital; }
        if pico > 0.0 { dd = dd.max((pico - capital) / pico); }
        if *x > 0.0 { ganancias += x; racha = 0.0; }
        else { perdidas -= x; racha += 1.0; racha_max = racha_max.max(racha); }
    }
    let pf = if perdidas > 0.0 { ganancias / perdidas } else if ganancias > 0.0 { 99.0 } else { 0.0 };
    let sims = cnt(d, 1 + n).clamp(10, 5000);
    let mut estado = (at(d, 2 + n).abs() as u64).max(1);
    let mut finales = Vec::with_capacity(sims);
    for _ in 0..sims {
        let mut cap = 1.0;
        for _ in 0..n {
            estado = estado.wrapping_mul(6364136223846793005).wrapping_add(1442695040888963407);
            let idx = ((estado >> 33) as usize) % n;
            cap *= 1.0 + r[idx];
        }
        finales.push(cap - 1.0);
    }
    let mitad = n / 2;
    let wf = if media(&r[..mitad]) == 0.0 { 0.0 }
        else { media(&r[mitad..]) / media(&r[..mitad]).abs() };
    vec![capital - 1.0, dd, pf, media(&r), racha_max,
        perc(&finales, 0.05), perc(&finales, 0.25), perc(&finales, 0.5),
        perc(&finales, 0.75), perc(&finales, 0.95), wf]
}

// 6 Decision papel: [senal,confianza,enfriamiento,opsHoy,
// maxOps,perdidaDia,maxPerdida,apal,maxApal,posicionAbierta]
// -> [accion,motivo,factor] motivo:0 ok,1 enfriamiento,
// 2 maxOps,3 perdida,4 apalancamiento,5 confianza,6 abierta
fn decision(d: &[f64]) -> Vec<f64> {
    if d.len() < 10 { return Vec::new(); }
    let (senal, conf) = (clamp(at(d, 0), -1.0, 1.0), clamp(at(d, 1), 0.0, 1.0));
    let motivo = if at(d, 2) > 0.0 { 1.0 }
        else if at(d, 4) > 0.0 && at(d, 3) >= at(d, 4) { 2.0 }
        else if at(d, 6) > 0.0 && at(d, 5) >= at(d, 6) { 3.0 }
        else if at(d, 8) > 0.0 && at(d, 7) > at(d, 8) { 4.0 }
        else if conf < 0.55 || senal.abs() < 0.15 { 5.0 }
        else if at(d, 9) > 0.0 { 6.0 } else { 0.0 };
    let accion = if motivo == 0.0 { senal.signum() } else { 0.0 };
    vec![accion, motivo, if motivo == 0.0 { conf } else { 0.0 }]
}

// 7 Ticket: [capital,riesgoPct,entrada,stop,objetivo,apal,
// direccion] -> [cantidad,nocional,margen,riesgo,ganancia,
// rr,liquidacion,parcial1,parcial2,stopMovil]
fn ticket(d: &[f64]) -> Vec<f64> {
    if d.len() < 7 { return Vec::new(); }
    let (cap, rp, e, s, o, apal, dir) =
        (at(d, 0).abs(), at(d, 1).abs(), at(d, 2), at(d, 3), at(d, 4),
         at(d, 5).abs().max(1.0), if at(d, 6) < 0.0 { -1.0 } else { 1.0 });
    let distancia = (e - s).abs();
    if cap == 0.0 || e == 0.0 || distancia == 0.0 { return Vec::new(); }
    let riesgo = cap * rp / 100.0;
    let cantidad = riesgo / distancia;
    let nocional = cantidad * e.abs();
    let margen = nocional / apal;
    let ganancia = cantidad * (o - e).abs();
    let rr = if riesgo > 0.0 { ganancia / riesgo } else { 0.0 };
    let liq = e * (1.0 - dir * (1.0 / apal) * 0.9);
    vec![cantidad, nocional, margen, riesgo, ganancia, rr, liq,
        e + dir * distancia, e + dir * 2.0 * distancia,
        e + dir * distancia * 0.5]
}

// 8 ANACRONIA: [precio,volDiaria,deriva,impacto,nH,h..] ->
// por horizonte [pSube,esperado,p5,p95,invalidacion] +
// sensibilidad [dPrecio,dVol,dNoticias]
fn anacronia(d: &[f64]) -> Vec<f64> {
    if d.len() < 5 { return Vec::new(); }
    let (p, vol, deriva, impacto) = (at(d, 0), at(d, 1).abs(), at(d, 2), clamp(at(d, 3), -1.0, 1.0));
    let nh = cnt(d, 4);
    if p <= 0.0 || nh == 0 || d.len() < 5 + nh { return Vec::new(); }
    let mu = deriva + impacto * vol * 0.5;
    let mut out = Vec::new();
    for i in 0..nh {
        let h = at(d, 5 + i).abs().max(0.01);
        let sigma = vol * h.sqrt();
        let z = if sigma > 0.0 { mu * h / sigma } else { 0.0 };
        let p_sube = clamp(0.5 + 0.5 * (z / (1.0 + z.abs())), 0.01, 0.99);
        out.extend([p_sube, p * (1.0 + mu * h),
            p * (1.0 + mu * h - 1.645 * sigma),
            p * (1.0 + mu * h + 1.645 * sigma),
            p * (1.0 - 2.0 * sigma)]);
    }
    out.extend([p * 0.01, p * vol, p * impacto * vol * 0.5]);
    out
}

// 9 Intermercado: [nSeries,nPuntos,series..] -> matriz n*n,
// beta vs primera (n), lead-lag correlacion rezago1 (n)
fn intermercado(d: &[f64]) -> Vec<f64> {
    let (ns, np) = (cnt(d, 0), cnt(d, 1));
    if ns < 2 || np < 5 || d.len() < 2 + ns * np { return Vec::new(); }
    let serie = |i: usize| -> Vec<f64> {
        (0..np).map(|j| at(d, 2 + i * np + j)).collect()
    };
    let mut out = Vec::new();
    for i in 0..ns {
        for j in 0..ns {
            out.push(if i == j { 1.0 } else { corr(&serie(i), &serie(j)) });
        }
    }
    let base = serie(0);
    let var_base = desv(&base).powi(2);
    for i in 0..ns {
        let s = serie(i);
        let (ms, mb) = (media(&s), media(&base));
        let cov: f64 = s.iter().zip(&base).map(|(a, b)| (a - ms) * (b - mb)).sum::<f64>() / np as f64;
        out.push(if var_base > 0.0 { cov / var_base } else { 0.0 });
    }
    for i in 0..ns {
        let s = serie(i);
        out.push(corr(&base[..np - 1], &s[1..]));
    }
    out
}

// 10 Anomalias/derivados: [n,rendimientos..,volActual,
// rangoActual,oi,funding,longShort,presion] ->
// [zRend,zVol,zRango,score,sesgo]
fn anomalias(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n < 5 || d.len() < 1 + n + 6 { return Vec::new(); }
    let r: Vec<f64> = (0..n).map(|i| at(d, 1 + i)).collect();
    let z = |actual: f64, hist: &[f64]| {
        let s = desv(hist);
        if s > 0.0 { (actual - media(hist)) / s } else { 0.0 }
    };
    let zr = z(*r.last().unwrap(), &r[..n - 1]);
    let vols: Vec<f64> = r.iter().map(|x| x.abs()).collect();
    let zv = z(at(d, 1 + n), &vols);
    let zrg = z(at(d, 2 + n), &vols);
    let score = clamp((zr.abs() + zv.abs() + zrg.abs()) / 9.0, 0.0, 1.0);
    let sesgo = clamp(clamp(at(d, 4 + n) * 100.0, -1.0, 1.0) * 0.4
        + clamp(at(d, 5 + n) - 1.0, -1.0, 1.0) * 0.3
        + clamp(at(d, 6 + n), -1.0, 1.0) * 0.3, -1.0, 1.0);
    vec![zr, zv, zrg, score, sesgo]
}

// 11 Ballenas: [n,montos..,direcciones..,horas..] ->
// [total,entradas,salidas,neto,concentracion,repetidos,
//  inusual,clasificacion]
fn ballenas(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 3 * n { return Vec::new(); }
    let montos: Vec<f64> = (0..n).map(|i| at(d, 1 + i).abs()).collect();
    let total: f64 = montos.iter().sum();
    let (mut entradas, mut salidas) = (0.0, 0.0);
    for i in 0..n {
        if at(d, 1 + n + i) >= 0.0 { entradas += montos[i]; } else { salidas += montos[i]; }
    }
    let mayor = montos.iter().cloned().fold(0.0, f64::max);
    let concentracion = if total > 0.0 { mayor / total } else { 0.0 };
    let mut repetidos = 0.0;
    for i in 0..n {
        for j in i + 1..n {
            if montos[i] > 0.0 && (montos[i] - montos[j]).abs() / montos[i] < 0.001 {
                repetidos += 1.0;
            }
        }
    }
    let inusual = if desv(&montos) > 0.0 {
        (mayor - media(&montos)) / desv(&montos)
    } else { 0.0 };
    let clasificacion = if mayor >= 1e8 { 3.0 } else if mayor >= 1e7 { 2.0 }
        else if mayor >= 1e6 { 1.0 } else { 0.0 };
    vec![total, entradas, salidas, entradas - salidas,
        concentracion, repetidos, inusual, clasificacion]
}

// 12 Relevancia noticias: [n,impacto,edadH,fuentes,afectados..]
// -> indices ordenados por score + scores
fn relevancia(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 4 * n { return Vec::new(); }
    let scores: Vec<f64> = (0..n).map(|i| {
        let b = 1 + 4 * i;
        at(d, b) * (-at(d, b + 1).abs() / 72.0).exp()
            + at(d, b + 2) * 0.2 + at(d, b + 3) * 0.1
    }).collect();
    let mut idx: Vec<usize> = (0..n).collect();
    idx.sort_by(|a, b| scores[*b].partial_cmp(&scores[*a]).unwrap());
    let mut out: Vec<f64> = idx.iter().map(|i| *i as f64).collect();
    out.extend(scores);
    out
}

// 13 SEC/Congreso: [n,monto,dias,tipo..] (tipo 1 compra,
// -1 venta) -> [score por fila.., totalCompras,totalVentas,
// cambioPct]
fn sec(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 3 * n { return Vec::new(); }
    let (mut compras, mut ventas) = (0.0, 0.0);
    let mut out = Vec::with_capacity(n + 3);
    for i in 0..n {
        let b = 1 + 3 * i;
        let (monto, dias, tipo) = (at(d, b).abs(), at(d, b + 1).abs(), at(d, b + 2));
        if tipo >= 0.0 { compras += monto; } else { ventas += monto; }
        out.push(clamp((monto.max(1.0).log10() - 3.0) / 5.0, 0.0, 1.0)
            * (-dias / 90.0).exp() * if tipo >= 0.0 { 1.0 } else { -1.0 });
    }
    let cambio = if compras + ventas > 0.0 {
        (compras - ventas) / (compras + ventas) * 100.0
    } else { 0.0 };
    out.extend([compras, ventas, cambio]);
    out
}

// 14 Aprendizaje: [nCasos,nFeat,X..,y..] regresion
// logistica -> [pesos..,sesgo,exactitud,aciertoReciente,
// cambio,muestraSuficiente]
fn aprendizaje(d: &[f64]) -> Vec<f64> {
    let (n, nf) = (cnt(d, 0), cnt(d, 1));
    if n < 10 || nf == 0 || nf > 32 || d.len() < 2 + n * nf + n { return Vec::new(); }
    let x = |i: usize, j: usize| at(d, 2 + i * nf + j);
    let y = |i: usize| clamp(at(d, 2 + n * nf + i), 0.0, 1.0);
    let mut w = vec![0.0; nf];
    let mut sesgo = 0.0;
    for _ in 0..200 {
        let (mut gw, mut gb) = (vec![0.0; nf], 0.0);
        for i in 0..n {
            let z: f64 = (0..nf).map(|j| w[j] * x(i, j)).sum::<f64>() + sesgo;
            let p = 1.0 / (1.0 + (-clamp(z, -30.0, 30.0)).exp());
            let e = p - y(i);
            for j in 0..nf { gw[j] += e * x(i, j); }
            gb += e;
        }
        for j in 0..nf { w[j] -= 0.1 * (gw[j] / n as f64 + 0.01 * w[j]); }
        sesgo -= 0.1 * gb / n as f64;
    }
    let acierto = |desde: usize, hasta: usize| -> f64 {
        if hasta <= desde { return 0.0; }
        let mut ok = 0.0;
        for i in desde..hasta {
            let z: f64 = (0..nf).map(|j| w[j] * x(i, j)).sum::<f64>() + sesgo;
            let p = 1.0 / (1.0 + (-clamp(z, -30.0, 30.0)).exp());
            if (p >= 0.5) == (y(i) >= 0.5) { ok += 1.0; }
        }
        ok / (hasta - desde) as f64
    };
    let mitad = n / 2;
    let reciente = acierto(mitad, n);
    let anterior = acierto(0, mitad);
    let exactitud = acierto(0, n);
    let mut out = w;
    out.extend([sesgo, exactitud, reciente, reciente - anterior,
        if n >= 30 { 1.0 } else { 0.0 }]);
    out
}

// 15 Consenso: [n,voto,confianza,peso..] -> [direccion,
// confianza,desacuerdo,noEntrar,score]
fn consenso(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 3 * n { return Vec::new(); }
    let (mut suma, mut pesos, mut positivos, mut negativos) = (0.0, 0.0, 0.0, 0.0);
    for i in 0..n {
        let b = 1 + 3 * i;
        let (v, c, p) = (clamp(at(d, b), -1.0, 1.0),
            clamp(at(d, b + 1), 0.0, 1.0), at(d, b + 2).abs());
        suma += v * c * p;
        pesos += c * p;
        if v > 0.1 { positivos += c * p; }
        if v < -0.1 { negativos += c * p; }
    }
    let score = if pesos > 0.0 { suma / pesos } else { 0.0 };
    let total = positivos + negativos;
    let desacuerdo = if total > 0.0 {
        1.0 - (positivos - negativos).abs() / total
    } else { 0.0 };
    let no_entrar = if desacuerdo > 0.6 || score.abs() < 0.15 { 1.0 } else { 0.0 };
    vec![score.signum(), clamp(score.abs(), 0.0, 1.0),
        desacuerdo, no_entrar, score]
}

// 17 LTTB: [n,x,y..,objetivo] -> [indices..,minY,maxY]
fn lttb(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n < 3 || d.len() < 1 + 2 * n + 1 { return Vec::new(); }
    let objetivo = cnt(d, 1 + 2 * n).clamp(3, n);
    let px = |i: usize| at(d, 1 + 2 * i);
    let py = |i: usize| at(d, 2 + 2 * i);
    let mut elegidos = vec![0usize];
    let cubeta = (n - 2) as f64 / (objetivo - 2) as f64;
    let mut a = 0usize;
    for i in 0..objetivo - 2 {
        let ini = ((i as f64 * cubeta) as usize + 1).min(n - 1);
        let fin = (((i + 1) as f64 * cubeta) as usize + 1).min(n - 1);
        let sig_ini = fin;
        let sig_fin = (((i + 2) as f64 * cubeta) as usize + 1).min(n);
        let (mut ax, mut ay, mut cuenta) = (0.0, 0.0, 0.0);
        for j in sig_ini..sig_fin { ax += px(j); ay += py(j); cuenta += 1.0; }
        if cuenta > 0.0 { ax /= cuenta; ay /= cuenta; }
        let (mut mejor, mut mejor_area) = (ini, -1.0f64);
        for j in ini..fin.max(ini + 1) {
            let area = ((px(a) - ax) * (py(j) - py(a))
                - (px(a) - px(j)) * (ay - py(a))).abs() / 2.0;
            if area > mejor_area { mejor_area = area; mejor = j; }
        }
        elegidos.push(mejor);
        a = mejor;
    }
    elegidos.push(n - 1);
    let ys: Vec<f64> = (0..n).map(|i| py(i)).collect();
    let mut out: Vec<f64> = elegidos.iter().map(|i| *i as f64).collect();
    out.extend([ys.iter().cloned().fold(f64::MAX, f64::min),
        ys.iter().cloned().fold(f64::MIN, f64::max)]);
    out
}

// 18 Normalizar velas: [n,t,o,h,l,c,v..] -> [nOk,descartadas,
// huecos, t,o,h,l,c,v.. ordenadas sin duplicados imposibles]
fn normalizar(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 6 * n { return Vec::new(); }
    let mut filas: Vec<[f64; 6]> = (0..n).map(|i| {
        let b = 1 + 6 * i;
        [at(d, b), at(d, b + 1), at(d, b + 2), at(d, b + 3), at(d, b + 4), at(d, b + 5)]
    }).collect();
    filas.sort_by(|a, b| a[0].partial_cmp(&b[0]).unwrap());
    let mut out_filas: Vec<[f64; 6]> = Vec::new();
    let mut descartadas = 0.0;
    for fila in filas {
        let valida = fila[0] >= 0.0 && fila[1] > 0.0 && fila[4] > 0.0
            && fila[2] >= fila[1].max(fila[4]) && fila[3] <= fila[1].min(fila[4])
            && fila[3] > 0.0 && fila[5] >= 0.0;
        if !valida { descartadas += 1.0; continue; }
        if let Some(ultima) = out_filas.last() {
            if ultima[0] == fila[0] { descartadas += 1.0; continue; }
        }
        out_filas.push(fila);
    }
    let mut huecos = 0.0;
    if out_filas.len() > 2 {
        let deltas: Vec<f64> = out_filas.windows(2).map(|w| w[1][0] - w[0][0]).collect();
        let paso = perc(&deltas, 0.5);
        if paso > 0.0 {
            huecos = deltas.iter().filter(|x| **x > paso * 1.5).count() as f64;
        }
    }
    let mut out = vec![out_filas.len() as f64, descartadas, huecos];
    for fila in out_filas { out.extend(fila); }
    out
}

// 19 Comprimir serie: [n,valores..] delta zigzag varint como
// bytes en doubles -> [nOriginal,hash,bytes..]
fn comprimir(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + n { return Vec::new(); }
    let mut bytes: Vec<f64> = Vec::new();
    let mut previo: i64 = 0;
    for i in 0..n {
        let v = (at(d, 1 + i) * 1e6).round() as i64;
        let delta = v.wrapping_sub(previo);
        previo = v;
        let mut zz = ((delta << 1) ^ (delta >> 63)) as u64;
        loop {
            let mut b = (zz & 0x7f) as u8;
            zz >>= 7;
            if zz > 0 { b |= 0x80; }
            bytes.push(b as f64);
            if zz == 0 { break; }
        }
    }
    let mut hash: u64 = 0xcbf29ce484222325;
    for b in &bytes {
        hash ^= *b as u64;
        hash = hash.wrapping_mul(0x100000001b3);
    }
    let mut out = vec![n as f64, (hash % 9007199254740991) as f64];
    out.extend(bytes);
    out
}

// 23 Descomprimir: [nOriginal,hash,bytes..] -> valores
fn descomprimir(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 3 { return Vec::new(); }
    let mut out = Vec::with_capacity(n);
    let mut previo: i64 = 0;
    let mut i = 2usize;
    while out.len() < n && i < d.len() {
        let (mut zz, mut shift) = (0u64, 0u32);
        loop {
            if i >= d.len() || shift > 63 { return Vec::new(); }
            let b = at(d, i) as u64;
            i += 1;
            zz |= (b & 0x7f) << shift;
            shift += 7;
            if b & 0x80 == 0 { break; }
        }
        let delta = ((zz >> 1) as i64) ^ -((zz & 1) as i64);
        previo = previo.wrapping_add(delta);
        out.push(previo as f64 / 1e6);
    }
    if out.len() != n { return Vec::new(); }
    out
}

// 20 Alertas lote: [n,tipo,umbral,valor,enfriamiento,
// prioridad..] tipo 1 valor>=umbral, -1 valor<=umbral ->
// [indices disparadas.., prioridadMaxima]
fn alertas(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 5 * n { return Vec::new(); }
    let mut out = Vec::new();
    let mut prioridad_max = 0.0f64;
    for i in 0..n {
        let b = 1 + 5 * i;
        let (tipo, umbral, valor, enf, pri) =
            (at(d, b), at(d, b + 1), at(d, b + 2), at(d, b + 3), at(d, b + 4));
        let dispara = enf <= 0.0 && ((tipo >= 0.0 && valor >= umbral)
            || (tipo < 0.0 && valor <= umbral));
        if dispara {
            out.push(i as f64);
            prioridad_max = prioridad_max.max(pri);
        }
    }
    out.push(prioridad_max);
    out
}

// 21 Portafolio: [nPos,valor,retorno..,nSerie,serieCapital..]
// -> [total,exposicion,concentracion,sharpe,sortino,var95,dd]
fn portafolio(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 2 * n + 1 { return Vec::new(); }
    let valores: Vec<f64> = (0..n).map(|i| at(d, 1 + 2 * i).abs()).collect();
    let total: f64 = valores.iter().sum();
    let concentracion = if total > 0.0 {
        valores.iter().map(|v| (v / total).powi(2)).sum()
    } else { 0.0 };
    let ns = cnt(d, 1 + 2 * n);
    let serie: Vec<f64> = if ns >= 2 && d.len() >= 2 + 2 * n + ns {
        (0..ns).map(|i| at(d, 2 + 2 * n + i)).collect()
    } else { Vec::new() };
    let rendimientos: Vec<f64> = serie.windows(2)
        .filter(|w| w[0] > 0.0).map(|w| w[1] / w[0] - 1.0).collect();
    let sharpe = if desv(&rendimientos) > 0.0 {
        media(&rendimientos) / desv(&rendimientos) * (252.0f64).sqrt()
    } else { 0.0 };
    let negativos: Vec<f64> = rendimientos.iter().cloned().filter(|x| *x < 0.0).collect();
    let sortino = if desv(&negativos) > 0.0 {
        media(&rendimientos) / desv(&negativos) * (252.0f64).sqrt()
    } else { 0.0 };
    let var95 = -perc(&rendimientos, 0.05);
    let (mut pico, mut dd) = (0.0f64, 0.0f64);
    for v in &serie {
        if *v > pico { pico = *v; }
        if pico > 0.0 { dd = dd.max((pico - v) / pico); }
    }
    vec![total, total, concentracion, sharpe, sortino, var95, dd]
}

// 22 Miedo/codicia propio: [vol,momento,volumen,dominancia,
// busquedas, pesos x5] componentes 0..100 -> [score,comp..]
fn miedo(d: &[f64]) -> Vec<f64> {
    if d.len() < 10 { return Vec::new(); }
    let comp = [
        clamp(100.0 - at(d, 0), 0.0, 100.0),
        clamp(50.0 + at(d, 1) * 5.0, 0.0, 100.0),
        clamp(at(d, 2), 0.0, 100.0),
        clamp(100.0 - at(d, 3), 0.0, 100.0),
        clamp(at(d, 4), 0.0, 100.0),
    ];
    let (mut suma, mut pesos) = (0.0, 0.0);
    for i in 0..5 {
        let p = at(d, 5 + i).abs();
        suma += comp[i] * p;
        pesos += p;
    }
    let score = if pesos > 0.0 { suma / pesos } else { media(&comp) };
    let mut out = vec![clamp(score, 0.0, 100.0)];
    out.extend(comp);
    out
}

// 24 Impacto vivo continuo: [base,edadHoras,variacion,
// volRatio] -> [impacto] sin suelo fijo: sigue bajando
// con la antiguedad (fase 224, noticias viejas NVDA).
fn impacto_continuo(d: &[f64]) -> Vec<f64> {
    if d.len() < 4 { return Vec::new(); }
    let base = clamp(at(d, 0), 0.0, 10.0);
    let edad = if d[1].is_finite() && d[1] >= 0.0 { d[1] } else { 24.0 * 365.0 };
    let decaimiento = (-edad / 240.0).exp();
    let confirma = if edad <= 72.0 {
        clamp(at(d, 2).abs(), 0.0, 10.0) / 20.0
            + clamp(at(d, 3) - 1.0, 0.0, 2.0) / 4.0
    } else { 0.0 };
    vec![clamp(base * decaimiento + confirma * decaimiento, 0.001, 10.0)]
}

/// Texto en lote fase 224: op 16 buscador (consulta +
/// candidatos -> puntuacion por candidato), op 12
/// similitud de la primera contra el resto.
pub fn texto224(op: i32, textos: &[String]) -> Vec<f64> {
    if op == 31 { return catalogo_unir(textos); }
    if op == 32 { return noticias_grupos(textos); }
    if textos.len() < 2 { return Vec::new(); }
    let norm = |s: &str| super::sin_acentos(s);
    let consulta = norm(&textos[0]);
    let tokens = |s: &str| -> Vec<String> {
        s.split(|c: char| !c.is_alphanumeric())
            .filter(|t| t.len() > 1).map(|t| t.to_string()).collect()
    };
    let qt = tokens(&consulta);
    textos[1..].iter().map(|t| {
        let nt = norm(t);
        if op == 16 {
            if consulta.is_empty() { return 0.0; }
            if nt == consulta { return 100.0; }
            if nt.starts_with(&consulta) { return 90.0; }
            if nt.contains(&consulta) { return 80.0; }
            let tt = tokens(&nt);
            let comunes = qt.iter().filter(|q| tt.contains(q)).count() as f64;
            if qt.is_empty() { 0.0 } else { comunes / qt.len() as f64 * 60.0 }
        } else {
            let tt = tokens(&nt);
            let comunes = qt.iter().filter(|q| tt.contains(q)).count() as f64;
            let union = (qt.len() + tt.len()) as f64 - comunes;
            if union <= 0.0 { 0.0 } else { comunes / union }
        }
    }).collect()
}


// Fase 229: lo que faltaba recomendado para Rust, con
// respaldo Kotlin identico en Motor.kt. Red, descarga,
// decodificacion y dibujo siguen en Android/Kotlin.

// 25 Catalogos siete exchanges: [n, variacion..] ->
// [na, indices alcistas desc, nb, indices bajistas asc,
//  nr, indices radar100 por |variacion| desc]
fn catalogos(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + n { return Vec::new(); }
    let v: Vec<f64> = (0..n).map(|i| at(d, 1 + i)).collect();
    let mut alc: Vec<usize> = (0..n).filter(|&i| v[i] > 0.0).collect();
    alc.sort_by(|&a, &b| v[b].partial_cmp(&v[a]).unwrap());
    let mut baj: Vec<usize> = (0..n).filter(|&i| v[i] < 0.0).collect();
    baj.sort_by(|&a, &b| v[a].partial_cmp(&v[b]).unwrap());
    let mut radar: Vec<usize> = (0..n).collect();
    radar.sort_by(|&a, &b| v[b].abs().partial_cmp(&v[a].abs()).unwrap());
    radar.truncate(100);
    let mut out = vec![alc.len() as f64];
    out.extend(alc.iter().map(|&i| i as f64));
    out.push(baj.len() as f64);
    out.extend(baj.iter().map(|&i| i as f64));
    out.push(radar.len() as f64);
    out.extend(radar.iter().map(|&i| i as f64));
    out
}

// 26 Alertas: [ahora, n, precio, umbral, direccion,
// venceEn, ultimoAviso, enfriamiento] * n ->
// por regla [dispara, vencida, faltaSeg]
fn alertas_vencimientos(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 1);
    if n == 0 || d.len() < 2 + 6 * n { return Vec::new(); }
    let ahora = at(d, 0);
    let mut out = Vec::with_capacity(3 * n);
    for i in 0..n {
        let b = 2 + 6 * i;
        let (precio, umbral, dir) = (at(d, b), at(d, b + 1), at(d, b + 2));
        let (vence, ultimo, enfria) = (at(d, b + 3), at(d, b + 4), at(d, b + 5));
        let vencida = vence > 0.0 && ahora >= vence;
        let cruza = if dir >= 0.0 { precio >= umbral } else { precio <= umbral };
        let enfriando = ultimo > 0.0 && enfria > 0.0 && ahora - ultimo < enfria;
        out.push(if cruza && !vencida && !enfriando { 1.0 } else { 0.0 });
        out.push(if vencida { 1.0 } else { 0.0 });
        out.push(if vence > 0.0 { (vence - ahora).max(0.0) } else { -1.0 });
    }
    out
}

// 27 Noticias: [ahora, n, impacto, hora..] ->
// [indices ordenados por impacto decaido, puntuaciones]
fn noticias_orden(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 1);
    if n == 0 || d.len() < 2 + 2 * n { return Vec::new(); }
    let ahora = at(d, 0);
    let puntos: Vec<f64> = (0..n).map(|i| {
        let impacto = clamp(at(d, 2 + 2 * i), 0.0, 10.0);
        let edad_h = ((ahora - at(d, 3 + 2 * i)) / 3600.0).max(0.0);
        impacto * (-edad_h / 240.0).exp()
    }).collect();
    let mut idx: Vec<usize> = (0..n).collect();
    idx.sort_by(|&a, &b| puntos[b].partial_cmp(&puntos[a]).unwrap());
    let mut out: Vec<f64> = idx.iter().map(|&i| i as f64).collect();
    out.extend(idx.iter().map(|&i| puntos[i]));
    out
}

// 28 Portafolio: [n, valor, variacion..] ->
// [total, exposicionMaxPct, drawdownEst, volPonderada, hhi]
fn portafolio_riesgo(d: &[f64]) -> Vec<f64> {
    let n = cnt(d, 0);
    if n == 0 || d.len() < 1 + 2 * n { return Vec::new(); }
    let valores: Vec<f64> = (0..n).map(|i| at(d, 1 + 2 * i).abs()).collect();
    let total: f64 = valores.iter().sum();
    if total <= 0.0 { return Vec::new(); }
    let pesos: Vec<f64> = valores.iter().map(|v| v / total).collect();
    let expo = pesos.iter().cloned().fold(0.0, f64::max) * 100.0;
    let hhi: f64 = pesos.iter().map(|p| p * p).sum();
    let vol: f64 = (0..n).map(|i| pesos[i] * at(d, 2 + 2 * i).abs()).sum();
    let dd = clamp(vol / 100.0, 0.0, 1.0);
    vec![total, expo, dd, vol, hhi]
}

// 29 Geometria grafica: [ancho, alto, n, o,h,l,c..] ->
// [min, max, x.., yCierre..] en pixeles del lienzo
fn geometria_grafica(d: &[f64]) -> Vec<f64> {
    let (ancho, alto) = (at(d, 0), at(d, 1));
    let n = cnt(d, 2);
    if ancho <= 0.0 || alto <= 0.0 || n == 0 || d.len() < 3 + 4 * n {
        return Vec::new();
    }
    let mut min = f64::MAX; let mut max = f64::MIN;
    for i in 0..n {
        min = min.min(at(d, 3 + 4 * i + 2));
        max = max.max(at(d, 3 + 4 * i + 1));
    }
    if max <= min { max = min + 1.0; }
    let mut out = vec![min, max];
    for i in 0..n {
        out.push(if n == 1 { ancho / 2.0 }
            else { ancho * i as f64 / (n - 1) as f64 });
    }
    for i in 0..n {
        let c = at(d, 3 + 4 * i + 3);
        out.push(alto - (c - min) / (max - min) * alto);
    }
    out
}

// 30 Iconos: [limiteBytes, n, ancho, alto, bytes..] ->
// [indiceMejor, valido.., escala..] (descarga y
// decodificacion siguen en Android)
fn iconos_validar(d: &[f64]) -> Vec<f64> {
    let limite = at(d, 0);
    let n = cnt(d, 1);
    if n == 0 || d.len() < 2 + 3 * n { return Vec::new(); }
    let mut mejor = -1.0; let mut mejor_puntos = -1.0;
    let mut validos = Vec::with_capacity(n);
    let mut escalas = Vec::with_capacity(n);
    for i in 0..n {
        let (w, h, bytes) = (at(d, 2 + 3 * i), at(d, 3 + 3 * i), at(d, 4 + 3 * i));
        let valido = w >= 16.0 && h >= 16.0 && bytes >= 200.0
            && (limite <= 0.0 || bytes <= limite);
        validos.push(if valido { 1.0 } else { 0.0 });
        escalas.push(if w > 0.0 { clamp(160.0 / w, 0.1, 4.0) } else { 0.0 });
        if valido {
            let cuadrado = 1.0 - ((w - h).abs() / w.max(h)).min(1.0);
            let puntos = cuadrado * 1000.0 + w.min(512.0);
            if puntos > mejor_puntos { mejor_puntos = puntos; mejor = i as f64; }
        }
    }
    let mut out = vec![mejor];
    out.extend(validos);
    out.extend(escalas);
    out
}

// Fase 230: resto recomendado para Rust, respaldo
// Kotlin identico en Motor.kt. Red, descarga,
// decodificacion y dibujo siguen en Android/Kotlin.

// 31 Catalogos (texto): simbolos/ids de los siete
// exchanges -> indice representante de cada uno tras
// unir/deduplicar/resolver mismo simbolo (BTCUSDT,
// BTC/USDT y BTCUSD son BTC; ids con exchange se
// conservan distintos). Red sigue en Kotlin.
fn catalogo_unir(textos: &[String]) -> Vec<f64> {
    if textos.is_empty() { return Vec::new(); }
    let base = |s: &str| -> String {
        let limpio: String = super::sin_acentos(s)
            .chars().filter(|c| c.is_ascii_alphanumeric())
            .collect::<String>().to_uppercase();
        for q in ["USDT", "USDC", "USD"] {
            if limpio.len() > q.len() && limpio.ends_with(q) {
                return limpio[..limpio.len() - q.len()].to_string();
            }
        }
        limpio
    };
    let mut reps: Vec<(String, usize)> = Vec::new();
    textos.iter().enumerate().map(|(i, t)| {
        let b = base(t);
        if b.is_empty() { return i as f64; }
        if let Some((_, r)) = reps.iter().find(|(k, _)| *k == b) {
            *r as f64
        } else { reps.push((b, i)); i as f64 }
    }).collect()
}

// 32 Noticias (texto): titulares -> por titular
// [grupo, nEntidades, impactoEntidades]. Agrupa
// duplicados de fuentes distintas por Jaccard >= 0.45
// contra el representante y detecta entidades
// mercados/empresas/personas del diccionario comun.
// Descarga sigue en Kotlin.
const ENTIDADES230: &[&[&str]] = &[
    &["bitcoin", "btc"], &["ethereum", "eth"],
    &["solana", "sol"], &["xrp", "ripple"],
    &["nvidia", "nvda"], &["apple", "aapl"],
    &["microsoft", "msft"], &["tesla", "tsla"],
    &["binance"], &["coinbase"], &["kraken"],
    &["bybit"], &["bitget"], &["bingx"], &["bitso"],
    &["okx"], &["mexc"], &["blackrock"],
    &["fed", "reserva federal"], &["sec"],
    &["trump"], &["musk"], &["horizen", "zen"],
    &["dash"], &["monero", "xmr"],
    &["hyperliquid", "hype"], &["oro", "gold"],
    &["petroleo", "oil", "wti"], &["nasdaq"],
];
fn noticias_grupos(textos: &[String]) -> Vec<f64> {
    if textos.is_empty() { return Vec::new(); }
    let vacias = ["the", "and", "for", "con", "del",
        "los", "las", "una", "por", "para", "que"];
    let tokens = |s: &str| -> Vec<String> {
        let mut v: Vec<String> = super::sin_acentos(s)
            .split(|c: char| !c.is_ascii_alphanumeric())
            .filter(|t| t.len() >= 3 && !vacias.contains(t))
            .map(|t| t.to_string()).collect();
        v.sort(); v.dedup(); v
    };
    let toks: Vec<Vec<String>> =
        textos.iter().map(|t| tokens(t)).collect();
    let mut reps: Vec<usize> = Vec::new();
    let mut out = Vec::with_capacity(3 * textos.len());
    for i in 0..textos.len() {
        let mut grupo = i;
        for &r in &reps {
            let comunes = toks[i].iter()
                .filter(|t| toks[r].contains(t)).count() as f64;
            let union = (toks[i].len() + toks[r].len()) as f64
                - comunes;
            if union > 0.0 && comunes / union >= 0.45 {
                grupo = r; break;
            }
        }
        if grupo == i { reps.push(i); }
        let plano = format!(" {} ",
            super::sin_acentos(&textos[i])
                .replace(|c: char| !c.is_ascii_alphanumeric(), " "));
        let n_ent = ENTIDADES230.iter().filter(|alias| {
            alias.iter().any(|a| plano.contains(
                &format!(" {} ", a)))
        }).count() as f64;
        out.push(grupo as f64);
        out.push(n_ent);
        out.push((2.0 * n_ent).min(10.0));
    }
    out
}

// 33 Geometria completa: [ancho, alto, n, o,h,l,c..]
// -> [min, max, fibY x7, ichimokuY x4 (tenkan, kijun,
// senkouA, senkouB), canalY x4 (supIni, supFin,
// infIni, infFin), soporteY, resistenciaY,
// mapaCalor x10 intensidades 0..1 por fila de precio].
// Dibujo Compose sigue en Kotlin.
fn geometria_completa(d: &[f64]) -> Vec<f64> {
    let (ancho, alto) = (at(d, 0), at(d, 1));
    let n = cnt(d, 2);
    if ancho <= 0.0 || alto <= 0.0 || n < 10
        || d.len() < 3 + 4 * n { return Vec::new(); }
    let h: Vec<f64> = (0..n).map(|i| at(d, 3 + 4 * i + 1)).collect();
    let l: Vec<f64> = (0..n).map(|i| at(d, 3 + 4 * i + 2)).collect();
    let c: Vec<f64> = (0..n).map(|i| at(d, 3 + 4 * i + 3)).collect();
    let max = h.iter().cloned().fold(f64::MIN, f64::max);
    let min = l.iter().cloned().fold(f64::MAX, f64::min);
    if max <= min { return Vec::new(); }
    let y = |p: f64| alto - (p - min) / (max - min) * alto;
    let mid = |p: usize| -> f64 {
        let s = n.saturating_sub(p);
        (h[s..].iter().cloned().fold(f64::MIN, f64::max)
            + l[s..].iter().cloned().fold(f64::MAX, f64::min)) / 2.0
    };
    let (tenkan, kijun) = (mid(9), mid(26));
    let mut out = vec![min, max];
    for r in [0.0, 0.236, 0.382, 0.5, 0.618, 0.786, 1.0] {
        out.push(y(max - (max - min) * r));
    }
    out.push(y(tenkan)); out.push(y(kijun));
    out.push(y((tenkan + kijun) / 2.0)); out.push(y(mid(52)));
    // Canal: regresion lineal de cierres +- 2 desv.
    let mx = (n - 1) as f64 / 2.0; let my = media(&c);
    let num: f64 = (0..n).map(|i| (i as f64 - mx) * (c[i] - my)).sum();
    let den: f64 = (0..n).map(|i| (i as f64 - mx).powi(2)).sum();
    let pend = if den == 0.0 { 0.0 } else { num / den };
    let base0 = my - pend * mx;
    let resid: Vec<f64> = (0..n)
        .map(|i| c[i] - (base0 + pend * i as f64)).collect();
    let banda = 2.0 * desv(&resid);
    out.push(y(base0 + banda));
    out.push(y(base0 + pend * (n - 1) as f64 + banda));
    out.push(y(base0 - banda));
    out.push(y(base0 + pend * (n - 1) as f64 - banda));
    let soporte = l[n.saturating_sub(20)..].iter()
        .cloned().fold(f64::MAX, f64::min);
    let resistencia = h[n.saturating_sub(20)..].iter()
        .cloned().fold(f64::MIN, f64::max);
    out.push(y(soporte)); out.push(y(resistencia));
    let mut calor = [0.0f64; 10];
    for i in 0..n {
        let fila = (((c[i] - min) / (max - min)) * 9.0)
            .round().clamp(0.0, 9.0) as usize;
        calor[fila] += 1.0;
    }
    let tope = calor.iter().cloned().fold(0.0, f64::max);
    for v in calor { out.push(if tope > 0.0 { v / tope } else { 0.0 }); }
    out
}

// 34 Cache iconos: [limiteBytes, ahoraSeg, n,
// bytes, ultimoUsoSeg, valido..] -> [accion..,
// bytesTras.., totalTras]; accion 0 conservar,
// 1 comprimir (estimado 35% si > 200 KB), 2 borrar
// (invalido o mas viejo hasta caber en el limite).
// Descarga/decodificacion siguen en Android.
fn cache_iconos(d: &[f64]) -> Vec<f64> {
    let limite = at(d, 0);
    let n = cnt(d, 2);
    if n == 0 || d.len() < 3 + 3 * n { return Vec::new(); }
    let mut accion = vec![0.0; n];
    let mut tras = vec![0.0; n];
    for i in 0..n {
        let bytes = at(d, 3 + 3 * i).max(0.0);
        let valido = at(d, 5 + 3 * i) >= 1.0 && bytes >= 200.0;
        if !valido { accion[i] = 2.0; tras[i] = 0.0; }
        else if bytes > 200_000.0 {
            accion[i] = 1.0; tras[i] = (bytes * 0.35).round();
        } else { tras[i] = bytes; }
    }
    let mut total: f64 = tras.iter().sum();
    if limite > 0.0 && total > limite {
        let mut orden: Vec<usize> = (0..n)
            .filter(|&i| accion[i] != 2.0).collect();
        orden.sort_by(|&a, &b| at(d, 4 + 3 * a)
            .partial_cmp(&at(d, 4 + 3 * b)).unwrap());
        for i in orden {
            if total <= limite { break; }
            total -= tras[i]; tras[i] = 0.0; accion[i] = 2.0;
        }
    }
    let mut out = accion;
    out.extend(tras);
    out.push(total);
    out
}

// 35 Lectura datos grandes: [tipo, n, valores..]
// tipo 1 precios/velas (>0), 2 libro (>=0),
// 3 noticias impacto (0..10) -> [validos, invalidos,
// min, max, media, desv, suma, ultimo, limpios..].
// Conexion de red sigue en Kotlin.
fn lectura_datos(d: &[f64]) -> Vec<f64> {
    let tipo = at(d, 0);
    let n = cnt(d, 1);
    if n == 0 || d.len() < 2 + n { return Vec::new(); }
    let mut limpios: Vec<f64> = Vec::new();
    for i in 0..n {
        let v = d[2 + i];
        if !v.is_finite() { continue; }
        let ok = match tipo as i32 {
            1 => v > 0.0,
            2 => v >= 0.0,
            3 => (0.0..=10.0).contains(&v),
            _ => true,
        };
        if ok { limpios.push(v); }
    }
    if limpios.is_empty() { return Vec::new(); }
    let mut out = vec![
        limpios.len() as f64,
        (n - limpios.len()) as f64,
        limpios.iter().cloned().fold(f64::MAX, f64::min),
        limpios.iter().cloned().fold(f64::MIN, f64::max),
        media(&limpios), desv(&limpios),
        limpios.iter().sum(),
        *limpios.last().unwrap(),
    ];
    out.extend(limpios);
    out
}

#[cfg(test)]
mod pruebas230 {
    use super::*;
    #[test]
    fn catalogo_y_noticias230() {
        let r = catalogo_unir(&["BTCUSDT".into(),
            "BTC/USDT".into(), "ETHUSD".into(),
            "ex226-binance-btc".into()]);
        assert_eq!(r, vec![0.0, 0.0, 2.0, 3.0]);
        let n = noticias_grupos(&[
            "Bitcoin sube tras compra de Binance".into(),
            "Bitcoin sube tras compra Binance hoy".into(),
            "Apple presenta resultados trimestrales".into()]);
        assert_eq!(n[0], 0.0); assert_eq!(n[3], 0.0);
        assert_eq!(n[6], 2.0); assert!(n[1] >= 2.0);
    }
    #[test]
    fn geometria_cache_lectura230() {
        let mut d = vec![100.0, 50.0, 20.0];
        for i in 0..20 {
            let p = 100.0 + i as f64;
            d.extend([p, p + 2.0, p - 2.0, p + 1.0]);
        }
        assert_eq!(lote224(33, &d).len(), 29);
        let c = lote224(34, &[300000.0, 1000.0, 3.0,
            400000.0, 900.0, 1.0,
            100000.0, 100.0, 1.0,
            50.0, 950.0, 0.0]);
        assert_eq!(c[0], 1.0); assert_eq!(c[2], 2.0);
        let l = lote224(35, &[1.0, 4.0, 10.0, -1.0, 20.0, 30.0]);
        assert_eq!(l[0], 3.0); assert_eq!(l[1], 1.0);
        assert_eq!(l[4], 20.0);
    }
}

#[cfg(test)]
mod pruebas224 {
    #[test]
    fn fase229_catalogos_alertas_noticias() {
        let r = lote224(25, &[4.0, 5.0, -3.0, 10.0, -1.0]);
        assert_eq!(r[0], 2.0); assert_eq!(r[1], 2.0);
        assert_eq!(r[3], 2.0); assert_eq!(r[4], 1.0);
        let a = lote224(26, &[1000.0, 1.0, 110.0, 100.0, 1.0, 2000.0, 0.0, 60.0]);
        assert_eq!(a, vec![1.0, 0.0, 1000.0]);
        let n = lote224(27, &[3600.0, 2.0, 5.0, 0.0, 9.0, 3600.0]);
        assert_eq!(n[0], 1.0);
    }
    #[test]
    fn fase229_portafolio_geometria_iconos() {
        let p = lote224(28, &[2.0, 75.0, 4.0, 25.0, -8.0]);
        assert_eq!(p[0], 100.0); assert_eq!(p[1], 75.0);
        let g = lote224(29, &[100.0, 50.0, 2.0,
            10.0, 12.0, 9.0, 11.0, 11.0, 13.0, 10.0, 12.0]);
        assert_eq!(g[0], 9.0); assert_eq!(g[1], 13.0);
        let i = lote224(30, &[100000.0, 2.0,
            160.0, 160.0, 5000.0, 32.0, 64.0, 1000.0]);
        assert_eq!(i[0], 0.0); assert_eq!(i[1], 1.0);
    }

    use super::*;

    #[test]
    fn libro_desequilibrio_y_paredes() {
        let r = lote224(1, &[100.0, 2.0, 99.0, 10.0, 98.0, 5.0,
            2.0, 101.0, 4.0, 102.0, 20.0]);
        assert!(r[0] < 0.0);
        assert_eq!(r[3], 99.0);
        assert_eq!(r[5], 102.0);
    }

    #[test]
    fn niveles_y_patrones() {
        let mut d = vec![30.0];
        for i in 0..30 {
            let p = 100.0 + i as f64;
            d.extend([p, p + 2.0, p - 2.0, p + 1.0]);
        }
        assert_eq!(lote224(2, &d).len(), 29);
        assert_eq!(lote224(3, &d).len(), 12);
    }

    #[test]
    fn backtest_y_consenso() {
        let r = lote224(5, &[6.0, 0.1, -0.05, 0.2, -0.02, 0.05, 0.03, 200.0, 42.0]);
        assert_eq!(r.len(), 11);
        assert!(r[2] > 1.0);
        let c = lote224(15, &[2.0, 1.0, 0.9, 1.0, -1.0, 0.9, 1.0]);
        assert_eq!(c[3], 1.0); // divididas: NO ENTRAR
    }

    #[test]
    fn compresion_ida_y_vuelta() {
        let original = [4.0, 100.5, 101.25, 99.75, 100.0];
        let c = lote224(19, &original);
        let v = lote224(23, &c);
        assert_eq!(v.len(), 4);
        assert!((v[0] - 100.5).abs() < 1e-6);
    }

    #[test]
    fn impacto_viejo_sigue_bajando_sin_suelo() {
        let a = lote224(24, &[9.0, 24.0 * 30.0, 0.0, 1.0])[0];
        let b = lote224(24, &[9.0, 24.0 * 90.0, 0.0, 1.0])[0];
        let c = lote224(24, &[9.0, 24.0 * 365.0, 0.0, 1.0])[0];
        assert!(a > b && b > c && c < 0.5);
    }

    #[test]
    fn texto_buscador_y_similitud() {
        let textos = vec!["nvidia".to_string(), "NVIDIA Corp".to_string(),
            "Apple".to_string()];
        let r = texto224(16, &textos);
        assert!(r[0] > r[1]);
        let s = texto224(12, &vec!["nvidia sube fuerte".to_string(),
            "nvidia sube".to_string(), "apple cae".to_string()]);
        assert!(s[0] > s[1]);
    }

    #[test]
    fn invalidos_devuelven_vacio() {
        assert!(lote224(1, &[]).is_empty());
        assert!(lote224(99, &[1.0]).is_empty());
        assert!(lote224(7, &[0.0, 1.0, 0.0, 0.0, 0.0, 1.0, 1.0]).is_empty());
    }
}
