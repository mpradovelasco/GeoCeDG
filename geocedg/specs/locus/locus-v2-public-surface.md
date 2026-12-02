# Public Locus V2 command, tool and persistence surface

- Status: **NORMATIVE / AUTHOR APPROVED; POST-G9U1-A2 AMENDMENT — PASS — AUTHOR APPROVED; POST-G9U1-A3 AMENDMENT CANDIDATE — PENDING AUTHOR REVIEW; PRE-G9B-CU3 AMENDMENT (§21) — DESIGN AUTHOR APPROVED (2026-10-24), IMPLEMENTATION AUTHORIZED, NOT YET APPROVED AS PRODUCT**; **CONDITIONED USE AMENDMENT (ADR 0042) — AUTHOR APPROVED AS CONTRACT (2026-11-22), IMPLEMENTATION AUTHORIZED IN INCREMENTS, NOT YET APPROVED AS PRODUCT**
- Phase: G9P design approved; productive G9U0 implementation is not authorized
- Internal prerequisites: G6, G7 and G8 are author-approved
- Related Accepted ADR: `docs/adr/0013-public-locus-v2-surface-and-token-selection.md`
- Existing normative semantics remain in `locus-v2-semantics.md`,
  `locus-v2-metrics.md`, `locus-v2-intersections.md`, and
  `locus-v2-extended-intersections.md`

## 1. Purpose and non-goals

G6-G8 provide an internal semantic locus, rich metric results, rich
intersections, and exact-token point consumption. They deliberately provide no
public command, public tool, generic `Path`, or persistence contract. This
contract defines the smallest coherent path to an experimental public surface
without changing legacy `Locus` behavior.

This contract does not:

- authorize implementation;
- make Locus V2 stable or default-on;
- implement generic `Path` behavior;
- identify a locus with its render/sample polyline;
- migrate an old `GeoLocus` automatically;
- broaden G8 target families;
- make incomplete or uncertified results exact;
- make a workspace or GUI inspector semantic authority.

## 2. Audited implementation gap

The following current facts are entry conditions, not missing documentation:

- `source/shared/common/src/main/java/org/geogebra/common/kernel/commands/Commands.java:112,120,148`
  registers only existing `Intersect`, `Length` and legacy `Locus` names.
  `source/shared/common/src/main/java/org/geogebra/common/kernel/commands/BasicCommandProcessorFactory.java:38-39,112-113,154-155`
  routes them to existing processors.
- `source/shared/common/src/main/java/org/geogebra/common/kernel/commands/CmdLocus.java:31-33,47-95,107-121`
  accepts a dependent point plus a
  path point/slider and always calls the legacy locus dispatcher.
- `source/shared/common/src/main/java/org/geogebra/common/kernel/algos/AlgoLengthLocus.java:72-76`
  reports legacy sampled point count through `getPointLength()`. Redirecting
  `Length[legacy locus]` would silently change semantics.
- `source/shared/common/src/main/java/org/geogebra/common/kernel/commands/CmdIntersect.java:86-132,142-608`
  has no V2 branch. Its existing numeric
  index and initial-point overloads do not provide durable V2 solution identity.
- `source/shared/common/src/main/java/org/geocedg/common/kernel/locus/LocusV2Factory.java:24`
  explicitly calls itself an internal/test creation seam with no command or
  persistence registration.
- `source/shared/common/src/main/java/org/geocedg/common/kernel/algos/AlgoSegmentPathLocusV2.java:31-51`
  receives an injected Java
  `LocusPathPointFunction2D`; it does not receive/reconstruct a user dependent
  point and its construction slice.
- `source/shared/common/src/main/java/org/geocedg/common/kernel/algos/AlgoLocusV2.java:61-64`
  identifies itself as `Algos.Expression`, not a reconstructible public command.
- `source/shared/common/src/main/java/org/geocedg/common/kernel/geos/GeoLocusV2.java:166-178,225-228`
  rejects copy/set and emits no XML.
  `GeoLocusMetricResult` and `GeoLocusIntersectionResult` likewise clear
  revision payloads on copy/set and emit no XML.
- `source/shared/common/src/main/java/org/geocedg/common/kernel/algos/AlgoLocusIntersectionV2.java:220`
  currently creates transient `opaque-root-N` tokens. They are valid internal
  revision evidence, not yet a cross-save token format.
- `geocedg/features/experimental.yml:26-30` declares `cedg.locus.v2`
  default-off, but there is no runtime service enforcing that declaration.

Consequently G9U0 must implement evaluator reconstruction, durable identity,
lifecycle and persistence before adding a user-facing creation tool. Command
wiring alone would create stable-looking objects that cannot survive ordinary
copy/save/reopen behavior and is a stop condition.

## 3. Public-surface invariants

The public surface must preserve:

- legacy `Locus[Q,P]`, mode `47`, old XML and old `Length[GeoLocus]` behavior;
- explicit driver/domain, branch, orientation, invalid interval and semantic
  revision;
- world/model-coordinate evaluation independent of viewport, zoom and DPI;
- separation of semantic evaluator, metric index, intersection solver and
  render cache;
- normal kernel dependencies and invalidation;
- rich status as the authority; scalar/point outputs are guarded adapters;
- one-dimensional generator identity by an explicit semantic coordinate/domain,
  provider kind/version and durable inputs—not by slider visibility, a display
  label, a sampled vertex or the current state value;
- semantic preimage identity by durable generator/support identity, branch
  lineage, provider version, canonical parameter and periodic lift/seam evidence,
  kept distinct from the revision-scoped component and continuation binding;
  finite-intersection identity remains its opaque exact solution token and
  approved continuation context—not label, list index, coordinate or proximity;
- no stale point or number after invalidation, work limit, ambiguous
  continuation or revision mismatch;
- truthful exact/estimated/unsupported distinctions.

## 4. Typed one-dimensional generator contract

### 4.1 Semantic abstraction

The public creation path must normalize every accepted input to a typed
one-dimensional semantic generator

\[
\mathcal{G}:D\rightarrow S,
\]

where \(D\) is an explicit oriented one-dimensional domain and \(S\) is the
typed state supplied to the dependent construction. A provisional internal name
such as `SemanticGenerator1D<S>` is descriptive only; this contract does not
freeze a Java or public object name.

The immutable generator descriptor/snapshot must contain:

