# PRE-G9B-MAINT INTEROP-CLOSEOUT-R1 — informe consolidado

| Campo | Valor |
|---|---|
| Operación | «GeoCeDG — PRE-G9B-MAINT INTEROP-CLOSEOUT-R1. Resolución de D-INT-1, ratificación de C-4 y enmiendas, y auditoría focal upstream», autorizada por el autor el 2026-11-27 |
| Estado | Documento de evidencia. `selfApproved=false`. No aprueba ningún incremento, enmienda ni puerta; no declara smokes realizados |
| Rama | `closeout/pre-g9b-maint-interop-r1`, worktree `GeoCeDG-wt-maint-interop-closeout-r1`, descendiente de la cabeza documental integrada `17179069b7` |
| Registro de decisiones | [`pre_g9b_maint_interop_author_decisions.md`](pre_g9b_maint_interop_author_decisions.md), entradas AD-4, AD-5 y AD-6 |
| Auditoría upstream | [`pre_g9b_maint_interop_upstream_audit_report.md`](pre_g9b_maint_interop_upstream_audit_report.md) (anexo A) |

## 1. Base y candidato

| Identidad | Commit | Árbol |
|---|---|---|
| Base publicada (`main`, `origin/main` y remoto, comprobados) | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` |
| Candidato integrado verificado previo R | `002bf8881f3100a30527bbc99b67567a14dedcc1` | `a101e0fe2aa4e0f98f85da83161cd79200a9a5e6` |
| Cabeza documental integrada (punto de partida) | `17179069b70efd4db597a496ca9f81ab15869220` | `8e409da23420643d08fb6d6c600b1ebe0e190771` |
| Candidato final de esta operación (congelado y verificado, §11) | `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` |

Comprobaciones previas: la base es ascendiente de R y R de `17179069`; los siete worktrees de
INTEROP estaban limpios; ningún otro proceso Gradle trabajaba sobre esos checkouts. Los ocho
recibos de R (STATIC `verification-b28132f5…`, PHASE RC-S0 `6e149ffd…`, DXF1-S0 `f87d6735…`,
RC `40915395…`, EXP `0e93e1b0…`, DXF1 `28d2beeb…`, A-DXF0 `3d75bf1d…`, INTEGRATION
`20817630…`) se autenticaron: `candidate_commit` y `candidate_tree` iguales a R,
`ACCEPTED/COMPLETE`, y el `result_hash` recalculado con `Get-VerificationResultIdentityHash`
coincide en los ocho. Esos recibos son evidencia de R, no del candidato final.

## 2. Resolución de D-INT-1

La discrepancia era real: el texto aprobado de `dxf-spline-approximation/v1` §10.3 incluía el
atributo duplicado entre los defectos que cargan como `NOT_INTERPRETABLE` «como ya hace
`MAINT-A2`», y el lector `MAINT-A2` lo rechaza (`MALFORMED_CONTRACT`).

Al inspeccionar el lector apareció un caso que la regla A del encargo no resolvía: el contenido
dentro de un bloque `version="1"` (texto o elementos hijos) y un segundo bloque hacen rechazar
el documento (lo fija `MaintA2BSplineContractCodecTest.malformedFamilyElementsFailClosed`), y
la representación de `MAINT-A2` solo conserva los atributos del bloque. Se detuvo la
corrección y se consultó al autor, que eligió el **rechazo seguro** en tres niveles (decisión
AD-4, literal en el registro de decisiones).

Hechos del código en la base que el contrato precisado recoge:

- El analizador heredado no rechaza por sí mismo un atributo duplicado: lo comunica al
  manejador (`DocHandler.recordDuplicateAttribute`) y conserva su política histórica para el
  resto de elementos. Para `<geocedgBSpline>` y su bloque, el lector de familia
  (`BSplineContractXml.CommandReader.duplicateAttribute`) lo convierte en `MALFORMED_CONTRACT`.
- El fallo se propaga como `BSplineContractException`; `MyXMLio` restaura la construcción y la
  apertura nativa de GeoCeDG conserva el documento anterior, su almacén, su archivo y su estado
  guardado, y muestra el diagnóstico tipado existente (`BSpline.LoadError.<código>`, con el
  nombre del archivo).
- Una versión desconocida se rechaza con `UNSUPPORTED_PROVENANCE_VERSION`; un bloque sin
  `version`, con `MALFORMED_CONTRACT`.
- Un único elemento vacío `version="1"` con atributos ausentes, desconocidos, desordenados o
  ilegibles se carga; el analizador DXF1-M lo tipa `NOT_INTERPRETABLE`; la aplicabilidad es
  `NOT_INTERPRETABLE`; el resolvedor de exportación lo trata como `ASSOCIATION_UNRESOLVED`.

Conclusión: el comportamiento existente coincide con el contrato precisado. **No se modificó
código productivo ni el parser XML** por D-INT-1.

## 3. Enmienda de §10.3

Enmienda focal D-INT-1 (texto preparado por el coordinador, **pendiente de revisión autoral**):

- `geocedg/specs/import/dxf-spline-approximation.md`: §10.3 reescrito en tres niveles (buena
  formación XML; validez estructural del elemento de familia; validez semántica de atributos),
  fila AX-D4 de §20 y fila «Amendment D-INT-1» de la cabecera.
- `geocedg/specs/curves/bspline-2d.md` §10.5: la frase sobre bloques mal formados distingue los
  tres niveles; nota en la fila «Amendments» de la cabecera.
- `docs/validation/pre_g9b_maint_a_n2_validation_matrix.md`: AP-9 cubre los tres niveles y las
  versiones desconocida y ausente a través del lector y de la transacción de apertura nativa;
  nota en la fila «Revision».

No se altera ningún otro contrato ni se amplía la recuperación de XML estructuralmente inválido.

## 4. Pruebas focales

Cobertura existente comprobada:

| Nivel | Cobertura previa | Laguna |
|---|---|---|
| 1, atributo duplicado | `MaintA2BSplineContractCodecTest` (elemento de familia); `PreG9BMaintADxf1FamilyProvenanceTest.dInt1…` (bloque, ruta `processXMLString`) | ninguna prueba por la apertura nativa real con almacén vigente |
| 2, hijo y segundo bloque | `MaintA2BSplineContractCodecTest.malformedFamilyElementsFailClosed` | texto dentro del bloque (el caso «text» de esa prueba está en el elemento de familia); apertura nativa |
| 3, atributos | `PreG9BMaintADxf1ProvenanceParserTest` (puro); `PreG9BMaintADxf1ProvenanceApplicabilityTest.ap9…` (documento); `PreG9BMaintADxf0ExpResolverTest.rx5Case8…` (sin asociación) | apertura nativa; desordenado a nivel de documento |
| Versiones | `MaintA2BSplineContractCodecTest.unsupportedProvenanceVersionFailsClosed` y «provenance without version» | apertura nativa |

Prueba focal añadida (solo prueba, sin código productivo):
`source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf1DInt1ProvenanceLevelsTest.java`,
registrada en la selección `pre-g9b-maint-a-dxf1.desktop` y en `docs/upstream/modified-files.yml`.
Usa la apertura nativa real (`AppGeoCeDG.loadFile`) con un documento vigente que tiene tres
referencias importadas y está guardado:

| Método | Comprueba |
|---|---|
| `levelOneDuplicatedAttributesRejectTheDocumentAndKeepThePreviousOne` | `operation` y `version` duplicados: rechazo `MALFORMED_CONTRACT`; mismo snapshot del almacén, misma construcción, mismo archivo, estado guardado, archivo intacto, un diagnóstico tipado que nombra el archivo |
| `levelTwoContentOrASecondBlockRejectsTheDocumentAndKeepsThePreviousOne` | hijo, texto y segundo bloque: igual que arriba |
| `unknownOrAbsentVersionsStillFailClosed` | `version="2"` (`UNSUPPORTED_PROVENANCE_VERSION`) y sin `version` (`MALFORMED_CONTRACT`): igual que arriba |
| `levelThreeAttributeDefectsLoadNotInterpretableAndKeepTheBlock` | desconocido y ausente, desordenado e ilegible: carga, B-spline definida, `NOT_INTERPRETABLE`, aplicabilidad no aplicable, sin procedencia interpretada, ninguna referencia creada, bloque conservado byte a byte al guardar, guardar y reabrir estable |

Ejecución focal de desarrollo en el worktree de cierre (Gradle,
`:desktop:desktop:test --tests …DInt1ProvenanceLevelsTest`): 4 pruebas, 0 fallos. Las dos
primeras ejecuciones fallaron por defectos de la propia prueba (un auxiliar que añade entradas
en lugar de sustituirlas; el texto esperado del diagnóstico, que en una apertura de archivo
nombra el archivo); el comportamiento del producto fue el esperado en todos los casos. La
evidencia canónica es la PHASE DXF1 del §11.

## 5. Ratificación y evidencia de C-4

El autor ratificó la lectura (a) (decisión AD-5): el 50 % se refiere al heap mínimo necesario
para completar el ciclo Open → Save → Reopen en las condiciones ensayadas, no al pico de
ocupación observado con un heap mayor. Evidencia autenticada (AD-1 y el informe RC §11):

| Hecho | Valor |
|---|---|
| Presupuesto | 10 000 referencias, 1 500 000 valores (sin reducir) |
| Peor caso adversarial a 512 MiB | 5/5 ciclos completos, almacén idéntico byte a byte |
| Heap mínimo del peor caso | 464 MiB < mínimo ≤ 480 MiB |
| Ocupación tras compactación | 470,2–472,0 MiB; margen de unos 40 MiB |
| Pico antes de GC con 1 GiB | 748,652 MiB (registrado como evidencia histórica, no como criterio) |
| Conjuntos de evidencia | C-4 `SHA256SUMS.txt` `4f884482…`; C-4b `747b9d1b…` (ignorados por Git, en el worktree RC) |

La aceptación registra expresamente: los corpus ensayados completaron el ciclo con 512 MiB; no
se ha demostrado que el pico sea inferior a 512 MiB cuando la JVM dispone de 1 GiB; no es una
cota universal; el margen del peor caso es estrecho; el resultado depende del JDK (Temurin
25.0.4), del recolector (G1), del corpus y del entorno; no permite afirmar capacidad ilimitada
ni ausencia de riesgo de agotamiento de memoria. `DEBT-INTEROP-TESS-MEM` sigue abierta. C-5
conserva su aceptación independiente (informe RC §5 y §10). C-4 no se repitió: ningún input que
pueda afectarle cambió desde `571cd19c5` (la única edición de fuente de esta operación es un
espacio en un comentario, §12). Los informes RC no se reescriben; la ratificación vive en AD-5.

## 6. Revisión normativa de RX-A1

Texto revisado: `cedg-reference-export/v1` cabecera, §10, §11, §12.3, §12.4, §13 (X-10), §14 y
§15 (RX-D20); ADR 0045. Comprobado frente a D-EXP-1:

| Condición | Resultado |
|---|---|
| La transferencia `SPLINE` preserva los datos | sí: §12.4 punto 4, «written unchanged … no normalization, approximation, rescaling, reparametrization or substitution» |
| `REFERENCE_DEFINITION` intacta | sí: §10, el aviso nunca cambia los datos ni la fidelidad |
| Límites experimentales de AutoCAD, no propiedades matemáticas | sí: «experimental envelope … only, never as a universal guarantee», no extrapolado a otras versiones |
| Avisos informativos y no bloqueantes | sí: §10, §11 y §12.4 punto 4 |
| `EXPONENT_NOT_PORTABLE` bloqueante | sí: «unchanged and takes precedence» |
| Sin modificación ni aproximación silenciosa | sí |
| Conformidad ligada a AutoCAD 2026 y a los fixtures ensayados | sí: §12.3 y §12.4 punto 2 |

Sin conflicto. Observación sin cambio: el texto del aviso de §12.4 está en inglés, como las
cadenas de «Review…» (D2, pendiente del autor).

## 7. Revisión normativa de RX-A2 (AR-1, AR-2)

Comprobado frente a la decisión RX-A2 y a AD-5:

| Condición | Resultado |
|---|---|
| C1 = separación absoluta entre extremos `≥ 1.0E-8` | el texto ya decía «C1 is therefore an absolute distance», pero rotulaba ambas condiciones como «relative» (§10, §12.4, ADR 0045) |
| Constancia de que los criterios relativos se investigaron y no discriminaron | faltaba de forma expresa |
| C1 no es criterio universal de cierre | faltaba de forma expresa |
| C2 `Δu ≥ 10^-2 · M_u`, `M_u = max(|u_i|, |u_{i+1}|)` exacta | sí, igual en especificación y registro RX-A2 |
| Falso positivo 2/50 registrado | en el registro RX-A2 y el informe EXP; faltaba en el contrato |
| 228 conformes no extrapolados | sí («not a claim that every curve inside it is admitted») |
| 31 no conformes como evidencia negativa | sí en el registro RX-A2; §14 conserva los dos barridos como evidencia negativa |
| Tolerancia `1e-12` no relajada | sí: registro RX-A2 «Geometric contracts: Not changed» y §12.3 sin cambio |
| Aviso que distingue cierre inferido y desviación geométrica | sí: `CLOSURE_GAP_BELOW_ENVELOPE` y `RELATIVE_SPAN_BELOW_ENVELOPE`, cada uno con su riesgo |

Precisión focal aplicada (AD-5, texto pendiente de revisión autoral): fila «Precision AR-1/AR-2»
de la cabecera; frase en §10; párrafo en §12.4 punto 2; estado de RX-D21; frase en ADR 0045.
No cambia ningún umbral, diagnóstico, aviso ni contrato geométrico.

## 8. Revisión normativa de AX-D6

El texto de §8 y §20 coincide con AD-3: `q` 1–7 con 3 por defecto; `N_A ≤ 128`;
`ρ_rank = 2^-40`; `R_MAX = 16`; `STAG = 3`; `W_EVAL_MAX = 10^7`; `K_FIT = 2q + 2`,
`K_REF = 4q + 4`, `K_VER = 8q + 8`; `ε_floor = 2^-40 · S · max(1, w_max / w_min)` sin cambio;
propuesta `max(10^-5 · D, 2 · ε_floor)`, visible, editable, en unidades del modelo, nunca
silenciosa ni cota certificada; éxito con `residualMax ≤ ε` y `errorEstimate ≤ ε`;
`VERIFICATION_NOT_PASSED` tipado; `SAMPLE_RESIDUAL` y `ESTIMATED` siguen diferenciadas (§6);
la cota certificada sigue en `MAINT-A-DXF1b` (§7), cuyas constantes no se fijan. El código
coincide (`BSplineParamLsqConstants.V1`: `1.0E-5`, `2.0`, `0x1.0p-40`, 16, 3, `10_000_000L`,
3, 128). Observación menor sin cambio: el párrafo previo «All constants are
`PENDING_VALIDATION_IN_MAINT_A_DXF1`» se conservó como texto histórico y queda superado por el
párrafo de la enmienda.

## 9. Auditoría independiente upstream

Un subagente sin responsabilidad en la implementación auditó en solo lectura `Construction`,
`MyXMLioJre`, `AppD`, `GgbAPID`, `AppConfigGeoCeDG`, `GeoCeDGStatusBar` y
`DxfManifestEncoding` (informe completo en el anexo A; copia literal del original de la sesión,
SHA-256 `dc837811f33288f1309b539e647c375fb855b5964923585489f181d22d4ee1bf`). El coordinador
verificó en el código los hallazgos demostrados antes de usarlos.

| Fichero | Veredicto de la auditoría |
|---|---|
| `Construction.java` (+ `BSplineProvenancePreservation`) | ACEPTABLE CON OBSERVACIONES |
| `MyXMLioJre.java` | ACEPTABLE CON OBSERVACIONES |
| `AppD.java` | ACEPTABLE CON OBSERVACIONES |
| `GgbAPID.java` | ACEPTABLE |
| `AppConfigGeoCeDG.java` | ACEPTABLE |
| `GeoCeDGStatusBar.java` | ACEPTABLE |
| `DxfManifestEncoding.java` | ACEPTABLE |

Gancho KD-1: correcto, acotado y mínimo. Solo actúa tras admitirse el reemplazo; decide por el
identificador de contrato de ambos `AlgoBSpline`; escribe solo el contrato persistido del nuevo
algoritmo; no cambia el criterio de reemplazo ni otros algoritmos, ni añade dependencias; el
rollback existente restaura el bloque si el reemplazo falla. Las alternativas (lógica en la
familia, en el proveedor de redefinición o en `MyXMLHandler`) añadirían acoplamiento sin
beneficio contractual.

## 10. Defectos encontrados, por gravedad

| Id | Clase | Gravedad | Hallazgo | Tratamiento |
|---|---|---|---|---|
| C-1 | D (contrato) | material para el cierre | el gancho de `Construction` contradecía `dxf-spline-approximation/v1` §13.1, §18 y AX-D13 | decisión AD-6 «Conservar y enmendar»: enmienda KD-1 de §13.1, §18 y AX-D13 (texto pendiente de revisión autoral); sin cambio de código |
| A-1 | B + riesgo C | menor | Classic conserva los bytes opacos ante un `setXML` API con XML idéntico, contra §7.2 (se conservan referencias, nunca se pierden) | decisión AD-6 «Registrar como deuda»: `DEBT-INTEROP-CLASSIC-API-SAME-XML` |
| M-1 | C (cosmético) | menor | `MyXMLioJre.java:588` perdió un espacio final en un Javadoc ajeno (AGENTS §3.1) | decisión AD-6 «Restaurar el espacio»: línea devuelta a su contenido de la base |
| C-2 | B | menor | la cláusula DXF1 de `Construction.java` en `modified-files.yml` no tenía puntero `Authority:` | corregido: puntero a §13.1, enmienda KD-1. El campo `authority` de la entrada (documento de 1.2.0) se conserva, como en las entradas compartidas anteriores |
| A-4 | B | menor | `cedg-reference-store/v1` §7.2 dice «The change stays in `MyXMLioJre`», pero Classic descarta también en `AppD` (`runApiDocumentReplacement` y la ruta New); la desviación D1 del informe RC no lo cita | registrado aquí; corregir §7.2 requiere una enmienda que este encargo no autoriza (condición de cierre, §15) |
| D-INT-2 | — | resuelto | contenido dentro del bloque y segundo bloque, no cubiertos por la regla A | decisión AD-4 (nivel 2) |

Riesgos hipotéticos de la auditoría, sin defecto demostrado: C-3 (sobrescritura de un bloque que
el nuevo BSpline ya tuviera; ninguna ruta lo produce), M-2, M-3, M-4 (desbordamiento `int` en
`DxfReferenceStoreCodec.fill` con presupuestos administrativos por encima de unos 2 GiB), A-2
(`quietNativeFailure` ignorado si falla la captura), A-3 (sin restauración ante un `Error` que no
sea `MyError`, como falta de memoria). Lagunas de cobertura señaladas: reemplazo de un BSpline con
dependientes (reconstrucción XML), ruta recolectada, Undo/Redo del reemplazo, bloque
`NOT_INTERPRETABLE` a través de un reemplazo; en Classic, descarte API, `openURL` y rutas Base64
con almacén. Quedan como observaciones para el autor; no se añadieron pruebas fuera de D-INT-1.

## 11. Verificaciones y recibos del candidato exacto

Commits de la operación sobre `17179069`:

| Commit | Árbol | Contenido |
|---|---|---|
| `8d340194225c1bd88b6d918c844a6acfe167b8b0` | `1f88fd93eaccda81a72df798ccc8bffdf993fc7a` | enmiendas, registros, auditoría, prueba focal, M-1, registro de la prueba en la selección |
| `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` | **candidato final**: inventario JUnit y pin del registro regenerados |
| descendiente documental | — | este §11 (solo documentación) |

Inventario regenerado con los productores oficiales
(`tools/agent/checks/gradle-test-evidence-producer.ps1`, en el commit limpio `8d340194`) y
`tools/agent/update-verification-junit-inventory.ps1`:

| Evidencia | Resultado | SHA-256 de la evidencia |
|---|---|---|
| `discovery.shared` (dry run) | `COMPLETED`; identidades sin cambio | `8df0cfa943ab12bbe145370c2791e4369f7e5f3bc5186c6fd3dca92d4460fecf` |
| `discovery.desktop` (dry run) | `COMPLETED`; 2 714 → 2 718 identidades | `20a2f7f59abb05fc550a17086427833594f72b3cce3ab69c143dc8ab16ceae22` |
| `pre-g9b-maint-a-dxf1.desktop` (ejecutada) | `COMPLETED`, salida 0; 75 → 79 identidades (`4015c8db…`) | `c9e800996acbacb859872c8ce636e21083e6e4f5fd9e7e4b16de83283e23f666` |

`8d340194` se añadió como identidad de entrada de las dos selecciones actualizadas (precedente
DXF1). Pin del inventario en el registro: `90a43b07…` → `1f0c0d1768e06f2f4ecc42191dd4ed3e21f6757b2cc5327fbd94f388934570de`
(método validado reproduciendo el pin anterior desde el blob de `17179069`). Ninguna selección
de PHASE ni de INTEGRATION con comodines absorbe la clase nueva; `final.desktop` no se refresca
(deuda CU2) y solo lo ejecuta `FINAL`, no autorizado.

Verificaciones canónicas sobre el candidato final, worktree limpio, `git diff --check 9547ed7979bb HEAD`
sin salida (código 0). Cada recibo tiene `candidate_commit` `4d5d1cef…` y `candidate_tree`
`214e273f…`, y su `result_hash` recalculado coincide:

| Perfil | Ejecución | Veredicto | Pruebas | Registro |
|---|---|---|---|---|
| `STATIC` | `verification-0c2940a4515f46998843167291b4165d` | `ACCEPTED` / `COMPLETE` (3/3) | — | `artifacts/agent/pre-g9b-maint-interop-r1-static-4d5d1cef` |
| `PHASE PRE-G9B-MAINT-A-DXF1` | `verification-452e55ef16ab475da2ca6ddb840c64ba` | `ACCEPTED` / `COMPLETE` (6/6) | shared 106; Desktop 79 (incluidas las 4 de D-INT-1); 0 fallos | `artifacts/agent/pre-g9b-maint-interop-r1-phase-dxf1-4d5d1cef` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC` | `verification-6e141cc343054581ac3bc061176425e6` | `ACCEPTED` / `COMPLETE` (6/6) | shared 45; Desktop 235; 0 fallos | `artifacts/agent/pre-g9b-maint-interop-r1-phase-rc-4d5d1cef` |
| `INTEGRATION` | `verification-338b28a62a0041b9b3f959e573def5b7` | `ACCEPTED` / `COMPLETE` (18/18) | `core.shared` 453; `core.desktop` 126; 0 fallos | `artifacts/agent/pre-g9b-maint-interop-r1-integration-4d5d1cef` |

