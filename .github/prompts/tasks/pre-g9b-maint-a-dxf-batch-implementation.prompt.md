# GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH: automatic DXF batch import with conversion and optional approximation

**CANDIDATE TASK PROMPT — PENDING AUTHOR REVIEW — IMPLEMENTATION NOT AUTHORIZED.** Written by
`PRE-G9B-MAINT-A-DXF-BATCH-N0` (author instruction «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo
A», 2026-11-27, §9 and §13 A-2). It becomes executable only after **two separate author acts**:
(1) the normative adoption of `cedg-dxf-batch-import/v1`, ADR 0046 and the amendments of the
contract's Annex A (decisions DB-1, DB-2, DB-17 of the
[decision sheet](../../../docs/validation/pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md));
and (2) an implementation authorization that names an **exact base commit and tree**
(decision DB-20). Until both exist, nothing in this file authorizes code, tests, registry
changes or commits. Where this prompt and the adopted contracts disagree, the contracts and the
author's instruction prevail.

```text
selfApproved = false; authorApproved = false; implementationAuthorized = false
PHASE_KIND   = PRODUCT INCREMENT — ORCHESTRATION OUTSIDE THE KERNEL (import adapter, Desktop, GeoCeDG Undo companion)
DEPENDS_ON   = cedg-dxf-batch-import/v1 ADOPTED; ADR 0046 ACCEPTED; Annex A amendments APPLIED
               (incl. cedg-reference-store/v1 §7.3); PRE-G9B-MAINT-A-DXF-BATCH-S0 REVIEWED
               (answers S0-P1..S0-P12, report §11; evidence artifacts/agent/dxf-batch-s0-evidence/,
               SHA256SUMS.txt a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764);
               DB-10 (cancellation option) and DB-23 (control layouts) answered; RC, EXP, DXF1 in the base
RESERVED     = BATCH_OBJECTS_MAX is fixed only by the author (DB-12), provisionally before code and
               confirmed or revised on this increment's measurements; the constants
               bspline-param-lsq-constants/v1 are not edited
```

<!-- geocedg-field: objective -->
## Objective

Implement `cedg-dxf-batch-import/v1` as adopted: the mode choice of the existing «Import DXF
reference…» flow (`REFERENCES_ONLY` preselected and byte-for-byte the current import);
the mode `REFERENCES_AND_CONSTRUCTIONS` with the phases of §5: read and prepare off the event
thread without mutation (Cancel = discard), then the commit block on the event thread
(§12.2, §12.3: quiescence barrier, capture, candidate snapshot read through the service
provider, suspension of the Construction Protocol notification and of listeners and scripts,
per-entity creation in batch mode, integrity and persistence checks, one verified Undo store,
non-throwing store swap), uninterrupted or cancellable between entities as the author decides
in DB-10 (option A narrows author decision 5 and needs its express acceptance); the
neutralization of a failed or late confirmation store before any rollback (§12.5 step 0); classification by the existing `DxfConversionOffer`; exact
conversion and optional approximation through the existing `DxfReferenceConversionService` and
pure library with the per-reference tolerance of §6.3; per-entity atomicity and continuation
(§11.1); global refusal and global rollback (§11.2, §11.3, §12.5); the `BatchStoreDelta`
companion and the crossing rule of §12.4, with minting against ids retained for Redo (§7);
saved state (§12.6); per-entity and aggregate report (§14); `BATCH_OBJECTS_MAX` with the
author's value (§15); dialog, progress, cancel and result (§16), localized EN/ES; cases `BT-1`
to `BT-39` (and `BT-6b` under option B of DB-10) of the
[validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md),
including the S0 probes P02 to P08 and P12 turned into registered tests; the smoke guide for
`SMK-1` to `SMK-8`. The manual procedure stays unchanged.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = INTEGRATED_PHASE (frozen by the author's
               explicit declaration before implementation, DB-18; verification-levels.md §12.8)
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION (CORE + FOCUSED)
INTEGRATION_COVERAGE = GeoCeDGUndoManager serves every GeoCeDG document: F3, CU7 and
               control-layout Undo suites, RC, EXP, DXF1 and the manual conversion
