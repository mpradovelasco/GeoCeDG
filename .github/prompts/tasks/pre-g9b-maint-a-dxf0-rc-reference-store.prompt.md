# GeoCeDG — PRE-G9B-MAINT-A-DXF0-RC: implementation of the `R-c` document store

**TASK PROMPT AUTHORIZED BY THE AUTHOR ON 2026-11-26** («GeoCeDG — PRE-G9B-MAINT INTEROP.
Autorización conjunta de RC-S0, RC, EXP, DXF1-S0 y DXF1», §1, §2.2, §4 S2–S3, §5). This is the
reconciled form of the candidate prompt
[`maint-a-dxf0-rc.prompt-candidate.md`](../../../docs/architecture/pre_g9b_maint_a_n2_r1_candidate_prompts/maint-a-dxf0-rc.prompt-candidate.md);
only its former «not authorized» status is reconciled with the joint authorization. Objective,
verification class, closeout gates and prohibitions are unchanged. Where this prompt and the
approved contracts disagree, the contracts and the author's instruction prevail.

```text
selfApproved = false; authorApproved = false; implementationAuthorized = true (2026-11-26, joint authorization)
PHASE_KIND   = PRODUCT INCREMENT — DOCUMENT STORE OUTSIDE Construction
DEPENDS_ON   = cedg-reference-store/v1 ADOPTED; ADR 0044 ACCEPTED (satisfied);
               MAINT-A-DXF0-RC-S0 REVIEWED by the coordinator at P1
CLOSEOUT     = C-4 and C-5 at the budget are mandatory closeout gates
```

<!-- geocedg-field: objective -->
## Objective

Implement `cedg-reference-store/v1`: first the shared model milestone RC-M (pure types:
reference identifier, export preference, resource-policy values, store snapshot interface and
the interfaces later consumers need, with unit tests; no full document persistence and no
interface yet), then the codec and validation in `org.geocedg.common.importer.dxf` (with the
`values` counter of the contract §5.2 item 12 and, additively, the presence of each of the
groups 210, 220 and 230 in the import record, A-IMP-12, authorized by the author decision
D-R4-1 with its six conditions: presence and original binary64 per component, importer
geometry, admission, diagnostics and interpretation unchanged, presence never inferred from a
value, recorded and effective normal never confused, references outside `Construction` and the
DAG, RC-25 tests), the reader branch and writer step in `MyXMLioJre`, the configurable resource
policy (initial configurable budget 1 500 000 values, not a permanent geometric limit),
prepare-and-commit in every document route, the saved-state rule, the Desktop store addressed by
identifier, the scanners, the Classic opaque preservation or save barrier, the guide and the
cases RC-* of the matrix. Transformed data are persisted, never rebuilt from the model.

```text
CHANGE_ROUTE = ORDINARY; VERIFICATION_CLASS = INTEGRATED_PHASE
PLANNED_ACCEPTANCE = STATIC + PHASE PRE-G9B-MAINT-A-DXF0-RC + INTEGRATION (CORE + FOCUSED)
GUIDE_IMPACT = UPDATE; FINAL = NOT PROPOSED
```

<!-- geocedg-field: implementation_base -->
## Implementation base

- Repository `mpradovelasco/GeoCeDG`.
- Commit `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` (`main`, A-N2 normative contracts published),
  tree `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6`, plus the governance commit that registers the
  five INTEROP task prompts.
- Branch `phase/pre-g9b-maint-a-dxf0-rc`; sibling worktree `GeoCeDG-wt-maint-a-dxf0-rc`. RC-M is
  the first technical commit of the branch; its frozen SHA is merged (never copied) by
  `MAINT-A-DXF0-EXP` and `MAINT-A-DXF1`.

## Authority and evidence hierarchy

1. `AGENTS.md`, current code, tests and serialization contracts at the base.
2. `geocedg/specs/import/reference-store.md`, ADR 0044, `dxf-spline-reference.md`, the A-N2
   approval, adoption and closeout records (D-R4-1 included).
3. RC-S0 evidence reviewed at P1; operational plan §4.1 (file perimeter).
4. `tools/agent/verify.ps1`, the typed registry, its schemas and `verification-levels.md`.

<!-- geocedg-field: allowed_scope -->
## Allowed scope

