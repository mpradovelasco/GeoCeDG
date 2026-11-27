# ADR 0046 — One Undo step for a DXF batch import spanning references and constructions

- Status: **PROPOSED — PENDING AUTHOR REVIEW.** `selfApproved=false`. Written by
  `PRE-G9B-MAINT-A-DXF-BATCH-N0` on 2026-11-27 with the candidate contract
  [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md). Proposal is not
  acceptance and acceptance would not be implementation: `PRE-G9B-MAINT-A-DXF-BATCH` needs its
  own authorization on an exact base. Finalized on the evidence of
  `PRE-G9B-MAINT-A-DXF-BATCH-S0` ([report](../validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md),
  §6 to §9 and §11), which recommends the same option (A) and proposes the store amendment
  merged into the contract's Annex A (B-RC-1, new `cedg-reference-store/v1` §7.3).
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
  constructions as orphans (P01, P04b', P09); creating N constructions is O(N²) because of the
  Construction Protocol view, linear with its existing suppression switch (P09, P10, P12); a
  prototype of the decision below met all eight invariants (P02 to P08).

## Decision (proposed)

1. **Composite operation.** A batch in mode `REFERENCES_AND_CONSTRUCTIONS` prepares its
   results without the document (cancellation is a discard), then, in one uninterrupted
   event-thread block from a quiescent Undo manager, creates its constructions without storing
   Undo points (Construction Protocol notification suppressed by the existing switch), and is
   confirmed by exactly **one** Undo point, verified as exactly one new command.
2. **Store delta companion.** That Undo point carries an immutable companion listing, by id,
   the references the batch admitted (record and index). It is held by the GeoCeDG Undo
   manager, never written into the construction XML, never persisted.
3. **Crossing rule.** Undo across the batch state removes, after the construction XML has
   loaded, the companion's references still present (captured with their current presentation
   state); Redo across it first checks ids and budget, refusing atomically on conflict, then
   loads the XML and reinserts the captured records with the same ids. Every other Undo/Redo
   transition leaves the store alone. Ids retained for Redo count as in use when minting.
4. **Store published last.** Before the confirmation the live store is never changed (the
   conversion service reads a candidate snapshot through its provider); after the confirmed
   Undo store, the store is installed by a non-throwing swap. Global failures therefore have
   one rollback target, the state captured at the start of the block, restored by reverse
   removal, XML reprocess if needed, UUID, session state and saved flag; the Insert File
   recovery machinery is only a last resort.
5. **References-only stays outside Undo.** The existing import, and every other store
   operation (rename, show, hide, preference, remove), keep ADR 0044 decision 7 unchanged
   (recommended in decision DB-4 of the sheet).
6. **Semantic separation unchanged.** References never become `GeoElement`, DAG nodes or
   dependencies; the companion is document-model data in the Undo history, not construction
   data.

## Shared-semantics analysis (encargo §8.3)

| Item | Content |
|---|---|
| Contract affected | `cedg-reference-store/v1` §0, §6, §7 (new §7.3 and the rows Import and Undo/Redo), §13, §16; ADR 0044 decisions 1 and 7; `dxf-spline-reference/v1` §11, §17; `dxf-spline-approximation/v1` §13.1; `cedg-reference-export/v1` §6.2, §6.6 (proposed texts B-RC-1 to B-EXP-1, contract Annex A). Also the observable GeoCeDG Undo behavior of the batch step. No kernel contract: geometric semantics, the DAG, identity and serialization are unchanged |
| Minimal integration point | (a) `GeoCeDGUndoManager`: register the companion through `captureUndoXML`/`createUndoState` (as `NativeFileAppState`, composed with it), apply the crossing rule in its `undo()`/`redo()` overrides, dispose it in the state's `delete()`; (b) `GeoCeDGDxfReferenceSession`: candidate snapshot, publish, remove-by-ids and reinsert as non-throwing swaps, minting against retained ids; (c) `DxfReferenceConversionService`: an additive batch mode without `storeUndoInfo`, whose failed XML restoration is reported instead of logged; (d) a new batch model package outside the kernel and a Desktop controller. Existing public switches are only called (`setNotifyConstructionProtocolViewAboutAddRemoveActive`, `EventDispatcher.disableListeners`), never modified |
| Alternatives | below |
| Upstream impact | none: the hooks are protected methods of `UndoManagerD` already overridden by the GeoCeDG manager (S0 §9); the inherited `UndoManager`, `UndoManagerD`, `MyXMLHandler`, `Construction` and the file format are unchanged |
| Persistence | none: the companion lives in the Undo history, which is not persisted; a document saved after the batch holds its references and constructions, after its Undo neither (S0 P06) |
| Compatibility risks | Undo of a batch also changes the store, new for users of A-DXF0-RC (guide); a Redo can be refused by budget or id conflict (message); retained records keep tessellations alive while a Redo state exists (`DEBT-INTEROP-TESS-MEM`); composition with `NativeFileAppState` and `ControlLayoutFileState`; the asynchronous store failure is only observable as `degraded` and was not injected by S0; the commit block cannot repaint, its duration bounded by the batch object limit |
| Regression tests | the RC suites (RC-9 Undo never touches the store for ordinary steps; RC-15), A-DXF1 Undo cases (AP-1, AP-4, AP-8, NUM-4), EXP transitions (RX-7), F3 and CU7 Undo-manager suites (`NativeFileAppState`, recovery), plus the batch cases BT-9, BT-12 to BT-16, BT-34 to BT-37 of the batch matrix and the S0 probes P02 to P08 and P12 turned into registered tests |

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
| Insert File machinery as the normal path (S0 §6.C) | does not provide the store delta; a verified native snapshot on every batch costs 1.2–4.2 s and up to 117 MiB; kept as last resort only |

## Consequences

- If accepted with the contract, the amendments of the contract's Annex A are applied in the
  adoption increment, with status pointers in ADR 0044.
- The guides explain that Undo after a batch import removes its references and constructions
  together, while the references-only import and store edits stay outside Undo.
- `PRE-G9B-MAINT-A-DXF-BATCH` tests the crossing rule against every existing Undo-manager suite.

## Status boundary

This ADR stays **proposed** until the author accepts it explicitly.
