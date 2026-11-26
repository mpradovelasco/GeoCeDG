# PRE-G9B-MAINT-A-DXF0-RC-S0 — characterization of `cedg-reference-store/v1` before implementation

| Field | Value |
|---|---|
| Phase | `PRE-G9B-MAINT-A-DXF0-RC-S0` (`PHASE_KIND = CHARACTERIZATION`, `VERIFICATION_CLASS = BOUNDED_PHASE`) |
| Task prompt | [`pre-g9b-maint-a-dxf0-rc-s0-reference-store-characterization.prompt.md`](../../.github/prompts/tasks/pre-g9b-maint-a-dxf0-rc-s0-reference-store-characterization.prompt.md), authorized by the author on 2026-11-26 (joint INTEROP authorization) |
| Contract | [`cedg-reference-store/v1`](../../geocedg/specs/import/reference-store.md) R4, §14 (C-1, C-2, C-3, current part of C-5); [ADR 0044](../adr/0044-document-store-of-imported-references.md) |
| Base | `main` `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` + governance commit `d601457036a7` (registers the five INTEROP task prompts) |
| Branch | `phase/pre-g9b-maint-a-dxf0-rc-s0` (worktree `GeoCeDG-wt-maint-a-dxf0-rc-s0`) |
| Product change | **none**: `git diff d601457036a7 HEAD -- source` touches only three new test sources under `source/desktop/desktop/src/test` |
| Not in scope | C-4 and the budget part of C-5 (closeout gates of `MAINT-A-DXF0-RC`) |
| `selfApproved` | `false` |

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
GUIDE_IMPACT              = NONE
BOOTSTRAP_IMPACT          = NO CHANGE (tests and a PHASE registration only; no workstation prerequisite)
```

The technical candidate is the commit that adds this report (5a07ad6b5); its identity and the
verification identities are recorded by the documentary descendant (§10). Nothing here is author
approval.

## 1. Method

- **Fixture.** `PreG9BMaintADxf0RcS0Fixtures` (pure Java) writes one `geocedg_references.xml` entry in
  the form of §5.1: the rational quarter circle `Q1` of the A-DXF0 fixtures (degree 2, three control
  points, explicit weights, identity transformation, no 210/220/230 group), `count="1"`,
  `values="28"` (§5.2 item 12: `6 + 5·3 + 7 + 0`), no text between elements. A test imports the same
  DXF with the product importer and rebuilds the entry from the record: every bit pattern, the
  provenance, `ordinal="1"` and both digests (recomputed with `BSplineCanonicalEncoding.digestHex`)
  are identical. Entry SHA-256 `95fb7bd48971392b869f9e1e72fcce662b0958f1232f713c543ee6435f787296`;
  minimal container (`geocedg_references.xml`, `geogebra.xml`) SHA-256
  `d4f25ee01e0f3335528ac75dae422e8b102118a4f64650204aa4d7b47581d091`, identical under the JDK 17 test
  JVM and the JDK 25 probe. Route tests insert the entry before `geogebra.xml` (where §13 writes it)
  into archives written by the current product.
- **Failure injected after the entry was read.** (a) `Kernel.setUserStopsLoading(true)` on the live
  kernel: the disposable preflight kernel is unaffected, the live archive loop reads every entry and
  the first live XML element then fails; that the loop reached the store entry is proved per route by
  the registration of its phantom image (F1). (b) A GeoCeDG-configured `AppD` whose
  `beforeNativeUndoBaselineCommit` or `documentReplacementCommitted` throws after the whole parse.
  (c) `GeoCeDGDocumentInsertion.Faults.afterCommit` for Insert File.
- **Proxy of the future store.** `R-a` (`GeoCeDGDxfReferenceSession`) is cleared exactly where a
  committed document transition resets the session (`AppGeoCeDG.resetDocumentSession`, line 608), so
  whether the same `Entry` objects survive shows where a prepared store would be committed.
- **Tests** (Desktop, PHASE selection `pre-g9b-maint-a-dxf0-rc-s0.desktop`, 38 identities):
  `PreG9BMaintADxf0RcS0OpenRoutesTest` (C-1, 30) and `PreG9BMaintADxf0RcS0ClassicAndScannerTest`
  (fixture, F1/F3, C-3, C-5; 8). They pin today's behaviour; none asserts what the implementation
  must do. The isolated 1.2.2 probe (C-2) is a scratch script (§3).

Paths below: `JRE` = `source/shared/common-jre/.../jre/io/MyXMLioJre.java`; `APP` =
`source/shared/common/.../main/App.java`; `AppD` = `source/desktop/desktop/.../desktop/main/AppD.java`;
`AGC` = `source/desktop/desktop/.../geocedg/desktop/AppGeoCeDG.java`; `GMD` =
`.../desktop/gui/GuiManagerD.java`; `INS` = `.../geocedg/desktop/GeoCeDGDocumentInsertion.java`.
Line numbers are those of the base. The base reader and writer files (`JRE`, `MyXMLioD`,
`ImageManagerD`, `AppD`, `App`, `DocumentArchivePreflight`) are byte-identical to `v1.2.2`.

## 2. C-1 — every route of §7.1 with a failure after parsing

Test `aFailureAfterTheEntryWasReadNeverReachesTheSessionReset[route]` (failure) and
`aSuccessfulRouteReplacesTheDocumentAndClearsTheReferences[route]` (success), 12 routes each. Live
document: points `A`, `B`, two references, saved to its own file; target: `T=(7,7)` plus the entry.

| Route (entry point) | Transaction today | Where today's code clears or replaces state, relative to the parse | Observed with the failure | Commit on success | Prepare-and-commit hook (additive?) |
|---|---|---|---|---|---|
| File → Open `.cedg` (`AGC.loadExistingFile` 1535 → `AppD.loadExistingFile` 3111 → `loadNativeArchive` 3341) | native: preflight 3197, capture 3345, parse 3365, restore 3392 | nothing before the parse; the construction is cleared inside the parse (`MyXMLio.doParseXML` 494-497) and restored from the captured archive (3457) | construction, file, saved state restored; references kept (same objects) | `nativeDocumentLoadCommitted` (3401, after the protected block) → `AGC` 527-539 → `resetDocumentSession(true)` 536 | yes: prepare in `readZip`, install by a non-throwing swap in `resetDocumentSession`/`AGC.nativeDocumentLoadCommitted`; fallible work stays before `beforeNativeUndoBaselineCommit` (3377) |
| File → Open `.ggb` | native (GeoCeDG opts `.ggb` in, `AGC` 2627) | as above | as above | as above | as above |
| Recent (`LoadFileListener.actionPerformed` → `GMD.loadFile` 2254) | native | save prompt `isSaved() || saveCurrentFile()` before the route; nothing else | as above | as above | as above |
| File drop (`FileDropTargetListener.handleFileDrop` → `GMD.doOpenFiles` 2126) | native | prompt first, then as Open | as above | as above | as above |
| http(s) drop (`getGGBfiles` → `GMD.loadURL` 1846 → API `openFile` → `AppD.loadXML(URL)` 3296 → URL preflight 3518) | native | **no save prompt**: the URI branch loads before `handleFileDrop` prompts (pre-existing) | restored (served by a loopback HTTP server) | `nativeDocumentLoadCommitted` | as Open |
| API `openFile` (`GgbAPID.openFileUnsafe` → `AppD.loadXML(File)` 3134) | native, outside `runOpenRoute`/`runDocumentLoad` | nothing before the parse | restored | `nativeDocumentLoadCommitted` | as Open; the route has no slot clearing of its own (see §2.2) |
| Reset with a file (`AGC.reset` 715 → `AppD.reset` 569 → `GMD.loadFile`) | native, **no save prompt** | nothing before the parse | restored | `nativeDocumentLoadCommitted` | as Open |
| `.html` with a file name (`AGC.loadBase64File` 1558 → `AppD.loadFromHtml` 1364 → `loadXML(URL)` 1401 → `loadXML(File)`) | native | nothing before the parse | restored | `nativeDocumentLoadCommitted` | as Open |
| `.html` with embedded base64 (`loadFromHtml` 1382 → `App.loadXML(byte[])` 4330) | **none** (F8) | `readZip` removes macros (`JRE` 257), resets creation defaults (252), clears the construction inside the parse; no capture; `resetCurrentFile` on failure (`APP` 4366) | **construction lost** (`A` gone, nothing loaded), current file reset, references kept: a store would be paired with an empty document | `documentReplacementCommitted` (`APP` 4363, inside the try) → `AGC` 547-557 | not by a hook alone: the route must enter the native transaction (§7.1 row 3, planned `AppD` entry); additive (a GeoCeDG-owned entry in `AppD`) |
| API `setBase64` (`GgbAPIJre.setBase64` → `App.loadXML(ZipFile)` 4341) | **none** (F8) | as embedded base64 | construction lost, file reset, references kept | `documentReplacementCommitted` | as above |
| `loadURL` of archive bytes (`GMD.loadURL` "UEs…" 1893 → `setBase64`) | **none** (F8) | as `setBase64` | as `setBase64`; `loadURL` returns `true` whatever `setBase64` did | `documentReplacementCommitted` | as above |
| API clearing `setXML` (`GgbAPID.setXML` → `runApiDocumentReplacement` → `AGC.setXML` 673 → `App.setXML` 5226) | **none** | `resetCurrentFile` **before** the parse (`APP` 5237); construction cleared inside the parse; rollback only for typed failures (`MyXMLio` 592-601) | construction lost, file reset, references kept | `AGC.setXML` API branch 682-689 → `resetDocumentSession(false)` | capture and restore around `runApiDocumentReplacement` (§7.1 row 4); additive (`AppD` capture/restore helpers 3443-3478 exposed to the host) |

Further rows, each a test:

| Row of §7.1 | Test | Observed |
|---|---|---|
| Non-API clearing `setXML` (tool creation `ToolCreationDialogD:294`, preference reload) | `aNonApiClearingSetXmlCommitsTheDocumentButLeavesTheReferences` | the workspace commit (`commitLoadedDocument`, `AGC` 580) runs once; the session reset does not; references kept (F9 confirmed): the store must never be installed in `commitLoadedDocument` |
| Command line, shell, first document; `base64://` | `startupReadsTheEntryBeforeTheSessionExistsAndAFailedStartupEndsBlank` | the startup document is read inside the host constructor (`AppD` 1221-1300); the entry reaches `loadBitmap`; the session store is created later and empty; a `base64://` archive that fails after the entry ends in a blank document. Install point: `AGC.initializeLayerWorkspace` 484-490 with the `blankStartupDocument` guard, field without initializer (F10) |
| New, Reset without a file, Close | `newResetAndCloseClearTheReferencesWithoutAPromptWhenTheConstructionIsSaved` | cleared after the prompt check (`AGC.clearConstruction` 1515, `closeWithoutSavePrompt` 2120); **no prompt** while the construction is saved, because references are not save-relevant; an empty construction with references stays "saved" after `setUnsaved` (F12; §8 is the RC change) |
| upstream `openURL` | code reading | `GMD.openURL` 1839-1842 calls `app.clearConstruction()` before showing its dialog; nothing in `org/geocedg/desktop` calls `openURL` or overrides it (`GuiManagerGeoCeDG` has no override): unwired, as §7.1 requires |
| Insert File | `insertFileNeverTouchesTheReceiverReferences` | outcome `INSERTED`, receiver references unchanged; with a failure after the insertion commit the receiver is recovered (no `T`), references unchanged |
| Clipboard-image insertion recovery, recovery snapshot | `aRestoreOrRecoveryRereadReportsAParseThatNoCommitConsumes` | reader-level: the reread of `INS` 724 (`readNativeZipFromInputStream`) replaces the construction and reports a parse; no commit hook runs; references unchanged. The full clipboard transaction was not driven (its failure paths are covered by `GeoCeDG120ClipboardImageRecoveryTest`); the store-relevant step is this reread |

