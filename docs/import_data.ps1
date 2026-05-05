$ErrorActionPreference = "Stop"
$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$db = "medicinal_plant_db"
$user = "root"
$pass = "74521*zzr"

# Read the SQL file with UTF-8 encoding
$sql = Get-Content "C:\Users\23816\medicinal-plant-system\docs\full_data.sql" -Raw -Encoding UTF8

# Write to a temp file without BOM
$tempFile = "$env:TEMP\full_data_temp.sql"
[System.IO.File]::WriteAllText($tempFile, $sql, [System.Text.Encoding]::UTF8)

# Execute
& $mysql -u $user -p$pass $db < $tempFile 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "Data imported successfully!"
} else {
    Write-Host "Import failed with exit code: $LASTEXITCODE"
}

Remove-Item $tempFile -Force -EA SilentlyContinue
