# Regenerates the mod icon in both resource trees:
#   common/src/main/resources/assets/betterpvphitboxes/icon.png
#   mc26/common/src/main/resources/assets/betterpvphitboxes/icon.png
#
# Deterministic vector-style drawing with System.Drawing - no generative model is involved, so the
# result is reproducible from this file alone. Run it from anywhere:
#
#     powershell -ExecutionPolicy Bypass -File tools\makeicon.ps1
#
# The image carries no text and no metadata identifying anyone.

Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$size = 256

$bmp = [System.Drawing.Bitmap]::new($size, $size)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode      = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.PixelOffsetMode    = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality

# ---------------------------------------------------------------- background
$rect = [System.Drawing.Rectangle]::new(0, 0, $size, $size)
$bg = [System.Drawing.Drawing2D.LinearGradientBrush]::new(
	$rect,
	[System.Drawing.Color]::FromArgb(255, 34, 40, 52),
	[System.Drawing.Color]::FromArgb(255, 10, 12, 17),
	[System.Drawing.Drawing2D.LinearGradientMode]::ForwardDiagonal)
$g.FillRectangle($bg, $rect)
$bg.Dispose()

# ---------------------------------------------------------------- water
# A wavy line running corner to corner splits the icon: cobweb above and to the left, water below
# and to the right. That is the whole idea of the mod in one image.
function New-Wave {
	param([float]$Base, [float]$Slope, [float]$Amp, [float]$Phase, [float]$Wavelength, [int]$Steps = 96)
	$pts = [System.Collections.Generic.List[System.Drawing.PointF]]::new()
	for ($i = 0; $i -le $Steps; $i++) {
		$x = $size * $i / $Steps
		$y = $Base + $Slope * $x + $Amp * [Math]::Sin(($x / $Wavelength) + $Phase)
		$pts.Add([System.Drawing.PointF]::new([float]$x, [float]$y))
	}
	# The leading comma stops PowerShell from unrolling the list into the output pipeline.
	return ,$pts
}

$surface = [System.Drawing.PointF[]](New-Wave -Base 122 -Slope 0.40 -Amp 7 -Phase 0 -Wavelength 24)

$waterPoly = [System.Collections.Generic.List[System.Drawing.PointF]]::new()
$waterPoly.AddRange($surface)
$waterPoly.Add([System.Drawing.PointF]::new($size, $size))
$waterPoly.Add([System.Drawing.PointF]::new(0, $size))
$water = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(104, 32, 104, 178))
$g.FillPolygon($water, $waterPoly.ToArray())
$water.Dispose()

# the waterline itself, brighter than the fill so the split reads at small sizes
$surfPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(200, 132, 206, 246), 2.8)
$surfPen.StartCap = 'Round'; $surfPen.EndCap = 'Round'; $surfPen.LineJoin = 'Round'
$g.DrawLines($surfPen, $surface)
$surfPen.Dispose()

