# Automatic DXF batch import with conversion and optional approximation — `cedg-dxf-batch-import/v1`

| Field | Value |
|---|---|
| Status | **CANDIDATE — PENDING AUTHOR REVIEW.** `selfApproved=false`. Written by `PRE-G9B-MAINT-A-DXF-BATCH-N0` (normative design only). Nothing here is adopted, approved or authorized. The transaction (§12) is finalized on the evidence of the characterization `PRE-G9B-MAINT-A-DXF-BATCH-S0` ([report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md) §11), which answers the twelve points of §17 (evidence preserved in `artifacts/agent/dxf-batch-s0-evidence/`, §17.1), and revised after the independent review of the committed candidate `3529ce965` (late confirmation store, companion form, control-layout limit, narrowing of decision 5). The points S0 did not probe stay as required tests and residual risks (§17.2). The contract contradicts the approved `cedg-reference-store/v1` (§0, §7, §13, §16) on purpose, to meet author decision 3: it cannot be implemented before the author decides the amendments of Annex A. The implementing increment `PRE-G9B-MAINT-A-DXF-BATCH` is not authorized |
| Contract identifier | `cedg-dxf-batch-import/v1` |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` (tree `8b8c5a21201b1436883ce32c8b1a019c2e396b33`), documentary descendant of the INTEROP-CLOSEOUT-R1 candidate `4d5d1cef`; neither is approved or published |
| Architectural layer | Orchestration outside the geometric kernel (AGENTS §4: «orchestration, batch analysis, validation, or reporting»; «an import/export adapter»): a pure batch model in the importer packages, a Desktop controller, and one GeoCeDG-owned Undo companion (§12) |
| Decision | [ADR 0046](../../../docs/adr/0046-single-undo-step-for-dxf-batch-import.md) (proposed) |
| Companion documents | [S0 characterization report](../../../docs/validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); [validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md); [author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md); [candidate implementation prompt](../../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Contracts it composes | [`dxf-spline-reference/v1`](dxf-spline-reference.md); [`cedg-reference-store/v1`](reference-store.md); [`dxf-spline-approximation/v1`](dxf-spline-approximation.md) with amendments AX-D6, D-INT-1, KD-1; [`bspline-2d/v1`](../curves/bspline-2d.md); interplay with [`cedg-reference-export/v1`](../export/dxf-reference-export.md) |
| Proposed amendments | Annex A (text proposed here, reconciled with S0 report §8; no approved specification is edited by this increment) |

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
model, its options, its per-entity outcomes and report, its transaction (atomicity per
construction, one Undo step for the whole batch, cancellation and rollback), and its resource
limits.

Three entities stay distinct (D-A-N2-1, `dxf-spline-approximation/v1` §0): the reference
(external datum, no CeDG authority), the construction (an ordinary CeDG object with its own
definition, identity and dependencies) and any render or export. The batch never turns a
reference into a `GeoElement`, a DAG node or a dependency of a construction, and never
associates a reference with a construction except by the `referenceId` written in the
construction's provenance block when the batch creates it.

The manual procedure (import, then «Convert to B-spline» or «Approximate…» per reference in the
reference manager) stays available and unchanged.

## 1. Governing author input

### 1.1 Decisions of 2026-11-27 (verbatim)

Author instruction «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo A», 2026-11-27, §3. The full
instruction is held by the coordinating session; the excerpts below are verbatim.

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

The same instruction (§7, §7.1, §7.2, §8.3) fixes the two modes, the processing steps, the
initial scope (2D `SPLINE` admitted by the current infrastructure), the parameters (§6 here),
the placement outside the kernel with reuse of the existing components, and the preference
for a composite document operation without general changes to the Undo managers. This
contract implements those directions; where it needs a choice the instruction does not fix,
the choice is an open decision of the [author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md) (ids `DB-n`).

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
| B1 | `DxfSplineReader.read` returns one `DxfImportReport` (file cause, admitted records in file order, rejected entities with causes); it is pure | phase 1 reuses it unchanged |
| B2 | `GeoCeDGDxfReferenceSession.addAll` checks strings and budget of the whole import, mints ids against the **live** ids only, and publishes at once (document modified, no Undo); `install` is a non-throwing swap that does not mark the document modified; the live store is one immutable snapshot [S1, M2, I1] | the batch does not call `addAll` before confirmation; it uses a candidate snapshot and additive swaps; minting must also exclude ids retained for Redo (§7) |
| B3 | `DxfConversionOffer.of` classifies `CONVERT`, `APPROXIMATE` or `NONE`; the service also requires `RuntimeFeatureService.mayCreateLocusV2` [K6] | the batch classification and access rule are these, unchanged |
| B4 | `DxfReferenceConversionService` reads the reference **by id through the `DxfReferenceStoreSnapshotProvider` given to its constructor** at every step; `compute` is pure and cancellable before each evaluation; `create` builds route R2, attaches the block, self-checks, calls `kernel.storeUndoInfo()` once per creation; its rollback removes objects in reverse and, if XML differs, reprocesses the captured XML — a failure of that restoration is only logged [K4, K7, T1, C1] | the batch passes a provider over its candidate snapshot; it needs an additive batch mode without `storeUndoInfo` and in which a failed XML restoration is a global failure |
| B5 | Desktop Undo stores are asynchronous: each store runs on a thread, prunes the Redo states, calls `notifyUnsaved()` and swallows its exceptions; `GeoCeDGUndoManager` counts pending stores and marks `degraded` on an exception (`isQuiescent()`); `FileAppState.equalsTo` is always false; `MAX_CAPACITY = 100` [U2, U3, U4, U9] | the confirmation must start from quiescence, store once, wait, and verify exactly one new command; one Undo step per entity is impossible beyond 99 entities |
| B6 | `GeoCeDGUndoManager` already attaches an immutable companion to its own Undo states (`NativeFileAppState`), overrides `undo()`/`redo()`, and offers `detach()`/`attach()` of the original command objects and cursor; its `runOwnedHistoryOperation` restores cursor and history on failure **only when the history contains a native Locus V2 state** (`GeoCeDGUndoManager.java:470-473`) [U7, U8] | hook point of the batch companion; the batch's own Undo/Redo handling restores the cursor itself |
| B6b | With control layouts, the inherited `UndoManagerD.createUndoState` returns its **private** `ControlLayoutFileState` (`UndoManagerD.java:112-122`), which GeoCeDG cannot subclass or extend | the companion is **not** an `AppState` subclass: it is a side table keyed by the `UndoCommand`, disposed by diffing the history in the GeoCeDG overrides (§12.4) |
| B6c | The inherited Undo history generation advances only in `commitUndoBaseline`; a store scheduled for an older generation discards itself (`UndoManagerD.java:70-93`, `208-215`); Insert File neutralizes pending stores by detaching the history, committing a temporary baseline and re-attaching the original commands (S0 T3) | the batch neutralizes a pending confirmation store the same way (§12.5) |
| B7 | `processXMLString` resets the document UUID and **rejects any XML carrying a control layout** (`MyXMLio.java:218-219`, `436-440`; attribute written by `Construction.java:1595`); reprocessing recreates object instances [T2, I3, S0 P04b] | a rollback by XML must restore the UUID and the session state (selection, mode), as Insert File does (`GeoCeDGDocumentInsertion.restoreSession`); in documents with control layouts the XML route is unavailable (§12.5) |
| B8 | Every `setLabel` notifies the Construction Protocol view, which recomputes the height of **all** rows: creating N constructions costs O(N²) (137 s for 100 references); the existing switch `setNotifyConstructionProtocolViewAboutAddRemoveActive(false)` (used by `Construction.setStep`) makes it linear: 400 references in 4.7 s of creation plus 1.4 s of view refresh (the faster 3.3 s figure is the views-detached mode, not chosen) [K2, K3, C4; P09, P10, P12] | the commit block suppresses that notification with the existing API and refreshes the view once |
| B9 | `isSaved()` is the saved flag **or** the absence of save-relevant content; inherited Undo/Redo never restore «saved» [M1, M3, P08] | the batch captures and restores the flag itself, not `isSaved()` |
| B10 | `DxfConversionSessionReport` keeps the last 100 entries in memory | a batch needs its own report (§14) |

## 4. Scope

| Included | Excluded |
|---|---|
| top-level model-space `SPLINE` entities admitted by `dxf-spline-reference/v1` §4 | every other DXF entity (`LINE`, `ARC`, `LWPOLYLINE`, `INSERT` expansion, …): each needs its own contract and author decision |
| mode «references only» and mode «references and constructions» (§6) | a dynamic link between reference and construction; refitting on change; `R-d` |
| exact conversion where `DxfConversionOffer` says `CONVERT` | approximating a convertible reference (AX-D8) |
| optional approximation with the approved method and constants | another method, a certified bound (`MAINT-A-DXF1b`), weights in the result (`MAINT-A-R`), automatic degree change |
| one Undo step for the whole batch; cancellation and rollback | a change to the upstream Undo managers, `Construction`, `MyXMLHandler`, the kernel or the store schema |
| per-entity outcome, aggregate report, progress, cancel | a persisted batch record or history (D-R1-5) |
| Desktop GeoCeDG product | GeoCeDG Classic, Web, API entry points |

## 5. Batch model

A batch is one execution of the procedure on one DXF file for the open document. Its phases:

| Phase | Thread | Effect on the document | Cancellation |
|---|---|---|---|
| 1. Read | worker (pure) | none | yes: discard |
| 2. Configure | event thread (dialog) | none | dialog Cancel |
| 3. Prepare | worker (pure): admit into a candidate list, classify, compute exact data and fits | none | yes: discard (no rollback needed) |
| 4. Commit block | event thread, **one** uninterrupted block under the modal progress dialog | capture, create every construction, check, store one Undo point, swap the store | option A (recommended, DB-10): **no**, only global failures, followed by the rollback of §12.5; option B: yes between entities, followed by the same rollback |
| 5. Report | event thread | none | — |

**Narrowing of author decision 5 (to be accepted or rejected by the author, DB-10).** Decision
5 asks for a full rollback whenever the user cancels «durante el procesamiento». Under the
recommended option A the user can cancel only phases 1 to 3; the commit block (phase 4),
which creates the constructions, is treated as the «confirmation of the import» of invariant
1.2 «Cancelación» and cannot be cancelled: once it starts it ends `COMMITTED` or
`ROLLED_BACK`. This narrows decision 5 to the phases that compute; its cost is a
non-cancellable block of up to tens of seconds (bounded by `BATCH_OBJECTS_MAX`, §15; about
1.5 to 2 minutes for 10 000 small references by unmeasured extrapolation). Option B keeps
decision 5 literal: the block yields the event thread between entities and Cancel triggers the
full rollback of §12.5 after any number of creations; its risk is that S0 did not prove that
no other code mutates or serializes the document while the event thread is free (S0-P7), so B
requires that proof (BT-32) before code. The rest of this contract holds under both options;
§12.7 states the difference.

Terminal states: `COMMITTED`; `CANCELLED` (by the user in phases 1 to 3); `REFUSED` (global
refusal before phase 4, §11.2); `ROLLED_BACK` (global failure in phase 4, §11.3). Only
`COMMITTED` changes the document.

In mode `REFERENCES_ONLY` phases 3 and 4 are the existing import (§6.1). Entity order is file
order (the `ordinal` of `dxf-spline-reference/v1` §9); it is a processing order, never an
identity.

## 6. Options

### 6.1 Mode

| Mode | Behavior |
|---|---|
| `REFERENCES_ONLY` | exactly the existing import of `cedg-reference-store/v1` §7 (row «Import»): admitted records added as a whole, document modified, **no Undo step** (DB-4) |
| `REFERENCES_AND_CONSTRUCTIONS` | phases 3 and 4: every admitted record becomes a reference of the batch, and a construction is created for each reference whose offer and options allow it (§9). The batch is one Undo step even if it creates no construction (DB-5; an Undo point is stored regardless of content, B5) |

`REFERENCES_AND_CONSTRUCTIONS` is offered only where the manual operation is offered: the
document has a store and `RuntimeFeatureService.mayCreateLocusV2` holds (B3; S0-P12).

### 6.2 Parameters (editable in the dialog before running)

| Parameter | Default | Rule |
|---|---|---|
| approximation | **off** (DB-19) | when off, `APPROXIMATE` references stay references with outcome `KEPT_APPROXIMATION_DISABLED` |
| degree `q` | 3 | `1..7` (`dxf-spline-approximation/v1` §5.3, §8); the same `q` for every reference; never changed automatically (DB-9) |
| point limit `N_A` | 128 | `q + 1 .. 128` (§8 of that contract) |
| tolerance mode | `RELATIVE` | `RELATIVE` or `ABSOLUTE` (DB-8) |
| relative factor `f` | `10^-5` | finite, `> 0`; with `f = 10^-5` the tolerance of each reference is exactly the AX-D6 proposal |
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
  `dxf-spline-approximation/v1` §8 defines them (AX-D6), computed by the existing library
  helpers `BSplineParamLsq.controlPolygonDiagonal` and `BSplineParamLsq.numericalFloor`; with
  `f = 10^-5` the value is that of `BSplineParamLsq.proposedTolerance` and the floor notice that
  of `floorDecidesProposal` (no second formula). The floor deciding is recorded per reference
  (`floorDecides`).
- `ABSOLUTE`: `ε_r = ε_abs`; if `ε_abs < ε_floor,r` the reference fails with
  `TOLERANCE_BELOW_NUMERICAL_FLOOR` and stays a reference.
- If `D_r` gives no finite positive proposal (`RELATIVE`), the reference fails with
  `TOLERANCE_INVALID` and stays a reference.

`ε_r` is written in the construction's provenance block (`tolerance`, §10.1 of that contract);
the batch never applies a tolerance the user did not choose by mode and value, and the report
never presents `ε_r` as a certified bound.

## 7. Identities

1. **References** keep the identities of `cedg-reference-store/v1` §6: a new random `id`
   minted at admission against every id of the live store, of the batch, and of the records
   retained for Redo by a batch companion of the current history (S0 P07: without the last set a
   minted id can collide with a retained one and make that Redo impossible). Never derived from
   coordinates, digests, handles, layers, labels or order; two batches of the same file give
   different ids.
2. **Constructions** are ordinary CeDG objects created by the existing route R2
   (`dxf-spline-approximation/v1` §12.2): labels assigned by the construction at creation,
   durable identities minted by the kernel as for any creation, the provenance block naming
   the reference by `referenceId` only.
3. **Redo** restores the confirmed state with the same reference ids and the same construction
   XML (labels, durable identities, blocks); it never mints new ones (S0 P02).
4. **No identity is inferred from data or coordinates**: equal data digests produce only the
   informative notice `SAME_DATA_AS_REFERENCE`; a construction relates to a reference only
   through the block written at its creation.
5. Entity provenance (handle, layer, ordinal) appears in the report as provenance, never as
   identity.

## 8. Input data

One DXF file read by the existing reader with the existing limits (`dxf-spline-reference/v1`
§4.1: `FILE_BYTES_MAX`, `SPLINE_ENTITIES_MAX`), the explicit transformation chosen in the
existing dialog (§6 of that contract; identity by default, no implicit scaling), the document
construction unit, the live store, and the options of §6.

## 9. Entity classification and outcomes

Each entity of the file receives exactly one outcome:

| Outcome | Condition | Document effect when `COMMITTED` |
|---|---|---|
| `NOT_IMPORTED` | rejected by the reader (`dxf-spline-reference/v1` §4.2 to §4.4), with its cause | none |
| `CONVERTED` | offer `CONVERT`, creation succeeded | reference + construction, `operation="EXACT_CONVERSION"` |
| `APPROXIMATED` | offer `APPROXIMATE`, approximation on, fit and creation succeeded | reference + construction, `operation="APPROXIMATION"` |
| `KEPT_NOT_CONVERTIBLE` | offer `NONE` | reference only |
| `KEPT_APPROXIMATION_DISABLED` | offer `APPROXIMATE`, approximation off | reference only |
| `KEPT_AFTER_FAILURE` | a per-entity recoverable failure (§11.1), with its typed cause | reference only |

Other entity types are counted by type as in the import report (§15 of the import contract).
In mode `REFERENCES_ONLY` the admitted entities have the outcome `IMPORTED`. In mode
`REFERENCES_AND_CONSTRUCTIONS`, a file that yields **no admitted record** is refused before any
mutation (`REFUSED`, cause `NO_ADMITTED_REFERENCES`, S0 report §5), with the import report; no
Undo step is stored.

## 10. Conversion and approximation guarantees

- `CONVERTED` carries exactly the guarantee of `dxf-spline-approximation/v1` §4.3 and §4.4
  (equality of binary64 data under `==`, sign of zero replaced and reported); it is offered
  only where `DxfConversionOffer` says `CONVERT`, and is never reported as a fit.
- `APPROXIMATED` carries the method and success rule of §5 and §5.8 of that contract (both
  `residualMax ≤ ε_r` and the held-out `errorEstimate ≤ ε_r`), with the grades
  `SAMPLE_RESIDUAL` and `ESTIMATED` kept distinct (§6 of that contract) and
  `boundStatus="NOT_COMPUTED"` (§7.2). **No certified guarantee is attributed to an
  `ESTIMATED` result**, in the report, the inspector or the block.
- No measure is attributed to a reference; nothing computed on a construction is attributed
  to its reference (`dxf-spline-reference/v1` §14.1).
- Each construction passes the persistence self-check of §12.3 of that contract during the
  commit block, before the next entity.

## 11. Failure policy

### 11.1 Per-entity recoverable (the entity stays a reference; the batch continues)

Offer `NONE`; every typed cause of `dxf-spline-approximation/v1` §9 except `CANCELLED`: the
precondition causes, the numerical causes, the stop causes (`WORK_LIMIT_EXHAUSTED` included,
per entity), and `CONSTRUCTION_REJECTED` and `PERSISTENCE_NOT_EXACT` **provided** the
per-entity rollback leaves the construction XML identical to its state before that entity
(S0 report §5; P03 measured it on every attempt). The failed creation leaves no object, no
Undo point and no trace in the batch's Undo step.

### 11.2 Global refusal before any mutation (`REFUSED`)

File causes of the reader (`BINARY_DXF_UNSUPPORTED`, `MALFORMED_DXF`, `FILE_LIMIT_EXCEEDED`);
`STRING_TOO_LONG` and `STORE_BUDGET_EXCEEDED` for the whole set of admitted records
(`cedg-reference-store/v1` §5.3: rejected as a whole, no prefix; S0 P05b, P05c);
`BATCH_OBJECT_LIMIT_EXCEEDED` (§15); `NO_ADMITTED_REFERENCES` in construction mode (§9);
construction mode unavailable (§6.1), including a document where the exact rollback of §12.5
is not established (control layouts or native Locus V2 states, DB-23). The document, store,
Undo history and saved flag are untouched.

### 11.3 Cancellation and global failures

| Cause | When | Effect |
|---|---|---|
| `CANCELLED` | the user cancels in phases 1 to 3 (inside a fit the method stops within one evaluation, S0 P04c); under option B of DB-10 also in phase 4 between entities | phases 1 to 3: prepared results discarded, nothing to restore; phase 4 (option B only): §12.5. The batch Cancel is always global; v1 has no «skip this entity» (DB-21) |
| `BATCH_INTEGRITY_FAILED` | a per-entity rollback leaves the XML different from its pre-entity state, or its XML restoration fails (B4: logged only in the manual operation, global here); or a check of §12.3 step 5 fails | §12.5 |
| `BATCH_PERSISTENCE_FAILED` | the whole-document preflight of §12.3 step 6 fails (DB-11) | §12.5 |
| `BATCH_CONFIRMATION_FAILED` | the Undo store of §12.3 step 7 does not complete within the bounded wait, leaves the manager `degraded`, or does not add exactly one command with the expected XML | neutralization of the pending store (§12.5 step 0), then §12.5 |
| `BATCH_DOCUMENT_CHANGED` | the document, its store or its Undo history differ at the start of phase 4 from what phase 3 assumed, or the manager is not quiescent within the bounded wait | §11.2-like refusal if detected before step 2 of §12.2; otherwise §12.5 |
| `BATCH_INTERNAL_ERROR` | any unexpected `RuntimeException` or `Error` in phase 4, **including one raised inside a per-entity creation** | §12.5. In batch mode the service does not map an unexpected exception to the per-entity `CONSTRUCTION_REJECTED` as its manual catch-all does (`DxfReferenceConversionService.create`, final `catch`); only the typed causes of §11.1 and injected test causes are per-entity (DB-24) |

A `VirtualMachineError` is not a control path (`cedg-reference-store/v1` §5.3 kind 5): the
limits of §15 exist to prevent it; if one occurs the orchestration attempts the rollback and
reports, and no guarantee is claimed.

## 12. Transaction (finalized on S0 evidence)

### 12.1 Principle

The batch is a **composite document operation** (S0 report §6.A and §7, option A). Everything
that can fail or last without the document is done first, off the event thread, without
mutation (phases 1 and 3), so cancellation is a discard. The document is then changed in one
uninterrupted block on the event thread (phase 4), which creates every construction through
the existing per-entity route without storing Undo points, stores **one** verified Undo point
carrying an immutable companion that lists the references the batch admitted, and finally
installs the store by a non-throwing swap. Any global failure inside the block restores the
state captured at its start.

Composing today's primitives is rejected by the evidence (S0 P01, P04b', P09): N Undo steps,
history pruned beyond 100 states, references outside Undo, and a cancellation with pending
asynchronous stores that later resurrect cancelled constructions as orphans. Per-entity
commits wrapped in snapshots (S0 §6.B) are rejected: one Undo step only below 100 entities and
only with shared Undo-manager changes. The Insert File machinery (S0 §6.C) is kept only as
last-resort recovery.

The upstream Undo managers and the kernel are not changed (encargo §8.3). The companion lives
in the GeoCeDG-owned `GeoCeDGUndoManager` (B6). This contradicts the approved wording of
`cedg-reference-store/v1` (§0, §7, §13, §16) and ADR 0044 (decisions 1 and 7); the amendments
are proposed in Annex A and decided by ADR 0046.

### 12.2 Start of the commit block (event thread, modal dialog)

1. **Quiescence barrier.** Wait, bounded, until `GeoCeDGUndoManager.isQuiescent()` (no pending
   asynchronous store, not `degraded`); otherwise refuse with `BATCH_DOCUMENT_CHANGED` before
   any change (precedent: Insert File).
2. **Capture:** construction Undo XML; document UUID; the saved **flag** (not `isSaved()`, B9);
   the session state restored by Insert File (`GeoCeDGDocumentInsertion.restoreSession`:
   current file, working and hidden layers, active view, mode, selection, step, script
   blocking); the live store snapshot (reference); the Undo command list and cursor.
3. **Candidate snapshot:** live store + the batch's references (ids minted per §7.1), in file
   order, appended, with the visibility of §6.2; checked once more against the station budget.
   It is **not** published: the conversion service reads it through a
   `DxfReferenceStoreSnapshotProvider` over the candidate (B4).
4. **Suspensions:** the batch creation mode of the service (no `storeUndoInfo`); the
   Construction Protocol add/remove notification (`setNotifyConstructionProtocolViewAboutAddRemoveActive(false)`,
   B8); update scripts and event listeners as the Undo load does (`EventDispatcher.disableListeners`,
   S0 C4, risk R7). Every suspension is resumed in a `finally` path.

### 12.3 Create, check and confirm

5. For each entity with a prepared result, in file order: create through the service in batch
   mode — route R2, block, self-check, per-entity rollback on failure. A recoverable failure
   gives `KEPT_AFTER_FAILURE` and the batch continues (§11.1); a residual trace or a failed XML
   restoration is `BATCH_INTEGRITY_FAILED`. Then the batch checks: the Undo history is unchanged
   (no store happened); the construction holds the captured objects plus exactly the created
   ones; no construction names an id outside the store candidate; zero orphans.
6. **Persistence check** (DB-11): the whole document with the candidate store is written in
   memory and validated by the existing archive preflight without tessellation; a failure is
   `BATCH_PERSISTENCE_FAILED`. Measured cost 1.2–4.2 s for up to 10 000 small references and
   400 constructions (S0 P11); not measured at the full budget.
7. **Confirmation point.** Resume the Construction Protocol notification and refresh the view
   once; store **one** Undo point; wait, bounded, for quiescence; verify that the command list
   gained exactly one command whose public XML is the one captured for it and that the manager
   is not `degraded` (precedent `GeoCeDGDocumentInsertion`, own store check); then register the
   companion `BatchStoreDelta` for **that `UndoCommand`** (§12.4). Any other outcome is
   `BATCH_CONFIRMATION_FAILED`; because this store is asynchronous, a store that has not landed
   by the end of the wait is **still pending** and is neutralized before the rollback (§12.5
   step 0).
8. **Store swap.** Install the candidate snapshot by a non-throwing reference swap and mark the
   document modified; listeners are notified safely (B2, S0 P10). From here the batch is
   `COMMITTED`; no step after 7 can fail. Resume listeners and scripts; report (§14).

### 12.4 Undo and Redo

The companion `BatchStoreDelta` is immutable at confirmation: a batch token (in memory, never
persisted) and, for each reference the batch added, its id, its record and its index in the
candidate snapshot. It is **not** an `AppState` subclass: with control layouts the inherited
manager creates its private `ControlLayoutFileState` (B6b), which GeoCeDG cannot extend. It is
held in a side table of `GeoCeDGUndoManager` keyed by the identity of the verified
`UndoCommand` of step 7, independent of the state class (plain, native Locus V2 or control
layout). Entries are disposed by diffing the side table against the live command list in the
GeoCeDG overrides that already observe every history change (`pruneStateList`,
`commitUndoBaseline`, `attach`, `undo`, `redo`, store notification): an entry whose command is
no longer in the history (Redo pruned, capacity, baseline, document transition) is dropped
with its retained records (S0 P02 showed a leak if it outlives its state). No inherited Undo
class is changed; if the implementation finds that one must be, it stops (§19).

| Transition | Rule |
|---|---|
| Undo across the batch state | the construction XML of the previous state is loaded by the existing path; **after** it succeeds, the companion's references still in the live store are retained with their current record (renames, visibility and export preference included) and index, and removed by one non-throwing swap. A reference the user removed meanwhile (outside Undo) is not retained. If the XML load fails, the store is not touched (S0 P02, P06) |
| Redo across the batch state | **before** loading: refuse, with a message and nothing changed (cursor included), when a retained id is in the live store (`BATCH_REDO_ID_CONFLICT`) or when the store with the retained records reinserted would exceed the budget (`STORE_BUDGET_EXCEEDED`) (DB-6; S0 P05d, P07). Otherwise load the XML by the existing path and, after it succeeds, reinsert the retained records at their indices, clamped, in ascending order (DB-7), by one non-throwing swap. Same ids, never re-minted |
| Any other Undo/Redo transition | never touches the store (`cedg-reference-store/v1` §7, unchanged) |
| Undo/Redo across several states | each crossed batch state applies its own rule, in order |
| Failure of the crossing | the GeoCeDG override itself restores cursor and history on a failed load (the existing restoration of `runOwnedHistoryOperation` covers only histories with a native Locus V2 state, B6) and leaves the store untouched |
| Pruning, capacity, baseline, document transition | companions are disposed with their states and their retained ids stop being reserved (§7.1); the store is unaffected (§7.1 of the store contract governs transitions) |

Undo and Redo mark the document modified as any Undo does and never restore «saved» (B9,
inherited). Measured on the prototype: Undo 14–30 ms and Redo 0.6–1.9 s for 400 references
(4 000 objects) (S0 P12). Records retained for Redo keep their tessellation alive while the
state exists (`DEBT-INTEROP-TESS-MEM` relation, risk R5).

### 12.5 Global rollback

Target: the state captured in §12.2. The live store was never changed before step 8, so:

0. **Neutralize a pending confirmation store** (only after step 7 started). Under the
   manager's lock, as Insert File does (B6c, S0 T3): `detach()` the history, prepare and
   commit a temporary baseline (this advances the inherited history generation, so the pending
   store body discards its state when it runs, `UndoManagerD.java:90-93`, and resets the GeoCeDG
   pending accounting), then `attach()` exactly the **captured** command objects and cursor and
   delete the temporary baseline and any extra command that had landed. Only public or
   GeoCeDG-owned methods are used; no inherited class changes. Without this step the late
   store would add a command with the batch XML and call `notifyUnsaved()` after the rollback
   (`UndoManagerD.java:96-102`), the resurrection pattern of S0 P04b';
1. remove the batch's created objects in reverse order (exact and instance-preserving, S0 P03);
2. compare the construction Undo XML with the captured one; if it differs, reprocess the
   captured XML (exact in XML and labels; recreates instances, S0 P04b, P05a). **Limit:**
   `processXMLString` rejects XML carrying a control layout (B7), and S0's fixtures had neither
   control layouts nor native Locus V2 Undo states; in such documents this step is unavailable
   or unproven, the same holds for the XML restoration of the per-entity rollback, and the
   batch relies on step 1 alone (a residual difference then goes to the last resort below).
   Whether construction mode is offered there is DB-23;
3. restore the UUID, the session state of §12.2 step 2 (`restoreSession` pattern) and the saved
   flag; reinstall the captured store snapshot by a non-throwing swap (a no-op when, as
   designed, it never changed);
4. verify the Undo command list (the captured objects) and cursor equal the captured ones, and
   that the manager is quiescent;
5. resume every suspension.

If steps 0 to 4 fail, recover from a native snapshot through the native transaction, or enter
the Insert File isolation (S0 §6.C, T3/T4), and report a serious error; never leave a silently
partial document (§19). A native snapshot cannot be taken after the fact (the pre-batch state
is gone): either it is captured at §12.2 step 2 on every batch (cost 1.2–4.2 s and up to
117 MiB of live heap in S0 P11, close to the narrow C-4 margin) or the last resort is the
isolation alone (save a copy, reopen or close) (DB-22). This path was not probed (§17.2).

### 12.6 Saved state

`COMMITTED` marks the document modified (construction and store). `CANCELLED`, `REFUSED` and
`ROLLED_BACK` leave the saved flag exactly as captured: a saved document stays saved, a
modified one stays modified (S0 P04a, P08). The only Undo store of the batch is the
confirmation store of step 7; no other store runs during the batch. If that store fails or
times out, it may still be pending, so the rollback neutralizes it **before** restoring the
flag (§12.5 step 0): it then discards itself and cannot add a command or call
`notifyUnsaved()` later. BT-39 tests exactly this «late store after rollback» case.

### 12.7 Events and concurrency

Phases 1 and 3 are pure and run on a worker; their Cancel sets a flag polled before each
evaluation. Under option A of DB-10, phase 4 runs on the event thread in one pass under the
application-modal dialog, with the suspensions of §12.2 step 4; it does not yield. Under option
B it yields after each entity and polls Cancel, keeping the suspensions active across yields,
and a Cancel goes to §12.5 (BT-6b). S0 did not prove a safe yield
between entities (S0-P7): Desktop has no autosave, but presentation timers, scripts and
animation listeners could act on a free event thread. Consequence: the dialog cannot repaint
during phase 4; it shows a «confirming…» text before the block starts. Linear extrapolation
(not measured) gives about 1.5 to 2 minutes for 10 000 small references; `BATCH_OBJECTS_MAX`
bounds this duration.

### 12.8 Reconciliation with the S0 prototype

| Point | S0 prototype | This contract | Reason |
|---|---|---|---|
| Store during creation | candidate installed before creating, captured snapshot reinstalled on rollback | candidate read through a provider, published only at step 8 | the service already reads through its provider (B4), so the live store never changes before confirmation and the rollback has no store step to fail; reinstalling the captured snapshot stays as a harmless check (§12.5 step 3) |
| Rollback primitive | reprocess the captured XML | reverse removal first, XML reprocess only if a difference remains | both exact in XML (S0 P03, P04b); removal keeps pre-existing instances, reprocess recreates them |
| Suspending Undo | `Kernel.setUndoActive(false)` or a batch mode | batch mode of the service, and the history checked unchanged at step 5 | S0 §7 item 2 prefers the batch mode; `setUndoActive` is a global flag |
| Companion form | registered through `captureUndoXML`/`createUndoState` (S0 §9) or keyed by `UndoCommand` (probe) | side table keyed by the verified `UndoCommand`, disposed by history diff | the inherited `ControlLayoutFileState` is private and cannot carry a companion (B6b) |
| Failed or late confirmation store | not probed | neutralized by detach + temporary baseline + re-attach before the rollback (§12.5 step 0) | the asynchronous store could otherwise land after the rollback (B5, B6c) |

## 13. Persistence and provenance

- **No new persisted data.** Each construction carries the provenance block
  `approximationProvenance version="1"` of `dxf-spline-approximation/v1` §10 unchanged (grammar,
  attributes, `referenceId`, `tolerance = ε_r`, `constantsVersion`); each reference is an
  ordinary record of `cedg-reference-store/v1` §5 unchanged. The native document format, the
  store schema and the family grammar do not change.
- **No batch history.** No batch id, batch report or failure is written to the document or
  the store (D-R1-5); the companion lives only in the Undo history, which is not persisted.
- **Save and reopen** (S0 P06). After a `COMMITTED` batch, Save writes the store and the
  constructions; after Undo of the batch, Save writes neither; reopen rebuilds both without the
  DXF file, with zero orphans and the same ids and blocks. A reopened document starts a new
  Undo history, so it cannot undo the batch.
- **Export.** `cedg-reference-export/v1` §6 resolves each reference from `Construction` and the
  store as they are after the batch, its Undo or its Redo; the resolver is unchanged
  (proposed precision B-EXP-1, Annex A).

## 14. Per-entity result and aggregate report

**Per entity:** ordinal, handle and layer (provenance), outcome (§9), typed cause, and when
admitted the reference id and display name; when a construction exists its label, `operation`,
and for an approximation `q`, `N_A`, `ε_r`, `floorDecides`, rounds, control points,
`residualMax` (`SAMPLE_RESIDUAL`), `errorEstimate` (`ESTIMATED`), `boundStatus`; the number of
`-0.0` replaced for a conversion.

**Aggregate:** file provenance and the import report of `dxf-spline-reference/v1` §15; mode
and parameters; counts by outcome and by cause; terminal state and its cause; elapsed time
(informative).

The report is deterministic for fixed input except ids, labels and time. It is kept **in memory
only** for the last batch of the document (DB-15), shown compact with **Details…**, discarded
with the document, never saved, exported or put in Undo; the session report of A-DXF1 receives
one summary line per batch, not one per entity. Wording never says «certified» for an
estimate: «approximated, error ≤ ε estimated on a held-out set».

## 15. Resource limits

| Limit | Value | Source |
|---|---|---|
| file size, entity count | `FILE_BYTES_MAX` 64 MiB, `SPLINE_ENTITIES_MAX` 10 000 | `dxf-spline-reference/v1` §4.1 |
| store | 10 000 references, 1 500 000 values, configurable; checked for the whole batch before admission | `cedg-reference-store/v1` §5.3 |
| memory of the store cycle | C-4 accepted under reading (a), 50 % of 1 GiB for the measured corpora, not universal | AD-1, AD-5 |
| tessellation memory | not bounded; unchanged | `DEBT-INTEROP-TESS-MEM` |
| work per approximation | `W_EVAL_MAX = 10^7`, `R_MAX`, `STAG` | `dxf-spline-approximation/v1` §8 |
| **objects created by one batch** | `BATCH_OBJECTS_MAX`, counted as Σ over planned constructions of `(c + 4)` objects (`c` control points, plus knot list, point list, degree and curve: S0 §10 first bullet and P09 `geosPerRef = 10` for `c = 6`); an approximation counts `N_A + 4` before its fit. The `Σ(c + 2)` of the N0 draft, echoed in S0 §10 («o similar»), undercounts by two per construction and is withdrawn: `c + 4` is the measured count. Value fixed by the author on measurement (DB-12) | new, this contract |

The store budget is not a viable bound for constructions: at 1 500 000 values a batch of
convertible references could create about 300 000 objects, with an Undo XML of the order of
170 MB per state (S0 §10, extrapolated, not measured), beyond the narrow C-4 margin. S0
measured up to 400 references / 4 000 objects (linear, 8–12 ms per 6-point reference with the
suppression of B8). `BATCH_OBJECTS_MAX` is checked in phase 3 on the planned constructions; a
batch above it is refused as a whole (`BATCH_OBJECT_LIMIT_EXCEEDED`, the message giving the
counts and offering «references only»); never a prefix. The implementing increment measures
time, heap and Undo-state size at 1 000 and 10 000 references and at the proposed limit before
the author fixes the value. The batch has no total work limit of its own; phase 3 is
sequential; parallel fitting is a later optimization that needs a benchmark (AGENTS §17).

## 16. Interface

- **Entry:** the existing «Import DXF reference…» flow gains, after the units and
  transformation dialog, a mode choice with `REFERENCES_ONLY` preselected (DB-13). No new
  geometric tool; the reference manager and the manual operations are unchanged.
- **Dialog:** mode; approximation on/off; `q`; `N_A`; tolerance mode with `f` (showing that
  `10^-5` is the AX-D6 proposal) or `ε_abs` in the document unit; hide converted references;
  a preview of counts (admitted, convertible, approximable, neither, not imported) and of
  `BATCH_OBJECTS_MAX` use. Invalid values are refused in the dialog with the typed cause.
- **Progress:** application-modal; during phases 1 and 3 the phase, entities processed / total,
  counts by outcome so far and **Cancel**; under option A of DB-10, before phase 4 the text
  «confirming, cannot be cancelled» and Cancel disabled; under option B, progress and Cancel
  stay live during phase 4.
- **Result:** one compact summary line per outcome, **Details…** (per-entity table and
  causes), **Open reference manager**; a refused Redo shows its cause. Texts localized EN/ES
  through the existing resources; maturity without a novelty flag, branch-only until the
  author's closeout (D-R1-10 pattern, DB-16).

## 17. S0 answers and residual risks

### 17.1 Answers (S0 report §11)

S0 evidence (probe outputs, logs, probe sources, init script) is preserved, ignored by Git, in
`artifacts/agent/dxf-batch-s0-evidence/` of the worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`;
21 files re-verified against its `SHA256SUMS.txt` (SHA-256
`a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`), 0 mismatches. Probe ids
`Pnn` in this contract refer to `evidence/Pnn-*.txt` there.

