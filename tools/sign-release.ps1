param([switch]$Initialize,[string]$Output)
$ErrorActionPreference='Stop'
if (!$IsWindows -and $env:OS -ne 'Windows_NT') { throw 'Requires Windows DPAPI' }
$root=Split-Path $PSScriptRoot -Parent
$dir=Join-Path $env:LOCALAPPDATA 'STRIDE\upload'
$key=Join-Path $dir 'stride-upload.p12'
$vault=Join-Path $dir 'stride-upload.dpapi'
$jdk=Join-Path $env:JAVA_HOME 'bin'
$aliasName='stride-upload'
try {
    if($Initialize) {
        if((Test-Path $key) -or (Test-Path $vault)){throw 'Existing signing identity. Do not overwrite.'}
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
        $bytes=New-Object byte[] 32
        [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
        $env:STRIDE_UPLOAD_PASS=[Convert]::ToBase64String($bytes)
        ConvertTo-SecureString $env:STRIDE_UPLOAD_PASS -AsPlainText -Force | ConvertFrom-SecureString | Set-Content -LiteralPath $vault -Encoding ascii
        & "$jdk\keytool.exe" -genkeypair -keystore $key -storetype PKCS12 -storepass:env STRIDE_UPLOAD_PASS -alias $aliasName -keyalg RSA -keysize 3072 -validity 10950 -dname 'CN=STRIDE Upload'
        if($LASTEXITCODE -ne 0){throw 'Upload key creation failed'}
    }
    if($Output) {
        $source=Join-Path $root 'app\build\outputs\bundle\release\app-release.aab'
        if(Test-Path -LiteralPath $Output){throw 'Choose a new output filename'}
        $protected=Get-Content -LiteralPath $vault | ConvertTo-SecureString
        $env:STRIDE_UPLOAD_PASS=[Net.NetworkCredential]::new('', $protected).Password
        & "$jdk\jarsigner.exe" -keystore $key -storepass:env STRIDE_UPLOAD_PASS -signedjar $Output $source $aliasName
        if($LASTEXITCODE -ne 0){throw 'Signing failed'}
        & "$jdk\jarsigner.exe" -verify -strict -keystore $key -storepass:env STRIDE_UPLOAD_PASS $Output $aliasName
        if($LASTEXITCODE -ne 0){throw 'Signature verification failed'}
        (Get-FileHash -LiteralPath $Output -Algorithm SHA256).Hash | Set-Content "$Output.sha256" -Encoding ascii
    }
} finally {
    $env:STRIDE_UPLOAD_PASS=$null
}
