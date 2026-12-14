# Builds, tests, containerizes and commits the web frontend for Student Task Manager.
# Run from PowerShell:  powershell -ExecutionPolicy Bypass -File .\setup-frontend.ps1
# Nothing is pushed to GitHub by this script.

$ErrorActionPreference = "Continue"
Set-Location $PSScriptRoot

function Step($msg) { Write-Host ""; Write-Host "=== $msg ===" -ForegroundColor Cyan }
function Check($what) {
    if ($LASTEXITCODE -ne 0) {
        Write-Host "FAILED: $what" -ForegroundColor Red
        exit 1
    }
}

Step "1/4 Maven: build and run all tests"
mvn clean package
Check "mvn clean package (look above for the failing test or error)"

Step "2/4 Docker: build the image"
docker build -t student-task-manager .
Check "docker build (is Docker Desktop running?)"

Step "3/4 Docker: run the container on port 9091"
docker rm -f stm *> $null
docker run -d -p 9091:8080 -e SLACK_WEBHOOK_URL=$env:SLACK_WEBHOOK_URL --name stm student-task-manager
Check "docker run (is port 9091 free?)"
Start-Sleep -Seconds 4
Write-Host "Health check:"
curl.exe -s http://localhost:9091/health
Write-Host ""
curl.exe -s -o NUL -w "Home page: HTTP %{http_code}`n" http://localhost:9091/
docker ps

Step "4/4 Git: commit on a new branch feature/frontend"
git checkout feature/frontend 2>$null
if ($LASTEXITCODE -ne 0) { git checkout -b feature/frontend }
Check "git checkout feature/frontend"
git add src README.md
git commit -m "Add bakery-themed web frontend"
if ($LASTEXITCODE -ne 0) { Write-Host "Nothing new to commit (already committed)." -ForegroundColor Yellow; $global:LASTEXITCODE = 0 }

Write-Host ""
Write-Host "All done. Opening the app in your browser..." -ForegroundColor Green
Start-Process "http://localhost:9091"
Write-Host "To publish it (this also triggers Jenkins and Slack):"
Write-Host "  git push -u origin feature/frontend"
