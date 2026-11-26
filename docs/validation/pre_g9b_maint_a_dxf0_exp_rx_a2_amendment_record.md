# PRE-G9B-MAINT-A-DXF0-EXP — amendment RX-A2 of `cedg-reference-export/v1` (traceability record)

| Field | Value |
|---|---|
| Record | Traceability of the focal normative amendment RX-A2 (relative conditions of the experimental AutoCAD 2026 envelope), authorized by the author on 2026-11-26 |
| Status | Documentation only. `selfApproved=false`. **AUTHORIZED BY AUTHOR DECISION RX-A2 (2026-11-26); amendment text and thresholds prepared by `MAINT-A-DXF0-EXP`, PENDING AUTHOR REVIEW**. It does not approve the increment |
| Amended contracts | [`cedg-reference-export/v1`](../../geocedg/specs/export/dxf-reference-export.md), [ADR 0045](../adr/0045-separate-dxf-export-of-imported-references.md), [A-N2 validation matrix](pre_g9b_maint_a_n2_validation_matrix.md) |
| Precedent | amendment RX-A1 ([record](pre_g9b_maint_a_dxf0_exp_amendment_record.md)) |
| Geometric contracts | **Not changed.** The geometric guarantees of GeoCeDG, the test tolerance `1e-12`, the 4-ulp criterion and RX-D19 are unchanged |

## Items for author review (prominent)

**AR-1. C1 is an absolute distance (`≥ 1.0E-8`), not a relative condition.** The decision asked
for the relation between the end-point distance and the geometric scale. Neither ratio separated
the cases, so C1 was set on the absolute distance and the ratios are recorded only (§3). Evidence:

- In discovery, AutoCAD inferred closure only for distances up to `1.16e-10`. It did so at curve
  sizes from `1e-9` to `1e3` and offsets up to `1e6`. The ratio of the distance to the
  control-polygon diagonal ranged from `5.5e-15` to `6.3e-2`; the ratio to the largest coordinate
  magnitude ranged from `1e-16` to `3e-2`.
- In the other direction, distances of `1e-11` stayed open at size `1e6`, and relative distances
  down to `1e-16` stayed open at magnitudes `1e20` and `1e60`.
- In the independent validation (§5), the 15 inferred closures had distances up to `2.38e-10`,
  at sizes `1e-6..1e6`. Every open fixture at a distance of at least `1.0E-8` stayed open.

Neither ratio has a threshold that holds. A relative bound loose enough to miss no closure (ratio
`6.3e-2`) would warn on ordinary open curves. A bound tight enough to spare them would miss the
closures seen at small sizes. Consequence: C1 does not scale with the drawing. An open reference
whose ends are less than `1.0E-8` apart always warns, even in a drawing at micro scale.

**AR-2. C2 can warn on ordinary references with uniform or chord-length knots.** C2 compares each
span with the magnitude of its knots, not with the parametric domain. A knot vector starting at 0
with `n` equal spans has a last span ratio of `1/n`, so it warns once `n > 100`. A chord-length
parameterization with comparable chords grows the same way. False-positive measurement (read-only,
exact, with ezdxf 1.4.2, over every DXF in the repository corpus and the earlier evidence):

| Corpus | Value |
|---|---|
| DXF files read | 62. Tracked importer resources: 5 files, 11 splines. Author inbox: 6 files. Earlier evidence, read-only: A-N2 R1 characterization, R6-plus, CU10 |
| SPLINE entities | 52, of which 50 are admissible-like (the 2 others are corrupt test entities) |
| absolute RX-A1 conditions | 6, all adversarial R1 E-fixtures (E2, E4 ×2, E6 ×2, E7) |
| C1 | **0** |
| C2 | **2 / 50 (4 %)**, both the same curve: `S1_decade_sweep_deg1.dxf` and its AutoCAD DXFOUT. It has degree 1, 705 control points and uniform integer knots `0..704`; its smallest ratio is `1/704 = 1.42e-3` |
| ordinary references in the corpus (importer resources, smoke, R1 B/C/F) | 0 warnings; none has more than 100 spans |