- a durable generator identity or durable parent-algorithm output-slot identity;
- provider kind and semantic version;
- exactly one declared driving coordinate and its durable input identity;
- finite intervals or periodic fundamental domain, endpoint inclusion,
  orientation, discontinuities and valid components;
- canonicalization and periodic seam policy;
- the typed coordinate-to-state mapping and every registered external
  dependency;
- branch/component policy where the support has topology;
- semantic/topology revision, currentness and typed status; and
- a reconstructible evaluator signature/version, where a signature may support
  caching but is never identity.

The initial provider registry is closed and versioned. Adding a later typed
support family must not change the core generator semantics. A generic public
`Path`, legacy `GeoLocus`, arbitrary curve, render polyline or fitted sample is
not an implicit generator.

### 4.2 Scalar-state family

For a scalar state,

\[
s\in D,\qquad t=m(s;\alpha),\qquad Q=Q(t(s)),
\]

`s` is the true semantic coordinate, `t` is the state seen by the dependent
construction and \(\alpha\) denotes registered external parameters. The initial
contract admits:

- a bounded slider, but only through its numeric value and explicit domain;
- a free numeric object with an explicit semantic domain;
- a dependent numeric expression;
- a function of another declared scalar driver; and
- another deterministic algebraically derived scalar state whose mapping and
  dependency slice are reconstructible.

Slider presentation is not semantic identity:
`GeoNumeric.isSlider()` currently means independent and Euclidian-visible
(`source/shared/common/src/main/java/org/geogebra/common/kernel/geos/GeoNumeric.java:406-408`).
Hiding a slider must therefore leave the generator unchanged. A dependent `t`
is never mutated as though it were free. The evaluator varies only `s` inside
the isolated reconstructible transaction and lets normal dependencies compute
`t` and `Q`.

The address remains the coordinate in \(D\), not the resulting value of `t`.
Consequently a non-injective map such as \(t=s^2\) does not merge the preimages
\(s\) and \(-s\). A bare dependent numeric with several possible free ancestors,
no declared `s`, or no explicit domain is ambiguous and rejected. Random,
history-dependent, side-effecting or nonreconstructible mappings are
unsupported.

### 4.3 Semantic-support-point family

The initial point-state family admits a point constrained through a typed,
versioned provider to exactly one of:

- a finite segment, with canonical coordinate in `[0,1]`, ordered endpoint
  identities and explicit endpoint/reversal policy;
- a circle, with an oriented angular fundamental domain and explicit seam;
- a circular arc, with durable support/start/end/orientation inputs and a
  canonical local coordinate mapped to its angular extent; or
- one supported Locus V2 branch/component policy, using the source semantic
  evaluator and not its render cache.

The point, its support and all provider inputs are normal algorithm inputs. A
bare support is insufficient because it does not identify the constrained point
on which `Q` depends. Collapsed supports, unknown provider versions, generic
curves and points constrained to more than one eligible support fail with typed
status.

### 4.4 Public creation alternatives

The semantic model is independent of final command spelling:

| Alternative | Compatibility | Advantages | Problems | Recommendation |
|---|---|---|---|---|
| Extend `Locus[Q,...]` and choose V2 by profile/flag | weak | familiar syntax | identical text changes meaning; legacy mode/XML become ambiguous | reject during experimental maturity |
| `LocusV2[Q,G]`, where `G` is a typed generator declaration/binding | strong | one normalized form; explicit semantic boundary | requires a usable declaration surface and new command registration | preferred conceptual surface; final spelling open |
| Typed overloads such as `LocusV2[Q,P]` for an unambiguous supported point and `LocusV2[Q,t,s,D]` for scalar state/true driver/domain | strong | avoids a new public generator geo | larger argument matrix; mapping/domain errors must stay explicit | acceptable concrete surface |
| `SemanticLocus[...]` | strong | semantic rather than versioned name | introduces new terminology | naming alternative |

`Q` must depend transitively on the admitted state (`P` or `t`), and the
captured mapping must depend on the declared true driver `s` where those differ.
A label match, coordinate change or arbitrary ancestor search is insufficient.
No scalar-mapping command spelling is frozen by G9P. G9U0 must inspect the
actual GeoGebra command, overload, localization, and serialization conventions;
evaluate the alternatives above; preserve the normative generator semantics;
and present its selected public command surface for author review before that
surface is frozen. None of the spellings above is an implemented command.

## 5. Production creation evaluator

### 5.1 Required architecture

G9U0 needs a reconstructible parent algorithm, provisionally described as
`AlgoDependentPointLocusV2`, and a production evaluator contract. Exact Java
names are implementation choices. The parent algorithm must register:

- the dependent point `Q`;
- the typed generator descriptor and its state object;
- the true scalar driver and mapping inputs, or the constrained point and typed
  support inputs;
- every external input in the evaluator's dependency slice;
- the domain/orientation/periodic/branch/component policy;
- semantic, provider and evaluator versions; and
- durable locus and generator identities supplied by the approved general
  identity layer.

The evaluator must be reconstructible from serialized kernel inputs. It may not
serialize an opaque Java lambda, infer dependencies from labels, consult render
samples, or hide recomputation outside the kernel graph. Any isolated evaluation
transaction used to vary the driver must preserve normal update semantics,
restore live construction state deterministically, and be characterized against
the upstream legacy-locus evaluation mechanism.

An evaluator signature may help cache equivalence, but it is not object identity
or serialization authority.

### 5.2 Initial generator scope

The initial public design includes every scalar-state and semantic-support-point
family in §4.2-§4.3: bounded slider, free scalar with declared domain, dependent
scalar expression or explicit scalar map, and a point on a segment, circle,
circular arc or supported Locus V2 branch/component. This is one semantic
abstraction with closed typed providers, not a sequence of unrelated
type-specific exceptions.

Existing G6 providers already demonstrate versioned finite and periodic domains
and stable segment/circle families
(`LocusDriverDomainProvider2D.java`,
`ExplicitNumericDomainProvider2D.java`, and
`StablePathDomainProvider2D.java`). The live segment algorithm and injected Java
function remain characterization only; productive circle, arc and Locus-support
parents plus reconstructible evaluation are still required. The host
`GeoConicPart` normalized path coordinate may inform a typed circular-arc
adapter, but generic `PathParameter` is not declared universal semantic
identity.

