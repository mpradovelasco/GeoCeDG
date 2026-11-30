# GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH: automatic DXF batch import with conversion and optional approximation

**TASK PROMPT — CONDITIONALLY AUTHORIZED; EFFECTIVE FOR I0 SINCE THE N2 CONDITIONAL ADOPTION RECORD (2026-11-30, [record](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md), adopted candidate `8087c35a25551065c783a52144f9587687537481`); I1 ONLY AFTER THE DOCUMENTED I0 → I1 GATE.** Former status: The author instruction «GeoCeDG —
PRE-G9B-MAINT-A-DXF-BATCH — Consolidación normativa, adopción condicionada, prueba vertical e
implementación» (2026-11-29; verbatim in the
[N1 decision record](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n1_decision_record.md),
annex A) authorizes, conditionally and in sequence, N1 (consolidation), N2 (independent audit and
conditional adoption), I0 (vertical pilot in a real Desktop window) and I1 (complete
implementation). This prompt becomes effective for I0 only once the N2 conditional adoption record
exists and names the exact adopted SHA, and for I1 only once the I0 → I1 gate of the contract §18.1
is documented as passed. It is an authorization of execution, not an approval of results. Written by
`PRE-G9B-MAINT-A-DXF-BATCH-N0` (author instruction «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo
A», 2026-11-27, §9 and §13 A-2) and revised by `PRE-G9B-MAINT-A-DXF-BATCH-S0-R3` (author
authorization of 2026-11-29, §12), then aligned with the author decision DB-33 of 2026-11-29
(«Decisión autoral DB-33», which authorizes its incorporation into this future prompt and does not
by itself authorize the implementation), and aligned in N1 with the decisions DB-25a, DB-32, DB-34
and DB-35 and the ratification of DB-33. The two acts it used to wait for are now covered by that
instruction: (1) the normative adoption of `cedg-dxf-batch-import/v1`, ADR 0046 and the focal
amendments of the contract's Annex A (DB-1, DB-2, DB-17 of the
[decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md)),
authorized only conditionally and recorded in N2 if the nine conditions of §4.1 of the instruction
hold; and (2) the implementation authorization (DB-20), whose exact base is the SHA adopted in N2.
Until the N2 record exists, nothing in this file authorizes code, tests, registry changes or
commits. Where this prompt and the adopted contracts disagree, the contracts and the author's
instruction prevail.

```text
selfApproved = false; authorApproved = false
implementationAuthorized = CONDITIONAL (author instruction of 2026-11-29: I0 after the N2 record,
               I1 after the documented I0 -> I1 gate; never an approval of results)
PHASE_KIND   = PRODUCT INCREMENT — ORCHESTRATION OUTSIDE THE KERNEL (import adapter, Desktop, GeoCeDG Undo companion)
DEPENDS_ON   = cedg-dxf-batch-import/v1 ADOPTED UNDER EXPRESS CONDITIONAL AUTHOR AUTHORIZATION
               (revision 8 or later, N2 record); ADR 0046 ACCEPTED in the same record; Annex A
               amendments APPLIED (incl. cedg-reference-store/v1 §7.3 and the revised B-AX-1);
               S0 REVIEWED (evidence artifacts/agent/dxf-batch-s0-evidence/, SHA256SUMS.txt
               a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764), S0-R2 REVIEWED
               (artifacts/agent/dxf-batch-s0-r2-evidence/, SHA256SUMS.txt
               58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550) and S0-R3 REVIEWED
               (artifacts/agent/dxf-batch-s0-r3-evidence/, manifest in the S0-R3 report §20);
               DB-25a, DB-32, DB-34 and DB-35 decided and DB-33 ratified in N1 (2026-11-29); DB-25b and
               DB-27 superseded by the author's policy of 2026-11-29; the joint DB-25 review and the
               N2 audit REVIEWED; RC, EXP, DXF1 and INTEROP-UX-R1 in the base
AUTHOR_DECIDED = DB-10 (2026-11-27): cancellation with complete rollback stays available while the
               import is shown as in progress; policy of 2026-11-29: estimate with uncertainty and
               explicit acceptance, no duration-based refusal, R-c budgets and family preconditions unchanged;
               DB-33 (2026-11-29, ratified in N1): option A, progressive display of provisional
               constructions under strict transactional and semantic isolation, demonstrated route by
               route (contract §1.6, §1.7, §12.11); N1 (2026-11-29): DB-25a A2-I conditioned on the
               isolation, DB-32 estimate and acceptance, DB-34 real-window vertical pilot first, DB-35
               no undue effect outside the document (contract §1.7, §12.12, §18.1)
RESERVED     = memory admission without a fixed fraction of the heap: refuse before any mutation only
               when the calibrated prediction says the operation, its rollback or a later reload cannot
               complete in the available heap (DB-12, corrected in N2); no numeric object limit; the slice budget is an
               experimental target calibrated in the product, never a refusal criterion or a universal
               bound; bspline-param-lsq-constants/v1 not edited; FINAL not authorized
```

