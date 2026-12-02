#requires -Version 7.2
[CmdletBinding()]
param(
    [Parameter(Mandatory)] [string]$RepositoryRoot,
    [Parameter(Mandatory)] [string]$ResultPath
)

# STATIC acceptance leaf static.upstream-boundary (GeoCeDG 1.2.4, author decision D-C6): the
# exact pinned baseline, the availability of its objects, the effective added/modified/deleted
# differences inside the upstream boundary, missing and spurious register entries, change kinds
# and the validity of the register against its schema. A shallow history or a missing baseline
# object yields EVIDENCE_UNTRUSTED, never an acceptance.
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$result = [ordered]@{
    contract_class = 'SAFETY'
    outcome = 'EVIDENCE_UNTRUSTED'
    cause = $null
    report = $null
}
try {
    . (Join-Path $PSScriptRoot '../upstream-boundary.ps1')
    $report = Get-GeoCeDGUpstreamBoundaryReport -RepositoryRoot ([IO.Path]::GetFullPath(
        $RepositoryRoot))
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