### 2.1 Hook order after the whole parse (F7)

`hooksAfterTheWholeParseOrderTheCommitAfterTheProtectedBlock`: with `beforeNativeUndoBaselineCommit`
failing, the events are `parsed, baseline-failed, parsed` — the restore reread reports a second
parse, `nativeDocumentLoadCommitted` never runs, the previous construction is back. On success:
`parsed, baseline, native-commit`. Outside the transaction, a throwing
`documentReplacementCommitted` leaves the **replaced** construction in place (`parsed,
replacement-commit-failed`, `T` present, `A` gone, current file reset): any installation there must
be non-throwing, and the route must move into the native transaction to be atomic.

### 2.2 Pending slot

A failed API `openFile` (no `runDocumentLoad` around it) leaves `AppGeoCeDG.parsedHiddenLayers`
non-null after the restore reread, and the clipboard recovery reread sets it again; no commit
consumes them. A pending store slot filled by `readZip` behaves the same; §7.1 item 1 (clear at the
start of every route and after every commit; absent entry ⇒ explicit empty store; XML routes install
an empty store, never the slot) covers it.

### 2.3 C-1 result

Every route of §7.1 either already runs inside the native transaction (eight archive routes) or is
one that §7.1 already sends through it or wraps in the same capture and restore (the three F8 routes and
the API clearing `setXML`): the failure leaves today's references in
place in every route, and on the transactional routes construction, file and saved state are restored
as well. On the four untransacted routes the construction is lost today while the references stay.
No route needs a change beyond the additive ones the contract names (§13: `MyXMLioJre` reader branch,
one GeoCeDG-owned `AppD` entry, capture and restore around the API clearing `setXML`, install in the
session reset and the startup initialization). **No C-1 stop condition is met.**

