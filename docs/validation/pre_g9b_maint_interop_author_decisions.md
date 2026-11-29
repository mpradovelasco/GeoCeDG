# PRE-G9B-MAINT INTEROP — author decisions

Record of author decisions taken during the operation «PRE-G9B-MAINT INTEROP» (authorized by the
author on 2026-11-26). Each entry keeps the decision verbatim, its context, its conditions and the
evidence it rests on. This file records decisions; it does not change any approved specification.

## AD-1 — C-4 of `MAINT-A-DXF0-RC`: keep the budget, relax the memory criterion to one half

| Field | Value |
|---|---|
| Date | 2026-11-26 |
| Decided by | the author, typed directly; relayed verbatim by the coordinating session |
| Context | closeout gate C-4 of `PRE-G9B-MAINT-A-DXF0-RC` ([candidate report](pre_g9b_maint_a_dxf0_rc_candidate_report.md) §6): the full Open → Save → Reopen cycle at the provisional budget did not stay within one quarter of a 1 GiB heap for the dense corpora (minimum full-cycle heap up to (448, 512] MiB for the worst admissible case); the budget, the criterion and the tessellation were left unchanged and escalated |
| Contract | [`cedg-reference-store/v1`](../../geocedg/specs/import/reference-store.md) §5.3 (`maxValues` row, kind 5) and §14 (C-4); the specification text is not edited by this decision |
| Option chosen | «Keep budget, relax to ½» |

### Decision (verbatim)

> APRUEBO la opción Keep budget, relax to ½. Mantener el presupuesto inicial configurable de 10 000 referencias y 1 500 000 valores, sin reducirlo. Sustituir el criterio experimental de consumo máximo del 25 % por el 50 % de un heap de referencia de 1 GiB, para los corpus y condiciones efectivamente ensayados. Condiciones: Registrar los máximos reales de memoria, no únicamente valores redondeados o memoria retenida tras GC. Confirmar que el escenario adversarial cumple el nuevo umbral. Conservar la evidencia del ciclo completo Open → Save → Reopen, incluyendo la coexistencia temporal de ambos documentos. No presentar el 50 % como garantía universal para cualquier geometría, plataforma o tamaño de heap. Mantener los límites configurables y las protecciones de seguridad existentes. No truncar datos ni reducir la fidelidad de las referencias. Registrar como deuda técnica independiente la acotación del consumo de memoria de la teselación. No modificar ahora el renderizado ni los contratos geométricos. Mantener las restantes puertas de RC, especialmente C-5 y las verificaciones de persistencia y recuperación. Esta decisión autoriza revisar el criterio C-4 conforme a la evidencia indicada, sin modificar el código productivo por esta causa. Si C-4 y las demás verificaciones cumplen sus condiciones, el agente puede continuar hasta el candidato integrado, sin nueva consulta por este asunto. La aceptación técnica no sustituye la aprobación autoral del incremento completo.

### Conditions and how each is met

| # | Condition | Status |
|---|---|---|
| 1 | Keep the configurable budget 10 000 references / 1 500 000 values, not reduced | kept; no product code changed |
| 2 | Replace 25 % by 50 % of a 1 GiB reference heap, for the corpora and conditions actually tested | applied to C-4 below, with the metric of §5.3 (see «Metric») |
| 3 | Record the real memory maxima, not only rounded values or memory retained after GC | table below: exact peaks before GC from the JVM heap log (KiB), maxima after GC and after full compaction, retained after the cycle |
| 4 | Confirm that the adversarial scenario meets the new threshold | confirmed: the worst admissible case completes the full cycle in a 512 MiB heap in 5 of 5 runs |
| 5 | Keep the evidence of the full cycle including the temporary coexistence of both documents | the peak of every dense corpus is in Reopen with the previous document's store installed and the new document being read; evidence sets below |
| 6 | Do not present 50 % as a universal guarantee | stated below |
| 7 | Keep the configurable limits and the existing safety protections | unchanged (reader-safety cases of the candidate report §6 still hold) |
| 8 | No truncation, no loss of reference fidelity | unchanged; every run reproduces the stored entry byte for byte |
| 9 | Record tessellation memory bounding as a separate debt | `DEBT-INTEROP-TESS-MEM` below |
| 10 | Do not change rendering or geometric contracts now | not changed |
| 11 | Keep the other RC gates, especially C-5 and persistence and recovery checks | kept; C-4 alone is revised |

### Metric (coordinator decision, flagged for author review)

Contract §5.3 states the memory consumption that sizes `maxValues` as the «measured minimum heap for
a full Open → Save → Reopen cycle (previous document held, preflights without tessellation, live
load with tessellation)», the R3 methodology. The author's decision replaces the **fraction**
(25 % → 50 % of a 1 GiB reference heap), not the metric. The coordinating session therefore ruled
(2026-11-26) that the revised C-4 criterion reads: **the full cycle completes in a 512 MiB heap,
with the real maxima recorded** (reading (a)).

The other possible reading (b), «the largest heap occupancy before a GC observed in a 1 GiB run is
at most 512 MiB», **would fail** for TYP10000 (548.9 MiB), REP (621.2 MiB) and WORST (748.7 MiB).
That peak reflects the G1 collection policy, which lets the heap fill before collecting when more
heap is available (WORST completes in 480 MiB yet reaches 748.7 MiB at 1 GiB); it is not the memory
the cycle needs. The choice of (a) as the contract's own metric is the coordinator's and is
**flagged for author review**.

### Evidence

Measured on the product of the implementation commit `571cd19c5` (the product sources at
`6db93cbb4` are byte-identical), Temurin 25.0.4, G1, Windows 11 workstation, one scenario per JVM,
isolated settings, with a scratch harness outside every tracked path. Each run is one full cycle
(at 1 GiB one cold and two warm cycles): blank previous document with 150 points, **Open** of the
corpus, **Save**, **Reopen** of the saved file with the live document held. All corpora are the
preserved C-4 corpora (SHA-256 checked before use).

