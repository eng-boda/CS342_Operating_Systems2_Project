param(
    [Parameter(Mandatory = $true)]
    [string]$Name
)

$ErrorActionPreference = "Stop"

# Project paths
$ProjectRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
Set-Location $ProjectRoot

$AppSource = Join-Path $ProjectRoot "src\app"

# Validate package name
$Parts = $Name -split '\.'

foreach ($Part in $Parts) {
    if ($Part -notmatch '^[a-zA-Z_$][a-zA-Z0-9_$]*$') {
        throw "Invalid package name: $Name"
    }
}

# Resolve package directory
$PackagePath = $AppSource

foreach ($Part in $Parts) {
    $PackagePath = Join-Path $PackagePath $Part
}

# Check whether package already exists
if (Test-Path $PackagePath -PathType Container) {
    Write-Host "Package already exists: $Name"
    exit 0
}

# Create package
New-Item -ItemType Directory -Path $PackagePath -Force | Out-Null

Write-Host "Package created: app.$Name"
