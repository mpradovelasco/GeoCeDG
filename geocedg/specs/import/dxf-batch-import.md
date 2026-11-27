# Automatic DXF batch import with conversion and optional approximation — `cedg-dxf-batch-import/v1`

| Field | Value |
|---|---|
| Status | **NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION** (revision 5, 2026-11-27, on the S0-R2 evidence and the independent focal review of `7bbc86615`). `selfApproved=false`. Nothing here is adopted, approved or authorized. Reason for the blocked state (§12.9): the exact commit route (reload of the prepared auxiliary construction) is demonstrated only for one reference and its full `E_commit` was never timed at scale; the scale figures of S0-R2 are lower bounds measured on a document with undefined curves; no batch size is known at which a brief exact commit holds. The contract therefore does **not** claim compliance with author decision 5. The minimal decision is DB-25 (alternatives D-a, D-b, D-c, §12.9; recommended: D-c first). The contract also contradicts the approved `cedg-reference-store/v1` (§0, §7, §13, §16) on purpose, to meet author decision 3; it cannot be implemented before the author adopts it with the amendments of Annex A. The implementing increment `PRE-G9B-MAINT-A-DXF-BATCH` is not authorized |
| Contract identifier | `cedg-dxf-batch-import/v1` |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` (tree `8b8c5a21201b1436883ce32c8b1a019c2e396b33`), documentary descendant of the INTEROP-CLOSEOUT-R1 candidate `4d5d1cef`; neither is approved or published |
| Architectural layer | Orchestration outside the geometric kernel (AGENTS §4: «orchestration, batch analysis, validation, or reporting»; «an import/export adapter»): a pure batch model in the importer packages, a Desktop controller, and one GeoCeDG-owned Undo companion (§12.6) |
| Decision | [ADR 0046](../../../docs/adr/0046-single-undo-step-for-dxf-batch-import.md) (proposed) |
| Companion documents | [S0 characterization report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); [validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md); [author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md); [candidate implementation prompt](../../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Contracts it composes | [`dxf-spline-reference/v1`](dxf-spline-reference.md); [`cedg-reference-store/v1`](reference-store.md); [`dxf-spline-approximation/v1`](dxf-spline-approximation.md) with amendments AX-D6, D-INT-1, KD-1; [`bspline-2d/v1`](../curves/bspline-2d.md); interplay with [`cedg-reference-export/v1`](../export/dxf-reference-export.md) |
| Proposed amendments | Annex A (text proposed here; no approved specification is edited by this increment) |
| History | Revision 1 (N0 draft): chunked cancellable creation. Revision 2 (after S0 and the independent review of `3529ce965`): one non-cancellable creation block (former option A of DB-10). Revision 3: eight-step composite transaction after the author's focal resolution (§1.3); superseded note in §5.2. Revision 4: S0-R2 evidence integrated (§12, §15, §17); state set to blocked |
| Evidence | S0: `artifacts/agent/dxf-batch-s0-evidence/` (21 files, `SHA256SUMS.txt` SHA-256 `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`, unchanged; plus `SHA256SUMS-addendum.txt`, SHA-256 `57f6290930470b3c1338cd0b9f4e0fee4597df8828cec67c3bb986114ce91df3`, listing the build-cleanup log `logs/cleanup-compile.log` that the manifest omitted); S0-R2: `artifacts/agent/dxf-batch-s0-r2-evidence/` (30 files, `SHA256SUMS.txt` SHA-256 `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`); both ignored by Git in the worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`. All figures are from one workstation and a Desktop test JVM with a 512 MiB maximum heap; «demonstrated» means «observed in the cited probe, on a probe model, at the cited size», never a product guarantee |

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
(§7.2); no global linear complexity claim (§7.3). Where this contract needs a choice those texts
do not fix, it is an open decision of the [author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md) (`DB-n`).

## 2. Authority

AGENTS §1 (1, 3, 7, 8, 10), §4, §5, §9, §13, §16, §17. `dxf-spline-reference/v1` §1 to §9,
§14, §15; `cedg-reference-store/v1` §0, §5.3, §6, §7, §7.1, §8, §10; `dxf-spline-approximation/v1`
§3, §4, §5, §6, §8, §9, §10, §12, §13, §14, §15; `bspline-2d/v1` §8.5, §10.5, §12; ADR 0043,
ADR 0044, ADR 0045; INTEROP author decisions AD-1 (C-4, `DEBT-INTEROP-TESS-MEM`), AD-3
(AX-D6), AD-4 (D-INT-1), AD-6 (KD-1). The code at the base remains the authority on itself.

## 3. Code facts at the base

Read on `5a14f806e` and confirmed by S0 (report §2, facts in brackets). They justify the
mechanism; they are not a second copy of the code.