S1 is a **demonstrated false positive**. In the A-N2 R1 characterization (`char-conformance.md`
§4), AutoCAD read all of its knots exactly and its geometric deviation was `1.1e-75`. Small
integer and dyadic knot tokens read exactly, so the risk mechanism behind C2 (a knot misread by
1–2 ulp) cannot occur for them.

The corpus contains no real-world chord-length reference with more than 100 spans, and the author
inbox contains no SPLINE. The 4 % rate holds for this corpus only and cannot be extrapolated to
real references.

Possible responses, none implemented, all left to the author:

- (a) keep `1.0E-2`;
- (b) lower the threshold toward the 4-ulp bound `8.9e-4`, which is still 8.9 times the largest
  failing ratio in discovery (`9.999e-5`) and would not flag S1;
- (c) leave out knots whose tokens AutoCAD reads exactly.

Evidence, in the ignored `artifacts/agent/pre-g9b-maint-a-dxf0-exp-conformance/`:

| File | SHA-256 |
|---|---|
| `false_positive.py` | `9b50408e7f82bdcdef2d24cd50bed05e2e5f8ebfb2101566b257d4bb4ef1c4f9` |
| `false-positive-corpus.txt` | `fa83a1e7b754276281d87c59c9b7b0d2ae104a2330aa48cd39444df1f1788001` |
| `false-positive.json` | `f1e578ac59cb38dd7c9f82133ab5045d562b82e39f86a4053e4c069338b40bcb` |

## 1. Author decision (verbatim, 2026-11-26)

«GeoCeDG — Decisión autoral RX-A2 sobre interoperabilidad con AutoCAD 2026. APRUEBO la opción
`Add relative conditions`, con validación independiente de los umbrales propuestos. Autorizo una
enmienda normativa focal RX-A2 de `cedg-reference-export/v1`, ADR 0045 y la matriz de validación,
para ampliar la envolvente experimental de conformidad AutoCAD con dos condiciones relativas. 1.
Cierre inferido. Caracterizar la relación entre la distancia de extremos de una spline abierta y
su escala geométrica. Registrar tanto la separación absoluta como las razones relativas respecto
de escalas justificadas, distinguiendo el tamaño de la curva de la magnitud absoluta de sus
coordenadas. Comprobar que los extremos son realmente distintos en los datos binary64 de GeoCeDG.
Determinar experimentalmente cuándo AutoCAD transforma una curva abierta en cerrada. No aceptar
esa transformación como normalización inocua: es una alteración estructural que incumple la
conformidad. 2. Tramos paramétricos estrechos. Caracterizar la relación entre la anchura de los
tramos no nulos, el dominio paramétrico y la magnitud absoluta de los nudos. Considerar
expresamente que una traslación o transformación afín del parámetro puede modificar el
comportamiento numérico de AutoCAD sin alterar la curva matemática. Determinar los intervalos
relativos donde AutoCAD mantiene la evaluación geométrica dentro de la tolerancia aprobada. No
relajar la tolerancia geométrica de ensayo de 10^-12 para convertir los fallos observados en
aceptaciones. 3. Determinación de umbrales. Utilizar los barridos actuales para identificar los
fenómenos y proponer umbrales conservadores. Validarlos después mediante nuevos fixtures
independientes, incluidos casos próximos a cada frontera y combinaciones adversariales de las
condiciones absolutas y relativas. Registrar tanto resultados positivos como negativos. No fijar
umbrales normativos por simple ajuste a las muestras que produjeron los fallos. Si no se obtiene
una separación experimental suficientemente robusta, mantener EXP como candidato sin cierre y
presentar la evidencia y alternativas al autor. 4. Garantías. Mantener separados: 1. Validez
estructural del DXF. 2. Fidelidad REFERENCE_DEFINITION, con lectura exacta mediante ezdxf. 3.
Conformidad empírica de AutoCAD 2026 para los casos ensayados. Las referencias fuera de la
envolvente experimental podrán exportarse sin modificar sus datos, salvo las prohibiciones ya
aprobadas como EXPONENT_NOT_PORTABLE. Añadir avisos informativos, no bloqueantes, en «Revisar…» y
en el sidecar, identificando el riesgo concreto de cierre inferido o desviación geométrica. No
normalizar nudos, modificar extremos, alterar pesos ni generar polilíneas por esta causa. 5.
Contrato y verificaciones. Actualizar focalmente el §12.3 y la condición de parada del §14, junto
con ADR 0045, matriz RX y documentos asociados. Conservar como evidencia negativa los dos barridos
que han detectado los problemas. No reclasificarlos retrospectivamente como conformes. La
conformidad de AutoCAD debe declararse exclusivamente para el dominio caracterizado y la versión
ensayada, sin extrapolaciones universales. Registrar la aprobación de RX-A2 y verificar
documentalmente la enmienda antes de incorporarla como norma vigente. Si los nuevos ensayos
satisfacen los criterios revisados, autorizo continuar las verificaciones y el cierre técnico de
EXP sin otra consulta por estos dos fenómenos. Esta decisión no autoriza cambiar las garantías
geométricas de GeoCeDG, ejecutar FINAL ni publicar en main.»

