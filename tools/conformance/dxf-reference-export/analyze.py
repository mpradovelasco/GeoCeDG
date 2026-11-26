"""PRE-G9B-MAINT-A-DXF0-EXP external conformance analysis (cedg-reference-export/v1 12.1-12.3).

Three levels are kept apart (RX-D18):

1. DXF format compliance: the written text of every SPLINE follows section 4 (group order,
   counts, flags); independent of any reader.
2. Fidelity REFERENCE_DEFINITION: the nearest-binary64 re-reading of every written token is the
   value; ezdxf (pinned) must read every definition value EXACTLY from the entity attributes,
   never from a derived math object (RX-17).
3. AutoCAD conformance (RX-16): per value within 4 ulp of the written binary64 (initial criterion
   for AutoCAD 2026, ACADVER 25.1, only), structure preserved, geometry within the tolerance.

Definition reading is separated from evaluation: ezdxf.math.BSpline is built from the raw lists
(never construction_tool()), AutoCAD evaluates with vlax-curve-getPointAtParam, and both are
compared with an independent exact-rational de Boor evaluation of the written definition at every
distinct knot of the domain and every span midpoint, within a tolerance relative to the largest
control-point magnitude. The normalization of construction_tool() (knot rounding by code 42) is
recorded and never counted as a definition reading. ezdxf and AutoCAD are external validation
tools, never product dependencies.

Usage: python -I -B analyze.py <fixture_dir> <acad_out_dir> <ezdxf_site_dir> <result_dir>
"""
import hashlib
import json
import struct
import sys
from fractions import Fraction
from pathlib import Path

FIXTURES = Path(sys.argv[1])
ACAD = Path(sys.argv[2])
EZDXF_SITE = sys.argv[3]
RESULT = Path(sys.argv[4])
RESULT.mkdir(parents=True, exist_ok=True)
sys.path.insert(0, EZDXF_SITE)
import ezdxf  # noqa: E402  (pinned external validation tool, read-only by sys.path)
from ezdxf.math import BSpline  # noqa: E402

ULP_LIMIT = 4
GEOMETRY_RELATIVE_TOLERANCE = 1e-12
SECTION_4_HEAD = [0, 5, 100, 8, 420, 999, 100, 210, 220, 230, 70, 71, 72, 73, 74]


def ordered(x):
    b = struct.unpack("<q", struct.pack("<d", x))[0]
    return b if b >= 0 else -(b & 0x7FFFFFFFFFFFFFFF)


def ulps(a, b):
    if a == b:
        return 0
    return abs(ordered(a) - ordered(b))


# --------------------------------------------------------------------------- written text
def written_splines(text):
    records = text.split("\r\n")
    entities, current, in_entities = [], None, False
    for i in range(0, len(records) - 1, 2):
        code, value = int(records[i].strip()), records[i + 1]
        if code == 2 and value == "ENTITIES":
            in_entities = True
            continue
        if not in_entities:
            continue
        if code == 0:
            current = None
            if value == "ENDSEC":
                break
            if value == "SPLINE":
                current = []
                entities.append(current)
        if current is not None:
            current.append((code, value))
    return entities


def definition(pairs):
    d = {"codes": [c for c, _ in pairs], "knots": [], "xs": [], "ys": [], "zs": [], "ws": []}
    for code, value in pairs:
        if code == 70:
            d["flags"] = int(value)
        elif code == 71:
            d["degree"] = int(value)
        elif code == 72:
            d["nknots"] = int(value)
        elif code == 73:
            d["npoints"] = int(value)
        elif code == 40:
            d["knots"].append(value)
        elif code == 10:
            d["xs"].append(value)
        elif code == 20:
            d["ys"].append(value)
        elif code == 30:
            d["zs"].append(value)
        elif code == 41:
            d["ws"].append(value)
        elif code == 5:
            d["handle"] = value
    return d


