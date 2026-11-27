#requires -Version 7.2
# Read-only validation of the single live workspace authority; never a second catalog.
function Assert-GeoCeDGLiveWorkspaceProfile {
    param([Parameter(Mandatory)] [string]$RepositoryRoot)
    $profilePath = Join-Path $RepositoryRoot "apps/geocedg/application-profile.yml"
    $schemaPath = Join-Path $RepositoryRoot "geocedg/specs/ui/application-profile.schema.json"
    $text = [IO.File]::ReadAllText($profilePath, [Text.UTF8Encoding]::new($false, $true))
    if (-not (Test-Json -Json $text -SchemaFile $schemaPath -ErrorAction Stop)) {
        throw "Live GeoCeDG profile does not satisfy its schema-v2 authority."
    }
    $profile = $text | ConvertFrom-Json -Depth 100 -AsHashtable
    if ($profile.schema_version -ne 2 -or $profile.profile_id -cne "geocedg-desktop" -or
        $profile.application.name -cne "GeoCeDG" -or $profile.application.preferences_key -cne "geocedg" -or
        $profile.application.windows_app_id -cne "org.geocedg.desktop" -or
        $profile.live_profile.path -cne "apps/geocedg/application-profile.yml" -or
        $profile.live_profile.schema_version -ne 2 -or
        $profile.live_profile.policy -cne "single-live-runtime-authority") {
        throw "GeoCeDG live profile identity/single-authority contract differs."
    }
    if ($profile.serialization.app_code -cne "classic" -or
        $profile.serialization.native_extension -cne ".cedg" -or
        $profile.serialization.compatibility_extension -cne ".ggb" -or
        $profile.serialization.policy -cne "preserve-approved-r2-contract") {
        throw "Workspace migration must preserve R2 native/Classic serialization."
    }
    $actionIds = @($profile.actions.id)
    $clusterIds = @($profile.clusters.id)
    $familyIds = @($profile.taxonomy.broad_families.id)
    if (@($actionIds | Sort-Object -Unique -CaseSensitive).Count -ne $actionIds.Count -or
        $clusterIds.Count -ne 18 -or @($clusterIds | Sort-Object -Unique -CaseSensitive).Count -ne 18 -or
        $familyIds.Count -ne 11 -or @($familyIds | Sort-Object -Unique -CaseSensitive).Count -ne 11) {
        throw "GeoCeDG workspace requires unique live action IDs, 11 families and 18 clusters."
    }
    $candidate = Get-Content -Raw (Join-Path $RepositoryRoot "geocedg/specs/ui/application-profile-v2.candidate.yml") |
        ConvertFrom-Json -Depth 100
    # The planning catalog is the historical 110-action G9U1 baseline. The two
    # later actions are the bounded, author-approved POST-G9U1-A7 amendment;
    # their complete runtime records remain owned by the single live profile.
    $postG9U1A7ActionIds = @(
        "navigation.zoom-factor-in",
        "navigation.zoom-factor-out"
    )
    # PRE-G9B-R4 authoring tools, authorized for implementation on 2026-09-30;
    # geocedg/specs/ui/spline-v2-and-ordered-list-authoring.md owns their contract.
    $preG9BR4ActionIds = @(
        "semantic.spline-v2.create-degree",
        "semantic.spline-v2.create-closed",
        "construction.list-from-selection"
    )
    # PRE-G9B-R6-plus-A-1 working-layer mode, authorized for implementation on
    # 2026-10-02; its canonical prompt and the A author-decision record own its contract.
    $preG9BR6PlusA1ActionIds = @(
        "construction.working-layer"
    )
    # PRE-G9B-R6-plus-B File/Export surface and session export-area actions,
    # authorized for implementation on 2026-10-02; its canonical prompt and the
    # B author-decision record own their contract.
    $preG9BR6PlusBActionIds = @(
        "export.picture",
        "export.pstricks",
        "export.pgf",
        "export.asymptote",
        "export.area.define-rectangle",
        "export.area.use-export-points",
        "export.area.show",
        "export.area.clear"
    )
    # PRE-G9B-R6-plus-D1 Document units action, authorized for implementation on
    # 2026-10-03; its canonical prompt and the D1 preparation closeout record
    # (DQ-D1-1) own its contract.
    $preG9BR6PlusD1ActionIds = @(
        "document.units"
    )
    # PRE-G9B-R6-plus-E2 native dimension tools, authorized for implementation on
    # 2026-10-08; its canonical prompt and the E2 authorization record own their contract.
    $preG9BR6PlusE2ActionIds = @(
        "measure.aligned-dimension",
        "measure.linear-dimension"
    )
    # PRE-G9B-R6-plus-E3 ISO A sheet actions, authorized for implementation on
    # 2026-10-10; its canonical prompt and the E3 author-decision record own their contract.
    $preG9BR6PlusE3ActionIds = @(
        "presentation.iso-a-border",
        "export.area.iso-a",
        "export.area.use-iso-a-border"
    )
    # PRE-G9B-R6-plus-F1 orientation-cue preference action, authorized for implementation
    # on 2026-10-11; its canonical prompt and the F1 author-decision record own its contract.
    $preG9BR6PlusF1ActionIds = @(
        "presentation.orientation-cue"
    )
    # PRE-G9B-R6-plus-F3 File insert actions, authorized for implementation on 2026-10-13;
    # the F3 author design closeout and implementation authorization records own their contract.
    $preG9BR6PlusF3ActionIds = @(
        "document.insert-file",
        "document.apply-styles"
    )
    # CU7 M08-S-R2 Desktop: explicitly authorized implementation, pending final
    # independent review and author smoke. Only this new action is admitted;
    # the single live profile continues to own its full runtime record.
    $cu7M08SReferenceActionIds = @("semantic.locus-v2.point-from-reference")
    # POST-CU4 authorizes one default-enabled expert document action.
    $expertInsertionActionIds = @("document.insert-expert")
    # CU8-I adopts one experimental Desktop action for Graphics 1.
    $controlLayoutActionIds = @("presentation.control-layout")
    # GeoCeDG 1.2.0 author-approved clipboard image action; G0 reconciles its
    # exact ID while the single live profile owns the complete runtime record.
    $geoCeDG120ClipboardImageActionIds = @("document.insert-clipboard-image")
    # PRE-G9B-MAINT-A-DXF0, authorized by the author on 2026-11-24: one read-only File
    # action importing DXF SPLINE references into the document session (R-a).
    $maintADxf0ActionIds = @("import.dxf-reference")
    # PRE-G9B-MAINT-INTEROP-UX-R1: action authorized by the author (encargo A §6.1); catalog
    # change authorized by the author as D-UX-3 (resolución focal, 2026-11-27). One read-only
    # File > Insert action opening the existing reference manager.
    $interopUxR1ActionIds = @("import.dxf-reference-manager")
    $approvedIds = @($candidate.actions.id + $postG9U1A7ActionIds + $preG9BR4ActionIds +
        $preG9BR6PlusA1ActionIds + $preG9BR6PlusBActionIds + $preG9BR6PlusD1ActionIds +
        $preG9BR6PlusE2ActionIds + $preG9BR6PlusE3ActionIds + $preG9BR6PlusF1ActionIds +
        $preG9BR6PlusF3ActionIds + $cu7M08SReferenceActionIds +
        $expertInsertionActionIds + $controlLayoutActionIds +
        $geoCeDG120ClipboardImageActionIds + $maintADxf0ActionIds +
        $interopUxR1ActionIds | Sort-Object -CaseSensitive)
    $liveIds = @($actionIds | Sort-Object -CaseSensitive)
    if (@(Compare-Object $approvedIds $liveIds -CaseSensitive).Count -ne 0) {
        throw "Live action IDs differ from the G9U1 catalog plus its approved amendments and the authorized Desktop actions."
    }
    $featureIds = @($profile.features.id)
    $approvedFeatures = @($candidate.features) + @(@{
        id = "cedg.document.expert-insertion"
        source = "geocedg/features/stable.yml"
        enabled_by_default = $true
    }, @{
        id = "cedg.presentation.control-layout"
        source = "geocedg/features/experimental.yml"
        enabled_by_default = $true
    })
    if ($featureIds.Count -ne $approvedFeatures.Count -or
        @($featureIds | Sort-Object -Unique -CaseSensitive).Count -ne $featureIds.Count) {
        throw "Live feature records are missing, extra or duplicated."
    }
    foreach ($approvedFeature in $approvedFeatures) {
        $liveFeature = @($profile.features | Where-Object { $_.id -ceq $approvedFeature.id })
        if ($liveFeature.Count -ne 1 -or
            $liveFeature[0].source -cne $approvedFeature.source -or
            $liveFeature[0].enabled_by_default -ne $approvedFeature.enabled_by_default) {
            throw "Live feature identity/source/default differs: $($approvedFeature.id)"
        }
    }
    $expertAction = $profile.actions | Where-Object id -CEQ "document.insert-expert"
    if ($expertAction.maturity -cne "stable" -or
        $expertAction.target.symbol -cne "geocedg.document.insert-expert" -or
        ($expertAction.feature_requirements -join ",") -cne "cedg.document.expert-insertion") {
        throw "Expert insertion must retain its separate, feature-controlled action."
    }
    $controlLayoutAction = $profile.actions | Where-Object id -CEQ "presentation.control-layout"
    if ($controlLayoutAction.maturity -cne "experimental" -or
        $controlLayoutAction.target.symbol -cne "geocedg.presentation.control-layout" -or
        ($controlLayoutAction.feature_requirements -join ",") -cne "cedg.presentation.control-layout") {
        throw "Control layout must retain its experimental, feature-controlled action."
    }
    $dxfReferenceAction = $profile.actions | Where-Object id -CEQ "import.dxf-reference"
    # PRE-G9B-MAINT-A-DXF0-R1 (author decision of 2026-11-25): stable, without a feature flag,
    # bounded to the implemented contract (session references R-a).
    if ($dxfReferenceAction.maturity -cne "stable" -or
        @($dxfReferenceAction.feature_requirements).Count -ne 0 -or
        $dxfReferenceAction.target.symbol -cne "geocedg.import.dxf-reference" -or
        $dxfReferenceAction.effect_profile_id -cne "read-only") {
        throw "The DXF reference import must stay a read-only stable action without a feature flag."
    }
    $dxfReferenceManagerAction = $profile.actions | Where-Object id -CEQ "import.dxf-reference-manager"
    if ($dxfReferenceManagerAction.maturity -cne "stable" -or
        @($dxfReferenceManagerAction.feature_requirements).Count -ne 0 -or
        $dxfReferenceManagerAction.target.symbol -cne "geocedg.import.dxf-reference-manager" -or
        $dxfReferenceManagerAction.effect_profile_id -cne "read-only") {
        throw "The DXF reference manager access must stay a read-only stable action without a feature flag."
    }
    if ($profile.product_policies.continuity.value -ne $false -or
        $profile.product_policies.continuity.locked -ne $true -or
        $profile.product_policies.materialization.kernel_recompute_creates_new_points -ne $false -or
        $profile.product_policies.materialization.existing_point_reactivation -cne "kernel-dag") {
        throw "GeoCeDG deterministic/materialization policy changed."
    }
    $languages = @($profile.product_policies.languages.offered | Sort-Object -CaseSensitive)
    if (($languages -join ",") -cne "en,es" -or $profile.product_policies.languages.fallback -cne "en") {
        throw "GeoCeDG product languages must be EN/ES with deterministic English fallback."
    }
    return $profile
}