Diagnósticos: solo los permanentes (`diagnostic.governance` FINDING y
`diagnostic.historical-consistency` UNAVAILABLE); `repository.whitespace-diagnostic`, estilo,
documentación y estructura de guías, CLEAR. `FINAL` no se ejecutó.

Clase aplicada: PHASE DXF1 por la prueba nueva de su selección; PHASE RC porque se tocó un
fuente de su perímetro (M-1, un espacio en un comentario); INTEGRATION por el cambio de
fuente e inventario; STATIC por las enmiendas. Las PHASE de RC-S0, DXF1-S0, EXP y A-DXF0 no se
repitieron: ningún fuente, prueba ni selección suya cambió; sus resultados sobre R siguen siendo
evidencia de R y no se atribuyen al candidato final.

## Estado de salida

```text
PRE-G9B-MAINT INTEROP — AUTHOR-SMOKE-READY CANDIDATE — PENDING AUTHOR REVIEW
CANDIDATE = 4d5d1cefbcfa3265cc261437d293adbc0410466d (tree 214e273f77f38a68e8f9d09c2d502690280e0e5b)
AUTHOR_SMOKES = NOT RUN
AUTHOR_DECISION (closeout) = NOT RECORDED
```

D-INT-1 resuelto (AD-4), C-4 y enmiendas revisadas (AD-5), auditoría upstream completada con sus
hallazgos demostrados resueltos por decisión autoral (AD-6) o registrados (A-4).

