# PRE-G9B-MAINT-A-DXF0-RC — technical candidate report

| Field | Value |
|---|---|
| Phase | `PRE-G9B-MAINT-A-DXF0-RC` (`PHASE_KIND = PRODUCT INCREMENT — DOCUMENT STORE OUTSIDE Construction`, `VERIFICATION_CLASS = INTEGRATED_PHASE`) |
| Task prompt | [`pre-g9b-maint-a-dxf0-rc-reference-store.prompt.md`](../../.github/prompts/tasks/pre-g9b-maint-a-dxf0-rc-reference-store.prompt.md), authorized by the author on 2026-11-26 (joint INTEROP authorization) |
| Contracts | [`cedg-reference-store/v1`](../../geocedg/specs/import/reference-store.md) R4; [ADR 0044](../adr/0044-document-store-of-imported-references.md); author decision D-R4-1 ([adoption records](pre_g9b_maint_a_n2_adoption_records.md)); [validation matrix](pre_g9b_maint_a_n2_validation_matrix.md) RC-1 to RC-26, SEP-5, DX-1 to DX-13 |
| Base | `d601457036a7` (main `9547ed7979bb` + governance commit of the five INTEROP prompts) |
| Branch | `phase/pre-g9b-maint-a-dxf0-rc` (worktree `GeoCeDG-wt-maint-a-dxf0-rc`) |
| Commits | RC-M `bb9efe5b419a` (frozen shared model, P2); merge of RC-S0 `83a59c809` as `cce988e14608`; implementation `571cd19c56b8`; the commit that adds this report also adds the JUnit inventory from executed evidence (section 10) |
| `GUIDE_IMPACT` | `UPDATE`: EN/ES guide §3.2 (File row), §11.12 (references saved with the document, opening and limits, older versions and Classic, manager), known limits; localized texts in `apps/geocedg/application-profile.yml` |
| `BOOTSTRAP_IMPACT` | `NO CHANGE`: no workstation prerequisite, tool, JDK, launcher or Windows bootstrap assumption changes; the store budget is an optional preference or system property with a built-in default |
| `selfApproved` | `false` |

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
C-4 CLOSEOUT GATE NOT MET — BUDGET PENDING AUTHOR DECISION
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
FINAL                     = NOT PROPOSED
```

The candidate is frozen for review only. **RC is not closed**: the task prompt makes C-4 a
closeout gate, and C-4 does not confirm the provisional budget on every measured corpus
(section 6). The budget, the quarter-heap criterion and the render tessellation were not changed;
the coordinator escalated the measurements to the author.

**Addendum (section 11):** after the author decision AD-1 of 2026-11-26 (keep the budget, relax
the criterion to one half of a 1 GiB reference heap), C-4 is met under the author-revised
criterion; the frozen technical content of candidate `2dd5a852d044` is unchanged.

## 1. What is delivered

**Shared model and codec** (`org.geocedg.common.importer.dxf`, pure Java outside the kernel):

| Type | Contract |
|---|---|
| RC-M (`bb9efe5b4`): `DxfReferenceId`, `DxfReferenceExportPreference`, `DxfReferenceStorePolicy`, `DxfStoredReference`, `DxfReferenceStoreSnapshot`, `DxfReferenceLookup`, `DxfReferenceStoreSnapshotProvider` | §5.2 item 7, §5.3, §6; interfaces for EXP (snapshot, staleness by identity) and DXF1 (lookup by persistent id, AX-D1) |
| `DxfReferenceStoreCodec` | canonical writer (§5.1, §5.2 items 2, 6 and 12); incremental reader through a byte counter stopping at `maxEntryBytes + 1`, every attribute bounded while read, declared `count`/`values` against the budget before allocation, running values counter, list lengths (§5.3 kind 3); §9 validation in order (predicates, `T(source)` bit for bit, recomputed digests, unique ids); byte-level opaque reading of GeoCeDG Classic (§7.2) |
| `DxfReferenceStoreCause`, `DxfReferenceStoreException` | typed causes of §10, with the required values of a budget rejection |
| `DxfReferenceStoreHost` | §13 host interface: pending slot filled only at the end of a successful document read; store to write |
| `DxfReferenceStorePolicy` (stage B) | configuration `cedg.references.store.budget` written `references,values`; administrative system property over the GeoCeDG preference; finite values only (RC-D15) |
| `DxfSplineReader`, `DxfSplineReference` | A-IMP-12 under D-R4-1: per-group presence of 210/220/230 set by the occurrence (never by the value), value of the last occurrence, effective normal derived on demand; admission, values, diagnostics (`NORMAL_RECORDED` included), digests, tessellation and the existing `normal()` array unchanged |

**Upstream files** (minimal, each registered in `docs/upstream/modified-files.yml`):

| File | Change |
|---|---|
| `MyXMLioJre` | reader branch for `geocedg_references.xml` (never an image), rejection of unknown `geocedg_*` entries and of a duplicated store (RC-D8), store handed to the host after a successful read; Classic keeps the opaque bytes; writer step before `geogebra.xml` |
| `AppD` | one archive-bytes entry (`.html` with embedded Base64, `setBase64`, `loadURL` of archive bytes, `base64://`) that GeoCeDG loads as a native transaction (preflight, capture, restore); a captured replacement for the API clearing `setXML`; Classic drops its opaque bytes on New and on an API replacement that changed the document |
| `GgbAPID` | `setBase64` goes through the archive-bytes entry |