<!-- geocedg-field: objective -->
## Objective

Implement `cedg-dxf-batch-import/v1` as adopted: the mode choice of the existing «Import DXF
reference…» flow (`REFERENCES_ONLY` preselected and byte-for-byte the current import); the mode
`REFERENCES_AND_CONSTRUCTIONS` as the composite document transaction of §5 and §12: steps 1 to 5
(read, admit, classify; prepare references; compute conversions and approximations; prepare
constructions in an **auxiliary host** that is never the active document — route R2, block,
persistence self-check, pure data out, in a hidden helper of the Insert File pattern created, used
and released on the event thread in time-bounded slices; global validation and the safety
**admission** of §15.2), publishing nothing and cancellable throughout (Cancel = discard, declared
once the helper is released); the **estimate** with its uncertainty and the user's explicit
acceptance before any mutation, asked again whenever a later estimate exceeds the accepted upper
bound, also during the confirmation (§5.3, §12.9, DB-32); every event carrying the per-document **transaction token** (§5.3);
step 6 as the incremental confirmation of §12.5: `E_begin` (token and freshness, generation
barrier with refusal or one deferral, DB-29, when a foreign Undo
store is pending, recovery snapshot, suspension of kernel Undo, Construction Protocol notifications,
listeners and scripts — animations, playback and timers suspended since the acceptance —, every
document operation, shortcut, drop, window lifecycle action and API entry point refused by the
central guard), time-bounded **slices** creating the prepared
constructions in the live document by route R2 through an additive batch mode of
`DxfReferenceConversionService` (labels and spatial identities minted by the live document, the
objects provisional, visibly distinguished and isolated under the conditions of §12.11, DB-33),
Cancel processed between slices,
per-curve verification bit for bit with the self-check repeated on the live objects, then the
final phase with a critical section minimal by content: the provisional appearance removed, then
in one monitor hold the batch's single `UndoCommand` stored synchronously into the temporary
history and verified, the quiescence re-check and the splice of the original prefix plus that
command as the linearization point (step 7), every temporary command outside the final history
deleted; store swap (§12.5, §12.7); the complete rollback of §12.8 (temporary baseline — never the current state — through the
native Undo reader, listeners suspended again after every load, closing baseline, re-attachment,
then store, UUID, file, selection, mode, active view, Construction Protocol step, script blocking
and saved flag; every load failure reported instead of the inherited fallback to the current
position) for any Cancel, dismissal or failure before the linearization point, declared only after
every pending task finished or was invalidated and the restoration certificate held, with the
Insert File isolation and the recovery snapshot of `E_begin` as last resort (§12.8); the
**isolation of the provisional objects** demonstrated by a route-by-route inventory with one test
per route and a central transaction guard, never by menu state alone (§12.11); no partially
confirmed document saved or exported by any route (§13); step 8 publishing the result only once the state is stable; classification by the
existing `DxfConversionOffer`; exact conversion and optional approximation through the existing
service and pure library with the per-reference tolerance of §6.3; per-entity atomicity and
continuation (§11.1); global refusal (§11.2); the `BatchStoreDelta` companion and the crossing
rule of §12.6, with minting against ids retained for Redo (§7); dialog, progress, cancel and
result (§16), localized EN/ES; no undue effect outside the document (§12.12: prevention, isolation
of the restoration's colour-index consumption inside its own event, Undo temporary files and the
auxiliary host left behind by no exit); the implementation gates of §18.1 (I0 vertical pilot in a
real window first — every DB-34 item at level W —, then I1); cases `BT-1` to `BT-70` of the
[validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md),
including the applicable S0, S0-R2 and S0-R3 probes turned into registered tests; the real-window
smoke `SMK-9` run with a real Desktop window harness; the smoke guide for `SMK-1` to `SMK-9`. The
manual procedure stays unchanged.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = INTEGRATED_PHASE (planning label for STATIC +
               PHASE + INTEGRATION in the current executable registry; author instruction of
               2026-11-29 §8, DB-18 resolved by derivation)
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION (CORE + FOCUSED)
INTEGRATION_COVERAGE = GeoCeDGUndoManager serves every GeoCeDG document: F3, CU7 and
               control-layout Undo suites, RC, EXP, DXF1 and the manual conversion
