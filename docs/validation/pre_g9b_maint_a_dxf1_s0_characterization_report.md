# PRE-G9B-MAINT-A-DXF1-S0 — informe de caracterización de la persistencia numérica, de la ruta de creación y de las constantes candidatas

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
PHASE_KIND                = CHARACTERIZATION; NO PRODUCT CHANGE
CHANGE_ROUTE              = ORDINARY; VERIFICATION_CLASS = BOUNDED_PHASE
PRODUCT_PHASE_EFFECT      = NONE
GUIDE_IMPACT              = NONE
BOOTSTRAP_IMPACT          = NO CHANGE (no workstation prerequisite or bootstrap assumption is touched)
```

| Campo | Valor |
|---|---|
| Fase | `PRE-G9B-MAINT-A-DXF1-S0` (incremento `MAINT-A-DXF1-S0` de la operación «PRE-G9B-MAINT INTEROP», autorización conjunta del autor de 2026-11-26) |
| Prompt | [`.github/prompts/tasks/pre-g9b-maint-a-dxf1-s0-numeric-persistence-characterization.prompt.md`](../../.github/prompts/tasks/pre-g9b-maint-a-dxf1-s0-numeric-persistence-characterization.prompt.md) |
| Contrato | [`dxf-spline-approximation/v1`](../../geocedg/specs/import/dxf-spline-approximation.md) R4 (§8, §12.2, §19.1), [`bspline-2d.md`](../../geocedg/specs/curves/bspline-2d.md) §8 y §10.5, [matriz A-N2](pre_g9b_maint_a_n2_validation_matrix.md) §4 y §5 |
| Base | `d601457036a7` = `main` `9547ed7979bb` + commit de gobierno que registra los cinco prompts INTEROP |
| Rama | `phase/pre-g9b-maint-a-dxf1-s0` (worktree `GeoCeDG-wt-maint-a-dxf1-s0`) |
| Estado máximo | `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW`; ninguna aprobación se registra aquí |

Este informe es evidencia, no autoridad. Las constantes medidas son **mediciones**: fijarlas está
reservado al autor (contrato §8, decisión AX-D6). Ningún resultado técnico implica aprobación.

## 1. Veredicto

1. **Existe una ruta de creación exacta y estable en bytes con objetos estándar.** La condición
   de parada §19.1 **no** se cumple. No hace falta cambiar el formato numérico del núcleo ni código
   de producto.
2. **Ruta elegida (R2, la representación de §12.2):** puntos libres fijados por valor y una lista
   de nudos definida por los decimales más cortos, con grado literal entero (§2). R3 (nudos como
   números libres) también es exacta y estable, y queda como alternativa.
3. **`-0.0`** sólo es estable si se normaliza a `+0.0` antes de crear (contrato §4.2, AX-D12): los
   escritores de puntos y números libres lo escriben como `0`. El texto literal de la lista de
   nudos lo conserva, pero la normalización es necesaria por los puntos.
4. **Camino de 15 cifras** (`Kernel.format(BigDecimal, xmlTemplate)` en una lista sin definición
   de números con valor decimal exacto): real, fijado como pérdida por una prueba; R2 no lo usa.
5. **Defecto conocido fijado, no corregido (KD-1):** la redefinición compatible por la ruta de
   sustitución pierde el bloque de procedencia (contrato §2 hecho 7, AX-D13). Es obligación de
   `MAINT-A-DXF1` (§7 de este informe).
6. **Constantes:** primera medición con una implementación provisional del método (sólo en
   fuentes de prueba). No hay contradicción con el contrato; hay **precisiones** y **mediciones
   que el autor debe ver antes de fijar valores** (§5 y §6), en particular: con `N_A = 128` y la
   propuesta `ε = 10^-6·diag`, la regla «la siguiente ronda excedería `N_A`» junto con la bisección
   de todos los tramos deja entre un 38 % y un 60 % de éxito en referencias racionales aleatorias;
   `VERIFICATION_NOT_PASSED` aparece en un caso de la matriz (AP-5 con `q = 6`).

## 2. Ruta de creación elegida y su serialización exacta

**API (lo que usará el servicio de `MAINT-A-DXF1`):**

```text
1. por cada punto de control i:   GeoPoint P = new GeoPoint(cons, x_i, y_i, 1.0); P.setLabel(...)
                                  (equivalente: setCoords(x_i, y_i, 1) sobre un punto libre)
2. lista de nudos:                AlgebraProcessor  "K={" + Double.toString(t_0) + "," + ... + "}"
3. construcción:                  AlgebraProcessor  "b=BSpline({P_1,...,P_n}, q, K)"
   (antes: cada -0.0 de los datos sustituido por +0.0)
