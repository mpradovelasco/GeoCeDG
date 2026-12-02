# Deterministic source and knowledge bundle contract

- Status: **NORMATIVE / AUTHOR APPROVED**
- Phase: G9O1
- Accepted decision: `docs/adr/0015-deterministic-source-knowledge-bundle-ownership.md`
- Schema: `geocedg/specs/operations/knowledge-bundle.schema.json`
- Profiles: `geocedg/specs/operations/knowledge-bundle-profiles.json`
- Implementation status: **PASS — AUTHOR APPROVED**
- Amendment: GeoCeDG 1.2.4 decisions D-C1, D-C4 and D-C8 (author resolution of
  2026-12-02): manifest and catalog version 2, embedded/referenced/hash-only
  representations, out-of-scope account, focal budgets and the snapshot-blob
  read of `UPSTREAM.md` (§10). The policy is author-authorized; the concrete
  representation rules of the catalog are part of the 1.2.4 candidate and
  remain pending author approval of that candidate.

## 1. Boundary

A bundle is a generated, read-only knowledge artifact. It does not become
source authority, alter the working tree, enter the geometric dependency graph,
or replace repository paths. G9O1 implements the generator at
`tools/knowledge/build-knowledge-bundle.ps1`, its independent artifact verifier
at `tools/knowledge/verify-knowledge-bundle.ps1`, and the focused repository
gate at `tools/agent/verify-knowledge-bundles.ps1`.

## 2. Ownership classification

Every candidate path receives exactly one class:

1. `THIRD_PARTY_OR_RESTRICTED` when license/provenance or an explicit asset rule
   prevents default inclusion;
2. `GENERATED` for build, package, report, cache, log or other regenerable
   output;
3. `GEOCEDG_NATIVE` for project-authored paths/namespaces confirmed by history;
4. `UPSTREAM_MODIFIED` when the modified-file inventory or a comparison with the
   pinned GeoGebra baseline proves a project change;
5. `UPSTREAM_UNCHANGED_REFERENCE` for an unchanged upstream file included only
   by an explicit profile rule.

Classification uses path/namespace, `docs/upstream/modified-files.yml`, Git
comparison with `docs/upstream/BASELINE_COMMIT.txt`, file history and explicit
exclusions. Folder name alone is insufficient. Default source bundles include
only `GEOCEDG_NATIVE` and `UPSTREAM_MODIFIED`.

An inventory/Git disagreement is a hard error requiring human review; the
generator must not guess ownership.

## 3. Profiles

- **source**: native and upstream-modified source, focused tests, feature/profile
  data, verification wrappers, complete modified files, baseline identity,
  concise change summaries and optional unified diffs;
- **knowledge**: `AGENTS.md`, roadmap, specs, ADRs, architecture, API/user/
  developer/prompt guides, canonical prompts, current validation summaries,
  scientific catalog metadata, source maps and a reading order;
- **thematic**: governance, frontend/DXF, Locus V2, normative unimplemented spatial G9 and the
  operational layer.

Profiles compose ordered file selections. They do not concatenate the entire
repository into one uncontrolled document.

## 4. Manifest

Each bundle has one schema-versioned manifest containing repository/branch/
commit/dirty state, pinned upstream baseline, generator version, normalized
configuration and a deterministic bundle ID. Every entry records source path,
ownership, language, encoding, line range, raw and canonical SHA-256, baseline blob,
change type, related spec/ADR/phase/tests, license/provenance and ordering.

For `UPSTREAM_MODIFIED`, the complete current file and change summary are
mandatory. Modified entries record the baseline blob identity; added entries
record an explicit null because no baseline blob exists. A unified diff is
optional and must be derived from the recorded baseline commit and current file.

## 5. Determinism

- UTF-8 text, canonical LF, deterministic path and entry ordering;
- stable archive metadata and no variable timestamps in deterministic content;
- same commit plus normalized configuration produces identical manifest,
  archive and hashes;
- clean tree required by default;
- dirty mode is explicit, records the diff/hash and marks the bundle
  non-release evidence;
- bundle ID is a hash of schema version, commit and canonical configuration;
- current `HEAD` must equal the manifest commit for a fresh bundle;
- size, file and token budgets fail closed.

Text hashing consumes bytes, decodes strict UTF-8, removes only a UTF-8 BOM and
normalizes CRLF or CR to LF. PowerShell line pipelines must not be used to
capture Git blobs because they can alter line boundaries.

## 6. Chunking

Chunk in this order: complete file, top-level declaration, section, then line
range. Never split a class or Markdown section when another budget-respecting
boundary exists. Every unavoidable continuation records a stable continuation
ID, sequence/total, original path, complete source hash and exact line range.
Chunks never replace the complete-file requirement for upstream-modified source.
The configured `maximum_chunk_tokens` bounds canonical source payload using the
declared byte-based estimate; provenance headers are additional metadata. A
single source line that cannot fit fails closed rather than being split.

## 7. Default exclusions

Exclude `.git`, build outputs, `.gradle`, `.kotlin`, installers, caches, logs,
temporary files, secrets, local settings, absolute user paths, unrelated
third-party source, restricted assets and large PDFs. Scientific PDFs are
represented by catalog path, provenance and hash unless a profile explicitly
authorizes copying them.

## 8. Verification design

The artifact verifier independently recomputes ownership, path order, hashes,
bundle ID, archive metadata, budgets, exclusions and freshness. It must reject
missing sources, stale commits, ambiguous ownership, absolute paths, restricted
assets, hash mismatch and invalid continuation topology.

## 9. Stop conditions

Stop for missing baseline objects, unresolved license/provenance, dirty state
without explicit authorization, ownership disagreement, non-UTF-8 text without
an explicit binary policy, nondeterministic output or a budget that would split
semantic boundaries unsafely.

