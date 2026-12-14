$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!(Test-Path .env)) {
  function New-Secret { $b = New-Object byte[] 32; $r = [Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); $r.Dispose(); [Convert]::ToBase64String($b) }
  $lines = @("MYSQL_ROOT_PASSWORD=$(New-Secret)", "DB_PASSWORD=$(New-Secret)", "JWT_SECRET=$(New-Secret)", "DEV_PASSWORD=$(New-Secret)", "AI_SERVICE_TOKEN=$(New-Secret)")
  [IO.File]::WriteAllLines((Join-Path $PSScriptRoot '.env'), $lines, (New-Object Text.UTF8Encoding($false)))
}
if (!(Select-String -Path .env -Pattern '^AI_SERVICE_TOKEN=' -Quiet)) {
  $b = New-Object byte[] 32; $r = [Security.Cryptography.RandomNumberGenerator]::Create(); $r.GetBytes($b); $r.Dispose()
  [IO.File]::AppendAllText((Join-Path $PSScriptRoot '.env'), "`r`nAI_SERVICE_TOKEN=$([Convert]::ToBase64String($b))`r`n", (New-Object Text.UTF8Encoding($false)))
}
docker compose up -d --build
if ($LASTEXITCODE -ne 0) { throw 'Docker failed' }

Write-Host "Website: http://localhost:3001/login"
Write-Host "Backend: http://localhost:8081/actuator/health"
Write-Host "Demo password: see DEV_PASSWORD in .env"