def format_check(d):
    """Level 1: section 4 structure on the written text."""
    errors = []
    codes = d["codes"]
    hidden = 60 in codes[:8]
    head = SECTION_4_HEAD[:6] + ([60] if hidden else []) + SECTION_4_HEAD[6:]
    if codes[: len(head)] != head:
        errors.append("group order of the head")
    weights = d["flags"] & 4 != 0
    body = [40] * d["nknots"] + ([10, 20, 30, 41] if weights else [10, 20, 30]) * d["npoints"]
    if codes[len(head):] != body:
        errors.append("group order of the body")
    if d["flags"] & 2 or d["flags"] & 16 or d["flags"] & 8 == 0:
        errors.append("flags %d" % d["flags"])
    if d["nknots"] != d["npoints"] + d["degree"] + 1:
        errors.append("counts")
    if weights != bool(d["ws"]):
        errors.append("weights iff flag 4")
    if any(z != "0.0" for z in d["zs"]):
        errors.append("z")
    closed = (d["xs"][0], d["ys"][0]) == (d["xs"][-1], d["ys"][-1])
    if closed != bool(d["flags"] & 1):
        errors.append("closure flag")
    return errors


def values(d):
    """(field kind, index, written float) of every value written from data."""
    out = [("knot", i, float(t)) for i, t in enumerate(d["knots"])]
    out += [("control_point_x", i, float(t)) for i, t in enumerate(d["xs"])]
    out += [("control_point_y", i, float(t)) for i, t in enumerate(d["ys"])]
    out += [("weight", i, float(t)) for i, t in enumerate(d["ws"])]
    return out


# --------------------------------------------------------------------------- exact reference
def exact_point(knots, xs, ys, ws, p, t):
    u = [Fraction(k) for k in knots]
    w = [Fraction(v) for v in ws] if ws else [Fraction(1)] * len(xs)
    tt = Fraction(t)
    n = len(xs) - 1
    if tt >= u[n + 1]:
        k = max(i for i in range(p, n + 1) if u[i] < u[i + 1])
    elif tt < u[p]:
        k = min(i for i in range(p, n + 1) if u[i] < u[i + 1])
    else:
        k = max(i for i in range(p, n + 1) if u[i] <= tt < u[i + 1])
    pts = [(w[j] * Fraction(xs[j]), w[j] * Fraction(ys[j]), w[j]) for j in range(k - p, k + 1)]
    for r in range(1, p + 1):
        for j in range(p, r - 1, -1):
            i = j + k - p
            den = u[i + 1 + p - r] - u[i]
            a = Fraction(0) if den == 0 else (tt - u[i]) / den
            pts[j] = tuple((1 - a) * pts[j - 1][c] + a * pts[j][c] for c in range(3))
    x, y, h = pts[p]
    return x / h, y / h


def parameters(knots, p, npoints):
    lo, hi = knots[p], knots[npoints]
    result, previous = [], None
    for k in knots:
        if lo <= k <= hi and (previous is None or k > previous):
            if previous is not None:
                result.append(previous / 2.0 + k / 2.0)
            result.append(k)
            previous = k
    return result


def deviation(point, reference, scale):
    dx = abs(Fraction(point[0]) - reference[0])
    dy = abs(Fraction(point[1]) - reference[1])
    return float(max(dx, dy) / scale) if scale else float(max(dx, dy))


# --------------------------------------------------------------------------- AutoCAD dump
def decode(token):
    token = token.strip()
    if token == "0":
        return 0.0
    sign = -1.0 if token.startswith("-") else 1.0
    q, lo, e = token.lstrip("-").split(":")
    m = Fraction(int(q) * (1 << 26) + int(lo))
    e = int(e)
    v = m / (Fraction(2) ** e) if e >= 0 else m * (Fraction(2) ** -e)
    f = float(v)
    if Fraction(f) != v:
        raise ValueError("triple not representable: " + token)
    return sign * f