| Evidence set | Content | `SHA256SUMS.txt` SHA-256 |
|---|---|---|
| `artifacts/agent/pre-g9b-maint-a-dxf0-rc-c4-571cd19c/` (C-4, 168 files) | corpora, 64 MiB minimum-heap sweep, 1 GiB cycles, reader-safety cases | `4f88448221f63601fbe4b94a47712b0981247ed4764bec2bb4bf6e67aedc21c3` |
| `artifacts/agent/pre-g9b-maint-a-dxf0-rc-c4b-6db93cbb/` (C-4b, 89 files) | exact-byte step maxima with peak phase, `-Xlog:gc*,gc+heap=debug` heap logs, runs at 512 MiB, at the minimum heap, at 1 GiB, five repetitions of the worst case at 512 MiB and a finer sweep of the worst case | `747b9d1b3e3dd687f7818f6580f8fad3e3fce60e91411865c8ed76ef1fe98391` |

Both sets are ignored by Git; the C-4b tables are `maxima-gclog.psv` (JVM heap log, KiB) and
`maxima-steps.psv` (per step, bytes).

**Real maxima** (MiB = KiB / 1024 of the heap «used» reported by the JVM before or after each
collection, whole run; «before GC» is the largest occupancy reached):

| Corpus | refs / % `maxEntryBytes` | 512 MiB: full cycle, peak before GC | minimum heap: heap, peak before GC | 1 GiB: peak before GC | 1 GiB: max after GC | retained after cold Reopen (forced GC) |
|---|---|---|---|---|---|---|
| TYP100 | 100 / 0.8 | pass, 186.385 ¹ | — | 214.467 ¹ | 37.279 | 23.904 |
| TYP1000 | 1 000 / 7.6 | pass, 184.796 ¹ | — | 318.264 | 60.895 | 36.623 |
| TYP10000 | 10 000 / 76.3 | pass, 484.002 | 320 MiB, 319.697 | **548.851** | 337.599 | 164.851 |
| REP (dense) | 2 705 / 76.5 | pass, 486.896 | 448 MiB, 424.313 | **621.227** | 412.931 | 197.596 |
| NEARMAX (dense) | 243 / 71.6 | pass, 471.133 | 320 MiB, 318.664 | 485.521 | 315.952 | 148.975 |
| **WORST** (dense, adversarial) | 10 000 / **100.0** | **pass 5/5**, 506.528–511.409 | **480 MiB**, 479.052 | **748.652** | 497.637 | 234.949 |
| MAXATTR | 1 / 0.3 | pass, 190.147 ¹ | — | 217.268 ¹ | 35.534 | 23.024 |
| REPS (smooth) | 2 783 / 76.7 | pass, 333.949 | 256 MiB, 244.038 | 457.021 | 232.948 | 110.034 |
| WORSTS (smooth) | 10 000 / 100.0 | pass, 372.070 | 256 MiB, 255.980 | 470.875 | 259.674 | 119.831 |

¹ For the small corpora the largest occupancy of the run is the application start-up, not the
cycle.

**Adversarial worst case** (10 000 references, 1 500 000 values, 100 % of `maxEntryBytes`, dense
geometry):

- completes the full Open → Save → Reopen cycle in a 512 MiB heap in **5 of 5** runs, store entry
  byte-identical after Save and Reopen (SHA-256 `e16790e94083edcd331c65dfb20763a47f2ecb87d5aee91b6c5c099a01ed0e55`); real peak before GC 506.528,
  510.700, 510.713, 511.136 and 511.409 MiB;
- minimum full-cycle heap **464 MiB < minimum ≤ 480 MiB**: passes at 480 and 496 MiB, runs out of
  memory at 464 MiB (in Reopen);
- largest heap occupancy after a full compaction during Reopen **470.2–472.0 MiB** (512 MiB runs:
  470.228, 470.544, 471.147, 471.487; 496 MiB: 471.920; 480 MiB: 471.993);
- **thin margin**: about 40 MiB of live data below 512 MiB; at 512 MiB every run needs 1–2 full
  collections and has 1–3 evacuation failures (at 480 MiB: 73 full collections and 90 evacuation
  failures);
- **peak phase**: Reopen, 3.05–3.26 s into the step at 512 MiB (2.64–2.96 s at 1 GiB), with the
  previous document's 10 000 references still installed and the new document still being read (its
  store not yet handed over): both documents coexist at the peak. The same holds for every dense
  corpus.

### Result

Under the author-revised criterion with the §5.3 metric (reading (a)), **C-4 is met**: every
measured corpus, including the adversarial worst case, completes the full cycle within 50 % of the
1 GiB reference heap. The previous quarter-heap result is superseded only in its fraction.

### Scope of the one-half figure

The 50 % figure holds **only for the corpora and conditions measured here**: these nine corpora,
Temurin 25.0.4 with G1 and default ergonomics, this Windows 11 workstation, the product of
`571cd19c5`. It is **not a universal guarantee** for any geometry, platform, JVM, collector or heap
size. Denser control polygons than the measured ones, a different tessellation density or a smaller
heap may need more; the margin of the worst case at 512 MiB is thin.

### Technical debt `DEBT-INTEROP-TESS-MEM`

| Field | Value |
|---|---|
| Id | `DEBT-INTEROP-TESS-MEM` |
| Subject | bounding the memory of the render tessellation of imported references |
| Finding | the store budget bounds serialized values and bytes, not the tessellation built on load; dense control polygons need about three times the tessellation points of the R3 corpora and drive the full-cycle memory (candidate report §6) |
| Status | **not implemented**; rendering and geometric contracts unchanged |
| Authorization | requires its own future author authorization; not part of `MAINT-A-DXF0-RC` |

Technical acceptance does not replace the author's approval of the complete increment.

## AD-2 — `MAINT-A-DXF0-EXP` (D-EXP-1)

