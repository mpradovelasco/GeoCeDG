# Locus V2 2D intersection semantics

| Field | Value |
|---|---|
| Status | **NORMATIVE / AUTHOR-APPROVED R1 BASE; G9U0-R4 DETERMINISTIC-SELECTION REFINEMENT — PASS — AUTHOR APPROVED; PRE-G9B-CU2 SCOPE NOTE (A2.5) — ARCHITECTURE AUTHOR APPROVED (2026-10-21); PASS — AUTHOR APPROVED WITH THE CU2 CLOSEOUT (2026-10-24); PRE-G9B-CU3 AMENDMENT (VERSION 1.3) — DESIGN AUTHOR APPROVED (2026-10-24), IMPLEMENTATION AUTHORIZED, NOT YET APPROVED AS PRODUCT; CONSTRUCTIVE AUTHORITY AMENDMENT (VERSION 1.4, LAST SECTION, ONLY UNDER `constructive-authority/v1`) — AUTHOR APPROVED AS CONTRACT (2026-10-25), IMPLEMENTATION AUTHORIZED IN INCREMENTS E1 TO E4, NOT YET APPROVED AS PRODUCT; CONSTRUCTIVE ADMISSION POLICY V2 AMENDMENT (VERSION 1.5, LAST SECTION, `cu3-certified-admission/v2`, ONLY UNDER `constructive-authority/v1`) — NORMATIVE DECISIONS AUTHOR APPROVED (2026-10-26), IMPLEMENTATION AUTHORIZED BEHIND ITS VALIDITY GATE, NOT YET APPROVED AS PRODUCT; CU3-B2 REGULAR TANGENT CONTACT AMENDMENT (VERSION 1.6, LAST SECTION, ONLY UNDER `constructive-authority/v1`) — AUTHOR APPROVED AS CONTRACT (2026-10-28), IMPLEMENTATION AUTHORIZED (G-B2-2), NOT YET APPROVED AS PRODUCT; CONDITIONED USE AMENDMENT (VERSION 1.7, LAST SECTION, ADR 0042) — AUTHOR APPROVED AS CONTRACT (2026-11-22), IMPLEMENTATION AUTHORIZED IN INCREMENT I4, NOT YET APPROVED AS PRODUCT** |
| Version | `1.7` (`1.2` with bounded G9U0-R4 refinement, amended by `PRE-G9B-CU3` in `1.3`, by its constructive authority amendment in `1.4`, by its constructive admission policy v2 amendment in `1.5` by its CU3-B2 regular tangent contact amendment in `1.6` and by the conditioned use amendment of ADR 0042 in `1.7`) |
| Phase | G8 planning, G8A, G8B-R1, G8B, G8C design, G8C1 and G8C2 `PASS — AUTHOR APPROVED`; G8 global `PASS — AUTHOR APPROVED`; G9U0-R4 `PASS — AUTHOR APPROVED` after retained failed intermediate smokes and final four-root/reactivation re-smokes `PASS` |
| Scope | Internal two-dimensional Locus V2 intersection semantics |
| Product state | Experimental, internal, disabled by default |
| Approval | G8 base author-approved on 2026-08-14/15; the author made deterministic semantic selection authoritative for R4, accepted bounded intrinsic phase/rank on 2026-08-29 and approved final R4 after both final re-smokes |
| Architecture decision | Accepted ADR 0008 with R1 clarification; Accepted ADR 0017 for the bounded public single-Locus phase/rank selector; [ADR 0039](../../../docs/adr/0039-locus-v2-structural-points-and-certified-contact-evidence.md), accepted as architecture on 2026-10-24, for the `PRE-G9B-CU3` amendment; [ADR 0040](../../../docs/adr/0040-constructive-geometric-authority-and-relation-integrity.md), accepted as architecture on 2026-10-25, for the constructive authority amendment |

This normative contract incorporates the G8A characterization evidence and
the final author decisions D1–D17. The separately invoked G8B task produced an
internal implementation within the boundary below. The final author review
approves both that minimum kernel and the author-directed G8B-R1 normative
clarification of selected-solution admissibility. Approval does not make the
behavior public or close the remaining extended G8 families.

The G9U0-R4 candidate adds only the bounded public current-snapshot selection
refinement in section 6.2, its tolerance clarification in section 8.2 and its
public token lifecycle in section 10. Those paragraphs record the author's
deterministic policy and Accepted ADR 0017; implementation is `PASS — AUTHOR
APPROVED`. The four-root correction adds an intrinsic oriented
domain phase/rank only to a repeated base selector; its adaptive periodic
phase-tube/cell certificate is separate revision-scoped topology evidence. The
correction neither admits extrinsic enumeration order nor weakens numerical,
topology or ambiguity evidence.

G9U0-R4 is `PASS — AUTHOR APPROVED`. G9U0-R5 and G9U1 remain unexecuted;
this refinement does not authorize either successor.

## 1. Governing principles

### 1.1 Fundamental CeDG requirement

Locus V2 must participate as a first-class geometric entity in intersection
and incidence operations with each supported family of ordinary 2D geometric
objects. Every finite solution must be semantically identifiable, and that
identity must participate correctly in normal dynamic dependencies when the
construction changes.

This is a structural CeDG requirement because locus-defined projection curves
are genuine intermediate geometric results used by later descriptive-geometry
procedures:

```text
CeDG construction
    -> Locus V2 geometric projection
    -> native intersection with another 2D geometric entity
    -> identified intersection solution(s)
    -> downstream CeDG construction
    -> normal dynamic propagation
```

A solution may serve as a stable input to later construction steps whenever
geometric continuation is unambiguous. It must not be reduced to an anonymous
coordinate computed at one revision. Constructive traceability,
branch/component provenance, semantic parameterization, solution identity,
dynamic update, topology changes, and degenerations remain explicit. This
requirement does not imply broad initial family support; each target family is
promoted separately after evidence.

### 1.2 Geometric authority

An intersection result is derived from the semantic construction, not from a
drawn approximation. The following remain authoritative:

- `GeoLocusV2` identity and current `LocusDefinition2D` revision;
- provider-owned branch keys, valid components, orientation, periodicity, and
  canonical semantic parameters;
- deterministic semantic evaluation `F_j(t)` and its quality evidence;
- the second object's actual kernel-owned equation, parameterization, or
  incidence contract; and
- normal Construction dependency and invalidation order.

The following are never intersection authority:

- `LocusRenderCache2D`, render vertices, screen polylines, or tessellation;
- legacy `GeoLocus.myPointList` or any legacy locus sample;
- viewport, zoom, DPI, screen scale, or pixel tolerance;
- graphical proximity, labels, creation order, or output order; and
- G7 metric component state or cumulative-length partitions.

A sampled semantic partition may be a broad-phase accelerator only when its
conservative safety contract is established. Every candidate must still
be refined and verified against the semantic evaluator and the target's
authority.

## 2. Mathematical object

For one Locus V2 branch `j`, let

\[
F_j : V_j \longrightarrow \mathbb{R}^2,
\qquad
V_j=\bigcup_k V_{j,k},
\]

where each `V_{j,k}` is a provider-declared valid semantic-parameter component.
Intersection is solved component by component. A discontinuity or invalid gap
is not crossed by a numerical bracket and does not create an implicit geometric
connection.

### 2.1 Locus versus an analytic/incidence target

For a target object `O`, an approved target adapter supplies an authoritative
residual or incidence predicate. When a scalar residual exists,

\[
h_{j,O}(t)=R_O(F_j(t))=0,
\qquad t\in V_{j,k}.
\]

`R_O` includes a declared normalization policy. Multiplying an equation by a
nonzero scalar must not change acceptance, classification, or completeness.

The initial target authorities are as follows:

| Target | Authoritative geometric form | Additional membership rule |
|---|---|---|
| line | normalized homogeneous equation `a x + b y + c = 0` from the current `GeoLine` coefficients | none beyond full-line incidence |
| segment | the support-line residual | current `GeoSegment` finite parameter/endpoints and limited-path policy |
| ray | the support-line residual | current `GeoRay` one-sided parameter and limited-path policy |
| circle | signed model-distance-equivalent residual derived from the current, verified nondegenerate `GeoConic` circle state | full-circle incidence |

The target adapter must distinguish support-curve incidence from membership in
a limited object. A root on the support line but outside a segment or ray is not
an intersection with that limited object. Full conics are deferred from the
minimum G8B family together with functions, general implicit curves and
locus–locus intersections.

### 2.2 Parametric versus parametric

For semantic curves

\[
F(t),\qquad Q(u),
\]

an intersection solves

\[
F(t)-Q(u)=0
\]

over both valid semantic domains. The result must retain both source parameters
and source identities. This is a two-parameter problem with dual topology and
overlap semantics; it is deferred from the minimum G8B candidate.

### 2.3 Implicit curves

For an implicit curve with authoritative kernel expression

\[
G(x,y)=0,
\]

the locus equation is

\[
G(F_j(t))=0.
\]

The current `GeoImplicit` interface supplies `evaluateImplicitCurve(x,y)`,
`derivativeX`, `derivativeY`, and polynomial coefficients when available.
`GeoImplicitCurve` can also evaluate a non-polynomial expression when the
coefficient array is absent. These are real authority seams, but they do not by
themselves establish residual normalization, root-set completeness, or a
bounded solver. The author-approved G8C1 extension now defines a regular,
finite-coefficient polynomial subset; singular and nonpolynomial/general
implicit curves remain deferred. G8 must not manufacture an implicit conversion
for unrelated objects.

### 2.4 Functions