| # | Fact | Consequence |
|---|---|---|
| B1 | `DxfSplineReader.read` returns one `DxfImportReport` (file cause, admitted records in file order, rejected entities with causes); it is pure | step 1 reuses it unchanged |
| B2 | `GeoCeDGDxfReferenceSession.addAll` checks strings and budget of the whole import, mints ids against the **live** ids only, and publishes at once (document modified, no Undo); `install` is a non-throwing swap that does not mark the document modified; the live store is one immutable snapshot [S1, M2, I1] | the batch never calls `addAll`; it prepares a candidate snapshot and publishes it by a swap at the commit; minting also excludes ids retained for Redo (§7) |
| B3 | `DxfConversionOffer.of` classifies `CONVERT`, `APPROXIMATE` or `NONE`; the service also requires `RuntimeFeatureService.mayCreateLocusV2` [K6] | the batch classification and access rule are these, unchanged |
| B4 | `DxfReferenceConversionService` reads the reference by id through the `DxfReferenceStoreSnapshotProvider` given to its constructor; `compute` is pure and cancellable before each evaluation; `create` builds route R2 **in the live construction**, attaches the block, self-checks in an isolated `MacroKernel`, calls `kernel.storeUndoInfo()` once per creation; its rollback removes objects in reverse and, if XML differs, reprocesses the captured XML — a failure of that restoration is only logged; its final `catch (RuntimeException)` maps any unexpected exception to `CONSTRUCTION_REJECTED` [K4, K5, K7, T1, C1] | the batch needs an additive mode that prepares the constructions **outside the active document** (§12.3) and never relies on the per-entity live rollback |
| B5 | Desktop Undo stores are asynchronous: `UndoManagerD.storeUndoInfo` starts a thread whose body writes the state, adds the command, prunes Redo, calls `notifyUnsaved()` and swallows its exceptions; `GeoCeDGUndoManager` counts pending stores (`isQuiescent()`, `degraded`); `MAX_CAPACITY = 100` [U2, U4, U9] | an asynchronous store started by the batch could land after a rollback (finding B1); one Undo step per entity is impossible beyond 99 entities |
| B5b | The inherited manager also stores **synchronously** where it chooses to: `commitUndoBaseline` (`synchronized`), and the protected members `createUndoState`, `captureUndoXML`, `maybeStoreUndoCommand`, `pruneStateList`, `notifyUnsaved`, `storeAndNotifyUnsaved`; the asynchronous store body and the baseline are both `synchronized` on the manager | synchronous batch store and serialization of the commit against stale stores (§12.7, B13) |
| B6 | `GeoCeDGUndoManager` overrides `undo()`/`redo()` and offers `detach()`/`attach()` of the original command objects and cursor; its `runOwnedHistoryOperation` restores cursor and history on failure **only when the history contains a native Locus V2 state** (`GeoCeDGUndoManager.java:470-473`) [U7, U8] | the batch's own Undo/Redo handling restores the cursor itself |
| B6b | With control layouts, the inherited `UndoManagerD.createUndoState` returns its **private** `ControlLayoutFileState` (`UndoManagerD.java:112-122`) | the companion is a side table keyed by `UndoCommand`, not an `AppState` subclass (§12.6) |
| B6c | The inherited history generation advances only in `commitUndoBaseline`; a store scheduled for an older generation deletes its state and returns **before any effect** (no add, prune, `notifyUnsaved` or `onStoreUndo`) (`UndoManagerD.java:70-93`, `208-215`); Insert File neutralizes pending stores by `detach()`, a temporary baseline and `attach()` (S0 T3); `attach()` alone does **not** advance the generation [S0-R2 R2.2 S2d] | generation barrier and closing baseline of the B1 protocol (§12.7) |
| B7 | `processXMLString` resets the document UUID even when appending, and rejects any XML carrying a control layout (`MyXMLio.java:218-229`, `436-440`; attribute written by `Construction.java:1595`); reprocessing recreates object instances [T2, I3, S0 P04b] | XML replay is not a rollback route for documents with control layouts and never restores the complete document state by itself (§12.8) |
| B8 | Every `setLabel` notifies the Construction Protocol view, which recomputes the height of **all** rows (about 92 % of the late-decile samples); the existing switch `setNotifyConstructionProtocolViewAboutAddRemoveActive(false)` removes that term (factor ≈ 65 at 100 references), but the per-entity cost still grows with the document (indexed-label generation, the service's whole-construction XML capture per entity, spatial-identity publication, ordered insertion of drawables): the revision-1 «linear» claim is withdrawn [K2, K3, C4; P09, P10, P12; S0-R2 R2.7] | creation cost grows super-linearly; it is done outside the active document (§12.3) |
| B11 | Importing prepared **element fragments** into the live document (strict or non-strict clipboard route, appending `processXMLString`, full reload of the live XML with the fragment added) leaves every `BSpline` curve **undefined** (`NOT_APPLICABLE_UNDEFINED`): the family's `GeoLocusV2` output needs its `geocedgSpatial` identity records, which a fragment does not carry. Reloading the **whole construction of the auxiliary document** (with its `geocedgSpatial` section) gives defined, `APPLICABLE` curves — observed for **one** reference [S0-R2 R2.5, R2-6b, R2-6c] | the only exact commit route known is the whole-construction reload; fragment import is excluded |
| B12 | A strict fragment import **silently redefined** a user object created meanwhile with a label the fragment used [S0-R2 R2.5 h2] | the commit must verify that the live document is unchanged since preparation (§12.5) |
| B13 | A synchronous store of one Undo command is possible in a GeoCeDG method using only inherited `protected` members (`createUndoState`, `maybeStoreUndoCommand`, `pruneStateList`, `notifyUnsaved`): 1 ms, no thread, one command, accounting intact [S0-R2 R2.2 h3, probe prototype installed by reflection] | linearization point (§12.5, §12.7) |
| B14 | Restoring the construction from an Undo baseline through the **native Undo reader** restores the complete document state, control layout and native Locus V2 inputs included; generic `processXMLString` refuses control-layout documents before mutation [S0-R2 R2.4 L1, L2, L3] | complete-state rollback route (§12.8) |
| B9 | `isSaved()` is the saved flag **or** the absence of save-relevant content; inherited Undo/Redo never restore «saved» [M1, M3, P08] | the batch captures and restores the flag itself |
| B10 | `DxfConversionSessionReport` keeps the last 100 entries in memory | a batch needs its own report (§14) |

## 4. Scope

| Included | Excluded |
|---|---|
| top-level model-space `SPLINE` entities admitted by `dxf-spline-reference/v1` §4 | every other DXF entity (`LINE`, `ARC`, `LWPOLYLINE`, `INSERT` expansion, …): each needs its own contract and author decision |
| mode «references only» and mode «references and constructions» (§6) | a dynamic link between reference and construction; refitting on change; `R-d` |
| exact conversion where `DxfConversionOffer` says `CONVERT` | approximating a convertible reference (AX-D8) |
| optional approximation with the approved method and constants | another method, a certified bound (`MAINT-A-DXF1b`), weights in the result (`MAINT-A-R`), automatic degree change |
| one Undo step for the whole batch; cancellation with complete rollback | a change to inherited or shared Undo classes, `Construction`, `MyXMLio`, `MyXMLHandler`, the kernel or the store schema |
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
| 3. Compute conversions and approximations | worker (pure library) | none | yes → discard (a fit stops within one evaluation, S0 P04c) |
| 4. Prepare constructions, identities and provenance | in an **auxiliary document**, a copy of the live one, on a worker (§12.3) | none (S0-R2: `liveUntouched=[]` at every size) | yes → discard (S0-R2: 7 ms at 800 references) |
| 5. Global validation | auxiliary document: exact object count and resource policy, budget, blocks, self-checks, whole-document preflight of the prepared result (§12.4) | none | yes → discard |
| 6. Atomic commit | event thread, one event (§12.5); brief only within the commit budget (§12.9) | the prepared construction and the candidate store become the document state | cut-off at its start (§5.3) |
| 7. One Undo record | inside step 6, before its linearization point (§12.5, §12.7) | one Undo command with the batch companion | part of 6 |
| 8. Publish result, finish the interface | event thread, after the state is stable | report shown | — |

Steps 1 to 5 publish **nothing**: no reference enters the live store and no object enters the
live construction. Cancelling during them is a discard and the document is, by construction,
in its complete prior state (rollback trivially complete). Only step 6 mutates the document,
and a failure inside it is a global failure with complete rollback (§12.8). After step 8, Undo
is the way to revert the batch (§12.6).

Terminal states: `COMPLETED`; `CANCELLED`; `REFUSED` (global refusal before step 6, §11.2);
`ROLLED_BACK` (global failure in step 6, §11.3). Only `COMPLETED` changes the document. Entity
order is file order (the `ordinal` of `dxf-spline-reference/v1` §9), a processing order, never
an identity. In mode `REFERENCES_ONLY` the batch is the existing import (§6.1).

### 5.2 Superseded note (history of DB-10)

Revision 2 of this contract (option A of the former DB-10) treated the whole creation of the
constructions in the live document as a non-cancellable «confirmation» block of up to minutes.
The author rejected it on 2026-11-27 (§1.3). Its design (create in the live document on the
event thread, cancellation only before the block) is withdrawn; its evidence (S0 P02–P12) stays
valid as characterization of the primitives. The 40 000-object figure suggested then was an
unvalidated linear extrapolation from 4 000 measured objects, never a limit (§15).

### 5.3 User-interface state machine and cancellation protocol

| UI state | Shown to the user | Cancel | Transition |
|---|---|---|---|
| `PROCESSING` (steps 1–5) | «Importing… step k of 5, n / N entities», counts so far | **enabled** | worker done → `READY_TO_COMMIT` (posted to the event thread); Cancel → `CANCELLING` |
| `CANCELLING` | «Cancelling…» | disabled (already requested) | worker observed the request and exited, nothing was published → `CANCELLED` |
| `READY_TO_COMMIT` | unchanged («Importing…») | enabled | the commit event `E_commit` runs (below) |
| `COMMITTING` (step 6–7, inside `E_commit`) | not observable: it starts and ends inside one event-thread event | — | success → `COMPLETED`; failure → `ROLLED_BACK` |
| `COMPLETED` (step 8) | «Import completed» + report; Undo available | removed | — |
| `CANCELLED` | «Import cancelled; the document is unchanged» | removed | — |
| `ROLLED_BACK` / `REFUSED` | cause, «the document is unchanged» | removed | — |

**Cancellation protocol.** Cancel sets an atomic request flag and is handled on the event
thread. The **cancel cut-off** is the first action of `E_commit`, an event-thread event that,
in one step, reads the flag and either (a) the flag is set → discards the prepared work →
`CANCELLED`, or (b) sets the state `COMMITTING`, disables Cancel and runs the commit to its end.
Because event-thread events are serialized, every Cancel click is processed either before
`E_commit` (it wins: case a) or after it. A click dispatched after `E_commit` finds the state
`COMPLETED` or `ROLLED_BACK` and is answered «The import has already finished; use Undo to
revert it». This answer is admissible **only** because no repaint happens inside `E_commit`, so
the user never saw a cancellable «Importing…» state that was in fact committing, and only if
`E_commit` stays within the commit budget `T_COMMIT_MAX` (§12.9, DB-25). The worker itself never
mutates the document and never posts `E_commit` after it observed a cancellation.

**Freshness.** `E_commit` aborts before any mutation when the live document, its store or its
Undo history changed since the auxiliary copy was taken (S0-R2 h2: an unchecked commit silently
redefined a user object); the batch is then `REFUSED` with `BATCH_DOCUMENT_CHANGED` and the
user may run it again (re-preparation). This follows from the invariant «Fallo global»
(integrity) and needs no author decision.

**Success** is declared (`COMPLETED`, step 8) only after the linearization point (§12.5) and
after the store swap, the verification of the Undo command, the resumption of every
suspension and the end of the view refresh: the document state is then stable. No
intermediate success is shown. The view refresh after the linearization point is interface
publication, not transaction; Cancel no longer applies to it (Undo does), and it counts in the
commit budget (§12.9).

## 6. Options

### 6.1 Mode

| Mode | Behavior |
|---|---|
| `REFERENCES_ONLY` | exactly the existing import of `cedg-reference-store/v1` §7 (row «Import»): admitted records added as a whole, document modified, **no Undo step** (DB-4) |
| `REFERENCES_AND_CONSTRUCTIONS` | the composite transaction of §5; one Undo step even if no construction is created (DB-5; an Undo point is stored regardless of content, U3) |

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

1. **References** keep the identities of `cedg-reference-store/v1` §6: a new random `id`
   minted in step 2 against every id of the live store, of the batch, and of the records
   retained for Redo by a batch companion of the current history (S0 P07). Never derived from
   coordinates, digests, handles, layers, labels or order; two batches of the same file give
   different ids.
2. **Constructions** are ordinary CeDG objects defined by the existing route R2
   (`dxf-spline-approximation/v1` §12.2). **Who mints their labels and spatial identities is an
   open decision** (DB-25, studied by D-c; S0-R2 R2.9 item 2). Proposal tied to the only exact
   commit route known (B11): they are minted **in the auxiliary document**, by the kernel as for
   any creation, against a copy of the live document taken in step 4, and enter the live
   document unchanged by the reload; they would be valid there only because the commit verifies
   that the live document did not change since (freshness, §5.3, §12.5). Demonstrated for one
   reference only. A fragment route with identity closure that keeps labels does not exist today
   (S0-R2 R2.5). The provenance block names the reference by `referenceId` only.
3. **Redo** restores the confirmed state with the same reference ids and the same construction
   XML (labels, durable identities, blocks); it never mints new ones (S0 P02).
4. **No identity is inferred from data or coordinates**: equal data digests produce only the
   notice `SAME_DATA_AS_REFERENCE`; a construction relates to a reference only through the
   block written at its preparation.
5. Entity provenance (handle, layer, ordinal) is reported as provenance, never as identity.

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
  step 4, and the committed data are verified bit for bit in step 6 (§12.5).

## 11. Failure policy

### 11.1 Per-entity recoverable (the entity stays a reference; the batch continues)

Offer `NONE`; every typed cause of `dxf-spline-approximation/v1` §9 except `CANCELLED`
(precondition, numerical and stop causes, `WORK_LIMIT_EXHAUSTED` per entity), and the typed
creation and persistence causes `CONSTRUCTION_REJECTED` and `PERSISTENCE_NOT_EXACT` **raised
during the preparation of that entity outside the active document** (step 4). Because
preparation happens outside the active document, a failed entity leaves nothing in it by
construction (decision 1); its prepared objects are discarded.

### 11.2 Global refusal before any mutation (`REFUSED`)

Reader file causes; `STRING_TOO_LONG` and `STORE_BUDGET_EXCEEDED` for the whole set of admitted
records (no prefix; S0 P05b, P05c); `NO_ADMITTED_REFERENCES`; `BATCH_OBJECT_LIMIT_EXCEEDED` and
the other resource refusals of §15; construction mode unavailable (§6.1); a global validation
failure of step 5 (`BATCH_PERSISTENCE_FAILED` of the prepared preflight, label conflict);
`BATCH_DOCUMENT_CHANGED` detected at the cut-off. The document, store, Undo history and saved
flag are untouched: nothing was published.

### 11.3 Cancellation and global failures

| Cause | When | Effect |
|---|---|---|
| `CANCELLED` | Cancel before the cut-off (§5.3) | discard; complete prior state by construction; never a rollback of published work. The batch Cancel is always global; v1 has no «skip this entity» (DB-21) |
| `BATCH_INTEGRITY_FAILED` | a check of the commit (§12.5) fails before the linearization point | §12.8 |
| `BATCH_CONFIRMATION_FAILED` | the Undo record of step 7 cannot be created and verified before the linearization point | §12.7, §12.8 |
| `BATCH_INTERNAL_ERROR` | any unexpected `RuntimeException` or `Error` in step 6, or in step 4 (there it is global, not per-entity `CONSTRUCTION_REJECTED`, DB-24) | step 4: `REFUSED`-like discard; step 6: §12.8 |

A `VirtualMachineError` is not a control path (`cedg-reference-store/v1` §5.3 kind 5): the
resource policy of §15 exists to prevent it; if one occurs the orchestration attempts the
rollback and reports, and no guarantee is claimed.

## 12. Transaction

### 12.1 Principle

The batch is a **composite document transaction**: steps 1 to 5 build, outside the active
document, everything the commit needs — the candidate store snapshot, an auxiliary document
holding the live construction plus every prepared construction with its labels, spatial
identities and provenance block, the planned Undo companion and the validation results — and
step 6 applies it in one event-thread event that ends at an explicit linearization point. The R-c Undo extension (§12.6, Annex A B-RC-1) exists **only** as
part of this transaction: it is created by step 7 and never by any other store operation.

Rejected by the evidence or by the author: composing N manual operations (N Undo steps, history
pruned at 100, references outside Undo, orphan resurrection after cancellation: S0 P01, P04b',
P09); per-entity commits stitched in the history (S0 §6.B); creating the constructions in the
live document as a non-cancellable block (former option A of DB-10, rejected by the author).
The Insert File machinery (S0 §6.C) is a candidate for the last-resort restoration only (§12.8).

### 12.2 Steps 1 to 3

Read and classify with the existing reader and offer (B1, B3); build the candidate store
snapshot (live records + the batch's records with new ids, appended in file order, visibility
of §6.2) and check it against the station budget and string limits; compute exact data and fits
with the pure library through `DxfReferenceConversionService.compute` and its monitor. All on a
worker, cancellable, publishing nothing.

### 12.3 Step 4 — constructions prepared in an auxiliary document

The host is an **auxiliary document**: a disposable GeoCeDG application without frame, loaded
with a copy of the live document taken at the start of step 4, views detached and Undo
suspended. Each entity with a prepared result is created in it **atomically** by route R2 through
`DxfReferenceConversionService` fed by the candidate store (B4), with its provenance block and
the persistence self-check of `dxf-spline-approximation/v1` §12.3; a failure of one entity
removes only that entity's objects from the auxiliary document (§11.1). Labels and spatial
identities are minted there (§7). The output is the auxiliary document's **whole construction**,
the only exact commit form known (B11).

| Fact | Status |
|---|---|
| auxiliary preparation leaves the live document untouched | demonstrated at 50, 200, 800 and 2 000 references (S0-R2 R2.3, `liveUntouched=[]`) |
| preparation on a separate thread | observed once without failure (S0-R2 h1, 60 curves); **not** a thread-safety proof: required test BT-48 |
| cancellation latency during preparation | 7 ms at 800 references; at most one entity (≤ 287 ms measured at 2 000) or one fit evaluation |
| cost of preparation | 0.56 s / 1.7 s / 20.4 s / 108.8 s at 50 / 200 / 800 / 2 000 references (6-point splines); grows super-linearly (B8); out of memory at 4 000 references in a 512 MiB JVM |
| exactness of the whole-construction reload in the live document | demonstrated for **one** reference only (S0-R2 R2-6c); at scale **pending** (DB-25 D-c) |

### 12.4 Step 5 — global validation outside the active document

Before the cut-off, in the auxiliary document: the exact object count `N` of §15 against the
resource policy (known only now for approximations); the candidate store against the budget;
every prepared block and self-check; every prepared curve defined and `APPLICABLE`; and a
whole-document preflight of the auxiliary document with the candidate store through the existing
archive preflight without tessellation (DB-11, deduced; 1.2–4.2 s for 10 000 small references
and 400 constructions in S0 P11; not measured at the full budget). A failure is a refusal:
nothing was published. The freshness reference of the live document (Undo history activity
counter, construction XML digest, store identity) is recorded when the auxiliary copy is taken.

### 12.5 Step 6 — atomic commit, cut-off and linearization point

`E_commit` is one event-thread event (§5.3):

1. **Cut-off.** Read the cancel flag; if set → `CANCELLED` (discard). Otherwise set `COMMITTING`,
   disable Cancel.
2. **Freshness.** The live document, its store and its Undo history are those recorded when the
   auxiliary copy was taken; otherwise `REFUSED` `BATCH_DOCUMENT_CHANGED` before any mutation
   (§5.3; S0-R2 h2).
3. **Generation barrier** (B1 protocol, §12.7 step 1). The worker waits for quiescence **before**
   posting `E_commit`, outside the Undo manager's monitor (a pending store needs that monitor to
   finish, `UndoManagerD.doStoreUndoInfo` is `synchronized`); `E_commit` waits for nothing.
   Under the monitor, `E_commit` re-checks `isQuiescent()`; if a store is pending it refuses
   before any mutation (`BATCH_DOCUMENT_CHANGED`: another action is still being recorded), so a
   foreign store is never absorbed or invalidated. Otherwise, still under the monitor: `detach()`
   of the history and temporary baseline (history generation +1). The temporary baseline is the
   **rollback log**: it holds the complete prior state (§12.8).
