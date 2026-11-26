# PRE-G9B-MAINT-A-DXF1 — technical candidate report

| Field | Value |
|---|---|
| Phase | `PRE-G9B-MAINT-A-DXF1` (`PHASE_KIND = PRODUCT INCREMENT — CONVERSION AND APPROXIMATION INTO bspline-2d/v1`, `VERIFICATION_CLASS = INTEGRATED_PHASE`) |
| Task prompt | [`pre-g9b-maint-a-dxf1-spline-approximation.prompt.md`](../../.github/prompts/tasks/pre-g9b-maint-a-dxf1-spline-approximation.prompt.md), authorized by the author on 2026-11-26 (joint INTEROP authorization) |
| Contracts | [`dxf-spline-approximation/v1`](../../geocedg/specs/import/dxf-spline-approximation.md) R4 with the focal amendment AX-D6; [`bspline-2d/v1`](../../geocedg/specs/curves/bspline-2d.md) §8, §10.5, §12.3; [`cedg-reference-store/v1`](../../geocedg/specs/import/reference-store.md) §5.2 item 6, §7; [`cedg-reference-export/v1`](../../geocedg/specs/export/dxf-reference-export.md) §6; [A-N2 validation matrix](pre_g9b_maint_a_n2_validation_matrix.md) |
| Author decisions | AX-D6 (constants, 2026-11-26), recorded as AD-3 in the [INTEROP author decisions record](pre_g9b_maint_interop_author_decisions.md) |
| Base | `d601457036a7` (main `9547ed7979bb` + governance commit of the five INTEROP prompts) |
| Branch | `phase/pre-g9b-maint-a-dxf1` (worktree `GeoCeDG-wt-maint-a-dxf1`) |
| `GUIDE_IMPACT` | `UPDATE`: EN/ES guide §11.12 (conversion and approximation of a reference) and known limits; localized texts in `apps/geocedg/application-profile.yml` |
| `BOOTSTRAP_IMPACT` | `NO CHANGE`: no workstation prerequisite, tool, JDK, launcher or Windows bootstrap assumption changes |
| `selfApproved` | `false` |

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
FINAL                     = NOT PROPOSED
```

The candidate is frozen for review only. Technical acceptance never implies author approval.

## 1. Commits

| Commit | Content |
|---|---|
| `f75e3d6ef5f5` | DXF1-M: read-only parser of `approximationProvenance version="1"`, applicability by definition digest, live inspection (frozen at P2; merged by EXP) |
| `5fe660a022ce` | merge of RC-M `bb9efe5b4` |
| `1adf77843d0e` | merge of the DXF1-S0 characterization `9959a9a0d` |
| `631aad348bbf` | pure library: exact conversion, `bspline-param-lsq/v1`, constants class |
| `73263e5c576b` | family: provenance factory, persistence self-check, KD-1 fix |
| `827c9ffb8914` | merge of the integrated RC (`c2d59b7c4`) |
| `4a2a8397ce24` | documentary: author decision AX-D6, focal amendment and record AD-3 |
| `371a84bbfc62` | constants fixed (AX-D6); shared code-point escape |
| `4acd3ba6a739` | creation service, Desktop operations, guides, smoke guide |
| `ff67072488db` | the code-point escape moved to the neutral pure package `org.geocedg.common.text` |
| `0e36b3e27738` | merge of the integrated EXP (`3b5f29e19`) |
| `6079b0daa259` | presentation state from EXP's single resolver (`DxfReferenceRepresentation` removed); RX-7 and RX-18 through the real export controller; PHASE registration |
| (this candidate) | JUnit inventory from executed evidence, registry pin, this report |

## 2. What is delivered

| Layer | Types | Contract |
|---|---|---|
| Pure library `org.geocedg.common.math.bspline` | `BSplineExactConversion`, `BSplineParamLsq`, `BSplineParamLsqConstants`, `BSplineFitOutcome`, `BSplineFitResult`, `BSplineFitMonitor`, `BSplineBasis` | §4, §5, §6, §8, §9, §15 |
| Family `org.geocedg.common.kernel.bspline` (additive) | `BSplineApproximationProvenance`, `BSplineProvenanceBlock`, `BSplineProvenanceApplicability`, `BSplineProvenanceInspection` (DXF1-M); `BSplineProvenanceFactory`, `BSplineReferenceProvenance`, `BSplinePersistenceSelfCheck`, `BSplineProvenancePreservation`; `PersistedContract.withApproximationProvenance` | §10, §11, §12.3, §13.1 |
| Upstream hook | one call at the start of `Construction.replacePrepared` (registered) | §13.1, AX-D13 |
| Neutral text | `org.geocedg.common.text.CodePointEscape` (single implementation of the store escape, used by the store codec and the provenance block) | store §5.2 item 6, §10.1 |
| Service `org.geocedg.common.importer.dxf.approximation` | `DxfReferenceConversionService`, `DxfConversionOffer`, `DxfConversionCause`, `DxfConversionResult`, `DxfConversionSessionReport` | §3, §9, §12, §13 |
| Desktop | `GeoCeDGDxfConversion`, `GeoCeDGDxfConversionText`; reference manager buttons and state; definition inspector; `AppGeoCeDG` wiring (RC-22 count, session report) | §14 |

The element grammar, the MAINT-A2 reader and writer, `MyXMLHandler`, the XML string template and
the kernel number format are unchanged. The store is never written. No weights are produced.

## 3. Constants `bspline-param-lsq-constants/v1` (author decision AX-D6)

The values were **fixed by the author** on 2026-11-26 (decision AX-D6, record AD-3); the focal
amendment text of §8 and §20 is **authorized by that decision and prepared by MAINT-A-DXF1,
pending author review**.

| Constant | Value |
|---|---|
| `q` | `1..7`, default `3` |
| `N_A` | at most `128` |
| `ε_floor` | `2^-40 · S · max(1, w_max / w_min)` |
| dialog proposal | `max(10^-5 · D, 2 · ε_floor)`, `D` the diagonal of the box of the transformed control points; visible, editable, never applied silently, never a certified bound |
| `ρ_rank` | `2^-40` |
| `R_MAX`, `STAG` | `16`, `3` |
| `W_EVAL_MAX` | `10^7` |
| `K_FIT`, `K_REF`, `K_VER` | `2q + 2`, `4q + 4`, `8q + 8` |
| `B_DEPTH_MAX`, `B_WORK_MAX` | not fixed: `MAINT-A-DXF1b` |

Success still requires both `residualMax ≤ ε` and `errorEstimate ≤ ε`; `VERIFICATION_NOT_PASSED`
stays typed.

**Measurement evidence** (product method; 60 seeded random rational references per row, `q = 3`):

| Tolerance | weight ratio 2 | ratio 10 | ratio 100 |
|---|---|---|---|
| `10^-6 · D` (former proposal) | 36 successes | 23 | 16 |
| `10^-5 · D` (AX-D6 proposal) | 59 | 48 | 30 |

Sensitivity (ratio 10): `10^-3 · D` 60/60; `10^-4 · D` 58 + 2 `VERIFICATION_NOT_PASSED`;
`10^-5 · D` 54 + 5 `TOLERANCE_NOT_REACHED_POINT_LIMIT` + 1 `VERIFICATION_NOT_PASSED`. `R_MAX = 16`
never reached (at most 12 rounds); `STAG` from 2 to 100 identical; worst work 73 780 evaluations
against `10^7`; smallest diagonal ratio of a valid fit 0.067 against `2^-40`; AP-2 quarter circle at
`10^-6 · D`: estimate / exact rational reference = 1.000. Evidence preserved in
`artifacts/agent/pre-g9b-maint-a-dxf1-ax-d6-evidence-827c9ffb/` (ignored by Git), `SHA256SUMS.txt`
SHA-256 `fd927c78965025cec914754193af2700ce43fa14d5d71c63674dc89b765b8df8`; first measurement in the
[DXF1-S0 report](pre_g9b_maint_a_dxf1_s0_characterization_report.md) §5.

## 4. Interpretations and recorded deviations

| Id | Point | Choice |
|---|---|---|
| I-DXF1-1 | round count and stagnation (§5.8, DXF1-S0 P-1/P-2) | a round is a fit, the initial fit is round 1; stagnation compares with the best indicator so far |
| I-DXF1-2 | condition estimate when no unknown is left (`m − 1 = 0`) | `1.0` (coordinator decision) |
| I-DXF1-3 | local maxima of the verification grid (§6.2, DXF1-S0 P-3) | left neighbour strictly smaller, right neighbour not larger; end points with one neighbour and the span end as bracket; golden-section points equal to a fit sample, a refinement point or a knot steer the search but do not join the set |
| I-DXF1-4 | order of the precondition checks | the order of the §9 table |
| I-DXF1-5 | «isolated reader» of the §12.3 self-check | a separate macro kernel with every new label reserved, as the locus macros do (coordinator decision) |
| I-DXF1-6 | `NOT_OFFERED` | a service guard for an operation the interface does not offer (convertible reference asked to approximate, AX-D8; non-convertible asked to convert; no admissible degree, AX-D11; `BSpline` creation unavailable); not a §9 cause |
| Strictness of the parser (DXF1-M) | grammar points §10.1 leaves open | written order is part of validity; operation and method consistent; `EXACT_CONVERSION` never with a `RATIONAL` source; §8 ranges; `controlPoints ≤ pointLimit`; `residualMax` and `errorEstimate ≤ tolerance`; finite reals; `rounds ≥ 1` (accepted by the coordinator) |
| **D-INT-1** (deviation, **pending author decision**) | §10.3 asks that a duplicated attribute of a `version="1"` block load as `NOT_INTERPRETABLE`, preserved byte for byte; the MAINT-A2 reader rejects a duplicated attribute fail-closed (`MALFORMED_CONTRACT`), so §10.3's premise «as MAINT-A2 already does» does not hold for duplicates | the A2 reader is unchanged (coordinator decision); the DXF1-M parser types the duplicate as `NOT_INTERPRETABLE`; `PreG9BMaintADxf1FamilyProvenanceTest.dInt1…` pins the current rejection |

**Escape behaviour of the shared rule.** The single implementation follows the store rule cited by
§10.1 in its canonical form: tab, line feed and carriage return are escaped like every other control
(`\u{9}`, `\u{A}`, `\u{D}`); leading zeros (`\u{05C}`), an escape of a character the rule keeps
(`\u{41}`) and an escaped supplementary character (`\u{1F600}`) are refused on reading; a valid
surrogate pair is kept. The DXF1-M parser was more permissive before; it now follows the rule.

**KD-1 closed.** A compatible replacement redefinition keeps the provenance block
(`BSplineProvenancePreservation`), with applicability recomputed by digest; a replacement by another
family drops it. NUM-6 of DXF1-S0 now pins the kept block.

## 5. Validation cases (A-N2 matrix)

| Case | Evidence | Result |
|---|---|---|
| AP-1 | `PreG9BMaintADxf1LsqMethodTest.ap1…` (p = 1..7, multiple knots, equal weights, ADV values, `-0.0` replaced and counted); `PreG9BMaintADxf1ServiceTest.ap1…`; `PreG9BMaintADxf1FamilyProvenanceTest.exactConversion…`; `PreG9BMaintADxf1DesktopTest.ap1Ap4…` | data equal under `==`, bit-identical except the sign of zero; no measure; one Undo step |
| AP-1b | `…LsqMethodTest.ap1b…` (129 and 1 024 points) | never converted; offered only when some `q` fits; `INITIAL_KNOTS_EXCEED_POINT_LIMIT` otherwise |
| AP-2 | `…LsqMethodTest.ap2…`, `…ServiceTest.ap2Ap4…`, `…DesktopTest.ap2Ap6…` | success with `residualMax ≤ ε` and held-out `errorEstimate ≤ ε`; grades recorded; estimate / exact reference = 1.000 at `10^-6 · D` |
| AP-2b, AP-5 | `…LsqMethodTest.ap2bDoubleKnot…AndAp5…` | multiplicity `q` at the corner; exactly closed `C^0` |
| AP-2c | `…LsqMethodTest.ap2c…` | floor decides the proposal at `10^9` (AX-D6 proposal); typed failures with the best indicator for large weight ratios |
| AP-2d | `…LsqMethodTest.ap2d…` | coincident points succeed; a 1-ulp span gives `SAMPLE_DESIGN_DEGENERATE`; degree 1 single span without a system (I-DXF1-2) |
| AP-3 | `…LsqMethodTest.ap3…` (both), `…ServiceTest.ap3Ap8Sep7…`, `…DesktopTest.ap3Ap8Sep7…` | every precondition and stop cause typed; cancellation before the work limit; `VERIFICATION_NOT_PASSED` never valid |
| AP-4 | `PreG9BMaintADxf1ProvenanceApplicabilityTest`, `…ServiceTest.ap2Ap4…`, `…DesktopTest.ap1Ap4…` | changed, undefined, restored by an exact return and by Undo; the object stays valid |
| AP-6 | `…ServiceTest.ap6…`, `…FamilyProvenanceTest.approximation…`, `…DesktopTest.ap2Ap6…`, DXF1-S0 NUM tests | save, reopen, save byte-identical; copy with the same block |
| AP-7 | `…LsqMethodTest.ap7…`, `…ServiceTest.ap7…` | identical data, block and work on any caller |
| AP-8 | `…ServiceTest.ap3Ap8Sep7…` (creation and self-check failures injected) | no object, no Undo step, XML unchanged, saved state kept, store unchanged |
| AP-9 | `PreG9BMaintADxf1ProvenanceParserTest`, `…ApplicabilityTest.ap9…` | `NOT_INTERPRETABLE` loads; version 2 fails closed; D-INT-1 pinned |
| AP-10 | `…ServiceTest`, `PreG9BMaintADxf1ExportTransitionsTest` | the store never changes; states from `Construction` alone |
| AP-11 | `…LsqMethodTest.ap11…` | `κ̂` 1.535 to 1.539 for offsets up to `10^12`; injected design `RANK_DEFICIENT`; tiny spans `SAMPLE_DESIGN_DEGENERATE` |
| AP-14 | `…LsqMethodTest.ap14…` | three disjoint sets; held-out set evaluated once, after refinement |
| AP-12, AP-13 | — | `MAINT-A-DXF1b` |
| NUM-1 … NUM-10 | `PreG9BMaintADxf1S0NumericPersistenceTest` (8), `PreG9BMaintADxf1S0DesktopPersistenceTest` (3), `…FamilyProvenanceTest` (self-check) | route R2 exact and byte-stable; NUM-6 now keeps the block on the replacement route (KD-1 closed) |
| SEP-7 | `…ServiceTest.ap3Ap8Sep7…`, `…DesktopTest.ap3Ap8Sep7…` | a failure leaves the reference, its store and its exportability unchanged |
| SEP-8 | `…ServiceTest.sep8…`, `…ExportTransitionsTest.rx7…` (removal) | the construction has no dependency on the reference |
| RX-7 | `PreG9BMaintADxf1ExportTransitionsTest.rx7…` (real controller and sidecar plus the resolver) | every transition of §6.6 recomputed: import, creation, modification and exact return, Undo/Redo, copy in the same and another document, deletion, redefinition into another family, reopen, Save As, reimport, removal |
| RX-18 | `…ExportTransitionsTest.rx18…` | a failed approximation leaves no state; after save and reopen the reference is `NO_CEDG_REPRESENTATION` and included |
| Redefinition | `PreG9BMaintADxf1FamilyProvenanceTest.kd1…`, `MaintA2BSplinePersistenceTest` | both routes; another family drops the block |

## 6. JUnit inventory and PHASE registration

PHASE `PRE-G9B-MAINT-A-DXF1` (precedent DXF1-S0): `repository.boundary-safety`,
`compile.shared.semantic`, `compile.desktop.semantic`, `workspace-profile.product`,
`junit.shared.pre-g9b-maint-a-dxf1.semantic`, `junit.desktop.pre-g9b-maint-a-dxf1.semantic`.

The inventory is updated from executed evidence by `tools/agent/update-verification-junit-inventory.ps1`,
produced with `tools/agent/checks/gradle-test-evidence-producer.ps1` on commit `6079b0daa259`
(tree `115dd2bdcc7f`, clean worktree). That commit is appended as input identity to the updated
selections, following the RC and EXP precedent.

| Selection | Evidence | Result | Evidence SHA-256 |
|---|---|---|---|
| `discovery.shared` | dry run | `COMPLETED`, 7 353 identities (was 7 299) | `91c9db3d816a9a773435aa9260b99ac0490f3c22d79f9bed04e7f4c2828b2677` |
| `discovery.desktop` | dry run | `COMPLETED`, 2 714 identities (was 2 706) | `adf6b50c862c3581c53ceaa4c3e17ecea2615331bf11bf1a7b6cbb30e694e71d` |
| `pre-g9b-maint-a-dxf1.shared` | executed | `COMPLETED`, 106 tests, 0 failures, 0 skipped | `b89c469052393173d6bd129b724544b0da051ed30433b0c759a325d5eba29ca0` |
| `pre-g9b-maint-a-dxf1.desktop` | executed | `COMPLETED`, 75 tests, 0 failures, 0 skipped | `1ec0d4d8638c7ed0e71167eea24ba839d971514a99f8832485a89150261a95fd` |
| `final.shared` | executed | `COMPLETED`, 8 330 tests, 0 failures, 10 skipped (was 8 276 identities) | `43b6fefad220f4c40b63f42a57ee3df710f8b6190f3bf5a832cc314fc2b0f7ad` |
| `final.desktop` | — | unchanged (section 8, CU2 debt) | — |

Selection fingerprints: `pre-g9b-maint-a-dxf1.shared` 106 identities
`96e0d99d517a4ab51a0fafca8e758e16a8973fcd5b795156cb2542c9824add3b`;
`pre-g9b-maint-a-dxf1.desktop` 75 identities
`b771abb7ea25384b5fa226f2c8f882ad52dbf72c0a027811a8b485d91a91bf96`.
Registry pin of the inventory: `d9d632939caa71dea41e68efdb11c0717ebb17b2c8e95baf6de3dea72932fe2a`.
The final-coverage literals of `tools/agent/tests/verification-final-coverage.Tests.ps1` count
115 selections and 98 PHASE entries.

Stage D suite runs before the registration (development Gradle runs of the touched families):
shared 46 classes, 311 tests; Desktop 17 classes, 147 tests; 0 failures.

## 7. Verification

The verification of this frozen candidate (`git diff --check`, `STATIC`,
`PHASE -Phase PRE-G9B-MAINT-A-DXF1`, `INTEGRATION`) is recorded by a documentary descendant,
which keeps the candidate tree unchanged; `FINAL` is not proposed.

Development checks on the uncommitted freeze:

- `INFRA_UNIT` run `verification-da4a9ff339654b328a1e5535e93b7d14`: 21 of 22 checks satisfied. The one
  violation is the pre-existing `geocedg/resources/assets-manifest.yml` pin in
  `infra.static-semantic` («hash differs»).
- `Assert-GeoCeDGUpstreamBoundary` reports no file of this increment; every changed `source/` file
  is registered with a purpose in `docs/upstream/modified-files.yml`. The 106 unregistered files it
  lists were already changed at the base `d601457036a7`.
- Checkstyle (`:shared:common:checkstyleMain`, `:shared:common-jre:checkstyleTest`,
  `:desktop:desktop:checkstyleMain`, `:desktop:desktop:checkstyleTest`) reports no finding in the
  files of this increment.

Earlier `STATIC` runs on intermediate commits: `verification-d1bd13b0e1c64d17aad2366d11b7564d`
(`4a2a8397ce24`) and `verification-f7ba092b82c6406185bf8efa0e03f5b4` (`4acd3ba6a739`), both
`ACCEPTED` / `COMPLETE`.

**Recorded by the documentary descendant.** Frozen technical candidate
`a185b761e4cb590cde2fc780a5f640c4d95c543e` (tree `e77fccf77acd476fb637547b7a12e4fd0968929e`).
`git diff --check d601457036a7 a185b761e4cb` is clean (exit 0).

| Profile | Run id | Acceptance / coverage | Result hash | Log root |
|---|---|---|---|---|
| `STATIC` | `verification-8a50973896444ed9bee26a1f23845e43` | `ACCEPTED` / `COMPLETE` (3 satisfied) | `4a9f12a3f86a5a10d51847e3d7d114fed1ed501a87063f8cc8ded1e20ad7be12` | `artifacts/agent/pre-g9b-maint-a-dxf1-static-a185b761` |
| `PHASE -Phase PRE-G9B-MAINT-A-DXF1` | `verification-3329bb8bffb949ffa80970f8a3ff474d` | `ACCEPTED` / `COMPLETE` (6 satisfied) | `3e20bce6ed8bd31fd9e48161eec5a9eb93a978393d68565e2f60812d7b2d3dc1` | `artifacts/agent/pre-g9b-maint-a-dxf1-phase-a185b761` |
| `INTEGRATION` | `verification-1b049f544de24e8f8a3fab816fa9a188` | `ACCEPTED` / `COMPLETE` (18 satisfied) | `b84dfcd3c0e2534439870e8894a52d271f3ae23689c5a0a5ad91eed3d3acbb02` | `artifacts/agent/pre-g9b-maint-a-dxf1-integration-a185b761` |

JUnit tests executed, with no failure, error or skip:

- PHASE: `pre-g9b-maint-a-dxf1.shared` 106 and `pre-g9b-maint-a-dxf1.desktop` 75.
- INTEGRATION: `core.shared` 453 and `core.desktop` 126.

Diagnostics:

- STATIC and INTEGRATION: the standing `diagnostic.governance` finding, and
  `diagnostic.historical-consistency` unavailable. Every other diagnostic is clear, including
  the four Checkstyle projections in INTEGRATION.
- PHASE: no diagnostic leaf.

These are technical results. They are not author approval, and they do not close DXF1 before
the author reviews the AX-D6 amendment text and decides D-INT-1.

## 8. Known debts and notes

- `final.desktop` keeps its previous fingerprint: the updater rejects executed evidence with the
  historical failure `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority`
  (CU2 debt, as in the DXF1-S0 and RC precedents).
- PMD (`:shared:common:pmdMain`) fails on the base tree with about a thousand pre-existing
  violations; the new findings are `FieldDeclarationsShouldBeAtStartOfClass` in the frozen
  DXF1-M class and `LogicInversion` on the deliberate NaN-safe `!(x > 0)` checks. Recorded, not
  gating (coordinator decision).
- `Assert-GeoCeDGUpstreamBoundary` reports about a hundred pre-existing unregistered files of the
  base; none of this increment.
- The development INFRA_UNIT allows only the known `assets-manifest.yml` violation.
