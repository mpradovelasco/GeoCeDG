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
               SHA256SUMS.txt a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764)
               and S0-R2 REVIEWED (evidence artifacts/agent/dxf-batch-s0-r2-evidence/, SHA256SUMS.txt
               58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550); DB-25 decided and,
               if D-a, the focused evidence of D-c (exact route at the admitted sizes) reviewed; the
               contract NO LONGER in state BLOCKED ON EXPLICIT ARCHITECTURAL DECISION (today it is);
               RC, EXP, DXF1 in the base
AUTHOR_DECIDED = DB-10 (2026-11-27): cancellation with complete rollback stays available while the
               import is shown as in progress; no prolonged non-cancellable phase
RESERVED     = T_COMMIT_MAX and BATCH_OBJECTS_MAX are fixed only by the author (DB-25, DB-12) on
               S0-R2 measurements and re-measured here; bspline-param-lsq-constants/v1 not edited
```

<!-- geocedg-field: objective -->
## Objective

Implement `cedg-dxf-batch-import/v1` as adopted: the mode choice of the existing «Import DXF
reference…» flow (`REFERENCES_ONLY` preselected and byte-for-byte the current import);
the mode `REFERENCES_AND_CONSTRUCTIONS` as the composite document transaction of §5 and §12:
steps 1 to 5 (read, admit, classify; prepare references; compute conversions and
approximations; prepare constructions, identities and provenance in an **auxiliary document**,
a copy of the live one; global validation) on a worker, publishing nothing and cancellable
throughout (Cancel = discard); step 6 as one event-thread event `E_commit` within the author's
`T_COMMIT_MAX`: cancel cut-off, freshness check (abort before mutation if the live document
changed since the copy or an Undo store is pending; quiescence awaited by the worker outside the
Undo manager's monitor and re-checked under it; a foreign store is never absorbed), generation
barrier, reload of the auxiliary whole construction (never element fragments), the batch's
single `UndoCommand` stored into the temporary history and verified, then the splice of the
original prefix plus that command as the linearization point (step 7; the S4 order), store swap
(§12.5, §12.7); labels and spatial identities minted as the author decides in DB-25; the complete rollback of §12.8 (temporary baseline
through the native Undo reader, closing baseline, re-attachment, saved flag last) for any
failure before the linearization point, declared only after every pending task finished or was
invalidated; step 8 publishing the result only once the state is stable; the user-interface state machine and cancellation protocol of §5.3; classification by
the existing `DxfConversionOffer`; exact conversion and optional approximation through the
existing service and pure library with the per-reference tolerance of §6.3; per-entity
atomicity and continuation (§11.1); global refusal (§11.2); the `BatchStoreDelta` companion and
the crossing rule of §12.6, with minting against ids retained for Redo (§7); the resource policy
of §15 with the author's values; dialog, progress, cancel and result (§16), localized EN/ES;
cases `BT-1` to `BT-50` of the
[validation matrix](../../../docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md),
including the applicable S0 and S0-R2 probes turned into registered tests; the smoke guide for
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
  amendments, the S0 characterization report with its S0-R2 revision and the INTEROP increments (RC, EXP, DXF1 and, if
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
- The auxiliary document (a frameless GeoCeDG application loaded with a copy of the live
  document, views detached, Undo suspended) in which `DxfReferenceConversionService`, fed by the
  candidate store, prepares each construction atomically (route R2, block, self-check); the
  orchestration maps an unexpected `RuntimeException`/`Error` to a global failure, never to
  `CONSTRUCTION_REJECTED` (DB-24, deduced); the service's existing behavior unchanged.
- `GeoCeDGDxfReferenceSession`: candidate snapshot, publish at confirmation, remove-by-ids and
  reinsert-at-indices as non-throwing swaps, minting against ids retained for Redo.
- `GeoCeDGUndoManager`: the `BatchStoreDelta` companion as a side table keyed by the verified
  `UndoCommand` (not an `AppState` subclass: the inherited `ControlLayoutFileState` is private),
  disposed by diffing the table against the live history in the existing overrides; the
  crossing rule in `undo()`/`redo()` restoring cursor and history itself on failure; the B1
  protocol of contract §12.7 (quiescence awaited outside the monitor and re-checked under it,
  refusal if a store is pending; generation barrier with the existing `detach()` and the public
  baseline methods; the batch command stored into the temporary history — optionally by an
  additive synchronous store through inherited protected members — and verified before the
  splice of the original prefix plus the batch command as the linearization point; closing
  baseline and `attach()` on rollback; saved flag restored after the
  closing baseline); inside the GeoCeDG subclass only. Upstream impact: **none expected**; any
  need to change an inherited or shared Undo class is a stop condition (below).
- The complete-state rollback of contract §12.8 (temporary baseline through the native Undo
  reader); never generic XML replay; Insert File isolation only as the last resort.
- The freshness check of contract §5.3 and §12.5 step 2 (Undo history activity, construction XML
  digest, store identity), aborting before any mutation.
- Calls (not modifications) of existing public switches during `E_commit`:
  `setNotifyConstructionProtocolViewAboutAddRemoveActive`, `EventDispatcher.disableListeners`,
  script blocking, and the session-restoration pattern of `GeoCeDGDocumentInsertion`.
- Desktop: a batch controller, the mode and parameter dialog, progress and cancel, result and
  details; `GeoCeDGDxfReferenceImport` gains the mode choice; localized resources EN/ES.
- Tests (unit and Desktop) for `BT-1` to `BT-50`, with the negative regressions of S0-R2 (naive
  route, barrier without closing baseline, fragment import, unchecked concurrent edit);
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
`UndoCommand`, `FileAppState`, `ControlLayoutFileState`), the kernel, `Construction`,
`MyXMLHandler`, `MyXMLio`, `MyXMLioJre` (all may be called, none modified), the store schema
and codec grammar,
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

`cedg-dxf-batch-import/v1` adopted and not blocked; ADR 0046 accepted; Annex A applied; S0 and
S0-R2 reviewed; the author's values of `T_COMMIT_MAX` and `BATCH_OBJECTS_MAX`.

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
ids and log paths. Required evidence before closeout, re-measured on the product: nothing
published during steps 1 to 5 (matrix §0); the cancellation protocol and its race with the
cut-off (BT-7); the B1 discriminating cases of the focal resolution §6.1, each observed after
every pending task finished or was invalidated (BT-39 to BT-47), the linearization splice as a unit with injected failures (BT-50); last-resort recovery (BT-33);
exactness of the whole-construction reload and `E_commit` duration against `T_COMMIT_MAX` at
every admitted size up to the author's `BATCH_OBJECTS_MAX`, in the product configuration, with
the cost split of contract §15.2, maximum heap and Undo-state size (BT-35), recorded with JVM,
heap and workstation, with no complexity claim; thread confinement of the auxiliary preparation
(BT-48); freshness against concurrent edits (BT-49); complete-state restoration in **documents
with control layouts, native Locus V2 Undo states and other metadata** (BT-6, BT-36, BT-46).
`FINAL` is not authorized.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

None today: `implementationAuthorized = false`. After the author's normative adoption and a
separate implementation authorization naming the exact base, the implementation of the adopted
contract only, on its own branch, with local commits; `T_COMMIT_MAX` and `BATCH_OBJECTS_MAX`
stay the author's values. Silence, general agreement, a technical PASS or a merged S0 are not authorization.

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
receipts; candidate report with the per-case evidence of `BT-1` to `BT-50`, the resource table
and the bootstrap-impact outcome (expected `NO_CHANGE`, with rationale); infrastructure-impact
assessment; smoke guide for `SMK-1` to `SMK-8`; `GUIDE_IMPACT = UPDATE` with the EN/ES guide
changes.

## Stop conditions

Those of `cedg-dxf-batch-import/v1` §19 and of the composed contracts; plus: any need to touch
a forbidden path, in particular any inherited or shared Undo class, `MyXMLio` or the kernel
(this also requires a `VERIFICATION_ESCALATION_REQUEST` and an author decision before code);
anything published to the active document or the store during steps 1 to 5; a cancellable
«Importing…» state shown while the commit runs, or a success shown before the state is stable;
an `E_commit` that exceeds `T_COMMIT_MAX` at the author's `BATCH_OBJECTS_MAX`; a commit route
that leaves any curve undefined or is not exact at an admitted size; a commit that does not
detect a change of the live document since preparation; a confirmation
that is not exactly one verified Undo command; any batch-owned asynchronous task able to publish
after a cancellation or rollback; a rollback that does not restore the complete prior state
(observed after pending tasks finished) in any document class where construction mode is
offered (DB-23); measured heap at the author's limit that leaves no margin; a cancellation or
global failure that does not meet the oracle of the matrix §0; a Redo that cannot restore references and
constructions together; an identity that would be inferred from data; a loss of persistence or
traceability; a mandatory verification failing for a product defect not resolved; a dirty final
candidate, incomplete or untrusted coverage, a missing or invalid receipt, an identity mismatch;
any request to publish, tag or run `FINAL`.
