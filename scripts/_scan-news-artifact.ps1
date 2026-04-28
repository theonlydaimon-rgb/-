$base = "http://localhost:8080/springboot49c2c"
$u = "$base/news/list?page=1&limit=200"
$r = Invoke-RestMethod -UseBasicParsing -Method Get -Uri $u -TimeoutSec 20
$rows = @($r.data.list)
foreach($n in $rows){
  $c = [string]$n.content
  $hit1 = $c -match '"\$href""\s*target=""_blank""\s*rel=""noopener noreferrer"">"'
  $hit2 = $c -match '"\$src""\s*/>"'
  if($hit1 -or $hit2){
    Write-Output ("ID={0};TITLE={1}" -f $n.id, $n.title)
    $m = [regex]::Match($c, '.{0,80}"\$href""\s*target=""_blank""\s*rel=""noopener noreferrer"">".{0,80}', 'Singleline')
    if($m.Success){ Write-Output ("HREF_SNIP=" + $m.Value) }
    $m2 = [regex]::Match($c, '.{0,80}"\$src""\s*/>".{0,80}', 'Singleline')
    if($m2.Success){ Write-Output ("SRC_SNIP=" + $m2.Value) }
  }
}