Recorded in EXP's own amendment record, `docs/validation/pre_g9b_maint_a_dxf0_exp_amendment_record.md`
on the EXP branch; it is not copied here.

## AD-3 — AX-D6: the constants `bspline-param-lsq-constants/v1` of `MAINT-A-DXF1`

| Field | Value |
|---|---|
| Date | 2026-11-26 |
| Decided by | the author, typed directly in chat; relayed verbatim by the coordinating session |
| Context | closeout gate of `PRE-G9B-MAINT-A-DXF1`: the constants of [`dxf-spline-approximation/v1`](../../geocedg/specs/import/dxf-spline-approximation.md) §8 were candidates (decision AX-D6 of that contract, «pending validation»), measured by `MAINT-A-DXF1-S0` and `MAINT-A-DXF1` |
| Contract | `dxf-spline-approximation/v1` §8 and §20 (rows AX-D5, AX-D6): focal amendment AX-D6, **authorized by this decision; amendment text prepared by `MAINT-A-DXF1`, pending author review** |
| Option chosen | the candidate values, except the dialog proposal of `ε`: `max(10^-5 · D, 2 · ε_floor)` instead of `max(10^-6 · D, 2 · ε_floor)` |

### Decision (verbatim)

> GeoCeDG — Decisión autoral AX-D6: constantes de A-DXF1. APRUEBO `bspline-param-lsq-constants/v1` con los valores candidatos del §8, excepto la tolerancia inicialmente propuesta por el diálogo, que pasa a: ε_propuesta = max(10^-5 D, 2 ε_floor). Aquí D es la diagonal del bounding box de los puntos de control transformados, y ε_floor = 2^-40 S max(1, w_max/w_min). Fijo: q: 1–7, predeterminado 3. N_A: máximo 128. ρ_rank = 2^-40. R_MAX = 16. STAG = 3. W_EVAL_MAX = 10^7. K_FIT = 2q+2. K_REF = 4q+4. K_VER = 8q+8. La tolerancia propuesta será visible, editable y estará expresada en unidades del modelo. No debe aplicarse silenciosamente ni interpretarse como una cota global certificada. Mantener el requisito de que tanto residualMax como errorEstimate satisfagan la tolerancia seleccionada, y conservar el fallo tipado VERIFICATION_NOT_PASSED. Autorizo la enmienda normativa focal necesaria para registrar esta decisión AX-D6, sustituir la tolerancia propuesta anterior y congelar el identificador bspline-param-lsq-constants/v1 con estos valores. El agente deberá conservar la evidencia de las mediciones, comprobar la coherencia de las pruebas y actualizar los documentos y registros pertinentes. B_DEPTH_MAX y B_WORK_MAX quedan fuera: se fijarán en A-DXF1b. Tras registrar y verificar la enmienda, autorizo continuar el cierre técnico de MAINT-A-DXF1 y la integración coordinada, siempre que se satisfagan las demás puertas vigentes. No autorizo FINAL, publicación en main ni promoción a AUTHOR APPROVED del incremento por iniciativa del agente.

### Fixed values

| Constant | Value |
|---|---|
| `q` | `1..7`, default `3` |
| `N_A` | at most `128` (from `q + 1`) |
| `ε_floor` | `2^-40 · S · max(1, w_max / w_min)`, `S = max_i max(|x_i|, |y_i|)` |
| `ε` proposal of the dialog | `max(10^-5 · D, 2 · ε_floor)`, `D` the diagonal of the bounding box of the transformed control points; visible, editable, in model units, never applied silently, never a certified global bound |
| `ρ_rank` | `2^-40` |
| `R_MAX`, `STAG` | `16`, `3` |
| `W_EVAL_MAX` | `10^7` evaluations |
| `K_FIT`, `K_REF`, `K_VER` | `2q + 2`, `4q + 4`, `8q + 8` |
| `B_DEPTH_MAX`, `B_WORK_MAX` | not fixed here: `MAINT-A-DXF1b` |

Unchanged rules kept by the decision: success requires both `residualMax ≤ ε` and the held-out
`errorEstimate ≤ ε`; `VERIFICATION_NOT_PASSED` stays a typed failure.

### Measurement evidence

| Evidence | Content | SHA-256 |
|---|---|---|
| [DXF1-S0 characterization report](pre_g9b_maint_a_dxf1_s0_characterization_report.md) §5 | first measurement of the candidates (scratch method): success 38–60 % at `10^-6 · D`, 80 % at `10^-5 · D`, 98 % at `10^-4 · D` on random rational sweeps | committed (S0 documentary tip `9959a9a0d`) |
| `artifacts/agent/pre-g9b-maint-a-dxf1-ax-d6-evidence-827c9ffb/` (ignored by Git; 7 files) | JUnit results and extracted evidence lines of `PreG9BMaintADxf1ConstantsEvidenceTest`, `PreG9BMaintADxf1LsqMethodTest` and `PreG9BMaintADxf1S0LsqConstantsCharacterizationTest`, rerun on commit `827c9ffb8` (product method of `631aad348`) | `SHA256SUMS.txt`: `fd927c78965025cec914754193af2700ce43fa14d5d71c63674dc89b765b8df8` |

Product-method figures behind the decision (60 seeded random rational references per row, `q = 3`
unless stated): at `10^-6 · D` 36 / 23 / 16 successes for weight ratios 2 / 10 / 100, the other
cases mostly `TOLERANCE_NOT_REACHED_POINT_LIMIT`; at `10^-5 · D` 54 successes, 5
`TOLERANCE_NOT_REACHED_POINT_LIMIT`, 1 `VERIFICATION_NOT_PASSED` (ratio 10); at `10^-4 · D` 58
successes and 2 `VERIFICATION_NOT_PASSED`. `R_MAX = 16` was never reached (at most 12 rounds),
`STAG` from 2 to 100 gave identical sweeps, the worst work was 73 780 evaluations against
`W_EVAL_MAX = 10^7`, and the smallest diagonal ratio of a valid fit was 0.067 against
`ρ_rank = 2^-40`.