## 12. Alcance y modificaciones upstream

Cambios de esta operación respecto de `17179069`:

| Fichero | Naturaleza |
|---|---|
| `geocedg/specs/import/dxf-spline-approximation.md` | enmiendas D-INT-1 (§10.3, AX-D4) y KD-1 (§13.1, §18, AX-D13), cabecera |
| `geocedg/specs/curves/bspline-2d.md` | precisión D-INT-1 de §10.5, cabecera |
| `geocedg/specs/export/dxf-reference-export.md`, `docs/adr/0045-…` | precisión AR-1/AR-2 |
| `docs/validation/pre_g9b_maint_a_n2_validation_matrix.md` | AP-9 |
| `docs/validation/pre_g9b_maint_interop_author_decisions.md` | AD-4, AD-5, AD-6, deuda nueva |
| `docs/validation/pre_g9b_maint_interop_closeout_r1_report.md`, `…_upstream_audit_report.md` | nuevos |
| `docs/upstream/modified-files.yml` | prueba nueva registrada; puntero `Authority:` de `Construction.java` |
| `source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf1DInt1ProvenanceLevelsTest.java` | prueba focal nueva |
| `source/shared/common-jre/src/main/java/org/geogebra/common/jre/io/MyXMLioJre.java` | un espacio restaurado en un comentario (M-1): el diff upstream respecto de la base baja de +96/−2 a +95/−1 |
| `geocedg/specs/operations/verification-junit-inventory.json`, `verification-registry.json` | selección DXF1 Desktop y su pin, regenerados con los productores oficiales |

