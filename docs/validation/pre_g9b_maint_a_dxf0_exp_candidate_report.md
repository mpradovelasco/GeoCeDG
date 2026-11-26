# PRE-G9B-MAINT-A-DXF0-EXP — technical candidate report

| Field | Value |
|---|---|
| Phase | `PRE-G9B-MAINT-A-DXF0-EXP` (`PHASE_KIND = PRODUCT INCREMENT — SEPARATE REFERENCE POPULATION IN THE DXF EXPORT`, `VERIFICATION_CLASS = INTEGRATED_PHASE`) |
| Task prompt | [`pre-g9b-maint-a-dxf0-exp-reference-export.prompt.md`](../../.github/prompts/tasks/pre-g9b-maint-a-dxf0-exp-reference-export.prompt.md), authorized by the author on 2026-11-26 (joint INTEROP authorization) |
| Contracts | [`cedg-reference-export/v1`](../../geocedg/specs/export/dxf-reference-export.md) with amendments RX-A1 and RX-A2; [ADR 0045](../adr/0045-separate-dxf-export-of-imported-references.md); [validation matrix](pre_g9b_maint_a_n2_validation_matrix.md) RX-1 to RX-20, SEP-6, SEP-9 |
| Amendment records | [RX-A1](pre_g9b_maint_a_dxf0_exp_amendment_record.md) (author decision D-EXP-1) and [RX-A2](pre_g9b_maint_a_dxf0_exp_rx_a2_amendment_record.md) (author decision RX-A2). Both are **AUTHORIZED BY AUTHOR DECISION; amendment text prepared by `MAINT-A-DXF0-EXP`, PENDING AUTHOR REVIEW** |
| Base | `d601457036a7` (main `9547ed7979bb` plus the governance commit of the five INTEROP prompts) |
| Branch | `phase/pre-g9b-maint-a-dxf0-exp` (worktree `GeoCeDG-wt-maint-a-dxf0-exp`) |
| Merged milestones | RC-M `bb9efe5b4` (as `344933aed`), DXF1-M `f75e3d6ef` (as `32fdeed11`), integrated RC candidate `c2d59b7c4` (as `40627f477`); every merge is a Git merge, nothing is copied |
| `GUIDE_IMPACT` | `UPDATE`: EN/ES user guide §11.12, bullet «DXF export of references» (option, «Review…», the three conformance levels, the AutoCAD warning and the two RX-A2 risks, inferred closure and geometric deviation) |
| `BOOTSTRAP_IMPACT` | `NO CHANGE`: AutoCAD Core Console 2026 and ezdxf 1.4.2 are external validation tools run from `tools/conformance/dxf-reference-export/`. They are not workstation prerequisites, product dependencies or kernel dependencies. No JDK, Gradle, launcher or Windows bootstrap assumption changes |
| `selfApproved` | `false` |

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
FINAL                     = NOT PROPOSED
EXTERNAL CONFORMANCE      = NO AUTOCAD FAILURE INSIDE THE RX-A2 ENVELOPE (AMENDMENT PENDING AUTHOR REVIEW);
                            THE TWO RX-A1 IN-ENVELOPE FAILURES STAY RECORDED AS NEGATIVE EVIDENCE