### Effect

The label `bspline-param-lsq-constants/v1` is frozen with these values; the closeout gate «fix the
constants» of `MAINT-A-DXF1` is met. The amendment text is prepared by `MAINT-A-DXF1` and stays
pending author review; it records the author's values and does not mark the increment, its
amendment text or any gate as approved. `FINAL`, publication on `main` and promotion to author
approved are not authorized by this decision.

## AD-4 — D-INT-1: malformed provenance blocks, three levels

| Field | Value |
|---|---|
| Date | 2026-11-27 |
| Decided by | the author, in two steps of the operation «PRE-G9B-MAINT INTEROP-CLOSEOUT-R1»: the authorization of that operation (§3, rules A, B and C) and, after the coordinator found a structural case that rule A did not resolve, the reply «GeoCeDG — Decisión autoral D-INT-1»; both relayed verbatim by the coordinating session |
| Context | deviation D-INT-1 of `PRE-G9B-MAINT-A-DXF1` ([candidate report](pre_g9b_maint_a_dxf1_candidate_report.md) §4): `dxf-spline-approximation/v1` §10.3 asked a duplicated attribute of a `version="1"` block to load as `NOT_INTERPRETABLE` «as `MAINT-A2` already does», while the `MAINT-A2` reader rejects it (`MALFORMED_CONTRACT`). Inspecting the reader also showed that content inside a `version="1"` block (character data, child elements) and a second block are rejected (pinned by `MaintA2BSplineContractCodecTest.malformedFamilyElementsFailClosed`) and that the `MAINT-A2` representation keeps only the block's attributes |
| Contracts | `dxf-spline-approximation/v1` §10.3 and §20 (AX-D4); `bspline-2d/v1` §10.5: focal amendment D-INT-1, **authorized by this decision; amendment text prepared by the INTEROP-CLOSEOUT-R1 coordinator, pending author review** |
| Option chosen | «Rechazo seguro» (safe rejection) |

### Decision (verbatim)

> GeoCeDG — Decisión autoral D-INT-1. APRUEBO la opción `Rechazo seguro`. Autorizo precisar normativamente `dxf-spline-approximation/v1` §10.3 y `bspline-2d/v1` §10.5, distinguiendo tres niveles: 1. Buena formación XML. Un documento XML mal formado, incluidos atributos duplicados, se rechaza mediante el mecanismo existente de fallo seguro y restauración del documento previo. 2. Validez estructural de la familia. `approximationProvenance` debe ser un único elemento vacío opcional. La presencia de contenido interior —texto o elementos hijos— o de un segundo bloque viola la gramática estructural de `geocedgBSpline`. Se rechaza con `MALFORMED_CONTRACT` y restauración del documento anterior. 3. Validez semántica de atributos. Un único elemento vacío, XML bien formado, con `version="1"` y atributos ausentes, desconocidos, desordenados o con valores ilegibles se conserva según el mecanismo existente y se clasifica como `NOT_INTERPRETABLE`. La geometría de la B-spline permanece válida y sus garantías de procedencia dejan de ser aplicables. Se mantiene el rechazo seguro de versiones desconocidas. Condiciones: No modificar el código productivo ni el parser XML. No alterar la semántica geométrica de A2 o A-DXF1. Mantener las pruebas existentes y comprobar que cubren las categorías estructurales y semánticas; añadir únicamente pruebas focales si falta cobertura. Registrar la enmienda normativa y su justificación. Ejecutar las verificaciones que correspondan al alcance real. No alterar otros contratos ni extender la capacidad de recuperación de XML estructuralmente inválido. Con esta precisión considero resuelta la decisión D-INT-1. Si las verificaciones confirman la coherencia entre el contrato precisado y el comportamiento existente, autorizo continuar la preparación del candidato para los smokes autorales de RC, EXP y DXF1. No autorizo todavía publicación en `main` ni cierre `AUTHOR APPROVED` de los incrementos.

### Justification and facts recorded with the amendment

- A duplicated attribute is not well-formed XML. At the base the inherited parser does not reject it
  by itself: it reports it to the document handler (`DocHandler.recordDuplicateAttribute`) and keeps
  its historical policy for other elements. For `<geocedgBSpline>` and its block, the `MAINT-A2`
  family reader turns that report into a `MALFORMED_CONTRACT` rejection, and the open transaction
  restores the previous document. Level 1 is therefore met by the existing mechanism; the parser is
  not changed.
- The `MAINT-A2` representation of the block is its ordered attribute list. Content inside the block
  could not be preserved byte for byte without new product code; rejecting it keeps the guarantee
  honest and extends no recovery of structurally invalid XML.
- Absent `version` is rejected as `MALFORMED_CONTRACT` and an unknown `version` as
  `UNSUPPORTED_PROVENANCE_VERSION`; neither becomes a `NOT_INTERPRETABLE` `v1` block.
- No product code, parser, geometric semantics of `MAINT-A2` or `MAINT-A-DXF1`, or other contract is
  changed. Coverage is reported in the
  [closeout R1 report](pre_g9b_maint_interop_closeout_r1_report.md) §4.

## AD-5 — INTEROP-CLOSEOUT-R1: ratification of C-4 reading (a), AR-1 and AR-2

| Field | Value |
|---|---|
| Date | 2026-11-27 |
| Decided by | the author, in the authorization of the operation «PRE-G9B-MAINT INTEROP-CLOSEOUT-R1» (§4.2 and §5.2); relayed verbatim by the coordinating session |
| Context | the metric reading (a) of AD-1, flagged by the coordinator for author review; observations AR-1 and AR-2 of the RX-A2 amendment ([RX-A2 record](pre_g9b_maint_a_dxf0_exp_rx_a2_amendment_record.md)) |
| Contracts | none edited by this entry: it ratifies AD-1's metric reading and the RX-A2 thresholds as written |

