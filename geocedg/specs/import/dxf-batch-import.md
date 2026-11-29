# Automatic DXF batch import with conversion and optional approximation — `cedg-dxf-batch-import/v1`

| Field | Value |
|---|---|
| Status | **NORMATIVE CANDIDATE — BLOCKED ON DB-25 (DECIDABLE ON THE S0-R3 EVIDENCE)** (revision 6, 2026-11-29). `selfApproved=false`. Nothing here is adopted, approved or authorized. S0-R3 measured every alternative of DB-25; the recommendation is A2 + C (§12). The contract stays blocked on one author choice the evidence cannot make, DB-25b (§12.9): whether the budget of the non-cancellable «Finalizing» phase also covers the worst-case restoration of the prior document — which then excludes construction mode for documents whose own reload exceeds the budget — or only the success path, leaving a failure-path restoration as long as one ordinary Undo of the document. The adoption also needs DB-1, DB-2, DB-17, DB-27 and DB-12 (§20). The contract contradicts the approved `cedg-reference-store/v1` (§0, §7, §13, §16) on purpose, to meet author decision 3; it cannot be implemented before the author adopts it with the amendments of Annex A. The implementing increment `PRE-G9B-MAINT-A-DXF-BATCH` is not authorized |
| Contract identifier | `cedg-dxf-batch-import/v1` |
| Base | `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (tree `83f74bdecd4e1125b4254503a368addb34c93007`): local, unpublished merge of the published `main` `a59f1faf12f900405c64209f719496c33b41dae1` into the DXF-BATCH-N0/S0 candidate `b8d969bab5eafbf88b11efb0e335d4e7eb6b82d7`; the product code is that of `main` |
| Architectural layer | Orchestration outside the geometric kernel (AGENTS §4: «orchestration, batch analysis, validation, or reporting»; «an import/export adapter»): a pure batch model in the importer packages, an additive batch-creation mode of the conversion service, a Desktop controller, and one GeoCeDG-owned Undo companion (§12.6) |
| Decision | [ADR 0046](../../../docs/adr/0046-single-undo-step-for-dxf-batch-import.md) (proposed, revision 6) |
| Companion documents | [S0-R3 characterization report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md); [S0 characterization report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md) (revisions 1 and R2); [validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md); [author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md); [candidate implementation prompt](../../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Contracts it composes | [`dxf-spline-reference/v1`](dxf-spline-reference.md); [`cedg-reference-store/v1`](reference-store.md); [`dxf-spline-approximation/v1`](dxf-spline-approximation.md) with amendments AX-D6, D-INT-1, KD-1; [`bspline-2d/v1`](../curves/bspline-2d.md); interplay with [`cedg-reference-export/v1`](../export/dxf-reference-export.md) |
| Proposed amendments | Annex A (text proposed here; no approved specification is edited by this increment) |
| History | Revision 1 (N0 draft): chunked cancellable creation. Revision 2: one non-cancellable creation block (rejected by the author). Revision 3: eight-step composite transaction after the author's focal resolution (§1.3). Revisions 4–5: S0-R2 evidence; blocked on DB-25 because the exact commit route was timed only for one reference. **Revision 6**: S0-R3 measured every commit route with defined curves at 1 to 2 400 references, on simple, preexisting and control-layout documents; the whole-construction reload of an auxiliary copy (the route of revisions 3–5) is withdrawn (§12.10); the commit creates the prepared constructions directly in the live document inside one event-thread event, bounded by an admission policy and a commit deadline (§12, §15) |
| Evidence | S0: `artifacts/agent/dxf-batch-s0-evidence/` (`SHA256SUMS.txt` `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764` + `SHA256SUMS-addendum.txt` `57f6290930470b3c1338cd0b9f4e0fee4597df8828cec67c3bb986114ce91df3`); S0-R2: `artifacts/agent/dxf-batch-s0-r2-evidence/` (`SHA256SUMS.txt` `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`); **S0-R3**: `artifacts/agent/dxf-batch-s0-r3-evidence/` (manifest and hashes in the [S0-R3 report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md) §20). All figures come from one workstation (24 logical processors, 32 GiB) and a Desktop test JVM (Java 17, G1, explicit heap); «demonstrated» means «observed in the cited probe, on a probe model, at the cited size», never a product guarantee |

## 0. Status and boundary

This contract defines an explicit Desktop procedure that reads one DXF file and, at the user's
choice, either imports its admissible `SPLINE` entities as references only, or imports them as
references **and** creates CeDG constructions from them in one batch: exact conversion where
the existing classification allows it, optional approximation of the others, and the
reference kept where neither applies or the operation fails.

It **composes** existing approved behavior and adds no geometric semantics. The reader, the
admission predicates, the reference record, the store, the conversion criterion, the fitting
method, its constants, its measures, the provenance block and the family are those of the
contracts above, referenced by section and never restated. The batch adds only: the batch
model, its options, its per-entity outcomes and report, its composite document transaction
(atomicity per construction, one Undo step for the whole batch, cancellation with complete
rollback), and its resource policy.

Three entities stay distinct (D-A-N2-1, `dxf-spline-approximation/v1` §0): the reference
(external datum, no CeDG authority), the construction (an ordinary CeDG object with its own
definition, identity and dependencies) and any render or export. The batch never turns a
reference into a `GeoElement`, a DAG node or a dependency of a construction, never turns the
reference store into `Construction` objects, and never associates a reference with a
construction except by the `referenceId` written in the construction's provenance block when
the batch creates it.

The manual procedure (import, then «Convert to B-spline» or «Approximate…» per reference in the
reference manager) stays available and unchanged.

## 1. Governing author input

### 1.1 Decisions of 2026-11-27 (verbatim)

Author instruction «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo A», 2026-11-27, §3. The full
instructions are held by the coordinating session; the excerpts below are verbatim.

> Se desea un procedimiento automático de importación DXF que convierta todas las entidades compatibles y aproxime opcionalmente las no convertibles, manteniendo como referencias las que no puedan aproximarse.
>
> Decisiones para el procedimiento automático:
> 1. Cada construcción individual se crea atómicamente.
> 2. Un fallo individual recuperable no interrumpe las demás conversiones o aproximaciones.
> 3. Toda la importación constituye **un único paso Undo**.
> 4. Redo debe restaurar coherentemente todos los elementos del lote.
> 5. Si el usuario cancela durante el procesamiento, se ejecuta rollback completo al estado anterior a la importación.

### 1.2 Mandatory invariants of the same instruction (§8.1, verbatim)

> **Atomicidad individual:** una conversión o aproximación fallida no deja objetos parciales.
> **Continuación:** un fallo individual recuperable permite seguir con las demás referencias.
> **Undo único:** una importación confirmada se deshace como una sola operación, eliminando las referencias y construcciones incorporadas por ese lote.
> **Redo:** restaura el estado confirmado con identidades y procedencias coherentes; no reconstruye identidades nuevas.
> **Cancelación:** en cualquier punto anterior a la confirmación de la importación, restaura el estado completo anterior.
> **Fallo global:** cualquier problema de integridad, persistencia o confirmación de la transacción produce rollback completo.
> **Estado guardado:** una importación cancelada o revertida no debe alterar indebidamente el estado previo de documento modificado.
> **Separación semántica:** el Undo conjunto no convierte referencias en `GeoElement` ni en entradas del DAG.

### 1.3 Focal resolution of 2026-11-27 (verbatim excerpts, §5, §6, §7)

> No se acepta una interpretación que haga que el lote deje de ser cancelable durante una fase prolongada de creación de construcciones.
> La regla aprobada permanece: Si el usuario cancela durante el procesamiento de la importación, se restaurará íntegramente el estado documental anterior a esa importación.
> La operación deberá seguir permitiendo cancelación mientras se presente al usuario como importación en curso, sin simular finalización ni desactivar prematuramente la cancelación.
>
> 1. Lectura, admisión y clasificación. 2. Preparación de referencias. 3. Cálculo de conversiones y aproximaciones. 4. Preparación de construcciones, identidades y procedencias. 5. Validación global. 6. Confirmación atómica. 7. Un único registro Undo. 8. Publicación del resultado y finalización de la interfaz.
>
> La confirmación deberá tener un punto de linealización explícito y un protocolo definido frente a cancelación concurrente. Una cancelación aceptada antes de la confirmación obliga a rollback completo. Una vez finalizada y confirmada la operación, Undo será el mecanismo para revertir el lote. No introducir una fase no cancelable prolongada bajo el estado «Procesando».
>
> La propuesta normativa deberá establecer el mecanismo por el que una tarea tardía queda impedida de publicar un resultado correspondiente a una transacción cancelada.
>
> La extensión de Undo de R-c debe quedar expresamente delimitada como parte de una transacción documental compuesta. No convertir el almacén de referencias en un conjunto de objetos de `Construction`.
>
> La restauración deberá preservar el estado completo previo, no únicamente XML geométrico y referencias.

The resolution also fixes: prepare outside the active document and publish nothing partial
during preparation (§5.1); no prolonged event-thread block and no success declared before the
document state is stable (§5.3); if a brief commit is not demonstrable, characterize
alternatives, including incremental confirmation with a complete rollback log, and state the
blocker (§5.2); the resource count `N = Σ_i (c_i + 4)` with 40 000 not to be turned into a limit
(§7.2); no global linear complexity claim (§7.3).

### 1.4 Authorization of S0-R3 (2026-11-29, verbatim excerpts)

Author instruction «GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH-S0-R3», 2026-11-29, §2, §8, §10:

> Resolver DB-25 mediante evidencia reproducible sobre la viabilidad, coste y garantías de una importación DXF automática […]
>
> Una cancelación aceptada durante el procesamiento debe restaurar íntegramente el estado documental anterior a la importación.
>
> Una sección crítica no cancelable solo sería admisible si su delimitación y comportamiento cumplen el requisito autoral y no ocultan un procesamiento prolongado detrás de una interfaz bloqueada.
>
> B. Confirmación incremental con rollback total […] Debe garantizarse que los estados parciales no adquieren autoridad documental observable y que la cancelación restaura todo.
>
> C. Política de admisión por recursos […] La política puede complementar A o B, pero no debe sustituir las garantías transaccionales.
>
> Una vez completadas las pruebas, preparar una revisión candidata de: `cedg-dxf-batch-import/v1`. ADR 0046. Informe S0/S0-R3. Matriz de validación. Hoja DB-1 a DB-25 y decisiones adicionales justificadas. Prompt futuro de implementación.

Where this contract needs a choice those texts do not fix, it is an open decision of the
[author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md) (`DB-n`).

## 2. Authority

AGENTS §1 (1, 3, 7, 8, 10), §4, §5, §9, §13, §16, §17. `dxf-spline-reference/v1` §1 to §9,
§14, §15; `cedg-reference-store/v1` §0, §5.3, §6, §7, §7.1, §8, §10; `dxf-spline-approximation/v1`
§3, §4, §5, §6, §8, §9, §10, §12, §13, §14, §15; `bspline-2d/v1` §8.5, §10.5, §12; ADR 0043,
ADR 0044, ADR 0045; INTEROP author decisions AD-1 (C-4, `DEBT-INTEROP-TESS-MEM`), AD-3
(AX-D6), AD-4 (D-INT-1), AD-6 (KD-1). The code at the base remains the authority on itself.

## 3. Code facts at the base

Read on `a494e128` (product code of `main` `a59f1faf`) and confirmed by S0, S0-R2 and S0-R3
(report sections in brackets). They justify the mechanism; they are not a second copy of the
code.

| # | Fact | Consequence |
|---|---|---|
| B1 | `DxfSplineReader.read` returns one `DxfImportReport` (file cause, admitted records in file order, rejected entities with causes); it is pure | step 1 reuses it unchanged |
| B2 | `GeoCeDGDxfReferenceSession.addAll` checks strings and budget of the whole import, mints ids against the **live** ids only, and publishes at once (document modified, no Undo); `install` is a non-throwing swap that does not mark the document modified; the live store is one immutable snapshot [S0 S1, M2, I1] | the batch never calls `addAll`; it prepares a candidate snapshot and publishes it by a swap at the commit; minting also excludes ids retained for Redo (§7) |
| B3 | `DxfConversionOffer.of` classifies `CONVERT` (`POLYNOMIAL`, `RATIONAL_EQUAL_WEIGHTS`), `APPROXIMATE` (initial control points ≤ 128 for some degree) or `NONE`; the service also requires `RuntimeFeatureService.mayCreateLocusV2` [S0 K6; S0-R3 §5] | the batch classification and access rule are these, unchanged |
| B4 | `DxfReferenceConversionService.create` (route R2) builds, per entity and in the live construction: `c` free points labelled by `getIndexLabel("P")`, the knot list, the `BSpline` command (which promotes the inline point list and the degree number and creates the curve through `LocusV2PublicOperations.createBSpline`), then attaches the block, runs the persistence self-check in an isolated `MacroKernel` and calls `kernel.storeUndoInfo()`; it first captures the **whole** construction XML for its own rollback [S0 K4–K7; S0-R3 §3, §4] | the batch uses route R2 unchanged as object recipe, but never the service's per-entity Undo store or live rollback (§12.5) |
| B5 | Desktop Undo stores are asynchronous: one new thread per store, no sequence number; the store body is `synchronized` on the manager and **creates the state (temp-file write) before** it checks the history generation; a stale store deletes its state and returns without adding, pruning, `notifyUnsaved` or `onStoreUndo`; an exception is swallowed but **does** run `onStoreUndo` (in `GeoCeDGUndoManager`: `degraded=true`); `MAX_CAPACITY = 100` [S0-R3 §3.1, `UndoManagerD:86-108`] | a store started by anyone before the commit could land after a rollback (finding B1); one Undo step per entity is impossible beyond 99 entities |
| B5b | The inherited manager also stores **synchronously** through protected members (`createUndoState`, `captureUndoXML`, `maybeStoreUndoCommand`, `pruneStateList`, `notifyUnsaved`, `storeAndNotifyUnsaved`); a GeoCeDG method can store one command synchronously (1 ms on a one-point document; 114 ms at 8 000 objects; 236 ms at 16 000) [S0-R2 h3; S0-R3 §6] | the batch command is stored synchronously: the batch creates no asynchronous task of its own (§12.7) |
| B6 | `GeoCeDGUndoManager` overrides `undo()`/`redo()` and offers `detach()`/`attach()` of the original command objects and cursor; `attach()` does **not** advance the generation and triggers `informListener`, which may mark the document modified (`GeoCeDGExpertSaveState.undoPossible`) [S0-R3 §3.1] | the saved flag is restored after the last history operation of a rollback (§12.7 step 4) |
| B6b | With control layouts and no native template, `UndoManagerD.createUndoState` returns its **private** `ControlLayoutFileState` | the companion is a side table keyed by `UndoCommand`, not an `AppState` subclass (§12.6) |
| B6c | The history generation advances only in `commitUndoBaseline`; Insert File is an existing composite transaction with quiescence check, temporary baseline, own store, splice «prefix + own» and closing baseline before `attach` (`GeoCeDGDocumentInsertion:1736-1777, 2059-2081, 2357-2386`) | the B1 protocol reuses a pattern already in the product (§12.7) |
| B7 | `MyXMLio.processXMLString` (generic route) **rejects any XML carrying a control layout** before mutation (`rejectControlLayoutInGenericXml`, `ControlLayoutException CU8_LAYOUT_CONTEXT`) and resets the document UUID; in append mode a fragment with spatial identity is refused (`GENERIC_MERGE_FORBIDDEN`) and one without it leaves the curve undefined [S0-R3 §3.2, state probe] | no batch route may depend on generic XML replay of the live document (§12.10) |
| B8 | Live creation cost: with the Construction Protocol notified, 50 references took 31.9 s (0.12 s suppressed) [S0-R3 §6]; with it suppressed the per-entity cost still grows with the document: the indexed-label search restarts at 1 on every call (`Construction.buildIndexedLabel`), and every curve publication (`SpatialIdentityRegistry.publishBatch`) rebuilds and serializes all records [S0-R3 §3, §4] | the Protocol notification is suppressed during the commit; the commit cost is bounded by admission and deadline (§15); no complexity claim |
| B9 | `isSaved()` is the saved flag **or** the absence of save-relevant content; inherited Undo/Redo never restore «saved»; `App.setUndoActive(true)` re-initializes the history and marks the document saved [S0 M1, M3, P08; S0-R3 §3.3] | the batch captures and restores the flag itself and uses only `Kernel.setUndoActive` |
| B10 | `DxfConversionSessionReport` keeps the last 100 entries in memory | a batch needs its own report (§14) |
| B11 | Every `BSpline` curve needs its spatial identity published (`AlgoBSpline.isSemanticPublicationReady`); live creation publishes it per curve; reload restores the same tokens (`NATIVE_OR_UNDO_RESTORE`); clipboard import re-mints them; the store is not part of the Undo state [S0-R2 R2.5; S0-R3 §4] | constructions are created in the live document at the commit (§12.5); Redo is exact by reload of the batch state; the store needs the companion (§12.6) |
| B12 | A strict fragment import **silently redefined** a user object created meanwhile with a label the fragment used [S0-R2 h2] | the commit never imports XML elements by label; it creates new objects with labels minted at the commit (§7) |
| B14 | Restoring the construction from an Undo baseline through the **native Undo reader** restores the complete document state, control layout and native point-on-path inputs included [S0-R2 L1–L3; S0-R3 state probe, M08–M11] | complete-state rollback route (§12.8) |
| B15 | Direct creation in the live document of a control-layout document with a native point-on-path chain keeps the preexisting native states, the layout and the selection exact through commit, Undo, Redo and rollback; the batch state is a `NativeFileAppState` [S0-R3 state probe] | the commit route works in the document classes where the whole reload cannot (§12.10) |

## 4. Scope

| Included | Excluded |
|---|---|
| top-level model-space `SPLINE` entities admitted by `dxf-spline-reference/v1` §4 | every other DXF entity (`LINE`, `ARC`, `LWPOLYLINE`, `INSERT` expansion, …): each needs its own contract and author decision |
| mode «references only» and mode «references and constructions» (§6) | a dynamic link between reference and construction; refitting on change; `R-d` |
| exact conversion where `DxfConversionOffer` says `CONVERT` | approximating a convertible reference (AX-D8) |
| optional approximation with the approved method and constants | another method, a certified bound (`MAINT-A-DXF1b`), weights in the result (`MAINT-A-R`), automatic degree change |
| one Undo step for the whole batch; cancellation with complete rollback | a change to inherited or shared Undo classes, `Construction`, `MyXMLio`, `MyXMLHandler`, the kernel, the spatial identity registry or the store schema |
| per-entity outcome, aggregate report, progress, cancel | a persisted batch record or history (D-R1-5) |
| Desktop GeoCeDG product | GeoCeDG Classic, Web, API entry points |

## 5. Batch model — the composite document transaction

### 5.1 The eight steps

A batch is one execution of the procedure on one DXF file for the open document, as **one
composite document transaction** in the eight steps of the author's resolution:

| Step | Where | Effect on the active document | Cancel |
|---|---|---|---|
| 1. Read, admit, classify | worker (pure) | none | yes → discard |
| 2. Prepare references | worker (pure): candidate store snapshot with new ids (§7) | none: the live store is untouched | yes → discard |
| 3. Compute conversions and approximations | worker (pure library) | none | yes → discard (a fit stops within one monitor poll, S0 P04c) |
| 4. Prepare constructions, identities and provenance | worker, in an **auxiliary host** that is never the active document (§12.3): route R2 objects, block, persistence self-check per entity; the prepared result is pure data (`BSplineData`, block attributes, definition digest) | none | yes → discard (8 ms after 120 prepared constructions, S0-R3 M04) |
| 5. Global validation and admission | worker: exact object count, resource policy, budget, blocks, self-checks (§12.4, §15) | none | yes → discard |
| 6. Atomic commit | event thread: `E_cut` then `E_commit` (§5.3, §12.5) | the prepared constructions are created and the candidate store becomes the document state | until the cut-off (§5.3) |
| 7. One Undo record | inside `E_commit`, before its linearization point (§12.5, §12.7) | one Undo command with the batch companion | part of 6 |
| 8. Publish result, finish the interface | event thread, after the state is stable | report shown | — |

Steps 1 to 5 publish **nothing**: no reference enters the live store and no object enters the
live construction. Cancelling during them is a discard and the document is, by construction,
in its complete prior state (S0-R3 M01–M05: `declaredDiff=[]`, `settledDiff=[]`). Only `E_commit`
mutates the document, and a failure inside it before the linearization point is a global
failure with complete rollback (§12.8). After step 8, Undo is the way to revert the batch
(§12.6).

Terminal states: `COMPLETED`; `CANCELLED`; `REFUSED` (global refusal before any mutation,
§11.2); `ROLLED_BACK` (global failure inside `E_commit` before the linearization point, §11.3).
Only `COMPLETED` changes the document. Entity order is file order (the `ordinal` of
`dxf-spline-reference/v1` §9), a processing order, never an identity. In mode `REFERENCES_ONLY`
the batch is the existing import (§6.1).

### 5.2 Superseded notes (history of DB-10 and DB-25)

Revision 2 treated the whole creation in the live document as a non-cancellable block of up to
minutes; the author rejected it on 2026-11-27 (§1.3). Revisions 3–5 prepared in a **copy** of the
live document and committed by **reloading** its whole construction; S0-R3 withdrew that route
(§12.10). The incremental confirmation of the live document by chunks (alternative B) is
characterized and not adopted (§12.10). The 40 000-object figure of an early draft was an
unvalidated linear extrapolation, never a limit (§15).

### 5.3 User-interface state machine, cancellation and transaction token

| UI state | Shown to the user | Cancel | Transition |
|---|---|---|---|
| `PROCESSING` (steps 1–5) | «Importing… step k of 5, n / N entities», counts so far | **enabled** | worker done → `READY_TO_COMMIT` (posted); Cancel → `CANCELLED` at once (nothing was published) |
| `READY_TO_COMMIT` | unchanged («Importing…») | enabled | `E_cut` runs |
| `FINALIZING` (set by `E_cut`) | «Finalizing — cannot be cancelled» (repainted before `E_commit`) | **disabled** | `E_commit` runs |
| `COMPLETED` (step 8) | «Import completed» + report; Undo available | removed | — |
| `CANCELLED` | «Import cancelled; the document is unchanged» | removed | — |
| `ROLLED_BACK` / `REFUSED` | cause, «the document is unchanged» | removed | — |

**Transaction token.** Each batch receives, on the event thread at its start, a new value of a
per-document **transaction generation**. Every event the worker posts (progress, result,
`READY_TO_COMMIT`, `E_cut`, `E_commit`) carries that token; an event whose token is not the current
generation, or whose transaction is already terminal, is discarded without effect. Because
steps 1–5 publish nothing, a Cancel during `PROCESSING` may declare `CANCELLED` at once; a worker
that finishes later cannot publish anything (S0-R3 M12, M14). Evidence scope: M14 shows that the
terminal-state check alone discards the late events of a terminal transaction; M13 shows that
with **neither** guard a cancelled transaction committed later; the token is required for a
controller or a cancel flag reused across transactions, a case not probed separately.

**Cut-off.** `E_cut` is an event-thread event that, in one step, reads the cancel request and
either discards the prepared work (`CANCELLED`) or sets `FINALIZING`, disables Cancel and posts
`E_commit` (same token). Event-thread events are serialized, so a Cancel click is processed
either before `E_cut` (it wins) or after it; one processed during `FINALIZING` or after a
terminal state is answered «The import is finalizing / has finished; use Undo to revert it»
(S0-R3 M05, M06). The non-cancellable phase is therefore **visible as such** and bounded by the
commit budget (§12.9); it never hides behind «Importing…».

**Freshness at `E_commit`.** Before any mutation, `E_commit` re-checks the token and refuses with
`BATCH_DOCUMENT_CHANGED` when any of these differs from the values captured on the event thread
at the start of the batch: the construction XML digest, the Undo history activity counter, the
live store snapshot, the document construction unit (step 1 transforms with it), and the
permission to create Locus V2 objects. This is the rule the probes exercised (S0-R3); the user may
run the batch again. A pending Undo store is handled by the barrier (§12.7 step 1).

**Success** is declared (`COMPLETED`, step 8) only after the linearization point (§12.5), the
store swap, the resumption of every suspension and the view refresh: the document state is
then stable. No intermediate success is shown.

## 6. Options

### 6.1 Mode

| Mode | Behavior |
|---|---|
| `REFERENCES_ONLY` | exactly the existing import of `cedg-reference-store/v1` §7 (row «Import»): admitted records added as a whole, document modified, **no Undo step** (DB-4) |
| `REFERENCES_AND_CONSTRUCTIONS` | the composite transaction of §5; one Undo step even if no construction is created (DB-5; an Undo point is stored regardless of content, S0 U3) |

`REFERENCES_AND_CONSTRUCTIONS` is offered only where the manual operation is offered: the
document has a store and `RuntimeFeatureService.mayCreateLocusV2` holds (B3; S0-P12).

### 6.2 Parameters (editable in the dialog before running)

| Parameter | Default | Rule |
|---|---|---|
| approximation | **off** (DB-19) | when off, `APPROXIMATE` references stay references with outcome `KEPT_APPROXIMATION_DISABLED` |
| degree `q` | 3 | `1..7` (`dxf-spline-approximation/v1` §5.3, §8); the same `q` for every reference; never changed automatically (DB-9) |
| point limit `N_A` | 128 | `q + 1 .. 128` (§8 of that contract) |
| tolerance mode | `RELATIVE` | `RELATIVE` or `ABSOLUTE` (DB-8) |
| relative factor `f` | `10^-5` | finite, `> 0` |
| absolute tolerance `ε_abs` | none (must be typed) | finite, `> 0`, model units of the document |
| hide converted references | off (DB-14) | presentation only: a reference of the batch that receives a construction is admitted with `visible="false"` |

The constants of `bspline-param-lsq-constants/v1` (`ρ_rank`, `R_MAX`, `STAG`, `W_EVAL_MAX`,
`K_FIT`, `K_REF`, `K_VER`, `ε_floor`, and the two terms of the dialog proposal) are not batch
parameters and are never edited. `f` is a **batch parameter distinct from** the frozen proposal
factor of AX-D6 (`10^-5`, `BSplineParamLsqConstants.proposalRelativeFactor()`): its default
equals that factor, so the default reproduces the AX-D6 proposal bit for bit, and editing `f`
changes neither the constant set nor its label.

### 6.3 Effective tolerance per reference

For each reference `r` the batch derives, from its own transformed data and in model units:

- `RELATIVE`: `ε_r = max(f · D_r, 2 · ε_floor,r)`, with `D_r` and `ε_floor,r` exactly as
  `dxf-spline-approximation/v1` §8 defines them (AX-D6), computed by the existing helpers
  `BSplineParamLsq.controlPolygonDiagonal` and `BSplineParamLsq.numericalFloor`; with
  `f = 10^-5` the value is that of `BSplineParamLsq.proposedTolerance` and the floor notice that
  of `floorDecidesProposal` (no second formula). The floor deciding is recorded per reference.
- `ABSOLUTE`: `ε_r = ε_abs`; if `ε_abs < ε_floor,r` the reference fails with
  `TOLERANCE_BELOW_NUMERICAL_FLOOR` and stays a reference.
- If `D_r` gives no finite positive proposal (`RELATIVE`), the reference fails with
  `TOLERANCE_INVALID` and stays a reference.

`ε_r` is written in the construction's provenance block (`tolerance`); the batch never applies a
tolerance the user did not choose, and never presents `ε_r` as a certified bound.

## 7. Identities

| Identity | Minted by | When | Published | Redo |
|---|---|---|---|---|
| reference `id` (`cedg-reference-store/v1` §6, 128 random bits) | the batch orchestration with `DxfReferenceId.mint`, against every id of the live store, of the batch and of the records retained for Redo by a batch companion of the current history (S0 P07) | step 2 | by the store swap inside `E_commit`, after the linearization point | the companion reinserts the **same** ids; never re-minted (§12.6) |
| construction labels | `Construction.getIndexLabel` of the **live** document, as for any creation | inside `E_commit` (§12.5) | when the object is labelled | the batch Undo state holds them; Redo reloads them unchanged |
| spatial identities (`PersistentGeoId`) | `SpatialIdentityRegistry` of the **live** document (its own token source), through the existing `createBSpline` path | inside `E_commit` | by the registry's publication of each curve (not asynchronous) | Undo/Redo restore the same tokens (`NATIVE_OR_UNDO_RESTORE`); tokens of a rolled-back attempt are retired and never reissued |
| provenance `referenceId` | not minted: the reference `id` copied into the block | when the block is attached inside `E_commit` | with the construction | part of the construction XML |
| document UUID | unchanged by the batch | captured at `E_commit` start; restored by the rollback | — | — |
| batch Undo command | the Undo manager (a Java object) | `E_commit`, synchronous store into the temporary history | at the linearization point | it is the command |

Labels and identities minted in the auxiliary host of step 4 are disposable and never enter the
live document. **No identity is inferred** from labels, order, coordinates, data, digests,
handles, layers or proximity: equal data digests produce only the notice
`SAME_DATA_AS_REFERENCE`; a construction relates to a reference only through the block written
by the batch. Entity provenance (handle, layer, ordinal) is reported as provenance, never as
identity.

## 8. Input data

One DXF file read by the existing reader with the existing limits (`dxf-spline-reference/v1`
§4.1), the explicit transformation chosen in the existing dialog (§6 of that contract; identity
by default, no implicit scaling), the document construction unit, the live store, and the
options of §6.

## 9. Entity classification and outcomes

| Outcome | Condition | Document effect when `COMPLETED` |
|---|---|---|
| `NOT_IMPORTED` | rejected by the reader (`dxf-spline-reference/v1` §4.2 to §4.4), with its cause | none |
| `CONVERTED` | offer `CONVERT`, preparation succeeded | reference + construction, `operation="EXACT_CONVERSION"` |
| `APPROXIMATED` | offer `APPROXIMATE`, approximation on, fit and preparation succeeded | reference + construction, `operation="APPROXIMATION"` |
| `KEPT_NOT_CONVERTIBLE` | offer `NONE` | reference only |
| `KEPT_APPROXIMATION_DISABLED` | offer `APPROXIMATE`, approximation off | reference only |
| `KEPT_AFTER_FAILURE` | a per-entity recoverable failure (§11.1), with its typed cause | reference only |

Other entity types are counted by type as in the import report. In mode `REFERENCES_ONLY` the
admitted entities have the outcome `IMPORTED`. In mode `REFERENCES_AND_CONSTRUCTIONS` a file
with **no admitted record** is refused in step 1 (`REFUSED`, `NO_ADMITTED_REFERENCES`, S0 §5).

## 10. Conversion and approximation guarantees

- `CONVERTED` carries exactly the guarantee of `dxf-spline-approximation/v1` §4.3 and §4.4;
  it is offered only where `DxfConversionOffer` says `CONVERT` and is never reported as a fit.
- `APPROXIMATED` carries the method and success rule of §5 and §5.8 of that contract (both
  `residualMax ≤ ε_r` and the held-out `errorEstimate ≤ ε_r`), with `SAMPLE_RESIDUAL` and
  `ESTIMATED` kept distinct and `boundStatus="NOT_COMPUTED"`. **No certified guarantee is
  attributed to an `ESTIMATED` result.**
- No measure is attributed to a reference (`dxf-spline-reference/v1` §14.1).
- Each prepared construction passes the persistence self-check of §12.3 of that contract in
  step 4 and again on the live objects at the commit, where each created curve is also verified
  bit for bit against the prepared data, block and definition digest (§12.5).

## 11. Failure policy

### 11.1 Per-entity recoverable (the entity stays a reference; the batch continues)

Offer `NONE`; every typed cause of `dxf-spline-approximation/v1` §9 except `CANCELLED`
(precondition, numerical and stop causes, `WORK_LIMIT_EXHAUSTED` per entity), and the typed
creation and persistence causes `CONSTRUCTION_REJECTED` and `PERSISTENCE_NOT_EXACT` **raised
during the preparation of that entity in the auxiliary host** (step 4). Because preparation
happens outside the active document, a failed entity leaves nothing in it by construction
(decision 1); its prepared objects are discarded (S0-R3: mixed batches with
`TOLERANCE_NOT_REACHED_POINT_LIMIT` and `NONE` entities kept as references while the others
committed).

### 11.2 Global refusal before any mutation (`REFUSED`)

Reader file causes; `STRING_TOO_LONG` and `STORE_BUDGET_EXCEEDED` for the whole set of admitted
records (no prefix; S0 P05b, P05c); `NO_ADMITTED_REFERENCES`; the resource refusals of §15
(`BATCH_RESOURCE_LIMIT_EXCEEDED`, with the counts and the offer «references only» or a split of
the file); construction mode unavailable (§6.1); a global validation failure of step 5;
`BATCH_DOCUMENT_CHANGED` at `E_commit` (§5.3); `BATCH_STORE_PENDING` when a foreign Undo store is
still pending at the barrier after the bounded wait (§12.7 step 1). The document, store, Undo
history and saved flag are untouched: nothing was published.

### 11.3 Cancellation and global failures

| Cause | When | Effect |
|---|---|---|
| `CANCELLED` | Cancel before the cut-off (§5.3) | discard; complete prior state by construction; never a rollback of published work. The batch Cancel is always global; v1 has no «skip this entity» (DB-21) |
| `BATCH_COMMIT_BUDGET_EXCEEDED` | the creation inside `E_commit` exceeds the commit deadline (§12.9) | §12.8 (complete rollback), then reported like a resource refusal |
| `BATCH_INTEGRITY_FAILED` | a check of the commit (§12.5) fails before the linearization point | §12.8 |
| `BATCH_CONFIRMATION_FAILED` | the Undo record of step 7 cannot be created and verified before the linearization point | §12.7, §12.8 |
| `BATCH_INTERNAL_ERROR` | any unexpected `RuntimeException` or `Error` in step 6, or in step 4 (there it is global, not per-entity `CONSTRUCTION_REJECTED`, DB-24) | step 4: `REFUSED`-like discard; step 6: §12.8 |

A `VirtualMachineError` is not a control path (`cedg-reference-store/v1` §5.3 kind 5): the
resource policy of §15 exists to prevent it; if one occurs the orchestration attempts the
rollback and reports, and no guarantee is claimed.

## 12. Transaction

### 12.1 Principle

The batch is a **composite document transaction**: steps 1 to 5 build, outside the active
document, everything the commit needs — the candidate store snapshot, the prepared and
self-checked construction data with their blocks and digests, the planned Undo companion and
the admission verdict — and step 6 applies it in one event-thread event (`E_commit`) that ends at
an explicit linearization point. The R-c Undo extension (§12.6, Annex A B-RC-1) exists **only**
as part of this transaction: it is created by step 7 and never by any other store operation.

Rejected by the evidence or by the author: composing N manual operations (N Undo steps,
history pruned at 100, references outside Undo, orphan resurrection after cancellation: S0 P01,
P04b', P09); per-entity commits stitched in the history (S0 §6.B); creating the constructions
in the live document as a non-cancellable block without budget (revision 2, rejected by the
author); committing by reloading an auxiliary copy of the whole document (revisions 3–5,
§12.10); incremental confirmation by chunks (alternative B, §12.10).

### 12.2 Steps 1 to 3

Read and classify with the existing reader and offer (B1, B3); build the candidate store
snapshot (live records + the batch's records with new ids, appended in file order, visibility
of §6.2) and check it against the station budget and string limits; compute exact data and fits
with the pure library through `DxfReferenceConversionService.compute` and its monitor. All on a
worker, cancellable, publishing nothing.

### 12.3 Step 4 — preparation in an auxiliary host

The host is a disposable GeoCeDG application without frame, views detached and Undo inactive,
that is **never** the active document; it need not be a copy of the live document (the
prepared result is pure data). Each entity with a prepared result is created in it
**atomically** by route R2 with its provenance block and the persistence self-check of
`dxf-spline-approximation/v1` §12.3; a failure of one entity removes only that entity's objects
from the host (§11.1). The output per entity is: the exact `BSplineData`, the block attributes,
the definition digest and the self-check verdict. The host may be renewed between entities to
keep its size small; its labels and identities are discarded (§7). Its frames, if any, are
disposed with it.

| Fact (S0-R3) | Status |
|---|---|
| the live document is untouched by the preparation | demonstrated (M01–M05, every scale run: `declaredDiff=[]`, `settledDiff=[]`) |
| cancellation latency during preparation | 0–8 ms (M02–M05); at most one entity or one monitor poll inside a fit (S0 P04c) |
| cost of preparation in a host that is a copy of the live document | 0.13 / 0.28 / 0.86 / 3.2 / 12.3 / 50.6 s at 50 / 100 / 200 / 400 / 800 / 1 600 references (`P6`); grows faster than linearly (B4, B8); an empty host behaves as the nearly empty documents measured (no document-size term); renewing the host between entities is an untested inference |
| preparation on a separate thread | observed in every cancellation probe without failure; **not** a thread-safety proof: required test BT-48 |

### 12.4 Step 5 — global validation and admission

Before the cut-off, outside the active document: the exact object count `N_b = Σ_i (c_i + 4)`
(§15.1); the candidate store against the budget; every prepared block and self-check; the
resource admission of §15.2 (predicted commit time and memory). A failure is a refusal:
nothing was published. A whole-document preflight of the archive (S0 P11) is not required:
the commit verifies each created curve and the Undo record serializes the result (§12.5).

### 12.5 Step 6 — `E_cut`, `E_commit` and the linearization point

`E_cut` (§5.3) sets `FINALIZING` and posts `E_commit`. `E_commit` is one event-thread event:

1. **Token and freshness** (§5.3). Otherwise discard or `REFUSED` before any mutation.
2. **Generation barrier** (§12.7 step 1): under the Undo manager's monitor, `isQuiescent()` must
   hold; then `detach()` of the history and a temporary baseline (generation +1). The temporary
   baseline is the **rollback log**: it holds the complete prior state (§12.8).
3. **Suspend**: kernel Undo (`Kernel.setUndoActive(false)`, from the barrier until the batch
   command is stored), Construction Protocol add/remove notifications (B8), event-dispatcher
   listeners and update scripts; capture UUID, current file, saved flag, selection, mode, active
   view, Construction Protocol step and script blocking.
4. **Create** every prepared entity in the live document by route R2 (B4) **without** the
   service's per-entity XML capture, Undo store or live rollback: free points, knot list,
   `BSpline` command, block; labels and spatial identities minted by the live document (§7).
   After each entity, check the commit deadline (§12.9).
5. **Verify** each created curve: defined, `APPLICABLE`, definition digest and data equal to the
   prepared ones bit for bit, block equal to the prepared block, and the persistence self-check
   of `dxf-spline-approximation/v1` §12.3 on the **live** objects (S0-R3: +10–20 % over the
   creation alone). A failure here is unexpected after the preparation passed and is global
   (`BATCH_INTEGRITY_FAILED`, §12.8).
6. **Undo record and linearization point (LP)**: (a) store the batch state **synchronously** as
   one command into the temporary history and verify that the temporary history is exactly
   `[temporary baseline, batch command]`; (a′) under the monitor, re-check `isQuiescent()`
   immediately before the LP and roll back (§12.8) if a store is pending — `attach()` does not
   advance the generation, so a store of the temporary generation still pending at the LP would
   land in the final history (S0-R3 M20: the history grew by 2; M19 with the re-check: complete
   rollback); (b) **LP**, still under the monitor: `attach()` of the original
   Undo prefix (states up to the original cursor) followed by the batch command, cursor at the
   end; if the prefix already holds 100 states, the oldest is pruned as by any new step;
   (c) delete the temporary baseline and the original Redo states and register the companion
   of §12.6. Before (b) any failure goes to §12.8; (c) cannot fail the transaction.
7. **Publish** the candidate store by a non-throwing swap (B2), restore the UUID, mark the
   document modified, resume every suspension, refresh the Construction Protocol and the views.

Then step 8: report and `COMPLETED`. Undo is the way to revert the batch.

**Measured cost of `E_commit`** (S0-R3 §6; median of two or three fresh JVMs; Protocol suppressed;
test host with real views): creation without the commit self-check, on a nearly empty document,
0.12 / 0.27 / 0.66 / 2.0 / 7.1 / 27.0 s for 50 / 100 / 200 / 400 / 800 / 1 600 `P6` references (500
to 16 000 objects); `MIX` 0.18 / 0.45 / 1.25 / 3.7 s for 50 / 100 / 200 / 400 references (916 to
8 160 objects); on a preexisting document of 5 001 objects 0.33 s for 10 references and 2.6 s for
200. With the commit self-check of step 5: 0.14 / 0.80 / 2.3 s for 50 / 200 / 400 `P6` references.
Of this, barrier and temporary baseline 1–153 ms (153 ms with 10 001 prior objects), synchronous
Undo record 8–354 ms (354 ms at 24 000 objects), LP and swap < 1 ms; the probe totals also include
its own state snapshot inside the event (+29 to +177 ms). **End to end** (S0-R3 E2X: step-4 output
of the auxiliary host created again in the live document with the self-check on the live objects):
zero mismatches of data bits, definition digest and contract XML (provenance block included) for
50 / 200 / 800 `P6`, 50 / 200 / 400 `MIX` and 200 references into a document of 5 001 objects;
Undo and Redo restored the prior and the committed construction XML exactly.

### 12.6 The Undo companion and the crossing rule

The companion `BatchStoreDelta` is immutable at step 6: a batch token (in memory, never
persisted) and, for each reference the batch added, its id, its record and its index in the
candidate snapshot. It is held in a side table of `GeoCeDGUndoManager` keyed by the identity of
the batch's `UndoCommand` (not an `AppState` subclass: B6b), independent of the state class
(plain, native or control layout). Entries are disposed by diffing the table against the live
command list in the GeoCeDG overrides that already observe every history change
(`pruneStateList`, `commitUndoBaseline`, `attach`, `undo`, `redo`, store notification), so an
entry never outlives its command (S0 P02 showed a leak otherwise).

| Transition | Rule |
|---|---|
| Undo across the batch command | the construction state of the previous command is loaded by the existing path; **after** it succeeds, the companion's references still in the live store are retained with their current record and index and removed by one non-throwing swap; a reference removed meanwhile by the user is not retained; if the load fails, the store is untouched (S0 P02, P06) |
| Redo across it | **before** loading: refuse, nothing changed (cursor included), when a retained id is in the live store (`BATCH_REDO_ID_CONFLICT`) or the reinsertion would exceed the budget (`STORE_BUDGET_EXCEEDED`) (DB-6; S0 P05d, P07); otherwise load the state and, after it succeeds, reinsert the retained records at their indices, clamped, ascending (DB-7), by one swap; same ids |
| Any other Undo/Redo transition | never touches the store (`cedg-reference-store/v1` §7, unchanged) |
| Failure of a crossing | the GeoCeDG override restores cursor and history itself (B6) and leaves the store untouched |
| Command leaves the history | the companion and its retained ids are dropped |

Undo and Redo mark the document modified as any Undo does and never restore «saved» (B9). Undo
and Redo of the batch reload a whole document state like any other step: their cost is that of
the document (S0-R3: Undo 7–91 ms on a small prior document, 1.8–2.4 s on a prior document of
5 001 objects; Redo ≈ the reload of the resulting document, 0.33 s at 1 000 objects, 3.2–3.6 s at
8 000, 8.4–9.3 s at 16 000). Retained records keep their tessellation alive while their command
exists (`DEBT-INTEROP-TESS-MEM`). The extension creates no `GeoElement`, no DAG entry and no
`Construction` object for any reference.

### 12.7 Undo record and late tasks (finding B1) — normative protocol

**Requirement.** No task may publish, after a cancellation or a rollback has been declared, any
result that belongs to the cancelled or rolled-back transaction: no Undo command, no
`notifyUnsaved()`, no store change, no object. Rollback is declared complete only after every
pending task of the transaction has finished or is unambiguously invalidated (§12.8).

**Protocol** (demonstrated on the product's `GeoCeDGUndoManager` with one probe-only
synchronous store method, S0-R3 M07–M14 and state probe; product-level tests required, §18):

1. **No foreign store absorbed; barrier.** The worker waits, outside the manager's monitor and
   for a bounded time, until `isQuiescent()` holds before posting `READY_TO_COMMIT`. Under the
   monitor, `E_commit` re-checks `isQuiescent()`; if a store is still pending it **refuses before
   any mutation** (`BATCH_STORE_PENDING`; it may defer once by re-posting `E_cut` after the bounded
   wait), so the foreign store lands in the **original** history as a normal step (S0-R3 M07).
   Otherwise, still under the monitor: `detach()` and temporary baseline (generation +1).
2. **No batch-owned asynchronous task; quiescence at the LP.** Kernel Undo stays inactive from
   the barrier until the batch command is stored. The batch command is stored synchronously into
   the temporary history (B5b) and verified; under the monitor `isQuiescent()` is re-checked
   immediately before the splice, and a pending store forces the rollback of step 3 (S0-R3 M19;
   negative control M20 without the re-check: the pending store landed in the final history);
   then the splice (§12.5 step 6, the LP). Worker events carry the transaction token (§5.3).
3. **On any rollback before the LP**, under the monitor: restore the **temporary baseline**
   (the first command of the temporary history, never the current state: a store that landed in
   the temporary history would make the batch state current, S0-R3 M09) through the native Undo
   reader; then a **closing baseline** (generation +1 again); then `attach()` of the original
   command objects and cursor; delete the temporary commands. A store scheduled before the
   closing baseline either landed in the temporary history (discarded with it) or finds a stale
   generation and has no effect (S0-R3 M08a/b; negative control M08c without the closing
   baseline: the cancelled batch resurrected as 85 orphans after a later Undo). Every native load
   re-enables the event-dispatcher listeners (`UndoManagerD.loadUndoInfo`); the orchestration
   suspends them again immediately after the load, until step 4 ends.
4. **Then** restore the store (never changed), UUID, current file, selection, mode, **active
   view** (the native load forces the Graphics view, `UndoManagerD:281`), Construction Protocol
   step, script blocking and the saved **flag** — after the closing baseline and the `attach()`,
   so that no stale `notifyUnsaved()` or `informListener` can follow.
5. The rollback is declared complete only after steps 3 and 4.

**Residual risk (hypothetical, not reproduced).** A stale store whose `createUndoState` throws
runs `onStoreUndo` (B5): no history or construction change, but `degraded=true` until the next
baseline — so later batches and Insert File are refused for the session until then — the Undo
listeners are notified after the rollback was declared, and the document may be marked
«modified». Steps 1 and 2 close the window for stores scheduled before `E_commit` and for the
batch's own store; stores scheduled by code running inside `E_commit` are prevented by the
suspensions of §12.5 step 3 and their renewal after every native load. Required test: BT-51.

### 12.8 Complete rollback (failure inside `E_commit` before the LP)

**Requirement (author §7.1).** Rollback restores the **complete** prior document state:
construction (objects, labels, durable identities, dependencies), control layouts and other
document metadata, native point-on-path inputs, document UUID and current file, saved flag and
save-relevant presentation, session state (layers, active view, mode, selection, step, script
blocking), reference store, Undo history (command objects, cursor, Redo states), and the
absence of pending tasks of the transaction (§12.7).

**Route.** The temporary baseline of the barrier is the rollback log; restoration loads it
through the **native Undo reader** (B14), followed by the closing baseline, the re-attachment
of the original history and the identity, file, session state and saved flag (§12.7 steps 3–5).
Generic XML replay is never used (B7).

| Fact (S0-R3 unless stated) | Status |
|---|---|
| complete state after rollback **for the compared fields** (document and construction XML digests, store identity and entries, UUID, current file, saved flag and `isSaved()`, history by command identity, cursor, pending, `degraded`, selection, mode, objects, curves, orphans), declared and after the store threads were joined and 1 s elapsed | demonstrated: RB, M08a/b, M09, M10, M11, M16 (five-state history with a Redo state), M19, M21, E2D, chunk cancellations; on a saved and on a modified document |
| control layout, native point-on-path inputs, title and selection on a control-layout document | demonstrated (state probe, rollback `diff=[]`, natives exact) |
| persistence after rollback (save, reopen) | demonstrated (M11: construction XML equal, same objects, curves and references) |
| fields **not compared** by the probes: active view (the native load forces the Graphics view), Construction Protocol step, script blocking, kernel and listener flags, archive-entry bytes (`geocedg_references.xml`, macros, global scripts), Undo temp files; other metadata (persisted hidden layers, document units, 3D view, spreadsheet, other `geocedg_*` entries) | **not demonstrated**: restored by §12.7 step 4; required tests BT-36, BT-46 |
| rollback cost | that of reloading the **prior** document: 11–109 ms with a one-object prior document, 1.8–1.9 s with 5 001 prior objects (E2D, Undo), 4.3–4.8 s with 10 001 (Undo) |

If the native restoration fails, the batch enters the Insert File isolation (save a copy, reopen,
close) and reports a serious error; never a silently partial document (DB-22, deduced).

### 12.9 Brevity of the «Finalizing» phase

The design complies with author decision 5 **only if** the non-cancellable phase — from `E_cut`
to the end of `E_commit`, including any rollback inside it — stays brief for every admitted
batch. Its duration is

`T_fin = T_cut + T_fixed(N_0, N_b) + T_create(N_b, n_c, N_0) [+ T_restore(N_0) on failure]`

with `T_fixed` the serializations proportional to the document (freshness digest, temporary
baseline, synchronous Undo record: ≈ 15 µs per object each on this workstation), verification,
the live self-check (+10–20 % of creation) and the refresh; `T_create` the creation (§15.2);
`T_restore` the native reload of the prior document (≈ one ordinary Undo of it: 0.33 s at 1 000
objects, 1.8–1.9 s at 5 001, 4.3–4.8 s at 10 001). None of this is a real-time guarantee (a JVM
gives none). Two mechanisms bound it:

1. **Admission** before any mutation (§15.2): predicted `T_fin` and memory against the budget.
2. **Creation deadline** inside `E_commit`: after each created entity, if the elapsed time
   exceeds the creation allowance, creation stops and the transaction is rolled back completely
   (`BATCH_COMMIT_BUDGET_EXCEEDED`, §11.3). Demonstrated (S0-R3 E2D): with a 1 s allowance, 1 600
   references stopped after 268 entities at 1.006 s and rolled back in 22 ms; on a prior document
   of 5 001 objects the stop came at 1.001 s and the restoration took 1.835 s; the complete prior
   state held in every case (`declaredDiff=[]`, `settledDiff=[]`).

The deadline cannot shorten `T_fixed` or `T_restore`, which grow with the **prior** document. Hence
the author decision **DB-25b** (the evidence measures both options; it cannot choose between
them):

| Option | Budget `T_COMMIT_MAX` covers | Consequence (this workstation) |
|---|---|---|
| **strict** | the whole worst case: `T_cut + T_fixed + T_create + T_restore ≤ T_COMMIT_MAX`; creation allowance = `T_COMMIT_MAX − T̂_cut − T̂_fixed − T̂_restore`; construction mode refused when the allowance is not positive | decision 5 holds for every admitted batch; construction mode unavailable («references only») for documents whose own reload approaches the budget: roughly beyond 2 000–2 500 objects at 1 s, 4 500 at 2 s, 6 500 at 3 s |
| **success path** | `T_cut + T_fixed + T_create ≤ T_COMMIT_MAX`; on an unexpected failure or a deadline stop the restoration adds `T_restore` | every document may use construction mode; on failure the phase lasts up to one ordinary Undo of the prior document (seconds for large documents) |

### 12.10 Alternatives measured and not adopted

| Alternative | Evidence (S0-R3) | Reason |
|---|---|---|
| **A1** prepare in a copy of the live document, commit by reloading its whole construction (revisions 3–5) | exact (curves defined, digests equal) at every size; `E_commit` 0.34 / 0.67 / 1.46 / 3.3 / 8.5 s at 1 000 / 2 000 / 4 000 / 8 000 / 16 000 resulting objects, 26.3 s at 32 640 | **impossible on control-layout documents** (the copy is refused: `CU8_LAYOUT_CONTEXT`, B7); recreates every preexisting object; cost proportional to the **whole** resulting document (2.77 s for 10 references into a document of 5 001 objects, against 0.33 s by direct creation); labels and identities valid only if the live document is unchanged since the copy |
| **B** incremental confirmation in the live document by chunks, Cancel between chunks, rollback from the temporary baseline | chunk blocks 47–668 ms (20–40 entities); cancel at 50 % rolled back completely (`diff=[]`) in 13 ms to 1.9 s; the sum of the chunks equals the single-event creation (2.0 s for 400) | **partial states are observable**: between chunks the canvas draws up to 220 batch curves (views attached) or stays blank and pays a re-add of 1.3 s after the LP (views detached); any event-thread event (repaint, timer, script, listener) runs against a partially mutated document with the history detached; the total work is not reduced |
| **C alone** admission without a transaction | — | not a transaction mechanism; adopted only as complement of A2 (§15) |
| Fragment import of prepared elements | curves undefined (`definedApplicable=0` at 200 and 800 references, control E1F) | not exact (B7, B11) |

## 13. Persistence and provenance

- **No new persisted data.** Each construction carries the provenance block of
  `dxf-spline-approximation/v1` §10 unchanged; each reference is an ordinary record of
  `cedg-reference-store/v1` §5. The document format, store schema and family grammar do not change.
- **No batch history.** No batch id, report or failure is written to the document or the store
  (D-R1-5); the companion lives only in the Undo history, which is not persisted.
- **Save and reopen** (S0 P06; S0-R3 persistence checks at 20 and 200 references): after a
  `COMPLETED` batch, Save writes the store and the constructions; reopening rebuilds the same
  labels, definition digests and `referenceId`s, all curves defined, zero orphans; after Undo of
  the batch, neither. A reopened document starts a new Undo history.
- **Export.** `cedg-reference-export/v1` §6 resolves each reference from `Construction` and the
  store after the batch, its Undo or its Redo; the resolver is unchanged (B-EXP-1).

## 14. Per-entity result and aggregate report

**Per entity:** ordinal, handle and layer (provenance), outcome (§9), typed cause, and when
admitted the reference id and display name; when a construction exists its label, `operation`,
and for an approximation `q`, `N_A`, `ε_r`, `floorDecides`, rounds, control points,
`residualMax` (`SAMPLE_RESIDUAL`), `errorEstimate` (`ESTIMATED`), `boundStatus`; the number of
`-0.0` replaced for a conversion.

**Aggregate:** file provenance and the import report; mode and parameters; counts by outcome
and cause; terminal state and cause; elapsed time per step (informative).

The report is deterministic for fixed input except ids, labels and time; kept **in memory only**
for the last batch (DB-15), shown compact with **Details…**; one summary line goes to the
A-DXF1 session report. Never «certified» for an estimate.

## 15. Resource policy

### 15.1 Object count

`N_b = Σ_i (c_i + 4)`, where `i` ranges over the entities that produce a construction (outcome
`CONVERTED` or `APPROXIMATED`; entities kept as references count 0); `c_i` is the number of
control points of the curve created for `i` — for an exact conversion the number of transformed
control points of the record (`n_i + 1 ≤ 128`), for an approximation the `m + 1 ≤ N_A` of the
fit result (known only at the end of step 3; `N_A` is its upper bound in step 1); the term `4`
counts the other objects route R2 creates per construction: the knot list `K`, the promoted
control-point list, the promoted degree number and the curve. **Verified exactly** by S0-R3 for
every class (polynomial, equal-weight rational, approximated rational with 56–98 points; e.g.
800 `P6` references → 8 000 objects; 20 `MIX` references → 408 objects). The resulting document
size is `N_0 + N_b`, with `N_0` the objects of the live construction.

### 15.2 Admission (complement of the transaction, never a substitute)

Evaluated twice, always **before any mutation**: in step 1 with the upper bound (approximations
counted with `N_A`) to refuse early, and in step 5 with the exact count.

| Quantity | Kind | Rule |
|---|---|---|
| store references and values | **hard, demonstrable** | `cedg-reference-store/v1` §5.3 budget, unchanged |
| file size, entity count | hard | `dxf-spline-reference/v1` §4.1 |
| history capacity | hard | one batch = one Undo step; prefix pruned at 100 like any step |
| predicted `T̂_fin` of §12.9 | **empirical, environment-dependent** | refuse when `T̂_fin` (with the terms the author's DB-25b option includes) exceeds `T_COMMIT_MAX` (DB-27). `T̂_create = k · (a·N_b + b·n_c·N_b + c·n_c·N_0)` (`n_c` = curves of the batch) with coefficients calibrated on the reference workstation (BT-35, BT-55) and a safety factor `k` at least the largest measured/predicted ratio observed out of sample; `T̂_fixed` and `T̂_restore` per object of the prior document, calibrated the same way. S0-R3 example: `a = 0.168 ms`, `b = 8.9·10⁻⁴ ms`, `c = 1.87·10⁻³ ms` fitted on two passes predicted the third, fresh pass within 0.84–1.20 (measured/predicted), including a 2 400-reference extrapolation; the prior documents were all of one composition, so `c` must be re-measured on other compositions. The deadline of §12.9 bounds any misprediction of `T_create` |
| predicted peak memory `M̂` | empirical | refuse when `M̂` exceeds the ceiling (DB-12; proposal: the same reading as C-4, 50 % of the maximum heap). `M̂` models the **transient peak**, not the retained heap: the document retains ≈ 4.5 KiB per object, and a native reload of it (every later Undo or Redo, and the rollback) needs more. The heap-pool peaks depend on the configured heap (G1 defers collection: up to 9× the retained heap with 8 GiB), so the calibrated quantity is the minimum heap at which the operations complete: with a 1 GiB heap every route completed up to 32 000 objects, with reload peaks of 3.6–3.8× the retained heap (§15.3) |

A batch above a limit is refused as a whole (`BATCH_RESOURCE_LIMIT_EXCEEDED`, with the counts, the
predicted figures and the offer «references only» or a split of the file); never a prefix. No
fixed object limit is set by this contract; the 40 000-object figure of an early draft stays
withdrawn.

### 15.3 Measurements (S0-R3, one workstation, test JVM)

See the [S0-R3 report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md)
§6 and §11 for the full tables. Summary for the recommended commit route (direct creation):

| Resulting document | `E_commit` | Redo of the result | Live heap after commit |
|---|---|---|---|
| 1 001 objects (100 `P6`) | 0.27 s | 0.33 s | 29 MiB |
| 2 001 (200 `P6`) | 0.66 s | 0.66 s | 33 MiB |
| 4 001 (400 `P6`) | 2.0 s | 1.4 s | 42 MiB |
| 8 001 (800 `P6`) | 7.1 s | 3.2 s | 60 MiB |
| 16 001 (1 600 `P6`) | 27.0–28.0 s | 8.4 s | 95 MiB |
| 24 001 (2 400 `P6`) | 63.8 s | 16.9 s | 129 MiB |
| 7 001 (200 `P6` into 5 001) | 2.6 s | 2.9 s | 58 MiB |

The document costs about 4.5 KiB of live heap per object; a preparation host that is a full copy
of the live document doubles the document's memory (the S0-R2 out-of-memory at 42 000 objects in
512 MiB). With a 1 GiB heap every route completed up to 32 000 objects (the whole reload with its
copy at the limit). With 8 150 MiB (25 % of the RAM, the product's default ergonomics on this
host) the same cases completed at the same speed. No complexity claim is made: the empirical
log-log slopes of the commit time against the resulting object count rise from 1.3 to 1.9 between
1 000 and 16 000 objects.

## 16. Interface

- **Entry:** the existing «Import DXF reference…» flow gains, after the units and transformation
  dialog, a mode choice with `REFERENCES_ONLY` preselected (DB-13).
- **Dialog:** mode; approximation on/off; `q`; `N_A`; tolerance mode with `f` (showing that
  `10^-5` is the AX-D6 proposal) or `ε_abs`; hide converted references; a preview of counts and
  of the resource policy use. Invalid values are refused in the dialog with the typed cause.
- **Progress:** application-modal, non-blocking for the event thread; the state machine of §5.3:
  Cancel enabled during the whole of `PROCESSING`; «Finalizing — cannot be cancelled» shown
  during the commit; no state is shown as completed before `COMPLETED`.
- **Result:** summary per outcome, **Details…**, **Open reference manager**; a refused Redo shows
  its cause. EN/ES through the existing resources; no novelty flag (DB-16).

## 17. Evidence: demonstrated and pending

Evidence locations and hashes are in the header. «Demonstrated» means observed on a probe model
at the cited size; it is never a product guarantee until the matrix case passes on product code.

| Question | S0-R3 answer | Demonstrated / pending |
|---|---|---|
| exact commit at scale | whole reload: digests equal to the prepared ones from 1 to 2 400 references; direct creation: defined and `APPLICABLE` at every size, and **end to end** (step-4 output vs live objects) zero mismatches of data bits, digest and contract XML for 50–800 `P6`, 50–400 `MIX` and a preexisting document (E2X); Undo restores the prior construction XML, Redo the committed one | demonstrated on the probe model at those sizes; product tests BT-35 |
| commit cost and its terms | tables §12.5, §15.3; Protocol notification dominant when active (B8; one size measured) | measured; no complexity claim |
| cancellation moments of the author's §8 | M01–M06, chunk cancellations | demonstrated |
| late tasks, stale and late transactions | M07–M14, M19–M21 with negative controls M08c, M13 and M20 | demonstrated on the product Undo manager with a probe-only synchronous store method; the token's necessity beyond the terminal-state check not probed (§5.3); residual risk BT-51 |
| non-trivial histories | M16 (rollback with prefix and Redo state), M17 (commit keeps the prefix objects, removes the Redo state), M18 (full history pruned to 100 at the LP) | demonstrated |
| complete state, control layout, native inputs | state probe, RB, M08–M11, M16 | demonstrated for the compared fields (§12.8); active view and other session items restored by §12.7 step 4 but not compared; other metadata pending (BT-36) |
| identities | owners in §7 | labels and tokens minted live: E2L/E2X Undo/Redo XML equality, persistence of `E2L:MIX:200` (same labels, digests, `referenceId`), state probe; token retirement and reference-id Redo (companion) read from code and S0 P02, not re-probed; UUID restored by every rollback (compared field) |
| memory | §15.3; ceilings in the S0-R3 report §11 | measured on the test JVM; product configuration re-measured by BT-35 |
| thread confinement of the preparation | no failure observed | **pending** (BT-48) |
| store companion | S0 P02, S0-R2 S4 (not re-probed in S0-R3) | demonstrated on the S0 prototype; product tests BT-12 to BT-15 |

**Residual risks.** R1 environment dependence of the commit cost and of the memory figures (the
admission model is calibrated, not universal); R5 retained records and tessellations while a
Redo command exists; R6 composition of the companion and the synchronous store with
`NativeFileAppState` and `ControlLayoutFileState`; R7 scripts or listeners reacting during
`E_commit` (suspended; BT-32); R8 thread confinement of the preparation (BT-48); R9 the
preparation time grows faster than linearly (minutes beyond about 1 500 references in a full copy;
cancellable); R10 the stale-store exception path (§12.7, BT-51); R11 every later Undo or Redo of a
large document costs one reload of that document, independently of the batch.

## 18. Tests and smokes

Cases `BT-1` to `BT-57` and the author smoke script `SMK-1` to `SMK-8` of the
[validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md);
the applicable S0, S0-R2 and S0-R3 probes become registered Desktop tests (the negative
regressions — no closing baseline, no stale-event guard, no quiescence re-check at the LP, whole
reload on a control-layout document, fragment import, Protocol notified — stay as tests). Non-regression: A-DXF0, RC, EXP, DXF1, F3,
CU7 and control-layout Undo suites; the manual procedure.

## 19. Stop conditions

Stop and report if the implementation needs: a change to any inherited or shared Undo class
(`UndoManager`, `UndoManagerD`, `DefaultUndoManager`, `UndoCommand`, `FileAppState`,
`ControlLayoutFileState`), the kernel, `Construction`, `MyXMLio`, `MyXMLHandler`, the spatial
identity registry, the store schema, the family or provenance grammar — such a need also requires
a `VERIFICATION_ESCALATION_REQUEST` and an author decision before code (DB-18); references inside
`Construction`, the construction XML or the DAG; an identity inferred from coordinates or data; a
commit that is not exact; a commit whose event-thread block is not bounded by admission and
deadline (§12.9); a commit that reloads the live document through generic XML (§12.10); a
quiescence wait held under the Undo manager's monitor, or a foreign pending store absorbed or
invalidated by the batch; a linearization splice that leaves a failure without its rollback log
or that is not preceded by the quiescence re-check (§12.5 step 6); kernel Undo or listeners active
during `E_commit` outside the points the protocol allows; any batch-owned asynchronous task, or
any worker event without the transaction token (§5.3, §12.7); a rollback that restores the current
state instead of the temporary baseline, or that does not restore the active view and session
state;
a rollback that cannot restore the complete prior state in some document class while
construction mode is offered there (DB-23); a partial publication during steps 1 to 5; a success
declared before the state is stable; a Redo that cannot restore references and constructions
together; a loss of persistence or traceability; a change to the fitting method or its
constants. The contradiction with the approved `cedg-reference-store/v1` is itself a stop
condition until the author adopts Annex A (DB-2).

## 20. Decisions

Open decisions, with options, recommendations and evidence, are in the
[author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md)
(revision 6). DB-10 records the author decision of 2026-11-27. DB-25 carries the S0-R3
recommendation (architecture A2 + C, direct creation in one commit event with admission and
deadline) and the sub-decision **DB-25b** (scope of the «Finalizing» bound, §12.9) that keeps the
contract blocked; DB-27 (`T_COMMIT_MAX`), DB-12 (memory ceiling and model calibration), DB-28
(advice on the resulting document) and DB-29 (deferral on a pending store) are new. None is fixed
by this candidate.

## Annex A — Proposed amendments (text proposed here; not applied)

The approved R-c and Undo texts are not edited until the author adopts this contract and these
amendments (focal resolution §8). The R-c Undo extension is delimited to the composite
transaction of §5 and §12.

**B-RC-1 — new `cedg-reference-store/v1` §7.3:**

> **§7.3 Batch import transaction.** A DXF batch import of `cedg-dxf-batch-import/v1` in mode
> `REFERENCES_AND_CONSTRUCTIONS` is one composite document transaction and is the single exception
> to the rows *Import* and *Undo / Redo* of §7. The transaction prepares the references and the
> constructions without changing the document, and its atomic commit installs the references
> and the constructions together and stores exactly one Undo step of the construction history;
> that step carries an immutable in-memory companion listing, by `id`, the references the batch
> admitted. Undo across that step, after the previous construction state has been loaded
> successfully, removes from the store the listed references still present and retains their
> current records (name, visibility and export preference included); a listed reference removed
> meanwhile by the user is not retained. Redo across that step first refuses, changing nothing,
> when a retained `id` is already in the store or when the store with the retained records would
> exceed the budget of §5.3; otherwise it loads the construction state and reinserts the retained
> records with the same `id`s, never minted again. While a retained record can be redone, its
> `id` counts as in use for minting (§6). The companion is never written to the document, to the
> construction XML, to the clipboard or to the export; it is discarded with its Undo step. Undo
> and Redo of any other step, and every other store operation (import of references only, show,
> hide, rename, remove, preference), stay outside Undo as §7 states. The store never becomes a
> set of `Construction` objects: the companion creates no `GeoElement`, no DAG entry and no
> construction dependency.

| Id | Contract, section | Proposed text |
|---|---|---|
| B-RC-2 | `cedg-reference-store/v1` §0, «… is not part of `Construction`, of its XML, of Undo/Redo …» | «… is not part of `Construction` or of its XML, is not part of Undo/Redo **except for the batch import transaction of §7.3**, …» |
| B-RC-3 | §7, rows «Import» and «Undo / Redo» | append to each: «(exception: §7.3)» |
| B-RC-4 | §6, «redraw on collision at minting» | «redraw on collision at minting, against the ids of the store and the ids retained by §7.3» |
| B-RC-5 | §13, «Unchanged:» list | «… `doParseXML`, **the inherited** Undo managers (`GeoCeDGUndoManager`, GeoCeDG-owned, applies the companion of §7.3), `SpatialIdentityRegistry`, …» |
| B-RC-6 | §16, «a change to `MyXMLHandler`, Undo or spatial identity» | «a change to `MyXMLHandler`, the inherited Undo managers, any Undo behavior of references other than §7.3, or spatial identity» |
| B-ADR44-1 | ADR 0044, decisions 1 and 7, and Consequences, first bullet («… `MyXMLHandler`, `getFullXML`, `doParseXML` and Undo are unchanged») | decisions 1 and 7: add «except the batch import transaction of `cedg-reference-store/v1` §7.3, decided by ADR 0046»; Consequences: «… `doParseXML` and the inherited Undo managers are unchanged; `GeoCeDGUndoManager` (GeoCeDG-owned) carries the batch companion of `cedg-reference-store/v1` §7.3 (ADR 0046)» |
| B-IMP-1 | `dxf-spline-reference/v1` §11, «In every version, import is not a construction step, adds no Undo entry …» | append: «A batch of `cedg-dxf-batch-import/v1` in mode `REFERENCES_AND_CONSTRUCTIONS` is the exception: its references and constructions are committed as one Undo step (`cedg-reference-store/v1` §7.3); the reader itself still mutates nothing.» |
| B-IMP-2 | §17, stop condition «the import would mutate `Construction`, its XML or its Undo history» | «the **reader** would mutate …; the batch commit of `cedg-dxf-batch-import/v1` is governed by that contract» |
| B-AX-1 | `dxf-spline-approximation/v1` §13.1, «Creation is **one Undo step** containing the inputs, the `BSpline` and its block.» | append: «Inside a batch of `cedg-dxf-batch-import/v1`, each construction is first created and self-checked in an auxiliary host outside the active document, then created again in the active document by the same route R2 inside the batch's single commit event, with data, block and definition digest verified bit for bit and the self-check repeated on the live objects; all constructions of the batch share its single Undo step; atomicity, block and self-check are unchanged. The service offers this batch-creation mode additively; the manual operation is unchanged.» |
| B-EXP-1 | `cedg-reference-export/v1` §6.2 item 2 «(store, outside Undo)» and §6.6 | §6.2: «(store, outside Undo except the batch import transaction of `cedg-reference-store/v1` §7.3)»; §6.6 new row: «batch import with constructions; its Undo and Redo — states recomputed; Undo of the batch removes references and constructions together, Redo restores both» |
