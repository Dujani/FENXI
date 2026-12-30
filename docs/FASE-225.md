# FĒNXĪ fase 225 — ANACRONÍA sin repetidos ni contradicciones

Autorización de Dujani, 2026-12-30 16:00 CST: «Sí, fase 225 tal
cual: quita repetidos y contradicciones de ANACRONÍA, deja una
sola decisión concordante con simulador, compila, firma en
Termux y publica v1.12.9 Alfa Latest automáticamente, sin
instalar nada en mi RedMagic».

Base: fase 224 publicada, cabeza
`1a397ed8cdcb34188cae1233efa8fcf21151806c`, v1.12.8 Alfa.
Rama `fase225-anacronia-sin-repetidos`, versión
1.12.9-fase225, versionCode 226.

## El caso de las capturas SOL 4H

DECISIÓN decía COMPRAR A LARGO; CON TODO ANACRONÍA decía
VENDER/CORTO con consenso -7, 2 grupos a favor y 6 en contra;
CONFIRMACIÓN decía que el precio ya está en la entrada;
DIRECCIÓN LONG con confianza 85 % y R/B 2.0; entrada $59,
stop $56.81 y objetivo $63.37; TRADING decía NO ENTRAR;
abajo otra CONFIRMACIÓN DE ENTRADA COMPRAR/LARGO $59 y otra
DIRECCIÓN COMPRAR/LARGO; y dos filas de tocó/no tocó de 90
sesiones. Todo eso se contradecía en la misma pantalla.

## Qué se quita

1. La segunda CONFIRMACIÓN: queda una sola CONFIRMACIÓN DE
   ENTRADA con el precio en la entrada o lo que falta subir o
   bajar hasta ella, y NO ENTRAR cuando no se entra.
2. La segunda DIRECCIÓN: queda una sola DIRECCIÓN con la
   confianza informativa y el R/B de la señal del simulador,
   declarados como del simulador.
3. La fila duplicada de no tocó: queda una sola fila «TOCÓ EL
   PRECIO PARA ENTRAR» con tocó X de Y sesiones y cuántas no
   tocaron en la misma fila.
4. La compra o venta presentada como activa cuando el
   consenso está dividido, cuando simulador y consenso no
   coinciden o cuando TRADING es NO ENTRAR por esperar
   confirmación.

## La única decisión concordante

- ANACRONÍA en Noticias, Mercado, Secciones y Detalle es el
  mismo panel y usa las mismas fuentes de la fase 224: mismo
  activo, temporalidad persistente única, mismos datos,
  entrada, stop, objetivo, dirección de la señal, confianza,
  consenso, grupos, papel, R/B, a favor, en contra e
  invalidación del simulador de Auto Trading, sin modificar
  el simulador en diseño, información ni cálculo.
- La compra o la venta solo se presenta como activa cuando
  el consenso con todo, la señal del simulador y el precio
  en la entrada coinciden en la misma dirección. Entonces
  DECISIÓN, CON TODO, CONFIRMACIÓN DE ENTRADA, DIRECCIÓN y
  TRADING ENTRAR dicen lo mismo.
- Si el consenso está dividido o TRADING es NO ENTRAR, esa
  es la decisión principal en DECISIÓN, CON TODO,
  CONFIRMACIÓN DE ENTRADA, DIRECCIÓN y TRADING. La dirección
  predominante se declara como «PREDOMINANTE COMPRAR/LARGO»
  o «PREDOMINANTE VENDER/CORTO» sin presentarla como
  operación activa y sin contradecir el NO ENTRAR.
- Un voto por grupo sin doble voto: consenso y grupos son
  los de la decisión con todo existente, sin contar nada
  dos veces en la unificación.

## Qué se conserva

Posición en papel, confianza y R/B, entrada, stop y
objetivo, a favor, en contra, invalidación, ganas y pierdes
con el apalancamiento elegido, ganadora, neutro y perdedora
aclarando que son historial de sesiones activadas y no la
probabilidad de esta operación, operación recomendada,
cerrar operación, consenso y grupos a favor y en contra.
Mismo diseño de botones y placas, letras ajustadas sin
encimar ni cortar, sin quitar información útil y sin
inventar apartados.

## Pruebas

- `Fase225Test`: caso SOL dividido NO ENTRAR sin compra
  activa en decisión, confirmación ni dirección; caso
  concordante largo y corto; esperar confirmación; simulador
  y consenso discordantes; una sola fila tocó; historial
  aclarado; panel sin filas duplicadas y con los
  complementos conservados; concordancia de fuentes con el
  simulador; versión.
- Pruebas heredadas de versión actualizadas a 226 y
  1.12.9-fase225 sin borrar comprobaciones; las que fijaban
  las filas duplicadas ahora fijan la fila única.
- CI build y backend verdes obligatorios; visual y
  desplazamiento se reportan con su estado real.
- Fidelidad visual clase E, sin afirmar perfecto ni 1:1; la
  comprobación en el RedMagic de Dujani manda. Nada
  instalado por Muse. Oracle intacto. `main` intacto.