GUIDE_IMPACT = UPDATE; FINAL = NOT PROPOSED; AUTHOR_SMOKE = SMK-1..SMK-8
ESCALATION = any need to touch inherited/shared Undo classes, MyXMLio or the kernel: stop and
               file a VERIFICATION_ESCALATION_REQUEST for an author decision; never escalate silently
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- **Exact commit and tree: to be named by the author's implementation authorization (DB-20).**
  That base must contain the adopted contract, the accepted ADR 0046, the applied Annex A
  amendments, the S0 characterization report and the INTEROP increments (RC, EXP, DXF1 and, if
  the roadmap requires it, INTEROP-UX-R1). The N0 design base
  `5a14f806e29244fe68611d87353620731dac27b3` (tree `8b8c5a21201b1436883ce32c8b1a019c2e396b33`)
  is context only, not the implementation identity.
- Branch `phase/pre-g9b-maint-a-dxf-batch`; sibling worktree `GeoCeDG-wt-maint-a-dxf-batch`.

## Authority and evidence hierarchy

1. `AGENTS.md` (§1, §3, §4, §5, §9, §16, §17), current code, tests and serialization contracts
   at the base.
2. `geocedg/specs/import/dxf-batch-import.md` as adopted; `reference-store.md`,
   `dxf-spline-reference.md`, `dxf-spline-approximation.md` (AX-D6, D-INT-1, KD-1),
   `geocedg/specs/curves/bspline-2d.md`, `geocedg/specs/export/dxf-reference-export.md`, with
   their Annex A amendments; ADR 0043, 0044, 0045, 0046; the author's adoption record.
3. The S0 report and the N0 decision sheet with the author's answers.
4. `tools/agent/verify.ps1`, the typed registry, its schemas and `verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

- New pure batch model (plan, classification, per-entity result, aggregate report, options,
  tolerance derivation) in a new package outside the kernel packages, proposal
  `org.geocedg.common.importer.dxf.batch`. The tolerance derivation **reuses**
  `BSplineParamLsq.controlPolygonDiagonal`, `BSplineParamLsq.numericalFloor`,
  `BSplineParamLsq.proposedTolerance` and `BSplineParamLsq.floorDecidesProposal` (no second
  formula); with `f = 10^-5` its result equals `proposedTolerance` bit for bit (BT-24).
- `DxfReferenceConversionService`: one additive batch creation mode without
  `storeUndoInfo`, with a lookup over a candidate snapshot, in which a failed XML restoration of
  the per-entity rollback is reported (global failure) instead of only logged, and an unexpected
  `RuntimeException`/`Error` is a global failure rather than `CONSTRUCTION_REJECTED` (DB-24);
  existing behavior unchanged.
- `GeoCeDGDxfReferenceSession`: candidate snapshot, publish at confirmation, remove-by-ids and
  reinsert-at-indices as non-throwing swaps, minting against ids retained for Redo.
- `GeoCeDGUndoManager`: the `BatchStoreDelta` companion as a side table keyed by the verified
  `UndoCommand` (not an `AppState` subclass: the inherited `ControlLayoutFileState` is private),
  disposed by diffing the table against the live history in the existing overrides; the
  crossing rule in `undo()`/`redo()` restoring cursor and history itself on failure; the
  neutralization of a pending confirmation store with the existing `detach()`/`attach()` and the
  public baseline methods (contract §12.5 step 0); inside the GeoCeDG subclass only. Upstream
  impact: **none expected**; any need to change an inherited or shared Undo class is a stop
  condition (below).
- Calls (not modifications) of existing public switches during the commit block:
  `setNotifyConstructionProtocolViewAboutAddRemoveActive`, `EventDispatcher.disableListeners`,
  script blocking, and the session-restoration pattern of `GeoCeDGDocumentInsertion`.
- Desktop: a batch controller, the mode and parameter dialog, progress and cancel, result and
  details; `GeoCeDGDxfReferenceImport` gains the mode choice; localized resources EN/ES.
- Tests (unit and Desktop) for `BT-1` to `BT-39` (and `BT-6b` under option B of DB-10);
  non-regression of RC, EXP, DXF1, F3, CU7 and the control-layout Undo suites.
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
`UndoCommand`, `FileAppState`, `ControlLayoutFileState`), the kernel, `Construction`, `MyXMLHandler`, `MyXMLio`, `MyXMLioJre`, the store schema and codec grammar,
the `<geocedgBSpline>` grammar and the provenance grammar; references inside `Construction`,
its XML or the DAG; identities inferred from coordinates, digests, handles, layers or order;
the fitting method, its constants and the reader's limits; a certified bound (`MAINT-A-DXF1b`);
weights in the result (`MAINT-A-R`); other DXF entity types; parallel fitting; persisted batch
history; GeoCeDG Classic, Web and API entry points; approved specifications other than the
adopted Annex A texts; `AGENTS.md`, `CLAUDE.md`, canonical prompts; `main`; push, tags,
packaging, version change; `FINAL`; G9B and every other increment.

## Architectural placement

Orchestration, an import adapter and a Desktop feature outside the geometric kernel (AGENTS §4).
The only Undo change is the companion inside the GeoCeDG-owned `GeoCeDGUndoManager` decided by
ADR 0046.

## Required design/specification

`cedg-dxf-batch-import/v1` adopted; ADR 0046 accepted; Annex A applied; S0 reviewed; the
author's value of `BATCH_OBJECTS_MAX`.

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

Focused development: the batch unit and Desktop suites, then the RC, EXP, DXF1, F3 and CU7
Undo-manager suites. Desktop Undo assertions wait for quiescence (stored-listener latch). On the
frozen, clean candidate, in this order, each once:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF-BATCH -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile INTEGRATION -LogDirectory artifacts\agent\<new-name>
```

