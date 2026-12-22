param([string]$Sdk = $env:ANDROID_HOME)
$ErrorActionPreference = 'Stop'
if (!$Sdk) { $Sdk = Join-Path $env:USERPROFILE 'scoop\apps\android-clt\current' }
$platform = Join-Path $Sdk 'platforms\android-37.0\android.jar'
if (!(Test-Path -LiteralPath $platform)) { throw 'Specify the Android 17 SDK root with -Sdk.' }

Push-Location (Join-Path $PSScriptRoot '..\..')
try {
    $work = Join-Path $PWD ('build\setup-tests-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Force -Path $work, 'build\checks' | Out-Null
    Copy-Item -LiteralPath "$PSScriptRoot\build.gradle", "$PSScriptRoot\settings.gradle" -Destination $work
    gradle -p $work --no-daemon --max-workers=2 collectQA
    if ($LASTEXITCODE) { throw 'Gradle failed to resolve the simulation dependencies.' }
    $classpath = "$platform;$work\classes;$work\libs\*"
    javac -encoding UTF-8 -classpath $classpath -d "$work\classes" src\*.java "$PSScriptRoot\SetupTest.java"
    if ($LASTEXITCODE) { throw 'Could not compile the Android simulation tests.' }
    java '-Drobolectric.dependency.repo.url=https://repo.maven.apache.org/maven2' -cp $classpath org.junit.runner.JUnitCore local.shadow.goreconnect.SetupTest
    if ($LASTEXITCODE) { throw 'Android simulation tests failed.' }
} finally {
    Pop-Location
}
