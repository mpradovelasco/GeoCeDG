# G9O1 knowledge-bundle fixture

The focused test creates a disposable Git repository and combines this profile
with small native, upstream-modified, upstream-unchanged, generated and
restricted paths. The repository is built at runtime so that baseline/current
blob identities, clean/dirty state and freshness checks use real Git objects.
The suite also exercises configured exclusions, chunk planning, unsafe paths,
unsafe remote provenance and inventory disagreement without repository fixtures.

Since GeoCeDG 1.2.4 (decisions D-C1, D-C4, D-C6, D-C8) the profile also carries
reference and embed rules and a focal token budget, and the test injects a
hash-only declaration for a windows-1252 console capture introduced by the
fixture baseline. The suite covers embedded, referenced and hash-only entries,
the out-of-scope account, explicit register deletions, diagnostic budget
overrides, the snapshot-blob read of `UPSTREAM.md` (LF, CRLF, malformed,
duplicated and absent), byte-identical bundles from LF and CRLF checkouts, and
the refusal to overwrite a different bundle.

No generated fixture bundle is checked in.
