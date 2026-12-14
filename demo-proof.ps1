# Runs the whole DevOps demo with every command shown, and saves a full log as proof.
# Run from the project folder:
#   powershell -ExecutionPolicy Bypass -File .\demo-proof.ps1
# Add -Push to also push the feature/frontend branch to GitHub (this triggers Jenkins + Slack).
param([switch]$Push)

Set-Location $PSScriptRoot
$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
New-Item -ItemType Directory -Force -Path proof | Out-Null
$log = "proof\proof-log-$stamp.txt"
Start-Transcript -Path $log | Out-Null

function Banner($t) { Write-Host ""; Write-Host ("=" * 70) -ForegroundColor Cyan; Write-Host "  $t" -ForegroundColor Cyan; Write-Host ("=" * 70) -ForegroundColor Cyan }
function Run($cmd) {
    Write-Host ""
    Write-Host ("PS " + (Get-Location).Path + "> " + $cmd) -ForegroundColor Yellow
    Invoke-Expression $cmd
}

Banner "0. Who / where / when"
Run 'Get-Date'
Run 'whoami'
Run 'hostname'
Run '[System.Environment]::OSVersion.VersionString'

Banner "1. Tools installed"
Run 'git --version'
Run 'java -version'
Run 'mvn -v'
Run 'docker --version'

Banner "2. Git: repository, branches, history"
Run 'git remote -v'
Run 'git branch -a'
Run 'git log --oneline --graph --all --decorate -n 15'
Run 'git status --short'

Banner "3. Maven: build + run all unit tests"
Run 'mvn clean package'
Run 'Get-ChildItem target\*.jar | Select-Object Name, Length'

Banner "4. Docker: build image"
Run 'docker build -t student-task-manager .'
Run 'docker images student-task-manager'

Banner "5. Docker: run container on port 9091"
Run 'docker rm -f stm 2>$null'
Run 'docker run -d -p 9091:8080 -e SLACK_WEBHOOK_URL=$env:SLACK_WEBHOOK_URL --name stm student-task-manager'
Start-Sleep -Seconds 4
Run 'docker ps'

Banner "6. Test the REST API with curl"
Set-Content -Path demo1.json -Value '{"title":"Finish DevOps ABA","subject":"DevOps"}' -Encoding ascii
Set-Content -Path demo2.json -Value '{"title":"Revise Automata","subject":"Automata"}' -Encoding ascii
Run 'curl.exe -s http://localhost:9091/health'
Run 'curl.exe -s -X POST http://localhost:9091/tasks -H "Content-Type: application/json" -d "@demo1.json"'
Run 'curl.exe -s -X POST http://localhost:9091/tasks -H "Content-Type: application/json" -d "@demo2.json"'
Run 'curl.exe -s http://localhost:9091/tasks'
Run 'curl.exe -s -X PUT http://localhost:9091/tasks/1/done'
Run 'curl.exe -s http://localhost:9091/tasks'
Run 'curl.exe -s -o NUL -w "Web frontend: HTTP %{http_code}\n" http://localhost:9091/'
Run 'docker logs stm'
Remove-Item demo1.json, demo2.json -ErrorAction SilentlyContinue

Banner "7. Git: commit the frontend on feature/frontend"
git checkout feature/frontend 2>$null
if ($LASTEXITCODE -ne 0) { Run 'git checkout -b feature/frontend' }
Run 'git add src README.md'
Run 'git commit -m "Add bakery-themed web frontend"'
Run 'git log --oneline -n 5'

if ($Push) {
    Banner "8. Push to GitHub (triggers Jenkins + Slack)"
    Run 'git push -u origin feature/frontend'
}

Banner "DONE - open http://localhost:9091 and the Jenkins / Slack windows for screenshots"
Stop-Transcript | Out-Null
Write-Host "Proof log saved to: $PSScriptRoot\$log" -ForegroundColor Green
Start-Process "http://localhost:9091"
