# GeoCeDG — PRE-G9B-MAINT-A-DXF1: exact conversion and approximation of DXF references

**TASK PROMPT AUTHORIZED BY THE AUTHOR ON 2026-11-26** («GeoCeDG — PRE-G9B-MAINT INTEROP.
Autorización conjunta de RC-S0, RC, EXP, DXF1-S0 y DXF1», §1, §2.2, §4 S2–S3, §7). This is the
reconciled form of the candidate prompt
[`maint-a-dxf1.prompt-candidate.md`](../../../docs/architecture/pre_g9b_maint_a_n2_r1_candidate_prompts/maint-a-dxf1.prompt-candidate.md);
only its former «not authorized» status is reconciled with the joint authorization. Objective,
verification class, the reserved constants decision and prohibitions are unchanged. Where this
prompt and the approved contracts disagree, the contracts and the author's instruction prevail.

```text
selfApproved = false; authorApproved = false; implementationAuthorized = true (2026-11-26, joint authorization)
PHASE_KIND   = PRODUCT INCREMENT — CONVERSION AND APPROXIMATION INTO bspline-2d/v1
DEPENDS_ON   = dxf-spline-approximation/v1 ADOPTED (satisfied); MAINT-A-DXF1-S0 REVIEWED at P1;
               MAINT-A-DXF0-RC INTEGRATED (service and interface); RC-M MERGED
RESERVED     = the constants bspline-param-lsq-constants/v1 are fixed only by the author
```

<!-- geocedg-field: objective -->
## Objective

Implement `dxf-spline-approximation/v1` without the certified bound. Its first commit is the
milestone DXF1-M: the read-only parser of the `approximationProvenance` grammar `v1`, the
applicability computation and the permitted informative reads (§10, §11), additive in the family
code, with focused unit tests, without changing geometry or adding DAG dependencies; EXP merges
it. Then: exact conversion of compatible polynomial references; the parametric least-squares
method with Householder QR on the original parameter, fixed endpoints, the approved knot
strategy, adaptive refinement, the three disjoint measure sets (fit, refinement, verification),
the sampled residual, the independent numerical estimate, typed diagnostics, work limits and
cancellation and the stop rules; atomic construction; the provenance block grammar, its GeoCeDG
factory and applicability by definition digest (closing BS-24); the replacement-route
preservation of the block; the exact input representation with its self-check; no persisted
failure history (immediate diagnostic and session report); Desktop action, dialog, inspector
text and report; cases AP-1 to AP-11, AP-14, NUM-1 to NUM-10, SEP-7, SEP-8, and the export cases
RX-7 and RX-18 that need the operation. The pure library part may be developed while
`MAINT-A-DXF0-RC` progresses; the service and interface integrate after it. The reference stays
an independent external datum; the operation creates a new CeDG construction.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = INTEGRATED_PHASE
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF1 + INTEGRATION (CORE + FOCUSED)
GUIDE_IMPACT = UPDATE; FINAL = NOT PROPOSED
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- Commit `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` (`main`, A-N2 normative contracts published),
  tree `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6`, plus the governance commit that registers the
  five INTEROP task prompts; DXF1-M as the first technical commit; explicit merge of the frozen
  RC-M; the service and interface after RC is integrated, by merge.
- Branch `phase/pre-g9b-maint-a-dxf1`; sibling worktree `GeoCeDG-wt-maint-a-dxf1`.

## Authority and evidence hierarchy

1. `AGENTS.md` (§1.8, §4), current code, tests and serialization contracts at the base.
2. `geocedg/specs/import/dxf-spline-approximation.md`, `geocedg/specs/curves/bspline-2d.md`,
   `dxf-spline-reference.md`, `reference-store.md`, ADR 0043, the A-N2 approval and closeout
   records.
3. DXF1-S0 evidence reviewed at P1; operational plan §4.3 (file perimeter).
4. `tools/agent/verify.ps1`, the typed registry, its schemas and `verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

The files of the operational plan §4.3: new classes in `org.geocedg.common.math.bspline`; a new
service package outside the kernel; `org.geocedg.common.kernel.bspline` additively (factory of
`PersistedContract`, provenance class, applicability, block preservation on replacement
redefinition); Desktop action, dialog, report and session report; guides and localized texts;
tests; the `PHASE` registration and inventory regeneration; `docs/upstream/modified-files.yml`
entries; report and smoke guide. Candidate constants are explicit, named and marked as
candidates in code and report.

<!-- geocedg-field: forbidden_scope -->
## Explicitly forbidden scope

The exporter; `MyXMLHandler`; the XML string template and kernel number format; the family
element grammar; the store schema and any write to the store; the certified bound
(`MAINT-A-DXF1b`); weights in the produced construction; an alternative fitting algorithm; a
second geometric authority; fitting and orchestration inside the geometric kernel; approved
specifications; `AGENTS.md`, `CLAUDE.md`, canonical prompts; `main`; push, tags.

## Architectural placement

Pure library plus a service outside the kernel and Desktop; only the GeoCeDG B-spline family
code receives the additive internal semantics and provenance that the contracts authorize.

## Required design/specification

`dxf-spline-approximation/v1` and `bspline-2d/v1`, approved; constants
`bspline-param-lsq-constants/v1` reserved to the author.

## Geometric invariants and degeneracies

A failed approximation creates no partial construction, adds no Undo step, leaves the reference
unchanged and keeps no persisted attempt history; an approximation that misses the tolerance is
never presented as valid; exact conversion is distinguished from approximation; endpoints fixed;
determinism for fixed input and constants.

## Compatibility and serialization

Exact binary64 persistence of inputs (no 15-digit path), passive provenance block preserved on
compatible redefinition, applicability lost after incompatible edits and restored by Undo.

<!-- geocedg-field: required_checks -->
## Required tests and commands

The cases listed in the objective; A2 and A-DXF0 non-regression; persistence, applicability after
editing, Undo/Redo, copy/paste and redefinition. On the frozen, clean candidate:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF1 -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile INTEGRATION -LogDirectory artifacts\agent\<new-name>
```

`FINAL` is not authorized.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

Implementation of the adopted contract only, authorized by the joint instruction of
2026-11-26; constants stay candidates until the author fixes them on the measured evidence, and
the increment cannot close as conforming before that decision.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch; local merges only for the milestones and the coordinated integration branch;
promotion only by a later author instruction. No push, tags or releases.

## Acceptance and closeout

Final state at most `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW`, conditioned on
the author's decision on the constants.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

DXF1-M and technical commits, inventory and registry, verification identities, measured
constants table with evidence, report, smoke guide, `GUIDE_IMPACT = UPDATE`, bootstrap impact.

## Stop conditions

Those of `dxf-spline-approximation/v1` §19; the need to fix the constants definitively (author
decision).