4. **Apply**: reload the auxiliary document's whole construction into the live document (the
   only exact route known, B11), with the Construction Protocol notification suppressed (B8),
   listeners and update scripts suspended (S0 C4), and the UUID, current file and session state
   kept; verify that every prepared curve is defined and `APPLICABLE` and that its data equal the
   prepared data bit for bit. Exactness at scale is **pending** (§12.3).
5. **Undo record and linearization point (LP)** (§12.7 step 2), in the splice order probed by
   S0-R2 S4: (a) store the batch state as one command **into the temporary history** (after the
   temporary baseline; synchronously, B13, or asynchronously with a wait outside the monitor as
   in S4) and verify that the temporary history is exactly `[temporary baseline, batch command]`;
   the temporary baseline stays in place, so a failure here still has its rollback log;
   (b) **LP**, under the monitor: `attach()` of the original Undo prefix (states up to the
   original cursor) followed by the batch command, cursor at the end; (c) delete the temporary
   baseline and the original Redo states (pruned as by any new step) and register the companion
   of §12.6 for the batch command. Before (b) any failure goes to §12.8; (b) installs the history
   before its best-effort refresh, and (c) cannot fail the transaction.
6. **Publish** the candidate store by a non-throwing reference swap (B2), mark the document
   modified, notify listeners safely, resume every suspension, refresh the views.