This normative contract defines G9O1. The implementation is **PASS — AUTHOR
APPROVED**. Generated bundle instances remain ignored evidence under
`artifacts/knowledge/` and are never committed as source authority.

## 10. Representation model (GeoCeDG 1.2.4: D-C1, D-C4, D-C8)

### 10.1 Two coverage levels

A profile covers its contract at two levels: the **inventory** (every selected
file, one manifest entry each, with identity and hashes) and the **embedded
content** (the files whose canonical text is copied into the bundle and
chunked). Every path an `include` rule matches ends in exactly one of four
states, so no omission is silent:

| State | Manifest | Content in the bundle |
|---|---|---|
| `EMBEDDED` | complete entry, chunks, optional diff | canonical UTF-8/LF file and chunks |
| `REFERENCED` | entry with blob identity, raw and canonical hashes, line range | none; retrievable as `git show <repository.commit>:<source_path>` |
| `HASH_ONLY` | entry with blob identity, raw hash and size, declared encoding, provenance and justification | none |
| out of scope | counted per reason in `out_of_scope` | none |

A referenced file is a traceable reference, not an exclusion. Out-of-scope
paths are accounted per reason (`DEFAULT_EXCLUSION`, `GENERATED`,
`THIRD_PARTY_OR_RESTRICTED`, `OWNERSHIP_NOT_IN_PROFILE`) by count and by the
SHA-256 of their ordinal, LF-terminated path listing, recomputable from the
snapshot commit.

### 10.2 Normative, deterministic selection

- `UPSTREAM_MODIFIED` files are always embedded complete, with their diffs when
  the profile asks for diffs; no reference rule can displace them, so upstream
  provenance is never lost.
- A profile's optional `reference` globs mark deterministic groups as
  referenced; its optional `embed` globs are reviewed exceptions that keep a
  referenced-group file embedded. The entry records the rule that decided it
  (`include`, `upstream-modified`, `hash_only`, `reference:<glob>` or
  `embed:<glob>`).
- Referenced files keep the text policy and strict UTF-8 decoding: a file in
  another encoding is never admitted silently, not even as a reference.
- The rules are part of the canonical configuration and therefore of the
  bundle identity.

### 10.3 Hash-only evidence (D-C1)

The catalog's top-level `hash_only` list holds explicit paths, never patterns.
Each declaration records the path, the declared encoding, the commit that
introduced the file, its historical provenance and the justification. The
manifest entry adds the snapshot commit (`repository.commit`), the blob
identity, the size and the original SHA-256. Generator and verifier both
check that the file is GeoCeDG-native, that it is **not** valid UTF-8 (a
declaration is never a shortcut), that its bytes decode in the declared
encoding without any fallback and re-encode to the same bytes, and that the
introducing commit is an ancestor of the snapshot holding the same blob.
Nothing is transcoded. The only declared encoding admitted is `windows-1252`;
embedded and referenced text stays strict UTF-8.

The only declaration is
`geocedg/validation/pre-g9b-maint-a2/bs22-older-reader/older-reader-1.2.2.out.txt`
(windows-1252, not an OEM code page), introduced by `ddd702eaece6`.

### 10.4 Budgets

`maximum_bytes`, `maximum_tokens` and `maximum_chunk_tokens` bound the
**embedded** content; `maximum_files` counts every entry. The defaults are
2000 files, 50 000 000 bytes, 5 000 000 tokens and 16 000 chunk tokens. A
profile may set a focal `budgets` object with `maximum_files` (at most 3000)
and `maximum_tokens` (at most 10 000 000) only; the chunk and byte budgets stay
global. Per-run budget options are diagnostic: the manifest records
`budget_origin` = `DIAGNOSTIC_OVERRIDE` whenever the effective budgets differ
from the catalog, and only `CATALOG` bundles are contract bundles.

Catalog choices of 1.2.4, after a reasonable selection:

- `source` embeds productive code, upstream-modified files (tests included),
  operational tools and their tests, contracts and provenance; it references
  test resources, Desktop tests (embedded in depth by `frontend-dxf`), Locus
  tests (embedded in depth by `locus-v2`) and the historical phase-gate
  verifiers `tools/agent/verify-g?*.ps1`. It keeps the default budgets.
- `knowledge` embeds governance, roadmap and state, contracts and ADRs,
  architecture, guides, canonical prompts and validation records; it
  references the machine evidence under `geocedg/validation/**` and the
  historical task prompts, except their index and template. After that
  selection the embedded content is about 4.9 M estimated tokens before the
  1.2.4 records, with no margin for the records of later cycles, so the profile
  carries a focal `maximum_tokens` of 6 000 000.
- `frontend-dxf` references test resources.
- The unsplittable 110 673-byte line of
  `pre-g9b-r5-b-base-fingerprints.json` is not reformatted and the chunk budget
  is not raised: the file is referenced (D-C4 option c).

### 10.5 Upstream version and identity (D-C8)

The baseline version is read from the `UPSTREAM.md` blob of the snapshot
commit, never from the working copy, in the generator and in the verifier, so
it does not depend on the checkout's line ends. A present document must carry
exactly one well-formed `| GeoGebra version | `<version>` |` declaration;
`unknown` is reserved for a snapshot without `UPSTREAM.md`.

Version-2 bundle IDs are `kb-v2-` + SHA-256 of schema version, commit and
canonical configuration, disjoint from version-1 IDs. The generator never
overwrites an existing bundle directory: the same name is accepted only as a
byte-identical reproduction, which is left untouched. Historical version-1
bundles stay valid evidence under the version-1 tooling of their own commit.
