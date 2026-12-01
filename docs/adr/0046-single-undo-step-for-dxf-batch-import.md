# ADR 0046 — One Undo step for a DXF batch import spanning references and constructions

- Adoption: **ACCEPTED UNDER EXPRESS CONDITIONAL AUTHOR AUTHORIZATION (2026-11-30)** — [conditional adoption record](../validation/pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md), executing §4.1 of the author instruction of 2026-11-29; the accepted text is revision 11 as in candidate `8087c35a25551065c783a52144f9587687537481`. `selfApproved=false`; never `PASS — AUTHOR APPROVED`. The words «proposed» below record the stage at which they were written.
- Status: **PROPOSED — PENDING AUTHOR REVIEW.** `selfApproved=false`. Written by
  `PRE-G9B-MAINT-A-DXF-BATCH-N0` on 2026-11-27 with the candidate contract
  [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md). Proposal is not
  acceptance and acceptance would not be implementation: `PRE-G9B-MAINT-A-DXF-BATCH` needs its
  own authorization on an exact base. Revisions 3–5 (2026-11-27) followed the author's focal
  resolution and the S0-R2 evidence and left the decision blocked on DB-25. **Revision 6
  (2026-11-29)** follows `PRE-G9B-MAINT-A-DXF-BATCH-S0-R3`
  ([report](../validation/pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md); evidence
  `artifacts/agent/dxf-batch-s0-r3-evidence/`): the commit route of revisions 3–5 (reload of an
  auxiliary copy's whole construction) is withdrawn — it is impossible on control-layout
  documents and costs as much as the whole document — and replaced by direct creation of the
  prepared constructions in the live document inside one commit event, bounded by an admission
  policy and a commit deadline. **Revision 7 (same day)** follows the author's policy of estimate
  and explicit acceptance («Revisión de DB-25: política de admisión y duración»; [joint
  review](../validation/pre_g9b_maint_a_dxf_batch_db25_policy_review.md)): no duration is a cause
  of refusal, so the confirmation runs in time-bounded event-thread slices with Cancel between them
  (A2-I) instead of one event; DB-25b and DB-27 are superseded. **The same day the author decided
  DB-33** («Decisión autoral DB-33», option A): the constructions created during the slices may be
  displayed progressively as provisional objects under strict transactional isolation; its
  conditions are incorporated in decision 2a below, with the author's authorization to incorporate
  them into this ADR. **Revision 8 (same day, stage N1 of the author instruction «Consolidación
  normativa, adopción condicionada, prueba vertical e implementación»;
  [N1 decision record](../validation/pre_g9b_maint_a_dxf_batch_n1_decision_record.md)):** the author
  adopted A2-I as the architecture authorized for implementation, **conditioned on demonstrating the
  transactional isolation** (DB-25a), decided the estimate and acceptance (DB-32), the real-window
  vertical pilot as the first implementation gate (DB-34) and the rule on effects outside the
  document (DB-35, decision 9), and ratified DB-33. The author authorized the **conditional
  adoption** of this ADR (DB-17) in stage N2, only if the nine conditions of §4.1 of that instruction
  hold after an independent full audit; until that record exists this ADR stays proposed.
  **Revision 9 (2026-11-30, stage N2):** corrections of the independent full audit
  ([N2 audit report](../validation/pre_g9b_maint_a_dxf_batch_n2_audit_report.md)) in decisions 1, 2,
  2a, 5, 6 and 9 (helper on the event thread, re-acceptance, one monitor hold at the linearization
  point, restoration certificate and recovery snapshot, key guard, colour-index exclusivity).
  **Revision 10 (same day):** corrections of the re-verification (recovery archive without its
  preflight at `E_begin`, bounded single events without Cancel listed and measured, certificate by
  serializable and label-based checks, API unreachable without a `GgbAPID` subclass, detector of
  invocation events). **Revision 11 (same day):** the recovery archive is written and verified in its
  own event before any mutation, as the approved Insert File contract requires, with the
  colour-index isolation around its preflight; the refresh after the linearization point joins the
  closed list of events without Cancel. **Revision 12 (2026-11-30, reconciliation with two author
  decisions taken during I0):** S6 — the refresh after the linearization point is divided into
  bounded slices ([integration record](../validation/pre_g9b_maint_a_dxf_batch_i0_r3_s6_integration_record.md));
  O1-B — the recovery archive is verified by the native preflight of a separate JVM
  ([O1-B record](../validation/pre_g9b_maint_a_dxf_batch_o1b_record.md)). Decisions 1 and 9 change
  accordingly; the decision on one Undo step is unchanged.
- Closeout (2026-12-01, revision 13): the author reported the smoke SMK-1 to SMK-9 as passed on the
  implementation candidate `cea0b1ec18209e05948957b5906a8691aab27871` (documentary descendant
  `16bae722`) and took the closeout decisions of the implementation («GeoCeDG — DXF-BATCH: decisiones
  autorales y cierre condicionado»; [closeout record](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md)).
  The decision of this ADR — one Undo step spanning the references and the constructions of a batch —
  is unchanged and is what the candidate implements. Consequences recorded with the contract revision
  14: a running Construction Protocol playback refuses the batch before any change, with a message
  asking to stop it (decision 2.1); the re-acceptance window, the measured exceptions to the slice
  target and the calibrated duration model are accepted (decisions 2.2–2.4); the memory admission keeps the S0-R3 model, which the closeout validation found safe within the tested domain and conservative ([memory admission validation](../validation/pre_g9b_maint_a_dxf_batch_memory_admission_validation.md); its adoption for the closeout is the author's decision 2.5). The closeout
  itself waits for the author's approval of the record; nothing here is `PASS — AUTHOR APPROVED`.
  Final decisions of the author (same day, «GeoCeDG — Decisiones autorales finales DXF-BATCH»): the memory
  admission model approved provisionally (its quantified false refusals a known limitation, the joint
  physical memory of the two JVMs a characterization debt) and option A of BT-25 (a file without admitted
  records ends with the reader's report, without a batch transaction); contract revision 15. The
  documentary closeout of the implementation was completed the same day under the author's
  authorization («GeoCeDG — Decisión autoral sobre los casos parciales y el cierre DXF-BATCH»; closeout
  record §11), on the code candidate `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43`. This ADR's decision is
  unchanged; nothing is published.
- Date: 2026-11-27 (revisions 6 to 8: 2026-11-29; revision 9: 2026-11-30; closeout: 2026-12-01).
- Authorization of the design work: «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo A» (2026-11-27);
  focal resolution of gate A (2026-11-27); «PRE-G9B-MAINT-A-DXF-BATCH-S0-R3» (2026-11-29).
- Base: `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (local merge of `main` `a59f1faf` into the
  N0/S0 candidate `b8d969ba`; unpublished).
- Related: ADR 0044 (decisions 1 and 7, which this ADR would qualify), ADR 0043, ADR 0045,
  ADR 0016; `cedg-reference-store/v1` §0, §7, §13, §16; `dxf-spline-approximation/v1` §9, §13.1.

## Why an ADR is needed

ADR 0044 decides that imported references are «never in Undo/Redo» (decision 1) and that
«store state is document state outside Undo» (decision 7). The author decided on 2026-11-27
that a DXF batch import with constructions is **one Undo step** whose Undo removes «las
referencias y construcciones incorporadas por ese lote» and whose Redo restores them with the
same identities. That cannot be met without qualifying an accepted architectural decision, so
the change is recorded as a decision with its alternatives, not only as contract text. The
commit architecture (how a batch becomes document state with cancellation and complete
rollback) is part of the same decision because it determines what the single Undo step holds.

## Context

- References live in the document store (`geocedg_references.xml`), outside `Construction`
  and its XML (ADR 0044). The Desktop Undo state holds construction XML only; Undo and Redo
  reload a whole document state; every generic `processXMLString` resets the UUID and refuses
  documents with control layouts (S0-R3 §3).
- A-DXF1 creates each construction as one Undo step and keeps the reference unchanged
  (`dxf-spline-approximation/v1` §13); its route R2 publishes each curve's spatial identity in
  the live registry; a curve without published identity is undefined (S0-R2 R2.5, S0-R3 §4).
- The Desktop Undo store is asynchronous (one thread per store, state written before the
  generation check); `GeoCeDGUndoManager` counts pending stores and offers `detach()`/`attach()`;
  Insert File already runs a composite transaction with temporary baseline, own store, splice
  and closing baseline (S0-R3 §3.1).
- The author forbade a prolonged non-cancellable phase under «Processing» (DB-10) and asked for
  an explicit linearization point, a mechanism against late tasks and the restoration of the
  complete prior state (focal resolution §5–§7).

## Decision (proposed)

1. **Composite document transaction** in the author's eight steps (contract §5): read, admit and
   classify; prepare references; compute conversions and approximations; prepare constructions
   in an **auxiliary host** that is never the active document — a hidden helper of the Insert File
   pattern, created, used and released on the event thread in time-bounded slices (route R2, block,
   persistence self-check; pure data out); validate globally and **admit** by memory and hard
   safety limits only, never by duration; commit; one Undo record; publish. Steps 1 to 5 publish
   nothing and stay cancellable; Cancel during them is a discard, declared once the helper is
   released.
2. **Estimate, acceptance and incremental confirmation (A2-I, DB-25a and DB-32 decided).** After
   step 1 and before any change to the document the user sees the estimate of contract §5.3
   (admitted and not admitted references, exact conversions, approximations, entities kept as
   references, estimated CeDG objects, relevant complexity, duration with its uncertainty or, without
   a reliable prediction, the stated uncertainty and no figure, memory and resource warnings,
   guarantees of cancellation and Undo) and accepts or cancels; any later estimate above the accepted
   upper bound — also the remaining-time estimate during the confirmation, which then pauses
   between two slices — asks again; no duration is a cause of refusal and the accepted duration is
   no time limit. The confirmation begins with `E_begin` (token and freshness, generation barrier
   with the temporary baseline as rollback log, the recovery archive written in its own event and
   verified by the native preflight of a separate JVM before `E_begin` (revision 12, author decision
   O1-B: the interface responds and Cancel is available during the verification; every failure is a
   refusal before any mutation), suspension of
   kernel Undo, Construction Protocol notifications, listeners and scripts, every document operation,
   shortcut, drop, window lifecycle action and API entry point refused by the central guard), then creates
   the prepared constructions in the live document by route R2 in event-thread **slices** bounded
   by a slice budget — an experimental target calibrated in the product, never presented as a
   demonstrated universal bound — (labels and spatial identities minted by the live document; each curve
   verified bit for bit with the self-check repeated on the live objects); Cancel is processed
   between slices and restores the complete prior state. The objects created during the slices are
   provisional, not confirmed (decision 2a). A final phase whose critical section is minimal by
   content removes the provisional appearance and then, in one hold of the Undo manager's monitor,
   stores the batch command synchronously into the temporary history, verifies it, re-checks
   quiescence and splices the original prefix plus the batch command as the **linearization
   point**, deleting every temporary command outside the final history; it then publishes the
   candidate store; the view refresh follows the critical section.

   **2a. Provisional objects under strict isolation (DB-33, decided by the author 2026-11-29).** The
   progressive display of the constructions created during the slices is not a partial publication
   of CeDG results. The provisional objects are distinguished visually and remain under the
   exclusive control of the transaction until the linearization point: no tool, script, API,
   document operation, external observation mechanism or other consumer may use them as confirmed,
   and they cause no durable or irreversible change to preexisting objects. Because they are inserted
   directly into `Construction`, the implementation **demonstrates** that no external route can
   treat them as confirmed — blocking Save and Export in the menu is not enough — by a route-by-route
   inventory with a control and an automatic test for each route (user input and tools, keyboard
   shortcuts, drag and drop, document operations at a central guard, window lifecycle, scripts and
   API, observers of the construction, timers, Undo/Redo, state outside the document) and a smoke in
   a real Desktop window (contract §12.11). The interface states «Importación en curso — cambios
   provisionales» with progress and Cancel; during the restoration it states that the document is
   being recovered. A cancellation or failure is declared complete only after the restoration has
   finished **and been verified** by a restoration certificate (the Insert File certificate plus the
   store, the Undo history and the session state, contract §12.8). A partially confirmed document is
   never saved or exported by any route. The isolation is demonstrated through choke points (a
   central guard, a JVM-wide key guard that also turns every dismissal of the progress dialog into a
   Cancel, and the suspension of every script and listener, which makes the application's API
   unreachable without any `GgbAPID` subclass) and a reproducible runtime enumeration of the routes, with
   real-window tests. If the isolation cannot be demonstrated, the guarantee is not degraded
   silently and no other semantics is chosen: the promotion of the vertical pilot stops and the
   alternatives F-1 (a preview overlay computed from the prepared data) and F-2 (nothing displayed
   during the slices) are presented to the author. Ratified in N1: the isolation is transactional and
   semantic, not only visual, holds while the provisional objects are in `Construction`, and covers
   tools and selection, scripts and API, the CAS and internal consumers, keyboard shortcuts, drag
   and drop, opening, replacement and closing of documents, saving and export, Undo/Redo, observers
   and callbacks, timers and asynchronous tasks, and external operations with durable effects; if
   it cannot be guaranteed with that representation, the promotion of the vertical pilot stops and
   the alternatives F-1/F-2 are presented (contract §12.11).
3. **Store delta companion.** That Undo command carries an immutable companion listing, by id,
   the references the batch admitted (record and index). It is held in a side table of the
   GeoCeDG Undo manager keyed by the `UndoCommand`, disposed when the command leaves the history,
   never written into the construction XML, never persisted.
4. **Crossing rule.** Undo across the batch state removes, after the construction state has
   loaded, the companion's references still present (captured with their current presentation
   state); Redo across it first checks ids and budget, refusing atomically on conflict (DB-6),
   then loads the state and reinserts the captured records with the same ids. Every other
   Undo/Redo transition leaves the store alone. Ids retained for Redo count as in use when minting.
5. **No late task publishes (B1).** No batch-owned asynchronous task (synchronous store); a
   per-document transaction token on every worker event; refusal, never absorption, of a foreign
   pending store at the barrier; the batch record, its verification, a quiescence re-check and the
   splice in one monitor hold at the linearization point; on rollback, restoration of the
   **temporary baseline** (never the current state: cursor at the baseline, every load failure
   reported instead of the inherited fallback to the current position) through the native Undo
   reader, listeners suspended again after the load, a **closing baseline**, `attach()` of the
   original history, then the active view, session state and saved flag (contract §12.7).
6. **Complete rollback** through the native Undo reader on the temporary baseline; generic XML
   replay is never used; declared only once its certificate (serializable checks and label-based
   checks; highest layer used and line-reference memory restored) holds; any failed sub-step leads to the
   Insert File isolation with the recovery snapshot of `E_begin` and a reported serious error, never
   to a cancellation (contract §12.8).
7. **References-only stays outside Undo.** The existing import, and every other store operation,
   keep ADR 0044 decision 7 unchanged (DB-4).
8. **Semantic separation unchanged; delimited extension.** References never become
   `GeoElement`, DAG nodes, dependencies or `Construction` objects; the companion is
   document-model data in the Undo history, created only by the batch transaction. The Undo
   exception of the batch does not make R-c part of the ordinary Undo of every operation.
9. **No undue effect outside the document (DB-35, decided by the author 2026-11-29).** A cancelled
   or failed batch leaves no global mutation that affects later operations, and a confirmed batch
   changes no process-wide state beyond its document. Mutations are prevented where possible;
   otherwise their consumption is isolated inside the transaction, and a shared global counter is
   never restored blindly. The N1 characterization found one such effect: the JVM-global automatic
   colour index is advanced not by the batch objects but by the native reload of the restoration;
   the transaction compensates exactly the consumption of that reload, inside the single
   event-thread event it owns, through the public API, only when its exclusivity is asserted (no
   nested dispatch, invocation events included, and no construction mutation off the event thread;
   otherwise no compensation and a report); the preflight load of the recovery archive before
   `E_begin` runs in a separate JVM and changes no state of the live process (revision 12, O1-B); a
   value captured earlier is never restored (contract §12.12). Undo temporary files and
   the auxiliary host (released before any terminal state, with its frame, dispatcher, listeners and
   active-instance change) leave nothing behind; benign identifiers are documented.

## Evidence for the decision (S0-R3, probe model, one workstation)

| Property | Observation |
|---|---|
| exactness | whole reload: digests equal from 1 to 2 400 references; direct creation: defined and `APPLICABLE` at every size and, end to end (step-4 output against the live objects), zero mismatches of data bits, digest and contract XML up to 800 `P6`, 400 `MIX` and on a preexisting document; Undo restores the prior construction XML, Redo the committed one; save/reopen identical |
| commit cost (direct creation) | 0.27 / 0.66 / 2.0 / 7.1 s at 100 / 200 / 400 / 800 `P6` references on a nearly empty document; 0.33 s for 10 references into a document of 5 001 objects (whole reload: 2.77 s) |
| non-trivial documents | control layout and native point-on-path chain preserved through commit, Undo, Redo and rollback by direct creation; the whole-reload route is refused (`CU8_LAYOUT_CONTEXT`) |
| cancellation | every cancellation and failure case of the author's §8 left the complete prior state for the compared fields, declared and after the store threads settled (the click during the commit was answered after it, as designed); also with a five-state history with a Redo state |
| late tasks | late store blocked during the rollback: no effect with the closing baseline, 85 orphans resurrected without it; store landed in the temporary history: discarded by restoring the temporary baseline; store pending at the linearization point: rolled back with the re-check, landed in the final history without it; stale transaction: discarded by the stale-event guards, committed with none |
| responsiveness | sliced confirmation: longest slice 114–160 ms, event-thread latency p99 ≤ 152 ms during confirmations of 2.8–32 s; one event for 800 references blocked the event thread 9.4 s; Cancel at 50 % and 90 % rolled back completely; restoration as long as one Undo of the prior document (2.1 s with 5 001 objects) |
| incremental alternative | chunk blocks bounded, but partial constructions observable (drawn) or the canvas blanked; same total work |
| effects outside the document (DB-35, N1 colour probe) | the pure preparation and route R2 in the auxiliary host and in the live document advanced no automatic colour index (34 constructions, exact and approximated); a native reload advanced it once per automatic-colour object of the reloaded document |
| isolation of provisional objects (DB-33) | **not demonstrated**: the probes only showed the objects drawn between slices and the compared state restored after a rollback; no route inventory was made — it is an obligation of the implementation (contract §12.11, BT-61 to BT-63, SMK-9) |

## Shared-semantics analysis (encargo §8.3)

| Item | Content |
|---|---|
| Contract affected | `cedg-reference-store/v1` §0, §6, §7 (new §7.3 and the rows Import and Undo/Redo), §13, §16; ADR 0044 decisions 1 and 7; `dxf-spline-reference/v1` §11, §17; `dxf-spline-approximation/v1` §13.1; `cedg-reference-export/v1` §6.2, §6.6 (proposed texts B-RC-1 to B-EXP-1, contract Annex A). Also the observable GeoCeDG Undo behavior of the batch step. No kernel contract: geometric semantics, the DAG, identity and serialization are unchanged |
| Minimal integration point | (a) `GeoCeDGUndoManager`: the B1 protocol with its existing `detach()`/`attach()` and the public baseline methods, an additive synchronous store of the batch command through inherited protected members, a side table `UndoCommand → companion`, the crossing rule in its `undo()`/`redo()` overrides; (b) `GeoCeDGDxfReferenceSession`: candidate snapshot, publish, remove-by-ids and reinsert as non-throwing swaps, minting against retained ids; (c) `DxfReferenceConversionService`: an **additive batch-creation mode** (route R2 objects and block without the per-entity XML capture, Undo store or live rollback), the existing modes unchanged; (d) a new batch model package outside the kernel and a Desktop controller with the state machine and token of contract §5.3. Existing public switches are only called (`setNotifyConstructionProtocolViewAboutAddRemoveActive`, `EventDispatcher.disableListeners`), never modified |
| Upstream impact | **none expected**: protected or public methods of `UndoManagerD` only; no change to `Construction`, `MyXMLio`, `MyXMLHandler`, the spatial identity registry or the kernel. If the implementation finds such a need, it stops and files a `VERIFICATION_ESCALATION_REQUEST` (contract §19, DB-18) |
| Persistence | none: the companion lives in the Undo history, which is not persisted |
| Compatibility risks | costs and responsiveness measured in a windowless host: a real Desktop window is the first implementation gate (DB-34); the isolation of the provisional objects inserted into `Construction` must be demonstrated route by route (DB-33) — routes outside the GeoCeDG-owned code (for example `GgbAPI`, scripts, the CAS) are controlled from GeoCeDG code or, if that is impossible, reported as an escalation, never by a silent upstream change; the JVM-global automatic colour index is advanced by every native reload of a document with automatic-colour objects (the restoration included) and has no reset: the restoration compensates its own consumption only under asserted exclusivity (contract §12.12); the restoration after a Cancel blocks the event thread as long as one Undo of the prior document; Undo of a batch also changes the store, new for users of A-DXF0-RC (guide); a Redo can be refused by budget or id conflict; retained records keep tessellations alive while a Redo state exists (`DEBT-INTEROP-TESS-MEM`); commit cost and memory are environment-dependent (memory admission calibrated in the product, no duration limit); every later Undo/Redo of a large document costs one reload of it; metadata classes other than control layouts and native inputs not yet probed (DB-23) — closeout: spreadsheet cells, layers, hidden objects, conditions to show, a global script, non-default units and a 3D object probed on the candidate (rollback and Undo complete; closeout record §4, BT-36) |
| Regression tests | RC, A-DXF1, EXP, F3, CU7 and control-layout Undo suites, plus the batch cases of the matrix (BT-1 to BT-70, SMK-9) and the S0-R3 probes as registered tests, including the negative regressions (no closing baseline, no stale-event guard, no quiescence re-check at the linearization point, whole reload on a control-layout document, fragment import, Protocol notified) and one isolation test per inventoried route |

## Alternatives

| Alternative | Reason for rejection |
|---|---|
| Undo of the batch removes only the constructions; references stay | contradicts author decision 3 and invariant «Undo único» |
| A separate «Undo import» action in the reference manager | not «un único paso Undo»; two histories for one user action |
| Whole-store snapshot on every Undo state | Undo of an unrelated construction step would silently revert later store edits; reverses ADR 0044 decision 7 globally |
| Whole-store snapshot only on the batch state (before/after) | Undo or Redo would silently revert store edits made after the batch (S0 P06) |
| References written into the construction XML or `Construction` (`R-d`) | not authorized; contradicts ADR 0044 and the import contract |
| A general change of the upstream Undo managers | not needed: the GeoCeDG hooks suffice; broad upstream change forbidden without demonstrated need |
| Per-entity commits stitched (`stitchToNext`) | one Undo step only below 100 entities, shared Undo-manager change, references still outside Undo, late stores break cancellation |
| Composing N manual operations | N Undo steps, history pruned at 100, references outside Undo, orphan resurrection after cancellation (S0 P01, P04b', P09) |
| Creating the constructions in the live document as one non-cancellable block without budget (revision 2) | rejected by the author on 2026-11-27 |
| Commit by reloading the whole construction of an auxiliary copy (revisions 3–5, alternative A1) | impossible on control-layout documents; recreates every preexisting object; cost proportional to the whole resulting document; identities valid only if the live document is unchanged since the copy (S0-R3) |
| Commit in one event-thread event (revision 6) | without the time-based refusal that the author's policy removes, a long accepted confirmation blocks the event thread for its whole duration: no Cancel, no repaint, «not responding» (9.4 s for 800 references) |
| Incremental confirmation with nothing visible (views detached) | not chosen by the author (DB-33 = option A); blank canvas during the confirmation and a long non-cancellable re-add of every view after the linearization point; kept only as a fallback to present if the isolation cannot be demonstrated |
| Importing prepared element fragments | not exact (curves undefined) and an unchecked import redefined a user object (S0-R2) |
| Insert File machinery as the normal path | does not provide the store delta; its isolation is kept only as the last resort if the native restoration fails |

## Consequences

- If accepted with the contract, the amendments of the contract's Annex A are applied in the
  adoption increment, with status pointers in ADR 0044.
- The guides explain that Undo after a batch import removes its references and constructions
  together, that the import first shows a duration estimate to accept, that the constructions
  appear as provisional («Importación en curso — cambios provisionales») while the import is in
  progress and can still be cancelled, that the document cannot be saved, exported or edited until
  the import is confirmed or cancelled, that a cancellation is complete only when the recovery of
  the document has finished, and that only a short final phase cannot be cancelled.
- `PRE-G9B-MAINT-A-DXF-BATCH` tests the crossing rule and the B1 protocol against every existing
  Undo-manager suite, delivers the isolation route inventory with one test per route and the
  real-window smoke, and calibrates the admission on the reference workstation.
- The implementation proceeds through the gates of contract §18.1: a small vertical pilot in a real
  Desktop window (I0, DB-34) before larger batches or the definitive interface, then the complete
  implementation (I1) only when every I0 → I1 condition holds and an independent review confirms
  the pilot; a correction that would change this decision stops for an author decision.

## Status boundary

This ADR stays **proposed** until it is accepted, either explicitly by the author or by the N2
conditional adoption record that executes the author's conditional authorization of 2026-11-29 for
the exact consolidated candidate; that record is never a self-approval.
