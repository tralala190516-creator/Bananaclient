$ErrorActionPreference = "Stop"

$Owner = "RainMT-dv"
$Repo = "meteor-client-26.2"
$Branch = "26.2-update"
$ArchiveUrl = "https://github.com/$Owner/$Repo/archive/refs/heads/$Branch.zip"
$Working = Join-Path $env:TEMP "bananaclient-meteor-source"
$Archive = Join-Path $env:TEMP "bananaclient-meteor-source.zip"
$Output = Join-Path (Get-Location) "Bananaclient-full-source"

Write-Host ""
Write-Host "Bananaclient source setup for Minecraft 26.2" -ForegroundColor Yellow
Write-Host "This downloads the public Meteor Client 26.2 source fork." -ForegroundColor Cyan
Write-Host "It does not run the downloaded code." -ForegroundColor Cyan
Write-Host ""

if (Test-Path $Output) {
    throw "Output folder already exists: $Output`nDelete or rename it, then run this script again."
}

if (Test-Path $Working) {
    Remove-Item $Working -Recurse -Force
}
New-Item -ItemType Directory -Path $Working | Out-Null

Write-Host "Downloading source from $Owner/$Repo ($Branch)..." -ForegroundColor Cyan
Invoke-WebRequest -Uri $ArchiveUrl -OutFile $Archive

$Extract = Join-Path $Working "extract"
Expand-Archive -Path $Archive -DestinationPath $Extract -Force

$SourceRoot = Get-ChildItem -Path $Extract -Directory | Select-Object -First 1
if (-not $SourceRoot) {
    throw "Could not find the downloaded source folder in the archive."
}

Move-Item -Path $SourceRoot.FullName -Destination $Output

# Rename the output jar, but keep the internal mod ID and Java packages intact.
# Changing the internal ID would require coordinated changes to mixins/resources.
$PropertiesFile = Join-Path $Output "gradle.properties"
if (-not (Test-Path $PropertiesFile)) {
    throw "The downloaded source does not contain gradle.properties."
}
$Properties = Get-Content $PropertiesFile -Raw
if ($Properties -match '(?m)^archives_base_name=.*$') {
    $Properties = [regex]::Replace($Properties, '(?m)^archives_base_name=.*$', 'archives_base_name=bananaclient')
} else {
    $Properties += "`r`narchives_base_name=bananaclient`r`n"
}
[System.IO.File]::WriteAllText($PropertiesFile, $Properties, [System.Text.UTF8Encoding]::new($false))

$ModJson = Join-Path $Output "src/main/resources/fabric.mod.json"
if (-not (Test-Path $ModJson)) {
    throw "The downloaded source does not contain src/main/resources/fabric.mod.json."
}
$JsonText = Get-Content $ModJson -Raw
$JsonText = $JsonText -replace '"name"\s*:\s*"Meteor Client"', '"name": "Bananaclient"'
$JsonText = $JsonText -replace '"meteor-client:color"\s*:\s*"145,61,226"', '"meteor-client:color": "255,193,7"'
[System.IO.File]::WriteAllText($ModJson, $JsonText, [System.Text.UTF8Encoding]::new($false))

# Add a visible notice while retaining the upstream README and its credits.
$Notice = @'
# Bananaclient — Minecraft Java 26.2

This repository is a lightly rebranded build of the public Minecraft 26.2 fork listed below.
The upstream Meteor Client source, its module implementations, original notices and GPL-3.0
license are retained. The output JAR name and Fabric display name are set to Bananaclient.

**This is not an independent rewrite of Meteor Client.** See `BANANACLIENT-CHANGES.md`
and the original `LICENSE` for attribution and licensing.

'@
$Readme = Join-Path $Output "README.md"
if (Test-Path $Readme) {
    $OriginalReadme = Get-Content $Readme -Raw
    [System.IO.File]::WriteAllText($Readme, ($Notice + $OriginalReadme), [System.Text.UTF8Encoding]::new($false))
}

$Changes = @'
# Bananaclient changes and notices

- Upstream project: https://github.com/RainMT-dv/meteor-client-26.2
- Upstream branch: `26.2-update`
- Original project: https://github.com/MeteorDevelopment/meteor-client
- Minecraft target: 26.2
- The Fabric display name is changed to `Bananaclient`.
- The output archive name is changed to `bananaclient`.
- The accent color metadata is changed to a yellow/gold value.
- This rebrand was prepared on 2027-01-01.
- The internal Fabric mod ID remains `meteor-client` to preserve the upstream resource,
  mixin and integration identifiers.
- Original source files, copyright notices and `LICENSE` are retained.

This is a derivative build of GPL-3.0 software. Keep the GPL-3.0 license and source notices.
When distributing modified binaries, also provide the corresponding source code under GPL-3.0.
The upstream 26.2 branch is an unofficial community fork and is not an official Meteor
Development release. Review its source before using it, especially on multiplayer servers.
'@
[System.IO.File]::WriteAllText((Join-Path $Output "BANANACLIENT-CHANGES.md"), $Changes, [System.Text.UTF8Encoding]::new($false))

# Replace the build workflow with one that creates both the JAR and source archive.
$WorkflowDir = Join-Path $Output ".github/workflows"
New-Item -ItemType Directory -Path $WorkflowDir -Force | Out-Null
$Workflow = @'
name: Build Bananaclient

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]
  workflow_dispatch:

permissions:
  contents: read

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout Bananaclient source
        uses: actions/checkout@v4

      - name: Set up Java 25
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "25"
          cache: gradle

      - name: Build with Gradle wrapper
        run: |
          chmod +x ./gradlew
          ./gradlew --no-daemon clean build

      - name: Package complete source
        run: |
          zip -r Bananaclient-26.2-source.zip . \
            -x ".git/*" ".gradle/*" "build/*" "*/build/*"

      - name: Upload Bananaclient JAR
        uses: actions/upload-artifact@v4
        with:
          name: Bananaclient-Minecraft-26.2
          path: build/libs/*.jar
          if-no-files-found: error

      - name: Upload Bananaclient source
        uses: actions/upload-artifact@v4
        with:
          name: Bananaclient-26.2-source
          path: Bananaclient-26.2-source.zip
          if-no-files-found: error
'@
[System.IO.File]::WriteAllText((Join-Path $WorkflowDir "build.yml"), $Workflow, [System.Text.UTF8Encoding]::new($false))

Write-Host ""
Write-Host "Done! Full project folder created:" -ForegroundColor Green
Write-Host $Output -ForegroundColor Yellow
Write-Host ""
Write-Host "Next: upload ALL CONTENTS of this folder to the root of your GitHub repository." -ForegroundColor Cyan
Write-Host "The GitHub Actions workflow will build the JAR and publish a source ZIP artifact." -ForegroundColor Cyan
Write-Host ""
Write-Host "The original internal mod ID is retained as 'meteor-client'; only the displayed name," -ForegroundColor DarkGray
Write-Host "artifact filename and accent metadata are rebranded." -ForegroundColor DarkGray
Write-Host ""
Read-Host "Press Enter to close"
