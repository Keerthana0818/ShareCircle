<#
.SYNOPSIS
  Compiles ShareCircle Java sources, builds ShareCircle.war, and optionally deploys to Tomcat.
#>
param(
    [string]$TomcatHome = "D:\Java Project\_runtime\apache-tomcat-10.1.63",
    [string]$JavaBin = "C:\Users\EIN\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_25.0.5.v20261030-0959\jre\bin",
    [switch]$Deploy
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$Javac = Join-Path $JavaBin "javac.exe"
$Jar = Join-Path $JavaBin "jar.exe"
if (!(Test-Path $Jar)) { $Jar = $null }

$StageDir = Join-Path $ProjectRoot "build\war-stage"
$ClassesDir = Join-Path $StageDir "WEB-INF\classes"
$WarPath = Join-Path $ProjectRoot "build\ShareCircle.war"

if (Test-Path $StageDir) { Remove-Item -Recurse -Force $StageDir }
New-Item -ItemType Directory -Force -Path $ClassesDir | Out-Null

# Copy webapp assets and resources
Copy-Item -Path "$ProjectRoot\src\main\webapp\*" -Destination $StageDir -Recurse -Force
Copy-Item -Path "$ProjectRoot\src\main\resources\*" -Destination $ClassesDir -Recurse -Force

# Compile Java sources
$TomcatLib = Join-Path $TomcatHome "lib"
$AppLib = Join-Path $ProjectRoot "src\main\webapp\WEB-INF\lib"
$Classpath = "$TomcatLib\*;$AppLib\*"
$JavaFiles = Get-ChildItem -Path "$ProjectRoot\src\main\java" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }

Write-Host "Compiling $($JavaFiles.Count) Java source files..."
& $Javac --release 17 -encoding UTF-8 -cp $Classpath -d $ClassesDir $JavaFiles
if ($LASTEXITCODE -ne 0) { throw "Compilation failed." }

# Also update Eclipse build/classes for convenience
$EclipseClasses = Join-Path $ProjectRoot "build\classes"
New-Item -ItemType Directory -Force -Path $EclipseClasses | Out-Null
Copy-Item -Path "$ClassesDir\*" -Destination $EclipseClasses -Recurse -Force

# Package WAR using jar or ZipFile
if ($Jar) {
    & $Jar -cf $WarPath -C $StageDir .
} else {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    if (Test-Path $WarPath) { Remove-Item $WarPath -Force }
    [System.IO.Compression.ZipFile]::CreateFromDirectory($StageDir, $WarPath)
}

Write-Host "Built WAR: $WarPath"

if ($Deploy) {
    $Webapps = Join-Path $TomcatHome "webapps"
    $Exploded = Join-Path $Webapps "ShareCircle"
    if (Test-Path $Exploded) { Remove-Item -Recurse -Force $Exploded }
    Copy-Item -Path $StageDir -Destination $Exploded -Recurse -Force
    Write-Host "Deployed exploded app to: $Exploded"
}