**GeoCeDG Desktop and configuration:** `AppGeoCeDG` (store host; slot cleared at the start of
every route, non-throwing install at the committed transition and at startup, never in
`commitLoadedDocument`; save-relevant store; typed open-failure messages with the required values
and the configuration key; Base64 transport keeps the export area), `GeoCeDGDxfReferenceSession`
(the store addressed by id; immutable snapshot replaced on every change; budget-checked import,
rename and preference; removal), `GeoCeDGDxfReferenceImport`, `GeoCeDGDxfReferenceDialogs` (rename,
DXF export preference, removal with confirmation), `GeoCeDGDxfReferenceText` (identifier, normal
groups, budget use, `SAME_DATA_AS_REFERENCE`, rejections), `GeoCeDGDxfReferencePainter`,
`GeoCeDGInspectionArchive` and `GeoCeDGAngularSourceArchive` (store recognized and validated under the
policy; archive limits raised by the store budget; OBS-RC-S0-2 fixed for the store),
`GeoCeDGExpertWorker` (transport limit), `GeoCeDGDocumentInsertion` (notice of references not
inserted, RC-D6), `GeoCeDGStatusBar`, `AppConfigGeoCeDG` (station budget for the live application
and its disposable preflights). The A-DXF0 «session only» notice is withdrawn (§12).

## 2. Recorded deviations and interpretations (for author review)

Accepted by the coordinator as recorded items, without rework:

| # | Item | Reason |
|---|---|---|
| D1 | `AppD` gets two Classic drops beyond the §13 table (in `clearConstruction` and in `runApiDocumentReplacement`) | §7.2 requires the opaque bytes to be dropped by New, `openURL` (which calls `clearConstruction`) and API document replacement; the reader-only rule cannot see New |
| D2 | `GgbAPID.setBase64` routing | the API entry of the F8 route lives in the Desktop API class |
| D3 | `AppConfigGeoCeDG` and `GeoCeDGStatusBar` touched outside the plan §4.1 list | the station budget must reach the disposable preflight app; the Insert File notice must follow an existing paste notice |
| I1 | implicit weights are written `weights="IMPLICIT_UNIT"` | the contract names only `EXPLICIT`; the token is the import record's weight provenance |
| I2 | the reader accepts attributes and child elements of `<reference>` in any order (each exactly once) | RC-26 requires the counter to be order-independent; the writer always writes the §5.1 order |
| I3 | validation runs per reference while streaming (grammar and lengths, then §9 items 3, 4, 5, 6 for that reference), the final count checks at the end | bounded memory in the preflight; the order of §9 holds within each reference |
| I4 | `RENDER_INCOMPLETE` is never stored; it is recomputed with the tessellation | §5.2 item 10 lists the codes of import §4.4 to §4.6 and §5; the render is §8 and derived |
| I5 | `UNRECOGNIZED_GROUP_CODES` must be present iff `unrecognized` is listed | the coherence the importer guarantees; a violation is `MALFORMED_STORE` |
| I6 | archive-bytes failures of the API and `base64://` stay silent (logged), as before; the `.html` route reports them | API routes never opened dialogs; File → Open of `.html` is an Open route of §10 |
| I7 | the derived-construction count of the removal confirmation is 0 until `MAINT-A-DXF1` provides it (`DerivedConstructions` hook) | no construction carries the provenance block before DXF1 |