| Id | Question | S0 answer | Disposition in this contract |
|---|---|---|---|
| S0-P1 | one confirmed Undo store from a quiescent manager | **yes**: barrier, one store, bounded wait, one new command (`historyDelta=1`); a failing asynchronous body is swallowed (B5) but shows as `degraded`; failure injection **not probed** | §12.2 step 1, §12.3 step 7; injection is a required test (BT-9) |
| S0-P2 | immutable companion without upstream change | **yes by code** (U7 pattern); the probe modelled it outside the manager, keyed by `UndoCommand`; it leaks if not disposed with its state. N0 review: the `AppState`-subclass form fails with control layouts (B6b) | §12.4: side table keyed by `UndoCommand`, disposal by history diff; disposal tested (BT-37); upstream impact «none expected», a needed inherited change is a stop (§19) |
| S0-P3 | crossing detection; Redo refused before load | **yes**: delta after the load; Redo refused with cursor intact for budget and duplicate id | §12.4 |
| S0-P4 | exact rollback primitive | reverse removal exact per entity (instances kept); XML reprocess exact for the batch (instances recreated); UUID kept when restored; selection and mode **not measured** | §12.5 with reverse removal first and the `restoreSession` pattern; BT-6, BT-27 |
| S0-P5 | creation without implicit Undo stores | **yes**: no store or prune during the batch; per-entity rollback exact mid-batch | §12.2 step 4, §12.3 step 5 |
| S0-P6 | saved state | exact if the **flag** is captured and restored; inherited Undo/Redo never restore «saved» | §12.6 |
| S0-P7 | safe yielding between entities | **not measured**; recommendation: one pass, Cancel only in preparation | §12.7, DB-10 |
| S0-P8 | preflight with candidate store | **yes**, 1.2–4.2 s up to 10 000 small references and 400 constructions; full budget not measured | §12.3 step 6, DB-11 |
| S0-P9 | scale | O(N²) without the view suppression, linear with it; 100 and 400 measured; 1 000 and 10 000 **not** | §12.2 step 4, §15, DB-12 |
| S0-P10 | store swaps | **yes**: `install` is non-throwing and does not mark modified; removal and reinsertion by ids work as swaps | §12.3 step 8, §12.4 |
| S0-P11 | last-resort recovery | feasible by code (Insert File T3/T4); **not probed** | §12.5 last paragraph; BT-33 |
| S0-P12 | access rule | `RuntimeFeatureService.mayCreateLocusV2` | §6.1 |

