#requires -Version 7.2
[CmdletBinding()]
param(
    [Parameter(Mandatory)] [string]$RepositoryRoot,
    [Parameter(Mandatory)] [string]$ResultPath
)

# STATIC acceptance leaf static.verification-input-locality (GeoCeDG 1.2.4, author rule of
# 2026-12-03 on self-contained verification inputs; contract in
# geocedg/specs/operations/verification-levels.md). A focal preventive check, deliberately narrow:
# it rejects the anti-patterns that made canonical verifications depend on files outside the
# repository, and nothing else.
#  - ARTIFACTS_PATH_LITERAL: a string literal starting with artifacts/ in a GeoCeDG test source
#    (source/**/src/test/**/org/geocedg/**/*.java); artifacts/ holds generated evidence only.
#  - EXTERNAL_DEFAULT_INPUT: the default of System.getProperty(key, default) in such a source
#    naming a host-specific absolute path, a UNC path, a temporary directory, a personal folder or
#    artifacts/.
#  - REGISTRY_EXTERNAL_PATH: an argv element or impact path of the verification registry naming one
#    of those locations.
# Comments are ignored. A literal that is only a value (a launch argument or a document name never
# read) is not an input and is not inspected. Missing or unreadable sources or registry yield
# EVIDENCE_UNTRUSTED, never an acceptance.
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$script:ExternalLocation = [regex]'(?i)^(?:[a-z]:[\\/]|\\\\|/(?:var/)?tmp/|~[\\/]|artifacts[\\/])|%te?mp%|%userprofile%|\$env:(?:te?mp|userprofile)\b'
$script:ArtifactsPrefix = [regex]'^artifacts(?:/|\\\\)'

function Get-JavaCodeView {
    # Returns the source with comments blanked (line structure kept) and the decoded positions of
    # every ordinary string literal: @{ code; literals = @(@{ value; offset; line }) }.
    param([string]$Text)
    $code = [Text.StringBuilder]::new($Text.Length)
    $literals = [Collections.Generic.List[object]]::new()
    $line = 1
    $i = 0
    while ($i -lt $Text.Length) {
        $c = $Text[$i]
        $next = if ($i + 1 -lt $Text.Length) { $Text[$i + 1] } else { [char]0 }
        if ($c -eq '/' -and $next -eq '/') {
            while ($i -lt $Text.Length -and $Text[$i] -ne "`n") { [void]$code.Append(' '); $i++ }
            continue
        }
        if ($c -eq '/' -and $next -eq '*') {
            $end = $Text.IndexOf('*/', $i + 2)
            if ($end -lt 0) { $end = $Text.Length - 2 }
            for ($k = $i; $k -lt $end + 2 -and $k -lt $Text.Length; $k++) {
                if ($Text[$k] -eq "`n") { [void]$code.Append("`n"); $line++ } else { [void]$code.Append(' ') }
            }
            $i = $end + 2
            continue
        }
        if ($c -eq '"' -and $i + 2 -lt $Text.Length -and $Text[$i + 1] -eq '"' -and $Text[$i + 2] -eq '"') {
            # Text block: kept as code, not inspected as a path literal.
            $end = $Text.IndexOf('"""', $i + 3)
            if ($end -lt 0) { $end = $Text.Length - 3 }
            for ($k = $i; $k -lt $end + 3 -and $k -lt $Text.Length; $k++) {
                [void]$code.Append($Text[$k]); if ($Text[$k] -eq "`n") { $line++ }
            }
            $i = $end + 3
            continue
        }
        if ($c -eq '"' -or $c -eq "'") {
            $quote = $c
            $start = $i
            $value = [Text.StringBuilder]::new()
            [void]$code.Append($c); $i++
            while ($i -lt $Text.Length -and $Text[$i] -ne $quote -and $Text[$i] -ne "`n") {
                if ($Text[$i] -eq '\' -and $i + 1 -lt $Text.Length) {
                    [void]$value.Append($Text[$i]).Append($Text[$i + 1])
                    [void]$code.Append($Text[$i]).Append($Text[$i + 1]); $i += 2; continue
                }
                [void]$value.Append($Text[$i]); [void]$code.Append($Text[$i]); $i++
            }
            if ($i -lt $Text.Length -and $Text[$i] -eq $quote) { [void]$code.Append($quote); $i++ }
            if ($quote -eq '"') {
                $literals.Add([pscustomobject]@{ value = $value.ToString(); offset = $start; line = $line })
            }
            continue
        }
        if ($c -eq "`n") { $line++ }
        [void]$code.Append($c)
        $i++
    }
    return [pscustomobject]@{ code = $code.ToString(); literals = $literals.ToArray() }
}