Then step 8: report and `COMPLETED` (§5.3). Undo is the way to revert the batch.

**Cost of `E_commit`: not measured for the exact route.** The S0-R2 figures labelled «≈ Redo»
(0.23 / 0.89 / 5.5 / 20.5 s at 525 / 2 100 / 8 400 / 21 000 objects) reload the state stored
after the **fragment** import, in which every curve is undefined (`digestMismatch = n` at every
size in `R2-commit-time.txt`; B11). They are only a **lower bound** measured on a document with
undefined curves. They also omit steps of `E_commit` never timed at scale: the temporary
baseline (`prepareUndoBaseline` serializes the prior document), the freshness digest, the Undo
record at batch size (the «≈ 1 ms» synchronous store of h3 was on a one-point document; the
asynchronous store took 252 ms at 2 000 references) and the view refresh. The full `E_commit` of
the exact route at scale is the first measurement of D-c (§12.9).

### 12.6 The Undo companion and the crossing rule

The companion `BatchStoreDelta` is immutable at step 6: a batch token (in memory, never
persisted) and, for each reference the batch added, its id, its record and its index in the
candidate snapshot. It is held in a side table of `GeoCeDGUndoManager` keyed by the identity of
the batch's `UndoCommand` (not an `AppState` subclass: B6b), independent of the state class
(plain, native Locus V2 or control layout). Entries are disposed by diffing the table against
the live command list in the GeoCeDG overrides that already observe every history change
(`pruneStateList`, `commitUndoBaseline`, `attach`, `undo`, `redo`, store notification), so an
entry never outlives its command (S0 P02 showed a leak otherwise).