For an explicit function with a construction-owned domain, a possible residual
is `y-f(x)`. The current `GeoFunction.getMinParameter()` and
`getMaxParameter()` are view-clipped, so they are not an acceptable semantic
domain. The author-approved G8C1 extension therefore supports only real
`GeoFunction` targets with an explicit finite semantic domain and established
valid components; unrestricted/view-bounded functions remain deferred.

## 3. Query model

The immutable query records at least:

```text
source locus runtime identity
source semantic revision
target runtime identity and target kind
intersection algorithm/policy version
root-isolation policy
residual/tangency/deduplication/continuation policy versions
deterministic work budget
requested support/completeness level
```

The target runtime identity is scoped to the active Construction. Public or
persistent target identity is outside G8. The query algorithm owns a monotonic
input/topology revision for coherent publication because ordinary analytic
GeoElements do not expose a semantic revision equivalent to `GeoLocusV2`.

## 4. Rich result model

The result is a closed immutable set value, conceptually
`LocusIntersectionResult2D`, with independent axes rather than a nullable list
of points.

### 4.1 Query-level axes

| Axis | Values | Meaning |
|---|---|---|
| computation | `SUCCESS`, `INVALID_INPUT`, `UNSUPPORTED`, `NUMERICAL_FAILURE`, `WORK_LIMIT_REACHED` | whether the requested computation executed under its contract |
| completeness | `COMPLETE`, `INCOMPLETE`, `NOT_ESTABLISHED` | whether every solution in the supported semantic query domain has been accounted for |
| geometry kind | `EMPTY`, `FINITE`, `OVERLAP`, `INFINITELY_MANY`, `UNSUPPORTED_OVERLAP`, `UNRESOLVED` | established geometric shape of the result set |
| currentness | `CURRENT`, `NON_CURRENT` | whether the payload is bound to the publisher's current input revision |
| support level | `EXACT`, `CERTIFIED`, `VERIFIED_UNCERTIFIED`, `UNSUPPORTED` | strength of the intersection claim, separate from coordinate guarantee |

The following combinations are mandatory:

- `EMPTY` requires `COMPLETE` completeness;
- `FINITE` with `INCOMPLETE` means a verified subset, not the complete
  result set;
- `FINITE` with `NOT_ESTABLISHED` means the capability has not determined
  whether other solutions exist;
- `OVERLAP` and `INFINITELY_MANY` require affirmative evidence and carry no
  arbitrary sampled substitute;
- `UNSUPPORTED_OVERLAP` records a detected overlap whose complete geometry
  cannot be resolved under the current capability;
- `WORK_LIMIT_REACHED` and unresolved tangency cannot be presented as `EMPTY`;
- an invalid or unsupported input carries no stale solution list; and
- a result may be structurally defined and diagnostic even when it cannot
  yield ordinary point outputs.

### 4.2 Source and provenance fields

Every result records:

- source locus identity and semantic revision;
- target runtime identity, target kind, and coherent input revision;
- branch/component search coverage attempted and completed as evidence for the
  independent completeness axis;
- algorithm, target-adapter, policy, and tolerance versions;
- aggregate support and G6 `NumericGuarantee` values;
- deterministic work consumed versus allowed;
- cache/index mode and cache-disabled equivalence provenance; and
- immutable typed diagnostics.

### 4.3 Solution value

Each finite solution records at least:

```text
root continuation token
identity/continuation status
topology epoch and established or candidate parent/child root lineage
locus identity and source semantic revision
branch key
resolved valid-component binding
provider-canonical semantic parameter
optional isolating semantic-parameter interval
target parameter when the target is parametric
evaluated finite world coordinate
raw and normalized residual evidence
absolute/relative residual policy used
root-isolation and refinement method
local semantic-root isolation status (`ESTABLISHED` or `NOT_ESTABLISHED`)
iteration/evaluation evidence
contact-order classification and its evidence
domain-location classification
source regularity
support level and G6 NumericGuarantee
currentness and typed diagnostics
```

Coordinates exist only for a verified finite solution. NaN, infinity, negative
sentinels, magic multiplicity values, and null-as-state are prohibited.

## 5. Classification taxonomy

Classification is orthogonal; one enum must not collapse contact, domain
location, regularity, and result-set geometry.

### 5.1 Contact and multiplicity

Contact classification and multiplicity evidence are separate:

- `TRANSVERSE_ESTABLISHED`: transverse crossing is established;
- `TANGENT_ESTABLISHED`: non-transverse/tangent contact is established even if
  its exact multiplicity is not;
- `CONTACT_UNDETERMINED`: the root is verified but contact class is not; and
- multiplicity is either an established positive integer/order with its
  analytic, differential, or certified evidence, or `NOT_ESTABLISHED`.

`HIGHER_MULTIPLE` may be a derived classification only when the relevant order
is established. Neither tangency nor multiplicity follows from a small
residual alone. Sign-change isolation is insufficient for even-multiplicity
roots, and uncertainty must not become a false transverse or no-root result.

When transverse contact orientation participates in the G9U0-R4 current-root
germ, it is a canonical geometric orientation, not the arbitrary sign of one
algebraic representation. Equivalent nonzero scalar representations preserve
the germ for an unoriented line/segment, a central conic, a parabola and a
regular polynomial implicit curve. Ray direction remains semantic and is not
canonicalized away as unoriented support-line freedom.

### 5.2 Domain location

- `INTERIOR`;
- `INCLUDED_ENDPOINT`;
- `PERIODIC_SEAM`; and
- `ISOLATED_COMPONENT` when the provider declares a zero-dimensional valid
  component.

An open endpoint is not a root merely because a limiting residual is small.
Limit intersections require a separately approved limit contract.

### 5.3 Non-solution and set-level cases

- a discontinuity or invalid-domain boundary is a typed diagnostic and
  isolation boundary;
- a collapsed branch intersecting the target may represent infinitely many
  constructive preimages at one coordinate and must not be silently reduced to
  one ordinary root;
- coincident/overlapping geometry is a positive set-level result;
- ordinary absence is `EMPTY` only with `COMPLETE` completeness; and
- unsupported or unresolved numerical cases remain distinct from absence.

## 6. Dynamic root identity

### 6.1 Identity context

An internal G8 continuation token remains bounded to its active algorithm and
source pair. A public G9U0 exact token is durable through its owning rich result
and persisted token ledger. In both cases the semantic identity context
contains:

```text
source-pair identity
constructive intersection lineage
applicable branch lineage
topology/continuation context
explicit continuation relation when established
```

The separate revision-scoped numerical/localization evidence contains:

```text
current locus and target/input revisions
resolved valid-component binding for that revision
provider-canonical root parameter
isolating semantic-parameter interval
optional target parameter
residual and tolerance evidence
solver/refinement state or certificate
```

A root isolating interval is localization/certification evidence for a
revision. It is not, by itself, fundamental durable identity. An equivalent
monotone reparameterization must not create a new geometric intersection merely
because the parameter value or isolating interval changes. Labels, output
indices, coordinates, render order, and nearest-neighbour screen/world matching
are excluded.

The durable selector/token binding and the current topology certificate are
separate axes. The selector says which semantic root an opaque allocation names;
the current certificate says whether that allocation is admissible in this
revision. Failure to establish current admissibility does not authorize another
root to acquire the token.

The per-root identity status is closed and independent of numeric validity,
with values equivalent to `CONTINUATION_ESTABLISHED`,
`DETERMINISTIC_SELECTION_ESTABLISHED`, `NEW_TOPOLOGICAL_SOLUTION`,
`AMBIGUOUS_CONTINUATION`, `IDENTITY_DISCONTINUITY`, and `NOT_ESTABLISHED`.

### 6.2 Continuation without topology change

Internal G8 continuation may preserve a token only through its approved
explicit semantic relation. Mapped intervals and semantic parameters may
support that relation, but remain revision-scoped evidence rather than
identity. G8A characterized ordinary source motion, equivalent monotone
reparameterization, allowed orientation reversal and periodic seams.

For the public one-parameter G9U0-R4 subset, current deterministic selection is
authoritative. Every eligible current root first defines a base selector from
its stable semantic component lineage plus a typed oriented transverse
current-root germ. The germ carries the contact-indicator identity and
established orientation. When that base selector is already unique, it remains
the complete root selector and acquires no ordinal dimension.

Only when two or more eligible roots share that exact base selector may the
resolver enrich it with the intrinsic phase/rank authorized by ADR 0017. The
complete enriched selector binds:

```text
stable branch/component lineage
+ typed transverse germ/collision class
+ declared semantic orientation
+ periodic/nonperiodic domain kind
+ verified collision-group cardinality
+ intrinsic oriented phase/rank
```

The rank is induced by the explicit oriented one-dimensional semantic
component. Canonical root parameters and pairwise disjoint local isolating
intervals prove that ordering, but their raw values and bits are not durable
identity material. Solver discovery order, output/list position, construction
or XML index, Cartesian left/right order and UI `Solution N` remain
non-authoritative. The ordinal alone is never identity. The token ledger
separately binds the result owner, source pair, constructive lineage, topology
context, provider/parameter contract and target contract.

Contact orientation is canonical under legitimate nonzero scalar changes of
an equivalent target representation. An unoriented line or segment fixes the
sign from a deterministic support-normal convention. A central conic fixes it
from the center level, a parabola from the nonzero quadratic trace, and a
regular polynomial implicit curve from the leading nonzero monomial ordered by
total degree then x degree. Exact zero padding does not affect that polynomial
rule. A ray retains its directed support orientation because reversing a ray
is a semantic change, not an equivalent representation.

