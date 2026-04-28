param(
    [string]$BaseUrl = "http://localhost:8080/springboot49c2c",
    [string]$AdminUser = "abo",
    [string]$AdminPass = "abo",
    [int]$BangumiPages = 3,
    [int]$BangumiPageSize = 30,
    [int]$GuideLimitPerList = 25,
    [int]$GuideMinPerGame = 5,
    [int]$GuideMaxPerGame = 10,
    [int]$GuideSearchPagesPerGame = 4,
    [int]$NewsLimitPerList = 20,
    [ValidateSet("strict","balanced","loose")]
    [string]$NewsFilterMode = "balanced",
    [int]$RequestTimeoutSec = 25,
    [bool]$RepairBangumiDefaultCovers = $true,
    [switch]$RepairExistingGuideArticles,
    [switch]$DryRun
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)

$script:LogDir = Join-Path $PSScriptRoot "logs"
if (-not (Test-Path -LiteralPath $script:LogDir)) {
    New-Item -ItemType Directory -Path $script:LogDir | Out-Null
}
$script:LogFile = Join-Path $script:LogDir ("cn-content-sync-{0}.log" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
$script:LogFallbackWarned = $false

function U([int[]]$Codes) {
    return -join ($Codes | ForEach-Object { [char]$_ })
}

$CN_YES = U @(0x662F)
$CN_OTHER = U @(0x5176,0x4ED6)
$CN_GAME_DATA = U @(0x6E38,0x620F,0x8D44,0x6599)
$CN_AUTO_IMPORT = U @(0x81EA,0x52A8,0x91C7,0x96C6,0x5165,0x5E93)
$CN_CONTENT_CRAWL = U @(0x5185,0x5BB9,0x91C7,0x96C6)
$CN_BANGUMI = "Bangumi" + (U @(0x756A,0x7EC4,0x8BA1,0x5212))
$CN_GAMERSKY = U @(0x6E38,0x6C11,0x661F,0x7A7A)
$CN_GAMERSKY_GUIDE = $CN_GAMERSKY + (U @(0x653B,0x7565))
$CN_SOURCE_LABEL = U @(0x6765,0x6E90)
$CN_MULTI_PLATFORM = U @(0x591A,0x5E73,0x53F0)
$CN_PC = U @(0x7535,0x8111)
$CN_ANDROID = U @(0x5B89,0x5353)
$CN_ARCADE = U @(0x8857,0x673A)
$CN_UNKNOWN_VENDOR = U @(0x672A,0x77E5,0x5382,0x5546)
$CN_OVERSEA_VENDOR = U @(0x6D77,0x5916,0x5382,0x5546)
$CN_GAME_TYPE_LABEL = U @(0x6E38,0x620F,0x7C7B,0x578B)
$CN_PLATFORM_LABEL = U @(0x6E38,0x620F,0x5E73,0x53F0)
$CN_SCORE_LABEL = U @(0x53C2,0x8003,0x8BC4,0x5206)
$CN_SUMMARY_SUFFIX = U @(0x7684,0x4E2D,0x6587,0x6E38,0x620F,0x7B80,0x4ECB,0x3002)
$CN_TYPE_RPG = U @(0x89D2,0x8272,0x626E,0x6F14)
$CN_TYPE_SHOOT = U @(0x5C04,0x51FB)
$CN_TYPE_ACTION = U @(0x52A8,0x4F5C)
$CN_TYPE_STRATEGY = U @(0x7B56,0x7565)
$CN_TYPE_SIM = U @(0x6A21,0x62DF,0x7ECF,0x8425)
$CN_TYPE_CARD = U @(0x5361,0x724C,0x5BF9,0x6218)
$CN_TYPE_SPORTS = U @(0x4F53,0x80B2,0x7ADE,0x6280)
$CN_TYPE_RACING = U @(0x7ADE,0x901F)
$CN_TYPE_SANDBOX = U @(0x6C99,0x76D2)
$CN_TYPE_OPENWORLD = U @(0x5F00,0x653E,0x4E16,0x754C)
$CN_TYPE_ADVENTURE = U @(0x5192,0x9669)
$CN_GUIDE_TAG = U @(0x653B,0x7565)
$script:CanonicalGameTypes = @(
    $CN_TYPE_RPG,
    $CN_TYPE_SHOOT,
    $CN_TYPE_ACTION,
    "MOBA",
    $CN_TYPE_STRATEGY,
    $CN_TYPE_SIM,
    $CN_TYPE_CARD,
    $CN_TYPE_SPORTS,
    $CN_TYPE_RACING,
    $CN_TYPE_SANDBOX,
    $CN_TYPE_OPENWORLD,
    $CN_TYPE_ADVENTURE,
    $CN_OTHER
)
$script:MaxSanitizedBodyLength = 120000
$script:MaxGuideArticlePages = 12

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
            $script:LogFallbackWarned = $true
            try {
                $fallbackDir = Join-Path $env:TEMP "cn-content-sync-logs"
                if (-not (Test-Path -LiteralPath $fallbackDir)) {
                    New-Item -ItemType Directory -Path $fallbackDir | Out-Null
                }
                $script:LogFile = Join-Path $fallbackDir ("cn-content-sync-{0}.log" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
                Add-Content -LiteralPath $script:LogFile -Value ("[{0}] [WARN] log path fallback: {1}" -f (Get-Date -Format "yyyy-MM-dd HH:mm:ss"), $script:LogFile) -Encoding UTF8
                Add-Content -LiteralPath $script:LogFile -Value $line -Encoding UTF8
            } catch {
                # ignore log IO failures to avoid interrupting data sync
            }
        }
    }
}

function UrlEncode([string]$Text) {
    if ([string]::IsNullOrWhiteSpace($Text)) { return "" }
    return [System.Uri]::EscapeDataString($Text)
}

function Get-SafeCount([object]$Value) {
    if ($null -eq $Value) { return 0 }
    if ($Value -is [string]) { return 1 }

    try {
        if ($Value -is [System.Collections.ICollection]) {
            return [int]$Value.Count
        }
    } catch {}

    $countProp = $null
    try { $countProp = $Value.PSObject.Properties["Count"] } catch { $countProp = $null }
    if ($null -ne $countProp) {
        try { return [int]$countProp.Value } catch {}
    }

    try {
        return @($Value).Count
    } catch {
        return 1
    }
}

function New-QueryString([hashtable]$Query) {
    if ($null -eq $Query -or $Query.Count -eq 0) { return "" }
    $pairs = New-Object System.Collections.Generic.List[string]
    foreach ($k in $Query.Keys) {
        if ($null -eq $Query[$k]) { continue }
        $pairs.Add(("{0}={1}" -f (UrlEncode ([string]$k)), (UrlEncode ([string]$Query[$k]))))
    }
    if ($pairs.Count -eq 0) { return "" }
    return "?" + ($pairs -join "&")
}

function Has-Cjk([string]$Text) {
    if ([string]::IsNullOrWhiteSpace($Text)) { return $false }
    return [regex]::IsMatch($Text, '\p{IsCJKUnifiedIdeographs}')
}

function Normalize-Plain([string]$Text, [int]$MaxLen = 0) {
    if ([string]::IsNullOrWhiteSpace($Text)) { return "" }
    $v = $Text -replace '(?is)<[^>]+>', ' '
    $v = $v -replace '[\u200B-\u200D\uFEFF]', ''
    $v = $v -replace '&nbsp;', ' '
    $v = $v -replace '&amp;', '&'
    $v = $v -replace '&lt;', '<'
    $v = $v -replace '&gt;', '>'
    $v = $v -replace '&quot;', '"'
    $v = $v -replace '&#39;', "'"
    $v = ($v -replace '\s+', ' ').Trim()
    if ($MaxLen -gt 0 -and $v.Length -gt $MaxLen) {
        return $v.Substring(0, $MaxLen)
    }
    return $v
}

function Collapse-DoubledCjk([string]$Text) {
    if ([string]::IsNullOrWhiteSpace($Text)) { return "" }
    $src = $Text -replace '[\u200B-\u200D\uFEFF]', ''
    $symClass = '[0-9A-Za-z\p{IsCJKUnifiedIdeographs}\u3000-\u303F\uFF00-\uFFEF]'
    $collapsed = ($src -replace "($symClass)(?:\s*\1)+", '$1')
    if ([string]::IsNullOrWhiteSpace($collapsed)) { return $src }
    if ($collapsed.Length -ge $src.Length) { return $collapsed }
    $shrinkRatio = 1.0 - ([double]$collapsed.Length / [double]$src.Length)
    if ($shrinkRatio -lt 0.12) { return $src }
    return $collapsed
}

function Html-Escape([string]$Text) {
    if ($null -eq $Text) { return "" }
    $v = $Text.Replace("&", "&amp;")
    $v = $v.Replace("<", "&lt;").Replace(">", "&gt;")
    $v = $v.Replace('"', "&quot;").Replace("'", "&#39;")
    return $v
}

function First-NonBlank([string[]]$Values) {
    foreach ($v in $Values) {
        if (-not [string]::IsNullOrWhiteSpace($v)) { return $v.Trim() }
    }
    return ""
}

function Normalize-NameKey([string]$Name) {
    $n = Normalize-Plain $Name 200
    if ([string]::IsNullOrWhiteSpace($n)) { return "" }
    return $n.ToLowerInvariant()
}

function Normalize-Type([string]$Raw) {
    if ([string]::IsNullOrWhiteSpace($Raw)) { return $CN_OTHER }
    $v = $Raw.ToLowerInvariant()
    if ($v -match 'rpg|jrpg|arpg|角色扮演|回合制|动作角色|冒险rpg|战略rpg') { return $CN_TYPE_RPG }
    if ($v -match 'fps|tps|shoot|stg|射击|枪战|弹幕|飞行射击') { return $CN_TYPE_SHOOT }
    if ($v -match 'moba') { return 'MOBA' }
    if ($v -match 'act|action|动作|格斗|砍杀|hack\s*and\s*slash|beat.?em.?up') { return $CN_TYPE_ACTION }
    if ($v -match 'slg|rts|strategy|tactics|tower\s*defense|策略|战棋|即时战略|塔防') { return $CN_TYPE_STRATEGY }
    if ($v -match 'sim|simulation|模拟|经营|建造|养成|农场') { return $CN_TYPE_SIM }
    if ($v -match 'card|tcg|ccg|deck|卡牌') { return $CN_TYPE_CARD }
    if ($v -match 'sport|体育|足球|篮球|网球|棒球') { return $CN_TYPE_SPORTS }
    if ($v -match 'race|racing|driving|竞速|赛车|拉力') { return $CN_TYPE_RACING }
    if ($v -match 'sandbox|survival|沙盒|生存') { return $CN_TYPE_SANDBOX }
    if ($v -match 'open\s*world|开放世界') { return $CN_TYPE_OPENWORLD }
    if ($v -match '\badv\b|adventure|冒险|解谜|剧情') { return $CN_TYPE_ADVENTURE }
    return $CN_OTHER
}

function Add-UniqueNormalizedText(
    [System.Collections.Generic.List[string]]$List,
    [string]$Text,
    [int]$MaxLen = 100
) {
    if ($null -eq $List) { return }
    $v = Normalize-Plain $Text $MaxLen
    if ([string]::IsNullOrWhiteSpace($v)) { return }
    if (-not $List.Contains($v)) { $List.Add($v) | Out-Null }
}