## 2. Negative evidence that triggered the decision (kept, never reclassified)

| Fixture (product-written, pinned in `fixtures.sha256`) | SHA-256 | Result (AutoCAD 2026, `ACADVER` 25.1) |
|---|---|---|
| `rx16-envelope-sweep-coordinates.dxf` | `7994b09b2f838fbc9aeba2d15b0583feceb607ae626d1aca5286453c70e099da` | entity 1: open spline reported closed (`70 = 8 → 9`, `vlax-curve-isClosed` T); end points `(3.6e-52, 3.2e-22)` and `(4.3e-26, 9.2e-94)`, distance below `1e-10`, largest magnitude `2.7e67` |
| `rx16-envelope-sweep-knots.dxf` | `1dea2dd87d9a2dbc639d79435495adb453b0f14a51213549a4e176843e59c443` | all 10 entities: geometric deviation `6.6e-11` to `3.3e-8` (> `1e-12`); narrowest spans `1.1e-7` to `5.1e-6` at knot values from `8.3e-6` to `921` |

Analysis of that run: `result/conformance-result.json`, SHA-256
`eb0f281015984f463ed83e81d731e8b1f3f629cad704cc4ea52a4a79e96e63c3`. These two fixtures stay
recorded as FAILURE under the RX-A1 envelope in which they were run.

## 3. Discovery (identification of the phenomena)

Readers: AutoCAD Core Console 2026 (`ACADVER 25.1`, `VERNUM W.164.0.0`), ezdxf 1.4.2. Method:
value tokens replaced inside `ENTITIES` of product-written golden files (scratch generators kept
with the evidence in the ignored `artifacts/agent/pre-g9b-maint-a-dxf0-exp-conformance/`).

| Sweep | Files | Evidence (SHA-256) |
|---|---|---|
| relative characterization (closure at magnitudes 1, 1e20, 1e60; spans at knot bases 0, 1, 1e3, 1e6 and ranges 1e4..1e8) | 113 | generator `relative/relative.py` `6590721b3f55fb78b77ab45620825f0f6f3246d7102bf4fb27b27f68d3fcbf22`; fixture list `8cf8ab64ede50b7dd48d4f2b70c306baa0e3d52b805946344fbe9b970e8e76ff`; analysis `bef264c40f66ee69461cfd1e19c73ed0b7459fb9492c1b00292ae58005ae4d8c` |
| D1 closure: curve size 1e-9..1e6 × coordinate offset 0, 1e3, 1e6 × end gap 1e-11..1e-7 (end points checked different in binary64) | 150 | generator `rx-a2/discovery/rxa2_discovery.py` `55d85f238ae37dd6f249c64aa85dd6492a34734e484cc512ac76a4540cd38589`; list `3261bda95c9a504b6564065749c29b5708a000270e253cdcfecac9461b55b8a6`; meta `d38cb037427a33356a0a9596477fdcfbfa5ba600815d3bbebd96b9aea40e4ade` |
| D2 spans: knot magnitude 0..1e6 × span/magnitude 1e-1..1e-6, plain, scaled ×1000 and translated +1e5 twins | 312 | list `5b44b50cbefa7d2ef9ede27a09db7e5c040a3e476dca851a30cbac17104ae751`; analysis `764c412a29c65187c7173c581aa63cd2ee9b1cb346c0630db77cc2aa48ccca64` |

