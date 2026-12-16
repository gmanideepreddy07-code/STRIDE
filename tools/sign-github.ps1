param([Parameter(Mandatory=$true)][string]$Destination)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$dir=Join-Path $env:LOCALAPPDATA 'STRIDE\upload'
$key=Join-Path $dir 'stride-upload.p12'
$vault=Join-Path $dir 'stride-upload.dpapi'
$tools=Join-Path $env:LOCALAPPDATA 'Android\Sdk\build-tools\36.0.0'
$sign=Join-Path $tools 'apksigner.bat'
$artifacts=Join-Path $root 'app\build\outputs\apk'
$primary=Join-Path $Destination 'STRIDE.apk'
$legacy=Join-Path $Destination 'STRIDE-legacy.apk'
if((Test-Path $primary) -or (Test-Path $legacy)){throw 'Use a fresh version folder'}
New-Item -ItemType Directory -Path $Destination -Force | Out-Null
try {
    $protected=Get-Content -LiteralPath $vault | ConvertTo-SecureString
    $env:STRIDE_UPLOAD_PASS=[Net.NetworkCredential]::new('', $protected).Password
    & $sign sign --ks $key --ks-key-alias stride-upload --ks-pass env:STRIDE_UPLOAD_PASS --v4-signing-enabled false --out $primary "$artifacts\release\app-release-unsigned.apk"
    if($LASTEXITCODE -ne 0){throw 'APK signing failed'}
} finally { $env:STRIDE_UPLOAD_PASS=$null }
Copy-Item -LiteralPath "$artifacts\legacy\app-legacy.apk" -Destination $legacy
foreach($apk in @($primary,$legacy)) {
    $cert=& $sign verify --print-certs $apk
    if($LASTEXITCODE -ne 0){throw 'APK verification failed'}
    $expected=if($apk -eq $primary){'4c4a062655742da9648d913e334ed0b320838b13'}else{'f5784554725bb8e5b5211d810d156cde82e3456b'}
    if(!($cert -match "SHA-1 digest: $expected")){throw 'Wrong certificate'}
    $info=& "$tools\aapt.exe" dump badging $apk
    if($LASTEXITCODE -ne 0 -or ($info -match 'application-debuggable') -or !($info -match 'android.permission.REQUEST_INSTALL_PACKAGES') -or !($info -match "package: name='app.stride.demo'")){throw 'Wrong distribution build'}
    $info | Select-String '^package:' 
    Get-FileHash -LiteralPath $apk
}