# Downloads PostgreSQL JDBC driver into agenda/lib and prints path
param(
    [string]$Version = "42.7.3"
)

$jarName = "postgresql-$Version.jar"
$jarUrl  = "https://repo1.maven.org/maven2/org/postgresql/postgresql/$Version/$jarName"
$root    = Split-Path -Parent $PSScriptRoot
$libDir  = Join-Path $root "lib"
$dest    = Join-Path $libDir $jarName

New-Item -ItemType Directory -Path $libDir -Force | Out-Null

if (-not (Test-Path $dest)) {
    Write-Host "Downloading $jarName..." -ForegroundColor Cyan
    Invoke-WebRequest -Uri $jarUrl -OutFile $dest
    Write-Host "Saved to $dest" -ForegroundColor Green
} else {
    Write-Host "Driver already present at $dest" -ForegroundColor Yellow
}

Write-Host "Done. Ensure VS Code reloaded or run with -cp including: $dest" -ForegroundColor Green
