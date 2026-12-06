param(
    [Parameter(Mandatory = $true)]
    [string]$TestClass
)

$ErrorActionPreference = "Stop"

# Project paths
$ProjectRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
Set-Location $ProjectRoot

$TestSource = Join-Path $ProjectRoot "src\test"
$Dist       = Join-Path $ProjectRoot "dist"
$TestOutput = Join-Path $Dist "test"

# Parse input: member.classname
$Parts = $TestClass -split '\.', 2

if ($Parts.Count -ne 2) {
    throw "Invalid test format. Use: make test member.classname"
}

$Member    = $Parts[0]
$ClassName = $Parts[1]

if ($Member -notmatch '^[a-zA-Z0-9_]+$' -or
    $ClassName -notmatch '^[a-zA-Z_$][a-zA-Z0-9_$]*$') {
    throw "Invalid test format. Expected: member.classname"
}

# Source file: src/test/<member>/<class>.java
$MemberSource = Join-Path $TestSource $Member
$TestFile     = Join-Path $MemberSource "$ClassName.java"

# Package: test.<member>
$FullTestClass = "test.$Member.$ClassName"

# Compiled class: dist/test/test/<member>/<class>.class
$MemberOutput  = Join-Path $TestOutput "test\$Member"
$TestClassFile = Join-Path $MemberOutput "$ClassName.class"

# Validate source directory and file
if (-not (Test-Path $MemberSource -PathType Container)) {
    throw "Test member directory not found: $MemberSource"
}

if (-not (Test-Path $TestFile -PathType Leaf)) {
    throw "Test file not found: $TestFile"
}

# Build application first
& (Join-Path $PSScriptRoot "build.ps1")

# Create test output directory
New-Item -ItemType Directory -Force -Path $TestOutput | Out-Null

# Check whether compilation is necessary
$NeedsCompilation = $true

if (Test-Path $TestClassFile) {
    $SourceTime = (Get-Item $TestFile).LastWriteTime
    $ClassTime  = (Get-Item $TestClassFile).LastWriteTime

    if ($ClassTime -ge $SourceTime) {
        $NeedsCompilation = $false
    }
}

# Compile test if needed
if ($NeedsCompilation) {
    & javac -cp $Dist -d $TestOutput $TestFile

    if ($LASTEXITCODE -ne 0) {
        throw "Test compilation failed!"
    }
}

# Execute test
& java -cp "$Dist;$TestOutput" $FullTestClass

if ($LASTEXITCODE -ne 0) {
    throw "Test execution failed!"
}