GUIDE_IMPACT = UPDATE; FINAL = NOT PROPOSED; AUTHOR_SMOKE = SMK-1..SMK-9
ESCALATION = any need to touch inherited/shared Undo classes, MyXMLio, the spatial identity
               registry, the kernel, upstream drawing code or any upstream route not foreseen by
               the contract: stop that part, present the minimal change, its alternatives and its
               compatibility tests for an author decision; never escalate silently
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- **Exact commit and tree: the consolidated normative candidate adopted in N2, as named by the N2
  conditional adoption record (DB-20).** The implementation branch descends from it and keeps its
  history and the published code. That base contains the adopted contract, the accepted ADR 0046,
  the applied Annex A amendments, the S0 report with its S0-R2 revision, the S0-R3 report, the N1
  record and the INTEROP increments (RC, EXP, DXF1, INTEROP-UX-R1). The S0-R3 characterization base
  `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (tree `83f74bdecd4e1125b4254503a368addb34c93007`) and
  the N0 design base `5a14f806e29244fe68611d87353620731dac27b3` are context only, not the
  implementation identity.
- Branch `phase/pre-g9b-maint-a-dxf-batch`; sibling worktree `GeoCeDG-wt-maint-a-dxf-batch`.

## Authority and evidence hierarchy

1. `AGENTS.md` (§1, §3, §4, §5, §9, §16, §17), current code, tests and serialization contracts
   at the base.
2. `geocedg/specs/import/dxf-batch-import.md` as adopted; `reference-store.md`,
   `dxf-spline-reference.md`, `dxf-spline-approximation.md` (AX-D6, D-INT-1, KD-1),
   `geocedg/specs/curves/bspline-2d.md`, `geocedg/specs/export/dxf-reference-export.md`, with
   their Annex A amendments; ADR 0043, 0044, 0045, 0046; the author's adoption record.
3. The S0 and S0-R3 reports and the decision sheet with the author's answers.
4. `tools/agent/verify.ps1`, the typed registry, its schemas and `verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

- New pure batch model (plan, classification, per-entity result, aggregate report, options,
  tolerance derivation, admission model) in a new package outside the kernel packages, proposal
  `org.geocedg.common.importer.dxf.batch`. The tolerance derivation **reuses**
  `BSplineParamLsq.controlPolygonDiagonal`, `BSplineParamLsq.numericalFloor`,
  `BSplineParamLsq.proposedTolerance` and `BSplineParamLsq.floorDecidesProposal` (no second
  formula); with `f = 10^-5` its result equals `proposedTolerance` bit for bit (BT-24).
- The auxiliary host: a hidden helper created by `AppGeoCeDG.newInsertionHelper` and released by
  `releaseInsertionHelper` (rules H-1 to H-3), views detached, Undo inactive, never the active
  document, created, used and released on the event thread in time-bounded slices, released before
  any terminal state; in it the service, fed by the candidate store, prepares and self-checks each
  construction atomically; the orchestration maps an unexpected `RuntimeException` or non-memory
  `Error` to a global failure (DB-24) and a `VirtualMachineError` to `BATCH_RESOURCE_EXHAUSTED`.
- `DxfReferenceConversionService`: an **additive** batch-creation mode that builds the route R2
  objects and the block in a given construction without the per-entity XML capture, Undo store or
  live rollback, and returns the created objects for verification and self-check; the existing
  methods unchanged.
- `GeoCeDGDxfReferenceSession` (the reference-id minting authority): candidate snapshot with ids
  minted against the live ids, the batch ids and the ids retained for Redo, publish at
  confirmation, remove-by-ids and reinsert-at-indices as non-throwing swaps.
- `GeoCeDGUndoManager`: the `BatchStoreDelta` companion as a side table keyed by the verified
  `UndoCommand`, disposed by diffing the table against the live history in the existing
  overrides; the crossing rule in `undo()`/`redo()` restoring cursor and history itself on
  failure; an additive synchronous store of one command through inherited protected members;
  the B1 protocol of contract §12.7 inside the GeoCeDG subclass only. Upstream impact: **none
  expected**; any need to change an inherited or shared Undo class is a stop condition.