Modificaciones upstream del candidato respecto de la base: las cuatro de R (`AppD`, `GgbAPID`,
`MyXMLioJre`, `Construction`), con `MyXMLioJre` reducido en una línea. No se modificaron
`AGENTS.md`, `CLAUDE.md`, `.github/prompts/**`, `ai-shell/prompts/**`, el parser XML, la
teselación, Undo, la identidad ni ningún algoritmo geométrico.

## 13. Deudas y limitaciones

| Deuda o limitación | Estado |
|---|---|
| `DEBT-INTEROP-TESS-MEM` | abierta; sin cambio |
| `DEBT-INTEROP-CLASSIC-API-SAME-XML` | nueva (AD-6); sin implementar |
| `final.desktop` no refrescable (`PreG9BCu2AuthorModelConsumerTest`, CU2) | preexistente; INTEGRATION usa las selecciones `core` |
| INFRA_UNIT `infra.static-semantic`, pin de `assets-manifest.yml` | preexistente |
| D2: cadenas de «Review…» y avisos de §12.4 en inglés | pendiente del autor |
| DT-1, DT-2, A-DXF1b, A3, NURBS nativa | fuera de alcance |
| C-4 al 50 % | solo para los corpus y condiciones medidos; margen estrecho |

## 14. Guías de smoke

