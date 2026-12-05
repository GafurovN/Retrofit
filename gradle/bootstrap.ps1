$ErrorActionPreference = 'Stop'
$homeDir = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { Join-Path $env:USERPROFILE '.gradle' }
$dest = Join-Path $homeDir 'retrofitlab-bootstrap'
$exe = Join-Path $dest 'gradle-8.9\bin\gradle.bat'
if (!(Test-Path $exe)) {
    New-Item -ItemType Directory -Force $dest | Out-Null
    $zip = Join-Path $dest 'gradle-8.9-bin.zip'
    $url = 'https://services.gradle.org/distributions/gradle-8.9-bin.zip'
    Invoke-WebRequest -UseBasicParsing $url -OutFile $zip
    $expected = (Invoke-RestMethod "$url.sha256").Trim().ToLowerInvariant()
    if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expected) { throw 'Gradle checksum mismatch' }
    Expand-Archive $zip -DestinationPath $dest -Force
    Remove-Item $zip
}