# ripples under the surface
$rippleAlpha = @(126, 94, 66)
for ($i = 0; $i -lt 3; $i++) {
	$wave = [System.Drawing.PointF[]](New-Wave -Base (150 + $i * 26) -Slope 0.40 `
			-Amp 5 -Phase (0.9 + $i * 0.75) -Wavelength 30)
	$rp = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb($rippleAlpha[$i], 168, 222, 250), 2.0)
	$rp.StartCap = 'Round'; $rp.EndCap = 'Round'; $rp.LineJoin = 'Round'
	$g.DrawLines($rp, $wave)
	$rp.Dispose()
}

# ---------------------------------------------------------------- cobweb
function Draw-Web {
	param(
		[System.Drawing.Graphics]$G,
		[float]$Ox, [float]$Oy,
		[float]$MaxR,
		[double]$AFrom, [double]$ATo,
		[int]$Spokes,
		[double[]]$Radii,
		[int]$Alpha,
		[float]$Width
	)
	$pen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb($Alpha, 196, 209, 224), $Width)
	$pen.StartCap = 'Round'; $pen.EndCap = 'Round'; $pen.LineJoin = 'Round'

	$angles = @()
	for ($i = 0; $i -lt $Spokes; $i++) {
		$angles += $AFrom + ($ATo - $AFrom) * $i / ($Spokes - 1)
	}

	foreach ($a in $angles) {
		$r = $a * [Math]::PI / 180
		$G.DrawLine($pen, $Ox, $Oy, [float]($Ox + [Math]::Cos($r) * $MaxR), [float]($Oy + [Math]::Sin($r) * $MaxR))
	}

	for ($i = 0; $i -lt $angles.Count - 1; $i++) {
		foreach ($rr in $Radii) {
			$pts = [System.Collections.Generic.List[System.Drawing.PointF]]::new()
			$steps = 12
			for ($s = 0; $s -le $steps; $s++) {
				$t = $s / $steps
				$ang = ($angles[$i] + ($angles[$i + 1] - $angles[$i]) * $t) * [Math]::PI / 180
				$sag = $rr * (1.0 - 0.11 * [Math]::Sin([Math]::PI * $t))
				$pts.Add([System.Drawing.PointF]::new(
					[float]($Ox + [Math]::Cos($ang) * $sag),
					[float]($Oy + [Math]::Sin($ang) * $sag)))
			}
			$G.DrawLines($pen, $pts.ToArray())
		}
	}
	$pen.Dispose()
}

# big web anchored in the top-left corner
Draw-Web -G $g -Ox -16 -Oy -16 -MaxR 226 -AFrom 3 -ATo 87 -Spokes 6 -Radii @(70, 118, 166, 214) -Alpha 134 -Width 2.3
# a smaller web hanging off the top-right, so the cobweb is not only a corner decoration
Draw-Web -G $g -Ox 250 -Oy -18 -MaxR 108 -AFrom 95 -ATo 168 -Spokes 4 -Radii @(46, 86) -Alpha 96 -Width 2.0

# ---------------------------------------------------------------- hitbox box
# A player hitbox is 0.6 x 1.8 blocks, so a tall slim box is the recognisable shape.
$fx0 = 83.0; $fy0 = 58.0
$fx1 = 141.0; $fy1 = 218.0
$dx = 32.0; $dy = -30.0
$bx0 = $fx0 + $dx; $by0 = $fy0 + $dy
$bx1 = $fx1 + $dx; $by1 = $fy1 + $dy

$edges = @(
	# front face
	@($fx0, $fy0, $fx1, $fy0), @($fx1, $fy0, $fx1, $fy1),
	@($fx1, $fy1, $fx0, $fy1), @($fx0, $fy1, $fx0, $fy0),
	# back face
	@($bx0, $by0, $bx1, $by0), @($bx1, $by0, $bx1, $by1),
	@($bx1, $by1, $bx0, $by1), @($bx0, $by1, $bx0, $by0),
	# connecting edges
	@($fx0, $fy0, $bx0, $by0), @($fx1, $fy0, $bx1, $by0),
	@($fx1, $fy1, $bx1, $by1), @($fx0, $fy1, $bx0, $by1)
)

# dark backing stroke: keeps the bright wires crisp where they cross the web and the water
$backing = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(170, 7, 10, 15), 9.0)
foreach ($e in $edges) { $g.DrawLine($backing, [float]$e[0], [float]$e[1], [float]$e[2], [float]$e[3]) }
$backing.Dispose()

# faint volume, so it reads as a box rather than a flat rectangle
$front = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(12, 235, 244, 255))
$g.FillPolygon($front, [System.Drawing.PointF[]]@(
	[System.Drawing.PointF]::new($fx0, $fy0),
	[System.Drawing.PointF]::new($fx1, $fy0),
	[System.Drawing.PointF]::new($fx1, $fy1),
	[System.Drawing.PointF]::new($fx0, $fy1)))
$front.Dispose()

$top = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(30, 235, 244, 255))
$g.FillPolygon($top, [System.Drawing.PointF[]]@(
	[System.Drawing.PointF]::new($fx0, $fy0),
	[System.Drawing.PointF]::new($bx0, $by0),
	[System.Drawing.PointF]::new($bx1, $by0),
	[System.Drawing.PointF]::new($fx1, $fy0)))
$top.Dispose()

$side = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(16, 235, 244, 255))
$g.FillPolygon($side, [System.Drawing.PointF[]]@(
	[System.Drawing.PointF]::new($fx1, $fy0),
	[System.Drawing.PointF]::new($bx1, $by0),
	[System.Drawing.PointF]::new($bx1, $by1),
	[System.Drawing.PointF]::new($fx1, $fy1)))
$side.Dispose()

# the crisp hitbox wireframe itself (flat caps + mitre joins = sharp corners)
$box = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 242, 249, 255), 4.4)
foreach ($e in $edges) { $g.DrawLine($box, [float]$e[0], [float]$e[1], [float]$e[2], [float]$e[3]) }
$box.Dispose()

# a few strands crossing in front of the box, so it sits "inside" the web
$frontStrands = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(120, 210, 221, 234), 2.1)
$frontStrands.StartCap = 'Round'; $frontStrands.EndCap = 'Round'
$g.DrawLine($frontStrands, 14, 112, 92, 146)
$g.DrawLine($frontStrands, 152, 120, 244, 92)
$g.DrawLine($frontStrands, 96, 236, 172, 202)
$frontStrands.Dispose()

# ---------------------------------------------------------------- frame
$frame = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 82, 95, 117), 3.0)
$g.DrawRectangle($frame, 1.5, 1.5, $size - 4, $size - 4)
$frame.Dispose()

$g.Dispose()

$iconPath = Join-Path $root 'common\src\main\resources\assets\betterpvphitboxes\icon.png'
$bmp.Save($iconPath, [System.Drawing.Imaging.ImageFormat]::Png)

# The 26.x tree has its own resources folder, so the same icon is written there too.
$iconPath26 = Join-Path $root 'mc26\common\src\main\resources\assets\betterpvphitboxes\icon.png'
$bmp.Save($iconPath26, [System.Drawing.Imaging.ImageFormat]::Png)

# ------------------------------------------------- preview: how it reads when small
function Down([System.Drawing.Bitmap]$Src, [int]$N) {
	$small = [System.Drawing.Bitmap]::new($N, $N)
	$sg = [System.Drawing.Graphics]::FromImage($small)
	$sg.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
	$sg.DrawImage($Src, 0, 0, $N, $N)
	$sg.Dispose()
	return $small
}

$s64 = Down $bmp 64
$s32 = Down $bmp 32

$pad = 16
$prev = [System.Drawing.Bitmap]::new($pad * 4 + 256 * 3, 256 + $pad * 2)
$pg = [System.Drawing.Graphics]::FromImage($prev)
$pg.Clear([System.Drawing.Color]::FromArgb(255, 52, 52, 52))
$pg.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$pg.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$pg.DrawImage($bmp, $pad, $pad, 256, 256)
$pg.DrawImage($s64, $pad * 2 + 256, $pad, 256, 256)
$pg.DrawImage($s32, $pad * 3 + 512, $pad, 256, 256)
$pg.Dispose()

$prevPath = Join-Path $env:TEMP 'icon_preview.png'
$prev.Save($prevPath, [System.Drawing.Imaging.ImageFormat]::Png)

$s32.Dispose(); $s64.Dispose(); $prev.Dispose(); $bmp.Dispose()

$fi = Get-Item $iconPath
"icon    : $iconPath  ($($fi.Length) bytes)"
"icon 26 : $iconPath26  ($((Get-Item $iconPath26).Length) bytes)"
"preview : $prevPath   [256px | 64px upscaled | 32px upscaled]"