The serialized parent retains the public command inputs and records provider
kind/version, durable true-driver or support identity, scalar mapping,
support-specific defining inputs, canonical domain/orientation/periodicity,
branch/component policy and versioned dependency-slice IDs. Loading reconstructs
those relations by durable IDs and normal algorithm inputs, never by labels,
XML order, coordinates or proximity.

Creation rejects a `Q` whose declared dependency slice omits the admitted state,
a scalar mapping whose true driver/domain is ambiguous, a constrained point
without exactly one approved provider, an unsupported discontinuity or
unbounded domain, a nonreconstructible/side-effecting evaluator, or a direct or
indirect cycle. Rejection is typed; no case is clipped to the viewport or
downgraded to legacy sampling.

### 5.3 Invalid and dynamic states

Creation must publish explicit definition status for empty/invalid domain,
undefined or nonfinite state, discontinuity, branch creation/loss, ambiguous
continuation and work limits. Typed creation/load errors must distinguish at
least:

- unsupported generator or support kind;
- missing/invalid domain or unknown provider version;
- ambiguous true scalar driver or nonreconstructible mapping/dependency slice;
- declared-state/dependency mismatch;
- direct or indirect dependency cycle;
- stale source position, missing branch/component or source revision;
- ambiguous component continuation or periodic seam state; and
- undefined/nonfinite evaluation or deterministic work-limit exhaustion.

An equivalent recompute may retain semantic revision according to the G6
contract; a domain, support topology, mapping or evaluator change advances it.
Failure invalidates derived point/metric/intersection evidence before new work
begins.

## 6. Semantic positions and partial length

### 6.1 Durable address versus revision binding

A public point-on-Locus endpoint/generator must separate:

1. a durable semantic preimage address: source Locus ID, provider version,
   branch lineage, canonical semantic parameter and, for periodic domains,
   periodic lift/wrap plus seam side or approach direction; from
2. a revision binding: concrete source semantic revision, resolved
   revision-scoped component, continuation status and evaluated Cartesian point.

The current `LocusSemanticPosition2D` supplies locus identity, branch, provider
version and canonical parameter, while `MetricPositionBinding2D` adds revision,
component and status. G9U0 must extend/compose those seams for durable
component-lineage and periodic-continuation evidence; a revision-scoped metric
component key alone is not durable identity. The Cartesian point is evidence
derived from the binding, never its identity.

If \(F(s_1)=F(s_2)\) with \(s_1\ne s_2\), both addresses remain distinct at a
self-intersection, repeated traversal or periodic seam. An arbitrary coincident
point is insufficient.

### 6.2 Point construction and Locus support

Recommended initial position construction:

```text
A = Point[L, branchKey, canonicalParameter]
```

This is a dedicated V2 overload/algorithm producing an ordinary `GeoPoint`; it
does not make V2 a generic upstream `Path`. Its parent algorithm serializes the
durable address and revision binding, depends normally on `L`, and resolves the
point through the source semantic evaluator. A graphical point-on-locus tool may
solve/rank supported semantic preimages for selection, but persists the chosen
address rather than a render vertex or nearest coordinate. Ambiguity requires
user choice.

Alternative dedicated spelling such as `LocusPoint[...]` remains an author
decision. A two-argument `Point[L,t]` is not recommended for multibranch loci.

That ordinary point is an admitted semantic-support generator for another
Locus V2:

```text
L1 -> PointOn(L1) -> dependent Q -> L2
```

The outer evaluator recursively uses the immutable source definition in the
same scoped evaluation session; it does not sample `L1`. The source locus,
point parent, dependent slice and outer locus remain ordinary algorithm inputs.
Existing `AlgoNestedLocusV2` and the G6 evaluation session demonstrate
productive acyclic semantic nesting, but no public point parent, inverse/drag
resolver or persistence contract exists yet.

### 6.3 Continuation, invalidation and periodicity

Continuation requires explicit provider/branch/component lineage. If a source
component persists unambiguously, the revision binding may be re-established
while retaining the durable address. If a component disappears, splits/merges
ambiguously, crosses an unresolvable seam or changes provider contract, the point
becomes undefined/noncurrent and every dependent outer locus publishes a
truthful invalid/undefined revision. Nearest-Cartesian repair is prohibited.

Periodic evaluation canonicalizes into the declared fundamental domain.
Interactive continuation additionally retains the lift/wrap count and seam
approach/direction so reopen or movement does not arbitrarily switch preimages.
Moving the point within an unchanged support does not by itself redefine the
generator contract; support/domain/mapping/external-parameter changes follow
normal revision rules.

PRE-G9B-CU2 scope note (A2.1-R; architecture author approved on 2026-10-21; `PASS — AUTHOR APPROVED` with the `CU2` closeout on 2026-10-24): a point becomes undefined
when its component disappears through a change of the definition, never because
of the current position of the driver; publication follows
`locus-v2-semantics.md`, section "PRE-G9B-CU2 amendment (v1.3)", and components
follow `locus-v2-existence-components.md` §15.

### 6.4 Nesting and cycle rejection

Every dependency edge is registered through the ordinary `AlgoElement`/
Construction DAG: source locus to point parent, point/state to dependent
construction, and dependent inputs to the outer locus. Creation, redefine and
load reject direct or indirect cycles such as
`L1 -> P1 -> L2 -> ... -> L1` through normal kernel dependency checks. There
is no second generator graph.

The scoped G6 active-evaluation-key reentry check remains defense in depth for
corrupt or internal callbacks; it is not the authority for accepting a graph.
Acyclic nesting of depth greater than one remains supported and must retain
deterministic evaluation/work counters.

## 7. Length alternatives and recommendation

| Alternative | Result | Assessment |
|---|---|---|
| Publish only `Length[L]` | numeric | familiar, but hides coverage/rectifiability/error and is easily confused with legacy sample count |
| Experimental `LocusLength[...]` | rich `GeoLocusMetricResult` | explicit semantic boundary and preserves G7 evidence |
| Authoritative `LocusLength[...]` plus guarded standard `Length[GeoLocusV2]` child | rich query plus scalar-admissibility-guarded consumer | preserves diagnostics and ordinary measurement syntax without a second calculation |

Recommended experimental commands:

```text
M = LocusLength[L]
M = LocusLength[L, A, B]
```

`M` is the authoritative rich, nonnumeric result shown in Algebra and the
result inspector. It
exposes value kind, coverage, computation status, rectifiability, traversal,
method, error/guarantee, contributions, diagnostics, revision and work evidence.