## 3. C-2 — isolated GeoCeDG 1.2.2

Image `artifacts/packaging/windows-1.2.2-nc-candidate-4` of the main checkout: its
`geocedg-distribution.json` names `source_revision` `a6562fa30dc7a468b8e62e16843f1ae2f440285b`, the
published technical candidate of `v1.2.2` (`1b54ff95d` adds only documents; `git diff a6562fa30
1b54ff95d -- source packaging` is empty). The other three `1.2.2-nc-candidate*` images name
superseded candidates. Jars read in place (`desktop.jar`
`4439850df834b80365338e2767a96895509fc562b96549198ff0a8e6f53d6f63`, `common-jre.jar`
`de7ff9c4f1ed97a04782b89c5663924ff1f55904b1bdee181ca5ad0e254239c2`, `common.jar`
`337a4cc7f06c09a2eb48f0ab569421a09776e1ada467ea8404bf4671f2189e87`); JDK 25.0.4; `APPDATA`,
`LOCALAPPDATA`, `user.home`, `java.io.tmpdir` and the settings file in the session scratchpad; the
probe ran `AppGeoCeDG` on the EDT and halted the JVM.

| Fixture | Preflight | Open | Entry | Re-save (`.cedg`), `getBase64`, `getGGBfile` | Reopen |
|---|---|---|---|---|---|
| minimal + entry, `.cedg` and `.ggb` (`d4f25ee0…`) | accepted | `true`, `A` | empty image `geocedg_references.png` registered; not in `getXML()`; file unchanged; document "saved" | entry **absent** from all three | `true`, `A` |
| written by 1.2.2 (`A`, `B`, `s`) + entry (`d1e73a47…`) | accepted | `true`, `A, B, s` | as above | absent | `true` |
| control: minimal without entry | accepted | `true` | no image | — | `true` |
| tracked `g9u1-review/TestBasic1.cedg` with and without entry | rejected by 1.2.2 (`SpatialIdentityException MALFORMED_RECORD`) in both variants | `false` | unrelated to the entry (same with and without) | — | — |

