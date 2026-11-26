# GeoCeDG — PRE-G9B-MAINT-A-DXF1-S0: characterization of numeric persistence and of the creation route for A-DXF1

**TASK PROMPT AUTHORIZED BY THE AUTHOR ON 2026-11-26** («GeoCeDG — PRE-G9B-MAINT INTEROP.
Autorización conjunta de RC-S0, RC, EXP, DXF1-S0 y DXF1», §1, §2.2, §4 S1). This is the
reconciled form of the candidate prompt
[`maint-a-dxf1-s0.prompt-candidate.md`](../../../docs/architecture/pre_g9b_maint_a_n2_r1_candidate_prompts/maint-a-dxf1-s0.prompt-candidate.md);
only its former «not authorized» status is reconciled with the joint authorization. Objective,
verification class and prohibitions are unchanged. Where this prompt and the approved contracts
disagree, the contracts and the author's instruction prevail.

```text
selfApproved = false; authorApproved = false; implementationAuthorized = true (2026-11-26, joint authorization)
PHASE_KIND   = CHARACTERIZATION; NO PRODUCT CHANGE
DEPENDS_ON   = dxf-spline-approximation/v1 ADOPTED (satisfied, approval record A-N2)
COORDINATION = single coordinating Claude session; S1 in parallel with MAINT-A-DXF0-RC-S0
```

<!-- geocedg-field: objective -->
## Objective

Execute NUM-1 to NUM-10 as characterization tests: bit-exact round trips of the chosen input
representation (`dxf-spline-approximation/v1` §12.2) through save/reopen, Undo/Redo, both
clipboards, Insert File and both redefinition routes; byte stability of save → reopen → save;
the replacement-route loss of the provenance block (pinned as a known defect for
`MAINT-A-DXF1`); the 15-digit path pinned; `-0.0`. Measure first values for the constants of
§8 on the AP fixtures with a scratch implementation of the method outside product paths.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = BOUNDED_PHASE
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF1-S0
PRODUCT_PHASE_EFFECT = NONE (characterization)
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- Commit `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` (`main`, A-N2 normative contracts published),
  tree `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6`, plus the governance commit that registers the
  five INTEROP task prompts (no product change).
- Branch `phase/pre-g9b-maint-a-dxf1-s0`; sibling worktree `GeoCeDG-wt-maint-a-dxf1-s0`. Runs
  in parallel with `MAINT-A-DXF0-RC-S0`.

## Authority and evidence hierarchy

1. `AGENTS.md`, current code, tests and serialization contracts at the base.
2. `geocedg/specs/import/dxf-spline-approximation.md` (`dxf-spline-approximation/v1`),
   `geocedg/specs/curves/bspline-2d.md`, `geocedg/specs/import/dxf-spline-reference.md`, ADR 0043,
   the A-N2 approval and closeout records.
3. The operational plan and the coordinated execution proposal (planning evidence).
4. `tools/agent/verify.ps1`, the typed registry, its schemas and `verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

Characterization tests and fixtures; the `PHASE` registration and inventory regeneration from
executed evidence; a characterization report under `docs/validation/`. The scratch
implementation of the method used to measure candidate constants lives outside product paths
(session scratchpad or test sources that are not product code).

<!-- geocedg-field: forbidden_scope -->
## Explicitly forbidden scope

Product code; the kernel number format; approved specifications; `AGENTS.md`, `CLAUDE.md`,
canonical prompts; `main`; push, merge into `main`, tags.

## Architectural placement

Tests and probes only.

## Required design/specification

`dxf-spline-approximation/v1` §8, §12.2 and §15 (NUM cases), approved.

## Geometric invariants and degeneracies

Exact binary64 identity of persisted values, including `-0.0`; no rounding through decimal
paths except the pinned 15-digit path that is characterized as such.

## Compatibility and serialization

Observes current serialization; no product change.

<!-- geocedg-field: required_checks -->
## Required tests and commands

On the frozen, clean candidate commit:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF1-S0 -LogDirectory artifacts\agent\<new-name>
```

`FINAL` is not authorized.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

Characterization only, authorized by the joint instruction of 2026-11-26; a route that is not
exact stops for an author decision (contract §19.1). Candidate constants measured here are
evidence; fixing them is reserved to the author.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch only; local merges only into the coordinated integration branch.

## Acceptance and closeout

Final state at most `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW`.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

Characterization tests, fixtures, report with NUM-1 to NUM-10 and first measured constants,
verification identities, bootstrap impact (no change expected), `GUIDE_IMPACT = NONE`.

## Stop conditions

No exact and byte-stable creation route with standard objects; any need to change the kernel
number format; remote divergence of `main` from the authorized base.