**RC-M manifest defect (recorded):** in the frozen RC-M commit the seven new main-source entries of
`docs/upstream/modified-files.yml` hold purpose and authority inside `path` and empty `purpose` and
`authority` (a PowerShell precedence error in the registration script). RC-M is never amended; the
implementation commit `571cd19c5` repairs the entries, and EXP and DXF1 receive the repair when they
merge the integrated RC.

## 3. Changed RC-S0 pins (C-1, C-3, C-5 regressions)

RC-S0 pinned today's behaviour; the pins the implementation changes are now regression tests of the
contract, stated in each test's javadoc. The RC-S0 report is unchanged historical evidence.

| RC-S0 pin | Now (contract) |
|---|---|
| F8 routes (`.html` Base64, `setBase64`, `loadURL` bytes) and API clearing `setXML` lose the construction on a failure after parsing | every route restores construction, file and saved state; the live store is the same snapshot (§7.1) |
| the entry becomes an empty image (F1) | no phantom image on any route, startup included |
| a successful route clears the session references; the writer never writes the entry (F3) | the transition installs the new document's store; the writer writes it back |
| startup leaves an empty session store | startup installs the store of the opened document |
| references not save-relevant; empty construction stays saved after `setUnsaved` (F12) | import and every store change mark the document modified; a non-empty store is save-relevant (§8) |
| Classic drops the entry on every save route (C-3) | Classic preserves the entry byte for byte on Save, Save As `.cedg`/`.ggb`, Base64, `getGGBfile`, HTML export, construction-protocol Base64; New drops it; a failed Open restores it; an entry above the budget or a safety limit makes Classic refuse the document (§7.2) |
| expert inspection refuses any store as an unknown resource; 4 MiB cap (C-5) | recognized, validated, `OMITTED_TRANSPORT`, source and receiver loadable; an invalid store is a finding |
| angle-mode check refuses an adaptable source with a store; a large store before `geogebra.xml` ends `ORDINARY` (OBS-RC-S0-2) | a valid store changes no classification; an invalid store is `REJECTED` wherever it stands; another large entry keeps its pinned outcome (separate debt) |
| expert worker reports `RESOURCE` and caps the source at 8 MiB | no store diagnostic; cap raised by the store budget |
| recovery snapshot omits the entry and accepts any bytes | carries the entry and validates it under the policy |
| Insert File never touches the receiver | unchanged, plus the notice of references not inserted |

Unchanged pins kept as they were: `loadURL` returns `true` for any `UEs` payload (OBS-RC-S0-3), the
hook order of the native transaction, the non-API clearing `setXML` leaving the store alone.

## 4. Validation cases

| Cases | Tests | Result |
|---|---|---|
| RC-1, RC-2, RC-3, RC-5, RC-6, RC-7, RC-21, RC-23, RC-24, RC-25 (a–f), RC-26, Classic opaque reading | `PreG9BMaintADxf0RcCodecTest` (16) | pass |
| RC-1 to RC-5, RC-8 to RC-12, RC-15 to RC-23, RC-25, SEP-5 | `PreG9BMaintADxf0RcDesktopTest` (22) | pass |
| C-5 at the budget, RC-23 at the budget | `PreG9BMaintADxf0RcBudgetTest` (2) | pass |
| C-1 (every route of §7.1), RC-13, RC-14, RC-18, RC-20 | `PreG9BMaintADxf0RcS0OpenRoutesTest` (30), `PreG9BMaintADxf0RcS0ClassicAndScannerTest` (9) | pass |
| DX-1 to DX-13 non-regression (importer unchanged beyond D-R4-1) | `PreG9BMaintADxf0ReaderTest`, `PreG9BMaintADxf0FidelityTest`, `PreG9BMaintADxf0ImporterBoundaryTest`, `PreG9BMaintADxf0DesktopTest`, `PreG9BMaintADxf0R1DesktopTest` | pass |
| RC-M model | `PreG9BMaintADxf0RcModelTest` (14) | pass |
| RC-4 | corpus of tracked `.cedg` documents in `PreG9BMaintADxf0RcDesktopTest` | pass |
| RC-22 | text and hook test; live derived constructions arrive with DXF1 (I7) | pass |
| RC-9, RC-11 (A-DXF1 part) | the conversion/approximation parts need `MAINT-A-DXF1` | pending DXF1 |