function Get-VerificationInputLocalityReport {
    param([Parameter(Mandatory)] [string]$Root)
    $repository = [IO.Path]::GetFullPath($Root)
    $findings = [Collections.Generic.List[object]]::new()
    $sourceRoot = Join-Path $repository 'source'
    $registryPath = Join-Path $repository 'geocedg/specs/operations/verification-registry.json'
    if (-not (Test-Path -LiteralPath $sourceRoot -PathType Container)) {
        throw 'The source tree is missing.'
    }
    if (-not (Test-Path -LiteralPath $registryPath -PathType Leaf)) {
        throw 'The verification registry is missing.'
    }
    $strict = [Text.UTF8Encoding]::new($false, $true)
    $sources = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Filter '*.java' |
            Where-Object { $_.FullName.Replace('\', '/') -match '/src/test/(?:[^/]+/)*org/geocedg/' } |
            Sort-Object FullName)
    $property = [regex]'System\s*\.\s*getProperty\s*\(\s*"(?:[^"\\\n]|\\.)*"\s*,\s*"'
    foreach ($file in $sources) {
        $relative = [IO.Path]::GetRelativePath($repository, $file.FullName).Replace('\', '/')
        $text = [IO.File]::ReadAllText($file.FullName, $strict)
        if ($text.IndexOf('artifacts', [StringComparison]::Ordinal) -lt 0 -and
            $text.IndexOf('getProperty', [StringComparison]::Ordinal) -lt 0) { continue }
        $view = Get-JavaCodeView $text
        foreach ($literal in $view.literals) {
            if ($script:ArtifactsPrefix.IsMatch($literal.value)) {
                $findings.Add([ordered]@{ rule = 'ARTIFACTS_PATH_LITERAL'; path = $relative
                        line = $literal.line; value = $literal.value })
            }
        }
        foreach ($match in $property.Matches($view.code)) {
            $offset = $match.Index + $match.Length - 1
            $literal = @($view.literals | Where-Object { $_.offset -eq $offset })
            if ($literal.Count -eq 1 -and $script:ExternalLocation.IsMatch($literal[0].value) -and
                -not $script:ArtifactsPrefix.IsMatch($literal[0].value)) {
                $findings.Add([ordered]@{ rule = 'EXTERNAL_DEFAULT_INPUT'; path = $relative
                        line = $literal[0].line; value = $literal[0].value })
            }
        }
    }
    $registry = [IO.File]::ReadAllText($registryPath, $strict) | ConvertFrom-Json -Depth 100
    foreach ($node in @($registry.nodes)) {
        $values = @()
        foreach ($name in 'argv', 'impact_paths') {
            if ($node.PSObject.Properties.Name -contains $name) { $values += @($node.$name) }
        }
        foreach ($value in $values) {
            $text = ([string]$value).Replace('{repository_root}/', '')
            if ($script:ExternalLocation.IsMatch($text)) {
                $findings.Add([ordered]@{ rule = 'REGISTRY_EXTERNAL_PATH'
                        path = 'geocedg/specs/operations/verification-registry.json'
                        line = $null; value = "$($node.check_id): $value" })
            }
        }
    }
    return [ordered]@{
        outcome = if ($findings.Count -eq 0) { 'CONTRACT_SATISFIED' } else { 'CONTRACT_VIOLATED' }
        cause = if ($findings.Count -eq 0) { $null } else {
            "$($findings.Count) verification input reference(s) outside the repository." }
        scanned_test_sources = $sources.Count
        registry_nodes = @($registry.nodes).Count
        findings = [object[]]$findings.ToArray()
    }
}

$result = [ordered]@{
    contract_class = 'SAFETY'
    outcome = 'EVIDENCE_UNTRUSTED'
    cause = $null
    report = $null
}
try {
    $report = Get-VerificationInputLocalityReport -Root $RepositoryRoot
    $result.outcome = [string]$report.outcome
    $result.cause = $report.cause
    $result.report = $report
} catch {
    $result.cause = $_.Exception.Message
}
$full = [IO.Path]::GetFullPath($ResultPath)
[void][IO.Directory]::CreateDirectory((Split-Path -Parent $full))
[IO.File]::WriteAllText($full, ((ConvertTo-Json $result -Depth 50).Replace("`r`n", "`n") + "`n"),
    [Text.UTF8Encoding]::new($false))
if ($result.outcome -ceq 'CONTRACT_SATISFIED') { exit 0 }
if ($result.outcome -ceq 'CONTRACT_VIOLATED') { exit 2 }
exit 3
