$ErrorActionPreference = "Stop"

$collectionFile = Join-Path $PSScriptRoot `
    "LiterAlura-ReadOnly-Regression.postman_collection.json"

$environmentFile = Join-Path $PSScriptRoot `
    "LiterAlura-Local.postman_environment.json"

$expectedHash = "d2eabfe5d5cca4df2ac4606fda1db08cad64f8687f100156eec506da5ae6430e"

if ((Get-FileHash $collectionFile).Hash.ToLower() -ne
    $expectedHash) {

    throw "COLLECTION_INTEGRITY=FAIL"
}

$collection = Get-Content $collectionFile -Raw |
    ConvertFrom-Json

$items = @(
    foreach ($folder in $collection.item) {
        foreach ($item in $folder.item) {
            $item
        }
    }
)

if ($items.Count -ne 10) {

    throw "COLLECTION_INVENTORY=FAIL"
}

foreach ($item in $items) {

    if ($item.request.method -ne "GET") {

        throw "WRITE_REQUEST_BLOCKED"
    }
}

$toolDir = Join-Path $env:LOCALAPPDATA `
    "Sabino\Tools\LiterAlura\Newman-6.2.3"

$newman = Join-Path $toolDir `
    "node_modules\.bin\newman.cmd"

if (-not (Test-Path $newman)) {

    throw "NEWMAN_EXECUTABLE_MISSING"
}

$version = & $newman --version

if ($LASTEXITCODE -ne 0 -or
    "$version".Trim() -ne "6.2.3") {

    throw "NEWMAN_VERSION=FAIL"
}

$expectedLockHash = "b42e20731f83d3edfac0d894b1037d9d24ee0d1b37bc11bec1e5c76b277cd62b"

$lockFile = Join-Path $toolDir "package-lock.json"

if ((Get-FileHash $lockFile).Hash.ToLower() -ne
    $expectedLockHash) {

    throw "PACKAGE_LOCK_INTEGRITY=FAIL"
}

$baseUrl = "http://127.0.0.1:8081"

$health = Invoke-RestMethod `
    -Uri "$baseUrl/actuator/health" `
    -TimeoutSec 30

if ($health.status -ne "UP") {

    throw "API_HEALTH=FAIL"
}

$evidenceDir = Join-Path $env:LOCALAPPDATA `
    "Sabino\Evidence\LiterAlura"

New-Item -ItemType Directory `
    -Path $evidenceDir -Force | Out-Null

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"

$jsonReport = Join-Path $evidenceDir `
    "newman-repeat-$timestamp.json"

$junitReport = Join-Path $evidenceDir `
    "newman-repeat-$timestamp.xml"

& $newman run $collectionFile `
    --environment $environmentFile `
    --env-var "baseUrl=$baseUrl" `
    --env-var "allowWrites=false" `
    --iteration-count 1 `
    --timeout-request 30000 `
    --timeout-script 15000 `
    --timeout 180000 `
    --ignore-redirects `
    --color off `
    --reporters "cli,json,junit" `
    --reporter-json-export $jsonReport `
    --reporter-junit-export $junitReport

$runExit = $LASTEXITCODE

if ($runExit -ne 0) {

    throw "NEWMAN_REGRESSION=FAIL"
}

$report = Get-Content $jsonReport -Raw |
    ConvertFrom-Json

[xml]$junit = Get-Content $junitReport -Raw

if ($report.run.stats.requests.total -ne 10 -or
    $report.run.stats.requests.failed -ne 0 -or
    $report.run.stats.assertions.total -ne 70 -or
    $report.run.stats.assertions.failed -ne 0 -or
    $report.run.stats.assertions.pending -ne 0 -or
    @($report.run.failures |
        Where-Object { $null -ne $_ }).Count -ne 0 -or
    $junit.SelectNodes("//testcase").Count -ne 70 -or
    $junit.SelectNodes("//testcase/failure").Count -ne 0 -or
    $junit.SelectNodes("//testcase/error").Count -ne 0 -or
    $junit.SelectNodes("//testcase/skipped").Count -ne 0) {

    throw "NEWMAN_ACCEPTANCE=FAIL"
}

Write-Host "NEWMAN_REQUESTS=10/10"
Write-Host "NEWMAN_ASSERTIONS=70/70"
Write-Host "JSON_REPORT=$jsonReport"
Write-Host "JUNIT_REPORT=$junitReport"
Write-Host "NEWMAN_REGRESSION=PASS"