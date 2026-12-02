[CmdletBinding()]
param(
    [string]$RepositoryRoot = (Resolve-Path -LiteralPath (
        Join-Path $PSScriptRoot "..\..\..")).Path
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function Assert-TestCondition {
    param(
        [Parameter(Mandatory)] [bool]$Condition,
        [Parameter(Mandatory)] [string]$Message
    )
    if (-not $Condition) {
        throw "TEST FAILURE: $Message"
    }
}

function Write-TestBytes {
    param(
        [Parameter(Mandatory)] [string]$Root,
        [Parameter(Mandatory)] [string]$Path,
        [Parameter(Mandatory)] [AllowEmptyCollection()] [byte[]]$Bytes
    )
    $absolute = Join-Path $Root $Path.Replace(
        "/", [IO.Path]::DirectorySeparatorChar)
    [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($absolute)) |
        Out-Null
    [IO.File]::WriteAllBytes($absolute, $Bytes)
}

function Write-TestText {
    param(
        [Parameter(Mandatory)] [string]$Root,
        [Parameter(Mandatory)] [string]$Path,
        [Parameter(Mandatory)] [AllowEmptyString()] [string]$Text
    )
    Write-TestBytes -Root $Root -Path $Path `
        -Bytes ([Text.UTF8Encoding]::new($false).GetBytes($Text))
}

function Copy-TestFile {
    param(
        [Parameter(Mandatory)] [string]$Source,
        [Parameter(Mandatory)] [string]$Root,
        [Parameter(Mandatory)] [string]$Path
    )
    Write-TestBytes -Root $Root -Path $Path `
        -Bytes ([IO.File]::ReadAllBytes($Source))
}

function Invoke-TestGit {
    param(
        [Parameter(Mandatory)] [string]$Root,
        [Parameter(Mandatory)] [string[]]$Arguments
    )
    $output = & git -C $Root @Arguments 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "git $($Arguments -join ' ') failed: $($output -join [Environment]::NewLine)"
    }
    return ($output -join "`n").Trim()
}

