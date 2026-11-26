# GeoCeDG — PRE-G9B-MAINT-A-DXF0-EXP: DXF export of imported references

**TASK PROMPT AUTHORIZED BY THE AUTHOR ON 2026-11-26** («GeoCeDG — PRE-G9B-MAINT INTEROP.
Autorización conjunta de RC-S0, RC, EXP, DXF1-S0 y DXF1», §1, §2.2, §4 S3, §6). This is the
reconciled form of the candidate prompt
[`maint-a-dxf0-exp.prompt-candidate.md`](../../../docs/architecture/pre_g9b_maint_a_n2_r1_candidate_prompts/maint-a-dxf0-exp.prompt-candidate.md);
only its former «not authorized» status is reconciled with the joint authorization. Objective,
verification class, external-evidence obligations and prohibitions are unchanged. Where this
prompt and the approved contracts disagree, the contracts and the author's instruction prevail.

```text
selfApproved = false; authorApproved = false; implementationAuthorized = true (2026-11-26, joint authorization)
PHASE_KIND   = PRODUCT INCREMENT — SEPARATE REFERENCE POPULATION IN THE DXF EXPORT
DEPENDS_ON   = cedg-reference-export/v1 ADOPTED; ADR 0045 ACCEPTED (satisfied);
               RC-M AND DXF1-M MERGED (frozen milestones, merged by Git, never copied)
```

<!-- geocedg-field: objective -->
## Objective

Implement `cedg-reference-export/v1`: the option in the existing DXF dialog of the extended
paired-output flow, the store snapshot, the resolver of §6 (computed from `Construction` and the
store, by identity and provenance), the separate reference adapter, the polynomial and rational
`SPLINE` writer with its write round-trip check, the `REFERENCE_DEFINITION` class, the
preflight rule, the controller route of §9.1 for a references-only export (R4: the current
`GeoCeDGDxfExportController` rejects an empty `GeoElement` population before the preflight in
both flows; the route is added to the extended paired-output flow only, the legacy G5 flow is
not extended; with the option on that guard must not end the operation, with the option off it
stays exactly as today), sidecar schema 4, «Review…», the `EXPONENT_NOT_PORTABLE` rule of §5.2
(RX-D19), and the conformance evidence of §12.1 to §12.3 with AutoCAD Core Console and a pinned
ezdxf: definition reading separated from reader interpretation and geometric evaluation, ezdxf
exact, AutoCAD within the per-value (4 ulp, an experimental AutoCAD 2026 criterion, RX-D18),
structural and geometric criteria, with recorded maxima and limits. The ordinary export stays
byte-identical with the option off. Integrate after `MAINT-A-DXF0-RC`.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = INTEGRATED_PHASE
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF0-EXP + INTEGRATION (CORE + FOCUSED)
                     + external conformance evidence (RX-16, RX-17, RX-19)
GUIDE_IMPACT = UPDATE; FINAL = NOT PROPOSED
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- Commit `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` (`main`, A-N2 normative contracts published),
  tree `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6`, plus the governance commit that registers the
  five INTEROP task prompts, then explicit merges of the frozen RC-M and DXF1-M commits recorded
  by the coordinator.
- Branch `phase/pre-g9b-maint-a-dxf0-exp`; sibling worktree `GeoCeDG-wt-maint-a-dxf0-exp`. Never
  in parallel with `MAINT-A3`.

## Authority and evidence hierarchy

1. `AGENTS.md` (§13), current code, tests and serialization contracts at the base.
2. `geocedg/specs/export/dxf-reference-export.md`, ADR 0045, the approved geometric export and
   DXF fidelity contracts, the A-N2 approval and closeout records.
3. Operational plan §4.2 and §9; R1 pilot fixtures and scripts as a starting point only.
4. `tools/agent/verify.ps1`, the typed registry, its schemas and `verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

The files of the operational plan §4.2: `GeoCeDGDxfExportController` (including the
references-only route of §9.1, extended flow only), `GeometryExportService` (overload),
`DxfExporter`, `DxfEncodingResult`, `DxfFidelityManifestWriter`, `GeometryExportPreflight`
(write rule), a new reference adapter, the resolver, guides, localized texts, tests;
conformance scripts and fixtures outside product paths; the `PHASE` registration and inventory
regeneration; `docs/upstream/modified-files.yml` entries; report and smoke guide.

<!-- geocedg-field: forbidden_scope -->
## Explicitly forbidden scope

Document persistence, the kernel, the math library, the DXF reader, the construction export
adapters, the legacy G5 route; installing ezdxf into the product or using it as a kernel
dependency; polyline substitution or automatic exclusion of a requested reference for
non-portable tokens; changing the meaning of `EXACT` for CeDG constructions; approved
specifications; `AGENTS.md`, `CLAUDE.md`, canonical prompts; `main`; push, tags, releases.

## Architectural placement

Export adapter outside the geometric kernel plus Desktop (AGENTS §4, §13); no geometric
authority.

## Required design/specification

`cedg-reference-export/v1` and ADR 0045, approved; RX-D18, RX-D19.

## Geometric invariants and degeneracies

Written values re-read exactly by the write round-trip check; a reference written, a reference
excluded and documented, and an export refused without valid partial output are distinct typed
results. No association by coordinates, labels, handles, proximity or order.

## Compatibility and serialization

Ordinary export byte-identical with the option off; sidecar schema 4 additive; G5 unchanged.

<!-- geocedg-field: required_checks -->
## Required tests and commands

RX-1 to RX-6, RX-8 to RX-17 and RX-19 (RX-15 case (e) through the real Desktop controller,
extended and legacy G5 flows), with provenance blocks written as test fixtures and read through
the DXF1-M parser; RX-7 and RX-18, which need the A-DXF1 operation, run in `MAINT-A-DXF1`; byte
identity of the ordinary export (for the product's Java runtime); SEP-6 and SEP-9; external
evidence from files produced by the implemented exporter with AutoCAD Core Console 2026
(`ACADVER` 25.1) and ezdxf 1.4.2 (or the exact version the contract and environment allow,
justified). On the frozen, clean candidate:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF0-EXP -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile INTEGRATION -LogDirectory artifacts\agent\<new-name>
```

Bootstrap impact (ezdxf and AutoCAD are external validation tools, not workstation
prerequisites of the product). `FINAL` is not authorized.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

Implementation of the adopted contract only, authorized by the joint instruction of
2026-11-26; a reader outside the acceptance criteria of the contract §12.3 (§14), a mandatory
reader that cannot run, or a normative change stops the closeout of this increment.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch; local merges only for the milestones and the coordinated integration branch;
promotion only by a later author instruction. No push, tags or releases.

## Acceptance and closeout

Final state at most `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW`.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

Technical commits, inventory and registry, verification identities, external conformance
evidence with versions and fixtures, report, smoke guide, `GUIDE_IMPACT = UPDATE`, bootstrap
impact.

## Stop conditions

Those of `cedg-reference-export/v1` §14.