### Decision (verbatim excerpts)

> RATIFICO la lectura (a) para la aceptación C-4: el criterio del 50 % se refiere al heap mínimo necesario para completar correctamente el ciclo bajo las condiciones ensayadas, no al pico de ocupación observado en una ejecución con heap mayor. La aceptación debe registrar que: 1. Los corpus ensayados completaron el ciclo con 512 MiB. 2. No se ha demostrado que el pico de memoria sea inferior a 512 MiB cuando la JVM dispone de 1 GiB. 3. El criterio no constituye una cota universal de consumo de memoria. 4. El margen del peor caso es estrecho. 5. El resultado depende de la versión del JDK, del recolector de basura, del corpus y del entorno. 6. No puede utilizarse este resultado para afirmar capacidad ilimitada o ausencia de riesgo de agotamiento de memoria. Mantener como deuda independiente: `DEBT-INTEROP-TESS-MEM`.

> AR-1: C1. Acepto que C1 sea una separación absoluta entre extremos de al menos 10^-8, porque es la variable que discriminó los casos observados. Registrar expresamente que la decisión inicial autorizaba investigar criterios relativos, pero la caracterización no encontró en ellos una discriminación suficiente. No presentar C1 como criterio universal de cierre geométrico.

> AR-2: C2. Mantener provisionalmente el umbral Δu ≥ 10^-2 M_u, donde M_u debe conservar la definición exacta aprobada en RX-A2. Registrar el falso positivo observado en 2 de 50 referencias del corpus, correspondientes a una misma curva de grado 1 con numerosos tramos uniformes. No rebajar el umbral ni introducir excepciones por lectura exacta de nudos sin nueva evidencia y autorización. El aviso seguirá siendo no bloqueante.

### Effect

- **C-4**: accepted under reading (a), with the six statements above. The quarter-heap results and
  the 1 GiB pre-GC peaks of AD-1 stay recorded as historical evidence; no C-4 rerun (no input that
  could affect it has changed since `571cd19c5`). C-5 keeps its own, independent acceptance.
  `DEBT-INTEROP-TESS-MEM` stays open.
- **AR-1**: C1 stays the absolute end separation `≥ 10^-8` of the RX-A2 text; the relative criteria
  that the RX-A2 decision allowed to be investigated did not discriminate the observed cases. C1 is
  a reader-envelope condition for AutoCAD 2026 and the tested fixtures, not a universal criterion of
  geometric closure.
- **AR-2**: C2 stays `Δu ≥ 10^-2 · M_u` with the RX-A2 definition of `M_u`; the false positive on 2
  of 50 corpus references (one degree-1 curve with many uniform spans) is recorded; the warning stays
  non-blocking; no lowered threshold and no exception without new evidence and authorization.
- No specification, code or evidence is changed by this entry; the approval of `RC`, `EXP` and
  `DXF1` still waits for the author's smokes and review.

## AD-6 — findings of the independent upstream audit (C-1, M-1, A-1)

| Field | Value |
|---|---|
| Date | 2026-11-27 |
| Decided by | the author, answering three questions of the coordinating session in chat (options chosen recorded verbatim) |
| Context | independent read-only audit of the upstream changes of the integrated candidate (INTEROP-CLOSEOUT-R1 §6; [closeout R1 report](pre_g9b_maint_interop_closeout_r1_report.md) §9 and annex A). Three demonstrated findings needed an author decision under §7 of that authorization |

| Finding | Question (summary) | Option chosen (verbatim) | Effect |
|---|---|---|---|
| C-1 (contract) | the one-call KD-1 hook in `Construction.replacePrepared` is correct, bounded and minimal, but contradicts `dxf-spline-approximation/v1` §13.1, AX-D13 and §18 | «Conservar y enmendar (Recomendado)» | focal amendment KD-1 of §13.1, §18 and AX-D13 recording that single upstream touchpoint; **amendment text prepared by the coordinator, pending author review**; no code change |
| M-1 (code, cosmetic) | RC removed the trailing space of an unrelated Javadoc line of the upstream file `MyXMLioJre.java` (AGENTS §3.1) | «Restaurar el espacio (Recomendado)» | the line is restored to its base content (whitespace in a comment, no behavior change); PHASE RC added to the verification of the new candidate |
| A-1 (behavior vs contract text) | Classic keeps its opaque store bytes after an API `setXML` with identical XML, while `cedg-reference-store/v1` §7.2 says API replacement drops them; references are kept, never lost | «Registrar como deuda (Recomendado)» | recorded as debt `DEBT-INTEROP-CLASSIC-API-SAME-XML` (below); no code change now |

### Technical debt `DEBT-INTEROP-CLASSIC-API-SAME-XML`

| Field | Value |
|---|---|
| Id | `DEBT-INTEROP-CLASSIC-API-SAME-XML` |
| Subject | GeoCeDG Classic detects an API document replacement by comparing the construction XML before and after (`AppD.runApiDocumentReplacement`) |
| Finding | `setXML(getXML())` replaces the document with an identical one and Classic keeps the opaque store bytes, whereas §7.2 says they are dropped; the effect is that references are kept, never lost |
| Proposed fix | a positive «replacement happened» signal instead of the XML comparison, with a Classic test of the API route |
| Status | **not implemented**; requires its own future author authorization |

## AD-7 — author smokes of `RC`, `EXP` and `DXF1` (INTEROP-CLOSEOUT-R1 guides)

