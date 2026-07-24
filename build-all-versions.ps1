$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$releaseDirectory = Join-Path $projectRoot "releases"
$version = "2.3.0"

Set-Location $projectRoot
New-Item -ItemType Directory -Force -Path $releaseDirectory | Out-Null

function Build-Version {
	param(
		[string]$minecraftVersion,
		[string[]]$properties
	)

	& .\gradlew.bat clean build @properties
	if ($LASTEXITCODE -ne 0) {
		throw "Gradle failed while building Minecraft $minecraftVersion."
	}

	$sourceJar = Join-Path $projectRoot "build\libs\smartentityoptimizer-$version+mc$minecraftVersion.jar"
	$destination = Join-Path $releaseDirectory "SmartEntityOptimizer-$version-mc$minecraftVersion.jar"
	Copy-Item -LiteralPath $sourceJar -Destination $destination -Force
	Write-Host "Built $destination"
}

Build-Version "26.1.2" @()

Build-Version "1.21.11" @(
	"-Pminecraft_version=1.21.11",
	"-Pfabric_api_version=0.141.5+1.21.11",
	"-Ploader_version=0.19.3",
	"-Pmodmenu_version=16.0.1",
	"-Pcloth_config_version=21.11.153",
	"-Pjava_version=21",
	"-Ploom_version=1.10.5",
	"-Pmapping_mode=official",
	"-Pfabric_api_enabled=false",
	"-Pmodmenu_enabled=false",
	"-Pcloth_config_enabled=false",
	"-Plegacy_hud_api=true",
	"-Pinclude_sources_jar=true"
)

Build-Version "26.2" @(
	"-Pminecraft_version=26.2",
	"-Pfabric_api_version=0.155.2+26.2",
	"-Ploader_version=0.19.3",
	"-Pmodmenu_version=20.0.1",
	"-Pcloth_config_version=26.2.155",
	"-Pjava_version=25",
	"-Ploom_version=1.17.13",
	"-Pmodern_262_renderer_api=true"
)