On a nonperiodic component, phase rank starts at the declared component start
and follows the declared orientation. On a complete periodic component, the
explicit oriented fundamental interval is the deterministic phase frame and
its half-open endpoints represent one semantic parameter. A repeated-selector
interval that reaches that seam is not assigned by a heuristic. The affected
ranked identity becomes non-current. Insufficient intrinsic cyclic evidence
places its complete prior token group in durable periodic quarantine. A later
unique cyclic offset zero releases/reuses that group; a unique proved nonzero
offset reports a typed discontinuity and permanently retires it; absent or
multiple offsets keep it quarantined. This is the explicit monodromy boundary: R4
does not add Cartesian proximity, a mutable winding counter or movement history
to manufacture a globally continuous circle labeling.

Only a complete base or enriched selector unique among the current published
finite roots for that constructive result may allocate or resolve a durable
token. Unique selectors are processed in canonical selector order. On first
publication they receive distinct opaque ledger allocations and report
`NEW_TOPOLOGICAL_SOLUTION` / `APPEARED`, without claiming historical
continuation. On recomputation, the same exact ledger binding reports
`DETERMINISTIC_SELECTION_ESTABLISHED` even when its semantic parameter has
moved. Exact parameter equality across revisions is not required.

Previous/current root comparison may provide bounded continuity and topology
diagnostics. It may confirm that deterministic selection was also continuous,
but it cannot select, mint, transfer or replace a token. Thus the same final
regular snapshot has the same binding after direct, incremental,
forward/reverse or save/reopen histories. Determinism remains authoritative
when a continuity heuristic would disagree.

There is one conservative prior-reuse guard for a complete ranked periodic
collision group. Current reuse of any old token requires an adaptive intrinsic
periodic phase-tube/cell certificate. Prior and current canonical phases and
disjoint isolating intervals must define nonintersecting same-rank tubes inside
the nearest cyclic root gaps, yielding a complete bijection with the same
complete selectors. A fixed component fraction such as `span / 256`, an
isolation subdivision count and one UI update size are not topology evidence.
A missing, ambiguous, incomplete or non-bijective certificate fails closed into
durable periodic quarantine. A unique offset zero releases the exact group, a
proved unique nonzero cyclic selector shift permanently retires only the
affected ranked group, and absent/nonunique offset evidence retains quarantine;
an unaffected group remains current. The certificate still does not select the
current root and never becomes ledger identity. For an ordinary nonperiodic
group, absence of the bounded relation is not identity authority and does not
override a unique current-snapshot selector.

If the repeated base-selector group does not have coherent component,
orientation and domain-kind evidence, pairwise disjoint isolating intervals or
one verified cardinality, it remains ambiguous and fails closed with
non-durable revision-local handles. Collision-group membership/cardinality
change, orientation or component redefinition, tangency, merge/split, overlap,
root-local unresolved evidence, non-isolation and a proved periodic rank
rotation are permanent identity barriers. A rotation that merely cannot be
excluded because the relation is missing, ambiguous, budget-exhausted,
incomplete or non-bijective is a fail-closed quarantine condition, not evidence
that a rotation occurred. No prior token is transferred to whichever root later
occupies the same integer rank.

Each unresolved candidate records its exact semantic component. One on the
solution's resolved valid component is a local veto; one on another component
affects global/work evidence but does not veto the independently established
root. Global enumeration status remains a separate axis.

The current R4 author smoke has two cases. Case A, the canonical two-root
midpoint/circle construction, passed. Case B's byte-exact four-solution
construction initially publishes four current, transverse, locally isolated
roots with `ESTIMATED_ERROR`, zero unresolved candidates and global
`NOT_ESTABLISHED`. All share one semantic component; two have the positive
oriented circle-residual germ and two the negative germ. Each repeated
base-selector pair has disjoint semantic isolating intervals, so the authorized
intrinsic phase dimension produces four unique complete selectors, four exact
opaque tokens and four initially materialized points. Case B then failed during
ordinary regular motion because the former fixed `span / 256` relation rejected
one valid root displacement in each group. The adaptive phase-tube certificate
is the bounded correction; author re-smoke remains pending. No part of this
chronology establishes a stronger numerical certificate or global completeness.

A materialization policy MUST NOT override a duplicate complete selector,
absent exact token or ambiguous lineage. Bounded adaptive refinement may
truthfully strengthen local numerical/isolation evidence, but R4 adds no weaker
certification/materialization tier. The four-root correction is an identity
refinement, not certification relaxation.

Public ledger persistence uses strict canonical format v4 with a separate
current-root selector binding and explicit claimed-active/claimed-dormant plus
periodic-quarantine lifecycle status. `PERIODIC_QUARANTINE` (`q`) retains
complete unclaimed group evidence; `CLAIMED_PERIODIC_QUARANTINE` (`r`) retains
that evidence for an existing materialized point. Neither is current or
point-admissible. Canonical format v3 phase state remains importable, while v1
and v2 remain importable only for authentic pre-phase state. Intrinsic
phase/rank bindings are legal in v3 and v4; claimed/quarantine lifecycle states
are legal only in v4. A v3 phase state falsely relabeled as v2, or a v4 claimed/quarantined state
relabeled as an older version, is rejected rather than silently interpreted
under an earlier schema. An older exact token is preserved only under one
compatible semantic binding; otherwise migration fails closed. The external
`locus-root/v3` token envelope remains unchanged, and forged, duplicate,
incomplete or noncanonical bindings fail closed.

Legacy singleton token material is pre-phase by contract and MUST NOT be bound
to an intrinsic-phase selector. A runtime migration request for such a selector
allocates fresh opaque material rather than reusing the singleton. A persisted
snapshot manipulated to attach that legacy material to an intrinsic-phase
selector is rejected on import. This restriction is independent of the
separate versioned phase and claimed-lifecycle rejection rules.

### 6.3 Topology events

G8A rejected universal merge/split genealogy. The normative policy is to
publish explicit topology/identity events and candidate relations, while
preserving an existing token only when continuation is uniquely established:

| Event | Identity effect |
|---|---|
| two simple roots merge at tangency | parents terminate; one tangent-event token records the candidate parent set when robustly established |
| tangent root splits into two | the tangent-event token terminates; new child tokens record the candidate parent relation when robustly established |
| unique-base-selector root crosses a provider periodic seam | preserve one token only through the already approved canonical seam equivalence |
| repeated-base-selector phase interval reaches/crosses the periodic seam | quarantine while the cyclic offset is insufficient/nonunique; release only on unique offset zero; permanently retire only on proved unique nonzero offset; never rotate by proximity or winding history |
| root reaches an included component boundary | preserve through the boundary event only while the root remains valid; record boundary classification |
| root crosses an invalid gap/open boundary | terminate; any later root is new unless approved provider lineage proves a semantic continuation |
| source branch splits/merges | follow explicit G6 branch lineage, then create corresponding root lineage; no guessed association |
| source becomes undefined | current result becomes a coherent failure/non-current payload; no old coordinate survives as current |
| source recovers | reuse a token only if the approved continuation evidence spans the event; otherwise create a new topology epoch |

When merge/split evidence names several candidate parents, the implementation
MUST canonicalize the parent records once by opaque parent token and derive both
the published token list and the corresponding continuation-key list from that
same ordered record sequence. It MUST NOT sort tokens and keys independently or
lose their association. This ordering makes diagnostics deterministic; it does
not select a continuation or make token order semantic identity.

G8A tested `2 -> 1 -> 2` and reverse traversal, symmetric cases with
intrinsically ambiguous child correspondence, periodic-seam interaction, and
branch/component changes near the same event. Universal child genealogy
failed the symmetric/reverse evidence. The contract therefore uses new
topology-event tokens, candidate parent/child sets and explicit ambiguity
or discontinuity unless one semantic continuation is uniquely established.
Unsupported topology families return an explicit state instead of fabricated
continuity.

## 7. Numerical capability and evidence

### 7.1 Capability hierarchy

The author-approved capability order is:

1. exact symbolic/arithmetic intersection capability;
2. certified interval residual/bounds capability;
3. deterministic differential capability with safeguarded isolation and
   refinement;
4. deterministic evaluator-only adaptive capability; and
5. unsupported.

An exact target equation does not upgrade floating-point locus evaluations.
The result directly reuses
`LocusSemanticMetadata2D.NumericGuarantee` for coordinate/numeric assurance and
records separate intersection support and completeness levels.

### 7.2 Isolation and refinement

G8A compared:

- interval/subdivision isolation over each valid semantic component;
- sign-change brackets for odd roots;
- stationary-point, residual-minimum, derivative, or interval-Newton evidence
  for even/multiple roots;
- safeguarded Newton/Brent-style refinement where its preconditions hold;
- endpoint and periodic-seam checks under provider policy; and
- optional semantic bounding boxes or spatial indexes as broad phase only.

Every candidate is re-evaluated through a coherent
`LocusEvaluationSession2D`, checked against limited-target membership, and
verified with normalized residual evidence. A candidate rejected at verification
is diagnostic evidence, not a hidden point.

### 7.3 Completeness

Completeness answers a different question from per-root validity: has every
intersection satisfying the query over the supported semantic domain been
accounted for? Solver convergence and several verified roots do not establish
that no additional root was missed.

- `COMPLETE` requires approved exhaustive isolation/exclusion evidence over the
  full supported query domain. A complete empty result is valid.
- `INCOMPLETE` means at least one returned root may be individually verified,
  but known unprocessed/unresolved domain or candidates prevent an exhaustive
  set claim.