C-2 matches §11 and F1/F3/F21: 1.2.2 opens, ignores the entry, registers the empty image and loses
the entry on re-save; no contradiction. Raw evidence (ignored):
`artifacts/agent/pre-g9b-maint-a-dxf0-rc-s0-c2-probe/` (script, probe source, inputs, results,
fixtures, re-saved files; `SHA256SUMS.txt` SHA-256
`cf24d39f492e8d059c80e03d2f8e1425e46a7e62dbfbb566861653f0c3dc0137`; `out/c2-results.txt` SHA-256
`0d455183a3bf620017329f4d0ed8399a80ae2022e19a35740d75a4518263353f`).

## 4. C-3 — GeoCeDG Classic

`classicOpensTheEntryAndDropsItOnEverySaveRoute` and
`classicNativeOpenCaptureUsesTheSameWriterAndRestoresOnFailure` (Classic = `App3D` without product
configuration, the code of the `--classic-diagnostic` process):

- Classic opens the document by `.cedg` (transactional, preflight with `AppConfigDefault`) and `.ggb`
  (not transactional in Classic); the entry goes to `loadBitmap` (`JRE` 228), the empty image is
  registered.
- Every save route loses the entry silently, and every one writes exactly the inventory of
  `MyXMLioJre.writeGeoGebraFile(OutputStream, boolean)` (`JRE` 412-489; the `File` variant 389-396
  delegates with the thumbnail): Save and Save As `.cedg` (`AppD` 3619, atomic + preflight), Save
  `.ggb` (`AppD` 3636), `getBase64(false/true)` (`GgbAPIJre` 121; also the worksheet upload
  `GeoGebraTubeExportD` 373), `getGGBfile` (`GgbAPID` 80), the HTML writer `HTML5Export.getFullString`
  (base64 through `getBase64(false)`; no Desktop caller) and `ConstructionProtocolViewD.appendBase64`
  (1205; no caller). GeoCeDG reopens the Classic save without any store.
