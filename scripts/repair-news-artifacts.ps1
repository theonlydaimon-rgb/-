param(
    [string]$BaseUrl = "http://localhost:8080/springboot49c2c",
    [string]$AdminUser = "abo",
    [string]$AdminPass = "abo",
    [int]$PageSize = 200,
    [int]$MaxPage = 200,
    [int]$RequestTimeoutSec = 25,
    [switch]$DryRun
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)

$script:LogDir = Join-Path $PSScriptRoot "logs"
if (-not (Test-Path -LiteralPath $script:LogDir)) {
    New-Item -ItemType Directory -Path $script:LogDir | Out-Null
}
$script:LogFile = Join-Path $script:LogDir ("repair-news-artifacts-{0}.log" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
$script:LogFallbackWarned = $false

function Write-Log {
    param(
        [ValidateSet("INFO","OK","WARN","FAIL")]
        [string]$Level,
        [string]$Message
    )
    $line = "[{0}] [{1}] {2}" -f (Get-Date -Format "yyyy-MM-dd HH:mm:ss"), $Level, $Message
    Write-Host $line
    try {
        Add-Content -LiteralPath $script:LogFile -Value $line -Encoding UTF8
    } catch {
        if (-not $script:LogFallbackWarned) {
            $fallbackDir = Join-Path $env:TEMP "cn-content-sync-logs"
            if (-not (Test-Path -LiteralPath $fallbackDir)) {
                New-Item -ItemType Directory -Path $fallbackDir | Out-Null
            }
            $script:LogFile = Join-Path $fallbackDir ("repair-news-artifacts-{0}.log" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
            Add-Content -LiteralPath $script:LogFile -Value ("[{0}] [WARN] log path fallback: {1}" -f (Get-Date -Format "yyyy-MM-dd HH:mm:ss"), $script:LogFile) -Encoding UTF8
            Add-Content -LiteralPath $script:LogFile -Value $line -Encoding UTF8
            $script:LogFallbackWarned = $true
        }
    }
}

function New-QueryString([hashtable]$Q) {
    if ($null -eq $Q -or $Q.Count -eq 0) { return "" }
    $pairs = New-Object System.Collections.Generic.List[string]
    foreach ($k in $Q.Keys) {
        if ($null -eq $Q[$k]) { continue }
        $pairs.Add(("{0}={1}" -f [uri]::EscapeDataString([string]$k), [uri]::EscapeDataString([string]$Q[$k]))) | Out-Null
    }
    if ($pairs.Count -eq 0) { return "" }
    return "?" + ($pairs -join "&")
}

function Invoke-JsonApi {
    param(
        [ValidateSet("GET","POST")]
        [string]$Method,
        [string]$Url,
        [hashtable]$Headers,
        [object]$Body = $null
    )
    if ($Method -eq "GET") {
        return Invoke-RestMethod -UseBasicParsing -Method Get -Uri $Url -Headers $Headers -TimeoutSec $RequestTimeoutSec
    }
    $json = if ($null -eq $Body) { "{}" } else { $Body | ConvertTo-Json -Depth 20 -Compress }
    return Invoke-RestMethod -UseBasicParsing -Method Post -Uri $Url -Headers $Headers -ContentType "application/json; charset=utf-8" -Body $json -TimeoutSec $RequestTimeoutSec
}

function Get-PagedRows([string]$Path, [int]$Limit = 200, [int]$MaxPageCount = 200) {
    $all = New-Object System.Collections.Generic.List[object]
    for ($page = 1; $page -le $MaxPageCount; $page++) {
        $u = "{0}{1}{2}" -f $BaseUrl.TrimEnd("/"), $Path, (New-QueryString @{ page = $page; limit = $Limit })
        $res = Invoke-JsonApi -Method GET -Url $u -Headers @{}
        if ($null -eq $res -or $res.code -ne 0 -or $null -eq $res.data) { break }
        $rows = @($res.data.list)
        if ($rows.Count -eq 0) { break }
        foreach ($r in $rows) { $all.Add($r) | Out-Null }
        $tp = 0
        try { $tp = [int]$res.data.totalPage } catch { $tp = 0 }
        if ($tp -gt 0 -and $page -ge $tp) { break }
        if ($rows.Count -lt $Limit) { break }
    }
    return $all.ToArray()
}

function Get-ApiString([object]$Obj, [string]$Name) {
    if ($null -eq $Obj) { return "" }
    $p = $Obj.PSObject.Properties[$Name]
    if ($null -eq $p -or $null -eq $p.Value) { return "" }
    return [string]$p.Value
}

function Get-ApiInt([object]$Obj, [string]$Name, [int]$DefaultValue = 0) {
    $s = Get-ApiString -Obj $Obj -Name $Name
    if ([string]::IsNullOrWhiteSpace($s)) { return $DefaultValue }
    try { return [int]$s } catch { return $DefaultValue }
}

function Remove-NewsArtifactText([string]$Content) {
    if ([string]::IsNullOrWhiteSpace($Content)) { return "" }
    $v = $Content
    $v = $v -replace '(?is)param\(\$m\)\s*\$href\s*=\s*Resolve-Url\s*-BaseUrlText\s*\$PageUrl\s*-MaybeRelative\s*\$m\.Groups\[1\]\.Value\s*return\s*".*?"', ''
    $v = $v -replace '(?is)param\(\$m\)\s*\$src\s*=\s*Resolve-Url\s*-BaseUrlText\s*\$PageUrl\s*-MaybeRelative\s*\$m\.Groups\[1\]\.Value\s*return\s*".*?"', ''
    $v = $v -replace '(?is)"\s*\$href""\s*target=""_blank""\s*rel=""noopener noreferrer"">\s*"', ''
    $v = $v -replace '(?is)"\s*\$src""\s*/>\s*"', ''
    $v = $v -replace '(?is)\s{3,}', ' '
    return $v.Trim()
}

Write-Log INFO ("START repair news artifacts, baseUrl={0}, dryRun={1}" -f $BaseUrl, [bool]$DryRun)

$healthUrl = "{0}/news/list?page=1&limit=1" -f $BaseUrl.TrimEnd("/")
$null = Invoke-JsonApi -Method GET -Url $healthUrl -Headers @{}
Write-Log OK "backend reachable"

$loginUrl = "{0}/users/login{1}" -f $BaseUrl.TrimEnd("/"), (New-QueryString @{ username = $AdminUser; password = $AdminPass })
$loginRes = Invoke-JsonApi -Method GET -Url $loginUrl -Headers @{}
if ($loginRes.code -ne 0 -or [string]::IsNullOrWhiteSpace([string]$loginRes.token)) {
    throw "admin login failed"
}
$token = [string]$loginRes.token
$authHeaders = @{ Token = $token }
Write-Log OK ("admin login ok: {0}" -f $AdminUser)

$rows = @(Get-PagedRows -Path "/news/list" -Limit $PageSize -MaxPageCount $MaxPage)
Write-Log INFO ("news loaded: {0}" -f $rows.Count)

$dirtyCount = 0
$updatedCount = 0
$skippedCount = 0
$failCount = 0

foreach ($r in $rows) {
    try {
        $idText = Get-ApiString -Obj $r -Name "id"
        if ([string]::IsNullOrWhiteSpace($idText)) {
            $skippedCount++
            continue
        }
        $id = [long]$idText
        $oldContent = Get-ApiString -Obj $r -Name "content"
        if ([string]::IsNullOrWhiteSpace($oldContent)) {
            $skippedCount++
            continue
        }
        $newContent = Remove-NewsArtifactText -Content $oldContent
        if ($newContent -eq $oldContent) {
            $skippedCount++
            continue
        }

        $dirtyCount++
        $title = Get-ApiString -Obj $r -Name "title"
        Write-Log INFO ("dirty news found: id={0}, title={1}" -f $id, $title)

        if (-not $DryRun) {
            $body = @{
                id = $id
                title = Get-ApiString -Obj $r -Name "title"
                introduction = Get-ApiString -Obj $r -Name "introduction"
                picture = Get-ApiString -Obj $r -Name "picture"
                content = $newContent
                sourceSite = Get-ApiString -Obj $r -Name "sourceSite"
                sourceUrl = Get-ApiString -Obj $r -Name "sourceUrl"
                thumbsupnum = Get-ApiInt -Obj $r -Name "thumbsupnum" -DefaultValue 0
                crazilynum = Get-ApiInt -Obj $r -Name "crazilynum" -DefaultValue 0
                collectnum = Get-ApiInt -Obj $r -Name "collectnum" -DefaultValue 0
            }
            $updateUrl = "{0}/news/update" -f $BaseUrl.TrimEnd("/")
            $res = Invoke-JsonApi -Method POST -Url $updateUrl -Headers $authHeaders -Body $body
            if ($null -eq $res -or $res.code -ne 0) {
                throw "update failed"
            }
            $updatedCount++
            Write-Log OK ("news updated: id={0}" -f $id)
        }
    } catch {
        $failCount++
        Write-Log WARN ("news repair failed: id={0}, error={1}" -f (Get-ApiString -Obj $r -Name "id"), $_.Exception.Message)
    }
}

Write-Log INFO ("END repair news artifacts, dirty={0}, updated={1}, skipped={2}, failed={3}" -f $dirtyCount, $updatedCount, $skippedCount, $failCount)
Write-Log INFO ("log file: {0}" -f $script:LogFile)
