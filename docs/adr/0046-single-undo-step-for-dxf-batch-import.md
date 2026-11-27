# ADR 0046 — One Undo step for a DXF batch import spanning references and constructions

- Status: **PROPOSED — PENDING AUTHOR REVIEW.** `selfApproved=false`. Written by
  `PRE-G9B-MAINT-A-DXF-BATCH-N0` on 2026-11-27 with the candidate contract
  [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md). Proposal is not
  acceptance and acceptance would not be implementation: `PRE-G9B-MAINT-A-DXF-BATCH` needs its
  own authorization on an exact base. Built on `PRE-G9B-MAINT-A-DXF-BATCH-S0`
  ([report](../validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); evidence in
  `artifacts/agent/dxf-batch-s0-evidence/`, `SHA256SUMS.txt` SHA-256 `a1c3094e…7764`, plus
  `SHA256SUMS-addendum.txt` `57f62909…1df3` for the unlisted `logs/cleanup-compile.log`).
  **Revision 3 (2026-11-27)** follows the author's focal resolution: the non-cancellable
  creation block of revision 2 is withdrawn; the decision is now a composite document
  transaction with a brief atomic commit. **Revision 4** integrates S0-R2
  (`artifacts/agent/dxf-batch-s0-r2-evidence/`, `SHA256SUMS.txt` SHA-256 `58b00561…c550`): the
  B1 protocol (in its S4 form) and the complete-state rollback are demonstrated on a probe model;
  the exact commit route is demonstrated only for one reference and its full commit was never
  timed at scale (the scale figures reload undefined curves: lower bounds). **Revision 5**
  follows the independent focal review of `7bbc86615` (those figures relabelled; quiescence wait
  outside the monitor; the probed splice order; identity minting and Redo refusal returned to
  open decisions). The contract is `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL
  DECISION` (contract §12.9) and this ADR stays proposed until the author takes DB-25.
- Date: 2026-11-27.
- Authorization of the design work: author instruction «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 —
  Encargo A» (2026-11-27), §7, §8, §9 and §13 (A-2).
- Base: `5a14f806e29244fe68611d87353620731dac27b3`.
- Related: ADR 0044 (decisions 1 and 7, which this ADR would qualify), ADR 0043, ADR 0045,
  ADR 0016; `cedg-reference-store/v1` §0, §7, §13, §16; `dxf-spline-approximation/v1` §9, §13.1.

## Why an ADR is needed

ADR 0044 decides that imported references are «never in Undo/Redo» (decision 1) and that
«store state is document state outside Undo» (decision 7). The author decided on 2026-11-27
that a DXF batch import with constructions is **one Undo step** whose Undo removes «las
referencias y construcciones incorporadas por ese lote» and whose Redo restores them with the
same identities. That cannot be met without qualifying an accepted architectural decision, so
the change is recorded as a decision with its alternatives, not only as contract text. The
rest of the batch (orchestration, options, report, limits) composes accepted decisions and
needs no ADR.

## Context

- References live in the document store (`geocedg_references.xml`), outside `Construction`
  and its XML (ADR 0044). The ordinary Undo history stores construction XML only
  (`cedg-reference-store/v1` F5).
- A-DXF1 creates each construction as one Undo step and keeps the reference unchanged
  (`dxf-spline-approximation/v1` §13).
- `GeoCeDGUndoManager` (GeoCeDG-owned, extends the upstream `UndoManagerD`) already carries an
  immutable companion on an Undo state for native Locus V2 snapshots (`NativeFileAppState`),
  moved and disposed with that state.
- The author's instruction prefers «una operación documental compuesta que prepare los
  resultados y confirme el lote de forma controlada» and forbids general changes to the Undo
  managers without demonstrated need (§8.3).