- `NOT_ESTABLISHED` means the available capability cannot determine whether the
  set is exhaustive. It does not invalidate an individually established
  solution.
- tangency candidates that cannot be resolved yield `UNRESOLVED`, never empty;
  and
- work exhaustion records consumed work and cannot silently truncate a
  complete set.

Global intersection completeness and individual solution admissibility are
orthogonal. A finite current solution may be consumed as a dynamic point when
that solution is independently verified, semantically identified, locally
isolated under the current capability, revision-coherent and unambiguous under
the lifecycle/continuation contract, even if the parent result is `INCOMPLETE`
or `NOT_ESTABLISHED`. Such a point does not imply or advertise global
completeness of the parent query. Its rich-result dependency remains the source
of the parent identity, revisions, per-solution guarantee and completeness
provenance.

Residual satisfaction alone does not establish local isolation or durable
identity. The per-solution revision evidence therefore reports local isolation
separately from the numeric isolating interval. `ESTABLISHED` means that the
current finite semantic preimage is locally distinguishable sufficiently for
the claimed token/continuation status; `NOT_ESTABLISHED` keeps the point
consumer undefined even when the coordinate passes residual verification.

G8A characterized completeness independently for tangencies,
evaluator-only methods, unbounded domains, difficult multiple roots, and
unsupported/incomplete broad phase. Every strategy reports verified-root count,
completeness value, and the method/evidence that established or failed to
establish it. Any derived projection must preserve incomplete/not-established
set provenance rather than hide or strengthen it.

## 8. Tolerance and normalization policy

G8 uses the versioned policy `g8b-initial-normalized/v1`, derived from the
measured G8A candidate `g8a-measured-candidate/v1`. It must not reuse G6 domain
epsilon, the G6 validation envelope, G7 metric tolerances, render tolerances,
pixel tolerances, or `Kernel.MIN_PRECISION`. Every result-affecting quantity,
its units/normalization, provider/adapter applicability and version participate
in policy identity.

### 8.1 Target residual

Every target adapter supplies either:

1. a normalized geometric residual with a documented common meaning,
   preferably signed or unsigned model-coordinate distance; or
2. a target-family-specific typed residual and matching typed tolerance when a
   correct common distance residual is unavailable.

The residual evidence records raw value, normalization scale and provenance,
normalized value, quantity kind and units. Multiplying an authoritative
implicit equation by any nonzero scalar must not change root acceptance,
classification or completeness. A value from one residual quantity may never
be compared against a tolerance belonging to another.

For the minimum core, line/segment/ray use signed perpendicular distance to
the support line plus separate limited-object membership. A verified circle
uses a signed radial-distance-equivalent residual derived from its actual
`GeoConic` state. Undefined or degenerate targets produce typed non-success
rather than an algebraically convenient substitute.

Absolute and relative residual checks operate only on compatible normalized
quantities. Any characteristic geometric scale used by the relative check is
translation-invariant, documented by the adapter/query and independent of
viewport and coordinate-origin offset.

### 8.2 Semantic-parameter quantities

Root-isolation, semantic deduplication and continuation tolerances live in the
provider's semantic parameter space. They are not Euclidean distances. Their
meaning is bound to the provider/version and its declared parameter units or
normalization. A provider for which that meaning cannot be established is
unsupported under this policy rather than assigned a universal scalar.

Deduplication merges duplicate candidate evidence for one semantic preimage;
it never merges distinct preimages merely because coordinates are close.
Continuation tolerance and a bounded semantic-chart tube may support G8
continuation or R4 continuity diagnostics. They do not participate in the R4
current selector and cannot establish, change or transfer durable identity.
R4 token resolution requires one unique current semantic selector and exact
ledger validation of its persisted binding. Parameter equality across revisions
is never required for ordinary regular root motion.

For a complete ranked periodic group, the R4 topology certificate is adaptive
to its intrinsic phase configuration. Its bound comes from the prior/current
cyclic root gaps and disjoint isolating intervals, not from a fixed fraction of
the component domain or a solver work ceiling. In particular, `span / 256` and
`maximumIsolationSubdivisions` are not semantic transition evidence. Tube
intersection, an absent/nonunique same-rank mapping or otherwise insufficient
evidence quarantines the affected complete group durably. A later unique
offset-zero mapping releases it; a proved unique nonzero cyclic shift retires
it permanently. These outcomes are current topology-certificate results, not
changes to the durable selector.

For a repeated base selector, canonical semantic parameters and disjoint
isolating intervals may establish only the intrinsic oriented phase/rank
defined in §6.2. The rank and collision cardinality enter the complete selector;
the parameter and interval values themselves remain revision evidence. This
bounded use of semantic order does not authorize solver enumeration order or a
coordinate/proximity fallback.

### 8.3 Tangency quantity

The tangency threshold applies only to a documented normalized contact
indicator. For a regular source and a model-distance residual, the preferred
first-order indicator is the absolute derivative with respect to source arc
length, equivalently the target-normal/source-tangent directional factor. It
is invariant to ordinary monotone parameter scaling. Raw derivatives of
differently scaled equations or unnormalized semantic parameters are not
comparable. Singular sources or capabilities without the required normalized
indicator must use analytic/certified evidence or report contact/multiplicity
as not established.

The signed orientation used by the R4 germ is normalized separately from the
indicator magnitude: line/segment, central conic/parabola and regular
polynomial implicit adapters use the canonical representation rules in §6.2.
Multiplying one of those equivalent equations by a legitimate nonzero scalar
must preserve the selector. Ray direction remains intentional semantic input.

### 8.4 Initial versioned values

The author approves the measured values below as initial G8B defaults only
where the quantity has the normalized meaning characterized above:

| Quantity | Initial value | Meaning |
|---|---:|---|
| root parameter | `1e-12` | provider-declared semantic parameter units |
| absolute residual | `2e-12` | compatible normalized residual units |
| relative residual | `2e-12` | dimensionless multiplier of a documented geometric scale |
| tangency threshold | `1e-10` | compatible normalized contact-indicator units |
| semantic deduplication | `4e-12` | provider-declared semantic parameter units |
| semantic continuation | `1e-8` | revision-scoped prediction evidence in provider units |
| coordinate verification | `4e-12` | model-coordinate consistency only |

If an adapter/provider normalization changes the numerical interpretation,
G8B uses and validates the corresponding normalized equivalent rather than
copying the raw value. Coordinate verification is never identity evidence.

## 9. Deterministic work and state

The author provisionally approves these initial G8B deterministic ceilings,
whose provenance is the G8A evidence:

| Work dimension | Initial ceiling |
|---|---:|
| semantic evaluations | `32768` |
| semantic derivative evaluations | `16384` |
| target evaluations | `32768` |
| candidate intervals/boxes | `8192` |
| isolation subdivisions | `8192` |
| isolation depth | `40` |
| refinement iterations per candidate | `80` |
| residual verifications | `1024` |
| candidates | `512` |
| continuation comparisons | `4096` |
| published finite solutions | `256` |
| retained intersection-index entries | `0` |
| retained topology epochs | `2` |

Every query therefore has independent finite maxima for:

- semantic evaluations;
- derivative evaluations;
- candidate intervals/boxes;
- isolation subdivisions and depth;
- refinement iterations;
- residual evaluations;
- candidate/verified-solution count;
- continuation operations; and
- retained index entries/bytes when an index is enabled.

Exhausting one limit returns a typed result. It never silently truncates a
complete set. These are implementation-policy defaults, not universal
mathematical constants. Wall-clock time is diagnostic only unless a future
author-approved runner-specific policy says otherwise.

## 10. Dependency and lifecycle contract

- The intersection algorithm registers the locus and target as normal inputs.
- At recompute start, the rich output drops currentness of the previous payload
  before private work begins.
- Private builders publish one complete immutable success/failure payload
  atomically; exceptions publish no partial candidate/index state.
- Undefined inputs, topology revisions, policy changes, removal, undo/redo,
  copy, and assignment follow explicit tested semantics.
- No callback-only dependency, static/global cache, foreign Construction
  reference, or obsolete-revision payload is retained.
- G8B includes one internal derived point consumer selected by a semantic root
  token. It owns no solving or identity authority, follows normal DAG
  dependencies, becomes coherently undefined for absent, stale or ambiguous
  continuation, never retargets to another root, and may recover only when the
  same token is current again under the approved continuation contract.

**Post-R1 conformance clarification: equivalent update (2026-11-21).** Status:
implemented under the author instruction of 2026-11-21 (execution after revision
R1 of the locus-on-intersection diagnosis), which authorized repair B and this
narrow clarification. Its wording has not yet been reviewed by the author; it
adds no cache and approves nothing beyond that repair.

An update of a public intersection whose complete semantic inputs are those of
its own current payload is not a recompute: no resolution starts, the payload
keeps its currentness, and nothing is published. The complete inputs are the
durable identities of the source, the target, the pair and the result owner;
the semantic revision and definition of the source and its provider contract;
the exact state of the target and of every element it is computed from; the
target family; the authority policy of the document; the lineage, topology and
policy versions; and the complete state of the token ledger, persisted and
pending. Update counters and coordinates alone are never those inputs.