Exact identities and counts are those of the PHASE run (section 10).

## 5. C-5 at the budget

`PreG9BMaintADxf0RcBudgetTest.c5AStoreAtTheBudgetOpensAndEveryScannerValidatesIt`: a document whose
store holds 10 000 references and 1 500 000 values (entry far above 4 MiB) opens in the product;
the expert inspection gate recognizes and validates it (`OMITTED_TRANSPORT`, loadable, expanded
size equal to the store's), `capture` of the file succeeds, the angle-mode check classifies the
source `ORDINARY`, the expert worker transport reads it within the raised limit, the recovery
snapshot carries and validates it, and the receiver gate inspects the live archive with the store.
`rc23OneValueAboveTheBudgetIsRejectedAndAcceptedAfterAnIncrease`: 1 500 001 values is rejected on
open with the required values, the file is unaltered, the previous document stays, the scanners
apply the same policy, and the document opens after the explicit increase `10000,1500001`.
**C-5 at the budget is met.**

## 6. C-4 — CLOSEOUT GATE NOT MET

Measured on the implementation `571cd19c5` with a scratch harness (outside every tracked path):
the real product cycle of an embedded `AppGeoCeDG` (blank previous document with 150 points; **Open**
of the corpus through the native transaction: disposable preflight, capture, live load with
tessellation, commit; **Save** through the native writer, temporary file, preflight and promotion;
**Reopen** of the saved file with the live document held). Temurin 25.0.4, G1, isolated settings
file; one scenario per JVM; at 1 GiB one cold and two measured cycles (median, cold in brackets);
minimum-heap sweep in 64 MiB steps with one full cycle. Peak readings as in R3: pool-peak sum, largest
use before a GC and after a GC during the step. Corpora are seeded and deterministic; the
«dense» ones draw control points uniformly in a 2000 × 2000 box, the «smooth» ones use the R3 probe
profile (monotone x, sinusoidal y).

| Corpus | refs | values | % of `maxValues` / `maxEntryBytes` | Open ms | Save ms | Reopen ms | Reopen peak poolSum / beforeGC / afterGC MiB | minimum full-cycle heap |
|---|---|---|---|---|---|---|---|---|
| 100 typical (cubic, 20 cp, odd ones rational) | 100 | 12 100 | 0.8 / 0.8 | 357 (1 034) | 214 (369) | 363 (529) | 101 / 98 / 45 | — |
| 1 000 typical | 1 000 | 121 000 | 8.1 / 7.6 | 567 (1 022) | 249 (435) | 542 (876) | 330 / 317 / 63 | — |
| 10 000 typical | 10 000 | 1 210 000 | 80.7 / 76.3 | 2 021 (3 079) | 1 063 (1 103) | 2 273 (2 518) | 689 / 614 / 386 | **(256, 320] MiB** |
| representative (R3-T rules), dense | 2 705 | 1 499 250 | 99.95 / 76.5 | 2 386 (3 235) | 1 216 (1 357) | 3 038 (3 385) | 763 / 638 / 456 | **(384, 448] MiB** |
| representative (R3-T rules), smooth | 2 783 | 1 499 851 | 99.99 / 76.7 | 1 564 (2 198) | 1 230 (1 346) | 2 115 (2 243) | 578 / 534 / 257 | **(192, 256] MiB** |
| near-maximal (p 7, 1 024 cp, rational), dense | 243 | 1 496 637 | 99.8 / 71.6 | 2 959 (4 150) | 1 428 (1 539) | 3 820 (4 564) | 495 / 484 / 344 | **(256, 320] MiB** |
| worst admissible: 10 000 refs at `maxValues`, whole string allowance, dense | 10 000 | 1 500 000 | **100.00 / 100.00** | 2 371 (2 968) | 1 416 (1 562) | 2 969 (3 498) | 767 / 734 / 596 | **(448, 512] MiB** |
| worst admissible, smooth | 10 000 | 1 500 000 | **100.00 / 100.00** | 1 295 (2 031) | 1 250 (1 452) | 2 009 (2 102) | 621 / 567 / 317 | **(192, 256] MiB** |
| single maximal attribute (1 032-value list, five 1 024-byte strings) | 1 | 6 160 | 0.4 / 0.3 | 325 (884) | 180 (297) | 353 (435) | 192 / 97 / 36 | — |

Every corpus completes the full cycle at 1 GiB with a byte-identical store entry after reopen and
save, and no render is incomplete.

Decoded store alone (codec load, without the application): tessellation points and retained heap.

| Corpus | tessellation points | store retained MiB | R3 (same rules, 1.5 M) |
|---|---|---|---|
| representative, dense | 5 885 765 | 175.2 | R3-T 2 118 673 points |
| representative, smooth | 2 109 693 | 89.1 | — |
| near-maximal, dense | 3 959 239 | 126.8 | — |
| worst, dense | 6 998 817 | 212.0 | R3-N 1 988 362 points |
| worst, smooth | 2 074 001 | 97.5 | — |
| 10 000 typical | 4 533 026 | 142.2 | — |

**Reading.** With geometry like R3's, the implementation reproduces R3 (representative (192, 256]
MiB as R3-T) and the case R3 did not measure, 10 000 references at `maxValues` with 100 % of
`maxEntryBytes`, also completes within one quarter of a 1 GiB heap. With denser control polygons the
render tessellation, which the budget does not bound (it bounds serialized values and bytes),
grows by a factor of about three and the full-cycle minimum heap reaches 320 to 512 MiB, above
the quarter-heap criterion of §5.3 kind 5. The Reopen step holds the previous and the new store
together (§7.1), so the cycle needs about twice the decoded store. **The quarter-heap criterion is
therefore not confirmed for every admissible corpus at the budget; the budget is pending an author
decision** (contract §5.3: a budget not confirmed by C-4 is revised on that evidence before the
closeout). Nothing was changed.