Findings:

- **Closure.** AutoCAD inferred closure on an open spline only for end-point distances up to
  `1.16e-10` (closed at `1e-10`, open at `2e-10` for most sizes; never above `1.2e-10`). It did so
  at curve sizes from `1e-9` to `1e3` and offsets up to `1e6`, with ratios of the distance to the
  control-polygon diagonal from `5.5e-15` to `6.3e-2` and to the largest coordinate magnitude
  from `1e-16` to `3e-2`; distances of `1e-11` stayed open at size `1e6` and relative distances
  down to `1e-16` stayed open at magnitudes `1e20` and `1e60`. Neither ratio separates the cases;
  the absolute distance does. C1 is therefore an absolute distance; the ratios are recorded.
- **Spans.** 124 of 312 D2 files left the `1e-12` tolerance, every one with a knot read 1 or 2 ulp
  off (within the 4-ulp criterion), and only for span widths up to `9.999e-5` times the larger
  knot magnitude; none failed at `2.6e-4` or above, although many of those also had a misread
  knot. The parametric domain was not explanatory (the same ratio to the domain passes plain and
  fails translated). Scaled twins failed as often as the plain curves (19/105 and 19/104);
  translated twins of the same curves failed far more (86/103): an affine translation of the
  parameter changes AutoCAD's numerical behavior without changing the curve. The bound
  `4 ulp(u) / w ≤ 1e-12` gives `w / |u| ≥ 8.9e-4`.

## 4. Proposed thresholds (with margin)

| Condition | Threshold | Margin |
|---|---|---|
| C1 end-point distance of an open reference (exact Euclidean distance of the binary64 end points) | `≥ 1.0E-8` | 86 over the largest closing distance in discovery (`1.16e-10`) and 42 over the largest in validation (`2.38e-10`) |
| C2 every non-empty knot span `u_{i+1} − u_i` relative to `max(|u_i|, |u_{i+1}|)` (exact) | `≥ 1.0E-2` | 100 over the largest failing ratio in discovery (`9.999e-5`), 500 over the largest in validation (`1.99e-5`), 11 over the 4-ulp bound `8.9e-4` |

## 5. Independent validation

**Design committed before AutoCAD ran on it**: commit
`290b13407d805fe35ea019e60054d99444d1e0c2` (tree `b5d8100500e3d225dc595884a90cc8ecfddb6791`) adds
`PreG9BMaintADxf0ExpRxA2ValidationFixturesTest` and pins the 441 fixtures and their manifest in
`geocedg/validation/export/dxf-reference-export/rx-a2-validation-fixtures.sha256` (list SHA-256
`1351bf360ba90566b0988ee8bc80488fbd663d0a79cf7e63dc1d2c12665e93ca`; manifest
`a0e8a93aff6dea8a012060f6627065147dad1f3a87d16c915b59d2a8248b880f`). Construction method:
synthetic records with fresh seeds read by the approved reader and written by the product exporter
(different from the token replacement of the discovery sweeps). Cases: closure distances at
`1.0E-8` and just inside and outside (`9e-9`, `5e-9`, `1e-9`, `2e-10`, `5e-11`) for curve sizes
`1e-6..1e6`, offsets `0`, `7.3`, `1e4`, random directions, degrees 2 and 3; span ratios at
`1.0E-2·1.01` and inside (`1.5e-2`, `5e-2`, `0.2`) and outside (`9e-3`, `1e-3`, `1e-4`, `1e-6`) at
knot magnitudes `1..1e7`, degrees 1 to 3, scaled ×64 and translated twins; adversarial
combinations (boundary weights `1.0E-8` with a boundary distance; coordinates `1e69` with a
distance `1e55`; a span at magnitude `1e7`; one condition outside with the others inside). Pass
criteria for every inside fixture: AUDIT clean, no inferred closure, every value within 4 ulp,
structure of §12.3 item 3, geometry within `1e-12`. Analysis: `tools/conformance/dxf-reference-export/analyze.py`
(commit `1989b1ea3c14`) with `GEOCEDG_ENVELOPE=rx-a2`.

