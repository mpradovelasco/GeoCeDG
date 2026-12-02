# Authentic AutoCAD 2026 DXF fixtures for DT-2

GeoCeDG 1.2.4, decision D-A3 of the
[author resolution](../../../../../../../../../../../../docs/validation/geocedg_1_2_4_author_resolution_record.md):
the smallest authentic AutoCAD outputs that keep the DT-2 evidence. They are byte-for-byte
copies of archived evidence; the archived originals are untouched. `.gitattributes` sets
`-text` on `*.dxf` in this directory, so the original CRLF line ends are preserved on checkin
and checkout.

Producer for all three: AutoCAD 2026 Core Console (`accoreconsole.exe`, version
`W.164.0.0 (UNICODE)`), command `DXFOUT`, format ASCII, version 2000 (`$ACADVER AC1015`),
16 decimals, no system variable changed (Gate A dossier §4). Each file is a complete R2000
drawing of about 172 KB; the AutoCAD header cannot be removed without losing authenticity.

| File | Bytes | SHA-256 | Provenance | Purpose |
|---|---|---|---|---|
| `dt2-c1-circle9-flag13.acad2026-dxfout.dxf` | 172631 | `2c832accffde61399d2ee8c1633f8c43e01b2b2d23ac4caecf0adea58ea656bd` | A-N2-R1 characterization pilot: `artifacts/agent/global-worktree-cleanup-2026-11-29/units/GeoCeDG-wt-maint-a-n2/artifacts/agent/pre-g9b-maint-a-n2-r1-characterization/conformance/acad/out/C1_circle9_flag13.acad-dxfout-2000.dxf` (its `SHA256SUMS.txt` line 299). Input `conformance/acad/run/C1_circle9_flag13.dxf` (GeoCeDG-written rational quadratic 9-point circle, `70 = 13`), script `conformance/acad/run/C1_circle9_flag13.scr` (open, AutoLISP dump, `AUDIT` without fixing, `DXFOUT`) | The original DT-2 case: AutoCAD rewrites `70` from 13 to **15**; data bit-identical; V-1 |
| `dt2-x3-poly3-c1seam-flag9.acad2026-dxfout.dxf` | 172393 | `141c9ef519b7f657b448c65df63209e6b742a5fd70293743ee72e35b38a6e02d` | Gate A evidence: `artifacts/agent/geocedg-1.2.4-a-dt2/acad/out/X3_poly3_closed_c1seam_f9.acad-dxfout-2000.dxf`. Input `acad/fixtures/X3_poly3_closed_c1seam_f9.dxf` from `acad/gen_fixtures.py` (closed polynomial cubic with a `C¹` seam, `70 = 9`), run by `acad/run-acad.ps1` with `acad/run/X3_poly3_closed_c1seam_f9.scr` | Polynomial case: AutoCAD rewrites `70` from 9 to **11**; V-2 |
| `dt2-g-acad-created-closed.acad2026-dxfout.dxf` | 174045 | `2c71af2d15f187e1ef0932c134b12b12e82fdf1dad67dfe0b3494fd5cacca155` | Gate A evidence: `artifacts/agent/geocedg-1.2.4-a-dt2/acad/out/G_acad_created_closed.acad-dxfout-2000.dxf`. `acad/run-acad.ps1` opens `acad/fixtures/X1_poly3_closed_corner_f9.dxf` as container and runs `acad/run/G_acad_created_closed.scr`: `SPLINE` through four points with *Close* (G3) and `SPLINE` followed by `SPLINEDIT` *Close* (G5) | Splines created by AutoCAD: G3 `70 = 1067` (fit spline with fit points), G5 `70 = 3115` (periodic in AutoCAD's memory, written clamped), both with undocumented high bits; plus the container's corner-closed cubic (`70 = 9`); V-2 |

The full authentic corpus (including C2, X1–X17) stays in the archived evidence and is replayed
by the Gate A reproduction harness against the 1.2.3 oracle `repro/repro-1.2.3.txt` (V-11).