function Get-BangumiTypeHints([object]$Item, [string]$Name, [string]$Summary) {
    $hints = New-Object System.Collections.Generic.List[string]
    foreach ($x in @($Item.meta_tags)) {
        Add-UniqueNormalizedText -List $hints -Text ([string]$x) -MaxLen 80
    }
    foreach ($t in @($Item.tags)) {
        if ($null -eq $t) { continue }
        $tagName = ""
        try { $tagName = Get-ApiString -Obj $t -Name "name" } catch { $tagName = "" }
        if ([string]::IsNullOrWhiteSpace($tagName)) { $tagName = [string]$t }
        Add-UniqueNormalizedText -List $hints -Text $tagName -MaxLen 80
    }
    foreach ($b in @($Item.infobox)) {
        if ($null -eq $b) { continue }
        $k = Normalize-Plain (Get-ApiString -Obj $b -Name "key") 60
        if ([string]::IsNullOrWhiteSpace($k)) { continue }
        if ($k -notmatch '类型|题材|ジャンル|genre') { continue }
        $vObj = $null
        try { $vObj = $b.value } catch { $vObj = $null }
        if ($null -eq $vObj) { continue }
        if ($vObj -is [string]) {
            Add-UniqueNormalizedText -List $hints -Text $vObj -MaxLen 80
            continue
        }
        foreach ($iv in @($vObj)) {
            if ($iv -is [string]) {
                Add-UniqueNormalizedText -List $hints -Text $iv -MaxLen 80
                continue
            }
            foreach ($fn in @("v","value","name","k","key")) {
                $fv = Normalize-Plain (Get-ApiString -Obj $iv -Name $fn) 80
                if (-not [string]::IsNullOrWhiteSpace($fv)) {
                    Add-UniqueNormalizedText -List $hints -Text $fv -MaxLen 80
                    break
                }
            }
        }
    }
    Add-UniqueNormalizedText -List $hints -Text $Name -MaxLen 120
    Add-UniqueNormalizedText -List $hints -Text $Summary -MaxLen 220
    return @($hints)
}

function Resolve-GameTypeFromBangumi([object]$Item, [string]$Name, [string]$Summary) {
    $hints = @(Get-BangumiTypeHints -Item $Item -Name $Name -Summary $Summary)
    foreach ($h in $hints) {
        $t = Normalize-Type $h
        if ($t -ne $CN_OTHER) { return $t }
    }
    return $CN_OTHER
}

function Ensure-GameTypeExists(
    [string]$TypeName,
    [System.Collections.Generic.HashSet[string]]$ExistingTypeSet,
    [string]$BaseUrlText,
    [hashtable]$AuthHeaders,
    [switch]$DryRunMode
) {
    $t = Normalize-Plain $TypeName 60
    if ([string]::IsNullOrWhiteSpace($t)) { return }
    if ($null -eq $ExistingTypeSet) { return }
    if ($ExistingTypeSet.Contains($t)) { return }
    if (-not $DryRunMode) {
        $saveTypeUrl = "{0}/youxileixing/save" -f $BaseUrlText.TrimEnd("/")
        $body = @{ youxileixing = $t }
        $r = Invoke-JsonApi -Method POST -Url $saveTypeUrl -Headers $AuthHeaders -Body $body
        if ($null -ne $r -and ($r.PSObject.Properties["code"]) -and $r.code -ne 0) {
            throw "sync game type failed"
        }
        $null = $ExistingTypeSet.Add($t)
        Write-Log OK ("game type synced: {0}" -f $t)
        return
    }
    $null = $ExistingTypeSet.Add($t)
    Write-Log INFO ("game type pending sync(dryRun): {0}" -f $t)
}

function Normalize-Platform([string]$Raw) {
    if ([string]::IsNullOrWhiteSpace($Raw)) { return $CN_MULTI_PLATFORM }
    $tokens = $Raw -split '[,|/\s]+' | Where-Object { -not [string]::IsNullOrWhiteSpace($_) }
    $out = New-Object System.Collections.Generic.List[string]
    foreach ($t in $tokens) {
        $x = $t.ToLowerInvariant()
        if ($x -match 'pc|windows|steam') { $out.Add($CN_PC) | Out-Null; continue }
        if ($x -match 'ps5') { $out.Add('PS5') | Out-Null; continue }
        if ($x -match 'ps4') { $out.Add('PS4') | Out-Null; continue }
        if ($x -match 'ps3') { $out.Add('PS3') | Out-Null; continue }
        if ($x -match 'xbox') { $out.Add('Xbox') | Out-Null; continue }
        if ($x -match 'switch|ns') { $out.Add('Switch') | Out-Null; continue }
        if ($x -match 'ios|iphone|ipad') { $out.Add('iOS') | Out-Null; continue }
        if ($x -match 'android') { $out.Add($CN_ANDROID) | Out-Null; continue }
        if ($x -match 'arcade') { $out.Add($CN_ARCADE) | Out-Null; continue }
        if ($x -match 'wii') { $out.Add('Wii') | Out-Null; continue }
        if (Has-Cjk $t) { $out.Add($t) | Out-Null; continue }
    }
    $uniq = @($out | Select-Object -Unique)
    if ($uniq.Count -eq 0) { return $CN_MULTI_PLATFORM }
    return ($uniq -join '/')
}

function Normalize-Publisher([string]$Raw) {
    if ([string]::IsNullOrWhiteSpace($Raw)) { return $CN_UNKNOWN_VENDOR }
    if (Has-Cjk $Raw) { return $Raw.Trim() }
    return $CN_OVERSEA_VENDOR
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
        $txt = Invoke-TextApi -Url $Url -Headers $Headers
        if ($null -eq $txt -or [string]::IsNullOrWhiteSpace([string]$txt.Text)) { return $null }
        return ($txt.Text | ConvertFrom-Json)
    }
    $json = if ($null -eq $Body) { "{}" } else { $Body | ConvertTo-Json -Depth 20 -Compress }
    return Invoke-RestMethod -UseBasicParsing -Method Post -Uri $Url -Headers $Headers -ContentType "application/json; charset=utf-8" -Body $json -TimeoutSec $RequestTimeoutSec
}

function Invoke-TextApi([string]$Url, [hashtable]$Headers = @{}) {
    if ($null -eq $Headers) { $Headers = @{} }
    $resp = Invoke-WebRequest -UseBasicParsing -Method Get -Uri $Url -Headers $Headers -TimeoutSec $RequestTimeoutSec
    $mem = New-Object System.IO.MemoryStream
    $resp.RawContentStream.Position = 0
    $resp.RawContentStream.CopyTo($mem)
    $bytes = $mem.ToArray()
    $ascii = [System.Text.Encoding]::ASCII.GetString($bytes)

    $charset = ""
    $ct = [string]$resp.Headers["Content-Type"]
    if ($ct -match '(?i)charset=([a-zA-Z0-9\-_]+)') { $charset = $matches[1].ToLowerInvariant() }
    if ([string]::IsNullOrWhiteSpace($charset) -and $ascii -match '(?i)charset\s*=\s*["'']?([a-zA-Z0-9\-_]+)') {
        $charset = $matches[1].ToLowerInvariant()
    }
    if ([string]::IsNullOrWhiteSpace($charset)) { $charset = 'utf-8' }

    $enc = $null
    if ($charset -match 'gb2312|gbk|gb18030') {
        $enc = [System.Text.Encoding]::GetEncoding('GB18030')
    } else {
        try { $enc = [System.Text.Encoding]::GetEncoding($charset) } catch { $enc = [System.Text.Encoding]::UTF8 }
    }

    return [PSCustomObject]@{
        StatusCode = $resp.StatusCode
        Text = $enc.GetString($bytes)
    }
}

function Resolve-Url([string]$BaseUrlText, [string]$MaybeRelative) {
    if ([string]::IsNullOrWhiteSpace($MaybeRelative)) { return "" }
    if ($MaybeRelative.StartsWith("http://") -or $MaybeRelative.StartsWith("https://")) { return $MaybeRelative }
    if ($MaybeRelative.StartsWith("//")) { return ("https:{0}" -f $MaybeRelative) }
    try {
        return ([System.Uri]::new([System.Uri]$BaseUrlText, $MaybeRelative)).AbsoluteUri
    } catch {
        return $MaybeRelative
    }
}

