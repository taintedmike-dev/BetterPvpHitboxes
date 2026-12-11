# Puts the overlay in front of a real second player, so the drawing code can actually be looked at.
#
#   powershell -NoProfile -ExecutionPolicy Bypass -File tools/two-player.ps1 -Version 1.21.11
#
# It starts a dev server and two dev clients (each in its own run directory, declared in
# gradle/target.gradle), waits until both have joined, builds a small scene over RCON - creative mode,
# a cobweb at 0,-60,0, the guest standing in it, the observer five blocks south with the view angle set,
# name tags hidden by a team - then presses F2 in the observer's window and copies the captures into
# -OutDir. Afterwards it stops everything it started.
#
# Captures: on-hud, on, off (F9 pressed), wall (a stone wall between the two players) and angle (the
# observer moved to a corner view); they are copied into -OutDir, %TEMP%\cobweb-shots by default.
# JAVA_HOME is taken from the environment when it is set, otherwise from the newest Prism runtime.
# Nothing here is part of the mod; it exists to answer "does it actually draw, on this version".
#
# Two things it depends on, both easy to lose:
#   * a client whose options.txt the game rejects keeps the defaults and shows the accessibility
#     onboarding screen instead of connecting, so the seed file carries no key bindings at all and the
#     game is left to write its own;
#   * the game reads a posted key from its scan code, not from the virtual key.
param(
  [string]$Target  = 'v1_21_11',
  [string]$Version = '1.21.11',
  [switch]$Keep,
  [string]$OutDir  = (Join-Path $env:TEMP 'cobweb-shots')
)

$ErrorActionPreference = 'Continue'

Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
public class W32 {
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr hWnd, uint msg, IntPtr wParam, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr hWnd);
}
'@

$VK_F1 = 0x70; $SC_F1 = 0x3B
$VK_F2 = 0x71; $SC_F2 = 0x3C
$VK_F9 = 0x78; $SC_F9 = 0x43

# ---------------------------------------------------------------- RCON

function New-Rcon([int]$Port = 25575) {
  $client = New-Object System.Net.Sockets.TcpClient
  $client.ReceiveTimeout = 8000
  $client.Connect('127.0.0.1', $Port)
  return @{ Client = $client; Stream = $client.GetStream() }
}

function Send-Rcon($conn, [int]$Id, [int]$Type, [string]$Body) {
  $bytes = [System.Text.Encoding]::UTF8.GetBytes($Body)
  $len = 4 + 4 + $bytes.Length + 2
  $packet = New-Object byte[] (4 + $len)
  [Array]::Copy([BitConverter]::GetBytes([int]$len), 0, $packet, 0, 4)
  [Array]::Copy([BitConverter]::GetBytes([int]$Id), 0, $packet, 4, 4)
  [Array]::Copy([BitConverter]::GetBytes([int]$Type), 0, $packet, 8, 4)
  [Array]::Copy($bytes, 0, $packet, 12, $bytes.Length)
  $conn.Stream.Write($packet, 0, $packet.Length)
  $conn.Stream.Flush()
}

function Read-Rcon($conn) {
  $lenBytes = New-Object byte[] 4
  $read = 0
  while ($read -lt 4) {
    $n = $conn.Stream.Read($lenBytes, $read, 4 - $read)
    if ($n -le 0) { return $null }
    $read += $n
  }
  $len = [BitConverter]::ToInt32($lenBytes, 0)
  $data = New-Object byte[] $len
  $read = 0
  while ($read -lt $len) {
    $n = $conn.Stream.Read($data, $read, $len - $read)
    if ($n -le 0) { return $null }
    $read += $n
  }
  $text = ''
  if (($len - 10) -gt 0) { $text = [System.Text.Encoding]::UTF8.GetString($data, 8, $len - 10) }
  return @{ Id = [BitConverter]::ToInt32($data, 0); Type = [BitConverter]::ToInt32($data, 4); Body = $text }
}

$rconPort = 25575
# Generated per run: the server and the harness share it, and no password is stored in the repo.
$rconPass = [guid]::NewGuid().ToString('N').Substring(0, 16)

function Rcon-Login {
  $conn = New-Rcon $rconPort
  Send-Rcon $conn 1 3 $rconPass
  $auth = Read-Rcon $conn
  if (-not $auth -or $auth.Id -eq -1) { $conn.Client.Close(); throw 'RCON authentication failed' }
  return $conn
}