| Transition | Rule |
|---|---|
| Undo across the batch command | the construction state of the previous command is loaded by the existing path; **after** it succeeds, the companion's references still in the live store are retained with their current record and index and removed by one non-throwing swap; a reference removed meanwhile by the user is not retained; if the load fails, the store is untouched (S0 P02, P06) |
| Redo across it | **before** loading: refuse, nothing changed (cursor included), when a retained id is in the live store (`BATCH_REDO_ID_CONFLICT`) or the reinsertion would exceed the budget (`STORE_BUDGET_EXCEEDED`) (DB-6; S0 P05d, P07); otherwise load the state and, after it succeeds, reinsert the retained records at their indices, clamped, ascending (DB-7), by one swap; same ids |
| Any other Undo/Redo transition | never touches the store (`cedg-reference-store/v1` §7, unchanged) |
| Failure of a crossing | the GeoCeDG override restores cursor and history itself (B6) and leaves the store untouched |
| Command leaves the history | the companion and its retained ids are dropped |

Undo and Redo mark the document modified as any Undo does and never restore «saved» (B9).
Measured on the S0 prototypes: Undo 10–63 ms and Redo 0.23–20.5 s from 50 to 2 000 references
(S0-R2 R2.6, on states with undefined curves: lower bounds); Undo and Redo of a committed batch
exact in a small document with a control layout and native Locus V2 state (S0-R2 L3). Retained
records keep their tessellation alive while their command exists (`DEBT-INTEROP-TESS-MEM`).
The extension creates no `GeoElement`, no DAG entry and no `Construction` object for any
reference.

### 12.7 Undo record and late asynchronous tasks (finding B1) — proposed normative protocol

**Requirement.** No asynchronous task may publish, after a cancellation or a rollback has been
declared, any result that belongs to the cancelled or rolled-back transaction: no Undo command,
no `notifyUnsaved()`, no store change, no object. Rollback is declared complete only after
every pending task has finished or is unambiguously invalidated (§12.8).

**Protocol (proposed; demonstrated on a probe model in its S4 form, S0-R2 R2.2; product-level
tests BT-39 to BT-47 and BT-50 required before any guarantee):**

1. **Generation barrier** at the start of the mutation (§12.5 step 3): quiescence awaited by the
   worker **outside** the monitor; under the monitor of `GeoCeDGUndoManager`, `isQuiescent()`
   re-checked (refusal before any mutation if a store is pending: a foreign store is never
   absorbed or invalidated), then `detach()` of the original history and temporary baseline
   through `prepareUndoBaseline`/`commitUndoBaseline` (generation +1).
2. **Batch command and linearization point** (§12.5 step 5): the batch command is stored into the
   temporary history and verified, then, under the monitor, the original Undo prefix plus the
   batch command are attached (LP). This is the splice probed in S4; the variant «`attach()` the
   original history, then store synchronously» was **not** probed as a unit and is not adopted,
   because a failure between the two steps would leave no rollback log. A synchronous store
   (B13, h3) removes the batch's own asynchronous task; its cost at batch size is not measured.
3. **On any rollback before the LP**, under the monitor: restore the construction from the
   temporary baseline through the native Undo reader (B14), then a **closing baseline**
   (generation +1 again), then `attach()` of the original command objects and cursor.
4. **Then** restore the store (never changed), UUID, current file, session state and the saved
   **flag** — after the closing baseline, so that no stale `notifyUnsaved()` can follow.
5. The rollback is declared complete only after steps 3 and 4.

**Comparison of mechanisms on the code** (S0-R2 R2.2):

