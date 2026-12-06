param(
    [Parameter(Mandatory = $true)]
    [string]$Name
)

$ErrorActionPreference = "Stop"

# Project paths
$ProjectRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
Set-Location $ProjectRoot

$AppSource = Join-Path $ProjectRoot "src\app"

# Parse: package.filename
$LastDot = $Name.LastIndexOf('.')

if ($LastDot -le 0 -or $LastDot -eq ($Name.Length - 1)) {
    throw "Invalid format. Use: make java package.ClassName"
}

$PackageName = $Name.Substring(0, $LastDot)
$ClassName   = $Name.Substring($LastDot + 1)

# Validate package segments
$PackageParts = $PackageName -split '\.'

foreach ($Part in $PackageParts) {
    if ($Part -notmatch '^[a-zA-Z_$][a-zA-Z0-9_$]*$') {
        throw "Invalid package name: $PackageName"
    }
}

# Validate class name
if ($ClassName -notmatch '^[a-zA-Z_$][a-zA-Z0-9_$]*$') {
    throw "Invalid class name: $ClassName"
}

# Resolve package directory
$PackagePath = $AppSource

foreach ($Part in $PackageParts) {
    $PackagePath = Join-Path $PackagePath $Part
}

# Package must already exist
if (-not (Test-Path $PackagePath -PathType Container)) {
    throw "Package does not exist: app.$PackageName. Create it first using: make package $PackageName"
}

# Resolve Java file
$JavaFile = Join-Path $PackagePath "$ClassName.java"

# Do not overwrite existing files
if (Test-Path $JavaFile) {
    throw "Java file already exists: $JavaFile"
}

# Generate Java source
$PackageDeclaration = "app.$PackageName"

$Content = @"
package $PackageDeclaration;

public class $ClassName {

}
"@

[System.IO.File]::WriteAllText(
    $JavaFile,
    $Content,
    [System.Text.UTF8Encoding]::new($false)
)

Write-Host "Java file created: $JavaFile"
