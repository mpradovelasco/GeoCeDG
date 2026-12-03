#requires -Version 7.2
[CmdletBinding()]
param()

# Focused contract of the STATIC acceptance leaf static.verification-input-locality
# (tools/agent/checks/verification-input-locality.ps1), GeoCeDG 1.2.4 author rule of 2026-12-03
# on self-contained verification inputs: artifacts/ path literals and external System.getProperty
# defaults in GeoCeDG test sources, external registry paths, values and comments that are not
# inputs, upstream sources out of scope, and untrusted evidence for a missing registry or an
# undecodable source. Every case runs the real check script against throwaway trees under this
# run's TEMP root, plus the repository itself.
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$repository = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$checkPath = Join-Path $repository 'tools/agent/checks/verification-input-locality.ps1'
$runToken = 'verification-input-locality-tests-' + [Guid]::NewGuid().ToString('N')
$tempBase = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd('\', '/')
$fixtureRoot = Join-Path $tempBase $runToken
$failures = [Collections.Generic.List[string]]::new()
$script:Cases = 0
$script:Assertions = 0
$testSource = 'source/desktop/desktop/src/test/java/org/geocedg/desktop/FixtureTest.java'

function Assert-Case {
    param([bool]$Condition, [string]$Message)
    $script:Assertions++
    if (-not $Condition) { throw "TEST FAILURE: $Message" }
}
function Write-FixtureText {
    param([string]$Root, [string]$Path, [string]$Text)
    $absolute = Join-Path $Root $Path
    [void][IO.Directory]::CreateDirectory((Split-Path -Parent $absolute))
    [IO.File]::WriteAllText($absolute, $Text, [Text.UTF8Encoding]::new($false))
}
function Write-Registry {
    param([string]$Root, [string[]]$ImpactPaths = @('source'), [string[]]$Argv = @('-File',
            '{repository_root}/tools/agent/checks/fixture.ps1'))
    $registry = [ordered]@{
        schema_version = 2
        nodes = @([ordered]@{ check_id = 'fixture.node'; argv = $Argv; impact_paths = $ImpactPaths })
    }
    Write-FixtureText $Root 'geocedg/specs/operations/verification-registry.json' `
        ((ConvertTo-Json $registry -Depth 10).Replace("`r`n", "`n") + "`n")
}
function New-Fixture {
    param([string]$Name, [string]$Source)
    $root = Join-Path $fixtureRoot $Name
    Write-Registry $root
    if ($null -ne $Source) { Write-FixtureText $root $testSource $Source }
    return $root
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
function Get-Findings {
    param([object]$Result)
    if ($null -eq $Result.report) { return @() }
    return @($Result.report.findings | ForEach-Object { "$($_.rule) $($_.line) $($_.value)" })
}
function Invoke-Case {
    param([string]$Name, [scriptblock]$Body)
    $script:Cases++
    try { & $Body }
    catch { $failures.Add("${Name}: $($_.Exception.Message)") }
}

try {
    [void][IO.Directory]::CreateDirectory($fixtureRoot)
    Invoke-Case 'the repository satisfies the contract' {
        $run = Invoke-Check $repository 'repository'
        Assert-Case ($run.ExitCode -eq 0 -and $run.Result.outcome -ceq 'CONTRACT_SATISFIED') `
            "Repository: $($run.Result.outcome) $((Get-Findings $run.Result) -join '; ')"
        Assert-Case ($run.Result.report.scanned_test_sources -gt 0) 'No test source was scanned.'
    }
    Invoke-Case 'values, comments, text blocks and repository defaults are not inputs' {
        $source = @'
class FixtureTest {
	// Path.of(System.getProperty("k", "C:/Temp/commented.cedg")) and "artifacts/commented"
	/* System.getProperty("k",
	   "C:/Temp/block.cedg") "artifacts/block" */
	String document = new java.io.File("C:/work/MyConstruction.cedg").getName();
	String[] launch = {"--language=en", "C:\\m\\model.ggb", "C:\\Users\\a\\drawing.cedg"};
	String model = System.getProperty("geocedg.fixture", "models/regression/x/original/x.cedg");
	String other = System.getProperty("user.dir");
	char quote = '"';
	String block = """
		artifacts/inside-a-text-block
		""";
}
'@
        $run = Invoke-Check (New-Fixture 'clean' $source) 'clean'
        Assert-Case ($run.ExitCode -eq 0 -and $run.Result.outcome -ceq 'CONTRACT_SATISFIED') `
            "Clean: $($run.Result.outcome) $((Get-Findings $run.Result) -join '; ')"
    }
    Invoke-Case 'an external property default is rejected across lines' {
        $source = "class FixtureTest {`n`tjava.nio.file.Path p = java.nio.file.Path.of(System.getProperty(" +
            "`"geocedg.fixture`",`n`t`t`t`"C:/Temp/InterCilConoObliqueFinal.cedg`"));`n}`n"
        $run = Invoke-Check (New-Fixture 'temp-default' $source) 'temp-default'
        $found = @(Get-Findings $run.Result)
        Assert-Case ($run.ExitCode -eq 2 -and $run.Result.outcome -ceq 'CONTRACT_VIOLATED' -and
            $found.Count -eq 1 -and
            $found[0] -ceq 'EXTERNAL_DEFAULT_INPUT 3 C:/Temp/InterCilConoObliqueFinal.cedg') `
            "Temp default: $($found -join '; ')"
    }
    Invoke-Case 'temporary, personal, UNC and artifacts defaults are rejected' {
        $source = @'
class FixtureTest {
	String a = System.getProperty("a", "%TEMP%\\model.cedg");
	String b = System.getProperty("b", "/tmp/model.cedg");
	String c = System.getProperty("c", "~/models/model.cedg");
	String d = System.getProperty("d", "\\\\server\\share\\model.cedg");
	String e = System.getProperty("e", "D:\\author\\model.cedg");
}
'@
        $run = Invoke-Check (New-Fixture 'external-defaults' $source) 'external-defaults'
        $rules = @($run.Result.report.findings | ForEach-Object { "$($_.rule):$($_.line)" })
        Assert-Case ($run.ExitCode -eq 2 -and ($rules -join ',') -ceq
            'EXTERNAL_DEFAULT_INPUT:2,EXTERNAL_DEFAULT_INPUT:3,EXTERNAL_DEFAULT_INPUT:4,EXTERNAL_DEFAULT_INPUT:5,EXTERNAL_DEFAULT_INPUT:6') `
            "External defaults: $($rules -join ',')"
    }
    Invoke-Case 'an artifacts path literal is rejected' {
        $source = "class FixtureTest {`n`tstatic final String INPUT =`n`t`t`"artifacts/smoke-test-g9u1/Revision3.cedg`";`n" +
            "`tString d = System.getProperty(`"k`", `"artifacts/x.cedg`");`n}`n"
        $run = Invoke-Check (New-Fixture 'artifacts' $source) 'artifacts'
        $found = @(Get-Findings $run.Result)
        Assert-Case ($run.ExitCode -eq 2 -and ($found -join '|') -ceq
            'ARTIFACTS_PATH_LITERAL 3 artifacts/smoke-test-g9u1/Revision3.cedg|ARTIFACTS_PATH_LITERAL 4 artifacts/x.cedg') `
            "Artifacts literal: $($found -join '; ')"
    }
    Invoke-Case 'upstream test sources are outside the scope' {
        $root = New-Fixture 'upstream' $null
        Write-FixtureText $root 'source/shared/common-jre/src/test/java/org/geogebra/common/UpstreamTest.java' `
            "class UpstreamTest { String m = System.getProperty(`"k`", `"C:/Temp/manual`"); String a = `"artifacts/x`"; }`n"
        $run = Invoke-Check $root 'upstream'
        Assert-Case ($run.ExitCode -eq 0 -and $run.Result.outcome -ceq 'CONTRACT_SATISFIED') `
            "Upstream: $($run.Result.outcome) $((Get-Findings $run.Result) -join '; ')"
    }
    Invoke-Case 'external registry paths are rejected' {
        $root = New-Fixture 'registry' "class FixtureTest {}`n"
        Write-Registry $root -ImpactPaths @('source', 'artifacts/smoke-test-g9u1/Revision3.cedg') `
            -Argv @('-File', '{repository_root}/tools/agent/checks/fixture.ps1', 'C:\tools\probe.exe')
        $run = Invoke-Check $root 'registry'
        $rules = @($run.Result.report.findings | ForEach-Object { $_.rule })
        Assert-Case ($run.ExitCode -eq 2 -and $rules.Count -eq 2 -and
            @($rules | Where-Object { $_ -ceq 'REGISTRY_EXTERNAL_PATH' }).Count -eq 2) `
            "Registry: $((Get-Findings $run.Result) -join '; ')"
    }
    Invoke-Case 'a missing registry is untrusted' {
        $root = New-Fixture 'no-registry' "class FixtureTest {}`n"
        Remove-Item -LiteralPath (Join-Path $root 'geocedg/specs/operations/verification-registry.json')
        $run = Invoke-Check $root 'no-registry'
        Assert-Case ($run.ExitCode -eq 3 -and $run.Result.outcome -ceq 'EVIDENCE_UNTRUSTED' -and
            $run.Result.cause -match 'registry') "No registry: $($run.Result.cause)"
    }
    Invoke-Case 'an undecodable test source is untrusted' {
        $root = New-Fixture 'invalid-utf8' $null
        $absolute = Join-Path $root $testSource
        [void][IO.Directory]::CreateDirectory((Split-Path -Parent $absolute))
        [IO.File]::WriteAllBytes($absolute, [byte[]](0x63, 0x6C, 0x61, 0x73, 0x73, 0x20, 0xFF, 0xFE,
                0x20, 0x61, 0x72, 0x74, 0x69, 0x66, 0x61, 0x63, 0x74, 0x73))
        $run = Invoke-Check $root 'invalid-utf8'
        Assert-Case ($run.ExitCode -eq 3 -and $run.Result.outcome -ceq 'EVIDENCE_UNTRUSTED') `
            "Invalid UTF-8: $($run.Result.outcome) $($run.Result.cause)"
    }
} catch {
    $failures.Add("fixture harness: $($_.Exception.Message)")
} finally {
    $resolved = [IO.Path]::GetFullPath($fixtureRoot)
    if ((Test-Path -LiteralPath $resolved) -and
            [IO.Path]::GetFileName($resolved).StartsWith('verification-input-locality-tests-',
                [StringComparison]::Ordinal) -and
            $resolved.StartsWith($tempBase, [StringComparison]::OrdinalIgnoreCase)) {
        Get-ChildItem -LiteralPath $resolved -Recurse -Force -File |
            ForEach-Object { $_.Attributes = [IO.FileAttributes]::Normal }
        Remove-Item -LiteralPath $resolved -Recurse -Force
    }
}

if ($failures.Count -gt 0) {
    Write-Error ('verification-input-locality.Tests failed: ' + ($failures -join ' | ')) -ErrorAction Continue
    exit 1
}
Write-Host "verification-input-locality.Tests: $script:Cases cases, $script:Assertions assertions, 0 failures"
exit 0