G9U0 must expose the standard total `Length[GeoLocusV2]` operation only as a
guarded scalar child of or internal reuse of the reconstructible rich query.
The scalar algorithm must
never calculate directly or read samples. It publishes a finite number only
when `LocusMetricResult2D.isScalarAdmissible()` is true (method in
`source/shared/common/src/main/java/org/geocedg/common/kernel/locus/metric/LocusMetricResult2D.java`): finite value, complete coverage, success,
rectifiable, target reached/wrapped when applicable, and a guarantee other than
`FLOATING_POINT_UNCERTIFIED`. Otherwise it is undefined and links to the rich
diagnostic result. No sampled chord sum is described as exact.

PRE-G9B-CU1 conformance note: the guarantee classes, the tolerance-conditioned
admissibility and the estimate contract of
[`locus-v2-metrics.md`](locus-v2-metrics.md) §25 refine the predicate above. The
nested-work, revision-stability and slice-lifecycle rules of the
[semantic contract](locus-v2-semantics.md) v1.2 make the scoped-session and
deterministic-counter requirements of this section concrete.

If the rich result is not scalar-admissible, the standard scalar result is
undefined or uses the repository-consistent typed failure behavior. A future
between-position standard overload remains separately gated. Legacy
`Length[GeoLocus]` stays unchanged in every case.

`A` and `B` must be current semantic positions on `L`; mismatched locus,
provider version, branch or stale revision produces an explicit invalid query.

## 8. General Intersect integration

The existing command and general Intersect tool should be extended for V2
operands rather than creating a parallel Locus-intersection framework.

Recommended syntax:

```text
R = Intersect[L, T]
R = Intersect[L1, L2]
```

When either operand is V2, `R` is a rich `GeoLocusIntersectionResult`. Existing
non-V2 dispatch and return types remain unchanged. Supported G8 target families
are exactly:

- line, segment, ray and circle;
- ellipse, parabola and hyperbola;
- bounded function graph with explicit finite domain;
- regular polynomial implicit curve within the approved G8 contract;
- Locus V2 × Locus V2 on finite components or periodic fundamental domains.

Unbounded V2×V2, generic paths, arbitrary implicit topology and overlapping
policies beyond G8 remain unsupported.
`source/shared/common/src/main/java/org/geocedg/common/kernel/locus/intersection/LocusIntersectionTargets2D.java:104-169`
is the current closed adapter boundary; the `TargetFamily` enum is at
`source/shared/common/src/main/java/org/geocedg/common/kernel/locus/intersection/IntersectionSemanticMetadata2D.java:45-49`.

## 9. Exact-token derived point

Recommended materialization syntax:

```text
P = Intersect[R, "opaque-token"]
```

The first argument's rich-result type makes this overload distinct from
existing three-argument numeric-index/initial-point forms. An alternative
`IntersectionPoint[R,token]` command is acceptable if author review finds the
overload confusing. `Element[R,n]` or list order is rejected.

Here **exact token** means exact equality of the opaque, algorithm-owned semantic
root token under the approved source-pair/constructive/branch/topology
continuation context. It is not computed from and does not contain current
source/provider revisions, component binding, canonical parameter, isolating
interval, coordinate, residual or solver evidence; those remain revision-scoped
localization and admissibility evidence associated with the token. “Exact” does
not claim exact numeric arithmetic. Coordinates may be numerical and carry the
applicable fidelity, residual and guarantee evidence. The point parent algorithm
stores that token and rich-result dependency. It never solves, selects another
root, or repairs by proximity. Current internal
behavior already follows this rule in
`AlgoLocusIntersectionPointV2.java:23-59`. G9U0 must replace transient token
generation with a durable lineage/serialization policy before public save.

Graphical proximity may rank already established, locally admissible candidates
for the chooser. Once the user selects one, only the token is authoritative.

## 10. Rich intersection state behavior

Point admissibility is local and deliberately independent of global
completeness
(`source/shared/common/src/main/java/org/geocedg/common/kernel/locus/intersection/LocusIntersectionResult2D.java:106-134`).
The UI must not flatten
the following states:

| Rich result | Inspector/tool behavior | Derived point behavior |
|---|---|---|
| `SUCCESS`, `COMPLETE`, `EMPTY` | defined rich result; explicit zero solutions | no token, no point |
| `SUCCESS`, `COMPLETE`, `FINITE` | show every verified solution/token and contact evidence | exact selected admissible token creates/updates point |
| `SUCCESS`, `NOT_ESTABLISHED` or `INCOMPLETE`, finite solutions | warn that global coverage is not established; show known solutions | a locally isolated/current/unambiguous token may still create a point; provenance retains incompleteness |
| locally unisolated root | show candidate and isolation diagnostic as non-admissible | point remains undefined |
| several admissible roots | chooser shows semantic branch/component/contact evidence; proximity may preselect | persist chosen token, never ordinal |
| tangent root | display `TANGENT_ESTABLISHED` or undetermined contact honestly | admissible only if local isolation and identity checks pass |
| `OVERLAP` / `INFINITELY_MANY` / `UNSUPPORTED_OVERLAP` | show typed overlap evidence/policy; no fabricated discrete list | no point from overlap alone |
| `MIXED_FINITE_OVERLAP` | show both overlap and isolated finite contributions | isolated admissible tokens may create points; overlap does not |
| `NON_CURRENT` / revision mismatch | mark stale/noncurrent and request recompute | existing point becomes undefined; no stale coordinates |
| `AMBIGUOUS_CONTINUATION`, `IDENTITY_DISCONTINUITY`, or no continuation | show lineage event and require explicit reselection if a new token is admissible | never retarget automatically |
| `WORK_LIMIT_REACHED` or numerical failure | show work/status/partial evidence; offer explicit retry policy when allowed | no point unless the published result independently contains a current admissible solution under the approved contract |
| unsupported target/domain | show typed reason | no point |

The exact admissibility checks include successful computation, finite or mixed
finite geometry, currentness, supported evidence, a unique matching token,
locally established isolation, admissible identity status, explicit continuation
key and matching revision/lineage
(`source/shared/common/src/main/java/org/geocedg/common/kernel/locus/intersection/LocusIntersectionResult2D.java:115-160`).

## 11. Tool and inspector behavior