- The complete-state rollback of contract §12.8; never generic XML replay; Insert File isolation
  only as the last resort. The verified recovery archive (`GeoCeDGRecoverySnapshot.capture`,
  unchanged) is captured in its own event at the end of step 5, before any mutation, with the
  colour-index isolation around its preflight load; a failure refuses before mutation. The
  restoration certificate reuses `Certificate.serializableDifferences` plus label-based checks, never
  `sameInstances`; the restoration restores the highest layer used (`App.restoreMaxLayerUsed`) and
  re-resolves the line-reference memory and the ISO-A border link by label. No `GgbAPID` subclass:
  the API is made unreachable by blocking every script and suspending every listener.
- The control of effects outside the document (contract §12.12, DB-35) in GeoCeDG-owned code: the
  isolation of the colour-index consumption of the restoration's native reload through the public
  `AutoColor` API inside that single event (never a blind restore, never outside a critical section
  the transaction owns), the deletion of the temporary Undo files, the disposal of the auxiliary
  host with its frames and without preference writes, and the inventory of any comparable effect.
- Calls (not modifications) of existing public switches during the confirmation:
  `setNotifyConstructionProtocolViewAboutAddRemoveActive`, `EventDispatcher.disableListeners`,
  script blocking, `Kernel.setUndoActive` (never `App.setUndoActive`), and the session-restoration
  pattern of `GeoCeDGDocumentInsertion`.
- Desktop: a batch controller with the state machine and token of §5.3, the mode and parameter
  dialog, progress and cancel («Importación en curso — cambios provisionales» / «Import in
  progress — provisional changes»), «Recuperando el documento…» / «Recovering the document…»,
  «Finalizing», result and details; `GeoCeDGDxfReferenceImport` gains the mode choice; localized
  resources EN/ES.
- Isolation of the provisional objects (DB-33, §12.11), in GeoCeDG-owned code: a **central
  transaction guard** consulted by every document operation, keyboard shortcut, drop, window
  lifecycle action, script and API entry point reachable while the batch is open; the provisional
  appearance and its replacement by the definitive one before the batch command is stored; the
  verification of the restoration before a cancellation or failure is declared; and the **route
  inventory** (route, code location, control, test) as a deliverable. A route whose control would
  require modifying an inherited or upstream class is controlled through an existing hook or
  public switch; if none exists, stop and file a `VERIFICATION_ESCALATION_REQUEST`.
- Tests (unit, Desktop and real-window level W — registered Desktop tests of the phase selection
  that open real windows and fail, never skip, without a display) for `BT-1` to `BT-70`, with the negative regressions of S0-R2 and S0-R3
  (no closing baseline, no stale-event guard, no quiescence re-check at the linearization point,
  rollback restoring the current state, whole reload on a control-layout document, fragment
  import, Construction Protocol notified) and of the isolation (central guard disabled: a
  non-menu route reaches the provisional state, BT-61); one isolation test per inventoried route;
  a real Desktop window harness for BT-59 and `SMK-9`; non-regression of
  RC, EXP, DXF1, F3, CU7 and the control-layout Undo suites.
- The admission and estimate calibration on the reference workstation, **in a real product window** (BT-35, BT-55, BT-59), with its coefficients,
  margin and environment recorded in the candidate report.
- `PHASE` registration `PRE-G9B-MAINT-A-DXF-BATCH` in `geocedg/specs/operations/verification-registry.json`
  with `repository.boundary-safety`, `compile.shared.semantic`, `compile.desktop.semantic`,
  `workspace-profile.product`, `junit.shared.pre-g9b-maint-a-dxf-batch.semantic` and
  `junit.desktop.pre-g9b-maint-a-dxf-batch.semantic` (pattern of `PRE-G9B-MAINT-A-DXF1`), and the
  JUnit inventory regenerated by the official producers.
- `docs/upstream/modified-files.yml` only if an upstream file is touched with the author's
  consent (expected: none).
- User guides EN/ES, candidate report, smoke guide, closeout evidence.

<!-- geocedg-field: forbidden_scope -->
## Explicitly forbidden scope