An update is equivalent only after one resolution under those same inputs has
reproduced the previous outcome and left the ledger unchanged, and only for a
current finite success in which every root has an established deterministic
selection. A failure, a work limit, a first publication, an ambiguous or
discontinuous identity and every ledger transition are resolved again. The
producer keeps only the payload it already publishes: this is not the shared
owner, index or result cache that §11 excludes, and §11 is unchanged. Publication
stays atomic, and a payload of an obsolete revision is still dropped at
recompute start.
- The solution-local admissibility predicate requires a successful current
  `FINITE` result, a unique matching token, supported target/evaluator
  authority, coherent source/revision/branch/component bindings, independent
  residual and target-membership verification, `ESTABLISHED` local isolation,
  an explicit semantic continuation key, and identity status
  `NEW_TOPOLOGICAL_SOLUTION`, `DETERMINISTIC_SELECTION_ESTABLISHED` or
  `CONTINUATION_ESTABLISHED`. Global completeness is not a veto. Unresolved
  candidates are component-scoped: the solution is blocked by unresolved
  evidence on its own resolved valid component, while evidence on another
  component remains global/work information and does not veto that
  independently established local root.
- Root existence, deterministic identity, local numerical/topological evidence,
  global completeness and policy eligibility are distinct result axes. An
  exact opaque token means exact semantic identity matching; it does not claim
  exact arithmetic or a certified numerical error bound. Current public
  materialization may therefore consume a `VERIFIED_UNCERTIFIED` /
  `ESTIMATED_ERROR` root when all existing local-isolation and identity
  requirements are satisfied.
- A repeated base selector may satisfy the identity requirement only through
  the complete ADR-0017 selector: component, germ, orientation, domain kind,
  verified collision cardinality and intrinsic phase/rank. Cardinality,
  topology, orientation or periodic-seam ambiguity invalidates rather than
  retargets ranked tokens.
- A materialized point claims its exact selector/token allocation. When that
  allocation is not current but has not crossed an intrinsically
  non-reactivatable barrier, the ledger may retain it as claimed dormant. The
  same `GeoPoint` is then undefined and may reactivate only when the same
  complete selector again resolves uniquely with current point admissibility.
  Reactivation does not create a new point, retarget the existing point or
  search by coordinate/order/proximity.
- Native `.cedg` lifecycle coverage for R4 reconstructs the same existing point
  through dormant `2 -> 4 -> 2` recurrence and reopen after reactivation. This
  is separate from the ledger-level periodic-quarantine round trip and does not
  itself claim a native `q`/`r` quarantine fixture.
- For a complete ranked periodic group, unavailable or nonunique cyclic evidence
  retains the complete prior selector/token group as non-current periodic
  quarantine. Quarantine survives ledger recompute, canonical export/import and
  exact-provenance copy while a materialized claim needs it. A later unique cyclic offset zero releases and
  may reactivate the same point; a proved unique nonzero offset permanently
  retires the old group; absent/nonunique evidence remains quarantined. Copy
  preserves quarantine but cannot certify its release, and releasing the final
  claim prunes the retained group.
- Absence, non-current evidence, unsupported or unverified candidates,
  residual/membership rejection, overlap-kind results, ambiguous or
  discontinuous identity, computation failure and work-limit failure make the
  selected point undefined. The consumer never searches coordinates or
  retargets by result order.
- `Intersect(L,T)` continues to create only the rich result. R4 performs no
  automatic point creation. Future G9U1 marker, create-one/create-all and
  opted-in auto-materialization workflows may consume only current admissible
  tokens and remain frontend transactions; dormant tokens and later recompute
  never trigger point creation.
- The incremental current selector map and existing-point reactivation require
  `O(R log R + P)` additional work for `R` current roots and `P` materialized
  token bindings, with no extra global solve per child and no movement-history
  replay. Existing whole-transition diagnostics may remain `O(R^2)` in the
  worst case; they remain non-authoritative.

## 11. Cache/index contract

The author-approved starting point is query-local isolation state plus the
existing bounded semantic evaluation session. No G7 metric cache is reused.

G8B has no shared intersection owner or index. Any later proposal requires new
measured evidence and separate architectural approval, and must:

- be scoped to one active source locus and Construction;
- key state by source/target identities and revisions, branch/component,
  adapter/capability/algorithm versions, full tolerance policy, topology epoch,
  and work budget;
- retain only immutable isolation/bounds state, never query results, point
  outputs, or root identity history;
- bound entries and deterministic eviction;
- invalidate obsolete source/target revisions before reuse;
- release state when the final consumer or source is removed; and
- produce the same full rich result with cache/index disabled.

Root continuation history is separately bounded by the current output/root
capacity and topology epoch. It is not an unbounded cache.

## 12. Compatibility boundary

The following bullets record the original G8 compatibility boundary. Later
author-approved G9U0 product exposure and the bounded G9U0-R4 token-ledger
refinement supersede only the explicitly named public/persistence portions;
the mathematical and Classic-compatibility boundaries remain unchanged:

- legacy `GeoLocus` and Classic intersections are unchanged;
- `GeoLocusV2` remains experimental/internal and disabled by default;
- no existing `.ggb` is migrated or changes meaning;
- no public command, dispatcher route, `Path`, or point-on-locus API is added;
- G8 itself added no XML, `GeoFactory`, serialization, or migration; G9U0-R4
  changes only the public token-ledger attribute to canonical format v4,
  imports canonical v3 and compatible v1/v2 states under the strict rules in
  §6.2, and leaves the external token envelope unchanged, without a new
  archive/geometric-object format or `GeoFactory` path;
- no 3D/G9, G5 export, Python DSL, or frontend behavior is added; and
- G8 internal result support does not imply public incidence support for every
  GeoGebra curve.

## 13. Author-approved G8B conformance profile

The [G8A report](../../../docs/validation/g8a_locus_v2_intersection_characterization_report.md)
and [traceability matrix](../../../docs/validation/g8a_locus_v2_intersection_traceability_matrix.md)
provide the measured evidence incorporated by the author into this contract:

- minimum family: line, segment, ray and circle;
- full conics, functions, implicit curves and locus–locus deferred;
- analytic/certified capabilities first; evaluator-only and broad-phase methods
  may find candidates but cannot claim completeness without separate coverage
  proof;
- query-local state, zero retained intersection-index entries, and no G7 metric
  state;
- durable identity fields separated from revision-scoped parameter, interval,
  component, residual and certificate evidence;
- no universal merge/split descendant inheritance; and
- a rich Geo as authority plus the required internal token-selected derived
  point consumer.

The G8A measured tolerance source is `g8a-measured-candidate/v1`; the approved
implementation policy is `g8b-initial-normalized/v1` with the normalization
contract in Section 8:

```text
root parameter = 1e-12
absolute normalized residual = 2e-12
relative normalized residual = 2e-12
tangency threshold = 1e-10
semantic deduplication = 4e-12
semantic continuation = 1e-8
coordinate verification = 4e-12
```

Initial deterministic ceilings are 32768 semantic evaluations, 16384
semantic derivative evaluations, 32768 target evaluations, 8192 candidate
intervals, 8192 subdivisions, depth 40, 80 refinement iterations per
candidate, 1024 residual verifications, 512 candidates, 4096 continuation
comparisons, 256 published finite solutions, zero retained intersection-index
entries and two retained topology epochs. They are provisional versioned G8B
implementation defaults, not mathematical constants.

## 14. Author-approved phase disposition

The author accepts the rich-result/rich-Geo authority, required internal
token-selected point consumer, independent completeness axis, typed overlap,
capability hierarchy, normalized tolerance policy, provisional deterministic
budgets, narrow semantic continuation contract, rejection of universal
merge/split genealogy, query-local state and the line/segment/ray/circle
minimum. Those extended families remain outside G8B. G8C1 author-approves
nondegenerate ellipse/parabola/hyperbola, explicitly bounded real functions and
regular finite-coefficient polynomial implicit targets. G8C2 author-approves
Locus V2 × Locus V2 over finite components and approved periodic fundamental
domains. Public command, generic `Path`, XML/persistence, legacy/Classic, 3D,
G9 implementation and Python boundaries remain closed.

The canonical G8B prompt has been executed and the focused author-directed R1
refinement has been applied. Its internal implementation and evidence package
are `PASS — AUTHOR APPROVED`. The implementation conforms by
keeping evaluator-only discovery at `NOT_ESTABLISHED`; complete finite/empty
claims require an authoritative analytic/certified capability
whose declared component coverage and candidates are independently verified.
Individually verified roots additionally require established local isolation
and unambiguous semantic identity before point consumption. G8C design is
`PASS — AUTHOR APPROVED`. The extension specification makes both the G8C1
one-parameter subset and the G8C2 Locus V2 × Locus V2 contract normative. G8C1
records an author-approved internal kernel. The G8C2 execution under Accepted
ADR 0009 is also `PASS — AUTHOR APPROVED`; together the approved subphases close
G8 globally. No public or other deferred boundary is opened by this closeout.

```text
G8 SPEC = NORMATIVE / AUTHOR-APPROVED R1 REFINEMENT APPLIED
G8A = PASS — AUTHOR APPROVED
ADR 0008 = ACCEPTED — R1 CLARIFICATION APPLIED
G8B-R1 = PASS — AUTHOR APPROVED
G8B = PASS — AUTHOR APPROVED
G8 PRODUCTIVE IMPLEMENTATION = INTERNAL MINIMUM KERNEL — AUTHOR APPROVED
G8C DESIGN = PASS — AUTHOR APPROVED
G8C1 = PASS — AUTHOR APPROVED
G8C2 CONTRACT = NORMATIVE — AUTHOR APPROVED
ADR 0009 = ACCEPTED
G8C2 = PASS — AUTHOR APPROVED
G8 = PASS — AUTHOR APPROVED
G9 DESIGN = AUTHORIZED — NOT STARTED
G9 IMPLEMENTATION = NOT AUTHORIZED — NOT STARTED
```

