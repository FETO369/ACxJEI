[CmdletBinding()]
param(
    [string]$Destination
)

$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($Destination)) {
    $Destination = Join-Path $PSScriptRoot '..\libs'
}

$fileName = 'anvilcraft-neoforge-1.21.1-1.6.0.jar'
$expectedSha256 = '7df88eba7f21f83ee692c982525995f1c3575b787d65590d067c00ef3e93d770'
$url = "https://github.com/Anvil-Dev/AnvilCraft/releases/download/1.6.0/$fileName"

New-Item -ItemType Directory -Force -Path $Destination | Out-Null
$target = Join-Path $Destination $fileName

if (Test-Path -LiteralPath $target) {
    $existingHash = (Get-FileHash -Algorithm SHA256 -LiteralPath $target).Hash.ToLowerInvariant()
    if ($existingHash -eq $expectedSha256) {
        Write-Host "AnvilCraft 1.6.0 is already present and verified: $target"
        exit 0
    }
    throw "Existing file has an unexpected SHA-256. Remove it explicitly before retrying: $target"
}

$temporary = "$target.download"
if (Test-Path -LiteralPath $temporary) {
    Remove-Item -LiteralPath $temporary -Force
}

try {
    Write-Host 'Downloading the official AnvilCraft 1.6.0 compile-only dependency...'
    Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $temporary
    $actualHash = (Get-FileHash -Algorithm SHA256 -LiteralPath $temporary).Hash.ToLowerInvariant()
    if ($actualHash -ne $expectedSha256) {
        throw "SHA-256 mismatch for $url`nExpected: $expectedSha256`nActual:   $actualHash"
    }
    Move-Item -LiteralPath $temporary -Destination $target
    Write-Host "Downloaded and verified: $target"
    Write-Host "SHA-256: $expectedSha256"
}
finally {
    if (Test-Path -LiteralPath $temporary) {
        Remove-Item -LiteralPath $temporary -Force
    }
}
