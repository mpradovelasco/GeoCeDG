# GeoCeDG — PRE-G9B-MAINT-A-DXF0-RC-S0: characterization of the `R-c` document store before implementation

**TASK PROMPT AUTHORIZED BY THE AUTHOR ON 2026-11-26** («GeoCeDG — PRE-G9B-MAINT INTEROP.
Autorización conjunta de RC-S0, RC, EXP, DXF1-S0 y DXF1», §1, §2.2, §4 S1). This is the
reconciled form of the candidate prompt
[`maint-a-dxf0-rc-s0.prompt-candidate.md`](../../../docs/architecture/pre_g9b_maint_a_n2_r1_candidate_prompts/maint-a-dxf0-rc-s0.prompt-candidate.md);
only its former «not authorized» status is reconciled with the joint authorization. Objective,
verification class and prohibitions are unchanged. Where this prompt and the approved contracts
disagree, the contracts and the author's instruction prevail. The joint authorization keeps the
identity, scope, dependencies, checks and closeout conditions of each increment separate.

```text
selfApproved = false; authorApproved = false; implementationAuthorized = true (2026-11-26, joint authorization)
PHASE_KIND   = CHARACTERIZATION; NO PRODUCT CHANGE
DEPENDS_ON   = cedg-reference-store/v1 ADOPTED; ADR 0044 ACCEPTED (satisfied, approval record A-N2)
COORDINATION = single coordinating Claude session; S1 in parallel with MAINT-A-DXF1-S0
```

<!-- geocedg-field: objective -->
## Objective

Produce the evidence that `cedg-reference-store/v1` §14 requires before code: C-1 (every
open, New, replacement, URL, Insert File and recovery route against the prepare-and-commit
rule, with failures injected after parsing), C-2 (isolated GeoCeDG 1.2.2 with a store entry),
C-3 (GeoCeDG Classic with the entry, for the preservation or save-barrier rule), the
current-behavior part of C-5 (inspection and angle-mode scanners, expert worker, recovery
snapshot with a document carrying the entry, refusal or acceptance recorded). C-4 (the full
Open → Save → Reopen cycle at the budget) and the budget part of C-5 need the store
implementation and are closeout gates of `MAINT-A-DXF0-RC` (R3), not part of this increment.
Characterization tests live in a registered `PHASE` selection; no product file changes.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = BOUNDED_PHASE
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF0-RC-S0
PRODUCT_PHASE_EFFECT = NONE (characterization)
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- Commit `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` (`main`, `PRE-G9B-MAINT-A-N2 — NORMATIVE
  CONTRACTS — PASS — AUTHOR APPROVED — PUBLISHED ON MAIN`), tree
  `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6`, plus the governance commit that registers the
  five INTEROP task prompts (no product change).
- Branch `phase/pre-g9b-maint-a-dxf0-rc-s0`; sibling worktree `GeoCeDG-wt-maint-a-dxf0-rc-s0`.

## Authority and evidence hierarchy

1. `AGENTS.md`, current code, tests and serialization contracts at the base.
2. `geocedg/specs/import/reference-store.md` (`cedg-reference-store/v1`), ADR 0044, the A-N2
   approval and closeout records under `docs/validation/`.
3. The operational plan
   [`pre_g9b_maint_interop_implementation_plan_candidate.md`](../../../docs/architecture/pre_g9b_maint_interop_implementation_plan_candidate.md)
   and the coordinated execution proposal (evidence and planning, not authority over the contract).
4. `tools/agent/verify.ps1`, the typed registry, its schemas and
   `geocedg/specs/operations/verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

Characterization tests and fixtures; the `PHASE` registration of this increment and its
inventory regeneration from executed evidence (registry, JUnit inventory, coverage-test pins,
`docs/upstream/modified-files.yml` entries for new test classes); a characterization report under
`docs/validation/`. Scratch probes against an isolated GeoCeDG 1.2.2 image and Classic stay in
the session scratchpad or ignored `artifacts/`.

<!-- geocedg-field: forbidden_scope -->
## Explicitly forbidden scope

Product code and resources; approved specifications; `AGENTS.md`, `CLAUDE.md`, canonical
prompts; `main`; push, merge into `main`, tags, releases, packaging.

## Architectural placement

Tests and probes only; no layer gains or loses behavior.

## Required design/specification

`cedg-reference-store/v1` §14 (C-1 to C-3, current part of C-5) and ADR 0044, approved.

## Geometric invariants and degeneracies

Not applicable to geometry: the store is external reference data outside `Construction`. The
characterization must not associate references with constructions by coordinates, labels,
handles, proximity or order.

## Compatibility and serialization

Observes the current serialization only; nothing is written by product code. Classic and 1.2.2
are observed as they are.

<!-- geocedg-field: required_checks -->
## Required tests and commands

On the frozen, clean candidate commit:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF0-RC-S0 -LogDirectory artifacts\agent\<new-name>
```

Record exact commands, exit codes, run ids, log paths, coverage and diagnostics. `FINAL` is not
authorized.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

Characterization only, authorized by the joint instruction of 2026-11-26. A finding that
contradicts the adopted contract stops the increment for an author decision; it is never
absorbed into code. The coordinator's technical review at P1 is not author approval.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch only; local merges only into the coordinated integration branch; no push, no
promotion to `main`, no tags.

## Acceptance and closeout

Final state at most `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW`.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

Characterization tests, fixtures, report with C-1 to C-3 and the current C-5 behavior, the
verification identities, bootstrap impact (no change expected), `GUIDE_IMPACT = NONE`.

## Stop conditions

An open route that cannot respect prepare-and-commit without a non-additive change; Classic
unable both to preserve and to block; a scanner, worker or recovery route (C-5) whose current
behavior could not be changed to accept the store without a non-additive change; remote
divergence of `main` from the authorized base.