## PRE-G9B-CU2 scope note (A2.5): certified topology of the source

Scope note of amendment A2.5 of the
[`CU2` normative proposal](../../../docs/architecture/pre_g9b_cu2_normative_proposal.md),
approved as architecture by the author on 2026-10-21 with ADR 0038
([approval record](../../../docs/validation/pre_g9b_cu2_author_architecture_approval_record.md));
it was approved with `PRE-G9B-CU2` (`PASS — AUTHOR APPROVED`, 2026-10-24; [closeout record](../../../docs/validation/pre_g9b_cu2_closeout_record.md)). Solvers,
residual tolerances and the intersection engine are unchanged (they belong to `CU3`).

- A Locus V2 source is read through its existence structure
  (`locus-v2-existence-components.md` §15). Locally verified roots require a certified
  component, even a local one, that contains their parameters; `EMPTY` and any claim of a
  complete solution set require `COMPLETE` (§7.3 unchanged).
- The phase frame of a source component is the arc coordinate of that component. The periodic
  seam quarantine of §6.2 and §6.3 applies only to a certified closed periodic component; the
  ends of an open arc are addressed through their one-sided limits.
- A point component of a source is never treated as an arc. An intersection never reports
  `EMPTY` or a complete set while it has not excluded a point component of its source
  rigorously; otherwise its result is incomplete with a typed cause.
- Tokens and selectors use the structural lineage of components
  (`locus-v2-existence-components.md` §15.6), never boundary bits or list order.

## PRE-G9B-CU3 amendment (version 1.3): evidence, contacts, admissibility and axes

Normative text of amendments A3.0, A3.1-R, A3.2-R and A3.4-R of the
[`CU3` normative proposal](../../../docs/architecture/pre_g9b_cu3_normative_proposal.md),
approved by the author on 2026-10-24 together with
[ADR 0039](../../../docs/adr/0039-locus-v2-structural-points-and-certified-contact-evidence.md)
and decisions D-CU3-1 to D-CU3-19, with the precisions of that decision
([approval record](../../../docs/validation/pre_g9b_cu3_author_design_approval_record.md)). The
implementation is authorized in two increments with blocking gates; its status is recorded only in
the `CU3` records. Sections 1 to 14 and the `CU2` scope note are unchanged; the subsections below
extend the sections they name.

### CU3.1 Kinds of evidence (extends §5)

Three kinds of claim are distinguished.

(a) *Existence of some root in an interval.* If the source program is certified valid on a
bracket, so that the residual is continuous there, and outward-rounded enclosures of the residual
at the bracket ends exclude zero with opposite signs, then a root exists in the bracket. Interval
Newton, Krawczyk and Miranda tests give the same kind of certificate. A derivative enclosure that
excludes zero on the bracket adds uniqueness and simplicity. This is rigorous interval evidence
for a transverse root, and for the critical point of a residual as a root of its derivative.

(b) *Equality at a prescribed parameter or point.* `h(t₀) = 0` at a given `t₀`, the incidence
`P ∈ r` of a given point, the equality of two given points, and the vanishing of a derivative at a
given parameter are closed conditions. An enclosure that contains zero is compatible with the
equality and with its negation, so interval or floating-point evaluation never decides them. The
existence of a root of even multiplicity has no sign change and requires such an equality at the
critical point.

(c) *Structural and exact equality.* An equality of kind (b) is established either structurally
(construction provenance, term identity under driver substitution, a certified exact symmetry) or
by exact arithmetic in a declared configuration with a declared capture boundary. Both are
rigorous and are recorded as distinct evidence. A residual below a tolerance, a certified critical
point with a small residual, a finite-difference contact indicator, or a higher-precision floating
evaluation is numerical evidence of kind (b), never its proof.

An exact decision of an incidence is made against the authoritative target of §2.1, never against
a reconstruction of it (`locus-v2-certified-construction-model.md` §11.3).

### CU3.2 Contact evidence and contact order (extends §5.1)

A contact candidate without a local sign change has exactly one class:

1. `CONTACT_STRUCTURAL` (CU3.1 (c), structural);
2. `CONTACT_EXISTENCE_EXACT` (CU3.1 (c), exact arithmetic at an exact driver point, with its
   configuration and capture boundary);
3. `CONTACT_NUMERICALLY_COMPATIBLE` (a certified critical point whose residual enclosure contains
   zero);
4. `CRITICAL_POINT_CERTIFIED_WITHOUT_INTERSECTION` or `CRITICAL_POINT_CERTIFIED_TWO_ROOTS` (the
   residual enclosure at the certified critical point excludes zero);
5. `CONTACT_NOT_ESTABLISHED`.

For a root of even multiplicity, "established" in the G8B-R1 admissibility predicate means
class 1 or 2. Only classes 1 and 2 are materialized as intersections. Classes 3 to 5 remain in the
rich result with their evidence and as diagnostics. An equality that is not structural is
established exactly when it holds exactly in the declared configuration.

Contact order is a geometric attribute of a regular source parameter:

- one, when existence is proved and the residual-derivative enclosure excludes zero;
- two, when existence is of class 1 or 2, the source-derivative enclosure excludes the zero
  vector, the residual derivative vanishes by structure, exact symmetry or exact arithmetic, and
  the second-derivative enclosure excludes zero;
- `FOLD_CONTACT`, at a certified fold of the source (exact symmetry `F(t₀ + s) = F(t₀ − s)`),
  where the point set of the source ends at the contact and the two parameter roots of a perturbed
  target are two preimages of one geometric point, carried as one identity;
- not established otherwise.

The finite-difference indicator of §8.3 is diagnostic.

### CU3.3 Tangent-contact germ and lifecycle (extends §6.2 and §6.3)

These rules apply to the driverless materialization of increment `CU3-B` only.

The selector of a materialized contact is the stable component lineage plus a typed
tangent-contact germ `…/tangent-contact-germ/v1`, made of the target family and canonical
orientation, the side of contact, the established order and the evidence class. It contains no
coordinate, parameter, index or configuration. Transverse germs are unchanged.

The critical point is continued as a simple root of the residual derivative, as revision evidence
only. The transitions are:

- classes 1 and 2 from the same germ keep the token (`CURRENT`);
- class 4 without intersection gives `CONTACT_LOST`;
- class 4 with two roots at a regular source gives `CONTACT_SPLIT`, with new identities;
- class 3 gives `CONTACT_NOT_CERTIFIED`;
- a lost second-derivative certificate or isolation gives `IDENTITY_DISCONTINUITY`.

A tangent token is never transferred.

### CU3.4 Evidence grades, admissibility and the conflict rule (extends §8.1 and §8.4)

**Grades (policy `cu3-certified-admission/v1`).** Every finite solution carries an existence
grade, orthogonal to its contact class and to global completeness:

- `LOCALLY_VERIFIED`: the G8B-R1 predicate, with residual and isolation evidence evaluated in
  binary64;
- `EXISTENCE_CERTIFIED`: CU3.1 (a);
- `EXISTENCE_STRUCTURAL` and `EXISTENCE_EXACT`: CU3.1 (c).

`LOCALLY_VERIFIED` is numerical verification under hypotheses, not a certificate of existence.

**Admissibility.** The G8B-R1 point-admissibility predicate and its versioned thresholds are
unchanged. In addition, a transverse root graded `EXISTENCE_CERTIFIED` satisfies the residual
condition of that predicate when its normalized residual is within `τ_rel · L`. `L` is the larger
of the extent of the image of the source component and the extent of a bounded target, or the
source extent for an unbounded target, with an absolute floor only for a degenerate extent. This
scale never decides existence. Refinement on this path stops on the residual criterion or on a
bracket of a few `ulp` of the semantic parameter.

**Conflict rule.** For one-parameter targets and sources with residual enclosures, a locally
verified solution is withdrawn or reclassified only when a root-count certificate, computed in the
same revision and in the decision configuration `Σ_L⁺` of §11.2 of the certified construction
model, which contains the captured configuration of `L` unchanged, really contradicts its
existence, its multiplicity or its classification. The identity and the geometric configuration
of the certificate are the solution's own: the same source component, the same revision and the
authoritative target of §2.1.

A root-count certificate on a parameter box `T` requires continuity: `T` lies in one certified
continuous component and the class-v3 box evaluation is valid on `T`. A component end, a seam that
ends a component, a transition, an unresolved band, an invalid gap or a point component inside `T`
voids it, except an included domain end whose value is decided exactly. The certificate
establishes the exact number of roots in `T`, with multiplicity, and their location, in one of four
forms:

- none (the residual has a certified fixed sign on `T`);
- one simple root (derivative enclosure without zero and opposite certified end signs);
- two simple roots located on either side of a certified critical point (fixed second-derivative
  sign, residual at the critical point and at both ends of certified signs);
- one double root at an exact point (class 1 or 2, vanishing derivative by structure, exact
  symmetry or exact arithmetic, fixed second-derivative sign).

A solution is contradicted when:

- the certificate gives no root, or the solution's isolating interval is disjoint from every root
  it locates (withdrawn);
- more solutions lie in one located sub-bracket than the certificate allows (merged into one
  preimage, keeping an established identity if exactly one had it);
- a simple or transverse solution lies where the certificate gives a double root (reclassified);
- a tangent or undetermined solution lies where the certificate gives a simple root (reclassified
  as transverse with certified existence).

