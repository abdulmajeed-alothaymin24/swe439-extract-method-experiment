param(
    [Parameter(Mandatory=$true)][string]$PmdHome,
    [string]$CkJar = "",
    [string]$MavenCommand = "mvn"
)
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
if ($CkJar -eq "") { $CkJar = Join-Path $PSScriptRoot "vendor\ck-0.7.1-SNAPSHOT-jar-with-dependencies.jar" }
$CkJar = (Resolve-Path $CkJar).Path
$Pmd = Join-Path $PmdHome "bin\pmd.bat"
if (!(Test-Path $Pmd)) { throw "PMD launcher not found: $Pmd" }
$Stamp = Get-Date -Format "yyyyMMdd-HHmmss-fff"
$RunDirectory = Join-Path $Root ("rechecks\" + $Stamp)
New-Item -ItemType Directory -Force -Path $RunDirectory | Out-Null

function Invoke-Logged {
    param([string]$Executable, [string[]]$Arguments, [string]$LogPath)
    # Native stderr is captured together with stdout without interpreting PMD's progress as errors.
    $OldPreference = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    & $Executable @Arguments *> $LogPath
    $NativeExit = $LASTEXITCODE
    $ErrorActionPreference = $OldPreference
    if ($NativeExit -ne 0) { throw "Command failed (exit $NativeExit). Read $LogPath" }
}

Invoke-Logged "java" @("-version") (Join-Path $RunDirectory "java-version.log")
Invoke-Logged $MavenCommand @("-version") (Join-Path $RunDirectory "maven-version.log")
Invoke-Logged $Pmd @("--version") (Join-Path $RunDirectory "pmd-version.log")
if (!(Select-String -Path (Join-Path $RunDirectory "pmd-version.log") -Pattern 'PMD 7\.29\.0' -Quiet)) { throw "This study requires PMD 7.29.0" }
Get-FileHash -Algorithm SHA256 $CkJar | Format-List | Out-File (Join-Path $RunDirectory "ck-sha256.txt")
$Projects = @("library-management", "clinic-appointments", "event-ticketing")
foreach ($Slug in $Projects) {
    $ProjectDirectory = Join-Path $Root $Slug
    $Output = Join-Path $RunDirectory $Slug
    New-Item -ItemType Directory -Force -Path $Output, (Join-Path $Output "ck") | Out-Null
    Push-Location $ProjectDirectory
    try {
        Write-Host "Validating $Slug"
        Invoke-Logged $MavenCommand @("-B", "clean", "verify") (Join-Path $Output "maven.log")
        Invoke-Logged "java" @("-jar", "target\$Slug-1.0.0-baseline.jar") (Join-Path $Output "demo.log")
        Invoke-Logged $Pmd @("check", "-d", "src\main\java", "--aux-classpath", "target\classes", "--use-version", "java-21", "-R", "category/java/design.xml/GodClass", "-f", "xml", "-r", (Join-Path $Output "pmd-godclass.xml"), "--no-cache", "--no-fail-on-violation") (Join-Path $Output "pmd.log")
        Invoke-Logged $Pmd @("cpd", "-d", "src\main\java", "--minimum-tokens", "40", "--language", "java", "--format", "xml", "--report-file", (Join-Path $Output "cpd-40.xml"), "--no-fail-on-violation") (Join-Path $Output "cpd.log")
        Invoke-Logged "java" @("-jar", $CkJar, "src\main\java", "false", "0", "true", (Join-Path $Output "ck")) (Join-Path $Output "ck.log")
        Invoke-Logged "java" @((Join-Path $PSScriptRoot "Measure.java"), "src\main\java", (Join-Path $Output "course")) (Join-Path $Output "course.log")
        [xml]$GodReport = Get-Content -Raw (Join-Path $Output "pmd-godclass.xml")
        [xml]$CloneReport = Get-Content -Raw (Join-Path $Output "cpd-40.xml")
        $GodFindings = @($GodReport.SelectNodes("//*[local-name()='violation' and @rule='GodClass']"))
        $CloneFindings = @($CloneReport.SelectNodes("//*[local-name()='duplication' and number(@tokens) >= 40]"))
        $ToolErrors = @($GodReport.SelectNodes("//*[local-name()='error' or local-name()='configerror']")) + @($CloneReport.SelectNodes("//*[local-name()='error']"))
        if ($ToolErrors.Count -gt 0) { throw "Static-analysis error in $Slug" }
        if ($GodFindings.Count -lt 1 -or $CloneFindings.Count -lt 1) { throw "Required smell not found in $Slug" }
        Copy-Item -Recurse "target\surefire-reports" (Join-Path $Output "junit")
        $Types = @(Import-Csv (Join-Path $Output "course\class-inventory.csv"))
        $Expected = 27
        if ($Slug -eq "library-management") { $Expected = 26 }
        if (@($Types | Where-Object { $_.kind -eq "CLASS" }).Count -ne $Expected) { throw "Regular-class count mismatch in $Slug" }
        if (@(Import-Csv (Join-Path $Output "ck\class.csv")).Count -ne $Types.Count) { throw "Incomplete CK output in $Slug" }
        Write-Host "$Slug passed. Review the XML reports and metric CSVs in $Output"
    }
    finally { Pop-Location }
}
Write-Host "Finished. New results: $RunDirectory"
Write-Host "Original baseline reports were preserved."