- Classic's own native-open capture writes with the same writer (`AppD` 3446) and its restore rereads
  it (3457); a failed Open in Classic restores the previous construction.

Consequence: one writer step that writes opaque bytes kept by the non-GeoCeDG reading branch reaches
every Classic save route and the capture/restore pair, so **opaque preservation is possible inside the
rule of §7.2** (`MyXMLioJre` only, already modified by CU4) and the save barrier is not needed. A
barrier could not live in the writer (the capture uses it) and would need four separate call sites.
Note for RC: Classic opens `.ggb` and archive-bytes routes without capture, so the opaque bytes must be
set only at the end of a successful `readZip` (or be restored with the construction), as the
construction already is; failures there share F8. **The C-3 stop condition ("unable both to preserve
and to block") is not met.**

## 5. C-5 — current behaviour (no budget)

| Route | Test | Behaviour with the entry today |
|---|---|---|
| Expert inspection gate (`GeoCeDGInspectionArchive`, limits 44-47) | `expertInspectionRefusesAnyStoreEntry` | `RESOURCE` "Resource decoder is outside the pilot" (340), disposition `STATIC_ONLY`, not loadable, **at any size**; exactly 4 MiB is still `RESOURCE`; 4 MiB + 1 is `LIMIT_EXCEEDED` "Expanded byte limit"; an archive above 8 MiB is refused by `capture`. The receiver gate inspects the live archive (`GeoCeDGExpertIntegrity` 79, 232): today it never carries the entry and passes; a receiver that wrote the entry would be refused |
| Angle-mode source check of Insert File (`GeoCeDGAngularSourceArchive`, limits 54-58) | `angleModeSourceCheckRefusesTheEntryOnlyForAngleSliderSources` | without an angle slider: `ORDINARY` (the entry is never judged); with an angle slider in another mode: an `ADAPTABLE` source becomes `REJECTED`, `UNDETERMINED` with an empty detail (239); above 4 MiB the outcome depends on the order: **before `geogebra.xml` (where §13 writes the entry) the scan stops at it (187), never sees the angle slider and returns `ORDINARY`**; after it, `REJECTED` |
| Expert worker (`GeoCeDGExpertWorker`, `GeoCeDGExpertInspection`) | `expertWorkerReportsTheEntryAndCapsTheSourceAtEightMiB` | the worker's inspection (run in process on the EDT, not in the child JVM) reports `SOURCE` and `RECEIVER` diagnostics `NOT_EVALUATED RESOURCE`, loads neither, admission `NOT_EVALUATED`; the transport refuses a source above 8 MiB (`readBounded` 354-365, "File exceeds the review size limit") |
| Recovery snapshot (`GeoCeDGRecoverySnapshot`) and live inspection snapshot | `recoverySnapshotAcceptsTheEntryWithoutACap` | a live document opened from a file with the entry no longer holds it, so `capture` succeeds and the snapshot, its copy and the staged receiver omit it; `verify` accepts an archive with the entry, 10 MiB included: no cap |

The scanners refuse any store today, as F17 states; §5.3 already requires them to recognize the entry
and validate it under the policy, an additive change in GeoCeDG-owned files.

## 6. Observations (none contradicts the approved contract)

| Id | Observation | Relevance |
|---|---|---|
| OBS-RC-S0-1 | The empty image of F1 goes to `ImageManagerD.externalImageTable`, a **static** table: the registration is JVM-wide, shared by every window and helper, and survives the rollback (seen in 1.2.2 too, where a later fixture still saw it) | refines F1; harmless today; RC's reader branch removes it for GeoCeDG and Classic |
| OBS-RC-S0-2 | The angle-mode check stops at the first entry above 4 MiB; placed before `geogebra.xml`, any such entry (a store, or an image) makes a mixed-mode angle-slider source `ORDINARY` and skips the guard | pre-existing, not store-specific; RC must make the scanner recognize the store under the budget (§5.3) or a store above 4 MiB written before the XML bypasses the guard; the generic case is a separate debt for the author |
| OBS-RC-S0-3 | `GMD.loadURL` returns `true` for any "UEs" payload whatever `setBase64` did | pre-existing; relevant when RC routes it through the transaction |
| OBS-RC-S0-4 | `App.loadXML(ZipFile)` resets the current file on failure; `App.setXML` resets it before parsing | part of the F8 non-atomicity |
| OBS-RC-S0-5 | http(s) drop and Reset with a file replace the document without a save prompt | pre-existing; relevant to §8 |
| OBS-RC-S0-6 | `g9u1-review/TestBasic1.cedg` is rejected by the 1.2.2 preflight with and without the entry | unrelated to the store; that fixture was not used for conclusions |

**Stop conditions:** none met (no route needs a non-additive change; Classic can preserve; every C-5
route can recognize the entry additively; no finding contradicts the contract; no product or
specification file was touched; `git ls-remote origin refs/heads/main` read on 2026-11-26 returned
`9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f`, the authorized base).

## 7. What `MAINT-A-DXF0-RC` needs from this evidence

1. Reader: a branch in `JRE.readZip` before the fallback `loadBitmap` (228), next to the V2 branch
   (194-206), so the entry never becomes an image; the result handed to the host only at the end of a
   successful document `readZip` (after 312), like `documentLabelingStyle` (156, 284).
2. Install: a non-throwing swap in `AGC.resetDocumentSession` (603-616, replacing
   `clearDxfReferences` at 608) for every committed transition, and in `initializeLayerWorkspace`
   (484-490) for the startup document; never in `commitLoadedDocument` (580-587).
3. Routes: the four F8 routes (`AppD.loadFromHtml` 1382, `GgbAPIJre.setBase64`, `GMD.loadURL` 1893,
   `base64://` 1272) through one GeoCeDG-owned `AppD` entry using `loadNativeArchive`; the API
   clearing `setXML` wrapped in the capture/restore of `AppD` 3443-3478.
4. Slot: cleared at the start of every route and after every commit (§2.2).
5. Writer: one step before `geogebra.xml` in `JRE` 412-489 for the GeoCeDG store and Classic's
   opaque bytes; it reaches every save route, the recovery snapshot, the expert archives and the
   native-open capture.
6. Scanners: `GeoCeDGInspectionArchive.checkEntry` (328-343) and `GeoCeDGAngularSourceArchive.safeEntry`
   (213-241, early exit 187) recognize the entry under the store policy; the expert worker's 8 MiB
   transport cap (`GeoCeDGExpertWorker` 174) and the archive caps are raised by the budget.
7. Saved state: references become save-relevant (`AGC.hasSaveRelevantDocumentPresentation` 519-523)
   and mutations call `setUnsaved`, so New/Close/Open prompt (§8).

## 8. Evidence

| Evidence | Location |
|---|---|
| Characterization tests | `source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf0RcS0OpenRoutesTest.java`, `…/PreG9BMaintADxf0RcS0ClassicAndScannerTest.java`, fixtures `…/PreG9BMaintADxf0RcS0Fixtures.java` |
| PHASE selection | `pre-g9b-maint-a-dxf0-rc-s0.desktop` in `geocedg/specs/operations/verification-junit-inventory.json`; registry nodes `junit.desktop.pre-g9b-maint-a-dxf0-rc-s0.{producer,semantic}` |
| C-2 probe | `artifacts/agent/pre-g9b-maint-a-dxf0-rc-s0-c2-probe/` (ignored), checksums above |

## 9. Registration and inventory

- Registry: `phase_selections` entry `PRE-G9B-MAINT-A-DXF0-RC-S0` (`repository.boundary-safety`,
  `compile.shared.semantic`, `compile.desktop.semantic`,
  `junit.desktop.pre-g9b-maint-a-dxf0-rc-s0.semantic`) and the Desktop producer/projection pair;
  coverage-test pins 106 → 107 selections and 93 → 94 PHASE selections; the three test classes in
  `docs/upstream/modified-files.yml`.
- Inventory refreshed with `tools/agent/update-verification-junit-inventory.ps1` from evidence produced
  on commit `63a0ca11ec81556d46850b333c18c863be306349` (tree `077317b6b934ba4663bdf401f2e3d0be3b090593`):
  `discovery.shared` and `discovery.desktop` dry runs (`discovery.shared` unchanged at 7 211;
  `discovery.desktop` 2 647 → 2 663, a dry run counts each parameterized method once) and the executed,
  passing `pre-g9b-maint-a-dxf0-rc-s0.desktop` run (38 identities,
  `7d2d66570310570b612842193f7bdd3dac2c880e933cc31357a2debf2b16efdd`); registry `junit_inventory` pin
  `eb7196d2…` → `0b63c329…`, recomputed with `Get-VerificationCanonicalTextSha256`.
- Not refreshed: `final.desktop` (2 634 identities, already stale at the base against `discovery.desktop`
  2 647). Its executed evidence cannot pass while the pre-existing failure
  `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority` stands, and the updater
  rejects failing evidence; this is the same debt carried by the A-DXF0 and second-wave inventories.
  `final.shared` needs no refresh (no shared test changed).

## 10. Verification

Recorded by this documentary descendant (no other change) of the technical candidate
**`5a07ad6b54af3153c9f5cbe521cd00fa52f586c7`** (tree `cf77e733003d68bc8ce94aa02bb969279d8cf51f`;
registration commit `63a0ca11ec81556d46850b333c18c863be306349` before it). Logs under the ignored
`artifacts/agent/` of the worktree; console output in the session scratchpad.

| Command (worktree root, PowerShell 7) | Exit | Run id | Verdicts | Diagnostics |
|---|---|---|---|---|
| `git diff --check d601457036a7 HEAD` (on `5a07ad6b5`) | 0 | — | clean | — |
| `& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\pre-g9b-maint-a-dxf0-rc-s0-static-5a07ad6b` | 0 | `verification-6d83457050a349e7b9cd91d3c3b274d3` | `ACCEPTED` / `COMPLETE` (3 satisfied, 0 violated, 0 untrusted) | 1 finding (`diagnostic.governance`, the standing recovery-protocol notice), 1 unavailable (`diagnostic.historical-consistency`), 4 clear |
| `& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF0-RC-S0 -LogDirectory artifacts\agent\pre-g9b-maint-a-dxf0-rc-s0-phase-5a07ad6b` | 0 | `verification-728903b8ef214fa7bc0397f3f2f43976` | `ACCEPTED` / `COMPLETE` (4 satisfied: `repository.boundary-safety`, `compile.shared.semantic`, `compile.desktop.semantic`, `junit.desktop.pre-g9b-maint-a-dxf0-rc-s0.semantic`; 4 producers) | 0 |

Both runs bind candidate commit `5a07ad6b5` and tree `cf77e7330`. Result hashes: `STATIC`
`d7ea5b30d184cfdb7518dab36eb72cda3fe2d27ae19d68a0c8fd63afbc36ef7e` (file SHA-256
`4b15ea58f1c231255787b7f689565eb6dc2f2b0ff3b7d9413df9da5f4f8d4149`), `PHASE`
`e266a23aecb20f407f762c2463b810096013f336eebd48b14d6d62120239799a` (file SHA-256
`2dee80499d0cc4dde19f2bbe755e88de94e782c87bca88ba42985b02d72d5111`).

Development `INFRA_UNIT` before freezing (`-LogDirectory
artifacts\agent\pre-g9b-maint-a-dxf0-rc-s0-infra-unit-dev`, staged candidate content on HEAD
`63a0ca11e`): exit 3, `verification-6880f8aacc4740f99a0b94ff772641d6`, `REJECTED_VERIFICATION_CORE` /
`COMPLETE`, 21 satisfied, 1 violated, 0 diagnostics. `infra.final-coverage` (the pins changed here)
is **satisfied**. The violation is `infra.static-semantic`: "hash differs
geocedg/resources/assets-manifest.yml". It is **pre-existing**: on `main` `9547ed797` the canonical
hash of that file is `9dd0a986978f6f0d193dca5ebcc0550ee9de9539f1442edd53686fab41d04c9a` while
`verification-static-contracts.json` pins `5790ba1cb31ea5d9b5c3952f8bfbb96c8c3338460f795eebbc6ddcc7e27cace5`
(the manifest changed in `f99a99785`, `PRE-G9B-MAINT-U2-R1`); this branch touches neither file. It is
the "assets-manifest pin" debt recorded at the second-wave closeout and is not repaired here.

`FINAL` and `INTEGRATION` are not part of this increment.