| Field | Value |
|---|---|
| Date | 2026-11-27 |
| Decided by | the author, in the instruction «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo A» (introduction, §3 and §6.3); relayed verbatim by the coordinating session of gate A and recorded by `PRE-G9B-MAINT-INTEROP-UX-R1` |
| Candidate | Worktree `GeoCeDG-wt-maint-interop-closeout-r1`, confirmed by the author in decision D-UX-2 (focal resolution of gate A, 2026-11-27, below). Its technical revision is `4d5d1cefbcfa3265cc261437d293adbc0410466d` (tree `214e273f77f38a68e8f9d09c2d502690280e0e5b`, [closeout R1 report](pre_g9b_maint_interop_closeout_r1_report.md) §11) or its exclusively documentary descendant `5a14f806e29244fe68611d87353620731dac27b3`, which are technically equivalent; the build session of each smoke is not recorded (provenance below) |
| Guides | [RC](pre_g9b_maint_a_dxf0_rc_author_smoke_guide.md), [EXP](pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md), [DXF1](pre_g9b_maint_a_dxf1_author_smoke_guide.md) |

### Result recorded

```text
PRE-G9B-MAINT-A-DXF0-RC   AUTHOR_SMOKE = PASS — AUTHOR REPORTED
PRE-G9B-MAINT-A-DXF0-EXP  AUTHOR_SMOKE = PASS — AUTHOR REPORTED
PRE-G9B-MAINT-A-DXF1      AUTHOR_SMOKE = PASS — AUTHOR REPORTED
```

The author ran the smokes and reported their result; no agent ran or verified them.

### Author confirmation D-UX-2 (verbatim, focal resolution of gate A, 2026-11-27)

> Los tres smokes de RC, EXP y DXF1 fueron ejecutados satisfactoriamente por el autor desde el worktree:
> `GeoCeDG-wt-maint-interop-closeout-r1`
> Registrar:
> `RC AUTHOR_SMOKE = PASS — AUTHOR REPORTED`
> `EXP AUTHOR_SMOKE = PASS — AUTHOR REPORTED`
> `DXF1 AUTHOR_SMOKE = PASS — AUTHOR REPORTED`
> El worktree indicado es una confirmación expresa del autor.

### Reconstructed build provenance (verified by the coordinating session, 2026-11-27)

| Fact | Value |
|---|---|
| Reflog of `GeoCeDG-wt-maint-interop-closeout-r1` | `HEAD` at `4d5d1cef` from 2026-11-27 09:59:14 to 10:29:51; at `5a14f806e` from 10:29:51 on, with no later move |
| Last Desktop build of that worktree | `source/desktop/desktop/build/{generated/resources/geocedgProvenance,resources/main}/org/geocedg/desktop/export/geocedg-build-provenance.properties`, written 2026-11-27 12:30:07/08, both SHA-256 `7d561a4b1bc90edd954c7cb1cd5bbd984b0794bd1c4bd07ded0289af9d3e6b5b`: `application.version=1.2.2`, `repository.commit=5a14f806e29244fe68611d87353620731dac27b3`, `repository.state=CLEAN`, `resolution.source=GIT_HEAD` |
| Technical equivalence | `git diff --stat 4d5d1cef 5a14f806e` changes only `docs/validation/pre_g9b_maint_interop_closeout_r1_report.md` (57+/3-): product sources, resources and build inputs are identical, so `4d5d1cef` ≡ `5a14f806e` technically |
| Limitation | the provenance file records only the last build; which build session each smoke used is not recorded. Any build of that worktree came from `4d5d1cef` or `5a14f806e`, which are technically equivalent. No exact SHA is inferred from the worktree name |
### Author's words (verbatim)

> **Decisión autoral nueva:** los tres smokes de RC, EXP y DXF1 han resultado satisfactorios (`PASS — AUTHOR REPORTED`). Las observaciones están recogidas en el presente encargo.

> **Smokes de RC, EXP y DXF1: PASS — AUTHOR REPORTED.**
>
> Observaciones:
> - El gestor de referencias DXF existe y funciona, pero carece de acceso independiente y visible en la aplicación.
> - La ruta 9 del smoke de Classic exige seleccionar `.ggb`, mientras que el comportamiento observado permite guardar como `.cedg`; la preservación de referencias es correcta.
> - Se desea un procedimiento automático de importación DXF que convierta todas las entidades compatibles y aproxime opcionalmente las no convertibles, manteniendo como referencias las que no puedan aproximarse.

### Where each observation is handled

| Observation | Handling |
|---|---|
| Manager without independent, visible access | `PRE-G9B-MAINT-INTEROP-UX-R1` (Encargo A §6.1), File → Insert → Manage DXF References… |
| Route 9 of the RC smoke asked for `.ggb` | route 9 of the RC guide corrected by `PRE-G9B-MAINT-INTEROP-UX-R1` (Encargo A §6.3); the opaque preservation it checks is unchanged |
| Automatic DXF import procedure | a separate line of gate A (`PRE-G9B-MAINT-A-DXF-BATCH-N0/S0`), whose author decisions are recorded there, not in this entry |

### Limits

This entry records smoke results only. It does not mark `RC`, `EXP`, `DXF1`, any amendment
text or the INTEROP candidate as author approved, and it authorizes no closeout, publication on
`main`, tag, release or `FINAL`; those need an express author decision on an exact SHA and tree.
`selfApproved=false`.

## AD-8 — focal resolution of gate A: D-UX-1, D-UX-3, D-UX-4, D-UX-5 and minor corrections

| Field | Value |
|---|---|
| Date | 2026-11-27 |
| Decided by | the author, in the instruction «GeoCeDG — PRE-G9B / 1.2.3. Resolución focal de la puerta A — INTEROP-UX-R1 y DXF-BATCH-N0/S0» (§1, §4); relayed verbatim by the coordinating session of gate A |
| Applied in | candidate `ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31` (tree `3ba8efb752f0c633711aa9baeee3f5b68553dd45`); [UX-R1 report](pre_g9b_maint_interop_ux_r1_report.md) §12 |
| D-UX-2 | recorded in AD-7 above |

### Decision on the verification tool (verbatim excerpt, D-UX-3)

> AUTORIZO el cambio focal en: `tools/agent/workspace-profile-validation.ps1`
> Su único objetivo es reconocer el identificador de la nueva acción de menú «Gestionar referencias DXF…», siguiendo la política cerrada de acciones y el precedente de A-DXF0.