### Creation tool

The Locus V2 tool requests the dependent point and then either an unambiguous
supported point generator or the scalar state/true driver/domain roles required
by the chosen overload. It previews the explicit domain, periodicity,
branches/components and mapping, then creates one labelled V2 object through the
public processor. Invalid or ambiguous generator state is rejected before
construction commit.

A separate supported point-on-Locus V2 action selects the semantic
branch/component/preimage and creates the ordinary bound point described in
§6. It may then be selected as the point generator of another V2. The action
does not turn `GeoLocusV2` into generic `Path`.

### Length tool

The tool accepts one V2 for total length or a V2 plus two semantic-position
points for partial length. It creates a rich result and opens/focuses its
inspector. Arbitrary coincident points are rejected with a preimage-ambiguity
message. The standard `Length[GeoLocusV2]` action creates or
reuses the same authoritative rich query and exposes only its guarded scalar
child.

### General Intersect tool

Existing mode `5` accepts a V2 and any supported G8 target, including another
V2. It creates the rich result first. Candidate markers are presentation only.
Selecting a marker creates a separate exact-token point dependency. Existing
line/conic/function/etc. behavior delegates unchanged to the upstream
controller.

### Result inspector

The inspector is the recommended diagnostic surface. It shows rich typed fields
and offers only admissible actions. A new string/list `Diagnostics` command is
not recommended until a stable typed diagnostic schema has independent value.

## 12. Command registration and runtime gates

An approved implementation would require:

- command enum/localization/help registration for the chosen new names;
- processors and dispatcher/factory integration;
- real algorithm command identifiers rather than `Algos.Expression`;
- GeoCeDG controller actions for V2 creation, supported point-on-Locus
  preimage selection and V2-aware extension of general Intersect mode `5`;
- a runtime feature service consuming `cedg.locus.v2`;
- consistent command, tool, menu/help and existing-file load policy.

The umbrella feature remains `cedg.locus.v2`, experimental and default-off.
Implementations may derive subcapabilities for create/metric/intersection, but
no subflag may bypass the umbrella or its dependencies. Dual-run diagnostics
remain internal/Laboratory behavior.

The workspace only exposes actions; it does not enable the command. Algebra
input and toolbar creation must consult the same runtime decision.

## 13. Lifecycle and persistence prerequisites

G9U0 cannot pass until the following are normative and implemented:

- durable locus identity distinct from label, coordinate, archive UUID,
  construction order and revision;
- reconstructible parent algorithm, typed generator descriptor and evaluator
  inputs;
- serialized semantic/provider versions, true scalar driver and mapping or
  point-support inputs, domain/orientation/periodicity, branch/component
  contract and policy;
- semantic point persistence that separates durable preimage address
  (including periodic lift/seam evidence) from source-revision/component/
  continuation binding;
- copy/duplicate semantics: user duplicate receives a new durable locus ID and
  generator ID as applicable, with internally rewritten point/query/token
  identities while external referenced supports follow the approved copy policy;
- `set`/assignment semantics or an explicit public prohibition handled without
  throwing during ordinary application workflows;
- undo/redo restores the same construction identity for the restored operation;
- deletion invalidates/removes dependents without stale metric/intersection
  payload;
- serialization of rich-query inputs/policies and selected token lineage;
- deterministic recomputation on reopen before any numeric/point output is
  considered current;
- normal-DAG cycle validation during creation, redefine and load, with no hidden
  generator dependency graph;
- no serialized render cache or numeric snapshot as semantic authority.

Rich metric/intersection results may persist reconstructible queries and policy;
their revision-bound computed snapshots are recomputed on load. A point on V2
persists its semantic preimage/continuation evidence, and a token-selected point
persists its exact durable token/lineage evidence. If recomputation cannot
re-establish either identity, the point and its dependents are undefined with a
diagnostic; no coordinate repair occurs.

These needs favor a minimal shared general identity/lifecycle foundation before
G9U0 (Sequence B). Creating export-only or Locus-only fake stable IDs is not
recommended.

## 14. Classic and old-file compatibility

- Old `.ggb` files remain unassociated legacy constructions. No load-time
  migration from `GeoLocus` to V2 occurs.
- Legacy `Locus`, mode `47`, and `Length[GeoLocus]` retain existing behavior.
- In the GeoCeDG Classic diagnostic launcher/path, persistent V2 objects and
  rich intersection/metric results remain their native types. Their semantic
  IDs, tokens, bindings, supported save/reopen behavior, and recomputation use
  the same GeoCeDG kernel semantics. The diagnostic path exposes no creation
  action and rejects/filters interactive V2 creation.
- File loading must not depend on an interactive command filter. The shared XML
  factory reconstructs an already supported object even when creation is off.
- Saving a V2-bearing file warns that an external upstream GeoGebra
  distribution without the GeoCeDG semantic extension is outside the
  compatibility guarantee and may not interpret the new object. G9U0/G9A3 must
  characterize that unsupported-open behavior.
- A failed or unknown semantic version must preserve the file where possible
  and expose an unsupported object state; it must not convert to a sampled
  legacy Locus or coordinate/list approximation silently. Unsupported external
  open behavior must never be "repaired" through a lossy conversion.

## 15. Localization, help and icons

Every proposed command/action/result state needs GeoCeDG-owned localization
keys for syntax, argument roles, invalid domain, ambiguous preimage,
completeness, isolation, overlap, continuation, currentness and work limits.
Hard-coded experimental type strings in current internal geos are not sufficient
for public use.

Icons must be GeoCeDG-owned, registered with rights metadata, have accessible
names, and support text fallback. The embedded legacy locus icon is evidence
only. Context help must distinguish legacy Locus and semantic Locus V2.

## 16. Phase and promotion gates

Recommended order:

1. shared durable identity/lifecycle/persistence foundation;
2. G9U0 typed scalar/support generators, point-on-Locus nesting, creation
   evaluator, commands, rich result inspectors and lifecycle;
3. G9U0 experimental tool integration and Classic compatibility;
4. G9X1 may consume public/persistent V2 read-only after G9U0 PASS;
5. G9U1 exposes approved actions in CeDG Construction;
6. stable promotion only after compatibility, scientific, performance,
   accessibility/localization and author-review gates.

Passing G6-G8 proves internal semantics, not these public gates. The explicit
22-case generator/nesting/cycle/lifecycle suite and other required tests are
listed in `docs/validation/g9_public_workspace_validation_matrix.md`.

