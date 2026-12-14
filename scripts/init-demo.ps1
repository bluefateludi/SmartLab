#Requires -Version 5.1
[CmdletBinding()]
param(
    [ValidateRange(1,65535)][int]$Port = 3306,
    [string]$User = 'root',
    [ValidatePattern('^[a-zA-Z][a-zA-Z0-9_]{0,63}$')][string]$Database = 'lab_reservation'
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$resources = Join-Path $root 'backend/src/main/resources'
$files = @('schema.sql', 'migrations/2026-03-07-create-user-password-reset-record.sql', 'data.sql')
$sql = ($files | ForEach-Object {
    Get-Content -LiteralPath (Join-Path $resources $_) -Raw -Encoding UTF8
}) -join "`n"

# Verify the clone is complete before writing to MySQL.
$images = [regex]::Matches($sql, "'(/images/[^']+[.]webp)'")
if ($images.Count -ne 25) { throw 'Expected 25 demo image paths in data.sql.' }
foreach ($image in $images) {
    $path = Join-Path $root ('frontend/public' + $image.Groups[1].Value)
    if (!(Test-Path -LiteralPath $path -PathType Leaf)) { throw "Missing image $path" }
}

$mysql = (Get-Command mysql -CommandType Application).Source
$options = @('--protocol=TCP', '--host=127.0.0.1', "--port=$Port", "--user=$User", '--default-character-set=utf8mb4', '--batch', '--skip-column-names')
$previousPassword = $env:MYSQL_PWD
try {
    if (!$previousPassword) {
        $secret = Read-Host "MySQL password for $User" -AsSecureString
        $env:MYSQL_PWD = [System.Net.NetworkCredential]::new('', $secret).Password
    }
    $tables = & $mysql @options -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$Database'"
    if ($LASTEXITCODE -ne 0) { throw 'Could not connect to MySQL.' }
    if ([int]$tables -ne 0) { throw "Database $Database is not empty. No changes made." }

    # Send all statements through one client so errors abort the seed transaction.
    $OutputEncoding = [System.Text.UTF8Encoding]::new($false)
    $sql.Replace('lab_reservation', $Database) | & $mysql @options
    if ($LASTEXITCODE -ne 0) { throw 'SmartLab initialization failed. Check the MySQL error above.' }
    Write-Output "SmartLab demo initialized in $Database on port $Port."
} finally {
    $env:MYSQL_PWD = $previousPassword
}