The inherited and shared Undo classes (`UndoManager`, `UndoManagerD`, `DefaultUndoManager`,
`UndoCommand`, `FileAppState`, `ControlLayoutFileState`), the kernel, `Construction`,
`MyXMLHandler`, `MyXMLio`, `MyXMLioJre`, `SpatialIdentityRegistry` and `LocusV2PublicOperations`
(all may be called, none modified), the store schema and codec grammar, the `<geocedgBSpline>`
grammar and the provenance grammar; references inside `Construction`, its XML or the DAG;
identities inferred from coordinates, digests, handles, layers or order; generic XML replay of
the live document as commit or rollback route; the fitting method, its constants and the reader's
limits; a certified bound (`MAINT-A-DXF1b`); weights in the result (`MAINT-A-R`); other DXF entity
types; parallel fitting; persisted batch history; GeoCeDG Classic, Web and API entry points;
approved specifications other than the adopted Annex A texts; `AGENTS.md`, `CLAUDE.md`, canonical
prompts; `main`; push, tags, packaging, version change; `FINAL`; G9B and every other increment.

## Architectural placement

Orchestration, an import adapter and a Desktop feature outside the geometric kernel (AGENTS §4).
The only Undo change is the companion and the synchronous batch store inside the GeoCeDG-owned
`GeoCeDGUndoManager` decided by ADR 0046; the only service change is its additive batch mode.

## Required design/specification

`cedg-dxf-batch-import/v1` adopted; ADR 0046 accepted; Annex A applied; S0, S0-R2 and S0-R3
reviewed, the joint DB-25 review and the N2 audit; the N1 decisions DB-25a, DB-32, DB-34 and
DB-35, the ratified DB-33 (contract §1.6, §1.7, §12.11, §12.12, §18.1) and the derivations of the
remaining decisions (N1 decision record §3).

## Geometric invariants and degeneracies

Those of `dxf-spline-approximation/v1` (§4.3, §5.8, §6, §9, §12, §15) for every construction,
unchanged; contract §10: no certified guarantee for `ESTIMATED` results, `SAMPLE_RESIDUAL` and
`ESTIMATED` kept distinct; the eight invariants of the author's instruction §8.1 (contract §1.2).

## Compatibility and serialization

No document format, store schema or grammar change; documents written after a batch are
ordinary R-c documents with A-DXF1 constructions; the Undo history is not persisted; the
references-only import keeps its current behavior.

<!-- geocedg-field: required_checks -->
## Required tests and commands

