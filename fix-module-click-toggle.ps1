$ErrorActionPreference = "Stop"

$Target = Join-Path (Get-Location) "src/main/java/meteordevelopment/meteorclient/gui/themes/meteor/widgets/WMeteorModule.java"

if (-not (Test-Path $Target)) {
    throw "WMeteorModule.java was not found. Run this script from the root of Bananaclient-full-source."
}

$Source = [System.IO.File]::ReadAllText($Target)

$RequiredImports = @(
    "import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;",
    "import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;",
    "import static meteordevelopment.meteorclient.MeteorClient.mc;"
)

foreach ($Import in $RequiredImports) {
    if (-not $Source.Contains($Import)) {
        $PackageMatch = [regex]::Match($Source, '(?m)^package\s+[^;]+;\s*')
        if (-not $PackageMatch.Success) {
            throw "Could not locate package declaration in WMeteorModule.java."
        }
        $Source = $Source.Insert($PackageMatch.Index + $PackageMatch.Length, "`r`n$Import`r`n")
    }
}

$Method = @'
@Override
protected void onPressed(int button) {
    if (button == MOUSE_BUTTON_LEFT) {
        // Left click: activate or deactivate this module immediately.
        module.toggle();
    } else if (button == MOUSE_BUTTON_RIGHT) {
        // Right click: open this module's settings.
        mc.gui.setScreen(theme.moduleScreen(module));
    }
}
'@

$Pattern = '(?s)@Override\s+protected\s+void\s+onPressed\s*\(\s*int\s+button\s*\)\s*\{.*?\}'
$Match = [regex]::Match($Source, $Pattern)

if (-not $Match.Success) {
    throw "Could not find WMeteorModule.onPressed(int button). No files were changed."
}

$CurrentMethod = $Match.Value
if ($CurrentMethod -match 'button\s*==\s*MOUSE_BUTTON_LEFT' -and
    $CurrentMethod -match 'module\.toggle\(\)' -and
    $CurrentMethod -match 'MOUSE_BUTTON_RIGHT') {
    Write-Host "Click toggle is already installed: left click toggles modules, right click opens settings." -ForegroundColor Green
} else {
    $Source = $Source.Remove($Match.Index, $Match.Length).Insert($Match.Index, $Method.TrimEnd())
    [System.IO.File]::WriteAllText($Target, $Source, [System.Text.UTF8Encoding]::new($false))
    Write-Host "Patched WMeteorModule.java successfully." -ForegroundColor Green
}

Write-Host ""
Write-Host "In Minecraft:" -ForegroundColor Yellow
Write-Host "1. Open Click GUI (default Meteor GUI key: Right Shift, unless you changed it)."
Write-Host "2. Open Render."
Write-Host "3. LEFT-CLICK Xray to toggle it ON or OFF."
Write-Host "4. RIGHT-CLICK Xray to open its settings."
Write-Host ""
Write-Host "Then commit the changed source file to GitHub and run Actions -> Build."
Read-Host "Press Enter to close"
