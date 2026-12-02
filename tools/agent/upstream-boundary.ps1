Set-StrictMode -Version Latest

# Canonical controlled upstream boundary: the pinned GeoGebra paths, the modification register
# docs/upstream/modified-files.yml and its schema. GeoCeDG 1.2.4 (author decision D-C6)
# regularized the register (root Gradle paths, explicit deletions, effective schema validation)
# and made this boundary a STATIC acceptance check (tools/agent/checks/upstream-boundary.ps1).
# A shallow history or a missing baseline object is untrusted evidence, never an acceptance.

$script:GeoCeDGUpstreamBoundaryPaths = @(
    "source", "gradle", "doc/dev", "build.gradle.kts", "settings.gradle.kts",
    "gradle.properties", "gradlew", "gradlew.bat")

function Invoke-GeoCeDGUpstreamBoundaryGit {
    param(
        [Parameter(Mandatory)] [string]$Root,
        [Parameter(Mandatory)] [string[]]$Arguments,
        [int[]]$AllowedExitCodes = @(0)
    )

    $startInfo = [Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = "git"
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    $startInfo.StandardOutputEncoding = [Text.UTF8Encoding]::new($false)
    foreach ($argument in @("-C", $Root, "-c", "core.quotepath=off") + $Arguments) {
        [void]$startInfo.ArgumentList.Add($argument)
    }
    $process = [Diagnostics.Process]::Start($startInfo)
    try {
        $stderrTask = $process.StandardError.ReadToEndAsync()
        $stdout = $process.StandardOutput.ReadToEnd()
        $process.WaitForExit()
        $stderr = $stderrTask.GetAwaiter().GetResult()
        if ($process.ExitCode -notin $AllowedExitCodes) {
            throw ("git {0} failed with exit code {1}: {2}" -f
                ($Arguments -join " "), $process.ExitCode, $stderr.Trim())
        }
        return [pscustomobject]@{
            ExitCode = $process.ExitCode
            Text = $stdout
            StandardError = $stderr
        }
    } finally {
        $process.Dispose()
    }
}

function Test-GeoCeDGUpstreamBoundaryPath {
    param(
        [Parameter(Mandatory)] [string]$Path,
        [Parameter(Mandatory)] [string[]]$UpstreamPaths
    )

    return @($UpstreamPaths | Where-Object {
            $Path -ceq $_ -or $Path.StartsWith("$_/", [StringComparison]::Ordinal)
        }).Count -gt 0
}

function Get-GeoCeDGUpstreamBoundaryReport {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)] [string]$RepositoryRoot,
        [string]$ExpectedBaseline,
        [string]$BaselinePath = "docs/upstream/BASELINE_COMMIT.txt",
        [string]$ManifestPath = "docs/upstream/modified-files.yml",
        [string]$SchemaPath = "geocedg/specs/operations/upstream-modifications.schema.json",
        [string]$UpstreamDocumentPath = "UPSTREAM.md",
        [string[]]$UpstreamPaths = $script:GeoCeDGUpstreamBoundaryPaths,
        [string[]]$GeneratedDirectoryNames = @("build", ".gradle", ".kotlin")
    )

    $violations = [Collections.Generic.List[object]]::new()
    $report = [ordered]@{
        outcome = "EVIDENCE_UNTRUSTED"
        cause = $null
        baseline = $null
        head = $null
        checkout = [ordered]@{
            shallow = $null
            baseline_object_available = $false
            baseline_is_ancestor = $false
        }
        schema_valid = $false
        boundary_paths = @($UpstreamPaths)
        registered = [ordered]@{ added = 0; modified = 0; deleted = 0 }
        differences = [ordered]@{ added = 0; modified = 0; deleted = 0 }
        violations = @()
    }
    function Add-BoundaryViolation {
        param([string]$Kind, [string]$Path, [string]$Detail)
        $violations.Add([ordered]@{ kind = $Kind; path = $Path; detail = $Detail })
    }

    try {
        $root = [IO.Path]::GetFullPath((Invoke-GeoCeDGUpstreamBoundaryGit `
                -Root ([IO.Path]::GetFullPath($RepositoryRoot)) `
                -Arguments @("rev-parse", "--show-toplevel")).Text.Trim())
        $strict = [Text.UTF8Encoding]::new($false, $true)
        $readText = {
            param([string]$RelativePath)
            $absolute = [IO.Path]::GetFullPath((Join-Path $root $RelativePath))
            if (-not $absolute.StartsWith($root.TrimEnd([IO.Path]::DirectorySeparatorChar) +
                    [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
                throw "Boundary input escapes the repository: $RelativePath"
            }
            if (-not (Test-Path -LiteralPath $absolute -PathType Leaf)) {
                return $null
            }
            return $strict.GetString([IO.File]::ReadAllBytes($absolute)).Replace(
                "`r`n", "`n").TrimStart([char]0xFEFF)
        }

        $report.head = (Invoke-GeoCeDGUpstreamBoundaryGit -Root $root `
            -Arguments @("rev-parse", "--verify", "HEAD")).Text.Trim()

        # Exact baseline: the pin, the register and UPSTREAM.md must name the same commit.
        $pinText = & $readText $BaselinePath
        $baseline = if ($null -eq $pinText) { "" } else { $pinText.Trim() }
        if ($baseline -notmatch '^[0-9a-f]{40}$') {
            Add-BoundaryViolation -Kind "BASELINE_PIN_INVALID" -Path $BaselinePath `
                -Detail "The pinned upstream baseline is missing or not a full commit id."
        } else {
            $report.baseline = $baseline
        }
        if (-not [string]::IsNullOrWhiteSpace($ExpectedBaseline) -and
                $baseline -cne $ExpectedBaseline) {
            Add-BoundaryViolation -Kind "BASELINE_MISMATCH" -Path $BaselinePath `
                -Detail "Pinned baseline $baseline differs from the expected $ExpectedBaseline."
        }
        $upstreamText = & $readText $UpstreamDocumentPath
        $upstreamCommits = @(if ($null -ne $upstreamText) {
                [regex]::Matches($upstreamText,
                    '(?m)^\| Upstream commit \| `(?<commit>[0-9a-f]{40})` \|$') |
                    ForEach-Object { $_.Groups["commit"].Value }
            })
        if ($upstreamCommits.Count -ne 1 -or $upstreamCommits[0] -cne $baseline) {
            Add-BoundaryViolation -Kind "BASELINE_MISMATCH" -Path $UpstreamDocumentPath `
                -Detail "UPSTREAM.md must name exactly one upstream commit, equal to the pinned baseline."
        }

        # Register: effective validation against its schema, then its own baseline.
        $manifestText = & $readText $ManifestPath
        $schemaAbsolute = [IO.Path]::GetFullPath((Join-Path $root $SchemaPath))
        if ($null -eq $manifestText) {
            throw "Upstream modification register is missing: $ManifestPath"
        }
        if (-not (Test-Path -LiteralPath $schemaAbsolute -PathType Leaf)) {
            throw "Upstream modification schema is missing: $SchemaPath"
        }
        $schemaValid = $false
        try {
            $schemaValid = [bool]($manifestText | Test-Json -SchemaFile $schemaAbsolute `
                    -ErrorAction Stop)
        } catch {
            $schemaValid = $false
        }
        $report.schema_valid = $schemaValid
        if (-not $schemaValid) {
            Add-BoundaryViolation -Kind "SCHEMA_INVALID" -Path $ManifestPath `
                -Detail "The register does not satisfy $SchemaPath."
        }
        $manifest = $manifestText | ConvertFrom-Json -Depth 100 -NoEnumerate
        if ([string]$manifest.baseline_sha -cne $baseline) {
            Add-BoundaryViolation -Kind "BASELINE_MISMATCH" -Path $ManifestPath `
                -Detail "The register records baseline $($manifest.baseline_sha)."
        }

        # Checkout: a shallow history or an absent baseline object is never accepted.
        $shallow = (Invoke-GeoCeDGUpstreamBoundaryGit -Root $root `
            -Arguments @("rev-parse", "--is-shallow-repository")).Text.Trim()
        $report.checkout.shallow = $shallow -ceq "true"
        if ($report.checkout.shallow) {
            throw ("Shallow history: the upstream boundary needs the complete history " +
                "that contains the pinned baseline (for example fetch-depth 0).")
        }
        if ($null -eq $report.baseline) {
            throw "The upstream boundary cannot be established without a valid baseline pin."
        }
        $objectProbe = Invoke-GeoCeDGUpstreamBoundaryGit -Root $root `
            -Arguments @("cat-file", "-e", "$baseline^{commit}") -AllowedExitCodes @(0, 1, 128)
        $report.checkout.baseline_object_available = $objectProbe.ExitCode -eq 0
        if (-not $report.checkout.baseline_object_available) {
            throw "The pinned baseline commit $baseline is not available in this checkout."
        }
        $ancestor = Invoke-GeoCeDGUpstreamBoundaryGit -Root $root `
            -Arguments @("merge-base", "--is-ancestor", $baseline, "HEAD") `
            -AllowedExitCodes @(0, 1)
        $report.checkout.baseline_is_ancestor = $ancestor.ExitCode -eq 0
        if (-not $report.checkout.baseline_is_ancestor) {
            Add-BoundaryViolation -Kind "BASELINE_NOT_IN_HISTORY" -Path $BaselinePath `
                -Detail "The pinned baseline is not an ancestor of HEAD."
        }

        # Effective differences of the working tree (staged and unstaged) against the baseline,
        # plus untracked files, inside the boundary; generated directories are not source.
        $isGenerated = {
            param([string]$Path)
            return @($Path.Split("/") | Where-Object {
                    $GeneratedDirectoryNames -ccontains $_ }).Count -gt 0
        }
        $actual = [Collections.Generic.Dictionary[string, string]]::new(
            [StringComparer]::Ordinal)
        $diff = Invoke-GeoCeDGUpstreamBoundaryGit -Root $root -Arguments (@(
                "diff", "--name-status", "--no-renames", "-z", $baseline, "--") +
            $UpstreamPaths)
        $tokens = @($diff.Text.Split([char]0) | Where-Object { $_.Length -gt 0 })
        if ($tokens.Count % 2 -ne 0) {
            throw "Unexpected git diff --name-status output."
        }
        for ($index = 0; $index -lt $tokens.Count; $index += 2) {
            $status = $tokens[$index]
            $path = $tokens[$index + 1].Replace("\", "/")
            if (& $isGenerated $path) { continue }
            $kind = switch -Regex ($status) {
                '^A$' { "added" }
                '^[MT]$' { "modified" }
                '^D$' { "deleted" }
                default { throw "Unsupported git diff status '$status' for $path." }
            }
            $actual[$path] = $kind
        }
        $untracked = Invoke-GeoCeDGUpstreamBoundaryGit -Root $root -Arguments (@(
                "ls-files", "--others", "--exclude-standard", "-z", "--") + $UpstreamPaths)
        foreach ($path in @($untracked.Text.Split([char]0) | Where-Object {
                    $_.Length -gt 0 })) {
            $normalized = $path.Replace("\", "/")
            if (-not (& $isGenerated $normalized)) {
                $actual[$normalized] = "added"
            }
        }
        foreach ($kind in @($actual.Values)) {
            $report.differences[$kind]++
        }

        # Register entries against the effective differences: missing, spurious, wrong kind.
        $declared = [Collections.Generic.Dictionary[string, string]]::new(
            [StringComparer]::Ordinal)
        foreach ($entry in @($manifest.modifications)) {
            $path = ([string]$entry.path).Replace("\", "/")
            $change = [string]$entry.change
            if ([string]::IsNullOrWhiteSpace($path) -or $path.StartsWith("/") -or
                    $path.Contains("../") -or $path.Contains(":")) {
                Add-BoundaryViolation -Kind "INVALID_PATH" -Path $path `
                    -Detail "Registered path is not a safe repository path."
                continue
            }
            if (-not (Test-GeoCeDGUpstreamBoundaryPath -Path $path `
                    -UpstreamPaths $UpstreamPaths)) {
                Add-BoundaryViolation -Kind "OUTSIDE_BOUNDARY" -Path $path `
                    -Detail "Registered path is outside the upstream boundary."
                continue
            }
            if (-not $declared.TryAdd($path, $change)) {
                Add-BoundaryViolation -Kind "DUPLICATE" -Path $path `
                    -Detail "Path is registered more than once."
                continue
            }
            if ($change -cin @("added", "modified", "deleted")) {
                $report.registered[$change]++
            } else {
                Add-BoundaryViolation -Kind "UNSUPPORTED_CHANGE" -Path $path `
                    -Detail "Unsupported change kind '$change'."
                continue
            }
            if (-not $actual.ContainsKey($path)) {
                Add-BoundaryViolation -Kind "MISSING_DIFFERENCE" -Path $path `
                    -Detail "Registered as $change but identical to the baseline."
            } elseif ($actual[$path] -cne $change) {
                Add-BoundaryViolation -Kind "CHANGE_KIND_MISMATCH" -Path $path `
                    -Detail "Registered as $change but the effective change is $($actual[$path])."
            }
        }
        foreach ($path in @($actual.Keys | Sort-Object -CaseSensitive)) {
            if (-not $declared.ContainsKey($path)) {
                Add-BoundaryViolation -Kind "UNREGISTERED_CHANGE" -Path $path `
                    -Detail "Effective $($actual[$path]) change without a register entry."
            }
        }

        $report.violations = @($violations | Sort-Object -Property @(
                @{ Expression = { $_.kind } }, @{ Expression = { $_.path } }) -CaseSensitive)
        if ($violations.Count -eq 0) {
            $report.outcome = "CONTRACT_SATISFIED"
            $report.cause = $null
        } else {
            $report.outcome = "CONTRACT_VIOLATED"
            $report.cause = (@($violations | Group-Object { $_.kind } |
                    Sort-Object Name | ForEach-Object { "$($_.Name)=$($_.Count)" }) -join ", ")
        }
    } catch {
        $report.violations = @($violations)
        $report.outcome = "EVIDENCE_UNTRUSTED"
        $report.cause = $_.Exception.Message
    }
    return [pscustomobject]$report
}

function Assert-GeoCeDGUpstreamBoundary {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)] [string]$RepositoryRoot,
        [Parameter(Mandatory)] [string]$ExpectedBaseline,
        [string]$ManifestPath = "docs/upstream/modified-files.yml",
        [string[]]$UpstreamPaths = $script:GeoCeDGUpstreamBoundaryPaths,
        [string[]]$GeneratedDirectoryNames = @("build", ".gradle", ".kotlin")
    )

    $report = Get-GeoCeDGUpstreamBoundaryReport -RepositoryRoot $RepositoryRoot `
        -ExpectedBaseline $ExpectedBaseline -ManifestPath $ManifestPath `
        -UpstreamPaths $UpstreamPaths -GeneratedDirectoryNames $GeneratedDirectoryNames
    if ($report.outcome -cne "CONTRACT_SATISFIED") {
        $details = @($report.violations | Select-Object -First 50 | ForEach-Object {
                "$($_.kind): $($_.path) ($($_.detail))" })
        throw ((@("Controlled upstream boundary $($report.outcome): $($report.cause)") +
                $details) -join [Environment]::NewLine)
    }
    $registered = $report.registered.added + $report.registered.modified +
        $report.registered.deleted
    Write-Host "Controlled upstream boundary: $registered registered file(s)."
}
