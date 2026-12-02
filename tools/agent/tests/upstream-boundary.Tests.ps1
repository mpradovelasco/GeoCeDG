#requires -Version 7.2
[CmdletBinding()]
param()

# Focused contract of the STATIC acceptance leaf static.upstream-boundary
# (tools/agent/checks/upstream-boundary.ps1 over tools/agent/upstream-boundary.ps1),
# GeoCeDG 1.2.4 author decision D-C6: exact baseline, object availability, effective
# added/modified/deleted differences, missing and spurious entries, change kinds, root Gradle
# paths, schema validity, and untrusted evidence for shallow or incomplete histories. Every case
# runs the real check script against throwaway Git repositories under this run's TEMP root.
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$repository = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$checkPath = Join-Path $repository 'tools/agent/checks/upstream-boundary.ps1'
$schemaSource = Join-Path $repository 'geocedg/specs/operations/upstream-modifications.schema.json'
$runToken = 'upstream-boundary-tests-' + [Guid]::NewGuid().ToString('N')
$tempBase = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd('\', '/')
$fixtureRoot = Join-Path $tempBase $runToken
$failures = [Collections.Generic.List[string]]::new()
$script:Cases = 0
$script:Assertions = 0

function Assert-Case {
    param([bool]$Condition, [string]$Message)
    $script:Assertions++
    if (-not $Condition) { throw "TEST FAILURE: $Message" }
}
function Invoke-FixtureGit {
    param([string]$Root, [string[]]$Arguments)
    $output = & git -C $Root @Arguments 2>&1
    if ($LASTEXITCODE -ne 0) { throw "git $($Arguments -join ' ') failed: $($output -join ' ')" }
    return (($output | ForEach-Object { [string]$_ }) -join "`n").Trim()
}
function Write-FixtureText {
    param([string]$Root, [string]$Path, [string]$Text)
    $absolute = Join-Path $Root $Path
    [void][IO.Directory]::CreateDirectory((Split-Path -Parent $absolute))
    [IO.File]::WriteAllText($absolute, $Text, [Text.UTF8Encoding]::new($false))
}
function Write-Register {
    param([string]$Root, [string]$Baseline, [object[]]$Entries)
    $register = [ordered]@{
        '$schema' = '../../geocedg/specs/operations/upstream-modifications.schema.json'
        schema_version = 1
        baseline_sha = $Baseline
        modifications = @($Entries | ForEach-Object {
                [ordered]@{
                    path = $_[0]
                    change = $_[1]
                    purpose = 'Fixture modification.'
                    authority = 'geocedg/specs/operations/upstream-modifications.schema.json'
                }
            })
    }
    Write-FixtureText $Root 'docs/upstream/modified-files.yml' `
        ((ConvertTo-Json $register -Depth 10).Replace("`r`n", "`n") + "`n")
}
function Write-Pins {
    param([string]$Root, [string]$Baseline)
    Write-FixtureText $Root 'docs/upstream/BASELINE_COMMIT.txt' "$Baseline`n"
    Write-FixtureText $Root 'UPSTREAM.md' ("| Field | Value |`n| --- | --- |`n" +
        "| Upstream commit | ``$Baseline`` |`n| GeoGebra version | ``5.2-fixture`` |`n")
}
function Invoke-Check {
    param([string]$Root, [string]$Name)
    $resultPath = Join-Path $fixtureRoot "$Name.json"
    & pwsh -NoLogo -NoProfile -File $checkPath -RepositoryRoot $Root -ResultPath $resultPath |
        Out-Null
    $exitCode = $LASTEXITCODE
    $result = Get-Content -Raw -LiteralPath $resultPath | ConvertFrom-Json -Depth 50
    Assert-Case ($result.contract_class -ceq 'SAFETY') "$Name reported another contract class."
    return [pscustomobject]@{ ExitCode = $exitCode; Result = $result }
}
function Get-ViolationKinds {
    param([object]$Result)
    if ($null -eq $Result.report) { return @() }
    return @($Result.report.violations | ForEach-Object { "$($_.kind) $($_.path)" })
}
function Invoke-Case {
    param([string]$Name, [scriptblock]$Body)
    $script:Cases++
    try { & $Body }
    catch { $failures.Add("${Name}: $($_.Exception.Message)") }
}

try {
    [void][IO.Directory]::CreateDirectory($fixtureRoot)
    $upstream = Join-Path $fixtureRoot 'repository'
    [void][IO.Directory]::CreateDirectory($upstream)
    [void](Invoke-FixtureGit $upstream @('init', '-q', '-b', 'fixture'))
    [void](Invoke-FixtureGit $upstream @('config', 'user.name', 'GeoCeDG boundary test'))
    [void](Invoke-FixtureGit $upstream @('config', 'user.email', 'boundary-test@invalid.local'))
    [void](Invoke-FixtureGit $upstream @('config', 'core.autocrlf', 'false'))
    foreach ($name in @('a', 'b', 'c')) {
        Write-FixtureText $upstream "source/shared/$name.txt" "upstream $name`n"
    }
    Write-FixtureText $upstream 'gradle/libs.versions.toml' "[versions]`n"
    Write-FixtureText $upstream 'build.gradle.kts' "// upstream root build`n"
    Write-FixtureText $upstream 'settings.gradle.kts' "// upstream settings`n"
    Write-FixtureText $upstream 'README.md' "# Upstream`n"
    Write-FixtureText $upstream '.gitignore' "**/build/`n"
    [void](Invoke-FixtureGit $upstream @('add', '.'))
    [void](Invoke-FixtureGit $upstream @('commit', '-q', '-m', 'upstream baseline'))
    $baseline = Invoke-FixtureGit $upstream @('rev-parse', 'HEAD')

    Write-FixtureText $upstream 'source/shared/a.txt' "upstream a`nGeoCeDG change`n"
    Write-FixtureText $upstream 'source/shared/new.txt' "GeoCeDG addition`n"
    [void](Invoke-FixtureGit $upstream @('rm', '-q', 'source/shared/c.txt'))
    Write-FixtureText $upstream 'build.gradle.kts' "// upstream root build`n// GeoCeDG`n"
    Write-FixtureText $upstream 'README.md' "# GeoCeDG`n"
    Write-Pins $upstream $baseline
    [void][IO.Directory]::CreateDirectory((Join-Path $upstream 'geocedg/specs/operations'))
    Copy-Item -LiteralPath $schemaSource -Destination (Join-Path $upstream `
        'geocedg/specs/operations/upstream-modifications.schema.json')
    $complete = @(
        , @('source/shared/a.txt', 'modified')
        , @('source/shared/new.txt', 'added')
        , @('source/shared/c.txt', 'deleted')
        , @('build.gradle.kts', 'modified'))
    Write-Register $upstream $baseline $complete
    [void](Invoke-FixtureGit $upstream @('add', '.'))
    [void](Invoke-FixtureGit $upstream @('commit', '-q', '-m', 'GeoCeDG state'))
    $registerPath = 'docs/upstream/modified-files.yml'

    Invoke-Case 'complete register with an addition, a modification, a deletion and a root Gradle file' {
        $run = Invoke-Check $upstream 'complete'
        Assert-Case ($run.ExitCode -eq 0 -and $run.Result.outcome -ceq 'CONTRACT_SATISFIED') `
            "Complete register was not accepted: $($run.Result.cause)"
        Assert-Case ($run.Result.report.registered.added -eq 1 -and
            $run.Result.report.registered.modified -eq 2 -and
            $run.Result.report.registered.deleted -eq 1 -and
            $run.Result.report.differences.deleted -eq 1 -and
            $run.Result.report.schema_valid -and
            -not $run.Result.report.checkout.shallow -and
            $run.Result.report.checkout.baseline_object_available -and
            $run.Result.report.checkout.baseline_is_ancestor) 'Accepted report is incomplete.'
    }
    Invoke-Case 'an unregistered addition and an unregistered deletion are spurious differences' {
        Write-Register $upstream $baseline @($complete[0], $complete[3])
        $run = Invoke-Check $upstream 'unregistered'
        $kinds = Get-ViolationKinds $run.Result
        Assert-Case ($run.ExitCode -eq 2 -and $run.Result.outcome -ceq 'CONTRACT_VIOLATED') `
            'Unregistered differences were accepted.'
        Assert-Case ('UNREGISTERED_CHANGE source/shared/new.txt' -in $kinds -and
            'UNREGISTERED_CHANGE source/shared/c.txt' -in $kinds) "Unexpected findings: $kinds"
        [void](Invoke-FixtureGit $upstream @('restore', '--', $registerPath))
    }
    Invoke-Case 'a registered file identical to the baseline is a missing difference' {
        Write-Register $upstream $baseline ($complete + , @('source/shared/b.txt', 'modified'))
        $run = Invoke-Check $upstream 'missing'
        Assert-Case ($run.ExitCode -eq 2 -and 'MISSING_DIFFERENCE source/shared/b.txt' -in
            (Get-ViolationKinds $run.Result)) 'Unchanged registered file was accepted.'
        [void](Invoke-FixtureGit $upstream @('restore', '--', $registerPath))
    }
    Invoke-Case 'a deletion registered as a modification has the wrong change kind' {
        Write-Register $upstream $baseline @($complete[0], $complete[1],
            @('source/shared/c.txt', 'modified'), $complete[3])
        $run = Invoke-Check $upstream 'kind'
        Assert-Case ($run.ExitCode -eq 2 -and 'CHANGE_KIND_MISMATCH source/shared/c.txt' -in
            (Get-ViolationKinds $run.Result)) 'Wrong change kind was accepted.'
        [void](Invoke-FixtureGit $upstream @('restore', '--', $registerPath))
    }
    Invoke-Case 'paths outside the boundary and unknown change kinds fail the schema' {
        Write-Register $upstream $baseline ($complete + , @('docs/notes.md', 'added') +
            , @('source/shared/b.txt', 'renamed'))
        $run = Invoke-Check $upstream 'schema'
        $kinds = Get-ViolationKinds $run.Result
        Assert-Case ($run.ExitCode -eq 2 -and -not $run.Result.report.schema_valid -and
            "SCHEMA_INVALID $registerPath" -in $kinds -and
            'OUTSIDE_BOUNDARY docs/notes.md' -in $kinds -and
            'UNSUPPORTED_CHANGE source/shared/b.txt' -in $kinds) "Unexpected findings: $kinds"
        [void](Invoke-FixtureGit $upstream @('restore', '--', $registerPath))
    }
    Invoke-Case 'uncommitted and untracked boundary changes count; generated directories do not' {
        Write-FixtureText $upstream 'source/shared/b.txt' "upstream b`nuncommitted`n"
        Write-FixtureText $upstream 'source/shared/untracked.txt' "untracked`n"
        Write-FixtureText $upstream 'source/shared/build/generated.txt' "generated`n"
        $run = Invoke-Check $upstream 'worktree'
        $kinds = Get-ViolationKinds $run.Result
        Assert-Case ($run.ExitCode -eq 2 -and
            'UNREGISTERED_CHANGE source/shared/b.txt' -in $kinds -and
            'UNREGISTERED_CHANGE source/shared/untracked.txt' -in $kinds -and
            @($kinds | Where-Object { $_ -like '*build/generated.txt' }).Count -eq 0) `
            "Unexpected findings: $kinds"
        [void](Invoke-FixtureGit $upstream @('restore', '--', 'source/shared/b.txt'))
        Remove-Item -LiteralPath (Join-Path $upstream 'source/shared/untracked.txt') -Force
        Remove-Item -LiteralPath (Join-Path $upstream 'source/shared/build') -Recurse -Force
    }
    Invoke-Case 'the pin, the register and UPSTREAM.md must name the same baseline' {
        Write-FixtureText $upstream 'UPSTREAM.md' ("| Upstream commit | ``" + ('0' * 40) + "`` |`n")
        $run = Invoke-Check $upstream 'pins'
        Assert-Case ($run.ExitCode -eq 2 -and 'BASELINE_MISMATCH UPSTREAM.md' -in
            (Get-ViolationKinds $run.Result)) 'Inconsistent upstream commit was accepted.'
        [void](Invoke-FixtureGit $upstream @('restore', '--', 'UPSTREAM.md'))
    }
    Invoke-Case 'a baseline outside the history is a violation' {
        $dangling = Invoke-FixtureGit $upstream @('commit-tree', "$baseline^{tree}", '-m', 'dangling')
        Write-Pins $upstream $dangling
        Write-Register $upstream $dangling $complete
        $run = Invoke-Check $upstream 'dangling'
        Assert-Case ($run.ExitCode -eq 2 -and
            "BASELINE_NOT_IN_HISTORY docs/upstream/BASELINE_COMMIT.txt" -in
            (Get-ViolationKinds $run.Result)) 'A baseline outside the history was accepted.'
        [void](Invoke-FixtureGit $upstream @('restore', '--', 'UPSTREAM.md',
            'docs/upstream/BASELINE_COMMIT.txt', $registerPath))
    }
    Invoke-Case 'an absent baseline object is untrusted evidence, never an acceptance' {
        $absent = 'f' * 40
        Write-Pins $upstream $absent
        Write-Register $upstream $absent $complete
        $run = Invoke-Check $upstream 'absent-object'
        Assert-Case ($run.ExitCode -eq 3 -and $run.Result.outcome -ceq 'EVIDENCE_UNTRUSTED' -and
            $run.Result.cause -match 'not available') "Absent baseline object: $($run.Result.cause)"
        [void](Invoke-FixtureGit $upstream @('restore', '--', 'UPSTREAM.md',
            'docs/upstream/BASELINE_COMMIT.txt', $registerPath))
    }
    Invoke-Case 'a shallow history is untrusted evidence, never an acceptance' {
        $shallow = Join-Path $fixtureRoot 'shallow'
        $uri = [Uri]::new($upstream).AbsoluteUri
        $output = & git clone -q --depth 1 --branch fixture $uri $shallow 2>&1
        Assert-Case ($LASTEXITCODE -eq 0) "Shallow clone failed: $($output -join ' ')"
        $run = Invoke-Check $shallow 'shallow'
        Assert-Case ($run.ExitCode -eq 3 -and $run.Result.outcome -ceq 'EVIDENCE_UNTRUSTED' -and
            $run.Result.report.checkout.shallow -and $run.Result.cause -match 'Shallow') `
            "Shallow history: $($run.Result.cause)"
    }
    Invoke-Case 'the repository register satisfies the regularized schema' {
        $text = [IO.File]::ReadAllText((Join-Path $repository $registerPath),
            [Text.UTF8Encoding]::new($false, $true))
        Assert-Case ([bool]($text | Test-Json -SchemaFile $schemaSource -ErrorAction Stop)) `
            'The repository register does not satisfy its schema.'
    }
} catch {
    $failures.Add("fixture harness: $($_.Exception.Message)")
} finally {
    $resolved = [IO.Path]::GetFullPath($fixtureRoot)
    if ((Test-Path -LiteralPath $resolved) -and
            [IO.Path]::GetFileName($resolved).StartsWith('upstream-boundary-tests-',
                [StringComparison]::Ordinal) -and
            $resolved.StartsWith($tempBase, [StringComparison]::OrdinalIgnoreCase)) {
        Get-ChildItem -LiteralPath $resolved -Recurse -Force -File |
            ForEach-Object { $_.Attributes = [IO.FileAttributes]::Normal }
        Remove-Item -LiteralPath $resolved -Recurse -Force
    }
}

if ($failures.Count -gt 0) {
    Write-Error ('upstream-boundary.Tests failed: ' + ($failures -join ' | ')) -ErrorAction Continue
    exit 1
}
Write-Host "upstream-boundary.Tests: $script:Cases cases, $script:Assertions assertions, 0 failures"
exit 0