function Assert-ExpectedFailure {
    param(
        [Parameter(Mandatory)] [scriptblock]$Action,
        [Parameter(Mandatory)] [string]$Pattern,
        [Parameter(Mandatory)] [string]$Name
    )
    try {
        & $Action
    } catch {
        Assert-TestCondition -Condition (
            $_.Exception.Message -match $Pattern) `
            -Message "$Name failed for the wrong reason: $($_.Exception.Message)"
        return
    }
    throw "TEST FAILURE: $Name unexpectedly succeeded."
}

function Get-TestSha256 {
    param([Parameter(Mandatory)] [string]$Path)
    return (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant()
}

function Invoke-IndependentVerifier {
    param(
        [Parameter(Mandatory)] [string]$Root,
        [Parameter(Mandatory)] [string]$BundleDirectory,
        [switch]$ExpectFailure
    )
    $script = Join-Path $Root "tools\knowledge\verify-knowledge-bundle.ps1"
    $output = & pwsh -NoLogo -NoProfile -File $script `
        -RepositoryRoot $Root -BundleDirectory $BundleDirectory 2>&1
    $exitCode = $LASTEXITCODE
    if ($ExpectFailure) {
        Assert-TestCondition -Condition ($exitCode -ne 0) `
            -Message "Independent verifier accepted an invalid/stale bundle."
    } else {
        Assert-TestCondition -Condition ($exitCode -eq 0) `
            -Message ("Independent verifier failed: " +
                ($output -join [Environment]::NewLine))
    }
}

$sourceRoot = [IO.Path]::GetFullPath($RepositoryRoot)
$temporaryBase = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd(
    [IO.Path]::DirectorySeparatorChar) + [IO.Path]::DirectorySeparatorChar
$testRoot = Join-Path $temporaryBase (
    "geocedg-g9o1-tests-" + [Guid]::NewGuid().ToString("N"))

try {
    [IO.Directory]::CreateDirectory($testRoot) | Out-Null
    [void](Invoke-TestGit -Root $testRoot -Arguments @("init", "-b", "fixture"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "config", "user.name", "GeoCeDG G9O1 Test"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "config", "user.email", "g9o1-test@invalid.local"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "config", "core.autocrlf", "false"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "remote", "add", "origin", "https://example.invalid/geocedg.git"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "remote", "add", "upstream", "https://example.invalid/upstream.git"))

    Write-TestText -Root $testRoot -Path ".gitignore" `
        -Text "artifacts/**`n"
    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Upstream.java" `
        -Text "package org.example;`npublic class Upstream {}`n"
    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Reference.java" `
        -Text "package org.example;`npublic class Reference {}`n"
    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Unregistered.java" `
        -Text "package org.example;`npublic class Unregistered {}`n"
    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Removed.java" `
        -Text "package org.example;`npublic class Removed {}`n"
    Write-TestBytes -Root $testRoot `
        -Path "docs/references/cedg/restricted.pdf" `
        -Bytes ([byte[]](0x25, 0x50, 0x44, 0x46, 0x2d, 0x31, 0x2e, 0x34))
    Write-TestBytes -Root $testRoot `
        -Path "source/shared/common/src/test/resources/org/geocedg/native.cedg" `
        -Bytes ([byte[]](0x50, 0x4B, 0x03, 0x04, 0x00, 0xFF))
    Write-TestText -Root $testRoot -Path "module/build/generated.txt" `
        -Text "generated`n"
    Write-TestText -Root $testRoot -Path "docs/excluded-by-profile.md" `
        -Text "# Declaratively excluded`n"
    # GeoCeDG 1.2.4 (D-C1): a console capture in the ANSI code page (windows-1252), the
    # shape of the real hash-only evidence, introduced by this baseline commit.
    $consoleCapture = [Collections.Generic.List[byte]]::new()
    $consoleCapture.AddRange([Text.Encoding]::ASCII.GetBytes(
            "Illegal argument: Number "))
    $consoleCapture.AddRange([byte[]](0xA5, 0xA6, 0xA7, 0xA8, 0xA9, 0xAA))
    $consoleCapture.AddRange([Text.Encoding]::ASCII.GetBytes("_{1}`n"))
    $hashOnlyPath = "geocedg/validation/fixture-console.out.txt"
    Write-TestBytes -Root $testRoot -Path $hashOnlyPath `
        -Bytes $consoleCapture.ToArray()
    [void](Invoke-TestGit -Root $testRoot -Arguments @("add", "."))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "add", "-f", "module/build/generated.txt"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "fixture upstream baseline"))
    $baseline = Invoke-TestGit -Root $testRoot -Arguments @(
        "rev-parse", "HEAD")

    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Added.java" `
        -Text "package org.example;`npublic class Added {}`n"
    $bomCrLf = [Collections.Generic.List[byte]]::new()
    $bomCrLf.AddRange([byte[]](0xEF, 0xBB, 0xBF))
    $bomCrLf.AddRange([Text.UTF8Encoding]::new($false).GetBytes(
            "# Fixture authority`r`n`r`nNative text.`r`n"))
    Write-TestBytes -Root $testRoot -Path "AGENTS.md" `
        -Bytes $bomCrLf.ToArray()
    # The backticks are doubled: in a double-quoted string a single backtick is an escape and
    # would drop the code span, leaving a malformed declaration (rejected since 1.2.4, D-C8).
    Write-TestText -Root $testRoot -Path "UPSTREAM.md" -Text @"
| Field | Value |
| --- | --- |
| GeoGebra version | ``5.2-fixture`` |
"@
    Write-TestText -Root $testRoot `
        -Path "docs/upstream/BASELINE_COMMIT.txt" -Text "$baseline`n"
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/fixture-evidence.sha256" `
        -Text (("0" * 64) + "  AGENTS.md`n")
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/fixture-generator.py" `
        -Text "print('fixture')`n"
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/fixture-reference.dxf" `
        -Text "0`nSECTION`n2`nENTITIES`n0`nENDSEC`n0`nEOF`n"
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/fixture-expected.tokens" `
        -Text "token-a`ntoken-b`n"
    $inventory = [ordered]@{
        schema_version = 1
        baseline_sha = $baseline
        modifications = @(
            [ordered]@{
                path = "source/shared/common/src/main/java/org/example/Upstream.java"
                change = "modified"
                purpose = "Fixture upstream modification."
                authority = "geocedg/specs/operations/knowledge-bundles.md"
            },
            [ordered]@{
                path = "source/shared/common/src/main/java/org/example/Added.java"
                change = "added"
                purpose = "Fixture addition in an upstream-owned namespace."
                authority = "geocedg/specs/operations/knowledge-bundles.md"
            },
            [ordered]@{
                path = "source/shared/common/src/main/java/org/example/Removed.java"
                change = "deleted"
                purpose = "Fixture explicit deletion of a baseline file (1.2.4, D-C6)."
                authority = "geocedg/specs/operations/knowledge-bundles.md"
            }
        )
    }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "rm", "-q", "source/shared/common/src/main/java/org/example/Removed.java"))
    Write-TestText -Root $testRoot `
        -Path "docs/upstream/modified-files.yml" `
        -Text (($inventory | ConvertTo-Json -Depth 20).Replace(
                "`r`n", "`n") + "`n")
    Copy-TestFile -Source (Join-Path $sourceRoot `
            "geocedg\specs\operations\knowledge-bundle.schema.json") `
        -Root $testRoot `
        -Path "geocedg/specs/operations/knowledge-bundle.schema.json"
    $fixtureCatalog = Get-Content -Raw -LiteralPath (Join-Path $sourceRoot `
            "tools\knowledge\tests\fixtures\knowledge-bundle-profiles.fixture.json") |
        ConvertFrom-Json -Depth 100
    $fixtureCatalog | Add-Member -NotePropertyName "hash_only" -NotePropertyValue @(
        [ordered]@{
            path = $hashOnlyPath
            declared_encoding = "windows-1252"
            introduced_by_commit = $baseline
            provenance = "Fixture console capture introduced by the fixture baseline commit."
            justification = "Fixture: a Java console line captured in the system ANSI code page."
        })
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/knowledge-bundle-profiles.json" `
        -Text (($fixtureCatalog | ConvertTo-Json -Depth 100).Replace(
                "`r`n", "`n") + "`n")
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/group/referenced.md" `
        -Text "# Referenced by a deterministic group rule`n"
    Write-TestText -Root $testRoot `
        -Path "geocedg/specs/operations/group/embedded.md" `
        -Text "# Embedded by an explicit exception to the group rule`n"
    foreach ($name in @(
            "knowledge-bundle.psm1", "build-knowledge-bundle.ps1",
            "verify-knowledge-bundle.ps1")) {
        Copy-TestFile -Source (Join-Path $sourceRoot "tools\knowledge\$name") `
            -Root $testRoot -Path "tools/knowledge/$name"
    }
    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Upstream.java" `
        -Text "package org.example;`r`npublic class Upstream {`r`n    int value = 9;`r`n}`r`n"
    [void](Invoke-TestGit -Root $testRoot -Arguments @("add", "."))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "fixture geocedg state"))
    Assert-TestCondition -Condition ([string]::IsNullOrWhiteSpace(
            (Invoke-TestGit -Root $testRoot -Arguments @(
                "status", "--short")))) `
        -Message "Fixture repository is not clean before generation."

    Import-Module (Join-Path $testRoot `
            "tools\knowledge\knowledge-bundle.psm1") -Force
    Assert-ExpectedFailure -Name "strict UTF-8 decoding" `
        -Pattern "UTF-8|Unicode|translate bytes" -Action {
            ConvertFrom-KnowledgeBundleStrictUtf8 `
                -Bytes ([byte[]](0xC3, 0x28)) | Out-Null
        }
    Assert-TestCondition -Condition (-not (
            Test-KnowledgeBundleRepositoryPath -Path "files/name:stream")) `
        -Message "Windows alternate-data-stream path was not rejected."
    Assert-TestCondition -Condition (-not (
            Test-KnowledgeBundleRepositoryPath -Path "files/line`nbreak")) `
        -Message "Control-character path was not rejected."
    Assert-TestCondition -Condition (-not (
            Test-KnowledgeBundleRepositoryPath -Path "files/./alias")) `
        -Message "Dot-segment path was not rejected."
    $first = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/run-a"
    $second = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/run-b"
    Assert-TestCondition -Condition ($first.BundleId -eq $second.BundleId) `
        -Message "Clean rerun bundle IDs differ."
    Assert-TestCondition -Condition ((Get-TestSha256 $first.ManifestPath) -eq
            (Get-TestSha256 $second.ManifestPath)) `
        -Message "Clean rerun manifests are not byte-identical."
    Assert-TestCondition -Condition ((Get-TestSha256 $first.ArchivePath) -eq
            (Get-TestSha256 $second.ArchivePath)) `
        -Message "Clean rerun archives are not byte-identical."
    Invoke-IndependentVerifier -Root $testRoot `
        -BundleDirectory $first.BundleDirectory

    $manifest = Get-Content -Raw -LiteralPath $first.ManifestPath |
        ConvertFrom-Json -Depth 100
    $paths = @($manifest.entries | ForEach-Object { $_.source_path })
    foreach ($requiredPath in @(
            "AGENTS.md",
            "geocedg/specs/operations/fixture-evidence.sha256",
            "geocedg/specs/operations/fixture-generator.py",
            "geocedg/specs/operations/fixture-reference.dxf",
            "geocedg/specs/operations/fixture-expected.tokens",
            "source/shared/common/src/main/java/org/example/Added.java",
            "source/shared/common/src/main/java/org/example/Upstream.java",
            "source/shared/common/src/main/java/org/example/Reference.java",
            "source/shared/common/src/main/java/org/example/Unregistered.java",
            "tools/knowledge/knowledge-bundle.psm1")) {
        Assert-TestCondition -Condition ($requiredPath -in $paths) `
            -Message "Profile omitted required path: $requiredPath"
    }
    foreach ($forbiddenPath in @(
            "docs/references/cedg/restricted.pdf",
            "source/shared/common/src/test/resources/org/geocedg/native.cedg",
            "docs/excluded-by-profile.md",
            "source/shared/common/src/main/java/org/example/Removed.java",
            "module/build/generated.txt")) {
        Assert-TestCondition -Condition ($forbiddenPath -notin $paths) `
            -Message "Restricted/generated path entered bundle: $forbiddenPath"
    }
    $orderChecks = @(
        "AGENTS.md",
        "geocedg/specs/operations/knowledge-bundle.schema.json",
        "tools/knowledge/knowledge-bundle.psm1",
        "source/shared/common/src/main/java/org/example/Upstream.java",
        "docs/upstream/modified-files.yml")
    $previousOrder = -1
    foreach ($orderedPath in $orderChecks) {
        $currentOrder = [Array]::IndexOf($paths, $orderedPath)
        Assert-TestCondition -Condition ($currentOrder -gt $previousOrder) `
            -Message "Declared reading order was not applied to $orderedPath."
        $previousOrder = $currentOrder
    }
    $native = $manifest.entries | Where-Object { $_.source_path -eq "AGENTS.md" }
    $sha256Manifest = $manifest.entries | Where-Object {
        $_.source_path -eq "geocedg/specs/operations/fixture-evidence.sha256"
    }
    $pythonSource = $manifest.entries | Where-Object {
        $_.source_path -eq "geocedg/specs/operations/fixture-generator.py"
    }
    $dxfFixture = $manifest.entries | Where-Object {
        $_.source_path -eq "geocedg/specs/operations/fixture-reference.dxf"
    }
    $tokenList = $manifest.entries | Where-Object {
        $_.source_path -eq "geocedg/specs/operations/fixture-expected.tokens"
    }
    $modified = $manifest.entries | Where-Object {
        $_.source_path -eq
            "source/shared/common/src/main/java/org/example/Upstream.java"
    }
    $added = $manifest.entries | Where-Object {
        $_.source_path -eq
            "source/shared/common/src/main/java/org/example/Added.java"
    }
    $unchanged = $manifest.entries | Where-Object {
        $_.source_path -eq
            "source/shared/common/src/main/java/org/example/Reference.java"
    }
    Assert-TestCondition -Condition (
        $native.ownership_class -eq "GEOCEDG_NATIVE" -and
        $added.ownership_class -eq "UPSTREAM_MODIFIED" -and
        $modified.ownership_class -eq "UPSTREAM_MODIFIED" -and
        $unchanged.ownership_class -eq "UPSTREAM_UNCHANGED_REFERENCE") `
        -Message "Ownership precedence/classification is incorrect."
    Assert-TestCondition -Condition ($native.raw_sha256 -ne
            $native.canonical_sha256) `
        -Message "BOM/CRLF fixture did not preserve distinct raw/canonical hashes."
    Assert-TestCondition -Condition (
        $sha256Manifest.language -eq "SHA-256 manifest" -and
        $sha256Manifest.encoding -eq "UTF-8") `
        -Message "SHA-256 integrity manifest text policy is not explicit."
    Assert-TestCondition -Condition (
        $pythonSource.language -eq "Python" -and
        $pythonSource.encoding -eq "UTF-8") `
        -Message "Python validation source text policy is not explicit."
    Assert-TestCondition -Condition (
        $dxfFixture.language -eq "DXF" -and
        $dxfFixture.encoding -eq "UTF-8" -and
        $dxfFixture.raw_sha256 -eq $dxfFixture.canonical_sha256) `
        -Message "ASCII DXF fixture text policy is not explicit or not byte-exact."
    Assert-TestCondition -Condition (
        $tokenList.language -eq "Token list" -and
        $tokenList.encoding -eq "UTF-8") `
        -Message "Token-list fixture text policy is not explicit."
    Assert-TestCondition -Condition ($modified.baseline_blob_sha -match
            '^[0-9a-f]{40}$' -and
            -not [string]::IsNullOrWhiteSpace($modified.unified_diff_path)) `
        -Message "Upstream-modified complete-file provenance is incomplete."
    Assert-TestCondition -Condition (
        $added.change_type -eq "ADDED" -and
        $null -eq $added.baseline_blob_sha -and
        -not [string]::IsNullOrWhiteSpace($added.change_summary) -and
        -not [string]::IsNullOrWhiteSpace($added.unified_diff_path)) `
        -Message "Added upstream-path provenance is incomplete."

    # GeoCeDG 1.2.4 (D-C1, D-C4): embedded, referenced and hash-only representations, the
    # out-of-scope account and the budget origin.
    $archiveNames = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $firstArchive = [IO.Compression.ZipFile]::OpenRead($first.ArchivePath)
    try {
        foreach ($archiveEntry in $firstArchive.Entries) {
            [void]$archiveNames.Add($archiveEntry.FullName)
        }
    } finally {
        $firstArchive.Dispose()
    }
    $referencedEntry = $manifest.entries | Where-Object {
        $_.source_path -eq "geocedg/specs/operations/group/referenced.md" }
    $exceptionEntry = $manifest.entries | Where-Object {
        $_.source_path -eq "geocedg/specs/operations/group/embedded.md" }
    $hashOnlyEntry = $manifest.entries | Where-Object {
        $_.source_path -eq $hashOnlyPath }
    Assert-TestCondition -Condition (
        $referencedEntry.representation -eq "REFERENCED" -and
        $referencedEntry.representation_rule -eq
            "reference:geocedg/specs/operations/group/**" -and
        $null -eq $referencedEntry.PSObject.Properties["bundle_path"] -and
        $null -eq $referencedEntry.PSObject.Properties["chunks"] -and
        $referencedEntry.current_blob_sha -match '^[0-9a-f]{40}$' -and
        $referencedEntry.encoding -eq "UTF-8" -and
        -not $archiveNames.Contains(
            "files/geocedg/specs/operations/group/referenced.md")) `
        -Message "Referenced entry is not a traceable reference without content."
    Assert-TestCondition -Condition (
        $exceptionEntry.representation -eq "EMBEDDED" -and
        $exceptionEntry.representation_rule -eq
            "embed:geocedg/specs/operations/group/embedded.md" -and
        $archiveNames.Contains("files/geocedg/specs/operations/group/embedded.md")) `
        -Message "Embed exception did not keep the file embedded."
    Assert-TestCondition -Condition (
        $modified.representation -eq "EMBEDDED" -and
        $modified.representation_rule -eq "upstream-modified" -and
        $archiveNames.Contains(
            "files/source/shared/common/src/main/java/org/example/Upstream.java")) `
        -Message "A reference rule displaced an upstream-modified file from the bundle."
    Assert-TestCondition -Condition (
        $hashOnlyEntry.representation -eq "HASH_ONLY" -and
        $hashOnlyEntry.encoding -eq "windows-1252" -and
        $hashOnlyEntry.raw_bytes -eq $consoleCapture.Count -and
        $hashOnlyEntry.raw_sha256 -eq (Get-KnowledgeBundleSha256 `
            -Bytes $consoleCapture.ToArray()) -and
        $hashOnlyEntry.hash_only.introduced_by_commit -eq $baseline -and
        $null -eq $hashOnlyEntry.PSObject.Properties["canonical_sha256"] -and
        $null -eq $hashOnlyEntry.PSObject.Properties["chunks"] -and
        -not $archiveNames.Contains("files/$hashOnlyPath")) `
        -Message "Hash-only evidence was copied, transcoded or mis-described."
    $outOfScope = @{}
    foreach ($bucket in @($manifest.out_of_scope)) {
        $outOfScope[[string]$bucket.reason] = [int]$bucket.files
    }
    Assert-TestCondition -Condition (
        $outOfScope["DEFAULT_EXCLUSION"] -eq 3 -and
        $outOfScope["GENERATED"] -eq 0 -and
        $outOfScope["THIRD_PARTY_OR_RESTRICTED"] -eq 1 -and
        $outOfScope["OWNERSHIP_NOT_IN_PROFILE"] -eq 0 -and
        $manifest.summary.out_of_scope_files -eq 4 -and
        $manifest.summary.embedded_files + $manifest.summary.referenced_files +
            $manifest.summary.hash_only_files -eq $manifest.summary.files -and
        $manifest.summary.referenced_files -eq 1 -and
        $manifest.summary.hash_only_files -eq 1) `
        -Message "Out-of-scope account or representation summary is incorrect."
    Assert-TestCondition -Condition (
        $manifest.configuration.budget_origin -eq "CATALOG" -and
        $manifest.configuration.budgets.maximum_tokens -eq 400000 -and
        $manifest.bundle_id -match '^kb-v2-[0-9a-f]{64}$' -and
        $manifest.baseline.version -eq "5.2-fixture") `
        -Message "Catalog budgets, bundle identity or upstream version are incorrect."

    Assert-ExpectedFailure -Name "file budget" -Pattern "file budget" -Action {
        New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
            -ProfileId fixture -OutputDirectory "artifacts/knowledge/budget-files" `
            -MaximumFiles 1 | Out-Null
    }
    Assert-ExpectedFailure -Name "negative budget override" -Pattern "negative" `
        -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/budget-negative" `
                -MaximumFiles -1 | Out-Null
        }
    Assert-ExpectedFailure -Name "byte budget" -Pattern "byte budget" -Action {
        New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
            -ProfileId fixture -OutputDirectory "artifacts/knowledge/budget-bytes" `
            -MaximumBytes 1 | Out-Null
    }
    Assert-ExpectedFailure -Name "token budget" -Pattern "token estimate budget" `
        -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/budget-tokens" `
                -MaximumTokens 1 | Out-Null
        }
    Assert-ExpectedFailure -Name "unsplittable chunk budget" `
        -Pattern "Chunk budget cannot be satisfied" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/budget-chunk" `
                -MaximumChunkTokens 1 | Out-Null
        }
    Assert-ExpectedFailure -Name "output traversal" `
        -Pattern "escapes the repository|below artifacts/knowledge" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture -OutputDirectory "../escape" | Out-Null
        }
    $profilePath = "geocedg/specs/operations/knowledge-bundle-profiles.json"
    $profileAbsolute = Join-Path $testRoot $profilePath.Replace(
        "/", [IO.Path]::DirectorySeparatorChar)
    $unsafeProfiles = Get-Content -Raw -LiteralPath $profileAbsolute |
        ConvertFrom-Json -Depth 100
    $unsafeProfiles.profiles[0].include = @("../escape") +
        @($unsafeProfiles.profiles[0].include)
    Write-TestText -Root $testRoot -Path $profilePath `
        -Text (($unsafeProfiles | ConvertTo-Json -Depth 100).Replace(
                "`r`n", "`n") + "`n")
    Assert-ExpectedFailure -Name "profile traversal" `
        -Pattern "Unsafe (bundle|profile) glob" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/profile-traversal" `
                -AllowDirty | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "restore", "--worktree", "--", $profilePath))

    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "remote", "set-url", "origin", "C:\Users\private\GeoCeDG"))
    Assert-ExpectedFailure -Name "local remote provenance" `
        -Pattern "remote URL is local" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/local-remote" | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "remote", "set-url", "origin",
        "https://user:secret@example.invalid/geocedg.git"))
    Assert-ExpectedFailure -Name "credential-bearing remote provenance" `
        -Pattern "remote URL is local" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/credential-remote" | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "remote", "set-url", "origin", "https://example.invalid/geocedg.git"))

    Write-TestText -Root $testRoot -Path "AGENTS.md" `
        -Text "# Staged fixture`n"
    [void](Invoke-TestGit -Root $testRoot -Arguments @("add", "AGENTS.md"))
    Write-TestText -Root $testRoot -Path "AGENTS.md" `
        -Text "# Staged and unstaged fixture`n"
    Write-TestText -Root $testRoot -Path "notes/untracked.txt" `
        -Text "untracked evidence`n"
    Assert-ExpectedFailure -Name "implicit dirty mode" -Pattern "clean tree" `
        -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/dirty-rejected" | Out-Null
        }
    $dirtyFirst = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/dirty-a" `
        -AllowDirty
    $dirtySecond = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/dirty-b" `
        -AllowDirty
    Assert-TestCondition -Condition ($dirtyFirst.BundleId -eq $first.BundleId -and
            [IO.Path]::GetFileName($dirtyFirst.BundleDirectory) -ne
                [IO.Path]::GetFileName($first.BundleDirectory)) `
        -Message "Dirty output did not preserve bundle identity without colliding with clean output."
    Assert-TestCondition -Condition ((Get-TestSha256 $dirtyFirst.ArchivePath) -eq
            (Get-TestSha256 $dirtySecond.ArchivePath)) `
        -Message "Explicit dirty rerun archives are not byte-identical."
    $dirtyManifest = Get-Content -Raw -LiteralPath $dirtyFirst.ManifestPath |
        ConvertFrom-Json -Depth 100
    Assert-TestCondition -Condition (
        $dirtyManifest.repository.dirty -and
        $dirtyManifest.repository.dirty_state.warning -eq
            "NON_RELEASE_EVIDENCE" -and
        $dirtyManifest.repository.dirty_state.staged_diff_sha256 -ne
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855" -and
        $dirtyManifest.repository.dirty_state.unstaged_diff_sha256 -ne
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855" -and
        @($dirtyManifest.repository.dirty_state.untracked).Count -eq 1 -and
        $dirtyManifest.repository.dirty_state.untracked[0].path -eq
            "notes/untracked.txt") `
        -Message "Explicit dirty evidence is incomplete."
    Invoke-IndependentVerifier -Root $testRoot `
        -BundleDirectory $dirtyFirst.BundleDirectory
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "restore", "--staged", "--worktree", "--", "AGENTS.md"))
    [IO.File]::Delete((Join-Path $testRoot "notes\untracked.txt"))

    Write-TestText -Root $testRoot `
        -Path "source/shared/common/src/main/java/org/example/Unregistered.java" `
        -Text "package org.example;`npublic class Unregistered { int bad = 1; }`n"
    Assert-ExpectedFailure -Name "unstaged inventory disagreement" `
        -Pattern "absent from inventory" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/inventory-unstaged-error" `
                -AllowDirty | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "add", "source/shared/common/src/main/java/org/example/Unregistered.java"))
    Assert-ExpectedFailure -Name "staged inventory disagreement" `
        -Pattern "absent from inventory" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/inventory-error" `
                -AllowDirty | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "restore", "--staged", "--worktree", "--",
        "source/shared/common/src/main/java/org/example/Unregistered.java"))

    Write-TestText -Root $testRoot -Path "artifacts/link-target.txt" `
        -Text "link-target`n"
    $linkBlob = Invoke-TestGit -Root $testRoot -Arguments @(
        "hash-object", "-w", "artifacts/link-target.txt")
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "update-index", "--add", "--cacheinfo", "120000", $linkBlob,
        "tools/knowledge/link.txt"))
    Assert-ExpectedFailure -Name "symbolic-link selection" `
        -Pattern "symbolic link" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/link-error" `
                -AllowDirty | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "update-index", "--force-remove", "tools/knowledge/link.txt"))

    Write-TestText -Root $testRoot -Path "AGENTS.md" `
        -Text "# Freshness changed`n"
    [void](Invoke-TestGit -Root $testRoot -Arguments @("add", "AGENTS.md"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "advance fixture head"))
    Invoke-IndependentVerifier -Root $testRoot `
        -BundleDirectory $first.BundleDirectory -ExpectFailure

    # A DXF in an ANSI code page is not UTF-8: the text policy never bypasses
    # strict decoding, so generation stops instead of transcoding.
    Write-TestBytes -Root $testRoot `
        -Path "geocedg/specs/operations/fixture-ansi.dxf" `
        -Bytes ([byte[]](0x30, 0x0A, 0x45, 0x4F, 0x46, 0xA5, 0x0A))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "add", "geocedg/specs/operations/fixture-ansi.dxf"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "add a non-UTF-8 DXF fixture"))
    Assert-ExpectedFailure -Name "non-UTF-8 DXF" `
        -Pattern "translate bytes" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/ansi-dxf" | Out-Null
        }

    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "rm", "-q", "geocedg/specs/operations/fixture-ansi.dxf"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "remove the non-UTF-8 DXF fixture"))

    # GeoCeDG 1.2.4 (D-C4): a non-UTF-8 file is never admitted silently, not even as a
    # reference; only an explicit hash-only declaration admits it.
    Write-TestBytes -Root $testRoot `
        -Path "geocedg/specs/operations/group/legacy.txt" `
        -Bytes $consoleCapture.ToArray()
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "add", "geocedg/specs/operations/group/legacy.txt"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "add an undeclared non-UTF-8 referenced file"))
    Assert-ExpectedFailure -Name "undeclared non-UTF-8 reference" `
        -Pattern "translate bytes" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/ansi-reference" | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "rm", "-q", "geocedg/specs/operations/group/legacy.txt"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "remove the undeclared non-UTF-8 referenced file"))

    # GeoCeDG 1.2.4 (D-C1): hash-only declarations are verified, never trusted.
    $catalogAbsolute = Join-Path $testRoot $profilePath.Replace(
        "/", [IO.Path]::DirectorySeparatorChar)
    $declaredCatalog = Get-Content -Raw -LiteralPath $catalogAbsolute |
        ConvertFrom-Json -Depth 100
    $danglingCommit = Invoke-TestGit -Root $testRoot -Arguments @(
        "commit-tree", "$baseline^{tree}", "-m", "dangling commit with the same tree")
    $declaredCatalog.hash_only[0].introduced_by_commit = $danglingCommit
    Write-TestText -Root $testRoot -Path $profilePath `
        -Text (($declaredCatalog | ConvertTo-Json -Depth 100).Replace(
                "`r`n", "`n") + "`n")
    Assert-ExpectedFailure -Name "hash-only provenance outside the history" `
        -Pattern "provenance does not match" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture -OutputDirectory "artifacts/knowledge/hash-provenance" `
                -AllowDirty | Out-Null
        }
    $declaredCatalog.hash_only[0].introduced_by_commit = $baseline
    $declaredCatalog.hash_only = @($declaredCatalog.hash_only) + @(
        [pscustomobject][ordered]@{
            path = "geocedg/specs/operations/fixture-generator.py"
            declared_encoding = "windows-1252"
            introduced_by_commit = $baseline
            provenance = "Fixture: a UTF-8 source wrongly declared as legacy evidence."
            justification = "Fixture: must be rejected as unnecessary."
        })
    Write-TestText -Root $testRoot -Path $profilePath `
        -Text (($declaredCatalog | ConvertTo-Json -Depth 100).Replace(
                "`r`n", "`n") + "`n")
    Assert-ExpectedFailure -Name "unnecessary hash-only declaration" `
        -Pattern "unnecessary" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture -OutputDirectory "artifacts/knowledge/hash-utf8" `
                -AllowDirty | Out-Null
        }
    $declaredCatalog.hash_only = @($declaredCatalog.hash_only[0])
    $declaredCatalog.hash_only[0].path = "geocedg/validation/*.txt"
    Write-TestText -Root $testRoot -Path $profilePath `
        -Text (($declaredCatalog | ConvertTo-Json -Depth 100).Replace(
                "`r`n", "`n") + "`n")
    Assert-ExpectedFailure -Name "hash-only pattern instead of an explicit path" `
        -Pattern "pattern or duplicated" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture -OutputDirectory "artifacts/knowledge/hash-glob" `
                -AllowDirty | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "restore", "--worktree", "--", $profilePath))

    # GeoCeDG 1.2.4 (D-C4): catalog budgets, focal profile budgets and diagnostic overrides.
    $catalogRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/budget-catalog"
    $sameAsCatalog = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/budget-same" `
        -MaximumTokens 400000
    $diagnosticRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/budget-diagnostic" `
        -MaximumTokens 450000
    $diagnosticManifest = Get-Content -Raw -LiteralPath $diagnosticRun.ManifestPath |
        ConvertFrom-Json -Depth 100
    Assert-TestCondition -Condition (
        $sameAsCatalog.BundleId -eq $catalogRun.BundleId -and
        $diagnosticRun.BundleId -ne $catalogRun.BundleId -and
        $diagnosticManifest.configuration.budget_origin -eq "DIAGNOSTIC_OVERRIDE") `
        -Message "A per-run budget was not recorded as a diagnostic override."
    Invoke-IndependentVerifier -Root $testRoot `
        -BundleDirectory $diagnosticRun.BundleDirectory
    $focalCatalog = Get-Content -Raw -LiteralPath $catalogAbsolute |
        ConvertFrom-Json -Depth 100
    $focalCatalog.profiles[0].budgets | Add-Member -NotePropertyName `
        "maximum_chunk_tokens" -NotePropertyValue 4000
    Write-TestText -Root $testRoot -Path $profilePath `
        -Text (($focalCatalog | ConvertTo-Json -Depth 100).Replace(
                "`r`n", "`n") + "`n")
    Assert-ExpectedFailure -Name "profile chunk-budget override" `
        -Pattern "cannot be overridden" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture -OutputDirectory "artifacts/knowledge/focal-chunk" `
                -AllowDirty | Out-Null
        }
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "restore", "--worktree", "--", $profilePath))

    # GeoCeDG 1.2.4 (D-C8): an existing bundle is never overwritten.
    $reproduction = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/budget-catalog"
    Assert-TestCondition -Condition (
        $reproduction.BundleDirectory -eq $catalogRun.BundleDirectory -and
        $reproduction.ArchiveSha256 -eq $catalogRun.ArchiveSha256) `
        -Message "An exact reproduction was not accepted in place."
    [IO.File]::AppendAllText($catalogRun.ManifestPath, " ")
    Assert-ExpectedFailure -Name "overwrite of a different bundle" `
        -Pattern "Refusing to overwrite" -Action {
            New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture `
                -OutputDirectory "artifacts/knowledge/budget-catalog" | Out-Null
        }

    # GeoCeDG 1.2.4 (D-C8): UPSTREAM.md is read from the snapshot commit's blob.
    $upstreamLf = "| Field | Value |`n| --- | --- |`n| GeoGebra version | ``5.2-fixture`` |`n"
    Write-TestText -Root $testRoot -Path "UPSTREAM.md" `
        -Text "| GeoGebra version | ``9.9-working-copy-only`` |`n"
    $workingCopyRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/upstream-dirty" `
        -AllowDirty
    Assert-TestCondition -Condition ((Get-Content -Raw -LiteralPath (
                $workingCopyRun.ManifestPath) | ConvertFrom-Json -Depth 100
            ).baseline.version -eq "5.2-fixture") `
        -Message "The upstream version was read from the working copy."
    $upstreamCases = @(
        [pscustomobject]@{
            Name = "CRLF UPSTREAM.md blob"
            Text = $upstreamLf.Replace("`n", "`r`n")
            Expected = "5.2-fixture"
        },
        [pscustomobject]@{
            Name = "duplicated version declaration"
            Text = $upstreamLf + "| GeoGebra version | ``5.3-other`` |`n"
            Expected = "exactly one GeoGebra version"
        },
        [pscustomobject]@{
            Name = "malformed version declaration"
            Text = "| Field | Value |`n| GeoGebra version | 5.2-fixture |`n"
            Expected = "malformed"
        })
    foreach ($case in $upstreamCases) {
        Write-TestText -Root $testRoot -Path "UPSTREAM.md" -Text $case.Text
        [void](Invoke-TestGit -Root $testRoot -Arguments @("add", "UPSTREAM.md"))
        [void](Invoke-TestGit -Root $testRoot -Arguments @(
            "commit", "-m", "UPSTREAM.md case: $($case.Name)"))
        if ($case.Expected -eq "5.2-fixture") {
            $caseRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                -ProfileId fixture -OutputDirectory "artifacts/knowledge/upstream-crlf"
            Assert-TestCondition -Condition ((Get-Content -Raw -LiteralPath (
                        $caseRun.ManifestPath) | ConvertFrom-Json -Depth 100
                    ).baseline.version -eq "5.2-fixture") `
                -Message "The upstream version was lost in a CRLF blob."
            Invoke-IndependentVerifier -Root $testRoot `
                -BundleDirectory $caseRun.BundleDirectory
        } else {
            Assert-ExpectedFailure -Name $case.Name -Pattern $case.Expected -Action {
                New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
                    -ProfileId fixture `
                    -OutputDirectory "artifacts/knowledge/upstream-invalid" | Out-Null
            }
        }
    }
    [void](Invoke-TestGit -Root $testRoot -Arguments @("rm", "-q", "UPSTREAM.md"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "UPSTREAM.md case: absent document"))
    $absentRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/upstream-absent"
    Assert-TestCondition -Condition ((Get-Content -Raw -LiteralPath (
                $absentRun.ManifestPath) | ConvertFrom-Json -Depth 100
            ).baseline.version -eq "unknown") `
        -Message "An absent UPSTREAM.md did not yield the reserved value unknown."
    Invoke-IndependentVerifier -Root $testRoot `
        -BundleDirectory $absentRun.BundleDirectory
    Write-TestText -Root $testRoot -Path "UPSTREAM.md" -Text $upstreamLf
    [void](Invoke-TestGit -Root $testRoot -Arguments @("add", "UPSTREAM.md"))
    [void](Invoke-TestGit -Root $testRoot -Arguments @(
        "commit", "-m", "restore the LF UPSTREAM.md"))

    # GeoCeDG 1.2.4 (D-C8): the same commit yields byte-identical bundles from an LF and
    # from a CRLF (core.autocrlf=true) checkout.
    $crlfRoot = "$testRoot-crlf"
    $cloneOutput = & git -c core.autocrlf=true clone --quiet --branch fixture `
        $testRoot $crlfRoot 2>&1
    Assert-TestCondition -Condition ($LASTEXITCODE -eq 0) `
        -Message "CRLF clone failed: $($cloneOutput -join ' ')"
    [void](Invoke-TestGit -Root $crlfRoot -Arguments @(
        "config", "core.autocrlf", "true"))
    [void](Invoke-TestGit -Root $crlfRoot -Arguments @(
        "remote", "set-url", "origin", "https://example.invalid/geocedg.git"))
    [void](Invoke-TestGit -Root $crlfRoot -Arguments @(
        "remote", "add", "upstream", "https://example.invalid/upstream.git"))
    $crlfUpstream = [IO.File]::ReadAllBytes((Join-Path $crlfRoot "UPSTREAM.md"))
    Assert-TestCondition -Condition (
        [Text.Encoding]::ASCII.GetString($crlfUpstream).Contains("`r`n")) `
        -Message "The comparison checkout does not carry CRLF working files."
    $lfRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $testRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/eol-lf"
    $crlfRun = New-GeoCeDGKnowledgeBundle -RepositoryRoot $crlfRoot `
        -ProfileId fixture -OutputDirectory "artifacts/knowledge/eol-crlf"
    Assert-TestCondition -Condition (
        $lfRun.BundleId -eq $crlfRun.BundleId -and
        (Get-TestSha256 $lfRun.ManifestPath) -eq (Get-TestSha256 $crlfRun.ManifestPath) -and
        $lfRun.ArchiveSha256 -eq $crlfRun.ArchiveSha256) `
        -Message "LF and CRLF checkouts produced different bundles."
    Invoke-IndependentVerifier -Root $crlfRoot `
        -BundleDirectory $crlfRun.BundleDirectory

    Write-Host "G9O1 knowledge-bundle tests passed."
    Write-Host "  Clean deterministic rerun: PASS"
    Write-Host "  Independent verification: PASS"
    Write-Host "  Membership/ownership/hashes/exclusions: PASS"
    Write-Host "  Dirty mode/traversal/symlink/budgets/freshness: PASS"
    Write-Host "  Representations/hash-only/out-of-scope/budget origin (1.2.4 D-C1, D-C4): PASS"
    Write-Host "  UPSTREAM.md blob read, EOL independence, no overwrite (1.2.4 D-C8): PASS"
} finally {
    foreach ($fixtureRoot in @($testRoot, "$testRoot-crlf")) {
        if (Test-Path -LiteralPath $fixtureRoot) {
            $resolved = [IO.Path]::GetFullPath($fixtureRoot)
            Assert-TestCondition -Condition (
                $resolved.StartsWith($temporaryBase,
                    [StringComparison]::OrdinalIgnoreCase) -and
                [IO.Path]::GetFileName($resolved).StartsWith(
                    "geocedg-g9o1-tests-", [StringComparison]::Ordinal)) `
                -Message "Refusing to remove an unsafe fixture path: $resolved"
            Remove-Item -LiteralPath $resolved -Recurse -Force
        }
    }
}
