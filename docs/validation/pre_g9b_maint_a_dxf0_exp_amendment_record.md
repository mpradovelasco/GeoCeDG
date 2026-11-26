# PRE-G9B-MAINT-A-DXF0-EXP — amendment RX-A1 of `cedg-reference-export/v1` (traceability record)

| Field | Value |
|---|---|
| Record | Traceability of the focal normative amendment RX-A1, authorized by the author on 2026-11-26 (decision D-EXP-1) |
| Amended contracts | [`cedg-reference-export/v1`](../../geocedg/specs/export/dxf-reference-export.md), [ADR 0045](../adr/0045-separate-dxf-export-of-imported-references.md), [A-N2 validation matrix](pre_g9b_maint_a_n2_validation_matrix.md) |
| Branch and base | `phase/pre-g9b-maint-a-dxf0-exp`, after the STAGE 1 technical commits `1a9cf1e96`, `d8f8c8efe` and `7864e1ec1` (base `32fdeed11`) |
| Geometric contracts | **Not changed.** No geometric, kernel, import or store contract is amended; `dxf-spline-approximation/v1`, `cedg-reference-store/v1`, `dxf-spline-reference/v1`, `bspline-2d` and the approved export contracts keep their text |
| Status | Documentation only. `selfApproved=false`. The decision D-EXP-1 and its content are fixed by the author; the amendment text was prepared by `MAINT-A-DXF0-EXP` and is **PENDING AUTHOR REVIEW**. The amendment does not approve the increment: acceptance of `MAINT-A-DXF0-EXP` stays subject to its verifications and to the final author review |

## 1. Author decision (verbatim, 2026-11-26)

«APRUEBO la opción Record limits + warning, con las siguientes condiciones. Mantener la
exportación de las definiciones DXF SPLINE sin modificar datos, pesos, nudos, coordenadas ni
parametrización. No normalizar, aproximar ni sustituir geometría silenciosamente. Distinguir tres
niveles de conformidad: DXF estructuralmente válido. REFERENCE_DEFINITION, verificada mediante
relectura exacta con ezdxf. Interoperabilidad con AutoCAD 2026, limitada a los casos
efectivamente comprobados. Registrar como envolvente experimental de interoperabilidad AutoCAD, no
como garantía universal, las condiciones ensayadas: pesos ≥ (10^{-8}), magnitudes de coordenadas ≤
(10^{70}) y amplitudes de tramos ≥ (10^{-8}). Para referencias fuera de esa envolvente, añadir un
aviso no bloqueante en «Revisar…» y en el sidecar. El aviso debe indicar claramente que AutoCAD
puede rechazar la spline o el dibujo completo, bloquearse o modificar significativamente la
geometría. No basta con una advertencia genérica de precisión. Mantener NOT_WRITABLE /
EXPONENT_NOT_PORTABLE conforme a RX-D19. Esta decisión no revoca las prohibiciones de exportación
previamente aprobadas. Aceptar que AutoCAD añada el bit 16 (linear) a una spline cerrada de grado 1
como normalización específica de ese lector, únicamente cuando las comprobaciones demuestren que no
cambia la definición matemática, la condición de cierre ni la evaluación geométrica. No extrapolar
la conformidad a otras versiones de AutoCAD ni afirmar que toda curva dentro de la envolvente
ensayada será admitida correctamente. Mantener la obligación de registrar las pruebas
adversariales fallidas, sus fixtures, versiones, límites y resultados. No convertir resultados
negativos en PASS. AUTORIZO una enmienda normativa focal de cedg-reference-export/v1, ADR 0045 y la
matriz de validación para distinguir las limitaciones documentadas del lector de los defectos del
escritor. La condición de parada del §14 deberá precisarse en consecuencia. La enmienda requiere
su propia trazabilidad y verificación documental; no autoriza modificaciones adicionales de los
contratos geométricos. Una vez incorporada y comprobada la enmienda, el agente puede continuar la
implementación y las verificaciones de EXP dentro del alcance autorizado, sin otra consulta por
estos cuatro casos. La aceptación del incremento seguirá condicionada a sus verificaciones y a la
revisión autoral final.»

## 2. Evidence that triggered the decision

External conformance of `MAINT-A-DXF0-EXP` STAGE 1 (contract §12.1 to §12.3), run on 2026-11-26 on
files written by the product exporter of commit `1a9cf1e96`, with the scripts of
`tools/conformance/dxf-reference-export/` (`d8f8c8efe`, `7864e1ec1`). Raw outputs are kept in the
ignored `artifacts/agent/pre-g9b-maint-a-dxf0-exp-conformance/`.

| Item | Value |
|---|---|
| Readers | AutoCAD Core Console 2026, `ACADVER 25.1`, `VERNUM W.164.0.0 (UNICODE)`; ezdxf 1.4.2 (read-only by `sys.path`), Python 3.13.9 |
| Product runtime of the fixtures | Java 17.0.10 (toolchain 17) |
| Golden fixtures | 18 files pinned by SHA-256 in `geocedg/validation/export/dxf-reference-export/fixtures.sha256` (checked by `PreG9BMaintADxf0ExpConformanceFixturesTest`); 4 352 values |
| Analysis result | `result/conformance-result.json`, SHA-256 `104f0a9bc1218591fbcb055f5718e3c0d6ea9eaea3f8544b7f794aa93afb83e1` |
| ezdxf | every definition value read exactly (0 ulp), auditor clean, maximum geometric deviation `1.8e-16` relative to the largest control-point magnitude |
| AutoCAD, RX-2 golden files | conformant (maximum 1 ulp, geometry ≤ `4.7e-16`, AUDIT clean), except `rx2-degree-1` (`70 = 9` read as `25`, bit 16 added; values, closure and geometry unchanged) |
| AutoCAD, `rx16-sweep-knots` (`a549f06c55b1f69005301826959469eaf6c4f66f7548c04966bd9238fecf09da`) | values within 4 ulp (knot maximum 4 ulp), structure kept; geometric deviation `0.05` at midpoints of spans narrower than about `1e-10` (the evaluation snaps to the knot point) |
| AutoCAD, `rx16-sweep-weights` (`47b90622dc7e6dfee75b19a347bad5d73b2ae15515ea6afc4a30dcad43cd5ac2`) | «Bad spline data … drawing discarded» at the third entity (weights of about `1e-25` to `1e-21`) |
| AutoCAD, `rx16-sweep-coordinates` (`02787fed02a8dbad41c07663e87eb99494bf182f747d64dd036529aaf4f087f6`) and `rx4-extremes` (`15a1b8c8c50bd61fc02560cee3c054219f892d206bf9048276c2a44f86ce9026`) | «Regenerating model.» not completed within the 300 s run limit (coordinates up to about `1e99`) |