function Rcon([string]$Command) {
  $conn = Rcon-Login
  Send-Rcon $conn 2 2 $Command
  $reply = Read-Rcon $conn
  Start-Sleep -Milliseconds 120
  while ($null -ne $reply -and $conn.Stream.DataAvailable) {
    $more = Read-Rcon $conn
    if ($more) { $reply.Body += $more.Body }
  }
  $conn.Client.Close()
  if ($reply) { return $reply.Body.Trim() }
  return ''
}

# ---------------------------------------------------------------- helpers

function Write-Step([string]$Text) { Write-Output ("  " + $Text) }

# A failure must never leave a dev client or the server behind: the windows would sit there, and the
# next run would find the port taken.
function Fail([string]$Message) {
  Write-Output ("  FAILED: " + $Message)
  Get-DevPids | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }
  exit 1
}

# Anything that goes wrong has to take the three dev processes with it, or the next run finds a
# server still holding the port.
trap {
  Write-Output ("ERROR: " + $_.Exception.Message)
  Get-DevPids | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }
  exit 1
}

function Get-DevPids {
  return @(Get-CimInstance Win32_Process |
    Where-Object { $_.Name -eq 'java.exe' -and $_.CommandLine -and $_.CommandLine -match 'devlaunchinjector' } |
    ForEach-Object { $_.ProcessId })
}

function Wait-Window([int]$ProcessId, [int]$TimeoutSeconds = 180) {
  $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
  while ((Get-Date) -lt $deadline) {
    $p = Get-Process -Id $ProcessId -ErrorAction SilentlyContinue
    if ($p -and $p.MainWindowHandle -ne 0) { return $p.MainWindowHandle }
    Start-Sleep -Milliseconds 500
  }
  return [IntPtr]::Zero
}