## 17. Approved decisions and G9U0-owned API choices

| Decision | Recommendation | Main alternative | Rejection impact/gate |
|---|---|---|---|
| Creation name | `LocusV2` | `SemanticLocus`; overload `Locus` | overload requires explicit legacy migration/compatibility proof |
| Generator abstraction | typed \(\mathcal{G}:D\to S\) normalized descriptor; no public generic `Path` | enumerate unrelated driver classes | enumeration cannot express mapped scalar state, nesting or provider evolution coherently |
| Scalar surface | explicit state `t`, true driver `s`, domain `D` and reconstructible mapping | infer a driver from arbitrary ancestors or slider visibility | inference is ambiguous and presentation-dependent |
| Initial point supports | constrained point on finite segment, circle, circular arc or supported Locus V2 branch/component | segment-only pilot or unrestricted curves | segment-only fails author workflows; generic curves lack an approved semantic provider |
| Creation arguments | preserve the typed generator contract while G9U0 evaluates actual GeoGebra overload conventions and presents an author-reviewable surface | freeze an arbitrary G9P spelling | command/localization/serialization choice is owned by G9U0 |
| Position syntax | dedicated V2 `Point[L,branch,t]` or `LocusPoint`, persisting durable preimage plus revision binding | coordinate-only `Point[L]` | resolve syntax and graphical preimage chooser before freeze |
| Continuation | branch/component/provider lineage plus periodic lift/seam; undefined on ambiguity | nearest Cartesian repair | repair silently changes constructive identity |
| Metric authority | rich `LocusLength` remains authoritative | scalar-only command | scalar-only hides coverage and guarantee |
| Standard scalar | expose guarded `Length[GeoLocusV2]` by reusing/depending on the rich query | defer or calculate directly | total scalar adapter is approved; direct calculation is prohibited |
| Intersection | general `Intersect[L,T]` returns rich result | Locus-specific command | parallel framework requires stronger justification |
| Token point | `Intersect[R,"token"]` | `IntersectionPoint[R,token]` | decide before serialization syntax freezes |
| Candidate UX | rich result always; explicit token selection | auto-point when one solution | auto behavior needs protocol/identity tests |
| Diagnostics | Properties/result inspector | diagnostics command | command needs separate typed schema |
| Classic | GeoCeDG diagnostic path preserves/recomputes native V2/rich types and IDs with creation disabled; external upstream open is unsupported | reject or silently downgrade V2 files | G9A3/U0 compatibility corpus and explicit messaging required |
| Identity order | shared identity/lifecycle before U0 | Locus-local IDs | local IDs create later migration/debt and block DXF provenance |
| Feature maturity | experimental/default-off until complete lifecycle | enable by default | default-on requires stable promotion evidence |

## 18. POST-G9U1-A6 public-surface amendment

The author-approved A6 extension adds only `Point[L,u]`. It delegates to the exact
semantic-point algorithm after the source contract establishes one and only one
eligible branch and one component at `u`. The existing
`Point[L,"branch",u]` form remains the exact explicit form. The omission is
input convenience only: XML stores the selected branch/component/provider
selector, copy remaps the durable source, and later ambiguity makes the point
undefined rather than selecting another branch. No generic `Path`, arbitrary
coincident-point or nearest-point behavior is introduced. This section is an
accepted public-surface amendment, not a reinterpretation of the author-approved
G9U0 evidence.

## 19. POST-G9U1-A2 public-surface amendment

The rich metric authority adds only this compatible overload:

```text
LocusLength(L, A, B, "direction", "boundary", "same-position")
```

Its public vocabulary is `forward|reverse`,
`strict|stop-at-end|wrap-to-start`, and `zero-length|full-cycle`. These tokens
are stable command text, not serialized Java enum names. The six command
arguments are normal DAG inputs and reconstruct the chosen policy. Existing
one- and three-argument `LocusLength` forms retain their behavior, and all
scalar `Length` forms remain non-negative and unchanged. Unknown tokens fail
explicitly. This overload selects only a route between endpoints already
accepted by the existing semantic endpoint authority; it adds no coordinate,
proximity, generic `Path` or nearest-point behavior.

## 20. POST-G9U1-A3-R1 V2 redefine amendment candidate

This candidate specializes the accepted G9A3 lifecycle transaction for public
`GeoLocusV2` source constructions. It does not broaden direct redefine of rich
metric, semantic-point or intersection outputs. A source redefine may return
`RETAIN` only when all of the following hold:

- the provider, family, schema/version, authority and binding-role contract is
  unchanged;
- the complete stable output-role set and cardinality map exactly;
- the old and candidate algorithms declare the same stable, versioned V2
  semantic-constructor contract; and
- candidate dependency edges admit a valid DAG and a legal A4/P3-R1 result.

Changed dependency identities under that complete contract are an admitted
topology change, not an automatic replacement. A retained record publishes the
new dependency edge set, advances definition and topology revisions, and
revalidates downstream semantic points, A1 occurrence endpoints, A2 traversal
metrics and other V2 results. Retention never preserves a stale current result
or certificate merely for continuity.

A constructor-contract mismatch is `REJECT` unless the operation explicitly
selects true replacement, in which case all replacement outputs receive fresh
durable identities. No equality of Java class, label, command text,
coordinates, proximity, construction/XML position or output ordinal may
substitute for the semantic contract.

For multi-output groups, both compatibility and procedural anchoring use the
complete `stableOutputRole -> PersistentGeoId` relation associated with one
producer. Canonical role sorting is only deterministic comparison/serialization,
not an additional identity axis. Missing, duplicate, changed or partially
covered roles fail closed.

P3-R1 keeps the operation-entry interval whenever it remains legal. If changed
predecessor/dependent bounds make that interval illegal, an otherwise compatible
`RETAIN` may move only the participating producer/group to the closest legal
boundary forced by the DAG, preserving the relative order of all unaffected
elements. Ordinary nonparticipating construction elements may serve as
transaction-local entry witnesses without receiving durable identity. A cycle,
an empty legal interval or unprovable witness survival rejects advanced
retention; no post-mutation nearest-neighbour search is permitted.