An isolated certified critical point, a class-3 candidate, a certificate that fails these
conditions, or a contradiction of set completeness alone is never a contradiction of a solution:
the last one lowers the result's completeness. Global completeness stays independent of local
admissibility, and the approved G8B-R1 capabilities are preserved outside rigorously established
contradictions. The analysis is triggered deterministically and independently of scale, only for
candidates that the solver marks as non-transverse, as local minima, or as closer than their own
bracket width. Without contradiction, admissibility is unchanged.

**Diagnostics and consumption.** Rejections emit their declared diagnostics (`RESIDUAL_REJECTED`,
`PAIR_RESIDUAL_REJECTED`, `MEMBERSHIP_REJECTED`, `NONFINITE_EVALUATION`). A grade never rises
through a tolerance, a coordinate coincidence, a label, persistence or another revision. A
consumer that requires a minimum grade fails explicitly when it is not met. The grade is revision
evidence and is not part of a root token. The residual-adapter contract text inside tokens is
unchanged. A solution that a certificate contradicts loses its admissibility with a typed cause and
is never reassociated with another solution.

The pair normalization by the distance to the origin is unchanged in `CU3`; it is a recorded
nonconformity with §8.1.

### CU3.5 Axes as reserved line targets (extends §2.1)

`xAxis` and `yAxis` are reserved kernel references with stable symbolic identities. They may
participate in a durable construction relation as non-ordinary participants whose identity is the
reserved reference, not a label (`g9-spatial-projection-semantics.md` §8.3). A Locus V2
intersection admits them as unbounded line targets. A target that remains unsupported is rejected
with a typed message, never with a generic computer-algebra error.

## Constructive authority amendment (version 1.4)

Normative text AUT-7 of the
[constructive authority normative proposal](../../../docs/architecture/pre_g9b_cu3_constructive_authority_normative_proposal.md),
approved by the author on 2026-10-25 together with
[ADR 0040](../../../docs/adr/0040-constructive-geometric-authority-and-relation-integrity.md) and
decision D-AUT-11, with the revisions of the `CU3` amendment that the contract table of that
proposal (§7) assigns to the constructive policy
([approval record](../../../docs/validation/pre_g9b_cu3_constructive_authority_approval_record.md)).
It applies only to documents governed by `constructive-authority/v1`
([`locus-v2-constructive-authority.md`](locus-v2-constructive-authority.md) §4). Sections 1 to 14,
the `CU2` scope note and the `PRE-G9B-CU3` amendment (version 1.3) are unchanged and keep governing
every other document.

**Target and decision configuration.** In a document governed by `constructive-authority/v1`, the
authoritative target of an intersection is the constructive object of
`locus-v2-constructive-authority.md` §1: a line, segment, ray or circle as its construction defines
it, with the limited part of a segment or ray as its construction defines it. The approved target
adapters of §2.1, including `g8b-circle-radial-distance-adapter/v1`, remain the representations
used by the numerical root search and by G8B-R1; their contract text inside tokens is unchanged.
The decision configuration of a structural point is the constructive configuration `Σ_C` of the
locus and of the target, with the declared boundary substitutes; the captured configuration `Σ_L`
of CU2 is a certified representation whose certificates enter by `cu2-certificate-transfer/v1`. The
conflict rule of CU3.4 decides in `Σ_C`, against the constructive target, and also admits a parity
certificate by exact symmetry. An incidence is never decided against a reconstruction chosen for
that incidence. In a document governed by `legacy-representation-authority/v1`, §2.1 and
§11.2–§11.3 of the certified construction model apply unchanged.

**Contact evidence (CU3.1 (c) and CU3.2 under the constructive policy).** Class 2, exact
arithmetic, needs a constructible premise. With non-constructible substitutes the evidence is
`SUBSTITUTE_GENERIC` and the integrity is `RELAXED` (`locus-v2-constructive-authority.md` §7.1).
Classes 1 and 2 decided against the constructive target are `STRICT`.

**Admissibility (CU3.4 under the constructive policy).** The rule "Without contradiction,
admissibility is unchanged" keeps governing documents under the legacy policy. Under the
constructive policy, admissibility changes without a contradiction only in the explicit adoption
event, by the re-qualification of G8B-R1 (`locus-v2-constructive-authority.md` §7.4); afterwards it
changes only by a rigorous contradiction or by new evidence of the revision. A solution that the
re-qualification or a later certificate contradicts loses its admissibility with a typed cause and
is never reassociated.

## Constructive admission policy v2 amendment (version 1.5)