function Start-DevRun([string]$Task) {
  $before = Get-DevPids
  Start-Process -FilePath (Join-Path $root 'gradlew.bat') -ArgumentList (":${Target}:${Task}"), '--console=plain' `
    -WorkingDirectory $root -WindowStyle Hidden
  $deadline = (Get-Date).AddSeconds(240)
  while ((Get-Date) -lt $deadline) {
    Start-Sleep -Milliseconds 700
    $now = Get-DevPids
    $new = @($now | Where-Object { $before -notcontains $_ })
    if ($new.Count -ge 1) { return $new[0] }
  }
  return 0
}

function Wait-LogMatch([string]$Path, [string]$Pattern, [int]$TimeoutSeconds = 240) {
  $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
  while ((Get-Date) -lt $deadline) {
    if (Test-Path $Path) {
      $hit = Select-String -Path $Path -Pattern $Pattern -SimpleMatch -ErrorAction SilentlyContinue | Select-Object -First 1
      if ($hit) { return $hit.Line }
    }
    Start-Sleep -Seconds 2
  }
  return $null
}

# Vanilla writes options.txt as `key:value` lines. Two things about that file matter here:
#
#  * a file with no `version:` line goes through the data fixers, and those throw on any key binding
#    they do not recognise - which is exactly what a mod's own binding is;
#  * a binding written by one Minecraft version can be unparseable in another (mouse buttons changed
#    spelling), and a file the game cannot read is thrown away and replaced with defaults.
#
# Either failure is quiet but visible: the game keeps the defaults and shows the accessibility
# onboarding screen ("turn the narrator off") instead of going anywhere, so the client sits there
# until somebody clicks. Seeding a file that the game always accepts is therefore not cosmetic.
# Every key binding is dropped, the version line is kept when the base has one, and the mod's binding
# is only added once the game itself has rewritten the file with its own version.
function Merge-Options([string]$Dir, [string]$Base, [hashtable]$Overrides, [switch]$WithModKey) {
  $out = New-Object System.Collections.Generic.List[string]
  $seen = @{}
  $hasVersion = $false

  foreach ($line in [System.IO.File]::ReadAllLines($Base)) {
    $i = $line.IndexOf(':')
    if ($i -le 0) { continue }
    $k = $line.Substring(0, $i)
    if ($k -eq 'version') { $hasVersion = $true }
    if ($k -like 'key_*') { continue }
    if ($Overrides.ContainsKey($k)) {
      if (-not $seen.ContainsKey($k)) { $out.Add($k + ':' + $Overrides[$k]) }
      $seen[$k] = $true
      continue
    }
    $out.Add($line)
  }

  foreach ($k in $Overrides.Keys) {
    if (-not $seen.ContainsKey($k)) { $out.Add($k + ':' + $Overrides[$k]) }
  }

  if ($WithModKey -and $hasVersion) { $out.Add('key_key.betterpvphitboxes.toggle:key.keyboard.f9') }

  [System.IO.File]::WriteAllLines((Join-Path $Dir 'options.txt'), $out, (New-Object System.Text.UTF8Encoding($false)))
  return $hasVersion
}

$script:hostHwnd = [IntPtr]::Zero

# The game reads a posted key from the *scan code* in lParam, not the virtual key, so each of these
# has to carry its own scancode or every press arrives as F2.
function Key([int]$VirtualKey, [int]$ScanCode) {
  [void][W32]::SetForegroundWindow($script:hostHwnd)
  Start-Sleep -Milliseconds 500
  $down = [IntPtr]([int64](([int64]$ScanCode -shl 16) -bor 1))
  $up = [IntPtr]([int64](0xC0000000L -bor ([int64]$ScanCode -shl 16) -bor 1))
  [void][W32]::PostMessage($script:hostHwnd, 0x0100, [IntPtr]$VirtualKey, $down)
  Start-Sleep -Milliseconds 120
  [void][W32]::PostMessage($script:hostHwnd, 0x0101, [IntPtr]$VirtualKey, $up)
  Start-Sleep -Milliseconds 400
}

function Shot([string]$Dir, [string]$Name) {
  $shotDir = Join-Path $Dir 'screenshots'
  New-Item -ItemType Directory -Path $shotDir -Force | Out-Null
  $before = @(Get-ChildItem $shotDir -Filter *.png -ErrorAction SilentlyContinue | ForEach-Object { $_.Name })

  for ($attempt = 1; $attempt -le 3; $attempt++) {
    [void][W32]::SetForegroundWindow($script:hostHwnd)
    Start-Sleep -Milliseconds 500
    [void][W32]::PostMessage($script:hostHwnd, 0x0100, [IntPtr]$VK_F2, [IntPtr]([int64](([int64]$SC_F2 -shl 16) -bor 1)))
    Start-Sleep -Milliseconds 150
    [void][W32]::PostMessage($script:hostHwnd, 0x0101, [IntPtr]$VK_F2, [IntPtr]([int64](0xC0000000L -bor ([int64]$SC_F2 -shl 16) -bor 1)))
    Start-Sleep -Seconds 4
    $new = @(Get-ChildItem $shotDir -Filter *.png -ErrorAction SilentlyContinue |
      Where-Object { $before -notcontains $_.Name } | Sort-Object LastWriteTime)
    if ($new.Count -gt 0) {
      $dest = Join-Path $OutDir $Name
      Copy-Item $new[-1].FullName $dest -Force
      Write-Output ("  shot {0} <- {1} ({2} bytes)" -f $Name, $new[-1].Name, $new[-1].Length)
      # the "Saved screenshot" chat line would otherwise be in the next shot
      Start-Sleep -Seconds 7
      return $dest
    }
    Write-Output ("  attempt $attempt for $Name wrote nothing")
  }
  Write-Output "  FAILED to capture $Name"
  return $null
}

# ---------------------------------------------------------------- setup

$root      = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $root 'gradlew.bat'))) {
  throw "run this from the repository (expected gradlew.bat next to tools/): $root"
}
$project   = Join-Path $root "versions\$Version"
$serverDir = Join-Path $project 'run-server'
$hostDir   = Join-Path $project 'run-host'
$guestDir  = Join-Path $project 'run-guest'
$serverLog = Join-Path $serverDir 'logs\latest.log'
$gamePort  = 25599

New-Item -ItemType Directory -Path $OutDir -Force | Out-Null

Write-Output "=== $Version ==="

Get-DevPids | ForEach-Object {
  Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue
  Write-Step "stopped stale dev process $_"
}
Start-Sleep -Seconds 2

# server files
New-Item -ItemType Directory -Path $serverDir -Force | Out-Null
[System.IO.File]::WriteAllText((Join-Path $serverDir 'eula.txt'),
  "eula=true`n", (New-Object System.Text.UTF8Encoding($false)))

$props = @(
  'level-name=world',
  'level-type=minecraft:flat',
  'generate-structures=false',
  'online-mode=false',
  'enforce-secure-profile=false',
  "server-port=$gamePort",
  'server-ip=',
  'max-players=4',
  'gamemode=creative',
  'difficulty=peaceful',
  'allow-flight=true',
  'spawn-protection=0',
  'view-distance=8',
  'simulation-distance=8',
  'sync-chunk-writes=false',
  'enable-rcon=true',
  "rcon.port=$rconPort",
  "rcon.password=$rconPass",
  'broadcast-rcon-to-ops=false',
  'motd=PvpHitboxes harness'
)
[System.IO.File]::WriteAllLines((Join-Path $serverDir 'server.properties'), $props,
  (New-Object System.Text.UTF8Encoding($false)))
Write-Step 'server files written (flat world, offline mode, port 25599, rcon 25575)'

# the guest's options are seeded from a file the game itself has written for this version
$base = Join-Path $project 'run\options.txt'
if (-not (Test-Path $base)) { $base = Join-Path $root 'versions\1.21.1\run\options.txt' }
Write-Step ("options base: " + $base.Replace($root + '\', ''))

$common = @{
  'onboardAccessibility'  = 'false'
  'skipMultiplayerWarning' = 'true'
  'joinedFirstServer'     = 'true'
  'tutorialStep'          = 'none'
  'narrator'              = '0'
  'narratorHotkey'        = 'false'
  'guiScale'              = '2'
  'renderDistance'        = '8'
  'simulationDistance'    = '8'
  'hideGui'               = 'false'
  'fullscreen'            = 'false'
  'pauseOnLostFocus'      = 'false'
  'autoJump'              = 'false'
}

New-Item -ItemType Directory -Path $guestDir -Force | Out-Null
Merge-Options $guestDir $base $common | Out-Null
Write-Step 'guest options seeded (no key bindings, so the game always reads it)'

# the observer's config: a colour no vanilla overlay uses, a thick line and a tint
$cfgDir = Join-Path $hostDir 'config'
New-Item -ItemType Directory -Path $cfgDir -Force | Out-Null
$cfg = @'
{
  "enabled": true,
  "showCobweb": true,
  "showSwimming": true,
  "showCrawling": true,
  "showGliding": true,
  "cobwebColor": "#1A80FF",
  "swimmingColor": "#1A80FF",
  "crawlingColor": "#1A80FF",
  "glidingColor": "#FF0000",
  "lineWidth": 3.0,
  "maxDistance": 64,
  "fill": true,
  "fillOpacity": 0.35
}
'@
[System.IO.File]::WriteAllText((Join-Path $cfgDir 'betterpvphitboxes.json'), $cfg,
  (New-Object System.Text.UTF8Encoding($false)))
Write-Step 'observer config seeded (cobweb #1A80FF, width 3.0, tint on at 35%)'

if (Test-Path $serverLog) { Remove-Item $serverLog -Force }

# ---------------------------------------------------------------- server

# Gradle needs a JDK that can target this Minecraft version. Prefer one the launcher already installed
# (Prism keeps them under %APPDATA%); otherwise whatever JAVA_HOME already points at is used as-is.
if (-not $env:JAVA_HOME) {
  $best = $null; $bestMajor = 0
  foreach ($d in @(Get-ChildItem (Join-Path $env:APPDATA 'PrismLauncher\java') -Directory -ErrorAction SilentlyContinue)) {
    $exe = Join-Path $d.FullName 'bin\java.exe'
    if (-not (Test-Path $exe)) { continue }
    $m = [regex]::Match((& $exe -version 2>&1 | Out-String), 'version "(\d+)')
    if ($m.Success -and [int]$m.Groups[1].Value -gt $bestMajor) {
      $bestMajor = [int]$m.Groups[1].Value; $best = $d.FullName
    }
  }
  if ($best) { $env:JAVA_HOME = $best }
}
Write-Step ("JAVA_HOME: " + $(if ($env:JAVA_HOME) { $env:JAVA_HOME } else { 'not set, using gradle default' }))
Write-Step ("captures: " + $OutDir)

$serverPid = Start-DevRun 'runServer'
Write-Step "dev server starting (pid $serverPid)"

$done = Wait-LogMatch $serverLog 'Done (' 420
if (-not $done) {
  if (Test-Path $serverLog) { Get-Content $serverLog -Tail 30 | ForEach-Object { Write-Output ('    ' + $_) } }
  Fail 'the server never finished starting'
}
Write-Step ("server up: " + $done.Trim())

# ---------------------------------------------------------------- guest

$guestPid = Start-DevRun 'runClientGuest'
Write-Step "guest client starting (pid $guestPid)"
$guestJoin = Wait-LogMatch $serverLog ' joined the game' 300
if (-not $guestJoin) {
  Get-Content $serverLog -Tail 25 | ForEach-Object { Write-Output ('    ' + $_) }
  Fail 'the guest never joined (onboarding screen, or the server was not reachable)'
}
$guestName = ([regex]::Match($guestJoin, '([A-Za-z0-9_]+) joined the game')).Groups[1].Value
Write-Step "guest in the world as '$guestName'"

# the game has now rewritten the guest's options with this version's data version
$guestOptions = Join-Path $guestDir 'options.txt'
$guestLog = Join-Path $guestDir 'logs\latest.log'
if ((Test-Path $guestLog) -and (Select-String -Path $guestLog -Pattern 'Failed to load options' -SimpleMatch -ErrorAction SilentlyContinue)) {
  Write-Step 'WARNING: the guest ignored its options file - expect the onboarding screen next time'
}
$hasVersion = (Test-Path $guestOptions) -and ((Select-String -Path $guestOptions -Pattern '^version:' -ErrorAction SilentlyContinue) -ne $null)
Write-Step ("guest options now carry a version line: " + $hasVersion)

Merge-Options $hostDir $guestOptions $common -WithModKey | Out-Null
Write-Step ('observer options seeded from the guest file' + $(if ($hasVersion) { ', F9 bound' } else { ', no F9 (version line missing)' }))

# ---------------------------------------------------------------- observer

$hostPid = Start-DevRun 'runClientHost'
Write-Step "observer client starting (pid $hostPid)"

$deadline = (Get-Date).AddSeconds(300)
$hostName = $null
while ((Get-Date) -lt $deadline -and -not $hostName) {
  Start-Sleep -Seconds 2
  $joins = @(Select-String -Path $serverLog -Pattern ' joined the game' -ErrorAction SilentlyContinue)
  foreach ($j in $joins) {
    $n = ([regex]::Match($j.Line, '([A-Za-z0-9_]+) joined the game')).Groups[1].Value
    if ($n -and $n -ne $guestName) { $hostName = $n }
  }
}
if (-not $hostName) {
  Get-Content $serverLog -Tail 25 | ForEach-Object { Write-Output ('    ' + $_) }
  Fail 'the observer never joined'
}
Write-Step "observer in the world as '$hostName'"

$script:hostHwnd = Wait-Window $hostPid 120
if ($script:hostHwnd -eq [IntPtr]::Zero) {
  Fail 'the observer window never appeared'
}
Write-Step 'observer window found'

$hostLog = Join-Path $hostDir 'logs\latest.log'
if ((Select-String -Path $hostLog -Pattern 'Failed to load options' -SimpleMatch -ErrorAction SilentlyContinue)) {
  Write-Step 'WARNING: the observer ignored its options file (key binding and HUD seeds will be lost)'
}

Start-Sleep -Seconds 6

# ---------------------------------------------------------------- scene

Write-Step ("rcon list -> " + (Rcon 'list'))

Rcon 'gamerule doDaylightCycle false' | Out-Null
Rcon 'gamerule doWeatherCycle false' | Out-Null
Rcon 'gamerule doMobSpawning false' | Out-Null
Rcon 'time set noon' | Out-Null
Rcon 'weather clear' | Out-Null
Rcon 'difficulty peaceful' | Out-Null
Rcon "gamemode creative $guestName" | Out-Null
Rcon "gamemode creative $hostName" | Out-Null
Rcon 'team add hidden' | Out-Null
Rcon 'team modify hidden nametagVisibility never' | Out-Null
Rcon "team join hidden $guestName" | Out-Null
Rcon "team join hidden $hostName" | Out-Null
Rcon 'setblock 0 -60 0 cobweb' | Out-Null
Rcon "tp $guestName 0.5 -60 0.5 0 0" | Out-Null
Rcon "tp $hostName 0.5 -60 5.5 180 8" | Out-Null
Write-Step 'scene built: cobweb at 0,-60,0, subject inside it, observer 5 blocks south'

Start-Sleep -Seconds 3

# ---------------------------------------------------------------- capture

Shot $hostDir 'on-hud.png'

Key $VK_F1 $SC_F1
Start-Sleep -Seconds 1
Shot $hostDir 'on.png'

Key $VK_F9 $SC_F9
Start-Sleep -Seconds 1
Shot $hostDir 'off.png'

Key $VK_F9 $SC_F9
Start-Sleep -Seconds 1

Rcon 'fill -2 -60 3 2 -58 3 stone' | Out-Null
Start-Sleep -Seconds 1
Shot $hostDir 'wall.png'
Rcon 'fill -2 -60 3 2 -58 3 air' | Out-Null

Rcon "tp $hostName 3.6 -60 3.6 135 12" | Out-Null
Start-Sleep -Seconds 2
Shot $hostDir 'angle.png'

Key $VK_F1 $SC_F1

# the config must come back with the overlay switched on again
$state = Get-Content (Join-Path $cfgDir 'betterpvphitboxes.json') -Raw
Write-Step ('config after the toggles: enabled=' + ([regex]::Match($state, '"enabled":\s*(true|false)')).Groups[1].Value)

Write-Output '=== done ==='
if (-not $Keep) {
  Get-DevPids | ForEach-Object {
    Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue
    Write-Step "stopped dev process $_"
  }
}