function Get-PagedRows([string]$Path, [int]$Limit = 200, [int]$MaxPage = 200) {
    $all = New-Object System.Collections.Generic.List[object]
    for ($page = 1; $page -le $MaxPage; $page++) {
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

function Extract-GamerskyLinks([string]$Html) {
    $set = New-Object System.Collections.Generic.HashSet[string]
    $matches = [regex]::Matches($Html, 'https?://www\.gamersky\.com/(?:news|ent|handbook)/\d{6}/\d+\.shtml', 'IgnoreCase')
    foreach ($m in $matches) { $null = $set.Add($m.Value) }
    return @($set)
}

function Guess-GameNameFromTitle([string]$Title) {
    if ([string]::IsNullOrWhiteSpace($Title)) { return "" }
    $m = [regex]::Match($Title, '\u300a([^\u300b]{2,40})\u300b')
    if ($m.Success) { return (Normalize-Plain $m.Groups[1].Value 80) }
    $t = Normalize-Plain $Title 80
    if ($t.Length -gt 30) { $t = $t.Substring(0, 30) }
    return $t
}

function Guess-GameTypeFromGuideTitle([string]$Title) {
    if ([string]::IsNullOrWhiteSpace($Title)) { return $CN_OTHER }
    $x = $Title.ToLowerInvariant()
    if ($x -match 'moba|lol|honor of kings|dota') { return "MOBA" }
    if ($x -match 'fps|shoot|cs2|cod|battlefield|rainbow') { return $CN_TYPE_SHOOT }
    if ($x -match 'rpg|jrpg|arpg|elden ring|witcher|final fantasy') { return $CN_TYPE_RPG }
    if ($x -match 'slg|strategy|tactics|civilization|total war') { return $CN_TYPE_STRATEGY }
    if ($x -match 'card|tcg|ccg|hearthstone|gwent') { return $CN_TYPE_CARD }
    if ($x -match 'race|racing|forza|nfs') { return $CN_TYPE_RACING }
    if ($x -match 'sports|fifa|nba|pes|fc24') { return $CN_TYPE_SPORTS }
    if ($x -match 'sandbox|minecraft|terraria') { return $CN_TYPE_SANDBOX }
    if ($x -match 'open\s*world|gta|genshin|cyberpunk') { return $CN_TYPE_OPENWORLD }
    if ($x -match 'action|act|souls|monster hunter|devil may cry') { return $CN_TYPE_ACTION }
    return $CN_OTHER
}

function Get-MetaContent([string]$Html, [string]$Key) {
    $p1 = '(?is)<meta[^>]+name=["'']{0}["''][^>]+content=["'']([^"'']+)["'']' -f [regex]::Escape($Key)
    $p2 = '(?is)<meta[^>]+property=["'']{0}["''][^>]+content=["'']([^"'']+)["'']' -f [regex]::Escape($Key)
    $m = [regex]::Match($Html, $p1)
    if ($m.Success) { return $m.Groups[1].Value }
    $m = [regex]::Match($Html, $p2)
    if ($m.Success) { return $m.Groups[1].Value }
    return ""
}

function Get-HtmlAttrValue([string]$Tag, [string]$AttrName) {
    if ([string]::IsNullOrWhiteSpace($Tag) -or [string]::IsNullOrWhiteSpace($AttrName)) { return "" }
    $p = '(?is)\b{0}\s*=\s*(?:"([^"]*)"|''([^'']*)''|([^\s>]+))' -f [regex]::Escape($AttrName)
    $m = [regex]::Match($Tag, $p)
    if (-not $m.Success) { return "" }
    foreach ($i in @(1,2,3)) {
        $v = [string]$m.Groups[$i].Value
        if (-not [string]::IsNullOrWhiteSpace($v)) { return $v.Trim() }
    }
    return ""
}

function Resolve-ImageSrcFromTag([string]$ImgTag, [string]$PageUrl) {
    if ([string]::IsNullOrWhiteSpace($ImgTag)) { return "" }
    $attrs = @("data-original", "data-src", "data-lazy-src", "data-echo", "data-url", "src")
    foreach ($a in $attrs) {
        $raw = (Get-HtmlAttrValue -Tag $ImgTag -AttrName $a)
        if ([string]::IsNullOrWhiteSpace($raw)) { continue }
        $raw = ($raw -replace '&amp;', '&').Trim()
        if ($raw -match '^(?i)data:image/') { continue }
        $resolved = Resolve-Url -BaseUrlText $PageUrl -MaybeRelative $raw
        if (-not [string]::IsNullOrWhiteSpace($resolved)) { return $resolved }
    }
    $srcset = (Get-HtmlAttrValue -Tag $ImgTag -AttrName "srcset")
    if (-not [string]::IsNullOrWhiteSpace($srcset)) {
        $first = ($srcset -split ',')[0].Trim()
        if (-not [string]::IsNullOrWhiteSpace($first)) {
            $first = ($first -split '\s+')[0].Trim()
            if (-not [string]::IsNullOrWhiteSpace($first) -and $first -notmatch '^(?i)data:image/') {
                $resolved = Resolve-Url -BaseUrlText $PageUrl -MaybeRelative ($first -replace '&amp;', '&')
                if (-not [string]::IsNullOrWhiteSpace($resolved)) { return $resolved }
            }
        }
    }
    return ""
}

function Extract-HtmlBalancedTagBlock([string]$Html, [string]$StartRegex, [string]$TagName = "div") {
    if ([string]::IsNullOrWhiteSpace($Html) -or [string]::IsNullOrWhiteSpace($StartRegex)) { return "" }
    $startMatch = [regex]::Match($Html, $StartRegex, [System.Text.RegularExpressions.RegexOptions]::IgnoreCase)
    if (-not $startMatch.Success) { return "" }

    $startIndex = [int]$startMatch.Index
    $scanIndex = $startIndex
    $depth = 0
    $tokenPattern = '(?is)</?' + [regex]::Escape($TagName) + '\b[^>]*>'
    $tokens = [regex]::Matches($Html, $tokenPattern)
    foreach ($t in $tokens) {
        $ti = [int]$t.Index
        if ($ti -lt $startIndex) { continue }
        $tagText = [string]$t.Value
        $isClose = $tagText.StartsWith("</", [System.StringComparison]::OrdinalIgnoreCase)
        if (-not $isClose) {
            $depth++
        } else {
            $depth--
            if ($depth -le 0) {
                $endIndex = $ti + $tagText.Length
                if ($endIndex -gt $startIndex -and $endIndex -le $Html.Length) {
                    return $Html.Substring($startIndex, $endIndex - $startIndex)
                }
                break
            }
        }
        $scanIndex = $ti + $tagText.Length
    }
    if ($scanIndex -gt $startIndex -and $scanIndex -le $Html.Length) {
        return $Html.Substring($startIndex, $scanIndex - $startIndex)
    }
    return ""
}

function Extract-FirstImageFromHtml([string]$Html, [string]$PageUrl) {
    if ([string]::IsNullOrWhiteSpace($Html)) { return "" }
    $ms = [regex]::Matches($Html, '(?is)<img\b[^>]*>')
    foreach ($m in $ms) {
        $src = Resolve-ImageSrcFromTag -ImgTag $m.Value -PageUrl $PageUrl
        if (-not [string]::IsNullOrWhiteSpace($src)) { return $src }
    }
    return ""
}

function Extract-GamerskyBodyHtml([string]$Html) {
    if ([string]::IsNullOrWhiteSpace($Html)) { return "" }
    $patterns = @(
        '(?is)<div[^>]*class=["''][^"'']*Mid2L_con[^"'']*["''][^>]*>([\s\S]*?)<div[^>]*class=["''][^"'']*(?:gs_comm_content_bot_fun|gs_comment|gs_editor|gsAreaContext|contentPaging|detail-?comment|detail-?relate)[^"'']*["'']',
        '(?is)<div[^>]*id=["'']?ArticleContent["'']?[^>]*>([\s\S]*?)</div>',
        '(?is)<article[^>]*class=["''][^"'']*(?:article|news|post|content)[^"'']*["''][^>]*>([\s\S]*?)</article>',
        '(?is)<div[^>]*class=["''][^"'']*(?:article-content|news-content|content-main|post-content|txtcontent|contenttxt|detail-content)[^"'']*["''][^>]*>([\s\S]*?)</div>',
        '(?is)<div[^>]*class=["''][^"'']*Mid2L_con[^"'']*["''][^>]*>([\s\S]*?)</div>'
    )
    $balancedDivStarts = @(
        '(?is)<div[^>]*class=["''][^"'']*Mid2L_con[^"'']*["''][^>]*>',
        '(?is)<div[^>]*id=["'']?ArticleContent["'']?[^>]*>',
        '(?is)<div[^>]*class=["''][^"'']*(?:article-content|news-content|content-main|post-content|txtcontent|contenttxt|detail-content)[^"'']*["''][^>]*>'
    )

    $best = ""
    foreach ($sp in $balancedDivStarts) {
        $candidate = Extract-HtmlBalancedTagBlock -Html $Html -StartRegex $sp -TagName "div"
        if ([string]::IsNullOrWhiteSpace($candidate)) { continue }
        if ($candidate.Length -gt $best.Length) { $best = $candidate }
        if ((Normalize-Plain $candidate 0).Length -ge 120) { return $candidate }
    }
    foreach ($p in $patterns) {
        $m = [regex]::Match($Html, $p)
        if (-not $m.Success) { continue }
        $candidate = [string]$m.Groups[1].Value
        if ([string]::IsNullOrWhiteSpace($candidate)) { continue }
        if ($candidate.Length -gt $best.Length) { $best = $candidate }
        if ((Normalize-Plain $candidate 0).Length -ge 120) { return $candidate }
    }
    if (-not [string]::IsNullOrWhiteSpace($best)) { return $best }

    $blocks = [regex]::Matches($Html, '(?is)<(?:article|div)[^>]*(?:id|class)=["''][^"'']*(?:content|article|post|news)[^"'']*["''][^>]*>([\s\S]{200,80000}?)</(?:article|div)>')
    $top = ""
    $topScore = 0
    foreach ($b in $blocks) {
        $candidate = [string]$b.Groups[1].Value
        if ([string]::IsNullOrWhiteSpace($candidate)) { continue }
        $txtLen = (Normalize-Plain $candidate 0).Length
        $imgCount = [regex]::Matches($candidate, '(?is)<img\b').Count
        $pCount = [regex]::Matches($candidate, '(?is)<p\b').Count
        $score = $txtLen + $imgCount * 180 + $pCount * 120
        if ($score -gt $topScore) {
            $topScore = $score
            $top = $candidate
        }
    }
    return $top
}

function Get-GamerskyGuidePageUrls([string]$BasePageUrl, [string]$Html) {
    $set = New-Object System.Collections.Generic.HashSet[string]
    if ([string]::IsNullOrWhiteSpace($BasePageUrl)) { return @() }
    $null = $set.Add($BasePageUrl)
    if ([string]::IsNullOrWhiteSpace($Html)) { return @($BasePageUrl) }

    $baseNoExt = $BasePageUrl -replace '\.shtml.*$', ''
    $basePrefix = $baseNoExt + '_'
    $m1 = [regex]::Matches($Html, '(?is)href=["'']([^"'']+?_\d+\.shtml(?:\?[^"'']*)?)["'']')
    foreach ($m in $m1) {
        $u = Resolve-Url -BaseUrlText $BasePageUrl -MaybeRelative $m.Groups[1].Value
        if ([string]::IsNullOrWhiteSpace($u)) { continue }
        if ($u.StartsWith($basePrefix, [System.StringComparison]::OrdinalIgnoreCase)) {
            $null = $set.Add($u)
        }
    }

    $m2 = [regex]::Matches($Html, '(?is)(?<!\d)_(\d{1,2})\.shtml')
    foreach ($m in $m2) {
        $idx = 0
        try { $idx = [int]$m.Groups[1].Value } catch { $idx = 0 }
        if ($idx -ge 2 -and $idx -le $script:MaxGuideArticlePages) {
            $u = "{0}_{1}.shtml" -f $baseNoExt, $idx
            $null = $set.Add($u)
        }
    }

    $ordered = @($set | Sort-Object {
        $u = [string]$_
        $ix = 1
        if ($u -match '_(\d+)\.shtml') {
            try { $ix = [int]$matches[1] } catch { $ix = 1 }
        }
        $ix
    })
    return $ordered
}

function Sanitize-NewsHtml([string]$Html, [string]$PageUrl) {
    if ([string]::IsNullOrWhiteSpace($Html)) { return "" }
    $v = $Html
    $v = $v -replace '(?is)<!--.*?-->', ''
    $v = $v -replace '(?is)<script[^>]*>.*?</script>', ''
    $v = $v -replace '(?is)<style[^>]*>.*?</style>', ''
    $v = $v -replace '(?is)<iframe[^>]*>.*?</iframe>', ''
    $v = $v -replace '(?is)<form[^>]*>.*?</form>', ''
    $v = $v -replace '(?is)<div[^>]*class="pagecss"[^>]*>.*?</div>', ''
    $v = [regex]::Replace(
        $v,
        '(?is)<a[^>]+href=["'']([^"'']+)["''][^>]*>',
        [System.Text.RegularExpressions.MatchEvaluator]{
            param([System.Text.RegularExpressions.Match]$m)
            $href = Resolve-Url -BaseUrlText $PageUrl -MaybeRelative $m.Groups[1].Value
            return "<a href=""$href"" target=""_blank"" rel=""noopener noreferrer"">"
        }
    )
    $v = [regex]::Replace(
        $v,
        '(?is)<img\b[^>]*>',
        [System.Text.RegularExpressions.MatchEvaluator]{
            param([System.Text.RegularExpressions.Match]$m)
            $src = Resolve-ImageSrcFromTag -ImgTag $m.Value -PageUrl $PageUrl
            if ([string]::IsNullOrWhiteSpace($src)) { return "" }
            return "<img src=""$src""/>"
        }
    )
    $v = $v -replace '(?is)<(?!/?(p|br|strong|b|em|i|h2|h3|ul|ol|li|blockquote|img|a)\b)[^>]+>', ''
    # Defensive cleanup for artifacts produced when scriptblock replacement is stringified in Windows PowerShell 5.1.
    $v = $v -replace '(?is)param\(\$m\)\s*\$href\s*=\s*Resolve-Url\s*-BaseUrlText\s*\$PageUrl\s*-MaybeRelative\s*\$m\.Groups\[1\]\.Value\s*return\s*".*?"', ''
    $v = $v -replace '(?is)param\(\$m\)\s*\$src\s*=\s*Resolve-Url\s*-BaseUrlText\s*\$PageUrl\s*-MaybeRelative\s*\$m\.Groups\[1\]\.Value\s*return\s*".*?"', ''
    $v = $v -replace '(?is)"\s*\$href""\s*target=""_blank""\s*rel=""noopener noreferrer"">\s*"', ''
    $v = $v -replace '(?is)"\s*\$src""\s*/>\s*"', ''
    $v = $v.Trim()
    if ($v.Length -gt $script:MaxSanitizedBodyLength) { $v = $v.Substring(0, $script:MaxSanitizedBodyLength) }
    return $v
}

function Parse-GamerskyArticle([string]$Url) {
    $resp = Invoke-TextApi -Url $Url
    $html = $resp.Text
    if ([string]::IsNullOrWhiteSpace($html)) { return $null }
    $isGuide = $Url -match '/handbook/'

    $title = ""
    $m = [regex]::Match($html, '(?is)<[^>]*class="Mid2L_tit"[^>]*>(.*?)</[^>]+>')
    if ($m.Success) {
        $rawTitle = $m.Groups[1].Value
        $h1 = [regex]::Match($rawTitle, '(?is)<h1[^>]*>(.*?)</h1>')
        if ($h1.Success) { $rawTitle = $h1.Groups[1].Value }
        $title = Normalize-Plain $rawTitle 200
    }
    if ([string]::IsNullOrWhiteSpace($title)) {
        $m = [regex]::Match($html, '(?is)<title>(.*?)</title>')
        if ($m.Success) { $title = Normalize-Plain $m.Groups[1].Value 200 }
    }
    $title = ($title -replace '\s*[_|].*$', '').Trim()
    $title = Collapse-DoubledCjk $title
    if ([string]::IsNullOrWhiteSpace($title) -or -not (Has-Cjk $title)) { return $null }

    $desc = Collapse-DoubledCjk (Normalize-Plain (Get-MetaContent -Html $html -Key "description") 260)
    $cover = Resolve-Url -BaseUrlText $Url -MaybeRelative (Get-MetaContent -Html $html -Key "og:image")

    $pageUrls = if ($isGuide) { @(Get-GamerskyGuidePageUrls -BasePageUrl $Url -Html $html) } else { @($Url) }
    if ((Get-SafeCount $pageUrls) -gt $script:MaxGuideArticlePages) {
        $pageUrls = @($pageUrls | Select-Object -First $script:MaxGuideArticlePages)
    }
    $bodyParts = New-Object System.Collections.Generic.List[string]
    $bodyTextDedup = New-Object System.Collections.Generic.HashSet[string]
    foreach ($pu in $pageUrls) {
        $pageHtml = ""
        if ($pu -eq $Url) {
            $pageHtml = $html
        } else {
            try {
                $pageHtml = (Invoke-TextApi -Url $pu).Text
            } catch {
                continue
            }
        }
        if ([string]::IsNullOrWhiteSpace($pageHtml)) { continue }
        $rawBody = Extract-GamerskyBodyHtml -Html $pageHtml
        $cleanBody = Sanitize-NewsHtml -Html $rawBody -PageUrl $pu
        if ([string]::IsNullOrWhiteSpace($cleanBody)) { continue }
        $norm = Normalize-Plain $cleanBody 0
        if ([string]::IsNullOrWhiteSpace($norm)) { continue }
        if (-not $bodyTextDedup.Add($norm)) { continue }
        $bodyParts.Add($cleanBody) | Out-Null
    }
    $body = if ((Get-SafeCount $bodyParts) -gt 0) { ($bodyParts -join "`n<p><br/></p>`n") } else { "" }
    if ([string]::IsNullOrWhiteSpace($cover)) {
        $cover = Extract-FirstImageFromHtml -Html $body -PageUrl $Url
    }
    if ([string]::IsNullOrWhiteSpace($cover)) {
        $cover = Extract-FirstImageFromHtml -Html $html -PageUrl $Url
    }
    if ([string]::IsNullOrWhiteSpace($body)) {
        if ([string]::IsNullOrWhiteSpace($desc)) { return $null }
        $body = "<p>{0}</p>" -f (Html-Escape $desc)
    }
    if ([string]::IsNullOrWhiteSpace($desc)) { $desc = Collapse-DoubledCjk (Normalize-Plain $body 220) }
    if ([string]::IsNullOrWhiteSpace($desc)) { $desc = Normalize-Plain $title 120 }

    $gameName = Guess-GameNameFromTitle $title
    $gameType = if ($isGuide) { Guess-GameTypeFromGuideTitle $title } else { $CN_OTHER }

    return [PSCustomObject]@{
        Title = $title
        Intro = $desc
        Cover = $cover
        Content = $body
        Source = $Url
        IsGuide = [bool]$isGuide
        GameName = $gameName
        GameType = $gameType
    }
}

function Format-NewsParseStats([object]$Item) {
    if ($null -eq $Item) { return "null item" }
    $coverPresent = -not [string]::IsNullOrWhiteSpace([string]$Item.Cover)
    $contentLen = ([string]$Item.Content).Length
    $textLen = (Normalize-Plain ([string]$Item.Content) 0).Length
    $imgCount = [regex]::Matches(([string]$Item.Content), '(?is)<img\b').Count
    return ("cover={0}, contentLen={1}, textLen={2}, imgCount={3}" -f [int][bool]$coverPresent, $contentLen, $textLen, $imgCount)
}

function Should-RepairExistingNews([object]$OldRow, [object]$NewItem) {
    if ($null -eq $OldRow -or $null -eq $NewItem) { return $false }
    $oldContent = Get-ApiString -Obj $OldRow -Name "content"
    $oldPicture = Normalize-Plain (Get-ApiString -Obj $OldRow -Name "picture") 1000
    $newContent = [string]$NewItem.Content
    $newCover = Normalize-Plain ([string]$NewItem.Cover) 1000

    $oldTextLen = (Normalize-Plain $oldContent 0).Length
    $newTextLen = (Normalize-Plain $newContent 0).Length
    $oldImgCount = [regex]::Matches($oldContent, '(?is)<img\b').Count
    $newImgCount = [regex]::Matches($newContent, '(?is)<img\b').Count
    $oldHasDefaultPic = [string]::IsNullOrWhiteSpace($oldPicture) -or ($oldPicture -match '(?i)^upload/news_picture1\.jpg$')
    $newHasCover = -not [string]::IsNullOrWhiteSpace($newCover)

    if ($oldTextLen -lt 180 -and $newTextLen -gt ($oldTextLen + 120)) { return $true }
    if ($oldImgCount -eq 0 -and $newImgCount -gt 0) { return $true }
    if ($oldHasDefaultPic -and $newHasCover) { return $true }
    return $false
}

function Should-RepairExistingGuide([object]$OldRow, [string]$NewBodyHtml, [string]$NewCover) {
    if ($null -eq $OldRow) { return $false }
    if ([string]::IsNullOrWhiteSpace($NewBodyHtml)) { return $false }

    $oldContent = Get-ApiString -Obj $OldRow -Name "youxigonglve"
    $oldPicture = Normalize-Plain (Get-ApiString -Obj $OldRow -Name "youxifengmian") 1000

    $oldTextLen = (Normalize-Plain $oldContent 0).Length
    $newTextLen = (Normalize-Plain $NewBodyHtml 0).Length
    $oldImgCount = [regex]::Matches($oldContent, '(?is)<img\b').Count
    $newImgCount = [regex]::Matches($NewBodyHtml, '(?is)<img\b').Count
    $oldHasDefaultPic = Is-DefaultGameCover $oldPicture
    $newHasCover = -not [string]::IsNullOrWhiteSpace((Normalize-Plain $NewCover 1000))

    if ($oldTextLen -lt 260 -and $newTextLen -gt ($oldTextLen + 140)) { return $true }
    if ($newTextLen -gt ($oldTextLen + 420)) { return $true }
    if ($oldImgCount -eq 0 -and $newImgCount -gt 0) { return $true }
    if ($oldHasDefaultPic -and $newHasCover) { return $true }
    return $false
}

function Repair-ExistingGuideBySource(
    [string]$BaseUrlText,
    [hashtable]$AuthHeaders,
    [System.Collections.IDictionary]$ExistingArticleBySourceMap,
    [switch]$DryRunMode
) {
    if ($null -eq $ExistingArticleBySourceMap -or (Get-SafeCount $ExistingArticleBySourceMap) -eq 0) {
        Write-Log INFO "guide repair by source skipped: no existing source rows"
        return 0
    }
    $updated = 0
    $checked = 0
    foreach ($key in @($ExistingArticleBySourceMap.Keys)) {
        $sourceUrl = Normalize-Plain ([string]$key) 500
        if ([string]::IsNullOrWhiteSpace($sourceUrl)) { continue }
        if ($sourceUrl -notmatch '(?i)^https?://www\.gamersky\.com/handbook/\d{6}/\d+\.shtml') { continue }

        $row = $ExistingArticleBySourceMap[$key]
        if ($null -eq $row) { continue }
        $checked++
        try {
            $item = Parse-GamerskyArticle -Url $sourceUrl
            if ($null -eq $item -or -not $item.IsGuide) { continue }

            $oldGameName = Normalize-Plain (Get-ApiString -Obj $row -Name "youximingcheng") 120
            $oldGameType = Normalize-Plain (Get-ApiString -Obj $row -Name "youxileixing") 60
            if ([string]::IsNullOrWhiteSpace($oldGameType)) { $oldGameType = $CN_OTHER }
            $cover = Normalize-Plain $item.Cover 500
            if ([string]::IsNullOrWhiteSpace($cover)) {
                $cover = Normalize-Plain (Get-ApiString -Obj $row -Name "youxifengmian") 500
            }
            if ([string]::IsNullOrWhiteSpace($cover)) { $cover = "upload/youxiwenzhang_youxifengmian1.jpg" }

            $bodyHtml = @"
<h2>$(Html-Escape $item.Title)</h2>
$($item.Content)
<p><strong>${CN_SOURCE_LABEL}:</strong><a href="$(Html-Escape $sourceUrl)" target="_blank" rel="noopener noreferrer">$(Html-Escape $CN_GAMERSKY_GUIDE)</a></p>
"@
            if (-not (Should-RepairExistingGuide -OldRow $row -NewBodyHtml $bodyHtml -NewCover $cover)) {
                continue
            }

            $idText = Get-ApiString -Obj $row -Name "id"
            $id = 0L
            try { $id = [long]$idText } catch { $id = 0L }
            if ($id -le 0) { continue }

            $updateBody = @{
                id = $id
                youximingcheng = $oldGameName
                youxileixing = $oldGameType
                youxifengmian = $cover
                biaoqian = $CN_GUIDE_TAG
                faxingshang = $CN_GAMERSKY
                youxishipin = ""
                youxigonglve = $bodyHtml
                laiyuanwangzhan = $CN_GAMERSKY_GUIDE
                laiyuanlianjie = $sourceUrl
                yonghuming = (Get-ApiString -Obj $row -Name "yonghuming")
                nicheng = (Get-ApiString -Obj $row -Name "nicheng")
                sfsh = $CN_YES
                shhf = $CN_AUTO_IMPORT
                thumbsupnum = (Get-ApiString -Obj $row -Name "thumbsupnum")
                crazilynum = (Get-ApiString -Obj $row -Name "crazilynum")
                collectnum = (Get-ApiString -Obj $row -Name "collectnum")
                recentclicknum = (Get-ApiString -Obj $row -Name "recentclicknum")
                score = (Get-ApiString -Obj $row -Name "score")
                scorenum = (Get-ApiString -Obj $row -Name "scorenum")
            }
            if (-not $DryRunMode) {
                $updateArticleUrl = "{0}/youxiwenzhang/update" -f $BaseUrlText.TrimEnd("/")
                $ur = Invoke-JsonApi -Method POST -Url $updateArticleUrl -Headers $AuthHeaders -Body $updateBody
                if ($ur.code -ne 0) { throw "update existing guide by source failed" }
            }
            $ExistingArticleBySourceMap[$sourceUrl] = [PSCustomObject]@{
                id = $id
                youximingcheng = $oldGameName
                youxileixing = $oldGameType
                youxifengmian = $cover
                youxigonglve = $bodyHtml
                laiyuanlianjie = $sourceUrl
                yonghuming = (Get-ApiString -Obj $row -Name "yonghuming")
                nicheng = (Get-ApiString -Obj $row -Name "nicheng")
                thumbsupnum = (Get-ApiString -Obj $row -Name "thumbsupnum")
                crazilynum = (Get-ApiString -Obj $row -Name "crazilynum")
                collectnum = (Get-ApiString -Obj $row -Name "collectnum")
                recentclicknum = (Get-ApiString -Obj $row -Name "recentclicknum")
                score = (Get-ApiString -Obj $row -Name "score")
                scorenum = (Get-ApiString -Obj $row -Name "scorenum")
            }
            $updated++
            if (($updated % 20) -eq 0) {
                Write-Log INFO ("guide repair progress: checked={0}, updated={1}" -f $checked, $updated)
            }
            Start-Sleep -Milliseconds 100
        } catch {
            Write-Log WARN ("guide repair failed: {0}" -f $_.Exception.Message)
        }
    }
    Write-Log INFO ("guide repair by source summary: checked={0}, updated={1}" -f $checked, $updated)
    return $updated
}

function Build-GameAliasSet([string]$GameName) {
    $set = New-Object System.Collections.Generic.HashSet[string]
    $name = Normalize-Plain $GameName 120
    if (-not [string]::IsNullOrWhiteSpace($name)) { $null = $set.Add($name) }
    $clean = ($name -replace '\s+', '')
    if (-not [string]::IsNullOrWhiteSpace($clean)) { $null = $set.Add($clean) }
    if ($name -match '\u300a([^\u300b]+)\u300b') {
        $null = $set.Add(($matches[1]))
    }
    $words = $name -split '[\s/|·\-_:：]+'
    foreach ($w in $words) {
        $w2 = Normalize-Plain $w 40
        if ($w2.Length -ge 2) { $null = $set.Add($w2) }
    }
    return @($set)
}

function Is-GuideArticleForGame([string]$GameName, [string]$ArticleTitle, [string]$ArticleContent) {
    $aliases = @(Build-GameAliasSet $GameName)
    if ($aliases.Count -eq 0) { return $false }
    $title = Normalize-Plain $ArticleTitle 300
    $body = Normalize-Plain $ArticleContent 1200
    foreach ($a in $aliases) {
        if ([string]::IsNullOrWhiteSpace($a)) { continue }
        if ($title.Contains($a)) { return $true }
    }
    foreach ($a in $aliases) {
        if ([string]::IsNullOrWhiteSpace($a)) { continue }
        if ($body.Contains($a)) { return $true }
    }
    return $false
}

function Search-GamerskyGuideLinksByGame([string]$GameName, [int]$MaxPages, [int]$MaxLinks) {
    $set = New-Object System.Collections.Generic.HashSet[string]
    $query = UrlEncode ("{0} 攻略" -f (Normalize-Plain $GameName 120))
    for ($p = 1; $p -le $MaxPages; $p++) {
        try {
            $u = "http://soso.gamersky.com/cse/search?q=$query&s=3068275339727451251&nsid=1&p=$p"
            $res = Invoke-TextApi -Url $u
            $links = [regex]::Matches($res.Text, 'https?://www\.gamersky\.com/handbook/\d{6}/\d+\.shtml', 'IgnoreCase') | ForEach-Object { $_.Value }
            foreach ($l in $links) {
                if ($set.Add($l) -and $set.Count -ge $MaxLinks) { break }
            }
            if ($set.Count -ge $MaxLinks) { break }
            Start-Sleep -Milliseconds 80
        } catch {
            continue
        }
    }
    return @($set)
}

function Get-GuideCountMap([object[]]$ArticleRows, [object[]]$GameRows) {
    $map = @{}
    foreach ($g in $GameRows) {
        $name = Normalize-Plain (Get-ApiString -Obj $g -Name "youximingcheng") 120
        if (-not [string]::IsNullOrWhiteSpace($name)) { $map[$name] = 0 }
    }
    foreach ($a in $ArticleRows) {
        $name = Normalize-Plain (Get-ApiString -Obj $a -Name "youximingcheng") 120
        $tag = Normalize-Plain (Get-ApiString -Obj $a -Name "biaoqian") 80
        $src = Normalize-Plain (Get-ApiString -Obj $a -Name "laiyuanwangzhan") 120
        if ([string]::IsNullOrWhiteSpace($name)) { continue }
        if (-not $map.ContainsKey($name)) { continue }
        $isGuide = $false
        if (-not [string]::IsNullOrWhiteSpace($tag) -and $tag -match '攻略|guide') { $isGuide = $true }
        if (-not [string]::IsNullOrWhiteSpace($src) -and $src -match '攻略|guide') { $isGuide = $true }
        if ($isGuide) { $map[$name] = [int]$map[$name] + 1 }
    }
    return $map
}

function Build-GameKeywordSet([object[]]$GameRows) {
    $set = New-Object System.Collections.Generic.HashSet[string]
    foreach ($g in $GameRows) {
        $name = Normalize-Plain (Get-ApiString -Obj $g -Name "youximingcheng") 120
        Add-GameKeywords -Set $set -GameName $name
    }
    return ,$set
}

function Add-GameKeywords([System.Collections.Generic.HashSet[string]]$Set, [string]$GameName) {
    if ($null -eq $Set) { return }
    $name = Normalize-Plain $GameName 120
    if ([string]::IsNullOrWhiteSpace($name)) { return }
    $null = $Set.Add($name)
    $compact = $name -replace '\s+', ''
    if (-not [string]::IsNullOrWhiteSpace($compact)) { $null = $Set.Add($compact) }
    if ($name -match '\u300a([^\u300b]+)\u300b') {
        $n2 = Normalize-Plain $matches[1] 80
        if (-not [string]::IsNullOrWhiteSpace($n2)) { $null = $Set.Add($n2) }
    }
    $parts = $name -split '[\s/|·\-_:：]+'
    foreach ($p in $parts) {
        $k = Normalize-Plain $p 40
        if ($k.Length -ge 2) { $null = $Set.Add($k) }
    }
}

function Is-GameRelatedNews(
    [string]$Title,
    [string]$Intro,
    [string]$Content,
    [string]$Url,
    [ValidateSet("strict","balanced","loose")]
    [string]$Mode = "balanced"
) {
    $titleText = Normalize-Plain $Title 300
    $introText = Normalize-Plain $Intro 500
    $bodyText = Normalize-Plain $Content 2000
    $allText = ("{0} {1} {2}" -f $titleText, $introText, $bodyText)

    $positivePattern = '(?i)(game|steam|esports?|ps[345]|xbox|switch|nintendo|ubisoft|blizzard|sega|capcom|hoyoverse|mihoyo|demo|dlc|patch|trailer|\u6E38\u620F|\u7535\u7ADE|\u4E3B\u673A|\u624B\u6E38|\u7F51\u6E38|\u653B\u7565|\u901A\u5173|\u7248\u672C|\u66F4\u65B0|\u8865\u4E01|\u53D1\u552E|\u5B9E\u673A|\u9884\u544A|\u8BC4\u6D4B|\u516C\u6D4B|\u6D4B\u8BD5|\u5DE5\u4F5C\u5BA4|\u5E27\u7387|\u5F15\u64CE)'
    $negativePattern = '(?i)(\u660E\u661F|\u6F14\u5458|\u7EA2\u6BEF|\u7535\u5F71|\u7535\u89C6\u5267|\u7EFC\u827A|\u604B\u60C5|\u7ED3\u5A5A|\u79BB\u5A5A|\u5A31\u4E50\u5708|\u516B\u5366|\u5947\u95FB|\u79C0\u573A|\u6B4C\u624B|\u7968\u623F)'

    $titlePositive = [regex]::IsMatch($titleText, $positivePattern)
    $introPositive = [regex]::IsMatch($introText, $positivePattern)
    $bodyPositive = [regex]::IsMatch($bodyText, $positivePattern)
    $hasGameBracket = [regex]::IsMatch($titleText, '\u300a[^\u300b]{2,40}\u300b')

    $negativeScore = 0
    if ([regex]::IsMatch($titleText, $negativePattern)) { $negativeScore += 2 }
    if ([regex]::IsMatch($introText, $negativePattern)) { $negativeScore += 1 }
    if ($negativeScore -eq 0 -and [regex]::IsMatch($allText, $negativePattern)) { $negativeScore += 1 }

    # Do not rely on local game库 keywords; classify by content semantics only.
    $modeLower = $Mode.ToLowerInvariant()
    switch ($modeLower) {
        "strict" {
            if ($titlePositive -and $negativeScore -eq 0) { return $true }
            if ($hasGameBracket -and ($titlePositive -or $introPositive) -and $negativeScore -eq 0) { return $true }
            return $false
        }
        "loose" {
            if (($titlePositive -or $introPositive) -and $negativeScore -le 1) { return $true }
            if ($hasGameBracket -and $negativeScore -le 2) { return $true }
            if ($bodyPositive -and ($Url -match '/news/') -and $negativeScore -eq 0) { return $true }
            return $false
        }
        default { # balanced
            if ($titlePositive -and $negativeScore -le 1) { return $true }
            if ($hasGameBracket -and $negativeScore -le 1) { return $true }
            return $false
        }
    }
}

function Get-ApiString([object]$Obj, [string]$Name) {
    if ($null -eq $Obj) { return "" }
    $p = $Obj.PSObject.Properties[$Name]
    if ($null -eq $p -or $null -eq $p.Value) { return "" }
    return [string]$p.Value
}

function Is-HttpUrl([string]$Text) {
    if ([string]::IsNullOrWhiteSpace($Text)) { return $false }
    return $Text -match '^(?i)https?://'
}

function Is-DefaultGameCover([string]$Cover) {
    if ([string]::IsNullOrWhiteSpace($Cover)) { return $true }
    $v = Normalize-Plain $Cover 700
    if ([string]::IsNullOrWhiteSpace($v)) { return $true }
    return ($v -match '(?i)(?:^|/)upload/youxiwenzhang_youxifengmian1\.jpg(?:[\?#].*)?$')
}

function Add-CoverCandidate(
    [System.Collections.Generic.List[string]]$List,
    [string]$Value
) {
    if ($null -eq $List) { return }
    $v = Normalize-Plain $Value 600
    if ([string]::IsNullOrWhiteSpace($v)) { return }
    if ($v -match '^\@\{') { return }
    if (-not (Is-HttpUrl $v)) { return }
    if (-not $List.Contains($v)) { $List.Add($v) | Out-Null }
}

function Resolve-BangumiCover([object]$Item, [string]$SubjectId = "") {
    $candidates = New-Object System.Collections.Generic.List[string]
    Add-CoverCandidate -List $candidates -Value (Get-ApiString -Obj $Item -Name "image")
    foreach ($objName in @("images", "image")) {
        $obj = $null
        try { $obj = $Item.$objName } catch { $obj = $null }
        if ($null -eq $obj) { continue }
        foreach ($field in @("large", "common", "medium", "small", "grid")) {
            Add-CoverCandidate -List $candidates -Value (Get-ApiString -Obj $obj -Name $field)
        }
    }
    foreach ($c in $candidates) {
        if (Is-HttpUrl $c) { return $c }
    }

    if ([string]::IsNullOrWhiteSpace($SubjectId)) {
        $SubjectId = Normalize-Plain (Get-ApiString -Obj $Item -Name "id") 40
    }
    if ([string]::IsNullOrWhiteSpace($SubjectId)) { return "" }

    try {
        $detailUrl = "https://api.bgm.tv/v0/subjects/$SubjectId"
        $detail = Invoke-JsonApi -Method GET -Url $detailUrl -Headers @{}
        if ($null -eq $detail) { return "" }

        $detailCandidates = New-Object System.Collections.Generic.List[string]
        Add-CoverCandidate -List $detailCandidates -Value (Get-ApiString -Obj $detail -Name "image")
        foreach ($objName in @("images", "image")) {
            $obj = $null
            try { $obj = $detail.$objName } catch { $obj = $null }
            if ($null -eq $obj) { continue }
            foreach ($field in @("large", "common", "medium", "small", "grid")) {
                Add-CoverCandidate -List $detailCandidates -Value (Get-ApiString -Obj $obj -Name $field)
            }
        }
        foreach ($dc in $detailCandidates) {
            if (Is-HttpUrl $dc) { return $dc }
        }
    } catch {
        return ""
    }

    return ""
}

function Get-BangumiSubjectIdFromSourceUrl([string]$SourceUrl) {
    $u = Normalize-Plain $SourceUrl 700
    if ([string]::IsNullOrWhiteSpace($u)) { return "" }
    $m = [regex]::Match($u, '(?i)/subject/(\d{1,12})')
    if ($m.Success) { return $m.Groups[1].Value }
    return ""
}

Write-Log INFO ("START cn content sync, baseUrl={0}, dryRun={1}, newsFilterMode={2}" -f $BaseUrl, [bool]$DryRun, $NewsFilterMode)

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

try {
    $initTypeUrl = "{0}/youxileixing/initCommonTypes" -f $BaseUrl.TrimEnd("/")
    $null = Invoke-JsonApi -Method GET -Url $initTypeUrl -Headers @{}
    Write-Log OK "game type initialized"
} catch {
    Write-Log WARN ("init game type failed: {0}" -f $_.Exception.Message)
}

$existingGame = @{}
$gameRows = @()
$existingArticleSource = New-Object System.Collections.Generic.HashSet[string]
$existingNewsTitle = New-Object System.Collections.Generic.HashSet[string]
$existingNewsSource = New-Object System.Collections.Generic.HashSet[string]
$existingNewsBySource = @{}
$existingGameType = New-Object System.Collections.Generic.HashSet[string]
$existingGameBySource = @{}
$existingArticleBySource = @{}

foreach ($r in (Get-PagedRows -Path "/youxileixing/list")) {
    $t = Normalize-Plain (Get-ApiString -Obj $r -Name "youxileixing") 60
    if (-not [string]::IsNullOrWhiteSpace($t)) { $null = $existingGameType.Add($t) }
}
Write-Log INFO ("game type loaded: {0}" -f ([int]$existingGameType.Count))
foreach ($t in $script:CanonicalGameTypes) {
    try {
        Ensure-GameTypeExists -TypeName $t -ExistingTypeSet $existingGameType -BaseUrlText $BaseUrl -AuthHeaders $authHeaders -DryRunMode:$DryRun
    } catch {
        Write-Log WARN ("sync canonical game type failed: {0}" -f $_.Exception.Message)
    }
}

$gameRows = @(Get-PagedRows -Path "/youxiku/list")
$guideGameRows = New-Object System.Collections.Generic.List[object]
foreach ($r in $gameRows) {
    $guideGameRows.Add($r) | Out-Null
    $name = Normalize-Plain (Get-ApiString -Obj $r -Name "youximingcheng") 200
    $type = Normalize-Plain (Get-ApiString -Obj $r -Name "youxileixing") 100
    $src = Normalize-Plain (Get-ApiString -Obj $r -Name "sourceUrl") 500
    if (-not [string]::IsNullOrWhiteSpace($type)) { $null = $existingGameType.Add($type) }
    if (-not [string]::IsNullOrWhiteSpace($name)) {
        $existingGame["$name|$type"] = $true
    }
    if (-not [string]::IsNullOrWhiteSpace($src) -and -not $existingGameBySource.ContainsKey($src)) {
        $existingGameBySource[$src] = $r
    }
}
$articleRows = @(Get-PagedRows -Path "/youxiwenzhang/list")
foreach ($r in $articleRows) {
    $s = Normalize-Plain (Get-ApiString -Obj $r -Name "laiyuanlianjie") 500
    if (-not [string]::IsNullOrWhiteSpace($s)) {
        $null = $existingArticleSource.Add($s)
        if (-not $existingArticleBySource.ContainsKey($s)) {
            $existingArticleBySource[$s] = $r
        }
    }
}
if ($GuideMaxPerGame -lt $GuideMinPerGame) { $GuideMaxPerGame = $GuideMinPerGame }
$guideCountMap = Get-GuideCountMap -ArticleRows $articleRows -GameRows $gameRows
$gameKeywordSetRaw = Build-GameKeywordSet -GameRows $gameRows
$gameKeywordSet = New-Object System.Collections.Generic.HashSet[string]
if ($gameKeywordSetRaw -is [System.Collections.Generic.HashSet[string]]) {
    foreach ($k in $gameKeywordSetRaw) {
        $kk = Normalize-Plain ([string]$k) 120
        if (-not [string]::IsNullOrWhiteSpace($kk)) { $null = $gameKeywordSet.Add($kk) }
    }
} elseif ($gameKeywordSetRaw -is [System.Collections.IEnumerable]) {
    foreach ($k in $gameKeywordSetRaw) {
        $kk = Normalize-Plain ([string]$k) 120
        if (-not [string]::IsNullOrWhiteSpace($kk)) { $null = $gameKeywordSet.Add($kk) }
    }
} elseif ($null -ne $gameKeywordSetRaw) {
    $kk = Normalize-Plain ([string]$gameKeywordSetRaw) 120
    if (-not [string]::IsNullOrWhiteSpace($kk)) { $null = $gameKeywordSet.Add($kk) }
}
foreach ($r in (Get-PagedRows -Path "/news/list")) {
    $t = Normalize-Plain (Get-ApiString -Obj $r -Name "title") 200
    $s = Normalize-Plain (Get-ApiString -Obj $r -Name "sourceUrl") 500
    if (-not [string]::IsNullOrWhiteSpace($t)) { $null = $existingNewsTitle.Add($t) }
    if (-not [string]::IsNullOrWhiteSpace($s)) {
        $null = $existingNewsSource.Add($s)
        if (-not $existingNewsBySource.ContainsKey($s)) { $existingNewsBySource[$s] = $r }
    }
}
Write-Log INFO ("loaded existing data: games={0}, articleSource={1}, newsTitle={2}, newsSource={3}" -f `
    $existingGame.Count, $existingArticleSource.Count, $existingNewsTitle.Count, $existingNewsSource.Count)
Write-Log INFO ("game keyword loaded: {0}" -f ([int]$gameKeywordSet.Count))

$gameInserted = 0
$articleInserted = 0
$articleUpdated = 0
$newsInserted = 0
$skipCount = 0
$failCount = 0
$bangumiSeen = 0
$bangumiNameSkip = 0
$bangumiNoCnNameKept = 0
$gameTypeCorrected = 0
$articleTypeCorrected = 0
$articleTypeSyncedByName = 0
$articleTypeSyncByNameFailed = 0
$gameCoverCorrected = 0
$articleCoverCorrected = 0
$bangumiDefaultCoverCount = 0
$defaultCoverRepairChecked = 0
$defaultCoverRepairFailed = 0
$newsUpdated = 0

if ($RepairExistingGuideArticles) {
    Write-Log INFO "repair existing guide articles start"
    try {
        $articleUpdated += (Repair-ExistingGuideBySource -BaseUrlText $BaseUrl -AuthHeaders $authHeaders -ExistingArticleBySourceMap $existingArticleBySource -DryRunMode:$DryRun)
    } catch {
        $failCount++
        Write-Log WARN ("repair existing guide articles failed: {0}" -f $_.Exception.Message)
    }
}

for ($p = 0; $p -lt $BangumiPages; $p++) {
    $offset = $p * $BangumiPageSize
    $apiUrl = "https://api.bgm.tv/v0/subjects?type=4&limit=$BangumiPageSize&offset=$offset"
    try {
        $res = Invoke-JsonApi -Method GET -Url $apiUrl -Headers @{}
        $items = @($res.data)
        Write-Log INFO ("bangumi page offset={0}, count={1}" -f $offset, $items.Count)
        foreach ($it in $items) {
            try {
                $bangumiSeen++
                $name = Normalize-Plain (Get-ApiString -Obj $it -Name "name_cn") 120
                if ([string]::IsNullOrWhiteSpace($name)) {
                    $name = Normalize-Plain (Get-ApiString -Obj $it -Name "name") 120
                }
                if ([string]::IsNullOrWhiteSpace($name)) {
                    $bangumiNameSkip++
                    $skipCount++
                    continue
                }

                $summary = Normalize-Plain (Get-ApiString -Obj $it -Name "summary") 700
                $summaryHasCn = Has-Cjk $summary
                $nameHasCn = Has-Cjk $name
                if (-not $nameHasCn -and $summaryHasCn) {
                    $mCn = [regex]::Match($summary, '\u300a([^\u300b]{2,40})\u300b')
                    if ($mCn.Success) {
                        $alias = Normalize-Plain $mCn.Groups[1].Value 80
                        if (Has-Cjk $alias) { $name = $alias }
                    }
                }
                $nameHasCn = Has-Cjk $name
                if (-not $nameHasCn) {
                    # Keep entries when display name is non-CJK so import still has usable game seeds.
                    $bangumiNoCnNameKept++
                }

                $gameType = Resolve-GameTypeFromBangumi -Item $it -Name $name -Summary $summary
                try {
                    Ensure-GameTypeExists -TypeName $gameType -ExistingTypeSet $existingGameType -BaseUrlText $BaseUrl -AuthHeaders $authHeaders -DryRunMode:$DryRun
                } catch {
                    Write-Log WARN ("sync game type failed: {0}" -f $_.Exception.Message)
                }
                $platform = Normalize-Platform (Normalize-Plain (Get-ApiString -Obj $it -Name "platform") 120)
                $publisher = Normalize-Publisher ""

                $score10 = 0.0
                $scoreTotal = 0
                try { $score10 = [double]$it.rating.score } catch { $score10 = 0.0 }
                try { $scoreTotal = [int]$it.rating.total } catch { $scoreTotal = 0 }
                $score10 = [Math]::Round($score10, 1)
                if ($score10 -lt 0) { $score10 = 0.0 }
                if ($score10 -gt 10) { $score10 = 10.0 }

                if (-not (Has-Cjk $summary)) {
                    $summary = "{0}{1}" -f $name, $CN_SUMMARY_SUFFIX
                }
                $jianjie = ("{0}: {1}/10. {2}" -f $CN_SCORE_LABEL, [Math]::Round($score10,1), $summary)

                $id = Normalize-Plain (Get-ApiString -Obj $it -Name "id") 40
                $cover = Resolve-BangumiCover -Item $it -SubjectId $id
                if ([string]::IsNullOrWhiteSpace($cover)) {
                    $cover = "upload/youxiwenzhang_youxifengmian1.jpg"
                    $bangumiDefaultCoverCount++
                    Write-Log WARN ("bangumi cover fallback default: name={0}, sourceId={1}" -f $name, $id)
                }

                $sourceUrl = if ([string]::IsNullOrWhiteSpace($id)) { "https://bgm.tv" } else { "https://bgm.tv/subject/$id" }
                $gKey = "$name|$gameType"
                Add-GameKeywords -Set $gameKeywordSet -GameName $name

                if ($existingGameBySource.ContainsKey($sourceUrl)) {
                    $oldGame = $existingGameBySource[$sourceUrl]
                    $oldIdText = Normalize-Plain (Get-ApiString -Obj $oldGame -Name "id") 40
                    $oldName = Normalize-Plain (Get-ApiString -Obj $oldGame -Name "youximingcheng") 200
                    $oldType = Normalize-Plain (Get-ApiString -Obj $oldGame -Name "youxileixing") 100
                    if (-not [string]::IsNullOrWhiteSpace($oldName) -and -not [string]::IsNullOrWhiteSpace($oldType)) {
                        $oldKey = "$oldName|$oldType"
                        if ($existingGame.ContainsKey($oldKey)) { $existingGame.Remove($oldKey) | Out-Null }
                    }
                    if (-not [string]::IsNullOrWhiteSpace($oldName)) {
                        $existingGame["$oldName|$gameType"] = $true
                    }
                    $existingGame[$gKey] = $true
                    if (-not [string]::IsNullOrWhiteSpace($oldIdText) -and $oldType -ne $gameType) {
                        if (-not $DryRun) {
                            $oldId = 0L
                            try { $oldId = [long]$oldIdText } catch { $oldId = 0L }
                            if ($oldId -gt 0) {
                                $updateGameUrl = "{0}/youxiku/update" -f $BaseUrl.TrimEnd("/")
                                $updateGameBody = @{ id = $oldId; youxileixing = $gameType }
                                $ur = Invoke-JsonApi -Method POST -Url $updateGameUrl -Headers $authHeaders -Body $updateGameBody
                                if ($ur.code -ne 0) { throw "update game type failed" }
                            }
                        }
                        $gameTypeCorrected++
                        Write-Log OK ("game type corrected: {0} => {1}" -f $oldName, $gameType)
                    }
                    $oldCover = Normalize-Plain (Get-ApiString -Obj $oldGame -Name "fengmian") 500
                    $needGameCoverFix = (Is-DefaultGameCover $oldCover) -and (-not (Is-DefaultGameCover $cover))
                    if ($needGameCoverFix -and -not [string]::IsNullOrWhiteSpace($oldIdText)) {
                        if (-not $DryRun) {
                            $oldId = 0L
                            try { $oldId = [long]$oldIdText } catch { $oldId = 0L }
                            if ($oldId -gt 0) {
                                $updateCoverUrl = "{0}/youxiku/update" -f $BaseUrl.TrimEnd("/")
                                $updateCoverBody = @{ id = $oldId; fengmian = $cover }
                                $ucr = Invoke-JsonApi -Method POST -Url $updateCoverUrl -Headers $authHeaders -Body $updateCoverBody
                                if ($ucr.code -ne 0) { throw "update game cover failed" }
                            }
                        }
                        $gameCoverCorrected++
                        Write-Log OK ("game cover corrected: {0}" -f $oldName)
                    }
                }

                if (-not $existingGame.ContainsKey($gKey)) {
                    $gameBody = @{
                        youximingcheng = $name
                        youxileixing = $gameType
                        pingtai = $platform
                        changshang = $publisher
                        fengmian = $cover
                        jianjie = $jianjie
                        sourceSite = $CN_BANGUMI
                        sourceUrl = $sourceUrl
                        sfsh = $CN_YES
                        shhf = $CN_AUTO_IMPORT
                    }
                    if (-not $DryRun) {
                        $saveGameUrl = "{0}/youxiku/save" -f $BaseUrl.TrimEnd("/")
                        $r = Invoke-JsonApi -Method POST -Url $saveGameUrl -Headers $authHeaders -Body $gameBody
                        if ($r.code -ne 0) { throw "save game failed" }
                    }
                    $existingGame[$gKey] = $true
                    $guideGameRows.Add([PSCustomObject]@{
                        youximingcheng = $name
                        youxileixing = $gameType
                        fengmian = $cover
                    }) | Out-Null
                    $gameInserted++
                    Write-Log OK ("game inserted: {0}" -f $name)
                }

                if ($existingArticleBySource.ContainsKey($sourceUrl)) {
                    $oldArticle = $existingArticleBySource[$sourceUrl]
                    $oldArticleIdText = Normalize-Plain (Get-ApiString -Obj $oldArticle -Name "id") 40
                    $oldArticleType = Normalize-Plain (Get-ApiString -Obj $oldArticle -Name "youxileixing") 100
                    if (-not [string]::IsNullOrWhiteSpace($oldArticleIdText) -and $oldArticleType -ne $gameType) {
                        if (-not $DryRun) {
                            $oldArticleId = 0L
                            try { $oldArticleId = [long]$oldArticleIdText } catch { $oldArticleId = 0L }
                            if ($oldArticleId -gt 0) {
                                $updateArticleUrl = "{0}/youxiwenzhang/update" -f $BaseUrl.TrimEnd("/")
                                $updateArticleBody = @{ id = $oldArticleId; youxileixing = $gameType }
                                $ar = Invoke-JsonApi -Method POST -Url $updateArticleUrl -Headers $authHeaders -Body $updateArticleBody
                                if ($ar.code -ne 0) { throw "update article type failed" }
                            }
                        }
                        $articleTypeCorrected++
                        Write-Log OK ("article type corrected: {0} => {1}" -f $name, $gameType)
                    }
                    $oldArticleCover = Normalize-Plain (Get-ApiString -Obj $oldArticle -Name "youxifengmian") 500
                    $needArticleCoverFix = (Is-DefaultGameCover $oldArticleCover) -and (-not (Is-DefaultGameCover $cover))
                    if ($needArticleCoverFix -and -not [string]::IsNullOrWhiteSpace($oldArticleIdText)) {
                        if (-not $DryRun) {
                            $oldArticleId = 0L
                            try { $oldArticleId = [long]$oldArticleIdText } catch { $oldArticleId = 0L }
                            if ($oldArticleId -gt 0) {
                                $updateArticleCoverUrl = "{0}/youxiwenzhang/update" -f $BaseUrl.TrimEnd("/")
                                $updateArticleCoverBody = @{ id = $oldArticleId; youxifengmian = $cover }
                                $acr = Invoke-JsonApi -Method POST -Url $updateArticleCoverUrl -Headers $authHeaders -Body $updateArticleCoverBody
                                if ($acr.code -ne 0) { throw "update article cover failed" }
                            }
                        }
                        $articleCoverCorrected++
                        Write-Log OK ("article cover corrected: {0}" -f $name)
                    }
                }

                if (-not $existingArticleSource.Contains($sourceUrl)) {
                    $articleHtml = @"
<h2>$(Html-Escape $name)</h2>
<p>${CN_GAME_TYPE_LABEL}: $(Html-Escape $gameType)</p>
<p>${CN_PLATFORM_LABEL}: $(Html-Escape $platform)</p>
<p>${CN_SCORE_LABEL}: $([Math]::Round($score10,1))/10</p>
<p>$(Html-Escape $summary)</p>
<p><strong>${CN_SOURCE_LABEL}:</strong><a href="$(Html-Escape $sourceUrl)" target="_blank" rel="noopener noreferrer">$(Html-Escape $CN_BANGUMI)</a></p>
"@
                    $articleBody = @{
                        youximingcheng = $name
                        youxileixing = $gameType
                        youxifengmian = $cover
                        biaoqian = $CN_GAME_DATA
                        faxingshang = $publisher
                        youxishipin = ""
                        fabushijian = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
                        youxigonglve = $articleHtml
                        laiyuanwangzhan = $CN_BANGUMI
                        laiyuanlianjie = $sourceUrl
                        yonghuming = $AdminUser
                        nicheng = $CN_CONTENT_CRAWL
                        sfsh = $CN_YES
                        shhf = $CN_AUTO_IMPORT
                        thumbsupnum = 0
                        crazilynum = 0
                        collectnum = 0
                        clicktime = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
                        recentclicknum = 0
                        score = $score10
                        scorenum = $scoreTotal
                    }
                    if (-not $DryRun) {
                        $saveArticleUrl = "{0}/youxiwenzhang/save" -f $BaseUrl.TrimEnd("/")
                        $r = Invoke-JsonApi -Method POST -Url $saveArticleUrl -Headers $authHeaders -Body $articleBody
                        if ($r.code -ne 0) { throw "save article failed" }
                    }
                    $null = $existingArticleSource.Add($sourceUrl)
                    $articleInserted++
                    Write-Log OK ("article inserted: {0}" -f $name)
                }
            } catch {
                $failCount++
                Write-Log WARN ("bangumi item failed: {0}" -f $_.Exception.Message)
            }
        }
    } catch {
        $failCount++
        Write-Log WARN ("bangumi page failed offset={0}: {1}" -f $offset, $_.Exception.Message)
    }
}
Write-Log INFO ("bangumi summary: seen={0}, skippedNoName={1}, keptNonCnName={2}" -f `
    $bangumiSeen, $bangumiNameSkip, $bangumiNoCnNameKept)
Write-Log INFO ("type corrected summary: game={0}, article={1}" -f $gameTypeCorrected, $articleTypeCorrected)
Write-Log INFO ("cover summary: defaultFallback={0}, gameCoverCorrected={1}, articleCoverCorrected={2}" -f `
    $bangumiDefaultCoverCount, $gameCoverCorrected, $articleCoverCorrected)

if ($RepairBangumiDefaultCovers) {
    Write-Log INFO "repair default cover start"
    foreach ($g in $gameRows) {
        try {
            if ($null -eq $g) { continue }
            $oldCover = Normalize-Plain (Get-ApiString -Obj $g -Name "fengmian") 500
            if (-not (Is-DefaultGameCover $oldCover)) { continue }

            $sourceUrl = Normalize-Plain (Get-ApiString -Obj $g -Name "sourceUrl") 500
            $subjectId = Get-BangumiSubjectIdFromSourceUrl -SourceUrl $sourceUrl
            if ([string]::IsNullOrWhiteSpace($subjectId)) { continue }

            $defaultCoverRepairChecked++
            $newCover = Resolve-BangumiCover -Item $null -SubjectId $subjectId
            if (Is-DefaultGameCover $newCover) { continue }

            $gameIdText = Normalize-Plain (Get-ApiString -Obj $g -Name "id") 40
            $gameName = Normalize-Plain (Get-ApiString -Obj $g -Name "youximingcheng") 120
            if ([string]::IsNullOrWhiteSpace($gameIdText)) { continue }

            if (-not $DryRun) {
                $gameId = 0L
                try { $gameId = [long]$gameIdText } catch { $gameId = 0L }
                if ($gameId -gt 0) {
                    $updateGameUrl = "{0}/youxiku/update" -f $BaseUrl.TrimEnd("/")
                    $updateGameBody = @{ id = $gameId; fengmian = $newCover }
                    $ug = Invoke-JsonApi -Method POST -Url $updateGameUrl -Headers $authHeaders -Body $updateGameBody
                    if ($ug.code -ne 0) { throw "repair game cover failed" }
                }
            }
            $gameCoverCorrected++

            if ($existingArticleBySource.ContainsKey($sourceUrl)) {
                $oldArticle = $existingArticleBySource[$sourceUrl]
                $oldArticleCover = Normalize-Plain (Get-ApiString -Obj $oldArticle -Name "youxifengmian") 500
                $oldArticleIdText = Normalize-Plain (Get-ApiString -Obj $oldArticle -Name "id") 40
                $needArticleFix = (Is-DefaultGameCover $oldArticleCover) -and (-not [string]::IsNullOrWhiteSpace($oldArticleIdText))
                if ($needArticleFix) {
                    if (-not $DryRun) {
                        $oldArticleId = 0L
                        try { $oldArticleId = [long]$oldArticleIdText } catch { $oldArticleId = 0L }
                        if ($oldArticleId -gt 0) {
                            $updateArticleUrl = "{0}/youxiwenzhang/update" -f $BaseUrl.TrimEnd("/")
                            $updateArticleBody = @{ id = $oldArticleId; youxifengmian = $newCover }
                            $ua = Invoke-JsonApi -Method POST -Url $updateArticleUrl -Headers $authHeaders -Body $updateArticleBody
                            if ($ua.code -ne 0) { throw "repair article cover failed" }
                        }
                    }
                    $articleCoverCorrected++
                }
            }
            Write-Log OK ("default cover repaired: {0}" -f $gameName)
        } catch {
            $defaultCoverRepairFailed++
            Write-Log WARN ("default cover repair failed: {0}" -f $_.Exception.Message)
        }
    }
    Write-Log INFO ("repair default cover summary: checked={0}, failed={1}, gameCoverCorrected={2}, articleCoverCorrected={3}" -f `
        $defaultCoverRepairChecked, $defaultCoverRepairFailed, $gameCoverCorrected, $articleCoverCorrected)
}

# Fallback sync: align article game type by game name to cover records whose source URL
# cannot be matched during bangumi-source correction.
$gameTypeByName = @{}
foreach ($g in (Get-PagedRows -Path "/youxiku/list")) {
    $gNameKey = Normalize-NameKey (Get-ApiString -Obj $g -Name "youximingcheng")
    if ([string]::IsNullOrWhiteSpace($gNameKey)) { continue }
    $gType = Normalize-Plain (Get-ApiString -Obj $g -Name "youxileixing") 100
    if ([string]::IsNullOrWhiteSpace($gType)) { continue }
    if (-not $gameTypeByName.ContainsKey($gNameKey)) {
        $gameTypeByName[$gNameKey] = $gType
        continue
    }
    $existingType = [string]$gameTypeByName[$gNameKey]
    if ($existingType -eq $CN_OTHER -and $gType -ne $CN_OTHER) {
        $gameTypeByName[$gNameKey] = $gType
    }
}

foreach ($a in $articleRows) {
    try {
        $aIdText = Normalize-Plain (Get-ApiString -Obj $a -Name "id") 40
        $aNameKey = Normalize-NameKey (Get-ApiString -Obj $a -Name "youximingcheng")
        if ([string]::IsNullOrWhiteSpace($aIdText) -or [string]::IsNullOrWhiteSpace($aNameKey)) { continue }
        if (-not $gameTypeByName.ContainsKey($aNameKey)) { continue }
        $targetType = Normalize-Plain ([string]$gameTypeByName[$aNameKey]) 100
        if ([string]::IsNullOrWhiteSpace($targetType)) { continue }
        $oldType = Normalize-Plain (Get-ApiString -Obj $a -Name "youxileixing") 100
        if ($oldType -eq $targetType) { continue }

        if (-not $DryRun) {
            $aId = 0L
            try { $aId = [long]$aIdText } catch { $aId = 0L }
            if ($aId -le 0) { continue }
            $updateArticleUrl = "{0}/youxiwenzhang/update" -f $BaseUrl.TrimEnd("/")
            $updateArticleBody = @{ id = $aId; youxileixing = $targetType }
            $ar = Invoke-JsonApi -Method POST -Url $updateArticleUrl -Headers $authHeaders -Body $updateArticleBody
            if ($ar.code -ne 0) { throw "update article type by name failed" }
        }
        $articleTypeSyncedByName++
    } catch {
        $articleTypeSyncByNameFailed++
        $failCount++
        Write-Log WARN ("article type sync by name failed: {0}" -f $_.Exception.Message)
    }
}
Write-Log INFO ("article type sync by name summary: updated={0}, failed={1}" -f `
    $articleTypeSyncedByName, $articleTypeSyncByNameFailed)

Write-Log INFO ("guide game pool prepared: {0}, game keyword now: {1}" -f $guideGameRows.Count, ([int]$gameKeywordSet.Count))
Write-Log INFO ("guide fill start: min={0}, max={1}, searchPagesPerGame={2}" -f $GuideMinPerGame, $GuideMaxPerGame, $GuideSearchPagesPerGame)
foreach ($g in $guideGameRows) {
    try {
        $gName = Normalize-Plain (Get-ApiString -Obj $g -Name "youximingcheng") 120
        $gType = Normalize-Plain (Get-ApiString -Obj $g -Name "youxileixing") 60
        if ([string]::IsNullOrWhiteSpace($gName)) { continue }
        if ([string]::IsNullOrWhiteSpace($gType)) { $gType = $CN_OTHER }

        $current = 0
        if ($guideCountMap.ContainsKey($gName)) { $current = [int]$guideCountMap[$gName] }
        if ($current -ge $GuideMinPerGame) { continue }

        $needed = $GuideMinPerGame - $current
        $canAdd = $GuideMaxPerGame - $current
        if ($canAdd -le 0) { continue }
        if ($needed -gt $canAdd) { $needed = $canAdd }

        $maxLinksForGame = [Math]::Max($GuideLimitPerList, $GuideMaxPerGame * 4)
        $candidateLinks = @(Search-GamerskyGuideLinksByGame -GameName $gName -MaxPages $GuideSearchPagesPerGame -MaxLinks $maxLinksForGame)
        if ($candidateLinks.Count -eq 0) {
            Write-Log WARN ("guide search empty: {0}" -f $gName)
            continue
        }

        $addedForGame = 0
        foreach ($u in $candidateLinks) {
            if ($addedForGame -ge $needed) { break }
            $sourceKey = Normalize-Plain $u 500
            $existingGuideRow = $null
            if (-not [string]::IsNullOrWhiteSpace($sourceKey) -and $existingArticleBySource.ContainsKey($sourceKey)) {
                $existingGuideRow = $existingArticleBySource[$sourceKey]
            }

            $item = $null
            try {
                $item = Parse-GamerskyArticle -Url $u
            } catch {
                $failCount++
                Write-Log WARN ("guide parse failed: {0}" -f $_.Exception.Message)
                continue
            }
            if ($null -eq $item -or -not $item.IsGuide) { continue }
            if (-not (Is-GuideArticleForGame -GameName $gName -ArticleTitle $item.Title -ArticleContent $item.Content)) { continue }

            $cover = Normalize-Plain $item.Cover 500
            if ([string]::IsNullOrWhiteSpace($cover)) {
                $cover = Normalize-Plain (Get-ApiString -Obj $g -Name "fengmian") 500
            }
            if ([string]::IsNullOrWhiteSpace($cover)) { $cover = "upload/youxiwenzhang_youxifengmian1.jpg" }

            $bodyHtml = @"
<h2>$(Html-Escape $item.Title)</h2>
$($item.Content)
<p><strong>${CN_SOURCE_LABEL}:</strong><a href="$(Html-Escape $u)" target="_blank" rel="noopener noreferrer">$(Html-Escape $CN_GAMERSKY_GUIDE)</a></p>
"@

            $articleBody = @{
                youximingcheng = $gName
                youxileixing = $gType
                youxifengmian = $cover
                biaoqian = $CN_GUIDE_TAG
                faxingshang = $CN_GAMERSKY
                youxishipin = ""
                fabushijian = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
                youxigonglve = $bodyHtml
                laiyuanwangzhan = $CN_GAMERSKY_GUIDE
                laiyuanlianjie = $u
                yonghuming = $AdminUser
                nicheng = $CN_CONTENT_CRAWL
                sfsh = $CN_YES
                shhf = $CN_AUTO_IMPORT
                thumbsupnum = 0
                crazilynum = 0
                collectnum = 0
                clicktime = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
                recentclicknum = 0
                score = 0
                scorenum = 0
            }
            if ($null -ne $existingGuideRow) {
                if (-not (Should-RepairExistingGuide -OldRow $existingGuideRow -NewBodyHtml $bodyHtml -NewCover $cover)) {
                    $skipCount++
                    continue
                }
                $guideIdText = Get-ApiString -Obj $existingGuideRow -Name "id"
                if ([string]::IsNullOrWhiteSpace($guideIdText)) {
                    $skipCount++
                    continue
                }
                $guideId = 0L
                try { $guideId = [long]$guideIdText } catch { $guideId = 0L }
                if ($guideId -le 0) {
                    $skipCount++
                    continue
                }

                $updateBody = @{
                    id = $guideId
                    youximingcheng = $gName
                    youxileixing = $gType
                    youxifengmian = $cover
                    biaoqian = $CN_GUIDE_TAG
                    faxingshang = $CN_GAMERSKY
                    youxishipin = ""
                    youxigonglve = $bodyHtml
                    laiyuanwangzhan = $CN_GAMERSKY_GUIDE
                    laiyuanlianjie = $u
                    yonghuming = $AdminUser
                    nicheng = $CN_CONTENT_CRAWL
                    sfsh = $CN_YES
                    shhf = $CN_AUTO_IMPORT
                    thumbsupnum = (Get-ApiString -Obj $existingGuideRow -Name "thumbsupnum")
                    crazilynum = (Get-ApiString -Obj $existingGuideRow -Name "crazilynum")
                    collectnum = (Get-ApiString -Obj $existingGuideRow -Name "collectnum")
                    recentclicknum = (Get-ApiString -Obj $existingGuideRow -Name "recentclicknum")
                    score = (Get-ApiString -Obj $existingGuideRow -Name "score")
                    scorenum = (Get-ApiString -Obj $existingGuideRow -Name "scorenum")
                }
                if (-not $DryRun) {
                    $updateArticleUrl = "{0}/youxiwenzhang/update" -f $BaseUrl.TrimEnd("/")
                    $ur = Invoke-JsonApi -Method POST -Url $updateArticleUrl -Headers $authHeaders -Body $updateBody
                    if ($ur.code -ne 0) { throw "update existing guide article failed" }
                }
                if (-not [string]::IsNullOrWhiteSpace($sourceKey)) {
                    $existingArticleBySource[$sourceKey] = [PSCustomObject]@{
                        id = $guideId
                        youxifengmian = $cover
                        youxigonglve = $bodyHtml
                        laiyuanlianjie = $u
                        thumbsupnum = (Get-ApiString -Obj $existingGuideRow -Name "thumbsupnum")
                        crazilynum = (Get-ApiString -Obj $existingGuideRow -Name "crazilynum")
                        collectnum = (Get-ApiString -Obj $existingGuideRow -Name "collectnum")
                        recentclicknum = (Get-ApiString -Obj $existingGuideRow -Name "recentclicknum")
                        score = (Get-ApiString -Obj $existingGuideRow -Name "score")
                        scorenum = (Get-ApiString -Obj $existingGuideRow -Name "scorenum")
                    }
                }
                $articleUpdated++
                Write-Log OK ("guide article repaired: game={0}, title={1}" -f $gName, $item.Title)
                Start-Sleep -Milliseconds 120
                continue
            }
            if (-not $DryRun) {
                $saveArticleUrl = "{0}/youxiwenzhang/save" -f $BaseUrl.TrimEnd("/")
                $r = Invoke-JsonApi -Method POST -Url $saveArticleUrl -Headers $authHeaders -Body $articleBody
                if ($r.code -ne 0) { throw "save guide article failed" }
            }
            $null = $existingArticleSource.Add($u)
            if (-not [string]::IsNullOrWhiteSpace($sourceKey)) { $existingArticleBySource[$sourceKey] = $articleBody }
            $articleInserted++
            $addedForGame++
            if (-not $guideCountMap.ContainsKey($gName)) { $guideCountMap[$gName] = 0 }
            $guideCountMap[$gName] = [int]$guideCountMap[$gName] + 1
            Write-Log OK ("guide article inserted: game={0}, title={1}" -f $gName, $item.Title)
            Start-Sleep -Milliseconds 120
        }

        if ($addedForGame -gt 0) {
            Write-Log INFO ("guide fill result: game={0}, added={1}, now={2}" -f $gName, $addedForGame, $guideCountMap[$gName])
        } else {
            Write-Log WARN ("guide fill no match: game={0}, current={1}, target={2}" -f $gName, $current, $GuideMinPerGame)
        }
    } catch {
        $failCount++
        Write-Log WARN ("guide fill failed for game: {0}" -f $_.Exception.Message)
    }
}

$newsListUrls = @(
    "https://www.gamersky.com/news/",
    "https://www.gamersky.com/ent/"
)
$newsLinks = New-Object System.Collections.Generic.HashSet[string]
foreach ($listUrl in $newsListUrls) {
    try {
        $t = Invoke-TextApi -Url $listUrl
        $links = Extract-GamerskyLinks -Html $t.Text | Where-Object { $_ -match '/(news|ent)/' }
        $added = 0
        foreach ($u in $links) {
            if ($newsLinks.Add($u)) { $added++ }
            if ($added -ge $NewsLimitPerList) { break }
        }
        Write-Log INFO ("news list parsed: {0}, added={1}" -f $listUrl, $added)
    } catch {
        $failCount++
        Write-Log WARN ("news list failed: {0}" -f $_.Exception.Message)
    }
}

foreach ($u in @($newsLinks)) {
    try {
        $sourceKey = Normalize-Plain $u 500
        $existingNewsRow = $null
        if (-not [string]::IsNullOrWhiteSpace($sourceKey) -and $existingNewsBySource.ContainsKey($sourceKey)) {
            $existingNewsRow = $existingNewsBySource[$sourceKey]
        }
        $item = Parse-GamerskyArticle -Url $u
        if ($null -eq $item) {
            $skipCount++
            continue
        }
        Write-Log INFO ("news parsed: {0} => {1}" -f $item.Title, (Format-NewsParseStats -Item $item))
        if ($null -ne $existingNewsRow) {
            if (Should-RepairExistingNews -OldRow $existingNewsRow -NewItem $item) {
                $newsId = Get-ApiString -Obj $existingNewsRow -Name "id"
                if (-not [string]::IsNullOrWhiteSpace($newsId)) {
                    $updatedBody = @{
                        id = [long]$newsId
                        title = $item.Title
                        introduction = $item.Intro
                        picture = $item.Cover
                        content = $item.Content
                        sourceSite = $CN_GAMERSKY
                        sourceUrl = $item.Source
                        thumbsupnum = (Get-ApiString -Obj $existingNewsRow -Name "thumbsupnum")
                        crazilynum = (Get-ApiString -Obj $existingNewsRow -Name "crazilynum")
                        collectnum = (Get-ApiString -Obj $existingNewsRow -Name "collectnum")
                    }
                    if (-not $DryRun) {
                        $updateNewsUrl = "{0}/news/update" -f $BaseUrl.TrimEnd("/")
                        $ur = Invoke-JsonApi -Method POST -Url $updateNewsUrl -Headers $authHeaders -Body $updatedBody
                        if ($ur.code -ne 0) { throw "update existing news failed" }
                    }
                    $existingNewsBySource[$sourceKey] = [PSCustomObject]@{
                        id = $newsId
                        title = $item.Title
                        introduction = $item.Intro
                        picture = $item.Cover
                        content = $item.Content
                        sourceUrl = $item.Source
                        thumbsupnum = (Get-ApiString -Obj $existingNewsRow -Name "thumbsupnum")
                        crazilynum = (Get-ApiString -Obj $existingNewsRow -Name "crazilynum")
                        collectnum = (Get-ApiString -Obj $existingNewsRow -Name "collectnum")
                    }
                    $newsUpdated++
                    Write-Log OK ("news repaired: id={0}, title={1}" -f $newsId, $item.Title)
                } else {
                    $skipCount++
                }
            } else {
                $skipCount++
            }
            continue
        }
        $titleKey = Normalize-Plain $item.Title 200
        if ($existingNewsTitle.Contains($titleKey)) {
            $skipCount++
            $null = $existingNewsSource.Add($u)
            continue
        }
        if (-not (Is-GameRelatedNews -Title $item.Title -Intro $item.Intro -Content $item.Content -Url $u -Mode $NewsFilterMode)) {
            $skipCount++
            Write-Log INFO ("news skipped(not game related): {0}" -f $item.Title)
            continue
        }

        $newsBody = @{
            title = $item.Title
            introduction = $item.Intro
            picture = $item.Cover
            content = $item.Content
            sourceSite = $CN_GAMERSKY
            sourceUrl = $item.Source
            thumbsupnum = 0
            crazilynum = 0
            collectnum = 0
        }
        if (-not $DryRun) {
            $saveNewsUrl = "{0}/news/save" -f $BaseUrl.TrimEnd("/")
            $r = Invoke-JsonApi -Method POST -Url $saveNewsUrl -Headers $authHeaders -Body $newsBody
            if ($r.code -ne 0) { throw "save news failed" }
        }
        $null = $existingNewsTitle.Add($titleKey)
        $null = $existingNewsSource.Add($u)
        $newsInserted++
        Write-Log OK ("news inserted: {0}" -f $item.Title)
        Start-Sleep -Milliseconds 120
    } catch {
        $failCount++
        Write-Log WARN ("news item failed: {0} => {1}" -f $u, $_.Exception.Message)
    }
}

Write-Log INFO ("END cn content sync, gameInserted={0}, articleInserted={1}, articleUpdated={2}, newsInserted={3}, newsUpdated={4}, skipped={5}, failed={6}" -f `
    $gameInserted, $articleInserted, $articleUpdated, $newsInserted, $newsUpdated, $skipCount, $failCount)
Write-Log INFO ("log file: {0}" -f $script:LogFile)