- S0 established (report §2, §3.1): the Desktop Undo store is asynchronous, prunes Redo,
  swallows its exceptions and is counted by `GeoCeDGUndoManager` (`isQuiescent`, `degraded`);
  the history holds at most 100 states; composing N manual operations gives N Undo steps, leaves
  the references outside Undo, and, when cancelled with pending stores, resurrects cancelled
  constructions as orphans (P01, P04b', P09); creating N constructions in the live document
  grows quadratically because of the Construction Protocol view, and its existing suppression
  switch removes that cost (P09, P10, P12; two sizes measured, no global complexity claimed); a
  prototype of revision 2 met the eight invariants of the instruction (P02 to P08), but created
  the constructions in a non-cancellable block that the author rejected.

## Decision (proposed)

1. **Composite document transaction** in the author's eight steps (contract §5): read, admit and
   classify; prepare references; compute conversions and approximations; prepare constructions,
   identities and provenance in an **auxiliary document** (a copy of the live one); validate
   globally; commit atomically; one Undo record; publish. Steps 1 to 5 publish nothing and stay
   cancellable (Cancel = discard). The commit is one event-thread event: cancel cut-off,
   freshness check (abort if the live document changed since the copy), generation barrier,
   reload of the auxiliary whole construction (the only exact route known, shown for one
   reference: element fragments leave the curves undefined), batch command stored into the
   temporary history, splice of the original prefix and the batch command as the linearization
   point, store swap; success is declared only once the state is stable (contract §5.3, §12.5).
   Its brevity bounds the admissible batch size, which is unknown until measured (contract
   §12.9, DB-25: D-c first). Who mints labels and spatial identities is open (DB-25). The non-cancellable
   creation block of revision 2 is withdrawn by author decision (DB-10).
2. **Store delta companion.** That Undo command carries an immutable companion listing, by id,
   the references the batch admitted (record and index). It is held in a side table of the
   GeoCeDG Undo manager keyed by the `UndoCommand` (not an `AppState` subclass, because the
   inherited `ControlLayoutFileState` is private), disposed when the command leaves the history,
   never written into the construction XML, never persisted.
3. **Crossing rule.** Undo across the batch state removes, after the construction XML has
   loaded, the companion's references still present (captured with their current presentation
   state); Redo across it first checks ids and budget, refusing atomically on conflict (an
   exception to decision 4 submitted to the author as DB-6), then
   loads the XML and reinserts the captured records with the same ids. Every other Undo/Redo
   transition leaves the store alone. Ids retained for Redo count as in use when minting.
4. **No late task of a cancelled transaction publishes (B1).** Proposed protocol (contract
   §12.7): quiescence awaited outside the manager's monitor and re-checked under it (refusal,
   never absorption of a foreign store), generation barrier (`detach()`, temporary baseline:
   generation +1), batch command into the temporary history and splice of the original prefix
   plus the batch command as the linearization point, and on any rollback a **closing baseline**
   (generation +1) and `attach()` of the original history before the saved flag is restored.
   Demonstrated on a probe model in its S4 form, on a simple document (S0-R2 R2.2: every §6.1
   case identical after the late thread finished; without the closing baseline the batch
   resurrects); product-level tests BT-39 to BT-47 and BT-50 required. The mechanism was chosen
   by comparison, not deduced: its acceptance is part of DB-17.
5. **Complete rollback.** The temporary baseline is the rollback log; restoration goes through
   the native Undo reader, which restored control layout, native Locus V2 inputs, selection,
   file, UUID and saved flag on a probe model (S0-R2 L2, without deterministic control of a late
   store); generic XML replay is not used (it refuses control-layout documents). Other metadata
   and a deterministic late-store variant on a control-layout document are required (BT-36,
   BT-46).
6. **References-only stays outside Undo.** The existing import, and every other store
   operation (rename, show, hide, preference, remove), keep ADR 0044 decision 7 unchanged
   (recommended in decision DB-4 of the sheet).
7. **Semantic separation unchanged; delimited extension.** References never become
   `GeoElement`, DAG nodes, dependencies or `Construction` objects; the companion is
   document-model data in the Undo history, created only by the batch transaction and by no
   other store operation.

## Shared-semantics analysis (encargo §8.3)