Normative decisions approved by the author on 2026-10-26 ("PRE-G9B-CU3 — Decisión autoral sobre
T7-a"), with the validity gate recorded in the
[T7-a Gate N record](../../../docs/validation/pre_g9b_cu3_t7a_gate_n_record.md). It applies only to
documents governed by `constructive-authority/v1`. Their policy of grades, admission and conflict
is `cu3-certified-admission/v2`. Documents governed by `legacy-representation-authority/v1` keep
`cu3-certified-admission/v1` unchanged, with the same decisions, the same work and the same
diagnostics. Version 2 is version 1 with the single rule below.

**Early exact decision in the root-count certificate.** Let `T` be the box of a root-count
certificate in the constructive configuration `Σ_C`. Assume the certificate has established, as
version 1 does:

1. an enclosure of the residual jet on the whole of `T`, which certifies that the source is
   defined on `T` and is one `C²` function there;
2. a certified fixed sign `s` of `h''` on `T`;
3. certified opposite signs of `h'` at the ends of `T`;
4. a bracket `[l, u]` of the unique zero of `h'`, located by certified signs of `h'`.

The certificate then encloses `h` once on `[l, u]`:

- If that enclosure is not obtained, version 1 applies: the source is not certified valid.
- If it excludes zero, version 1 continues.
- If it contains zero, the exact decision of the configuration is consulted before any
  subdivision of `[l, u]`.

An exact contact at an exact parameter `t0` establishes the form "one double root at an exact
point" without further subdivision when all of the following hold:

- the outward enclosure of `t0` lies in `[l, u]`;
- `h(t0) = 0` and `h'(t0) = 0` are established exactly;
- the exact sign of `h''(t0)` is `s` or is not decided.

Any other outcome continues version 1 from the same enclosure, with the same limits. That covers
an absent, insufficient or contradictory exact decision, a contact outside the bracket, an exact
sign of `h''` opposite to `s`, and a higher-order contact.

**Justification.** By items 2 and 3, `h'` is strictly monotone on `T` and has exactly one zero
there, so `t0` is that zero. By Taylor's theorem, `h` has the sign `s` on the rest of `T`, so `t0`
is its only root in `T`, isolated and of multiplicity two. The subdivision of the critical value
proves none of this. A rigorous enclosure never certifies a sign of `h` on an interval that
contains a zero of `h`.

Validity rests on the enclosures of `T` and `[l, u]` themselves, by containment. It never rests on
monotonicity with respect to inclusion. A failed enclosure of a sub-box of `[l, u]`, after the
enclosure of `[l, u]` was obtained, is a numerical failure and not a lack of validity.

**Accepted differences from version 1.**

- A certificate that version 1 leaves `NOT_CERTIFIED` may be `ONE_DOUBLE` under version 2, when
  the exact decision establishes it. This covers two cases:
  - version 1 reached its work limit;
  - an enclosure of a sub-box of `[l, u]` failed numerically.
- The number of evaluations of a certificate is telemetry. It may differ from version 1 and stays
  recorded.
- The exact decision may be consulted in a certificate where version 1 consults none. Its budgets
  are unchanged.

The following are unchanged:

- the limits of a certificate (`MAXIMUM_EVALUATIONS = 4096`, depth, bisections, bracket width);
- the fail-closed rules and the grades;
- the conflict rule and the admissibility rules of CU3.4 and of the constructive authority
  amendment;
- the independence of local admissibility from global completeness.

No threshold, tolerance or approximation is added.

**Transition and identity.**

- The policy follows the authority of the document. It changes only through the explicit adoption
  event, Undo or a reload.
- The evidence it produces, including its version, is revision evidence. It is never persisted
  and never enters a root token, a selector or the graph.
- An adopted document is decided under version 2 at its next computation. A strengthened
  certificate acts through the conflict rule with its typed diagnostics.
- Admissibility changes only by a rigorous contradiction.
- Identities are never reassociated, and tangent tokens are never transferred.
- No durable format changes.

## CU3-B2 regular tangent contact amendment (version 1.6)

Approved as contract by the author decisions of 2026-10-28 (G-B2-0 with precisions P1 and P2;
G-B2-1 accepted; [CU3-B2 design](../../../docs/architecture/pre_g9b_cu3_b2_regular_tangent_design.md)
section 12; [candidate amendments](../../../docs/architecture/pre_g9b_cu3_b2_normative_proposal.md)
A-B2-1 to A-B2-7). It applies only under `constructive-authority/v1` and replaces, for regular
tangent contacts, the retired germ of CU3.3. Fold contacts of `CU3-B1` and transverse roots are
unchanged.

**Regular tangent contact.** An isolated root `t₀` of the canonically oriented indicator
`h = F_r ∘ L` with `h(t₀) = h'(t₀) = 0` decided by structural (class 1) or exact (class 2)
evidence, `sign h''(t₀)` certified away from zero, a count certificate `ONE_DOUBLE` in its box and
no certified fold at `t₀`. The source is valid on the box, `t₀` is interior to its component and the
enclosure of `L'` excludes the zero vector; the target is regular at the contact (`∇F_r ≠ 0`) and,
when bounded, the contact belongs to its bounded part, decided without tolerances (a bounded target
anchors nothing until that decision exists); `L` and `F_r` are `C²` on the box. A double root of
the residual at a singular source is never a regular tangent contact. No class of exact decisions
is added by this amendment: contacts of class 3 to 5 are never materialized.

**Side.** `σ = sign h''(t₀)` with the canonical target orientation of §6.2: the sign of the relative
curvature `κ_L − κ_r` along the canonical normal. It is invariant under regular reparameterization
of `L` (including orientation reversal), under legitimate nonzero scalar changes of the target
equation, under equivalent indicators and under any view state.

**Selector.** The stable component lineage plus the germ `pre-g9b-cu3/regular-tangent-germ/v1`
(component lineage, target family with its canonical orientation, `σ`). It contains no coordinate,
parameter, index, contact order or evidence class. A repeated base selector is enriched by the phase
and rank of ADR 0017.

**Transitions.** The same selector under the preconditions is `CURRENT`; a certified `NONE` in the
box is `CONTACT_LOST`; two certified transverse roots in the box is `CONTACT_SPLIT`; any other
absence or undecided state, including an unresolved constructive configuration, is
`CONTACT_NOT_CERTIFIED`; loss of the certified sign of `h''`, a change of canonical target
orientation or a lineage change is `IDENTITY_DISCONTINUITY`. In every non-current state the contact
token is retained only when claimed and is never transferred. At `CONTACT_SPLIT` each transverse
root keeps or acquires its own identity under the transverse germ and ADR 0017 only; merge and split
are identity barriers.

**Persistence.** Ledger state version 6 is written when the current or copy-source snapshot contains
at least one contact entry (`F` fold contact or `T` regular tangent contact); every v6 entry carries
its kind discriminator (`P`, `S`, `F` or `T`); a reader rejects an unknown kind closed and older
readers reject version 6 closed. A `T` entry stores the germ and the persisted lineage, never
revision evidence. Evaluations performed while a document is being loaded never run under a policy
other than the persisted document authority, and reopening and saving an unedited document leaves
the ledger state unchanged.

## Conditioned use amendment (version 1.7, ADR 0042)

Amendment approved by the author on 2026-11-22 with
[ADR 0042](../../../docs/adr/0042-locus-v2-conditioned-use-under-declared-hypotheses.md)
and the [conditioned-use contract](candidates/post-r1-conditioned-use.md), §6.5, §6.6, §8.5
and §12. Increment I4. Every earlier section is unchanged: a root on a certified component
keeps its selector, its phase and rank rules, its token and the text of its ledger entry,
and a source that publishes no conditioned region is searched exactly as before.

**Search.** The roots of `Intersect(L, target)` are sought on the certified components of
the source and on the conditioned regions that its producer publishes
([existence components](locus-v2-existence-components.md) §19). A region is a place to
search and nothing else: it is no component of the existence structure, it has no lineage,
and its revision-local key enters no identity. The search runs on the semantic evaluator
of the source, never on drawing data. The content identity of the evidence that a search
read is an input of the resolution: an update with the same inputs and the same content is
not resolved again, and another content always is.

**Evidence of a root.** A root on a region needs its isolating interval inside that region,
a residual within tolerance, local isolation and, for a transverse root, its sign-change
bracket, as §6 already requires on a component. A candidate whose isolating interval
leaves its region is unresolved and is not published. On a periodic domain the excluded
end is the parameter of the included end: it is searched once, at the included end. Each
published root carries `CONDITIONED_REGION_ROOT` with the class of its span and the
revision and content identity of the evidence. The support level is at most
`VERIFIED_UNCERTIFIED`; completeness is `NOT_ESTABLISHED` whenever a region was searched,
and the result is never `EMPTY`.

**Admission.** Under `constructive-authority/v1` the admission of a root on a region is the
unchanged re-qualification of [`locus-v2-constructive-authority.md`](locus-v2-constructive-authority.md)
§7.4. Conditioned evidence is no enclosure and never grants `RELAXED`: without evidence of
its own the root is published with admission `NOT_ESTABLISHED` and is not point-admissible.

**Selector.** A root on a region takes a selector of its own kind:

```text
conditioned-use/branch-frame-root/v1/<frame><germ>
frame = conditioned-use/branch-frame/v1/<branch key>
germ  = the typed transverse current-root germ of §6.2, framed with that frame
```

It contains no component lineage and nothing of a region, cell, node, parameter,
coordinate, index, order or generation. It has no rank: two or more current roots that
share it are ambiguous and keep revision-local handles. A published root on a region
without an established germ has no selector, and it leaves every branch-frame selector of
its branch not known to be unique: none of them resolves a token in that result.

**Binding, origin and reuse guard.** A result has at most one binding per branch-frame
selector. The allocating publication records, with the selector and the token, the
**origin** of the binding: the parameter address of the root at that publication. The
origin is never updated and can only withhold. A current root resolves the token of its
selector only when the selector is unique among the current published roots and, in the
published content that the search read, the origin and the isolating interval of the root
lie in one conditioned region. The resolution then reports
`DETERMINISTIC_SELECTION_ESTABLISHED` and records, with `CONDITIONED_EVIDENCE_USED`, the
range of spans between the origin and the root and the content identity. Parameters are
compared in canonical order: a region is not continued across the seam of a periodic
domain, which is the withholding side.

**Withholding.** When the guard fails the token is not current. It is not given to the
root, transferred, replaced or retired, and no other token is allocated for the selector
while the binding exists: the root is published with a revision-local handle, identity
`NOT_ESTABLISHED` and `BRANCH_FRAME_TOKEN_WITHHELD`, and is not point-admissible. An object
that depends on the token is undefined with its existing cause and is defined again when a
later state satisfies the guard. A binding without a claim is kept while a current root has
its selector; when no root has it, the existing retention rule of §6.2 applies.

**Change of frame.** A root that passes between a certified component and the uncertified
part of its branch has another selector. The earlier token is not transferred; it is
current again when the state returns, and a branch-frame binding keeps its origin through
the passage.

**Persistence.** A branch-frame binding is an entry of kind `B` of ledger version 7
([public surface](locus-v2-public-surface.md), conditioned use amendment). Evidence is
never stored.

## GeoCeDG 1.2.2: frame of the roots on a declared piece

Final corrective intervention of GeoCeDG 1.2.2, step C2 (author authorization of
2026-11-22, alternative α). Its author-approval status is recorded only in the
author-decision record of the intervention, never here.

The frame under which the public roots of `Intersect(L, target)` are identified on a
certified component is the identity key of the component, as before, except on a component
of a declared piece of the driver domain that has a declarative identity and is one of
several pieces: there the frame is the declarative frame of
[`locus-v2-existence-components.md`](locus-v2-existence-components.md) §20.3, or the frame
that the result keeps for that piece (§20.5). The selector, its germ, the phase extension,
the contact anchors and every rule of section 6 are unchanged and read that frame. The
frame of a conditioned region stays the branch frame.

**Persistence.** The frames that a result keeps for declared pieces are written after the
four fields of the ledger state as a fifth field,
`declared-frames/v1~<count>~<key>=<frame>…`, with hexadecimal key and frame, in the order of
the keys, and are read strictly: an unknown mark, a wrong count, a repeated key or a frame
kept for two pieces of one source is a malformed state. A state that keeps no frame is
written with its four fields in every ledger version, so that no document without a kept
frame changes its text. The token of a ledger entry is a function of the material, the
lineage texts and the incarnation of the entry; the ledger computes it once per entry and
its copies, which changes no token.

## GeoCeDG 1.2.4: computational sample failures inside a certified component

Correction B-1 of decision D-CU2 (author resolution of 2026-12-02,
`docs/validation/geocedg_1_2_4_author_resolution_record.md`). Its author-approval
status is recorded only in the 1.2.4 records, never here. It changes how
`Intersect(L, target)` samples a certified component; it changes no tolerance,
model, oracle, certificate or closure rule.

**Recoverable failure.** A sample is recoverable only when the locus evaluation
returns `EVALUATION_FAILED` at a lifted parameter of a search component whose
existence is certified: the locus exists and is continuous there although the
evaluator could not compute the point. A parameter outside the existence domain,
a point component, an unsupported nondeterminism, an uncertified component or an
undefined target is not recoverable and stays a barrier, as before.

**Deterministic, bounded probes.** A recoverable interior grid sample, or the
midpoint of a sign-change refinement, is replaced by the first valid probe of the
sequence `p + d, p - d, p + 2d, p - 2d, ...`, with `p` the failed parameter and
`d` the ulp of `p` doubled at each step. A probe is kept only inside the open
interval between the neighbouring samples and on the component's own side (the
arc coordinate of its canonical form is the coordinate of its lifted position, so
no probe reads the excluded end as the included one), and at most 128 probes are
tried. The end samples of a component are never moved. Each probe is charged to
the existing work budget as one isolation subdivision and one semantic
evaluation. A probe that fails for any other reason than a computational failure
ends the search and the sample stays failed. The order fixes which probe is tried
first; it is not a claim that the first valid probe is the nearest valid
parameter.

**What it does not establish.** A replacement is a sampling choice inside one
valid component: it never crosses a discontinuity, an inexistence zone, a
singularity or a component boundary, and a sign change is still not a
certification. Roots keep their identity by branch, component and parameter,
without coordinate deduplication; one candidate per interval is not a uniqueness
statement. When the probes are exhausted the earlier diagnostics and
incompleteness states are kept. A result that used a replacement states it with
the typed diagnostic `INVALID_SAMPLE_RECOVERED` and its count; the diagnostic is
presentation only and is never persisted. Completeness never becomes `EMPTY` by
this correction.