| Mechanism | Mapping | Evidence | Assessment |
|---|---|---|---|
| finish barrier (wait for quiescence) | `isQuiescent()` | S2c: after an exhausted wait the store lands later and resurrects the batch (`orphans=4`) | insufficient alone |
| transactional generation invalidation | `undoHistoryGeneration`, `commitUndoBaseline`; Insert File precedent | S2a, S2a', S2b, S3: state identical after the late thread finished; **S2d**: without the closing baseline (`attach()` only) the batch resurrects | demonstrated **with** the closing baseline |
| commit serialization | store body and baseline `synchronized` on the manager | S2a: the rollback ran holding the monitor; the late task ran afterwards and saw the new generation | demonstrated as deterministic ordering, combined with the previous |
| verified discard of stale operations | early return of the stale store body before any effect | S2a: history by identity, flag and accounting intact | demonstrated (effect of the generation) |
| synchronous batch store | additive GeoCeDG method, inherited protected members | h3: 1 ms, no thread, one command, on a one-point document without barrier, manager swapped by reflection | possible; removes the batch's own late task, not tasks of earlier actions: does not replace the barrier; cost at batch size unknown |

Pending: the protocol on product code, as a unit in the order of step 2 (BT-50); concurrent
stores of other actions during preparation (BT-41); the synchronous store with
`NativeFileAppState` capture pairing; deterministic late-store evidence on documents with control
layouts (S0-R2 L2 stored without holding the monitor, so its pending or landed state was not
controlled; the deterministic cases S2a and S2a' used a simple document: BT-46).

### 12.8 Complete rollback (failure inside `E_commit` before the LP)

**Requirement (author §7.1).** Rollback restores the **complete** prior document state, not only
the construction XML and the references: construction (objects, labels, durable identities,
dependencies), control layouts and other document metadata, document UUID and current file,
saved flag and save-relevant presentation, session state (layers, active view, mode, selection,
step, script blocking), reference store, Undo history (command objects, cursor, Redo states),
and the absence of pending tasks of the transaction (§12.7).

**Route.** The temporary baseline of the generation barrier (§12.5 step 3) is the rollback log;
restoration loads it through the **native Undo reader** (B14), followed by the closing baseline
and the re-attachment of the original history (§12.7 steps 3–5), then the identity, file,
session state and saved flag. Generic XML replay (`processXMLString`) is not used: it refuses
control-layout documents before mutation (S0-R2 L1) and does not restore the complete state.

| Fact | Status |
|---|---|
| complete-state restoration (whole document XML with control layout and title, selection, current file, UUID, saved flag, history by identity, native Locus V2 inputs, control-layout panel) through the temporary baseline | demonstrated on a probe model (S0-R2 L2, `declared diff=[]`, `settled diff=[]`); its final store was not held under the monitor, so «pending or landed» was not controlled: a control-layout variant of S2a is required (BT-46) |
| other metadata: document preferences outside `geogebra.xml`, persisted hidden layers, document units, 3D view, spreadsheet, global scripts, other `geocedg_*` entries | **not probed**: required tests BT-36, BT-46 |
| rollback cost | that of reloading the **prior** document, independent of the batch size (S0-R2 R2.3) |

If the native restoration fails, the batch enters the Insert File isolation (save a copy, reopen,
close) and reports a serious error; never a silently partial document (DB-22, deduced).

### 12.9 Brevity of the commit and the blocker

The design complies with author decision 5 **only if** `E_commit` is brief at every admitted
batch size: then the only non-cancellable phase is an instant that the interface never presents
as «Importing…».

**What S0-R2 shows, and what it does not.** The exact route (whole-construction reload of the
auxiliary document) is demonstrated for **one** reference and was never timed above that. The
figures measured at scale (0.23–20.5 s for 525–21 000 objects) reload a state with undefined
curves and omit the baseline, the freshness digest and the Undo record at batch size (§12.5):
they are lower bounds, not the cost of `E_commit`. Fragment import is cheaper but **not exact**
(B11). No size is therefore known at which a brief exact commit holds, and who mints the labels
and spatial identities (the auxiliary copy, under a freshness check) is a proposal tied to that
route, not a demonstrated design. Hence the state **`NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT
ARCHITECTURAL DECISION`**.

**Alternatives for the minimal decision DB-25** (measured costs and risks):

| Alternative | What it does | Measured cost | Risks and conflicts |
|---|---|---|---|
| **D-a** commit budget and rejection before mutation | the author fixes `T_COMMIT_MAX` and a memory ceiling; `BATCH_OBJECTS_MAX` is derived from them by measurement **in the product configuration**; a larger batch is refused before any mutation, with the offer «references only» or a split of the file by the user | **unknown**: the exact `E_commit` was never measured above one reference; the scale figures are lower bounds on a document with undefined curves | decision 5 stays intact for **every admitted batch**; files above the limit cannot be converted in one batch; its feasibility bound (the admitted size) is unknown until D-c measures it, and could be too small to be useful |
| **D-b** incremental confirmation with a complete rollback log | constructions are created in the live document in chunks across event-thread events, Cancel enabled, rollback from the temporary baseline (§12.8; its cost depends on the prior document, not on the batch); the LP is the single Undo record after the last chunk | per entity 0.9–3 ms early, 33 ms at 800 and 117 ms at 1 600 references (views detached); view reattachment after LP 0.3–13.8 s (50–1 600) | detaching views **blanks** the canvas and views during processing; keeping them attached shows **partial constructions**, contrary to «no publicar construcciones parciales» (§1.3); yielding the event thread between chunks lets repaints, timers, scripts and listeners run (not probed); a non-cancellable view reattachment of seconds remains after the LP |
| **D-c** focused characterization S0-R3 before adoption | measure the **full `E_commit` of the exact route** (freshness digest, temporary baseline, whole-construction reload with exactness checks, Undo record in the S4 splice order, store swap, view refresh) at 50 to 2 000 references and in the product configuration; establish who mints labels and spatial identities and whether the auxiliary copy's minting holds at scale under the freshness check; the LP splice as a unit with injected failures; the thread confinement of the auxiliary preparation | not yet measured | delays adoption; no product risk |

**Recommendation (not adopted):** **D-c first**, then the author chooses between D-a and D-b on
its measurements. Without D-c, D-a cannot be recommended: its admitted size is unknown. D-b is
not recommended on the present evidence: it conflicts with the author's rule «no publicar
construcciones o referencias parciales durante la preparación» or blanks the canvas, and its
event-thread isolation is not demonstrated. The decision is the author's.

## 13. Persistence and provenance

- **No new persisted data.** Each construction carries the provenance block of
  `dxf-spline-approximation/v1` §10 unchanged; each reference is an ordinary record of
  `cedg-reference-store/v1` §5. The document format, store schema and family grammar do not change.
- **No batch history.** No batch id, report or failure is written to the document or the store
  (D-R1-5); the companion lives only in the Undo history, which is not persisted.
- **Save and reopen** (S0 P06): after a `COMPLETED` batch, Save writes the store and the
  constructions; after Undo of the batch, neither; reopen rebuilds both without the DXF file,
  with zero orphans. A reopened document starts a new Undo history.
- **Export.** `cedg-reference-export/v1` §6 resolves each reference from `Construction` and the
  store after the batch, its Undo or its Redo; the resolver is unchanged (B-EXP-1).

## 14. Per-entity result and aggregate report

**Per entity:** ordinal, handle and layer (provenance), outcome (§9), typed cause, and when
admitted the reference id and display name; when a construction exists its label, `operation`,
and for an approximation `q`, `N_A`, `ε_r`, `floorDecides`, rounds, control points,
`residualMax` (`SAMPLE_RESIDUAL`), `errorEstimate` (`ESTIMATED`), `boundStatus`; the number of
`-0.0` replaced for a conversion.

**Aggregate:** file provenance and the import report; mode and parameters; counts by outcome
and cause; terminal state and cause; elapsed time per step (informative, §15.2).

The report is deterministic for fixed input except ids, labels and time; kept **in memory only**
for the last batch (DB-15), shown compact with **Details…**; one summary line goes to the
A-DXF1 session report. Never «certified» for an estimate.

## 15. Resource policy

### 15.1 Object count and limits

`N = Σ_i (c_i + 4)`, where `i` ranges over the entities that produce a construction (outcome
`CONVERTED` or `APPROXIMATED`; entities kept as references count 0); `c_i` is the number of
control points of the curve created for `i` — for an exact conversion the number of transformed
control points of the record (`n_i + 1 ≤ 128`), for an approximation the `m + 1 ≤ N_A` of the
fit result (known only at the end of step 4; `N_A` is its upper bound in step 1); and the term
`4` counts the other objects route R2 creates per construction: the knot list `K`, the promoted
control-point list, the promoted degree number and the curve (`DxfReferenceConversionService`
route R2; S0 §10, P09: 10 objects for `c = 6`; S0-R2 R2.6). `Σ(c_i + 2)` of an earlier draft is
withdrawn.

| Limit | Value | Source |
|---|---|---|
| file size, entity count | `FILE_BYTES_MAX` 64 MiB, `SPLINE_ENTITIES_MAX` 10 000 | `dxf-spline-reference/v1` §4.1 |
| store | 10 000 references, 1 500 000 values, configurable | `cedg-reference-store/v1` §5.3 |
| memory of the store cycle | C-4 under reading (a), 50 % of 1 GiB for the measured corpora, not universal | AD-1, AD-5 |
| tessellation memory | not bounded | `DEBT-INTEROP-TESS-MEM` |
| work per approximation | `W_EVAL_MAX = 10^7`, `R_MAX`, `STAG` | `dxf-spline-approximation/v1` §8 |
| **objects per batch** | `BATCH_OBJECTS_MAX` on `N`, derived from two author-fixed limits, a **commit-time budget** `T_COMMIT_MAX` and a **memory ceiling**, by measurement in the product configuration (DB-25, DB-12); no value is fixed by this contract | this contract |

**Measurements available (S0-R2 R2.6; test JVM, 512 MiB, 6-point splines):**

| Objects `N` | Preparation | Lower bound of a reload (Redo of a state with **undefined** curves; not the exact `E_commit`) | Undo | Live heap after commit | Sum of per-pool heap peaks (not a simultaneous peak) |
|---|---|---|---|---|---|
| 525 | 0.56 s | 0.23 s | 10 ms | 48 MiB | 85 MiB |
| 2 100 | 1.7 s | 0.89 s | 13 ms | 80 MiB | 270 MiB |
| 8 400 | 20.4 s | 5.5 s | 23 ms | 180 MiB | 471 MiB |
| 21 000 | 108.8 s | 20.5 s | 63 ms | 416 MiB | 603 MiB |
| 42 000 | out of memory during preparation | — | — | — | — |

**Provisional policy (proposed, not a guarantee):** the batch is refused before any mutation when
`N` exceeds the size at which the measured `E_commit` reaches `T_COMMIT_MAX` or the measured
memory reaches the ceiling, whichever is smaller. The check runs twice, always **before any
mutation**: in step 1 with the upper bound (approximations counted with `N_A`) to refuse early,
and in step 5 with the exact count. A batch above the limit is refused as a whole
(`BATCH_OBJECT_LIMIT_EXCEEDED`, with the counts and the offer «references only» or a split of the
file); never a prefix. No size is yet known for a given commit budget: the exact `E_commit` was
not measured at scale (§12.5; D-c). During preparation the auxiliary copy roughly doubles the
document's memory, consistent with the out-of-memory failure at 42 000 objects in a 512 MiB JVM;
the 40 000-object figure of an earlier draft is **not** supported and is withdrawn.
Both limits must be measured in the product configuration (default heap one quarter of RAM,
R-c F19) before the author fixes them; the implementation re-measures them (BT-35).

### 15.2 Performance

No complexity claim is made; the revision-1 «linear» claim is withdrawn (S0-R2 R2.7).

**Mechanism.** With all views notified, about 92 % of the late samples are in the Construction
Protocol view, which recomputes the height of every row on each addition; its add/remove switch
removes that term (factor ≈ 65 at 100 references). The per-entity cost still grows with the
document: indexed-label generation, the service's whole-construction XML capture per entity,
spatial-identity publication, ordered insertion of drawables and Algebra nodes. Repeated runs
differ by 6–40 %; order of magnitude and shape reproduce.

**Cost split** reported separately (S0-R2, 2 000 references, preparation plus fragment route as
a lower bound): reading 0.17 s; preparation of constructions in the auxiliary document 108.6 s;
creation of objects and DAG update in the live document 1.3 s (+5 ms `updateConstruction`);
Undo record 0.25 s (asynchronous store; the synchronous store was timed only on a one-point
document, 1 ms in h3); store swap ≈ 0 ms;
interface refresh 15.4 s. With the exact route, creation and DAG update in the live document are
the whole reload, **not measured** at scale (the 20.5 s Redo reloads undefined curves: a lower
bound). D-c and the implementation report the same split for the exact route (BT-35).

## 16. Interface

- **Entry:** the existing «Import DXF reference…» flow gains, after the units and transformation
  dialog, a mode choice with `REFERENCES_ONLY` preselected (DB-13).
- **Dialog:** mode; approximation on/off; `q`; `N_A`; tolerance mode with `f` (showing that
  `10^-5` is the AX-D6 proposal) or `ε_abs`; hide converted references; a preview of counts and
  of the resource policy use. Invalid values are refused in the dialog with the typed cause.
- **Progress:** application-modal, non-blocking for the event thread; the state machine of §5.3:
  Cancel enabled during the whole of `PROCESSING`; no state is shown as completed before
  `COMPLETED`.
- **Result:** summary per outcome, **Details…**, **Open reference manager**; a refused Redo shows
  its cause. EN/ES through the existing resources; no novelty flag (DB-16).

## 17. Evidence: demonstrated and pending

Evidence locations and hashes are in the header. «Demonstrated» means observed on a probe model
at the cited size; it is never a product guarantee until the matrix case passes on product code.

### 17.1 S0-R2 answers

| Id | Question | Answer (S0-R2) | Demonstrated / pending |
|---|---|---|---|
| R2-1 | `E_commit` time against size | Redo of a state with undefined curves 0.23 / 0.89 / 5.5 / 20.5 s at 525 / 2 100 / 8 400 / 21 000 objects (lower bounds); synchronous store 1 ms on a one-point document; swap ≈ 0 | **not demonstrated** for the exact route at any size above one reference; baseline, freshness digest and Undo record at batch size untimed (D-c) |
| R2-2 | B1 mechanism | generation barrier (S4 form: wait outside the monitor) + batch command into the temporary history + splice of prefix and batch as LP + closing baseline and `attach()` on rollback + flag after closing; §6.1 cases identical after the late thread finished on a simple document; negative controls resurrect | demonstrated on a probe model in its S4 form; **pending** on product code (BT-39 to BT-47), as a unit with injected failures (BT-50) and deterministically on a control-layout document (BT-46) |
| R2-3 | complete-state rollback | native Undo reader on the temporary baseline restores control layout, native Locus V2 inputs, selection, file, UUID, flag, history; generic XML replay refused | demonstrated for control layout and native Locus V2 (L1–L3); **pending** for other metadata (hidden layers, units, 3D, spreadsheet, scripts, other `geocedg_*`) |
| R2-4 | resource policy | table of §15.1; 42 000 objects out of memory | measured on the test JVM up to 21 000 objects; limits **pending** in the product configuration |
| R2-5 | cost mechanism and split | Construction Protocol term removed by its switch; remaining terms grow with the document; 6–40 % run-to-run variation | demonstrated; no linear claim (§15.2) |
| R2-6 | preparation host, exactness, identities, concurrency | auxiliary document on a separate thread without failure (one run); fragment import leaves curves undefined; whole-construction reload exact for 1 reference; unchecked import redefined a user object | auxiliary preparation demonstrated at 4 sizes; thread safety **not** proved (BT-48); exact route at scale **pending** (DB-25 D-c); freshness check required (§5.3) |

### 17.2 S0 answers still in use (report §11)

S0-P2 companion without upstream change (§12.6); S0-P3 crossing and Redo refusal (§12.6); S0-P6
saved flag (§12.7 step 4); S0-P8 preflight cost (§12.4); S0-P10 store swaps (§12.5); S0-P12
access rule (§6.1). S0-P1, S0-P4, S0-P5, S0-P7, S0-P9 and S0-P11 are superseded by S0-R2.

### 17.3 Residual risks

R1 resource size and product-configuration limits; R5 retained records and tessellations while a
Redo command exists; R6 composition of the companion and the synchronous store with
`NativeFileAppState` and `ControlLayoutFileState`; R7 scripts or listeners reacting during
`E_commit` (suspended, BT-32); R8 thread confinement of the auxiliary preparation (BT-48); R9
super-linear preparation time (minutes at 2 000 references, cancellable).

## 18. Tests and smokes

Cases `BT-1` to `BT-50` and the author smoke script `SMK-1` to `SMK-8` of the
[validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md);
the applicable S0 and S0-R2 probes become registered Desktop tests (S0-R2 R2.10 items 23–30;
the naive route and the barrier without closing baseline as negative regressions). Non-regression: A-DXF0, RC, EXP, DXF1, F3, CU7 and control-layout Undo
suites; the manual procedure.

## 19. Stop conditions

Stop and report if the implementation needs: a change to any inherited or shared Undo class
(`UndoManager`, `UndoManagerD`, `DefaultUndoManager`, `UndoCommand`, `FileAppState`,
`ControlLayoutFileState`), the kernel, `Construction`, `MyXMLio`, `MyXMLHandler`, the store schema,
the family or provenance grammar — such a need also requires a `VERIFICATION_ESCALATION_REQUEST`
and an author decision before code (DB-18); references inside `Construction`, the construction
XML or the DAG; an identity inferred from coordinates or data; a commit that is not brief at the
author's `BATCH_OBJECTS_MAX` (§12.9); a commit route that is not exact at the admitted sizes;
a commit that does not detect a change of the live document since preparation; a quiescence
wait held under the Undo manager's monitor, or a foreign pending store absorbed or invalidated
by the batch; a linearization splice that leaves a failure without its rollback log (§12.5
step 5); any batch-owned asynchronous task that can publish after a
cancellation or rollback (§12.7); a rollback that cannot restore the complete prior state in some
document class while construction mode is offered there (DB-23); a partial publication during
steps 1 to 5; a success declared before the state is stable; a Redo that cannot restore
references and constructions together; a loss of persistence or traceability; a change to the
fitting method or its constants. The contradiction with the approved `cedg-reference-store/v1` is
itself a stop condition until the author adopts Annex A (DB-2).

## 20. Decisions

Open decisions, with options, recommendations and evidence, are in the
[author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md)
(DB-10 records the author decision of 2026-11-27; the minimal open decision for leaving the
blocked state is DB-25). None is fixed by this candidate.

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
| B-AX-1 | `dxf-spline-approximation/v1` §13.1, «Creation is **one Undo step** containing the inputs, the `BSpline` and its block.» | append: «Inside a batch of `cedg-dxf-batch-import/v1`, the constructions are prepared outside the active document and committed together in the batch's single Undo step; atomicity, block and self-check are unchanged.» |
| B-EXP-1 | `cedg-reference-export/v1` §6.2 item 2 «(store, outside Undo)» and §6.6 | §6.2: «(store, outside Undo except the batch import transaction of `cedg-reference-store/v1` §7.3)»; §6.6 new row: «batch import with constructions; its Undo and Redo — states recomputed; Undo of the batch removes references and constructions together, Redo restores both» |