with the conditions of §4.1 (no general rule change, no relaxed admission, no generic exception,
exact identity checked, focal test, independent review of the diff, recorded as an authorized
modification of verification infrastructure); the authorization covers D-UX-3 only.

### Decisions on texts and documents (summary; the instruction is the authority)

| Id | Author's rule | Outcome |
|---|---|---|
| D-UX-1 | the export warning is identical among its representations within each language, with semantic equivalence between languages; existing localization; no change to export rules, limits or typed diagnostics | applied to «Review…» and the report; the sidecar language is left to the author as D-UX-1b (a product-language sidecar would change the sidecar contract) |
| D-UX-4a–4e | correct only demonstrated transcription discrepancies in RX-A1, RX-A2, AX-D6 and KD-1 and their cross-references; stop any correction that needs an interpretive choice | 4a, 4c, 4d, 4e and the corpus name of 4b corrected; the AD-5 attribution of 4b left to the author |
| D-UX-5 | documentary precision of `cedg-reference-store/v1` §7.2 naming both integration points; no behavior change; `DEBT-INTEROP-CLASSIC-API-SAME-XML` stays open | applied (§7.2, §13 row, header) |
| minor | duplication of the export warning, UX test oracles, validator comment, profile note, A-4 wording | applied |

`selfApproved=false`. This entry approves no candidate, amendment text or publication.

## AD-9 — joint closeout preparation: UX-R1 smoke, D-UX-1b and D-UX-4b

| Field | Value |
|---|---|
| Date | 2026-11-29 |
| Decided by | the author, in the instruction «GeoCeDG — PRE-G9B-MAINT INTEROP. Cierre conjunto de RC, EXP, DXF1 e INTEROP-UX-R1. Resolución final, consolidación y preparación para publicación» (§3, §5, §6); relayed verbatim by the coordinating session |
| Applied in | branch `closeout/pre-g9b-maint-interop-final`, descendant of `ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31`; [joint closeout report](pre_g9b_maint_interop_joint_closeout_report.md) |
| Smoke guide | [UX-R1 focal guide](pre_g9b_maint_interop_ux_r1_author_smoke_guide.md) |

### Smoke result recorded (§3)

```text
PRE-G9B-MAINT-INTEROP-UX-R1  AUTHOR_SMOKE = PASS — AUTHOR REPORTED
```

> El autor confirma que el smoke focal de INTEROP-UX-R1 ha resultado satisfactorio.
> El smoke se ejecutó desde el worktree: `GeoCeDG-wt-maint-interop-ux-r1`
> El candidato indicado al autor era `ec0b9c4a…`.

The author ran the smoke and reported its result; no agent ran or verified it. The three
earlier smokes keep their record in AD-7 (`RC`, `EXP`, `DXF1`: `PASS — AUTHOR REPORTED`, worktree
`GeoCeDG-wt-maint-interop-closeout-r1`, technical revision `4d5d1cef` ≡ `5a14f806e`); the
instruction confirms them again and asks not to repeat any of the four.

**Reconstructed build provenance of the UX-R1 smoke** (coordinating session, 2026-11-29):

| Fact | Value |
|---|---|
| Reflog of `GeoCeDG-wt-maint-interop-ux-r1` | `HEAD` at `ec0b9c4a` from 2026-11-27 21:14:39, then only its documentary descendants `0fa7e0bd`, `5466ef41`, `23a60000` and `f8ef8a74` (from 22:18:57); the branch switch of 2026-11-29 12:24:45 to `closeout/pre-g9b-maint-interop-final` kept `f8ef8a74` |
| Last Desktop build of that worktree | `source/desktop/desktop/build/{generated/resources/geocedgProvenance,resources/main}/org/geocedg/desktop/export/geocedg-build-provenance.properties`, written 2026-11-29 11:37:33/34, SHA-256 `5320d2493416b734ac1479de2a68243637482cb6c87d624195f74fa0c01fb9a3`: `application.version=1.2.2`, `repository.commit=f8ef8a74bb6da15e96db3dc9c16a0297b7d66734`, `repository.state=CLEAN`, `resolution.source=GIT_HEAD`; preserved (ignored evidence) in `artifacts/agent/ux-r1-smoke-build-provenance/` (`SHA256SUMS.txt` SHA-256 `36c15aa40fce318e89e5dd75d1c2711be88ed37c576b98f9f9e5b51f91063762`) |
| Technical equivalence | `git diff --stat ec0b9c4a f8ef8a74` changes only the decisions record, the UX-R1 report and the UX-R1 smoke guide; each descendant was classified `DOCUMENTARY_ONLY` by `documentary-descendant.ps1` (UX-R1 report §12.9), so `ec0b9c4a` ≡ `f8ef8a74` technically |
| Limitation | the provenance file records only the last build; that the smoke used this build session is not recorded. Every revision the worktree held after 2026-11-27 21:14:39 is `ec0b9c4a` or a documentary descendant of it. No SHA is inferred from the worktree name |

### D-UX-1b — language of the DXF sidecar (§5, verbatim excerpt)

> DECISIÓN AUTORAL: conservar el inglés canónico en el sidecar persistido.
> El archivo JSON asociado a la exportación DXF es una representación técnica determinista, no una interfaz localizada.

with the rules of §5: persisted diagnostics, identifiers and technical texts keep their
canonical representation whatever the product language; messages shown to the user are
localized; the Spanish interface shows no fixed English text where an approved translation
exists; the interface language does not change the sidecar bytes for the same geometric
revision and export request; no change to the sidecar schema, the DXF data, the fidelity
criteria, the pairing hashes or the numerical guarantees. Validation: a focal test exports the
same request in English and Spanish and compares the files as written, without normalization.

### D-UX-4b — provenance of the RX-A2 evidence (§6, verbatim excerpt)

> Los resultados experimentales se atribuyen al registro y al informe de caracterización RX-A2.
> AD-5 constituye la autoridad de adopción autoral de las decisiones sobre C1 y C2, no la fuente primaria de las mediciones.