def acad_entities(path):
    entities, version, current = [], None, None
    complete = False
    for line in path.read_text(encoding="latin-1").splitlines():
        parts = line.split(" ")
        if parts[0] == "ACADVER":
            version = line
        elif parts[0] == "ENTITY":
            current = {"type": parts[2], "groups": [], "points": []}
            entities.append(current)
        elif parts[0] == "G":
            code, kind, rest = int(parts[1]), parts[2], parts[3:]
            if kind == "R":
                value = decode(rest[0])
            elif kind == "L":
                value = [decode(v) if ":" in v or v == "0" else v for v in rest if v]
            elif kind == "I":
                value = int(rest[0])
            else:
                value = " ".join(rest)
            current["groups"].append((code, value))
        elif parts[0] in ("START", "END", "CLOSED", "PERIODIC"):
            current[parts[0].lower()] = " ".join(parts[1:])
        elif parts[0] == "P":
            t = decode(parts[1])
            coords = [decode(v) for v in parts[2:] if v]
            current["points"].append((t, coords))
        elif parts[0] == "END-OF-DUMP":
            complete = True
    return version, entities, complete


def audit_clean(console_path):
    text = console_path.read_text(encoding="utf-8", errors="replace") if console_path.exists() else ""
    clean = "Total errors found 0 fixed 0" in text or "0 errors found" in text.lower()
    return clean, text


# --------------------------------------------------------------------------- main
report = {"readers": {}, "fixtures": [], "criteria": {"autocad_ulp_limit": ULP_LIMIT,
          "geometry_relative_tolerance": GEOMETRY_RELATIVE_TOLERANCE}}
report["readers"]["ezdxf"] = ezdxf.__version__
report["python"] = sys.version.split()[0]
maxima = {"ezdxf": {}, "autocad": {}}
geometry_max = {"ezdxf": 0.0, "autocad": 0.0}
failures = []
acad_version = None
normalizations = {"autocad_flags": {}, "autocad_42_43": 0, "ezdxf_construction_tool_knots_changed": 0}
value_count = 0