```

**XML resultante (observado, `routeR2IsExactAndByteStableThroughEveryPersistenceRoute`):**

| Objeto | Serialización | Escritor | Exactitud |
|---|---|---|---|
| `P_i` | `<element type="point"><coords x=".." y=".." z="1"/>` | `XMLStringBuilder.attr(double)` → `Double.toString` (enteros representables en `int` como `Integer.toString`) | bit a bit salvo `-0.0` → `0` |
| `K` | `<expression label="K" exp="{0.30000000000000004, ..., 1.0000000000000001E15}"/>` | texto de la definición; `MySpecialDouble` conserva el texto tecleado | bit a bit, incluido `-0.0` |
| lista de puntos (promovida, `l1`) | `<expression label="l1" exp="{P_{1}, ..., P_{9}}" type="list"/>` | etiquetas | sin números |
| grado (promovido, `a`) | `<expression label="a" exp="3"/>` y `<value val="3"/>` | texto y `attr(double)` | exacto |
| `b` | `<command name="BSpline"><geocedgBSpline contract="bspline-2d/v1" knots="explicit"/><input a0="l1" a1="a" a2="K"/>` | `AlgoElement.getXML`; argumentos siempre etiquetas | sin números |

Los datos ADV de la prueba incluyen `0.1+0.2`, `2/3`, `100/3`, `nextUp(1)`, `nextDown(1)`,
`123456789.12345678`, `nextUp(1e15)`, `1e16+2`, `2^53`, `2^63`, `MIN_NORMAL`,
`nextDown(MIN_NORMAL)`, `4.9E-324`, `-MAX_VALUE`, `π`, `e`, `-(0.1+0.7)` y nudos con el par
`1/3`, `nextUp(1/3)` y el par igual `2/3, 2/3`.

**R3 (alternativa exacta):** los nudos como números libres `new GeoNumeric(cons, t_i)` con etiqueta,
referenciados por etiqueta; `<value val=".."/>` con `attr(double)`. Exacta y estable en bytes con
los mismos datos (`routeR3IsExactAndByteStable`); pierde `-0.0` como los puntos. No se observó
recorte por intervalo de deslizador con nudos de `1e15`.

**R4 (descartada, no admitida por §12.2):** listas sin etiqueta construidas en código. Valores
exactos pero **no estable en bytes** en guardar → reabrir → guardar. Causa aislada
(`routeR4ProgrammaticListsKeepValuesButNotBytes`): la lista sin definición se escribe la primera vez
con los valores unidos por `,`, y al reabrir adquiere una definición que se escribe con `, `; desde
el segundo guardado es estable. Es una diferencia de separadores, no numérica.

## 3. Resultados NUM-1 a NUM-10

Clases: `org.geocedg.common.kernel.bspline.PreG9BMaintADxf1S0NumericPersistenceTest` (compartida,
8 casos) y `org.geocedg.desktop.PreG9BMaintADxf1S0DesktopPersistenceTest` (Desktop, 3 casos). El
bloque de procedencia es un fixture XML con la gramática §10.1 completa de una aproximación
(30 atributos, una cadena con `&` y `<`), inyectado por XML porque en la base ninguna fábrica
adjunta un bloque (contrato §2 hecho 1). Todas las comparaciones son por patrón de bits
(`doubleToRawLongBits`) de grado, nudos y coordenadas, más el resumen de definición.

| Caso | Pruebas | Resultado |
|---|---|---|
| NUM-1 escritores escalares sobre ADV | `num1ScalarWritersRoundTripAdvExceptNegativeZero` | 54 valores (ADV y sus negativos): `Kernel.format(·, xmlTemplate)`, `MyDouble.toString(xmlTemplate)` y `attr(double)` vuelven bit a bit salvo `-0.0`, escrito `0` (pérdida conocida); el texto `Double.toString` reanalizado conserva los 54, incluido `-0.0`. Un impresor de 15 cifras perdería 38 de 54 |
| NUM-2 creación | `routeR2…`, `routeR3IsExactAndByteStable` | los datos capturados por el `BSpline` son los datos dados bit a bit; el resumen es el de esos datos |
| NUM-3 guardar → reabrir → guardar → reabrir | `routeR2…`, `routeR3…`, Desktop `nativeArchiveAndInsertFileKeepInputsDigestAndBlock` | valores idénticos bit a bit; XML del documento idéntico en bytes (compartido) y XML de construcción idéntico en bytes en el archivo nativo `.cedg` (Desktop); bloque idéntico en bytes |
| NUM-4 Deshacer/Rehacer | `routeR2…` (paso ajeno), `num4UndoRedoOfTheCreationHeadless`, Desktop `undoRedoOfTheCreationAndOfALaterStep` | Deshacer de la creación elimina puntos, lista y curva; Rehacer restaura el XML de construcción idéntico (también con el gestor asíncrono de Desktop); paso ajeno: valores y bloque idénticos |
| NUM-5 portapapeles e Insertar archivo | `routeR2…` (portapapeles compartido), Desktop `desktopClipboardCopyKeepsInputsDigestAndBlock` (Ctrl+C/Ctrl+V), `nativeArchiveAndInsertFile…` (transacción real de inserción) | copia con identidad durable nueva, mismos datos, mismo resumen y mismo bloque byte a byte; el portapapeles compartido copia también las entradas (`l1_{1}`, `a_{1}`, `K_{1}`); Insertar archivo copia el bloque |
| NUM-6 redefinición compatible | `routeR2…`, `num8NegativeZeroIsStableOnlyAfterNormalization` | ruta ordinaria: la misma definición por etiquetas se acepta y se actualiza en el sitio (misma instancia de algoritmo, identidad y bloque); una definición con otra lista de valores iguales (`K2`) se **rechaza** («Please check your input»), el rechazo restaura el documento desde XML (instancia de algoritmo nueva, misma identidad, mismas entradas, bloque releído); ruta de sustitución con las mismas etiquetas: **rechazada**; ruta de sustitución con grado literal (`BSpline(l1,3,K)`, valores iguales): **aplicada, identidad nueva, valores y resumen exactos, bloque PERDIDO (KD-1)**. Un cambio de 1 ulp de un nudo por redefinición ordinaria de `K` conserva algoritmo y bloque, cambia el resumen vivo (el bloque deja de coincidir: no aplicable) y volver a los valores exactos lo restaura |
| NUM-7 multiplicidades | `routeR2…` (y todas las comparaciones de bits) | `1/3` y `nextUp(1/3)` siguen distintos (multiplicidad 1 cada uno) y el par `2/3` conserva multiplicidad 2 en todas las rutas; el movimiento de 1 ulp separa el par y la vuelta lo restaura |
| NUM-8 `-0.0` | `num8NegativeZeroIsStableOnlyAfterNormalization`, `num8UnnormalizedNegativeZeroIsLostByFreeObjectsAndKeptByLiteralText` | normalizados antes de crear: estables en guardar, reabrir, Deshacer/Rehacer, copia y sustitución; sin normalizar: el punto libre y el número libre escriben `0` y el resumen cambia tras el primer guardado (fijado); el texto literal de `K` conserva `-0.0` |
| NUM-9 inventario | `num9RouteInventoryAndPinnedFifteenDigitPath` | entradas de R2: `l1` lista dependiente con definición, `a` número independiente con definición `3` (lleva el decimal exacto `3`, escrito como texto y `<value>`: exacto), `K` lista independiente con definición; ninguna lista sin definición. Camino de 15 cifras fijado: `{0.1+0.2, 1/3, nextUp(1), 123456789.12345678}` se escribe `{0.3,0.333333333333333,1,123456789.123457}` y los cuatro valores cambian al reabrir |
| NUM-10 `definitionDigest` registrado = resumen vivo | todas las anteriores | igual tras reabrir, Deshacer/Rehacer, copia compartida, Ctrl+V, Insertar archivo y los flujos con `-0.0` normalizado; tras la sustitución no hay bloque que comparar (KD-1) |

## 4. Defectos conocidos y hechos fijados

| Id | Hecho | Estado |
|---|---|---|
| KD-1 | La redefinición compatible por la ruta de sustitución crea un `AlgoBSpline` nuevo sin el contrato persistido y el bloque se pierde (contrato §2 hecho 7, §13.1, AX-D13) | **defecto conocido para `MAINT-A-DXF1`**, fijado por `routeR2…` (`assertFalse(hasApproximationProvenance)`) y por `num8…` |
| F-1 | `-0.0` escrito como `0` por `attr(double)` y `Kernel.formatRaw` | conocido; la normalización de §4.2 lo neutraliza |
| F-2 | Camino de 15 cifras en listas sin definición de números con decimal exacto | fijado; R2 no lo usa |
| F-3 | R4 no estable en bytes por separadores | fijado; R4 no admitida |
| F-4 | La ruta ordinaria sólo aplica la redefinición idéntica (actualización en el sitio); cualquier cambio de las entradas se rechaza hoy | nuevo hecho para NUM-6 de `MAINT-A-DXF1`: la conservación del bloque en una redefinición ordinaria que **cambie** algo no es observable en la base |
| F-5 | La sustitución con las mismas etiquetas se rechaza; con un literal promovido se aplica | condiciona la prueba de KD-1 en `MAINT-A-DXF1` |

## 5. Constantes `bspline-param-lsq-constants/v1`: primera medición

### 5.1 Implementación provisional

`org.geocedg.common.math.bspline.PreG9BMaintADxf1S0ScratchLsq` (fuentes de prueba, marcada
«CHARACTERIZATION SCRATCH», no es el método de producto) sigue §5.4 a §5.8 y §6.1 a §6.2: mínimos
cuadrados en el parámetro original, extremos fijos, nudos de la fuente con multiplicidad
`max(1, q − c)`, QR de Householder sin pivotaje (banda; las operaciones sobre ceros exactos se
omiten), guarda de rango, bisección de todos los tramos que fallan, tres conjuntos disjuntos,
conjunto retenido evaluado una vez con sección áurea de 40 iteraciones. Toda evaluación de `C` y
de `A` usa `BSplineEvaluation.point` de la biblioteca; sólo `+ − × ÷` y `Math.sqrt`. Mediciones:
`PreG9BMaintADxf1S0LsqConstantsCharacterizationTest` (11 casos; líneas `DXF1-S0 AP` en la salida
JUnit).

**Interpretaciones** donde §5.8 y §6.2 no fijan el detalle (precisiones P-1 a P-3, §6):
ronda = ajuste, el ajuste inicial es la ronda 1; «no ha disminuido estrictamente» se mide contra el
mejor indicador previo; máximo local = punto del retículo de verificación cuyo vecino izquierdo
evaluado es estrictamente menor y el derecho no mayor (extremos con un vecino y horquilla hasta el
extremo del tramo).

### 5.2 Mediciones por fixture (ε = propuesta del diálogo salvo indicación)

| Fixture | Resultado |
|---|---|
| AP-2 cuarto de círculo racional, `q = 1..7` (ε = 1,414e-6) | `q = 1`: `TOLERANCE_NOT_REACHED_POINT_LIMIT` (65 puntos; un polígono necesitaría unos 465 segmentos); `q = 2..7`: `SUCCESS` con 66, 19, 12, 13, 14 y 11 puntos, 3 a 11 rondas. `q = 3`: residuo 4,10e-7, estimación 5,49e-7; referencia de alta precisión (evaluación racional exacta en 512 puntos por tramo) 5,488e-7: estimación/referencia = 1,000, residuo/referencia = 0,747 |
| AP-2 con `q = 3` y ε relativa `10^-3, 10^-6, 10^-9, 10^-11` | éxito con 7 y 19 puntos; `10^-9` y `10^-11`: `POINT_LIMIT` con 67 puntos y mejor indicador 2,06e-9 |
| AP-2b semicírculo con nudo doble | vector inicial con multiplicidad `q` en el nudo doble (`C^0`), comprobado; `q = 1`: `POINT_LIMIT`; `q = 2..7`: `SUCCESS` (67, 37, 23, 25, 21, 21 puntos) |
| AP-5 círculo cerrado exacto | `q = 1, 2`: `POINT_LIMIT`; `q = 3, 4, 5, 7`: `SUCCESS` con `Q_0` y `Q_m` idénticos bit a bit (cierre `C^0` exacto); **`q = 6`: `VERIFICATION_NOT_PASSED`** (indicador 2,43e-6 ≤ ε = 2,83e-6, estimación retenida 3,25e-6 > ε) |
| AP-2c desplazamiento `0, 10^6, 10^9` | suelo 1,29e-12, 1,29e-6, 1,29e-3; el suelo decide la propuesta en `10^6` y `10^9` (aviso); éxito en todos los `q` probados |
| AP-2c cociente de pesos `10^2, 10^4, 10^6` (cúbica racional) | `10^2`: `POINT_LIMIT` (mejor 6,6e-2 con 103 puntos); `10^4`, `10^6`: `STAGNATION` en la ronda 4 (mejor ≈ 1,7) |
| AP-2d casi degenerados | puntos consecutivos coincidentes: `SUCCESS`; todos coincidentes: `SUCCESS` en la ronda 1 (error 7e-16); tramo de 1 ulp: `SAMPLE_DESIGN_DEGENERATE`, sin excepción |
| AP-11 condicionamiento | `κ̂` con nudos uniformes y desplazamiento `0, 10^3, 10^6, 10^9, 10^12`: 1,535 en los cuatro primeros, 1,539 en `10^12` (con 176 puntos del retículo de refinamiento descartados por coincidir en binary64 con muestras); graduados razón 2 y 16: 1,805 y 2,612 (peor 3,887); diseño inyectado que viola Schoenberg–Whitney (sin muestras en `q + 1` tramos consecutivos): `RANK_DEFICIENT` con cociente diagonal 0; tramos de 2, 8, 32 y 64 ulp: `SAMPLE_DESIGN_DEGENERATE` (32 y 64 tras 3 y 4 rondas) |
| AP-1b polinómicas grandes (`p = 3`) | 129 puntos, nudos simples: vector inicial `126 + q` (127, 128, 129, 255, …): `q ≥ 3` `INITIAL_KNOTS_EXCEED_POINT_LIMIT`; `q = 1, 2` arrancan pero terminan en `POINT_LIMIT` (no queda margen para refinar). Con nudos dobles: `q = 1, 2` 65 y 66 puntos iniciales, también `POINT_LIMIT`. 1 024 puntos: ningún `q` cabe (512 a 5 108 puntos iniciales); «Aproximar…» no se ofrecería |
| AP-3 causas tipadas | `ε < ε_floor`: `TOLERANCE_BELOW_NUMERICAL_FLOOR`; `N_A = 8`: `POINT_LIMIT`; `R_MAX = 2` (variante): `ROUND_LIMIT`; `W_EVAL_MAX = 500` (variante): `WORK_LIMIT_EXHAUSTED`; picos racionales de peso `10^3..10^8`: `POINT_LIMIT` (`q = 1`) o `STAGNATION` (`q = 3, 7`); cerca del suelo con `q = 7`: éxito incluso con `ε = ε_floor` (error 1,5e-14) |
| AP-7 determinismo | dos ejecuciones y una en otro hilo: huella idéntica (datos, medidas y número de evaluaciones) |
| AP-14 conjuntos disjuntos | en todos los éxitos de AP-2, AP-2b y AP-5: 0 puntos descartados del retículo de refinamiento y de verificación, verificación evaluada una vez |

**Barrido aleatorio** (`randomRationalSweepSuccessRatesAndCosts`, semilla fija, 60 referencias
racionales por clase, `p = 2..5`, 3 a 15 puntos, nudos interiores aleatorios, `q = 3`, ε propuesta):

| Cociente de pesos | Éxito | `POINT_LIMIT` | `VERIFICATION_NOT_PASSED` | Rondas máx. | Puntos máx. | Evaluaciones máx. | ms máx. | `κ̂` peor | cociente diagonal mínimo |
|---|---|---|---|---|---|---|---|---|---|
| 2 | 36 | 23 | 1 | 8 | 128 | 61 816 | 8 | 5,03 | 0,199 |
| 10 | 25 | 35 | 0 | 9 | 128 | 60 736 | 7 | 5,44 | 0,184 |
| 100 | 30 | 30 | 0 | 11 | 128 | 67 408 | 9 | 4,70 | 0,213 |

**Sensibilidad** (`sweepSensitivityToToleranceAndStagnation`, cociente 10): ε relativa `10^-4`:
59 éxitos y 1 `VERIFICATION_NOT_PASSED`; `10^-5`: 48 / 11 `POINT_LIMIT` / 1; `10^-6`: 23 / 36 / 1. Con
`STAG = 3` o `STAG = 100` los resultados del barrido son idénticos. En los picos, `STAG = 3` detiene
en la ronda 4 con 11 puntos lo que con `STAG ≥ 8` termina en `POINT_LIMIT` con 109 puntos (ambos
fallan).

**Ruido de evaluación frente al suelo** (`floorRuleAgainstMeasuredEvaluationNoise`, `p = 1..7`,
error de `BSplineEvaluation.point` frente a la evaluación racional exacta, en unidades de
`2^-53·S·max(1, w_max/w_min)`): cociente 1: 2,4 a 3,7 unidades en desplazamientos `0`, `10^6`,
`10^9` (margen del factor `2^13 = 8192`: 2,2e3 a 3,4e3, unos tres órdenes y medio); cocientes `10^3`
y `10^6`: 5e-3 a 9e-3 y 6e-6 a 9e-6 unidades: el ruido **no** crece con el cociente de pesos en estos
fixtures, de modo que el factor `max(1, w_max/w_min)` hace el suelo conservador en aproximadamente
ese cociente.

**Coste:** todos los casos medidos tardan menos de 10 ms. Con la contabilidad de la implementación
provisional (`C` evaluada otra vez en el residuo), una ronda cuesta `S·(14q + 14)` evaluaciones; con
`N_A = 128`, `q = 7` y `R_MAX = 16` el máximo teórico, verificación incluida, queda por debajo de
`10^6`: `W_EVAL_MAX = 10^7` no puede alcanzarse con las demás constantes candidatas.

### 5.3 Tabla de constantes candidatas con evidencia (mediciones, no propuesta de fijación)

| Constante | Candidato §8 | Evidencia de esta fase | Observación para el autor |
|---|---|---|---|
| `q` | `1..7`, 3 por defecto | `q = 3` tiene éxito en AP-2, AP-2b y AP-5; `q = 1` nunca alcanza `10^-6·diag` en arcos con `N_A = 128` | — |
| `N_A` | `q + 1..128`, 128 | los fallos de los barridos son `POINT_LIMIT` en 38–58 %; con 128 puntos y bisección de todos los tramos, la parada «la siguiente ronda excedería `N_A`» ocurre a menudo con 65–75 puntos (AP-2 `10^-9`: 67; AP-11: 75) | la regla aprovecha en el peor caso la mitad de `N_A` (P-4) |
| `ε` propuesta | `max(10^-6·diag, 2·ε_floor)` | éxito 38–60 % en los barridos con `10^-6`, 80 % con `10^-5`, 98 % con `10^-4`; AP-2c: el suelo decide con coordenadas de `10^6` y `10^9` | la propuesta es exigente para `N_A = 128` |
| `ε_floor` | `2^-40·S·max(1, w_max/w_min)` | ruido medido 2,4–3,7 `u·S` con pesos unitarios (margen 2,2e3–3,4e3); con cocientes `10^3`–`10^6` el ruido no escala con el cociente | el factor de pesos es conservador en estos fixtures (P-5) |
| `K_FIT`, `K_REF`, `K_VER` | `2q+2`, `4q+4`, `8q+8` | disjuntos en todos los éxitos (0 descartes); con desplazamiento `10^12` el retículo de refinamiento coincide con muestras (176 descartes); el máximo sobre el retículo de refinamiento subestima la estimación retenida hasta 1,44 veces con `q = 7` (AP-2b) y 1,34 con `q = 6` (AP-5, que termina en `VERIFICATION_NOT_PASSED`) | P-6 |
| `ρ_rank` | `2^-40` | cociente diagonal mínimo observado en datos válidos 0,170 (≈ 2^-2,6); diseño inyectado: 0 exacto | separación de unos 11 órdenes de magnitud; la constante no decide ningún caso medido |
| `R_MAX` | 16 | rondas máximas observadas: 11; ningún caso de la matriz alcanza 16 | sólo la variante `R_MAX = 2` provoca `ROUND_LIMIT` |
| `STAG` | 3 | en los barridos, 3 y 100 dan el mismo resultado; en picos agudos 3 detiene antes un caso que falla de todos modos | P-2 |
| `W_EVAL_MAX` | `10^7` | máximo observado 67 408; máximo teórico < `10^6` con `R_MAX = 16`, `N_A = 128` | inalcanzable con las demás constantes (P-7) |
| `B_DEPTH_MAX`, `B_WORK_MAX` | 8; por fijar en `MAINT-A-DXF1b` | no medido (fuera del alcance de S0) | — |
| iteraciones de sección áurea | 40 (§6.2, en la regla) | estimación/referencia de alta precisión = 1,000 en AP-2 | — |

## 6. Contradicciones y precisiones respecto al contrato

**No se encontró ninguna contradicción con el contrato aprobado.** Ninguna condición de parada se
cumple. Precisiones para el autor y para `MAINT-A-DXF1`:

- **P-1 (§5.8, ronda).** El contrato no dice si el ajuste inicial cuenta como ronda ni si `rounds`
  del bloque cuenta ajustes o refinamientos. La medición usa «ronda = ajuste».
- **P-2 (§5.8, estancamiento).** «No ha disminuido estrictamente durante `STAG` rondas» admite dos
  lecturas (contra la ronda anterior o contra el mejor). La medición usa «contra el mejor».
- **P-3 (§6.2, máximo local).** El tratamiento de mesetas y de los extremos del retículo no está
  fijado; afecta a qué horquillas se refinan.
- **P-4 (§5.7 y §5.8).** Con bisección de todos los tramos que fallan, «la siguiente ronda
  excedería `N_A`» detiene a menudo con alrededor de la mitad de `N_A`.
- **P-5 (§8, suelo).** El factor `max(1, w_max/w_min)` no se corresponde con el ruido medido en
  estos fixtures, que no crece con el cociente; el suelo resulta conservador en ese factor.
- **P-6 (§5.7 y §6.2).** El máximo sobre las muestras y el retículo `4q + 4` puede quedar por
  debajo del máximo retenido con `q` alto; AP-5 con `q = 6` termina en `VERIFICATION_NOT_PASSED`.
  La propiedad de AP-5 (cierre `C^0` exacto) se cumple en todos los éxitos; la matriz no fija `q`.
- **P-7 (§8).** `W_EVAL_MAX = 10^7` no es alcanzable con `R_MAX = 16` y `N_A = 128`.
- **P-8 (NUM-6, §2 hecho 7).** En la base la ruta ordinaria sólo aplica la redefinición idéntica;
  cualquier redefinición compatible que cambie algo se rechaza. «Bloque conservado en ambas
  rutas» se puede probar hoy sólo con la redefinición idéntica por la ruta ordinaria y con la
  sustitución.

## 7. Lo que `MAINT-A-DXF1` debe saber (puntos de enganche, sin código cambiado aquí)

| Tema | Lugar en la base |
|---|---|
| Lector del bloque | `BSplineContractXml.CommandReader.startNested` (`source/shared/common/src/main/java/org/geocedg/common/kernel/bspline/BSplineContractXml.java:203`), `getContract` (`:282`); se restaura en `MyXMLHandler.restoreBSplineContract` (`source/shared/common/src/main/java/org/geogebra/common/io/MyXMLHandler.java:3890-3897`) llamando a `AlgoBSpline.restorePersistedContract` (`source/shared/common/src/main/java/org/geocedg/common/kernel/algos/AlgoBSpline.java:163`) |
| Escritor del bloque | `BSplineContractXml.write` (`BSplineContractXml.java:117`), invocado desde `AlgoBSpline.getCmdExtensionXML` (`AlgoBSpline.java:158-159`); `getPersistedContract` conserva el bloque leído en la misma instancia (`AlgoBSpline.java:168`) |
| Fábrica que falta (hecho 1) | constructor privado `PersistedContract` (`BSplineContractXml.java:59`); sólo existen `of(rule)` (`:68`), `withKnotRule` y el lector |
| KD-1, ruta de sustitución | `AlgebraProcessor` llama a `cons.replace(replaceable, newGeo, info)` (`source/shared/common/src/main/java/org/geogebra/common/kernel/commands/AlgebraProcessor.java:2420`); `Construction.replace` (`source/shared/common/src/main/java/org/geogebra/common/kernel/Construction.java:1906`) → `replacePrepared` (`:2055`), que en el paso «replace oldGeo by newGeo in XML» (`:2214-2264`, `doReplaceInXML` en `:2239`) escribe el XML del algoritmo nuevo, creado por `LocusV2PublicOperations.createBSpline` (`source/shared/common/src/main/java/org/geocedg/common/kernel/locus/LocusV2PublicOperations.java:160-162`) con `persisted == null`. El punto natural de un cambio aditivo es trasladar `getPersistedContract()` del `AlgoBSpline` antiguo al nuevo antes de `doReplaceInXML` cuando ambos son `BSpline` con el mismo contrato V2 (`AlgoBSpline.getV2RedefineContractId`, decisión del proveedor en `ConstructionGeoRedefineProvider.inspect`, `source/shared/common/src/main/java/org/geocedg/common/kernel/spatial/identity/ConstructionGeoRedefineProvider.java:148-196`) |
| Prueba de KD-1 | la sustitución con las mismas etiquetas se rechaza; usar una definición con un literal promovido, por ejemplo `BSpline(l1, q, K)` (F-5) |
| Resumen | `BSplineDefinition2D.getDefinitionDigestHex` sobre `BSplineCanonicalEncoding` (patrones de bits); `-0.0` y `+0.0` difieren |
| Autocomprobación §12.3 | la misma comparación por bits y del bloque que hacen estas pruebas; la ruta R2 la supera en todas las rutas medidas |

## 8. Verificación

Bucle interno (Gradle directo, no evidencia de aceptación): las tres clases nuevas y
`MaintA2BSplinePersistenceTest`/`MaintA2BSplineContractCodecTest` pasan; `checkstyleTest` sin
avisos nuevos en las clases nuevas.

Registro `PHASE PRE-G9B-MAINT-A-DXF1-S0` según los precedentes `919fd5664` y `177da00f6`: nodos
`junit.{shared,desktop}.pre-g9b-maint-a-dxf1-s0.{producer,semantic}`, selección de fase con
`repository.boundary-safety`, `compile.shared.semantic`, `compile.desktop.semantic`,
`workspace-profile.product` y las dos proyecciones; selecciones del inventario
`pre-g9b-maint-a-dxf1-s0.shared` (las dos clases nuevas compartidas y las dos de persistencia de
A2) y `pre-g9b-maint-a-dxf1-s0.desktop` (la clase nueva y `MaintA2BSplineNativeArchiveTest`);
literales de `verification-final-coverage.Tests.ps1` 106 → 108 selecciones y 93 → 94 fases. El
inventario se rellena desde evidencia ejecutada en el commit siguiente (§9).

Las identidades de `INFRA_UNIT` de desarrollo, `STATIC` y `PHASE` sobre el candidato congelado se
registran en el commit documental descendiente, con su propio `STATIC`.

## 9. Evidencia de inventario

Productor oficial `tools/agent/checks/gradle-test-evidence-producer.ps1` y actualizador
`tools/agent/update-verification-junit-inventory.ps1`, ejecutados en serie sobre el commit
`5db64ad27e97` (árbol `a4d0bf1055fb`, worktree limpio); evidencia en el directorio de trabajo de
la sesión (no versionada).

| Selección | Resultado | Identidades |
|---|---|---|
| `discovery.shared` (`--test-dry-run`) | completada, salida 0 | 7 211 → 7 230 |
| `discovery.desktop` (`--test-dry-run`) | completada, salida 0 | 2 647 → 2 650 |
| `pre-g9b-maint-a-dxf1-s0.shared` (4 clases) | completada, salida 0, 0 fallos | 35 |
| `pre-g9b-maint-a-dxf1-s0.desktop` (2 clases) | completada, salida 0, 0 fallos | 6 |
| `final.shared` (ejecutada) | completada, salida 0 | 8 188 → 8 207 |
| `final.desktop` (ejecutada) | completada, salida interna 1: un fallo | no actualizada |

**`final.desktop`.** El único fallo es
`PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority`, el fallo histórico
registrado en la base desde `9ccefdcf` (también en el precedente `177da00f6`), ajeno a este
incremento. El actualizador rechaza evidencia ejecutada con fallos, de modo que `final.desktop`
conserva su huella anterior; las tres pruebas Desktop nuevas pasaron dentro de esa ejecución
completa. `discovery.*` y `final.shared` añaden el commit `5db64ad27` a `input_identities`; las dos
selecciones nuevas lo llevan como única identidad. Pin `junit_inventory` del registro recalculado
con `Get-VerificationCanonicalTextSha256`.

## 10. Archivos

| Archivo | Cambio |
|---|---|
| `source/shared/common-jre/src/test/java/org/geocedg/common/kernel/bspline/PreG9BMaintADxf1S0NumericPersistenceTest.java` | nuevo (prueba) |
| `source/shared/common-jre/src/test/java/org/geocedg/common/math/bspline/PreG9BMaintADxf1S0ScratchLsq.java` | nuevo (implementación provisional de caracterización, sólo pruebas) |
| `source/shared/common-jre/src/test/java/org/geocedg/common/math/bspline/PreG9BMaintADxf1S0LsqConstantsCharacterizationTest.java` | nuevo (prueba) |
| `source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf1S0DesktopPersistenceTest.java` | nuevo (prueba) |
| `docs/upstream/modified-files.yml` | cuatro entradas `added` |
| `geocedg/specs/operations/verification-registry.json` | fase y cuatro nodos; pin del inventario |
| `geocedg/specs/operations/verification-junit-inventory.json` | dos selecciones; huellas desde evidencia ejecutada |
| `tools/agent/tests/verification-final-coverage.Tests.ps1` | dos literales |
| `docs/validation/pre_g9b_maint_a_dxf1_s0_characterization_report.md` | este informe |

Ningún archivo de producto, especificación aprobada, `AGENTS.md`, `CLAUDE.md` ni prompt canónico
cambia. La implementación provisional del método vive sólo en fuentes de prueba y lleva su marca.

## 11. Identidades de verificación del candidato congelado

Añadidas por el commit documental descendiente (sólo este informe cambia); el candidato técnico es
`72b4a5194d9734e6f1e58df69321e9fe42cda372` (árbol `905f2470ea58b36de2559571916ef22b4606f8f8`),
sobre la base `d601457036a7`. Consolas en el directorio de trabajo de la sesión.

| Ejecución | Orden | Salida | Resultado |
|---|---|---|---|
| `git diff --check d601457036a7 HEAD` | sobre `72b4a5194` | 0 | limpio |
| `INFRA_UNIT` de desarrollo (árbol preparado antes de congelar, `-LogDirectory` en el directorio de trabajo de la sesión) | `& tools/agent/verify.ps1 -Profile INFRA_UNIT` | 3 | `REJECTED_VERIFICATION_CORE` / `COMPLETE`, 0 diagnósticos; único fallo `infra.static-semantic`: «hash differs geocedg/resources/assets-manifest.yml», deuda preexistente (ni `assets-manifest.yml` ni `verification-static-contracts.json` difieren de la base); `infra.final-coverage` y las demás hojas pasan |
| `STATIC` | `& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\pre-g9b-maint-a-dxf1-s0-static-72b4a519` | 0 | `verification-9fe874d969594ab1891820ac18808a10`, `ACCEPTED` / `COMPLETE`, plan `25dfacc8b0c5…`; diagnósticos: 1 hallazgo de gobierno y 1 histórico no disponible (permanentes), 4 limpios |
| `PHASE PRE-G9B-MAINT-A-DXF1-S0` | `& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF1-S0 -LogDirectory artifacts\agent\pre-g9b-maint-a-dxf1-s0-phase-72b4a519` | 0 | `verification-5210793948b34603a535a46423ac7d04`, `ACCEPTED` / `COMPLETE`, plan `57c0d3230aab…`, 0 diagnósticos; seis contratos: `repository.boundary-safety`, `compile.shared.semantic`, `compile.desktop.semantic`, `workspace-profile.product`, `junit.shared.pre-g9b-maint-a-dxf1-s0.semantic`, `junit.desktop.pre-g9b-maint-a-dxf1-s0.semantic` |

`FINAL` e `INTEGRATION` no se ejecutan (no autorizados para esta fase). Ninguna de estas
ejecuciones implica aprobación del autor.
