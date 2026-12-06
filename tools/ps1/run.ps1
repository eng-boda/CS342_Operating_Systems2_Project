$ErrorActionPreference = "Stop"

# Project paths
$ProjectRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
Set-Location $ProjectRoot

$Dist = Join-Path $ProjectRoot "dist"

# Build application first
& (Join-Path $PSScriptRoot "build.ps1")

# Execute application
& java -cp $Dist app.Main

if ($LASTEXITCODE -ne 0) {
    throw "Application execution failed!"
}