function Assert-GeoCeDGProfileResourcePackaging {
    param([Parameter(Mandatory)] [string]$DesktopBuild)
    $resources = [regex]::Matches($DesktopBuild,
        '(?ms)^tasks\.processResources\s*\{(?<body>.*?)^\}')
    if ($resources.Count -ne 1) { throw "Expected one Desktop processResources declaration." }
    $expected = @(
        @{ source = '../../apps/geocedg'; files = @('application-profile.yml', 'application-profile-v1.yml') },
        @{ source = '../../geocedg/specs/ui'; files = @('application-profile.schema.json', 'application-profile-v1.schema.json') }
    )
    foreach ($entry in $expected) {
        $pattern = 'from\(rootProject\.file\("' + [regex]::Escape($entry.source) +
            '"\)\)\s*\{\s*include\((?<files>[^)]*)\)\s*into\("org/geocedg/desktop"\)\s*\}'
        $blocks = [regex]::Matches($resources[0].Groups['body'].Value, $pattern)
        if ($blocks.Count -ne 1) { throw "Missing or ambiguous packaged profile source: $($entry.source)" }
        $arguments = $blocks[0].Groups['files'].Value
        if ($arguments -cnotmatch '^\s*"[^"\r\n]+"\s*,\s*"[^"\r\n]+"\s*$') {
            throw "Profile packaging must use exactly the two declared resource names."
        }
        $files = @([regex]::Matches($arguments, '"(?<file>[^"]+)"') |
            ForEach-Object { $_.Groups['file'].Value } | Sort-Object -CaseSensitive)
        if (@(Compare-Object @($entry.files | Sort-Object -CaseSensitive) $files -CaseSensitive).Count -ne 0) {
            throw "Profile packaging resource selection differs: $($entry.source)"
        }
    }
}