Advanced-retain failure never selects `FRESH`. A non-mutating typed assessment
may offer legacy replacement only when the host operation is independently
valid, the provider explicitly classifies true replacement, and the registry
establishes the complete durable CeDG downstream impact. Execution requires an
explicit `LEGACY_REPLACEMENT` mode; the default mode remains advanced retain.
The report identifies durable participant/source IDs, relation type, predicted
post-operation status, reason and explicit recovery class. Incomplete impact is
non-offerable and no report entry chooses a replacement source.

All checks execute inside the existing G9A3 transaction and XML-snapshot
rollback boundary. Save/reopen and undo/redo reconstruct committed IDs, roles,
dependencies and revisions; copy/remap follows the existing fresh-closure rule;
rename preserves identity; delete/recreate does not. Java instances, numeric
construction indices and Construction Protocol presentation/navigation remain
non-authoritative.

An assessment is bound to the exact context, proposal, registry/runtime epochs
and serializable host state. Any intervening material construction mutation
makes it stale; commit rejects and requires reassessment. Explicit legacy
replacement retires the old semantic closure and publishes fresh identities as
one ordinary undoable host operation. Kernel result types contain no dialog,
localization or presentation authority; a future frontend only asks, displays,
navigates and invokes the already authorized execution mode.

## 21. PRE-G9B-CU3 amendment: structural points by driver correspondence

Normative text of amendment A3.3-R of the
[`CU3` normative proposal](../../../docs/architecture/pre_g9b_cu3_normative_proposal.md),
approved by the author on 2026-10-24 with ADR 0039 and decisions D-CU3-1 to D-CU3-4, D-CU3-9 and
D-CU3-12 ([approval record](../../../docs/validation/pre_g9b_cu3_author_design_approval_record.md));
the proposal named this section §20, which an earlier amendment already uses. Its implementation
status is recorded only in the `CU3` records. The rest of this specification is unchanged.

`Point(L, D)` is the point of the Locus V2 `L` at the driver position that corresponds to the point
`D`. `Intersect(L, r, D)` is the same point as an intersection of `L` with `r`. The third argument
is never an initial point of a numerical iteration. The point is defined only when four facts
hold, checked in this order.

1. **Provenance.** The exact point that the parent algorithm of `D` defines lies on its origin
   objects. The provenance classes form a closed versioned table: point on a path; defining point
   of a segment or arc; output of an admitted intersection algorithm that places its output on an
   input. The exact output is selected by the exact form of the inherited selection rule
   (`locus-v2-certified-construction-model.md` §10.2).
2. **Driver support.** That input is the driver support of `L` itself: the same live object with
   the same persistent identity.
3. **Correspondence.** The exact correspondence `t*(D)` is defined by the provider's
   parameterization in a declared configuration. It is known exactly for a path point (its path
   parameter) and for a defining point (0 or 1). For an intersection output it is enclosed by
   evaluating the provider inverse with outward intervals on a certified enclosure of the exact
   point. The binary64 coordinates of `D` alone never certify the correspondence. The numerical
   value `t̃(D)` serves only the displayed position. The live driver is never moved.
4. **Evaluation and incidence.** The enclosure of `t*(D)` lies in the interior of a certified
   continuous component of `L`. The point fails closed with a typed cause when the enclosure:
   - meets a bounded-domain end that provenance does not place inside the limited support;
   - meets a seam that ends a component;
   - meets a component end, a certified transition, an unresolved band or an invalid gap;
   - meets a point component.

   A point component creates no public point in this version
   (`locus-v2-existence-components.md` §15.4). The authoritative object is `L` in its captured
   configuration (§10 of the certified construction model), and `Intersect(L, r, D)` materializes
   the same exact point as `Point(L, D)`. For `Intersect`, the incidence of that point with `r` and
   its membership in a limited target are equalities at a prescribed point
   (`locus-v2-intersections.md`, PRE-G9B-CU3 amendment, CU3.1 (b)). They are established only by
   term identity under driver substitution, or by exact evaluation in the decision configuration
   that contains the captured configuration of `L` unchanged (certified construction model §11.2),
   always against the authoritative target (§11.3). Exact evaluation either proves the equality,
   refutes it exactly, or reports that it is out of class or out of budget. A proof in any
   configuration that recomputes the captured constants of `L`, or with a reconstruction of the
   target, is diagnostic and never establishes the incidence.

No parameter or certificate is persisted: the point is reconstructed from the dependency graph at
every revision, after Undo, Redo, reopen and copy. Its identity is its own durable identity with
the durable identities of `L`, `D` and `r` as inputs. It never includes a root token, parameter,
coordinate, output index, configuration or proximity. Current readers reject the two forms and
fail closed; a migration note records it.

The rich result of an intersection carries the evidence grade and the contact class of every
solution (`locus-v2-intersections.md`, PRE-G9B-CU3 amendment, CU3.2 and CU3.4). A tangent root of
class 3 to 5 remains visible as rich evidence and as a diagnostic and is never a materialized
point.

## 2026-11-02 — Author-approved M08-S-R2 successor amendment

The definitive author decision approves M08-S-R2 implementation and its normative
reconciliation on candidate `86438edabaed06a6509c1be37cf06278941e0e46`
(tree `96e90172201440739bfe8afb503059379c70ff70`). Earlier implementation exclusions and
creation restrictions remain historical; this dated amendment governs the separate M08-S
route. R6 itself and its historical states/guarantees are unchanged.

An individually evidenced semantic address may be explicitly selected without a distance
minimum or global completeness. This never promotes UNRESOLVED by confirmation alone.
The R2/H1 supported-model, component/interior regularity, certified world proximity,
configuration fidelity, barrier, budget and freshness predicates remain mandatory.
R1/R6 admissions retain priority; only the typed global-uniqueness-not-established outcome
permits the independent R2/H1 query. No other rejection or failed commit is recoverable by it.