Thresholds measured on scratch characterization variants (the golden quarter and closed degree-1
files with only value tokens replaced inside `ENTITIES`; generator `characterization/variants.py`,
SHA-256 `de6dc8d3e642958e03ffab0d2208f9956effbc1abb93db2e0bb212a1a9efce12`; analysis
`characterization/result/conformance-result.json`, SHA-256
`eef413e8a1ad8b06e0b3540d1ace55c549122e4b2f202734430fc8e571e61a22`; 60 s run limit):

| Condition | Passed in AutoCAD (definition, structure, geometry, AUDIT) | Failed in AutoCAD |
|---|---|---|
| Weights of the quarter scaled by `10^k` | `k = -5, -8, 20, 30, 40, 50, 60` | `k = -10, -11, -12, -15, -20`: drawing rejected («Bad spline data») |
| Coordinates of the quarter scaled to `10^k` | `k = 10, 15, 20, 30, 50, 70` | `k = 99`: regeneration not completed in 60 s |
| Interior span width `10^-k` (closed degree 1) | `k = 4, 6, 8` (values and geometry; bit 16 added, item 5) | `k = 10, 12, 14`: geometric deviation `0.944` relative |

| Variant | SHA-256 |
|---|---|
| `weights-1e-8.dxf` | `0feb89adfd4f2b05f0b698ba76363d09b362a461938c06c24a7b63ff9eaf8137` |
| `weights-1e-10.dxf` | `0d06668e48f35288f913f207af66af6f742c48952471d804b86e8d1fae235181` |
| `coord-1e70.dxf` | `e4577b7e970b3bf81556067844f2837f43f8f55e76033b152d949b0d04d5a42c` |
| `coord-1e99.dxf` | `ee1f6457f85c676b9d4f65195137dc4011b1a25550de772b7cd683a74efa32dd` |
| `span-1e-8.dxf` | `5ebde74c533044ebcc0a745c4300271ae57029be5d952f203e055c1b2ebf1a25` |
| `span-1e-10.dxf` | `0d5b0c75816b391e892f2fb6cefe035ba059b8a4cfef603295caa54e7081692b` |

These results are negative results of the AutoCAD reader; they are recorded, not turned into PASS.

## 3. Amended sections

| Document | Sections | Change |
|---|---|---|
| `geocedg/specs/export/dxf-reference-export.md` | status table | new row «Amendment RX-A1» |
| | §10 | new diagnostic `AUTOCAD_ENVELOPE_EXCEEDED` (non-blocking) |
| | §11 | the warning in «Review…», the report and the sidecar |
| | §12.3 item 3 | one added sentence accepting the normalization of §12.4 item 5 under its conditions |
| | §12.4 (new) | three conformance levels; experimental AutoCAD 2026 envelope; writer defects versus documented reader limitations; warning with its required content; RX-D19 unchanged; bit 16; evidence obligations |
| | §13 | new risk X-10 |
| | §14 | the AutoCAD stop limited to fixtures inside the envelope, writer defects added; a paragraph on documented reader limitations |
| | §15 | new decision RX-D20 |
| `docs/adr/0045-separate-dxf-export-of-imported-references.md` | status list | dated amendment note RX-A1 |
| `docs/validation/pre_g9b_maint_a_n2_validation_matrix.md` | status table «Revision» | RX-A1 entry |
| | RX-16 | inside / outside the envelope; reader limitations recorded, never PASS; bit 16 under conditions |
| | RX-20 (new) | the envelope warning |

Every other normative sentence of the three documents is unchanged. RX-19 is unchanged
(`NOT_WRITABLE` / `EXPONENT_NOT_PORTABLE` keeps precedence). No export prohibition approved before
the decision is revoked.

## 4. Recorded interpretations and observations of STAGE 1 (for the author)

Accepted by the coordinator as recorded interpretations, not as normative text:

- an undefined construction counts as absent for every state, including a block that is not
  interpretable (§6.3 read with case 5);
- the kept `EXPONENT_NOT_PORTABLE` diagnostic is recorded only for references excluded by the user
  in the operation, not for a persistent `EXCLUDE` preference;
- the sidecar uses the tokens of §10 as given (states, selections, reasons and diagnostic codes in
  upper case; fidelity `reference_definition`), with the full definition values;
- export-area participation is conservative: a reference is left out only when an exact
  bounding-box or control-polygon hull edge separates it from the closed area;
- recorded deviation: `DxfManifestEncoding` (outside the file list of the operational plan §4.2)
  accepts the schema-version-4 header only together with `external_references`;
- observation, not investigated and not fixed: in a headless test, a second `BSpline` command
  with a literal degree gave the literal the label `b_{1}` and the output `b_{2}`; the tests use
  numeric variables for the degree.
