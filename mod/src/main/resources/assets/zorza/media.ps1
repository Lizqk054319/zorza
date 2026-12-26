# Zora Client: reads what Spotify is playing (Windows media controls) and passes play/next/previous.
param([string]$CmdFile, [int]$ParentId)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$asTask = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
function Await($op, $type) {
    $t = $asTask.MakeGenericMethod($type).Invoke($null, @($op))
    [void]$t.Wait(3000)
    return $t.Result
}
$mgrType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
$propType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType = WindowsRuntime]
$mgr = Await ($mgrType::RequestAsync()) $mgrType
function B64([string]$s) { return [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$s)) }
while ($true) {
    if ($ParentId -gt 0 -and -not (Get-Process -Id $ParentId -ErrorAction SilentlyContinue)) { exit }
    $line = 'NONE'
    try {
        $s = $mgr.GetSessions() | Where-Object { $_.SourceAppUserModelId -match 'spotify' } | Select-Object -First 1
        if ($s) {
            if ($CmdFile -and (Test-Path -LiteralPath $CmdFile)) {
                $c = (Get-Content -LiteralPath $CmdFile -Raw).Trim()
                Remove-Item -LiteralPath $CmdFile -Force
                if ($c -eq 'toggle') { [void](Await ($s.TryTogglePlayPauseAsync()) ([bool])) }
                if ($c -eq 'next') { [void](Await ($s.TrySkipNextAsync()) ([bool])) }
                if ($c -eq 'prev') { [void](Await ($s.TrySkipPreviousAsync()) ([bool])) }
            }
            $p = Await ($s.TryGetMediaPropertiesAsync()) $propType
            $t = $s.GetTimelineProperties()
            $on = [int]($s.GetPlaybackInfo().PlaybackStatus -eq 'Playing')
            $pos = $t.Position.TotalMilliseconds
            if ($on -eq 1 -and $t.LastUpdatedTime.Year -gt 2000) { $pos += ([DateTimeOffset]::Now - $t.LastUpdatedTime).TotalMilliseconds }
            $line = 'SONG ' + (B64 $p.Title) + ' ' + (B64 $p.Artist) + ' ' + $on + ' ' + [long]$pos + ' ' + [long]$t.EndTime.TotalMilliseconds
        }
    } catch { $line = 'NONE' }
    [Console]::Out.WriteLine($line)
    [Console]::Out.Flush()
    Start-Sleep -Milliseconds 700
}