**Reader-safety cases** (all rejected, previous document and file intact, typed localized message):

| Case | Cause | ms at 1 GiB | peak poolSum MiB | completes at |
|---|---|---|---|---|
| honest over budget: 1 500 005 values declared | `STORE_BUDGET_EXCEEDED` (root, before allocation) | 203 | 44 | 128 MiB |
| under-declared: content 1 500 005 values, declared 1 500 000 | `MALFORMED_STORE` (running counter) | 604 | 238 | 128 MiB |
| entry one byte above `maxEntryBytes`, counts within budget | `STORE_BUDGET_EXCEEDED` (byte counter) | 637 | 169 | 128 MiB |
| inflation bomb: 200 MiB attribute in a 211 KB file | `MALFORMED_STORE` (attribute bound) | 348 | 32 | 128 MiB |
| single attribute of maximal length within the budget | accepted (table above) | — | — | — |

Evidence: `artifacts/agent/pre-g9b-maint-a-dxf0-rc-c4-571cd19c/` (ignored by Git): corpora with
their generation records, per-run logs and GC logs, `summary.txt`, `c4-table.md`, the tessellation
statistics and a copy of the harness sources and runners. `SHA256SUMS.txt` (168 files) has SHA-256
`4f88448221f63601fbe4b94a47712b0981247ed4764bec2bb4bf6e67aedc21c3`.

## 7. Compatibility and invariants

References stay outside `Construction`, its XML, the DAG, Undo/Redo and the spatial identity
registry (RC-9, RC-15); `MyXMLHandler`, `MyXMLio.getFullXML`, `doParseXML`, the Undo managers,
command codecs, Locus V2, exporters and the B-spline family are untouched. A document without
references keeps its entry inventory (RC-3, RC-4). GeoCeDG 1.2.2 behaviour with a store (C-2) is the
declared loss of §11.

## 8. Open debts and observations

- C-4 budget decision (section 6).
- Pre-existing, unchanged: the `assets-manifest.yml` static-contract pin (development `INFRA_UNIT`
  `infra.static-semantic`); `final.desktop` stale by the historical CU2 failure
  `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority`; OBS-RC-S0-2 for
  large entries other than the store; OBS-RC-S0-3 (`loadURL` result).
- RC-9 and RC-22 parts that need `MAINT-A-DXF1`.

## 9. Author smoke