function Assert-GeoCeDGTaskPromptContracts {
    param([Parameter(Mandatory)] [string]$RepositoryRoot,
        [Parameter(Mandatory)] [string[]]$RequiredHeadings)
    # Protected snapshots retain their immutable identity contract. Canonical
    # executable templates use semantic field markers; other legacy prompts
    # retain their existing heading contract until explicitly migrated.
    . (Join-Path $PSScriptRoot 'repository-input-identity.ps1')
    $materialization = Get-GeoCeDGMaterializationConfig $RepositoryRoot
    $prefix = '.github/prompts/tasks/'
    $successor = $prefix + 'g9u1-construction-workspace-after-g9s1-r1.prompt.md'
    $historicalGrammarHeadings = @(
        '# Objective',
        '# Authority and evidence hierarchy',
        '# Scope',
        '# Explicitly forbidden scope',
        '# Architectural placement',
        '# Required design/specification',
        '# Geometric invariants and degeneracies',
        '# Compatibility and serialization',
        '# Required tests and commands',
        '# Required artifacts',
        '# Stop conditions'
    )
    $pins = @{
        'g9u1-construction-workspace-after-g9s1.prompt.md' = @{
            commit = '857de6628489bda0b65a5ba5145e62ca0795fc32'
            blob = 'ae6b2d38bf5849a99576242dcba885b02c284e71'
            lfHash = '2319df211f5ea17880b7041844122afca0f2ddced4c6db1fabddce0d53dfa322'
        }
        'g9u1-construction-workspace-after-g9u0-r6.prompt.md' = @{
            commit = '00982e7e148a634cd57ed928f322774df267d5e3'
            blob = 'd6528bb1432b637eb64406dfda4aba395e86bfb8'
            lfHash = '561546019efc1e1d5e4367ddde73e9a2b0a0d767343eb9348b46d9e9c06f12df'
        }
    }
    Import-Module (Join-Path $PSScriptRoot 'prompt-contract-parser.psm1') -Force
    $promptCatalog = Read-PromptContractCatalog (Join-Path $RepositoryRoot 'geocedg/specs/operations/prompt-contracts.json')
    $promptProfiles = @{}
    foreach ($profile in @($promptCatalog.profiles)) {
        $promptProfiles[[string]$profile.profile_id] = $profile
    }
    $semanticDocuments = @{}
    foreach ($document in @($promptCatalog.documents)) {
        $semanticDocuments[[string]$document.path] = [string]$document.profile
    }
    $prompts = @(Get-ChildItem -LiteralPath (Join-Path $RepositoryRoot $prefix) -Filter '*.prompt.md' -File)
    foreach ($prompt in $prompts) {
        $relative = $prefix + $prompt.Name
        $content = [IO.File]::ReadAllText($prompt.FullName, [Text.UTF8Encoding]::new($false, $true))
        if ($pins.ContainsKey($prompt.Name)) {
            $pin = $pins[$prompt.Name]
            [void](Assert-GeoCeDGMaterializationAttributes -RepositoryRoot $RepositoryRoot `
                -Paths @($relative, $successor) -ConfiguredFilterDrivers $materialization.configuredFilterDrivers)
            if ($prompt.Attributes -band [IO.FileAttributes]::ReparsePoint) {
                throw "Historical prompt cannot be a reparse point: $relative"
            }
            [void](Resolve-GeoCeDGRepositoryIdentityCommit $RepositoryRoot $pin.commit)
            $tree = (ConvertFrom-GeoCeDGRepositoryIdentityGit (Invoke-GeoCeDGRepositoryIdentityGit `
                $RepositoryRoot @('ls-tree', $pin.commit, '--', $relative))).TrimEnd("`r", "`n")
            if ($tree -cne "100644 blob $($pin.blob)`t$relative") {
                throw "Historical prompt checkpoint/path/mode/blob differs: $relative"
            }
            $currentBlob = (ConvertFrom-GeoCeDGRepositoryIdentityGit (Invoke-GeoCeDGRepositoryIdentityGit `
                $RepositoryRoot @('hash-object', "--path=$relative", '--', $relative))).TrimEnd("`r", "`n")
            $lfHash = Get-GeoCeDGRepositoryIdentityHash ($content.Replace("`r`n", "`n").Replace("`r", "`n"))
            if ($currentBlob -cne $pin.blob -or $lfHash -cne $pin.lfHash) {
                throw "Protected historical prompt content changed: $relative"
            }
            $successorFile = Join-Path $RepositoryRoot $successor
            if (-not (Test-Path -LiteralPath $successorFile -PathType Leaf)) {
                throw "Historical prompt requires its explicit active successor: $successor"
            }
            $content = [IO.File]::ReadAllText($successorFile, [Text.UTF8Encoding]::new($false, $true))
            if (-not $content.Contains('Supersedes prospectively only') -or
                -not $content.Contains($prompt.Name) -or -not $content.Contains($pin.commit)) {
                throw "Active successor must explicitly preserve/supersede the protected checkpoint: $relative"
            }
        }
        if ($semanticDocuments.ContainsKey($relative)) {
            $semanticResult = Test-PromptContractDocument -Path $prompt.FullName -Profile $promptProfiles[$semanticDocuments[$relative]]
            if (-not $semanticResult.execution_safe) {
                throw "$relative is missing, duplicating or reordering an execution-safety field."
            }
            continue
        }
        $headings = if ($pins.ContainsKey($prompt.Name) -or $relative -ceq $successor) {
            $historicalGrammarHeadings
        } else {
            $RequiredHeadings
        }
        foreach ($heading in $headings) {
            if (-not [regex]::IsMatch($content, "(?m)^$([regex]::Escape($heading))\r?$")) {
                throw "$relative or its required active successor is missing heading '$heading'."
            }
        }
    }
}