The exact normative perimeter, H1 cumulative accounting, single-use selection, forward
persistence (Q transient; structural component durable; visual selector ephemeral), world
policy and L→Q Desktop contract are defined in the accepted 2026-11-02 amendment of [M08](candidates/cu7-m08-point-placement.md#2026-11-02--accepted-m08-s-r2-implementation-amendment). The experimental Desktop consumer is implemented; there is no new public dynamic inverse command, format or general dragging operation.

## GeoCeDG 1.2.0 explicit constructive cuts

`LocusV2(TracedPoint, DriverPoint, "constructive-cuts/v1", Witness, ...)`
creates a point-driven locus with one or more declared traversal cuts. Each
witness is independent of the driver's current position. A point constructed
by `Point` on the same supported segment, circle or circular arc contributes
its current native driver parameter. Under legacy representation authority, a
selected line-circle intersection on a horizontal diameter through the same
center also contributes a direction when the root order and the captured frame
are established. An arbitrary point coincident with the support conveys no
direction by proximity.

The command arguments persist the version and geometric witness references.
The locus records the binding between each current witness identity and its
locus-local declaration identity. Reopening follows the same dependency graph
and resolves the directions anew. A closure copy translates the binding to the
copied witness while preserving the declaration's local identity.
Traversal semantics and diagnostic states are defined by
[Locus V2 existence components §18](locus-v2-existence-components.md#18-geocedg-120-constructive-cuts).

## 2026-11-22 — Conditioned use amendment (ADR 0042): parameter address

Amendment approved by the author on 2026-11-22 with
[ADR 0042](../../../docs/adr/0042-locus-v2-conditioned-use-under-declared-hypotheses.md)
and the [conditioned-use contract](candidates/post-r1-conditioned-use.md), §6 and §12. It is
incorporated progressively; this section states what increment I1 implements. Every
earlier section is unchanged, and every selector, token and address of this specification
keeps its text and its meaning.

**Codec.** A point at a parameter that no certified component contains is addressed by
`(source locus identity, branch key, provider contract, canonical parameter, periodic lift,
seam side)`, with no component selector. Its hidden-input codec is
`geocedg-locus-parameter-address/v1`:

```text
geocedg-locus-parameter-address/v1|<hex branch>|<hex provider>|<hex bits>|<lift>|<SEAM>
geocedg-locus-parameter-address/v1|<hex branch>|<hex provider>|input
```

The first form is explicit, for a point that owns its parameter (created by a gesture, moved
by a continuation): the numeric input must reconstruct the address exactly. The second
form states that the parameter, the lift and the seam side are those of the numeric input of
the command, for `Point(L, u)` with a dependent number. The source identity is never in the
text: it is the identity of the locus input. A text of this codec is never read as a text of
`geocedg-locus-address/v1` or of `geocedg-locus-principal-selection/v1`, nor the reverse; an
address with a component selector is never rewritten into a parameter address, and a
parameter address never acquires a component selector silently. A malformed text leaves the
point undefined with `INVALID_ADDRESS`. A sample, a cell, a node, an index or a coordinate is
never part of an address. Reading by GeoCeDG 1.2.1 is not required.

**Commands.** `Point(L, "branch", u)` and `Point(L, u)` keep their behaviour wherever a
certified component contains `u`. Where none does, and the existence structure states no
certified fact at `u`, the point is addressed by parameter: it is defined when the
evaluation at `u` is valid and every selecting dependency of the source has an established
selection there, and nothing else decides it. `Point(L, u)` then owns a hidden selector in
the input form. The same inputs that held a component selector in the session keep their
existing cause (`OUTSIDE_COMPONENTS`, `COMPONENT_CHANGED`) instead of becoming a parameter
address. `Point(L, D)` and `Intersect(L, r, D)` by driver correspondence (§21) are unchanged
and need a certified component.

**Causes.** `LocusSemanticPointCause2D` gains `PARAMETER_OUTSIDE_DOMAIN`,
`EVALUATION_FAILED` and `SELECTION_NOT_ESTABLISHED` for a parameter address;
`POINT_COMPONENT` keeps its meaning. An undefined point never becomes a neighbouring point,
and the same point is defined again when the same address evaluates.

**Persistence within 1.2.2.** Save and reopen read the address back exactly; the
conditioned evidence is recomputed and is never in the document. Copy gives the copy a new
identity and remaps its source by the existing exact rules. Undo and redo restore the
address, the identity and the definedness of each step. The identity of the point does not
depend on coordinates, labels, sampling, or on any publication of the evidence.

### Increment I4: results on conditioned regions and ledger version 7

**Results.** `Intersect(L, target)` and `Intersect(L1, L2)` publish the roots that they
find on conditioned regions ([intersections](locus-v2-intersections.md) and
[extended intersections](locus-v2-extended-intersections.md), conditioned use amendments).
A rich result states them with the diagnostics `CONDITIONED_REGION_ROOT`,
`CONDITIONED_EVIDENCE_USED` and `BRANCH_FRAME_TOKEN_WITHHELD`. `Intersect(result, "token")`
is unchanged: the token point is defined exactly while its token is current and its root
is point-admissible, and undefined with its existing cause otherwise. A withheld token is
not current.

**Ledger version 7.** A ledger that holds a binding with a branch frame is written in
format version `7`, which is version 6 with two more entry kinds and one more status:

```text
B,<the ten fields of an S entry>,<hex origin>
Q,<the nine fields of a P entry>,<hex origins>
origins = <first origin or ->;<second origin or ->
origin = <hex canonical parameter bits>/<periodic lift>/<seam side>
status w = an unclaimed binding with a branch frame whose token is withheld
```

A `B` entry is the binding of a `conditioned-use/branch-frame-root/v1` selector; a `Q`
entry is the binding of a pair selector with a branch-frame side, whose origins follow the
order of the sources of the selector, with `-` for a side on a certified component. The
kind agrees with the selector, and an origin is present exactly on a branch-frame side:
anything else is rejected closed. Every `S`, `P`, `F` and `T` entry keeps its text, no
entry is rewritten into another kind, and a ledger without such a binding is written in the
version that it had. A reader that does not know version 7 rejects the document closed;
reading by GeoCeDG 1.2.1 is not required. The origin is an address: no cell, region, node,
class or content identity is ever stored, and the evidence is recomputed on reopening.
Undo, redo, save and reopen restore each binding, with its selector, its origin, its token
and its status, and the definedness of every point that depends on it.

## GeoCeDG 1.2.4 — recovered samples in rich results (D-CU2, correction B-1)

A rich `Intersect(L, target)` result that replaced computational sample failures
inside a certified component states it with the diagnostic
`INVALID_SAMPLE_RECOVERED` ([intersections](locus-v2-intersections.md), GeoCeDG
1.2.4 section), shown through the localized key
`LocusV2.Results.Value.INVALID_SAMPLE_RECOVERED` (English and Spanish). The
diagnostic is not written to documents and changes no command, output, identity
or persisted format.