| Item | Content |
|---|---|
| Contract affected | `cedg-reference-store/v1` §0, §6, §7 (new §7.3 and the rows Import and Undo/Redo), §13, §16; ADR 0044 decisions 1 and 7; `dxf-spline-reference/v1` §11, §17; `dxf-spline-approximation/v1` §13.1; `cedg-reference-export/v1` §6.2, §6.6 (proposed texts B-RC-1 to B-EXP-1, contract Annex A). Also the observable GeoCeDG Undo behavior of the batch step. No kernel contract: geometric semantics, the DAG, identity and serialization are unchanged |
| Minimal integration point | (a) `GeoCeDGUndoManager`: the B1 protocol (generation barrier and closing baseline with its existing `detach()`/`attach()` and the public baseline methods; an additive synchronous store of the batch command through inherited protected members), a side table `UndoCommand → companion`, the crossing rule in its `undo()`/`redo()` overrides (restoring cursor and history itself on failure), disposal by diffing the table against the live history; (b) `GeoCeDGDxfReferenceSession`: candidate snapshot, publish, remove-by-ids and reinsert as non-throwing swaps, minting against retained ids; (c) `DxfReferenceConversionService`: used unchanged against an auxiliary document fed by the candidate store, with unexpected exceptions mapped to a global failure by the orchestration; (d) a new batch model package outside the kernel and a Desktop controller with the state machine of contract §5.3. Existing public switches are only called (`setNotifyConstructionProtocolViewAboutAddRemoveActive`, `EventDispatcher.disableListeners`), never modified |
| Alternatives | below |
| Upstream impact | **none expected**: the design uses only protected or public methods of `UndoManagerD` that the GeoCeDG manager already overrides or calls (S0 §9), and a side table instead of extending the private `ControlLayoutFileState`. If the implementation finds that any inherited or shared Undo class (`UndoManager`, `UndoManagerD`, `DefaultUndoManager`, `UndoCommand`, `FileAppState`, `ControlLayoutFileState`), `MyXMLio`, `MyXMLHandler`, `Construction` or the kernel must change, it stops and files a `VERIFICATION_ESCALATION_REQUEST` for an author decision (contract §19, DB-18) |
| Persistence | none: the companion lives in the Undo history, which is not persisted; a document saved after the batch holds its references and constructions, after its Undo neither (S0 P06) |
| Compatibility risks | Undo of a batch also changes the store, new for users of A-DXF0-RC (guide); a Redo can be refused by budget or id conflict (message); retained records keep tessellations alive while a Redo state exists (`DEBT-INTEROP-TESS-MEM`); composition with `NativeFileAppState` and `ControlLayoutFileState`; documents with metadata other than control layouts and native Locus V2 not yet probed; the B1 protocol demonstrated only on a probe model; the commit is brief only up to about 2 000 objects on the test JVM and the exact route is shown for one reference (contract §12.9, DB-25); the auxiliary preparation's thread confinement not proved |
| Regression tests | the RC suites (RC-9 Undo never touches the store for ordinary steps; RC-15), A-DXF1 Undo cases (AP-1, AP-4, AP-8, NUM-4), EXP transitions (RX-7), F3 and CU7 Undo-manager suites (`NativeFileAppState`, recovery), control-layout Undo suites, plus the batch cases BT-5 to BT-9, BT-12 to BT-16, BT-34 to BT-49 of the batch matrix and the applicable S0 and S0-R2 probes turned into registered tests (negative regressions: naive route, barrier without closing baseline, fragment import) |

## Alternatives

| Alternative | Reason for rejection |
|---|---|
| Undo of the batch removes only the constructions; references stay | contradicts author decision 3 and invariant «Undo único» |
| A separate «Undo import» action in the reference manager | not «un único paso Undo»; two histories for one user action |
| Whole-store snapshot on every Undo state | Undo of an unrelated construction step would silently revert later store edits (renames, imports, removals); reverses ADR 0044 decision 7 globally |
| Whole-store snapshot only on the batch state (before/after) | Undo or Redo would silently revert store edits made after the batch (S0 P06: a rename made outside Undo is lost) |
| References written into the construction XML or `Construction` (`R-d`) | not authorized; contradicts ADR 0044 and the import contract |
| A general change of the upstream Undo managers (multi-entry Undo states) | not needed: the GeoCeDG hooks suffice (S0 §9); broad upstream change forbidden without demonstrated need (AGENTS §3.1, encargo §8.3) |
| Per-entity commits wrapped in a batch snapshot and stitched (`stitchToNext`) (S0 §6.B) | one Undo step only below 100 entities (`MAX_CAPACITY`), stitching of snapshot commands is a shared Undo-manager change, references still outside Undo, late asynchronous stores break cancellation and the saved state |
| Composing N manual operations | N Undo steps, history pruned at 100, references outside Undo, orphan resurrection after cancellation (S0 P01, P04b', P09) |
| Creating the constructions in the live document as one non-cancellable block (revision 2) | rejected by the author on 2026-11-27: a prolonged non-cancellable phase under «Processing» narrows decision 5 |
| Incremental confirmation in the live document with a complete rollback log | not rejected: alternative D-b of contract §12.9 (DB-25); it blanks the canvas (views detached) or shows partial constructions, contrary to «no publicar parciales», and the event-thread isolation between chunks is not probed; not recommended |
| Importing prepared element fragments into the live document | not exact: the curves stay undefined without their `geocedgSpatial` records (S0-R2 R2.5); and an unchecked import redefined a user object |
| Insert File machinery as the normal path (S0 §6.C) | does not provide the store delta; a verified native snapshot on every batch costs 1.2–4.2 s and up to 117 MiB; its isolation (save a copy, reopen, close) is kept only as the last resort if the native restoration fails; the rollback log is the temporary baseline of the generation barrier (S0-R2 L2) |

## Consequences

- If accepted with the contract, the amendments of the contract's Annex A are applied in the
  adoption increment, with status pointers in ADR 0044.
- The guides explain that Undo after a batch import removes its references and constructions
  together, while the references-only import and store edits stay outside Undo.
- `PRE-G9B-MAINT-A-DXF-BATCH` tests the crossing rule against every existing Undo-manager suite.

## Status boundary

This ADR stays **proposed** until the author accepts it explicitly.