[`pre_g9b_maint_a_dxf0_rc_author_smoke_guide.md`](pre_g9b_maint_a_dxf0_rc_author_smoke_guide.md):
`AUTHOR_SMOKE = PENDING`.

## 10. Registration, inventory and verification

Registration: phase `PRE-G9B-MAINT-A-DXF0-RC` in the verification registry (boundary safety,
shared and desktop semantic compilation, product workspace profile, and the two semantic JUnit
selections `pre-g9b-maint-a-dxf0-rc.shared` and `pre-g9b-maint-a-dxf0-rc.desktop`); the
final-coverage pins of `tools/agent/tests/verification-final-coverage.Tests.ps1` count the two new
selections.

JUnit inventory, refreshed from evidence executed on the implementation commit `571cd19c56b8`
(tree `ddb6c7c5859c`) with the official updater; each refreshed selection appends that identity to
its `input_identities` (the two RC selections replace their registration placeholder):

| Selection | Identities |
|---|---:|
| `discovery.shared` | 7241 |
| `discovery.desktop` | 2688 |
| `final.shared` | 8218 |
| `pre-g9b-maint-a-dxf0-rc.shared` | 45 |
| `pre-g9b-maint-a-dxf0-rc.desktop` | 235 |
| `pre-g9b-maint-a-dxf0.shared` | 90 |
| `pre-g9b-maint-a-dxf0.desktop` | 313 |
| `pre-g9b-maint-a-dxf0-rc-s0.desktop` | 39 |

`final.desktop` is not refreshed (historical CU2 failure, section 8). Registry pin of the
inventory: `48d46a853391f0988f2418ea501d105e8bfd06e5178156bac8ac35b7e05a50e9`.

Verification of the frozen technical candidate `2dd5a852d044657b1d170cd6ecce9f1f3497fba5`
(tree `b131ea2c5e39378e062707f0f79d1a949183692c`), recorded by its documentary descendant.
`git diff --check d601457036a7 2dd5a852d044` is clean (exit 0).

| Profile | Run id | Acceptance / coverage | Result hash | Log root |
|---|---|---|---|---|
| `STATIC` | `verification-daaa89e0ebf748979d1a636b01446acd` | `ACCEPTED` / `COMPLETE` (3 satisfied) | `ef1572046ca3382ef0191f6bfe96d378540c47a4385d641ba291297b1e692b2d` | `artifacts/agent/pre-g9b-maint-a-dxf0-rc-static-2dd5a852` |
| `PHASE -Phase PRE-G9B-MAINT-A-DXF0-RC` | `verification-0fdf8785778549c5a1cf0633a48d148f` | `ACCEPTED` / `COMPLETE` (6 satisfied) | `f839fede3380c350f3dbcf847059758e6c3b0f49ef6c213638c3d64c7f8d92f8` | `artifacts/agent/pre-g9b-maint-a-dxf0-rc-phase-2dd5a852` |
| `INTEGRATION` | `verification-3bd0eaf36fc140de822a09f388c7d636` | `ACCEPTED` / `COMPLETE` (18 satisfied) | `801bcd7b9d0be25279edd1df563582806d9c447d48aa19d5aee46b0b7e052429` | `artifacts/agent/pre-g9b-maint-a-dxf0-rc-integration-2dd5a852` |

JUnit executed: PHASE `pre-g9b-maint-a-dxf0-rc.shared` 45 and `pre-g9b-maint-a-dxf0-rc.desktop` 235;
INTEGRATION `core.shared` 453 and `core.desktop` 126; no failure, error or skip. Diagnostics: the
standing `diagnostic.governance` finding (recovery protocol) and `diagnostic.historical-consistency`
unavailable; every other diagnostic, including the four Checkstyle projections, clear.

A development `INFRA_UNIT` on the uncommitted freeze (run `verification-d650398c74d04a62a9ace4de0a51b3f7`)
satisfied 21 of 22 checks; the one violation is the pre-existing `assets-manifest.yml` pin in
`infra.static-semantic` (section 8).

These are technical results; they do not close RC, whose C-4 closeout gate is not met (section 6).

## 11. C-4 after author decision