Guías vigentes, sin cambio:
[RC](pre_g9b_maint_a_dxf0_rc_author_smoke_guide.md),
[EXP](pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md),
[DXF1](pre_g9b_maint_a_dxf1_author_smoke_guide.md). Se revisaron frente al candidato final: esta
operación no cambia ningún comportamiento del producto (solo especificaciones, registros, una
prueba y un espacio en un comentario), y ninguna guía contiene afirmaciones que las enmiendas
D-INT-1, KD-1 o AR-1/AR-2 alteren. Las guías piden «construir el candidato»: debe construirse el
candidato final del §11 desde el worktree `GeoCeDG-wt-maint-interop-closeout-r1`. Ningún smoke
se ha ejecutado ni se declara realizado.

## 15. Condiciones para el cierre autoral

1. Smokes del autor de RC, EXP y DXF1 sobre el candidato final.
2. Revisión autoral de los textos de las enmiendas RX-A1, RX-A2 (con la precisión AR-1/AR-2),
   AX-D6, D-INT-1 y KD-1.
3. Decisión sobre A-4 (frase final de `cedg-reference-store/v1` §7.2) y, si procede, sobre los
   riesgos hipotéticos y lagunas de la auditoría (§10).
4. D2 (idioma de «Review…»).
5. Autorización expresa de cierre y publicación sobre un SHA y un árbol exactos. Esta operación
   no autoriza push, merge de publicación, etiquetas, releases, packaging, `FINAL` ni
   declaraciones `PASS — AUTHOR APPROVED`.
