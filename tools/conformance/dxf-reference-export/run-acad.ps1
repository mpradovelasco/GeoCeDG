# PRE-G9B-MAINT-A-DXF0-EXP external conformance (cedg-reference-export/v1 sections 12.1-12.3,
# RX-16): AutoCAD Core Console reads every golden fixture written by the product exporter.
# For every entity it dumps the definition as AutoCAD holds it (entget, each real written as an
# exact binary64 mantissa:mantissa:exponent triple, never through a decimal print), its curve
# parameters and the points vlax-curve-getPointAtParam evaluates at every distinct knot of the
# domain and every span midpoint; then it runs AUDIT without fixing. Definition reading and
# evaluation are compared afterwards by analyze.py. AutoCAD is an external validation tool,
# never a product dependency; this script only reads the fixtures (copies are opened).
#
# Usage (PowerShell 7):
#   & tools/conformance/dxf-reference-export/run-acad.ps1 -FixtureDir <dir with *.dxf> -OutDir <dir>
param(
    [Parameter(Mandatory = $true)][string]$FixtureDir,
    [Parameter(Mandatory = $true)][string]$OutDir,
    [string]$AcCoreConsole = 'C:\Program Files\Autodesk\AutoCAD 2026\accoreconsole.exe',
    [int]$TimeoutSeconds = 300
)
$ErrorActionPreference = 'Stop'
$FixtureDir = [IO.Path]::GetFullPath($FixtureDir)
$OutDir = [IO.Path]::GetFullPath($OutDir)
$runDir = Join-Path $OutDir 'run'
New-Item -ItemType Directory -Force $OutDir, $runDir | Out-Null
if (-not (Test-Path -LiteralPath $AcCoreConsole)) {
    throw "AutoCAD Core Console not found: $AcCoreConsole"
}

$lisp = @(
    '(vl-load-com)'
    # exact binary64 triple q:lo:e with value = (q * 2^26 + lo) * 2^-e (the R1 pilot encoding)
    '(defun xr (x / s e q lo) (if (= x 0.0) "0" (progn (setq s (if (< x 0.0) "-" "") x (abs x) e 0) (while (< x (expt 2.0 52)) (setq x (* x 2.0) e (1+ e))) (while (>= x (expt 2.0 53)) (setq x (/ x 2.0) e (1- e))) (setq q (fix (/ x (expt 2.0 26))) lo (fix (- x (* q (expt 2.0 26))))) (strcat s (itoa q) ":" (itoa lo) ":" (itoa e)))))'
    '(defun xl (v / r) (setq r "") (foreach c v (setq r (strcat r (if (= (type c) (quote REAL)) (xr c) (vl-princ-to-string c)) " "))) r)'
    '(defun xv (v) (cond ((= (type v) (quote REAL)) (strcat "R " (xr v))) ((= (type v) (quote INT)) (strcat "I " (itoa v))) ((= (type v) (quote STR)) (strcat "S " v)) ((= (type v) (quote LIST)) (strcat "L " (xl v))) (T (strcat "O " (vl-princ-to-string v)))))'
    '(defun cv (fn args / r) (setq r (vl-catch-all-apply fn args)) (cond ((vl-catch-all-error-p r) (strcat "ERR " (vl-catch-all-error-message r))) ((null r) "nil") ((= r T) "T") ((= (type r) (quote REAL)) (xr r)) ((= (type r) (quote LIST)) (xl r)) (T (vl-princ-to-string r))))'
    '(defun prms (en / ks s e r prev) (setq ks (mapcar (function cdr) (vl-remove-if-not (function (lambda (p) (= (car p) 40))) (entget en))) s (vlax-curve-getStartParam en) e (vlax-curve-getEndParam en) r nil prev nil) (foreach k ks (if (and (>= k s) (<= k e) (or (null prev) (> k prev))) (progn (if prev (setq r (cons (+ (/ prev 2.0) (/ k 2.0)) r))) (setq r (cons k r) prev k)))) (reverse r))'
    '(defun dumpone (f en i) (write-line (strcat "ENTITY " (itoa i) " " (cdr (assoc 0 (entget en)))) f) (foreach p (entget en) (write-line (strcat "G " (itoa (car p)) " " (xv (cdr p))) f)) (write-line (strcat "START " (cv (quote vlax-curve-getStartParam) (list en))) f) (write-line (strcat "END " (cv (quote vlax-curve-getEndParam) (list en))) f) (write-line (strcat "CLOSED " (cv (quote vlax-curve-isClosed) (list en))) f) (write-line (strcat "PERIODIC " (cv (quote vlax-curve-isPeriodic) (list en))) f) (foreach tt (prms en) (write-line (strcat "P " (xr tt) " " (cv (quote vlax-curve-getPointAtParam) (list en tt))) f)))'
    '(defun dumpall (path / f en i) (setq f (open path "w") en (entnext) i 0) (write-line (strcat "ACADVER " (getvar "ACADVER") " VERNUM " (getvar "_VERNUM") " PRODUCT " (getvar "PRODUCT")) f) (while en (dumpone f en i) (setq en (entnext en) i (1+ i))) (write-line "END-OF-DUMP" f) (close f) (princ "\nDUMP-DONE"))'
)

$results = @()
foreach ($fixture in Get-ChildItem -LiteralPath $FixtureDir -Filter '*.dxf' | Sort-Object Name) {
    $name = $fixture.BaseName
    $work = Join-Path $runDir ($name + '.dxf')
    Copy-Item -LiteralPath $fixture.FullName -Destination $work -Force
    $dump = Join-Path $OutDir ($name + '.dump.txt')
    if (Test-Path -LiteralPath $dump) { Remove-Item -LiteralPath $dump }
    $scr = @() + $lisp
    $scr += ('(dumpall "' + ($dump -replace '\\', '/') + '")')
    $scr += '_.AUDIT'
    $scr += '_N'
    $scr += '(princ "\nAUDIT-DONE")'
    $scr += '_.QUIT'
    $scr += '_Y'
    $scrPath = Join-Path $runDir ($name + '.scr')
    [IO.File]::WriteAllText($scrPath, ($scr -join "`r`n") + "`r`n", [Text.Encoding]::ASCII)

    # Start-Process -Wait would also wait for AutoCAD's lingering helper processes: wait on
    # the console process only.
    $psi = New-Object Diagnostics.ProcessStartInfo $AcCoreConsole, ('/i "' + $work + '" /s "' + $scrPath + '" /l en-US')
    $psi.UseShellExecute = $false
    $psi.RedirectStandardOutput = $true
    $psi.StandardOutputEncoding = [Text.Encoding]::Unicode
    $psi.WorkingDirectory = $runDir
    $process = [Diagnostics.Process]::Start($psi)
    $output = $process.StandardOutput.ReadToEndAsync()
    if ($process.WaitForExit($TimeoutSeconds * 1000)) { $code = $process.ExitCode } else { $process.Kill(); $code = 'TIMEOUT' }
    [IO.File]::WriteAllText((Join-Path $OutDir ($name + '.console.txt')), $output.Result, [Text.Encoding]::UTF8)
    $results += [pscustomobject]@{ Fixture = $name; Exit = $code; Dump = (Test-Path -LiteralPath $dump) }
}
$results | Format-Table -AutoSize | Out-String -Width 200