On 2026-11-26 the author approved «Keep budget, relax to ½» (decision AD-1, recorded verbatim with
its conditions in [`pre_g9b_maint_interop_author_decisions.md`](pre_g9b_maint_interop_author_decisions.md)):
the configurable budget of 10 000 references and 1 500 000 values is kept, and the C-4 memory
criterion becomes 50 % of a 1 GiB reference heap for the corpora and conditions actually tested.
No product code, budget, tessellation, rendering or specification text changed; the frozen
technical content of candidate `2dd5a852d044` is unchanged.

**Metric.** Contract §5.3 sizes `maxValues` by the «measured minimum heap for a full Open → Save →
Reopen cycle»; the decision changes the fraction, not the metric. The coordinating session ruled
that the criterion reads «the full cycle completes in a 512 MiB heap, with the real maxima
recorded» (reading (a)). Reading (b), «the largest occupancy before a GC in a 1 GiB run is at most
512 MiB», **would fail TYP10000, REP and WORST**; that peak reflects the G1 collection policy, not
the memory the cycle needs. The choice of (a) is **flagged for author review**.

**Re-measurement C-4b** (same product: sources at `6db93cbb4` byte-identical to `571cd19c5`;
preserved C-4 corpora, SHA-256 checked; exact-byte step maxima with the peak phase and a JVM heap
log at KiB resolution). MiB of heap «used» reported by the JVM, whole run:

| Corpus | 512 MiB: full cycle, peak before GC | minimum heap: heap, peak before GC | 1 GiB: peak before GC | 1 GiB: max after GC | retained after cold Reopen |
|---|---|---|---|---|---|
| TYP100 | pass, 186.385 ¹ | — | 214.467 ¹ | 37.279 | 23.904 |
| TYP1000 | pass, 184.796 ¹ | — | 318.264 | 60.895 | 36.623 |
| TYP10000 | pass, 484.002 | 320 MiB, 319.697 | **548.851** | 337.599 | 164.851 |
| REP (dense) | pass, 486.896 | 448 MiB, 424.313 | **621.227** | 412.931 | 197.596 |
| NEARMAX (dense) | pass, 471.133 | 320 MiB, 318.664 | 485.521 | 315.952 | 148.975 |
| **WORST** (dense, 100 % `maxEntryBytes`) | **pass 5/5**, 506.528–511.409 | **480 MiB**, 479.052 | **748.652** | 497.637 | 234.949 |
| MAXATTR | pass, 190.147 ¹ | — | 217.268 ¹ | 35.534 | 23.024 |
| REPS (smooth) | pass, 333.949 | 256 MiB, 244.038 | 457.021 | 232.948 | 110.034 |
| WORSTS (smooth) | pass, 372.070 | 256 MiB, 255.980 | 470.875 | 259.674 | 119.831 |

¹ The largest occupancy of these small runs is the application start-up, not the cycle.

Adversarial worst case: full cycle in 512 MiB in 5 of 5 runs, entry byte-identical; minimum heap
**464 MiB < minimum ≤ 480 MiB**; largest occupancy after a full compaction during Reopen
**470.2–472.0 MiB**; **thin margin** of about 40 MiB of live data below 512 MiB, with 1–2 full
collections and 1–3 evacuation failures per run at 512 MiB; peak in **Reopen**, with the previous
document's references installed while the new document is read (both documents coexist).

Evidence: C-4 `artifacts/agent/pre-g9b-maint-a-dxf0-rc-c4-571cd19c/` (`SHA256SUMS.txt` SHA-256
`4f88448221f63601fbe4b94a47712b0981247ed4764bec2bb4bf6e67aedc21c3`); C-4b
`artifacts/agent/pre-g9b-maint-a-dxf0-rc-c4b-6db93cbb/` (`SHA256SUMS.txt` SHA-256
`747b9d1b3e3dd687f7818f6580f8fad3e3fce60e91411865c8ed76ef1fe98391`).

```text
C-4 CLOSEOUT GATE = MET UNDER THE AUTHOR-REVISED CRITERION (AD-1, reading (a), flagged for author review)
SCOPE             = these nine corpora, Temurin 25.0.4 with G1, this Windows 11 workstation; not a universal guarantee
DEBT              = DEBT-INTEROP-TESS-MEM (bounding render-tessellation memory; not implemented; own future authorization)
AUTHOR_DECISION   = AD-1 on the C-4 criterion only; the complete increment is not approved
```

C-5 and the persistence and recovery verifications keep their results of sections 5 and 10; the
other RC gates are unchanged.