The files listed in the operational plan §4.1: `org.geocedg.common.importer.dxf` (store codec
and validation, record builders, additive per-group presence of 210/220/230, `values` counter),
`MyXMLioJre` (reader branch and writer step), `AppGeoCeDG`, `GeoCeDGDxfReferenceSession`,
`GeoCeDGDxfReferenceDialogs`, `GeoCeDGDxfReferenceText`, `GeoCeDGDxfReferenceImport`, the
inspection and angle-mode scanners, Classic according to RC-D4, guides and localized texts;
tests; the `PHASE` registration and inventory regeneration from executed evidence;
`docs/upstream/modified-files.yml` entries; an implementation report and a smoke guide.

<!-- geocedg-field: forbidden_scope -->
## Explicitly forbidden scope

`MyXMLHandler`, `MyXMLio.getFullXML`, `doParseXML`, Undo managers, spatial identity, command
codecs, Locus V2, exporters, the B-spline family; any change of the importer's admission,
geometry, diagnostics or interpretation beyond the additive presence of D-R4-1; references in
`Construction` or the DAG; approved specifications (amendments are applied only by the author's
adoption record); `AGENTS.md`, `CLAUDE.md`, canonical prompts; `main`; push, tags, releases.

## Architectural placement

Document/application model and Desktop, with a minimal upstream hook in `MyXMLioJre`; no
geometric authority (AGENTS §4).

## Required design/specification

`cedg-reference-store/v1` and ADR 0044, approved; decision D-R4-1.

## Geometric invariants and degeneracies

References remain external data outside `Construction`, never in the DAG, with their own
durable identity independent of labels, coordinates or indices. Bit-exact validation of source
and transformed data; explicit zeros including `-0.0` preserved; no presence inferred from a
value.

## Compatibility and serialization

Versioned container entry; unknown future versions fail closed with typed diagnostics and the
previous document intact; Classic preserves the entry opaquely or blocks saving; 1.2.2 loses the
entry as declared by the contract.

<!-- geocedg-field: required_checks -->
## Required tests and commands

RC-1 to RC-26 (RC-25 (f) included), SEP-5 and C-1 regression; DX-1 to DX-13 non-regression;
**C-4 as a closeout gate** (R3): the full Open → Save → Reopen cycle on the implementation at the
budget, including the worst admissible case at 100 % of `maxEntryBytes` (maximum string
occupancy), with a minimum-heap sweep up to 1 GiB, compared with the R3 measurements, plus the
reader-safety cases of the contract §14; **the budget part of C-5 as a closeout gate**:
inspection and angle-mode scanners, expert worker and recovery snapshot with stores at the
budget, the entry recognized and validated, no 4 MiB refusal. On the frozen, clean candidate:

```powershell
git diff --check <base> HEAD
& tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile PHASE -Phase PRE-G9B-MAINT-A-DXF0-RC -LogDirectory artifacts\agent\<new-name>
& tools/agent/verify.ps1 -Profile INTEGRATION -LogDirectory artifacts\agent\<new-name>
```

Bootstrap impact review. `FINAL` is not authorized; an obligation beyond `CORE + FOCUSED` is
recorded as a `VERIFICATION_ESCALATION_REQUEST`.

<!-- geocedg-field: authorization_boundary -->
## Authorization boundary

Implementation of the adopted contract only, authorized by the joint instruction of
2026-11-26; any normative change stops the increment. The budget is never reduced silently: an
incompatible measurement is documented and raised to the author.

<!-- geocedg-field: publication_boundary -->
## Publication boundary

Local branch; local merges of RC-M into EXP and DXF1 and of the candidate into
`integration/pre-g9b-maint-interop`; promotion only by a later author instruction naming exact
SHAs. No push, tags or releases.

## Acceptance and closeout

Final state at most `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW`, with the
author smoke pending.

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## Required artifacts

RC-M and technical commits, inventory and registry, verification identities, C-4 and C-5
evidence, implementation report, smoke guide, `GUIDE_IMPACT = UPDATE`, bootstrap impact.

## Stop conditions

Those of `cedg-reference-store/v1` §16; a silent loss on any route; a change of the importer's
geometric behavior, admission, diagnostics or interpretation beyond the additive presence of
D-R4-1; a resource policy that cannot reject an over-budget document without truncation; a C-5
route that still refuses a store at the budget; a C-4 result that does not confirm the budget
(the increment does not close; the budget is revised on that evidence by the author); a need to
touch `MyXMLHandler` or Undo.
