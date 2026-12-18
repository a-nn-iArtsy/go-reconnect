param([string] $Sdk = $env:ANDROID_HOME)
$ErrorActionPreference = 'Stop'
if (!$Sdk) { $Sdk = Join-Path $env:USERPROFILE 'scoop\apps\android-clt\current' }
$platform = Join-Path $Sdk 'platforms\android-37.0\android.jar'
$tools = Join-Path $Sdk 'build-tools\36.0.0'
$run = Join-Path $PSScriptRoot ('build\' + [guid]::NewGuid().ToString('N'))
$signing = Join-Path $env:USERPROFILE '.android\go-reconnect-preview'
$secret = Join-Path $signing 'local.dpapi'
$storeFile = Join-Path $signing 'debug.p12'

function Invoke-GoBuild {
    param([string] $Command, [string[]] $Arguments)
    & $Command @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Command failed with exit code $LASTEXITCODE" }
}

New-Item -ItemType Directory -Path "$run\classes", "$run\tests" | Out-Null
Push-Location $PSScriptRoot
try {
    Invoke-GoBuild javac @('-d', "$run\tests", 'src\Policy.java', 'src\Keyboard.java', 'tests\PolicyTest.java', 'tests\KeyboardTest.java')
    Invoke-GoBuild java @('-ea', '-cp', "$run\tests", 'local.shadow.goreconnect.PolicyTest')
    Invoke-GoBuild java @('-ea', '-cp', "$run\tests", 'local.shadow.goreconnect.KeyboardTest')
    $sources = (Get-ChildItem -Path 'src\*.java').FullName
    Invoke-GoBuild javac (@('--release','11','-encoding','UTF-8','-classpath',$platform,'-d',"$run\classes") + $sources)
    Invoke-GoBuild jar @('cf',"$run\app.jar",'-C',"$run\classes",'.')
    # Build-tools 36 emits DEX for API 36. The manifest and compile SDK require Android 17.
    Invoke-GoBuild "$tools\d8.bat" @('--lib',$platform,'--min-api','36','--output',$run,"$run\app.jar")
    Invoke-GoBuild "$tools\aapt2.exe" @('compile','--dir','res','-o',"$run\res.zip")
    Invoke-GoBuild "$tools\aapt2.exe" @('link','-I',$platform,'--manifest','AndroidManifest.xml','-A','assets','-o',"$run\base.apk","$run\res.zip")
    Set-Location -LiteralPath $run
    Invoke-GoBuild "$tools\aapt.exe" @('add','base.apk','classes.dex')
    Invoke-GoBuild "$tools\zipalign.exe" @('4','base.apk','aligned.apk')

    # Keep the local signing identity out of the checkout. Windows protects its passphrase.
    if (!(Test-Path -LiteralPath $secret)) {
        if (Test-Path -LiteralPath $storeFile) { throw 'Existing signing key is missing its local password file.' }
        New-Item -ItemType Directory -Force -Path $signing | Out-Null
        $localSecret = ConvertTo-SecureString ([guid]::NewGuid().ToString('N')) -AsPlainText -Force
        ConvertFrom-SecureString $localSecret | Out-File -LiteralPath $secret -NoClobber
    }
    $protected = Get-Content -LiteralPath $secret | ConvertTo-SecureString
    $env:GO_LOCAL_SIGNING = [PSCredential]::new('local',$protected).GetNetworkCredential().Password
    if (!(Test-Path -LiteralPath $storeFile)) {
        Invoke-GoBuild keytool @('-genkeypair','-storetype','PKCS12','-keystore',$storeFile,'-alias','go-local',
            '-storepass:env','GO_LOCAL_SIGNING','-keyalg','RSA','-keysize','3072','-validity','10000','-dname','CN=GO Reconnect Local')
    }
    Invoke-GoBuild "$tools\apksigner.bat" @('sign','--ks',$storeFile,'--ks-pass','env:GO_LOCAL_SIGNING','--out','GO-Reconnect-Preview.apk','aligned.apk')
    Invoke-GoBuild "$tools\apksigner.bat" @('verify','--verbose','GO-Reconnect-Preview.apk')
    Invoke-GoBuild "$tools\zipalign.exe" @('-c','4','GO-Reconnect-Preview.apk')
    Copy-Item -LiteralPath 'GO-Reconnect-Preview.apk' -Destination "$PSScriptRoot\build\GO-Reconnect-Preview.apk"
    Get-FileHash -Algorithm SHA256 -LiteralPath "$PSScriptRoot\build\GO-Reconnect-Preview.apk" | Format-List
} finally {
    $env:GO_LOCAL_SIGNING = $null
    Pop-Location
}