### 17.2 Residual risks and required tests

Not probed by S0 and therefore required evidence of the implementing increment:

- injected failure **and timeout** of the asynchronous confirmation store, with the
  neutralization of §12.5 step 0, and the absence of any late command or `notifyUnsaved()`
  after the rollback (R2; BT-9, BT-39);
- last-resort recovery (S0-P11; BT-33);
- time, heap and Undo-state size at 1 000 and 10 000 references and at the proposed
  `BATCH_OBJECTS_MAX` (R1; BT-35);
- restoration of selection, mode and views after an XML reprocess (R3; BT-6);
- **documents with control layouts or native Locus V2 Undo states**: S0's fixtures had neither;
  `processXMLString` rejects control-layout XML, so the XML step of the global and per-entity
  rollback is unavailable there and the companion must coexist with `ControlLayoutFileState` and
  `NativeFileAppState` (R6; BT-6, BT-36). If exact rollback cannot be shown in these documents,
  construction mode is refused in them (DB-23) or the implementation stops (§19).

Other recorded risks: retained records and tessellations while a Redo state exists (R5);
scripts or listeners reacting to additions during the block (R7). Safe yielding of the event
thread (S0-P7) is required only under option B of DB-10 (BT-32, BT-6b).

## 18. Tests and smokes