```

The candidate is frozen for review only. The highest possible state is `IMPLEMENTED — VERIFIED
CANDIDATE — PENDING AUTHOR REVIEW`. Technical verification results never imply author approval.

## 0. Items for author review (prominent)

These are restated in full in the RX-A2 record, under «Items for author review».

- **AR-1. C1 is an absolute distance (`≥ 1.0E-8`), not a relative condition.** In discovery,
  AutoCAD inferred closure only for end-point distances up to `1.16e-10`; in validation, up to
  `2.38e-10`. It did so at curve sizes from `1e-9` to `1e3` and offsets up to `1e6`. The ratio to
  the control-polygon diagonal ranged from `5.5e-15` to `6.3e-2`; the ratio to the largest
  coordinate ranged from `1e-16` to `3e-2`. Distances of `1e-11` stayed open at size `1e6`, and
  relative distances down to `1e-16` stayed open at magnitudes `1e20` and `1e60`. Neither ratio
  separates the cases. Consequence: C1 does not scale with the drawing, and an open reference
  whose ends are less than `1.0E-8` apart always warns, even at micro scale.
- **AR-2. C2 can warn on ordinary references with uniform or chord-length knots.** A knot vector
  starting at 0 with `n` equal spans warns once `n > 100`. Measurement over 62 DXF files (52
  splines, 50 admissible-like): C1 triggered on **0**; C2 on **2 / 50 (4 %)**, both the same
  curve (`S1_decade_sweep_deg1`, uniform integer knots `0..704`, and its AutoCAD DXFOUT). S1 is a
  **demonstrated false positive**: AutoCAD read its knots exactly and its geometric deviation was
  `1.1e-75` (A-N2 R1 characterization). No ordinary reference in the corpus has more than 100
  spans, so the rate cannot be extrapolated to real references. Possible responses, none
  implemented:
  - (a) keep `1.0E-2`;
  - (b) lower the threshold toward the 4-ulp bound `8.9e-4`;
  - (c) leave out knot tokens that AutoCAD reads exactly.

## 1. What is delivered

**Shared export code** (`org.geocedg.common.export`, outside the kernel, no geometric authority):

| Type | Contract |
|---|---|
| `DxfReferenceResolver` | §6: states keyed by `referenceId`, operation, `referenceDataSha256` and applicability; computed from `Construction` and the store snapshot by identity and the DXF1-M provenance parser (no association by coordinates, labels, handles, proximity or order); the §6.5 cases; staleness by identity |
| `DxfReferenceExportAdapter`, `DxfReferenceExportItem`, `DxfReferencePopulation`, `DxfReferenceExportRequest`, `DxfReferenceExportDiagnostic` | §7, §9, §10: separate reference population; typed dispositions `WRITTEN` / `EXCLUDED` (with reason) / `NOT_WRITABLE` (`EXPONENT_NOT_PORTABLE`, `WRITE_ROUND_TRIP_FAILED`); situations A/B/C; conservative export-area participation by the exact control-polygon hull; diagnostics of §10 |
| `DxfReferenceSplineWriter` | §4, §5: polynomial and rational `SPLINE` in the fixed group order (`0, 5, 100, 8 GEOCEDG_REF, 420, 999, (60), 100 AcDbSpline, 210/220/230, 70, 71–74, 40…, 10/20/30 with 41 after each control point`); flags `8`, `+4` with weights, `+1` on exact closure; `Double.toString` tokens; write round-trip check; RX-D19 three-digit-exponent rule |
| `DxfReferenceAutoCadEnvelope` | §12.4 (RX-A1, RX-A2): absolute conditions (weight `≥ 1.0E-8`, `|coordinate| ≤ 1.0E70`, span `≥ 1.0E-8`) and relative conditions C1 and C2, evaluated exactly with `BigDecimal`. Its warning is non-blocking, names the concrete risk ("inferred closure" or "geometric deviation") and changes no data |
| `DxfExporter`, `DxfEncodingResult`, `GeometryExportPreflight`, `GeometryExportService` | reference population appended after the construction entities (handles unchanged, `$HANDSEED`, `GEOCEDG_REF` in the layer table only when used); `REFERENCE_DEFINITION` fidelity; preflight write rule; service overload. With the option off, the ordinary export is unchanged byte for byte |

**GeoCeDG Desktop:**

- `GeoCeDGDxfExportController`:
  - In the extended paired-output flow only: the option «Include imported DXF references», the
    store snapshot and «Review…» (states, inclusion, notes, envelope warning).
  - The references-only route of §9.1. With the option off, the approved empty-population
    guard is unchanged. The legacy G5 flow is not extended.
- `DxfFidelityManifestWriter` and the new `DxfReferenceManifestSection`: sidecar schema 4 with
  `external_references` (additive).
- `DxfManifestEncoding`: accepts the version-4 header (deviation D1).

**Conformance tooling, outside product paths:**

- `tools/conformance/dxf-reference-export/run-acad.ps1`: drives AutoCAD Core Console.
- `tools/conformance/dxf-reference-export/analyze.py`: three separated levels, an independent
  exact-rational de Boor evaluation, ezdxf read from entity attributes, AutoCAD through
  `vlax-curve`, and envelope classification (RX-A1 by default, RX-A2 opt-in).

**Upstream boundary:** every new or changed `source/` file is registered in
`docs/upstream/modified-files.yml`. No RC Desktop file is changed: the controller uses the
existing RC accessors `AppGeoCeDG.getDxfReferenceSession()` and
`GeoCeDGDxfReferenceText.displayName(...)` (interpretation I6).

## 2. Commits

| Commit | Content |
|---|---|
| `344933aed`, `32fdeed11` | merges of the frozen RC-M and DXF1-M milestones |
| `1a9cf1e96` | STAGE 1: reference export, SPLINE writer, resolver, sidecar 4 and controller route |
| `d8f8c8efe`, `7864e1ec1` | external conformance scripts; `construction_tool()` failures recorded |
| `5108ddc09` | amendment RX-A1 (D-EXP-1), STATIC `verification-7638e039da4e47279c06b9470649ded7` ACCEPTED / COMPLETE |
| `cef3ae706` | correction of the RX-A1 status (pending author review), STATIC `verification-9d1a0ada797347ff90f5a5be7a56a269` ACCEPTED / COMPLETE |
| `acb8c7bfe` | RX-A1 envelope warning and envelope-aware conformance |
| `40627f477` | merge of the integrated RC candidate `c2d59b7c4` |
| `ada8c4f7e` | real document store wiring, RX-15 (e), guides and smoke guide |
| `9855fb493` | PHASE selection registered (shared and Desktop) |
| `290b13407` | RX-A2 independent validation design and fixtures, committed before AutoCAD ran on them |
| `1989b1ea3` | conformance analysis for the RX-A2 conditions (opt-in) |
| `44f61e337` | amendment RX-A2. STATIC could not start (catalog identity mismatch inherited from `9855fb493`; no run, no result) |
| `bba9899a7` | `junit_inventory` re-pin only; STATIC `verification-5f40115a8bfd41a78b6021c1c568148d` ACCEPTED / COMPLETE verifies the RX-A2 text |
| `ad27eb9bf` | C1/C2 warning code and RX-20 tests |
| `d8eccfac2` | RX-A2 author-review items and amendment verification record |
| the commit that adds this report | JUnit inventory and registry pin from executed evidence (section 9), this report |

The STATIC diagnostics of every run were 4 clear, 1 finding (`diagnostic.governance`, standing)
and 1 unavailable (`diagnostic.historical-consistency`).

## 3. Validation cases

| Cases | Tests (count) | Result |
|---|---|---|
| RX-1, RX-12, RX-14, RX-15 (a–d), snapshot identity | `PreG9BMaintADxf0ExpPreflightTest` (8) | pass |
| RX-5 (the eight cases of §6.5), RX-6, RX-8, RX-9, RX-10, SEP-9, staleness | `PreG9BMaintADxf0ExpResolverTest` (12) | pass |
| RX-2, RX-3, RX-4, RX-13, RX-19, SEP-6, `REFERENCE_DEFINITION` class | `PreG9BMaintADxf0ExpSplineWriterTest` (12) | pass |
| RX-20 (RX-A1 boundaries; C1 and C2 boundaries, translated and scaled twins, data unchanged, RX-D19 precedence) | `PreG9BMaintADxf0ExpEnvelopeTest` (7) | pass |
| §12.1 golden fixtures pinned by SHA-256 (21 files); product C1/C2 cross-checked | `PreG9BMaintADxf0ExpConformanceFixturesTest` (1) | pass |
| RX-A2 validation design pinned before AutoCAD (441 fixtures); product C1/C2 cross-checked against the design | `PreG9BMaintADxf0ExpRxA2ValidationFixturesTest` (1) | pass |
| RX-1 byte identity of the ordinary export against base digests (Java 17 runtime of the product) | `PreG9BMaintADxf0ExpByteIdentityTest` (1) | pass |
| RX-11 (situations A, B, C), sidecar schema 3 with the option off, RX-20 in the sidecar | `PreG9BMaintADxf0ExpSidecarTest` (6) | pass |
| RX-15 (e) through the real Desktop controller, extended and legacy G5 flows; «Review…»; RX-20 in «Review…» | `PreG9BMaintADxf0ExpControllerTest` (7), `PreG9BMaintADxf0ExpRealStoreTest` (4, real `AppGeoCeDG` store) | pass |
| DXF1-M parser and applicability (merged milestone) | `PreG9BMaintADxf1ProvenanceParserTest`, `PreG9BMaintADxf1ProvenanceApplicabilityTest` | pass |
| existing export suites (RX-1 non-regression) | `GeometryExportFoundationTest`, `G9X1*`, `PreG9BR6Plus*` export tests | pass |
| RX-16, RX-17 | external (section 4) | see section 4 |
| RX-7, RX-18 | need the A-DXF1 operation | run in `MAINT-A-DXF1` |

Exact identities and counts are those of the PHASE run (section 10).

## 4. External conformance (RX-16, RX-17) — three levels kept apart

Readers:

- AutoCAD Core Console 2026: `ACADVER 25.1`, `VERNUM W.164.0.0 (UNICODE)`.
- ezdxf 1.4.2, read-only through `sys.path` from the station's pinned tooling directory.
- Python: Anaconda, run with `-I -B`.

Fixtures are written by the product exporter (Java 17.0.10) and pinned in
`geocedg/validation/export/dxf-reference-export/fixtures.sha256`. Raw outputs are kept in the
ignored `artifacts/agent/pre-g9b-maint-a-dxf0-exp-conformance/`.

1. **Structural validity of the DXF** (§4; independent of any reader). Every written `SPLINE`
   in the 21 golden files has the §4 group order, counts and flags. Both readers' audits are
   clean on every file they opened.
2. **`REFERENCE_DEFINITION` fidelity** (RX-17). ezdxf read every definition value from the
   entity attributes **exactly** (0 ulp on 8 322 values). Its maximum geometric deviation from
   the exact-rational evaluation is `2.4e-16`, relative to the largest control-point magnitude.
   ezdxf behaviour that is recorded as normalization, never as a definition reading:
   - `construction_tool()` rounds knots (code 42) in 21 entities;
   - the math object normalizes knot vectors that do not start at 0 (RX-A2 validation, 302
     files, mapped exactly).
3. **Empirical AutoCAD 2026 conformance** (RX-16), only for the tested cases and version.

Per-fixture classification of the 21 golden files, from the same AutoCAD outputs:

| Fixture | RX-A1 run (`result/`) | RX-A2 analysis (`result-rx-a2/`) |
|---|---|---|
| `rx2-*` (14 files: polynomial implicit and explicit unit, rational equal weights, quarter, half, full circle, ratio `10^6`, degrees 1 to 7) | CONFORMANT | CONFORMANT |
| `rx2-degree-1` detail | bit 16 added on the closed degree-1 spline (`70 = 9 → 25`), accepted under §12.4 item 5: values exact, closure and geometry unchanged | same |
| `rx16-envelope-sweep-weights` | CONFORMANT | CONFORMANT |
| `rx16-envelope-sweep-coordinates` | **FAILURE** (entity 1: open spline read as closed, `70 = 8 → 9`) | outside RX-A2 (C1), DOCUMENTED_READER_LIMITATION |
| `rx16-envelope-sweep-knots` | **FAILURE** (all 10 entities: geometry `6.6e-11` to `3.3e-8`) | outside RX-A2 (C2), DOCUMENTED_READER_LIMITATION |
| `rx16-sweep-weights` | DOCUMENTED_READER_LIMITATION («Bad spline data», drawing discarded) | same |
| `rx16-sweep-coordinates`, `rx4-extremes` | DOCUMENTED_READER_LIMITATION (regeneration not completed in the run limit) | same |
| `rx16-sweep-knots` | DOCUMENTED_READER_LIMITATION (geometry `0.05` at spans below about `1e-10`) | same |

**The two RX-A1 failures are not reclassified.** They stay FAILURE under the RX-A1 envelope in
which they were run. The RX-A2 column applies the amended envelope to the same AutoCAD outputs;
it records that these entities lie outside RX-A2 and never declares them conformant.

| Analysis | SHA-256 | Inside: maximum ulp (knot / x / y / weight), geometry | Failures inside |
|---|---|---|---|
| RX-A1 run `result/conformance-result.json` | `eb0f281015984f463ed83e81d731e8b1f3f629cad704cc4ea52a4a79e96e63c3` | 2 / 3 / 4 / 1, `3.3e-8` | 2 files (above) |
| RX-A2 analysis `result-rx-a2/conformance-result.json` | `ea24dc8333e69ca0494edda9d503aa4837c51ce5ce258242ffc0375b1407b964` | 0 / 3 / 3 / 1, `1.5e-13` | 0 |
| RX-A2 independent validation, 441 fixtures (`rx-a2/validation/result-part1`, `result-part2`) | `e6a313b1…22d04b5`, `fff23597…f564d6e4` | 228 / 228 inside conformant; at most 2 ulp; geometry `≤ 3.9e-15`; no inferred closure | 0 |

Outside the RX-A2 envelope in the validation: 182 fixtures conformant (positive results) and 31
documented reader limitations (negative results: 15 inferred closures at distances up to
`2.38e-10`, 16 geometric deviations at span ratios up to `1.99e-5`). The criteria (4 ulp per
value, structure, geometry within `1e-12`) and the envelope were not changed for any of these
results.

## 5. Envelope evidence

- **RX-A1** (absolute conditions; [record](pre_g9b_maint_a_dxf0_exp_amendment_record.md) §2):
  - weights passed at `10^-8` and failed from `10^-10` («Bad spline data»);
  - coordinates passed at `10^70` and failed at `10^99` (regeneration did not complete);
  - spans passed at `10^-8` and failed from `10^-10` (geometric deviation `0.944`).
- **RX-A2** (relative conditions; [record](pre_g9b_maint_a_dxf0_exp_rx_a2_amendment_record.md)
  §3 to §5):
  - Discovery: 113 relative-characterization files, 150 closure files and 312 span files.
  - Thresholds: C1 is the end-point distance `≥ 1.0E-8`, a margin of 42 over the largest
    validation closure; C2 is the ratio `≥ 1.0E-2`, a margin of 500 over the largest
    validation failure.
  - The independent validation was committed before AutoCAD ran on it (`290b13407`).
  - The separation is robust, with no inside failure.

## 6. Recorded deviations

| # | Item | Reason |
|---|---|---|
| D1 | `DxfManifestEncoding` (outside the file list of the operational plan §4.2) accepts the schema-version-4 header, only together with `external_references` | the sidecar validator rejected the schema-4 header; accepted by the coordinator |
| D2 | the «Review…» and option strings are English constants in `GeoCeDGDxfExportController` | the controller's existing strings are English constants; no localized-text key was added |

## 7. Recorded interpretations

Accepted by the coordinator; none of them is normative text:

- I1. An undefined construction counts as absent for every state, including a block that is not
  interpretable (§6.3 read together with case 5).
- I2. The kept `EXPONENT_NOT_PORTABLE` diagnostic is recorded only for references the user
  excludes in the operation, not for a persistent `EXCLUDE` preference.
- I3. The sidecar uses the §10 tokens as given (states, selections, reasons and codes in upper
  case; fidelity `reference_definition`) and carries the full definition values.
- I4. Export-area participation is conservative. A reference is left out only when an exact
  bounding-box edge or control-polygon hull edge separates it from the closed area.
- I5. RX-A2 implementation choices:
  - C1 applies to references whose end points are not bit-identical; exact closure, which writes
    flag 1, is not open.
  - C2 is evaluated on non-empty spans only, and the first offending span is reported.
  - Both conditions are reported with their first offending datum, in the order of §12.4.
  - The sidecar adds `knot_magnitude` (C2) and `risk` to each condition inside `autocad_envelope`.
    This is additive within schema 4.
  - The warning text is the RX-A1 warning followed by the concrete risk of each relative
    condition.
- I6. The controller depends on RC accessors (`getDxfReferenceSession`,
  `GeoCeDGDxfReferenceText.displayName`) instead of changing RC files.

## 8. Observations (not investigated further, not fixed)

- In a headless test, a second `BSpline` command with a literal degree labelled the literal
  `b_{1}` and its output `b_{2}`. The tests use numeric variables for the degree.
- The summary `envelope` block of `analyze.py` lists only the absolute RX-A1 values, even in the
  RX-A2 mode. The per-entity classification does apply C1 and C2. This affects tooling only.
- `S1_decade_sweep_deg1` is a demonstrated false positive of C2 (AR-2).

## 9. JUnit inventory and registry

Registration (`9855fb493`):

- Phase `PRE-G9B-MAINT-A-DXF0-EXP` in the verification registry: boundary safety, shared and
  Desktop semantic compilation, product workspace profile, and the two semantic JUnit
  selections `pre-g9b-maint-a-dxf0-exp.shared` and `pre-g9b-maint-a-dxf0-exp.desktop`.
- The final-coverage pins of `tools/agent/tests/verification-final-coverage.Tests.ps1`: 111
  inventory selections and 96 PHASE selections.

JUnit inventory, refreshed with the official updater from producer evidence executed on
`d8eccfac24bb` (tree `27ffd32e9386`):

- Every test source was committed at that point. Only the guide and smoke-guide text edits of
  this commit were uncommitted.
- The updater does not write `input_identities`. Following the RC precedent, that identity is
  appended to `final.shared` and replaces the registration placeholders of the two EXP
  selections.

| Selection | Identities |
|---|---:|
| `discovery.shared` | 7299 |
| `discovery.desktop` | 2706 |
| `final.shared` | 8276 |
| `pre-g9b-maint-a-dxf0-exp.shared` | 166 |
| `pre-g9b-maint-a-dxf0-exp.desktop` | 174 |

`final.desktop` (2634) is **not refreshed**, as in RC. The executed producer run failed only on
the historical `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority`
(2774 tests, 1 failure, 1 skipped). That failure is pre-existing on the published base and
unrelated to this increment, and the updater rejects failing executed evidence.

Registry pin of the inventory: `36595b666535636cbd69433bad4e6bec369ab6980a3bf7ab4c2395a9c46e9b65`.

Development checks on the uncommitted freeze:

- `INFRA_UNIT` run `verification-c8e3eb19f99845a081a62d04910e833b`: 21 of 22 checks satisfied.
  The one violation is the pre-existing `geocedg/resources/assets-manifest.yml` pin in
  `infra.static-semantic` («hash differs»).
- `Assert-GeoCeDGUpstreamBoundary` reports no file of this increment. Every changed `source/`
  file is registered with a purpose. The 106 unregistered files it lists were already changed
  at the base `d601457036a7`.
- Checkstyle (`:shared:common:checkstyleMain`, `:shared:common-jre:checkstyleTest`,
  `:desktop:desktop:checkstyleMain`, `:desktop:desktop:checkstyleTest`) reports no finding in
  any file of this increment.

## 10. Verification

The frozen technical candidate is the commit that adds this report. Its STATIC, PHASE and
INTEGRATION results are recorded by its documentary descendant (the verification ids cannot be
written into the candidate they verify).

**Recorded by the documentary descendant.** Frozen technical candidate
`c4de52e56ddaa478637001b171d7434fa1949c16` (tree `3c1a47c773fc9955badef2e52793706c08a9d67d`).
`git diff --check d601457036a7 c4de52e56dda` is clean (exit 0).

| Profile | Run id | Acceptance / coverage | Result hash | Log root |
|---|---|---|---|---|
| `STATIC` | `verification-16765a5474374a27bef2ad248b750d7c` | `ACCEPTED` / `COMPLETE` (3 satisfied) | `e6a16fdc721a4cdd097652d6d6b02c082d209da9eb8aac59fea2bdb70a39af58` | `artifacts/agent/pre-g9b-maint-a-dxf0-exp-static-c4de52e5` |
| `PHASE -Phase PRE-G9B-MAINT-A-DXF0-EXP` | `verification-3a063e24f75e4b339066d979b771db05` | `ACCEPTED` / `COMPLETE` (6 satisfied) | `12c5734aec1aa1b3fd49fea9f665e9fd9722c037588d65d30dba25a4554925d0` | `artifacts/agent/pre-g9b-maint-a-dxf0-exp-phase-c4de52e5` |
| `INTEGRATION` | `verification-3d785e1bbec64a168016ccb3b3635442` | `ACCEPTED` / `COMPLETE` (18 satisfied) | `659834a9aa57a62c5672ecf446c0da1e8a8720ecfa7f33f43ddbe8d4130130b6` | `artifacts/agent/pre-g9b-maint-a-dxf0-exp-integration-c4de52e5` |

JUnit tests executed, with no failure, error or skip:

- PHASE: `pre-g9b-maint-a-dxf0-exp.shared` 166 and `pre-g9b-maint-a-dxf0-exp.desktop` 174.
- INTEGRATION: `core.shared` 453 and `core.desktop` 126.

Diagnostics:

- STATIC and INTEGRATION: the standing `diagnostic.governance` finding, and
  `diagnostic.historical-consistency` unavailable. Every other diagnostic is clear, including
  the Checkstyle projections in INTEGRATION.
- PHASE: no diagnostic leaf.

These are technical results. They are not author approval, and they do not close EXP before
the author reviews the amendments RX-A1 and RX-A2 and the items AR-1 and AR-2.

## 11. Smoke guide

[`pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md`](pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md).