with the rules of §6: cite RX-A2 for the experimental data and their conditions (228
conformant cases inside the envelope, 31 non-conformant outside it, the documented C2 false
positives) and AD-5 for the normative ratification; C1 stays an absolute separation and C2 a
provisional experimental criterion; no threshold, figure or tolerance changes; no extension of
the demonstrated conformance to untested versions or corpora; traceability corrections only.

**Note on AD-5.** AD-5 is the ratification authority of C1 (AR-1) and C2 (AR-2); it is not the
source of the measurements, which are those of the [RX-A2 record](pre_g9b_maint_a_dxf0_exp_rx_a2_amendment_record.md).
The «Precision AR-1/AR-2» wording of `cedg-reference-export/v1` §12.4 was prepared by the
coordinating session of INTEROP-CLOSEOUT-R1; its traceability is corrected under this entry.

### Limits

This entry records the smoke result and the two decisions. It does not mark `RC`, `EXP`, `DXF1`,
`INTEROP-UX-R1`, any amendment text or the closeout candidate as author approved, and it
authorizes no publication on `main`, tag, release, version change, packaging, `FINAL` or worktree
cleanup. `selfApproved=false`.

## AD-10 — author closeout of INTEROP + INTEROP-UX-R1

| Field | Value |
|---|---|
| Date | 2026-11-29 |
| Decided by | the author, in the resolution «GeoCeDG — Resolución autoral del cierre conjunto INTEROP + INTEROP-UX-R1»; relayed verbatim by the coordinating session |
| Candidate | `03cb9be006be9c795475a2e7eaf2dd5f4d0db671` (tree `0fae889d26684af54d0618bd2835193345cac712`) |
| Report | [joint closeout report](pre_g9b_maint_interop_joint_closeout_report.md) |

### Resolution (verbatim)

> APRUEBO el cierre técnico conjunto de RC, EXP, DXF1 e INTEROP-UX-R1, sobre el candidato:
> Commit: `03cb9be006be9c795475a2e7eaf2dd5f4d0db671`
> Tree: `0fae889d26684af54d0618bd2835193345cac712`
>
> Acepto la evidencia `CORE + FOCUSED`, los cuatro smokes `PASS — AUTHOR REPORTED`, la auditoría independiente y las limitaciones expresamente documentadas.
> APRUEBO las enmiendas normativas focales y las correcciones documentales recogidas en el informe de cierre conjunto, incluidas D-UX-1b, D-UX-4b y la ratificación de C-4, dentro de sus alcances y evidencias declarados.
> El cierre se registra como:
> `PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — PASS — AUTHOR APPROVED`
> Se conserva expresamente:
> `INFRA_UNIT = REJECTED`, por defecto preexistente y no imputable a este cierre.
> `FINAL = NOT EXECUTED`.
> Las deudas de Classic API y teselación.
> Las limitaciones de compatibilidad y localización descritas.
> DXF-BATCH bloqueado por DB-25.
> G9B `DESIGNED — NOT AUTHORIZED`.
>
> No ejecutar aún push, etiquetas, release, empaquetado ni limpieza.
> La autorización de publicación y posterior retirada de los ocho worktrees de INTEROP se emitirá separadamente sobre las identidades exactas.

### Recorded state

```text
PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — PASS — AUTHOR APPROVED
CANDIDATE = 03cb9be006be9c795475a2e7eaf2dd5f4d0db671 (tree 0fae889d26684af54d0618bd2835193345cac712)
INFRA_UNIT = REJECTED (pre-existing assets-manifest pin, not attributable to this closeout)
FINAL = NOT EXECUTED
```

### Pre-publication checks reported to the author (2026-11-29)

| Check | Result |
|---|---|
| Documentary head delivered with the report | `2e8b1f9f3902981c2082e519a0892945a0d0559d` (tree `e668d7ac23abf7a3d6725377683b568cd593ef56`), single parent `03cb9be0` |
| Documentary condition | `documentary-descendant.ps1 -TechnicalCommit 03cb9be0… -DocumentCommit 2e8b1f9f…`: exit 0, `ancestry_verified=true`, only `docs/validation/pre_g9b_maint_interop_joint_closeout_report.md` added, `DOCUMENTARY_ONLY`, `rerun_required=false` |
| Remote base | local `main`, `origin/main` and `git ls-remote origin refs/heads/main` = `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f`, an ancestor of `2e8b1f9f` |
| Worktrees | the main checkout and the eight INTEROP worktrees are clean; every HEAD, and the UX branch `closeout/pre-g9b-maint-interop-ux-r1` (`f8ef8a74`), is an ancestor of `2e8b1f9f` |

At the author's choice («Commit documental previo»), this entry is added in a documentary commit
descending from `2e8b1f9f` before publication. The identity proposed for publication becomes that
commit; a file cannot carry its own SHA, so the identity is reported to the author outside it.

### Scope and limits

- The approval covers the candidate and the normative amendments and documentary corrections
  listed in the joint closeout report (§5, §6, §16), within their declared scope and evidence.
  Status lines in those texts that still read `PENDING AUTHOR REVIEW` are resolved by this entry;
  they are not edited in place here, so that this commit stays documentary only.
- Kept as stated: `INFRA_UNIT = REJECTED`, `FINAL = NOT EXECUTED`,
  `DEBT-INTEROP-CLASSIC-API-SAME-XML`, `DEBT-INTEROP-TESS-MEM`, the compatibility and
  localization limits, DXF-BATCH blocked on DB-25, G9B `DESIGNED — NOT AUTHORIZED`.
- Not authorized by this entry: push, promotion of `main`, tag, release, version change
  (`application.version` stays `1.2.2`), packaging, `FINAL`, removal of worktrees or branches.
  Publication and the removal of the eight INTEROP worktrees await a separate author
  authorization on exact identities.
- The approval is the author's; the coordinating session only records it.