Cases `BT-1` to `BT-39` (with `BT-6b` under option B of DB-10) and the author smoke script `SMK-1` to `SMK-8` of the
[validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md),
at unit, Desktop and smoke level; the S0 probes P02 to P08 and P12 (P04b' as a negative
regression of the naive route) become registered Desktop tests (S0 report §14). Non-regression:
A-DXF0, RC, EXP and DXF1 suites; F3 and CU7 Undo-manager suites; the manual procedure.
Author smoke (future, with the author's DXF files): import references only and see no Undo
step; batch with conversion only; batch with approximation; read the report; Undo removes
references and constructions in one step; Redo restores them with the same ids and labels;
save and reopen before and after Undo; cancel during a long fit and see the previous document
intact, saved state included; export afterwards.

## 19. Stop conditions

Stop and report if the implementation needs: a change to any inherited or shared Undo class
(`UndoManager`, `UndoManagerD`, `DefaultUndoManager`, `UndoCommand`, `FileAppState`,
`ControlLayoutFileState`), the kernel, `Construction`, `MyXMLio`, `MyXMLHandler`, the store
schema, the family grammar or the provenance grammar — such a need also requires a
`VERIFICATION_ESCALATION_REQUEST` and an author decision before code (DB-18); references
inside `Construction`, the construction XML or the DAG; an identity inferred from coordinates
or data; a confirmation that cannot be verified as exactly one Undo command, or a pending
confirmation store that cannot be neutralized (S0-P1, §12.5 step 0); a global failure that
cannot restore the captured state (S0-P4) and has no last-resort recovery (S0-P11), including
in documents with control layouts or native Locus V2 states unless construction mode is
refused there (DB-23); a Redo that cannot restore references and constructions
together (S0-P3); a loss of persistence or traceability; a change to the fitting method or its
constants; a commit block whose duration or memory at the author's `BATCH_OBJECTS_MAX` cannot
be kept within the measured heap. The contradiction with the approved `cedg-reference-store/v1`
is itself a stop condition until the author decides Annex A (DB-2).

## 20. Decisions

Open decisions are listed, with options, recommendations and the S0 evidence, in the
[author decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md)
(DB-1 to DB-24). None is fixed by this candidate.

## Annex A — Proposed amendments (text proposed here; not applied)

One coherent set, reconciling the N0 draft with the text proposed by S0 (report §8). It is
needed only if the author adopts this contract with the Undo model of §12 (DB-3). Wording to add
is quoted; the approved texts stay untouched until the author decides.

**B-RC-1 — new `cedg-reference-store/v1` §7.3** (S0 text, with this contract's references):

> **§7.3 Batch import step.** A DXF batch import confirmed by `cedg-dxf-batch-import/v1` in mode
> `REFERENCES_AND_CONSTRUCTIONS` is the single exception to the rows *Import* and *Undo / Redo*
> of §7. Its confirmation stores exactly one Undo step of the construction history, and that
> step carries an immutable in-memory companion listing, by `id`, the references the batch
> admitted. Undo across that step, after the previous construction state has been loaded
> successfully, removes from the store the listed references still present and retains their
> current records (name, visibility and export preference included); a listed reference removed
> meanwhile by the user is not retained. Redo across that step first refuses, changing nothing,
> when a retained `id` is already in the store or when the store with the retained records would
> exceed the budget of §5.3; otherwise it loads the construction state and reinserts the retained
> records with the same `id`s, never minted again. While a retained record can be redone, its
> `id` counts as in use for minting (§6). The companion is never written to the document, to the
> construction XML, to the clipboard or to the export; it is discarded with its Undo step (Redo
> pruned, history capacity, baseline, document transition). Undo and Redo of any other step, and
> every other store operation (import of references only, show, hide, rename, remove,
> preference), stay outside Undo as §7 states. References remain external data: the companion
> creates no `GeoElement`, no DAG entry and no construction dependency.

| Id | Contract, section | Proposed text |
|---|---|---|
| B-RC-2 | `cedg-reference-store/v1` §0, «… is not part of `Construction`, of its XML, of Undo/Redo …» | «… is not part of `Construction` or of its XML, is not part of Undo/Redo **except for the batch step of §7.3**, …» |
| B-RC-3 | §7, rows «Import» and «Undo / Redo» | append to each: «(exception: §7.3)» |
| B-RC-4 | §6, «redraw on collision at minting» | «redraw on collision at minting, against the ids of the store and the ids retained by §7.3» |
| B-RC-5 | §13, «Unchanged:» list | «… `doParseXML`, **the inherited** Undo managers (`GeoCeDGUndoManager`, GeoCeDG-owned, applies the companion of §7.3), `SpatialIdentityRegistry`, …» |
| B-RC-6 | §16, «a change to `MyXMLHandler`, Undo or spatial identity» | «a change to `MyXMLHandler`, the inherited Undo managers, any Undo behavior of references other than §7.3, or spatial identity» |
| B-ADR44-1 | ADR 0044, decisions 1 and 7, and Consequences, first bullet («… `MyXMLHandler`, `getFullXML`, `doParseXML` and Undo are unchanged») | decisions 1 and 7: add «except the batch step of `cedg-reference-store/v1` §7.3, decided by ADR 0046»; Consequences: «… `doParseXML` and the inherited Undo managers are unchanged; `GeoCeDGUndoManager` (GeoCeDG-owned) carries the batch companion of `cedg-reference-store/v1` §7.3 (ADR 0046)» |
| B-IMP-1 | `dxf-spline-reference/v1` §11, «In every version, import is not a construction step, adds no Undo entry …» | append: «A batch of `cedg-dxf-batch-import/v1` in mode `REFERENCES_AND_CONSTRUCTIONS` is the exception: its admission and its constructions form one Undo step (`cedg-reference-store/v1` §7.3); the reader itself still mutates nothing.» |
| B-IMP-2 | §17, stop condition «the import would mutate `Construction`, its XML or its Undo history» | «the **reader** would mutate …; the batch confirmation of `cedg-dxf-batch-import/v1` is governed by that contract» |
| B-AX-1 | `dxf-spline-approximation/v1` §13.1, «Creation is **one Undo step** containing the inputs, the `BSpline` and its block.» | append: «Inside a batch of `cedg-dxf-batch-import/v1`, every creation of the batch belongs to the batch's single Undo step and stores none of its own; atomicity, block and self-check are unchanged.» |
| B-EXP-1 | `cedg-reference-export/v1` §6.2 item 2 «(store, outside Undo)» and §6.6 | §6.2: «(store, outside Undo except the batch step of `cedg-reference-store/v1` §7.3)»; §6.6 new row: «batch import with constructions; its Undo and Redo — states recomputed; Undo of the batch removes references and constructions together, Redo restores both» |