| Result | Count |
|---|---|
| inside the proposed envelope, AutoCAD conformant | **228 / 228** (maximum 2 ulp per field kind; geometry ≤ `3.9e-15`; no inferred closure) |
| outside, AutoCAD conformant (positive results) | 182 |
| outside, documented reader limitation (negative results) | 31: 15 inferred closures (distances up to `2.38e-10`), 16 geometric deviations (span ratios up to `1.99e-5`) |
| expected side of the manifest against the analysis | 0 mismatches |
| ezdxf definition reading | exact (0 ulp) on all 441; auditor clean |
| ezdxf math object | knot vectors not starting at 0 normalized to `[0, 1]` (302 files), mapped exactly and recorded; deviations up to `1.7e-11` recorded as a normalization effect, never a definition reading |

Analysis results: `rx-a2/validation/result-part1/conformance-result.json`
`e6a313b1f1b04e0bca2c1472ece3376a492fbfe25e0fcd15636bae24822d04b5` and
`result-part2/conformance-result.json`
`fff2359715d9bc6d00417ad54670923c635f1a319bcb982bfdd58480f564d6e4`. Smallest inside distance
`1.000000e-08`, smallest inside span ratio `1.017e-2`; outside distances that stayed open ranged
from `2.7e-11` to `9.1e-9`, outside span ratios that stayed conformant from `1.5e-8` to `9.97e-3`.
The separation is robust: no inside fixture failed and the failing outside values lie two or more
orders of magnitude below each threshold.

## 6. Amended sections

| Document | Sections |
|---|---|
| `geocedg/specs/export/dxf-reference-export.md` | status row «Amendment RX-A2»; §10 (two exceeded conditions); §12.3 item 3 (inferred closure never accepted; conformance only for the characterized domain and version); §12.4 item 2 (C1, C2) and item 4 (concrete risks; no knot, end point or weight changed); §14 (envelope of the stop including C1 and C2; the two sweeps kept as negative evidence); §15 (RX-D21) |
| `docs/adr/0045-separate-dxf-export-of-imported-references.md` | dated amendment note RX-A2 |
| `docs/validation/pre_g9b_maint_a_n2_validation_matrix.md` | «Revision» RX-A2; RX-16; RX-20 |

Every other normative sentence is unchanged. The warning code for C1 and C2 is not part of this
record. It was implemented after the coordinator's review in commit `ad27eb9bf0`, as a
non-blocking warning: data unchanged, concrete risk named, RX-D19 precedence kept.

## 7. Documentary verification of the amendment

- **STATIC could not start on the amendment commit**
  `44f61e3377` (`PRE-G9B-MAINT-A-DXF0-EXP: amendment RX-A2 …`). The verifier refused before
  creating a run with `Verification catalog identity mismatch: junit_inventory`. The cause is the
  earlier placeholder commit `9855fb493f`, which added the PHASE inventory placeholders without
  re-pinning the catalog identity. The requested log root
  `artifacts/agent/pre-g9b-maint-a-dxf0-exp-rxa2-static-44f61e33` was therefore never created, and
  no verification result exists for `44f61e3377`. The refusal is kept as historical evidence in
  the session console log. It does not count as a verification.
- **The amendment was verified on its descendant** `bba9899a737d0c7c633c908789f69b7df4605387`
  (tree `b6fb5792310fd8b5d6d4a05c089b90c3f4d65ec6`). That commit changes only the
  `junit_inventory` pin in `verification-registry.json`; the amendment text is identical. STATIC
  run `verification-5f40115a8bfd41a78b6021c1c568148d`: acceptance ACCEPTED, coverage COMPLETE.
  Diagnostics: 4 clear, 1 finding (`diagnostic.governance`, standing), 1 unavailable
  (`diagnostic.historical-consistency`). Log root:
  `artifacts/agent/pre-g9b-maint-a-dxf0-exp-rxa2-static-pin`.