Commit before `STATIC` (it binds the HEAD identity). Report exact commands, exit codes, run
ids and log paths. Evidence that S0 could not give and this increment must produce before its
closeout (contract §17.2): injected failure and timeout of the asynchronous confirmation store
(BT-9) and a **late confirmation store released after the rollback** that must discard itself
without adding a command or calling `notifyUnsaved()` (BT-39); last-resort recovery (BT-33);
time, maximum heap and Undo-state size at 100, 400, 1 000 and 10 000 references and at the
author's `BATCH_OBJECTS_MAX` (BT-35), recorded with JVM, heap and workstation; restoration of
selection, mode and views after an XML reprocess (BT-6); batch, Undo, Redo and rollback in
**documents with control layouts and with native Locus V2 Undo states** (BT-6, BT-36); under
option B of DB-10, safe yielding (BT-32) before the cancellable block is coded (BT-6b).
`FINAL` is not authorized.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

None today: `implementationAuthorized = false`. After the author's normative adoption and a
separate implementation authorization naming the exact base, the implementation of the adopted
contract only, on its own branch, with local commits; `BATCH_OBJECTS_MAX` stays the author's
value. Silence, general agreement, a technical PASS or a merged S0 are not authorization.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch and local commits only once authorized; no push, merge into `main`, tag, release
or packaging. Promotion only by a later author instruction naming the exact SHA and tree.

## Acceptance and closeout

Final state at most `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE`.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

Technical commits; registry entry and regenerated inventory; verification identities and
receipts; candidate report with the per-case evidence of `BT-1` to `BT-39`, the resource table
and the bootstrap-impact outcome (expected `NO_CHANGE`, with rationale); infrastructure-impact
assessment; smoke guide for `SMK-1` to `SMK-8`; `GUIDE_IMPACT = UPDATE` with the EN/ES guide
changes.

## Stop conditions

Those of `cedg-dxf-batch-import/v1` §19 and of the composed contracts; plus: any need to touch
a forbidden path, in particular any inherited or shared Undo class, `MyXMLio` or the kernel
(this also requires a `VERIFICATION_ESCALATION_REQUEST` and an author decision before code);
a confirmation that is not verified as exactly one Undo command, or a pending confirmation
store that cannot be neutralized before the rollback; a rollback that is not exact in documents
with control layouts or native Locus V2 states while construction mode is offered there
(DB-23); a commit
block that is not linear in the number of entities or whose measured heap at the author's
`BATCH_OBJECTS_MAX` leaves no margin; a cancellation or global failure that does
not meet the restoration oracle of the matrix §0; a Redo that cannot restore references and
constructions together; an identity that would be inferred from data; a loss of persistence or
traceability; a mandatory verification failing for a product defect not resolved; a dirty final
candidate, incomplete or untrusted coverage, a missing or invalid receipt, an identity mismatch;
any request to publish, tag or run `FINAL`.