Stage I0 (vertical pilot, contract §18.1, matrix §4): the focused transactional tests of the pilot
scenarios, the real-window technical smoke, the applicable verification and an independent review
of the pilot before I1. Stage I1: focused development with the batch unit and Desktop suites, then
the RC, EXP, DXF1, F3 and CU7 Undo-manager suites. Desktop Undo assertions wait for quiescence
(stored-listener latch). On the frozen, clean candidate, in this order, each once:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF-BATCH -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile INTEGRATION -LogDirectory artifacts\agent\<new-name>
```

Commit before `STATIC` (it binds the HEAD identity). Report exact commands, exit codes, run
ids and log paths. Required evidence before closeout, re-measured on the product: nothing
published during steps 1 to 5 (matrix §0); the cancellation protocol, the visible cut-off and its
races (BT-5 to BT-8); the late-task, transaction and history cases (BT-39 to BT-47, BT-50 to BT-53, BT-56, BT-57), each
observed after every pending task finished or was invalidated; the slices and event-thread responsiveness (BT-54), the estimate and acceptance (BT-55), the
cancellation during the whole confirmation (BT-58), the isolation of the provisional objects
demonstrated route by route (BT-60, BT-61), their visual distinction and definitive appearance
(BT-62), the verified restoration before a cancellation is declared (BT-63) and, **as the
first gate, the behavior in a real Desktop window (BT-59, DB-34)**, followed by the real-window
smoke `SMK-9` (responsiveness, isolation, Undo/Redo, persistence and cancellation at different
moments); last-resort recovery (BT-33);
end-to-end exactness and the estimate against the measured duration, on nearly empty and preexisting documents, in the
product configuration, with the cost split, maximum heap and Undo-state size (BT-35), recorded
with JVM, heap and workstation, with no complexity claim; thread confinement of the preparation
(BT-48); freshness (BT-49); complete-state restoration in **documents with control layouts,
native point-on-path states and other metadata** (BT-36, BT-46); the effects outside the document
(BT-64, BT-65), the estimate contents and re-acceptance (BT-55, BT-66), the freshness between slices
(BT-67), resource and persistence errors never reported as a cancellation (BT-68), the
linearization point in one monitor hold (BT-69) and the dismissal and key-guard routes (BT-70). `FINAL` is not authorized. The pre-existing
`INFRA_UNIT` rejection on the `assets-manifest.yml` pin stays visible as a debt: it is neither fixed
out of scope nor waived.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

Conditional (author instruction of 2026-11-29): I0 only after the N2 conditional adoption record
names the adopted SHA; I1 only after the I0 → I1 gate of contract §18.1 is documented as passed;
the implementation of the adopted contract only, on its own branch descending from the adopted SHA,
with local commits. The agent may delegate, implement, test and correct focal defects within the
approved design; it may not adopt new scientific decisions, promote undemonstrated guarantees,
replace an author policy with a simpler one, change the architecture after a failed gate or
approve its own results. Silence, general agreement, a technical PASS or a merged characterization
are not authorization.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch and local commits only once authorized; no push, merge into `main`, tag, release
or packaging. Promotion only by a later author instruction naming the exact SHA and tree.

## Acceptance and closeout

Exit states of the author instruction (§13): after I0, at most
`DXF-BATCH-I0 — VERTICAL PILOT VERIFIED — IMPLEMENTATION CONTINUATION AUTHORIZED`; after I1, at most
`DXF-BATCH — IMPLEMENTED AND VERIFIED CANDIDATE — PENDING AUTHOR SMOKE AND APPROVAL`; on a blocker,
`DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION`. Never
`PASS — AUTHOR APPROVED` for the implementation.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

Technical commits; registry entry and regenerated inventory; verification identities and
receipts; the I0 pilot report (scenarios, real-window technical smoke, independent review, gate
outcome); candidate report with the per-case evidence of `BT-1` to `BT-70`, the inventory of effects
outside the document, the isolation route
inventory, the `SMK-9` real-window record, the resource table,
the admission calibration and the bootstrap-impact outcome (expected `NO_CHANGE`, with
rationale); infrastructure-impact assessment; smoke guide for `SMK-1` to `SMK-9`;
`GUIDE_IMPACT = UPDATE` with the EN/ES guide changes.

## Stop conditions

Those of `cedg-dxf-batch-import/v1` §19 and of the composed contracts; plus: any need to touch
a forbidden path, in particular any inherited or shared Undo class, `MyXMLio`, the spatial
identity registry or the kernel (this also requires a `VERIFICATION_ESCALATION_REQUEST` and an
author decision before code); anything published to the active document or the store during
steps 1 to 5; a cancellable «Importing…» state shown while the commit runs, or a success shown
before the state is stable; a slice longer than the slice budget plus one entity, or a non-cancellable phase other than the
final phase and the restoration of an accepted cancellation; a duration used as a cause of refusal;
provisional objects presented or usable as confirmed by any route (tools, scripts, API, document
operations, external observation mechanisms or other consumers), a durable or irreversible change
to a preexisting object while the batch is open, or Save, Export, close, Undo or scripting-API
mutation possible during the confirmation; an inventoried route without control or without test;
an isolation that cannot be demonstrated (stop and present the author an alternative display that
exposes no partially confirmed geometric state — never degrade the guarantee silently); a
cancellation or failure declared complete before the restoration finished and was verified; a
partially confirmed document saved or exported by any route; the real-window gate BT-59 failing;
an undue global mutation left by a cancelled or failed batch, a compensation of a shared global
counter outside a critical section owned by the transaction, or an effect outside the document that
cannot be prevented or isolated without changing an inherited class; a memory or persistence error
reported as a cancellation; an I0 → I1 condition not met (correct within the approved design, or
stop and raise the decision to the author when the correction would change the architecture, the
Undo semantics or the isolation policy); a commit route that leaves any curve undefined or is not exact;
a worker event without the transaction token; a confirmation that is not exactly one verified
Undo command; any batch-owned asynchronous task able to publish after a cancellation or
rollback; a rollback that restores the current state instead of the temporary baseline, or that
does not restore the complete prior state (observed after pending tasks finished) in any
document class where construction mode is offered (DB-23); a batch that runs out of heap where the calibrated admission should have refused it before
any mutation; a cancellation or global failure that does not meet the oracle of the
matrix §0; a Redo that cannot restore references and constructions together; an identity that
would be inferred from data; a loss of persistence or traceability; a mandatory verification
failing for a product defect not resolved; a dirty final candidate, incomplete or untrusted
coverage, a missing or invalid receipt, an identity mismatch; any request to publish, tag or run
`FINAL`.