for fixture in sorted(FIXTURES.glob("*.dxf")):
    name = fixture.stem
    raw = fixture.read_bytes()
    text = raw.decode("ascii")
    written = [definition(e) for e in written_splines(text)]
    entry = {"fixture": fixture.name, "sha256": hashlib.sha256(raw).hexdigest(),
             "entities": len(written), "format_errors": [], "ezdxf": {}, "autocad": {}}

    # level 1 -----------------------------------------------------------------------------
    for i, d in enumerate(written):
        for error in format_check(d):
            entry["format_errors"].append("%d: %s" % (i, error))
    if entry["format_errors"]:
        failures.append((name, "format", entry["format_errors"]))

    # level 2: ezdxf ----------------------------------------------------------------------
    doc = ezdxf.readfile(str(fixture))
    auditor = doc.audit()
    splines = [e for e in doc.modelspace() if e.dxftype() == "SPLINE"]
    ez_errors = []
    ez_geo = 0.0
    if len(splines) != len(written):
        ez_errors.append("entity count")
    for i, (spline, d) in enumerate(zip(splines, written)):
        if spline.dxf.flags != d["flags"] or spline.dxf.degree != d["degree"]:
            ez_errors.append("%d flags/degree" % i)
        read = {"knot": list(spline.knots),
                "control_point_x": [v[0] for v in spline.control_points],
                "control_point_y": [v[1] for v in spline.control_points],
                "weight": list(spline.weights)}
        for kind, index, value in values(d):
            value_count += 1
            got = read[kind][index] if index < len(read[kind]) else None
            if got is None or not (got == value):
                ez_errors.append("%d %s[%d] %r != %r" % (i, kind, index, got, value))
            else:
                distance = ulps(got, value)
                maxima["ezdxf"][kind] = max(maxima["ezdxf"].get(kind, 0), distance)
        if any(v[2] != 0.0 for v in spline.control_points):
            ez_errors.append("%d z" % i)
        try:
            tool = spline.construction_tool()
            if list(tool.knots()) != read["knot"]:
                normalizations["ezdxf_construction_tool_knots_changed"] += 1
        except (ArithmeticError, ValueError) as error:
            # recorded only: construction_tool() is never a definition reading
            normalizations.setdefault("ezdxf_construction_tool_errors", []).append(
                "%s %d %s" % (name, i, type(error).__name__))
        knots = [float(k) for k in d["knots"]]
        xs = [float(x) for x in d["xs"]]
        ys = [float(y) for y in d["ys"]]
        ws = [float(w) for w in d["ws"]] or None
        scale = max(max(abs(x) for x in xs), max(abs(y) for y in ys))
        math_object = BSpline(spline.control_points, order=d["degree"] + 1,
                              knots=read["knot"], weights=read["weight"] or None)
        for t in parameters(knots, d["degree"], len(xs)):
            reference = exact_point(knots, xs, ys, ws, d["degree"], t)
            dev = deviation(math_object.point(t), reference, Fraction(scale))
            ez_geo = max(ez_geo, dev)
        start = math_object.point(knots[d["degree"]])
        end = math_object.point(knots[len(xs)])
        if deviation(start, (Fraction(xs[0]), Fraction(ys[0])), Fraction(scale)) > GEOMETRY_RELATIVE_TOLERANCE \
                or deviation(end, (Fraction(xs[-1]), Fraction(ys[-1])), Fraction(scale)) > GEOMETRY_RELATIVE_TOLERANCE:
            ez_errors.append("%d orientation" % i)
    geometry_max["ezdxf"] = max(geometry_max["ezdxf"], ez_geo)
    if ez_geo > GEOMETRY_RELATIVE_TOLERANCE:
        ez_errors.append("geometry %.3e" % ez_geo)
    entry["ezdxf"] = {"audit_errors": len(auditor.errors), "audit_fixes": len(auditor.fixes),
                      "definition_exact": not any("!=" in e for e in ez_errors),
                      "max_geometric_deviation": ez_geo, "errors": ez_errors[:20]}
    if auditor.errors or auditor.fixes:
        ez_errors.append("auditor")
    if ez_errors:
        failures.append((name, "ezdxf", ez_errors[:20]))

    # level 3: AutoCAD --------------------------------------------------------------------
    dump = ACAD / (name + ".dump.txt")
    ac_errors = []
    ac_geo = 0.0
    ac_max = {}
    if not dump.exists():
        ac_errors.append("no dump")
    else:
        version, entities, complete = acad_entities(dump)
        acad_version = acad_version or version
        if not complete:
            ac_errors.append("incomplete dump")
        if len(entities) != len(written):
            ac_errors.append("entity count %d" % len(entities))
        for i, (entity, d) in enumerate(zip(entities, written)):
            groups = entity["groups"]
            by = {}
            for code, value in groups:
                by.setdefault(code, []).append(value)
            if entity["type"] != "SPLINE":
                ac_errors.append("%d type %s" % (i, entity["type"]))
                continue
            flags = by[70][0]
            normalizations["autocad_flags"]["%d->%d" % (d["flags"], flags)] = \
                normalizations["autocad_flags"].get("%d->%d" % (d["flags"], flags), 0) + 1
            accepted = flags == d["flags"] or (d["flags"] & 1 and flags == d["flags"] | 2
                                                and entity.get("periodic") == "nil")
            if not accepted:
                ac_errors.append("%d flags %d -> %d" % (i, d["flags"], flags))
            if by[71][0] != d["degree"] or by[72][0] != d["nknots"] or by[73][0] != d["npoints"]:
                ac_errors.append("%d degree or counts" % i)
            if 42 in by or 43 in by:
                normalizations["autocad_42_43"] += 1
            knots_read = by.get(40, [])
            points_read = by.get(10, [])
            weights_read = by.get(41, [])
            read = {"knot": knots_read,
                    "control_point_x": [p[0] for p in points_read],
                    "control_point_y": [p[1] for p in points_read],
                    "weight": weights_read}
            for kind, index, value in values(d):
                got = read[kind][index] if index < len(read[kind]) else None
                if got is None:
                    ac_errors.append("%d %s[%d] missing" % (i, kind, index))
                    continue
                distance = ulps(got, value)
                ac_max[kind] = max(ac_max.get(kind, 0), distance)
                maxima["autocad"][kind] = max(maxima["autocad"].get(kind, 0), distance)
                if distance > ULP_LIMIT:
                    ac_errors.append("%d %s[%d] %d ulp" % (i, kind, index, distance))
            # structure (section 12.3 item 3)
            wk = [float(k) for k in d["knots"]]
            for j in range(len(wk) - 1):
                if (wk[j] == wk[j + 1]) != (knots_read[j] == knots_read[j + 1]) \
                        or knots_read[j] > knots_read[j + 1]:
                    ac_errors.append("%d knot multiplicity/order at %d" % (i, j))
            p = d["degree"]
            if not knots_read[p] < knots_read[d["npoints"]]:
                ac_errors.append("%d empty domain" % i)
            closed_written = (d["xs"][0], d["ys"][0]) == (d["xs"][-1], d["ys"][-1])
            closed_read = tuple(points_read[0][:2]) == tuple(points_read[-1][:2])
            if closed_written != closed_read:
                ac_errors.append("%d closure equality" % i)
            if weights_read:
                if any(w <= 0 for w in weights_read):
                    ac_errors.append("%d weight positivity" % i)
                ww = [float(w) for w in d["ws"]]
                if (len(set(ww)) == 1) != (len(set(weights_read)) == 1):
                    ac_errors.append("%d equal weights" % i)
                if all(w == 1.0 for w in ww) != all(w == 1.0 for w in weights_read):
                    ac_errors.append("%d unit weights" % i)
            elif d["ws"]:
                ac_errors.append("%d weights lost (nature changed)" % i)
            # geometry (section 12.3 item 4)
            xs = [float(x) for x in d["xs"]]
            ys = [float(y) for y in d["ys"]]
            ws = [float(w) for w in d["ws"]] or None
            scale = Fraction(max(max(abs(x) for x in xs), max(abs(y) for y in ys)))
            if not entity["points"]:
                ac_errors.append("%d no evaluated point" % i)
            for t, coords in entity["points"]:
                if len(coords) < 2:
                    ac_errors.append("%d evaluation error at %r" % (i, t))
                    continue
                reference = exact_point(wk, xs, ys, ws, p, t)
                dev = deviation(coords, reference, scale)
                ac_geo = max(ac_geo, dev)
        if ac_geo > GEOMETRY_RELATIVE_TOLERANCE:
            ac_errors.append("geometry %.3e" % ac_geo)
    clean, console = audit_clean(ACAD / (name + ".console.txt"))
    if not clean:
        ac_errors.append("AUDIT not clean")
    geometry_max["autocad"] = max(geometry_max["autocad"], ac_geo)
    entry["autocad"] = {"audit_clean": clean, "max_ulp": ac_max, "max_geometric_deviation": ac_geo,
                        "conformant": not ac_errors, "errors": ac_errors[:20]}
    if ac_errors:
        failures.append((name, "autocad", ac_errors[:20]))
    report["fixtures"].append(entry)

report["readers"]["autocad"] = acad_version
report["values_checked"] = value_count
report["maxima"] = {"ulp": maxima, "geometry": geometry_max}
report["normalizations"] = normalizations
report["failures"] = failures
report["limits"] = ("fixtures listed only; values with three-digit exponents are never written "
                    "(EXPONENT_NOT_PORTABLE, RX-19) and are not read here; no subnormal-width "
                    "span exists in the fixtures; evaluation at distinct knots and span midpoints")
(RESULT / "conformance-result.json").write_text(json.dumps(report, indent=1, sort_keys=False))
print("ezdxf", ezdxf.__version__, "|", acad_version)
print("values checked", value_count)
print("maxima", json.dumps(report["maxima"]))
print("normalizations", json.dumps(normalizations))
print("failures", len(failures))
for failure in failures:
    print(" ", failure)
