$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$Failures = @()
foreach ($Slug in @("library-management", "clinic-appointments", "event-ticketing")) {
    $ProjectDirectory = Join-Path $Root $Slug
    $Manifest = Import-Csv (Join-Path $ProjectDirectory "baseline\source-sha256.csv")
    foreach ($Entry in $Manifest) {
        $Path = Join-Path $ProjectDirectory $Entry.path
        if (!(Test-Path $Path)) { $Failures += "$Slug/$($Entry.path): missing"; continue }
        $Actual = (Get-FileHash -Algorithm SHA256 $Path).Hash.ToLowerInvariant()
        if ($Actual -ne $Entry.sha256) { $Failures += "$Slug/$($Entry.path): changed" }
    }
}
if ($Failures.Count -gt 0) { $Failures | Write-Output; throw "Baseline has changed. Compare source before measuring." }
Write-Host "All baseline production sources, tests, and Maven files match their frozen SHA-256 manifests."
