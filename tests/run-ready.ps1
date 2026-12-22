# See PREVIEW.md for the Robolectric and JUnit classpath.
param([Parameter(Mandatory)][string]$Libraries, [string]$Sdk = $env:ANDROID_HOME)
$ErrorActionPreference = 'Stop'
$libs = (Resolve-Path -LiteralPath $Libraries).Path
$platform = Join-Path $Sdk 'platforms\android-37.0\android.jar'
if (!(Test-Path $platform)) { throw 'Missing Android API 37 platform' }
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    $out = "build\tests-$([guid]::NewGuid().ToString('N'))"
    New-Item -ItemType Directory -Path $out, 'build\checks' -Force | Out-Null
    $sources = (Get-ChildItem -Path 'src\*.java').FullName
    & javac -encoding UTF-8 -cp "$platform;$libs\*" -d $out @sources tests\ReadySetupTest.java
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed' }
    & java -ea -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Xmx900m '-Dfile.encoding=UTF-8' -cp "$out;$libs\*;$platform" org.junit.runner.JUnitCore local.shadow.goreconnect.ReadySetupTest
    if ($LASTEXITCODE -ne 0) { throw 'Setup simulations failed' }
} finally {
    Pop-Location
}
