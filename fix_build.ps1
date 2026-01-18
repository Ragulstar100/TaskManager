$baseDir = "build/wasm"
$packageJsonPath = "$baseDir/package.json"
$nodeModules = "$baseDir/node_modules"

if (-not (Test-Path $baseDir)) {
    Write-Host "Build dir not found!"
    exit 1
}

# 1. Modify package.json
$json = Get-Content $packageJsonPath -Raw | ConvertFrom-Json
if ($json.psObject.Properties.Match('workspaces').Count) {
    $json.psObject.Properties.Remove('workspaces')
    $json | ConvertTo-Json -Depth 10 | Set-Content $packageJsonPath
    Write-Host "Removed workspaces from package.json"
}

# 2. Setup node_modules
if (-not (Test-Path $nodeModules)) {
    New-Item -ItemType Directory -Path $nodeModules | Out-Null
}

# 3. Link packages
$packagesDir = "$baseDir/packages"
if (Test-Path $packagesDir) {
    Get-ChildItem $packagesDir | Where-Object { $_.PSIsContainer } | ForEach-Object {
        $target = "$packagesDir/$($_.Name)"
        $link = "$nodeModules/$($_.Name)"
        if (-not (Test-Path $link)) {
            cmd /c mklink /J "$link" "$target"
            Write-Host "Linked $($_.Name)"
        }
    }
}

# 4. Link packages_imported
$importedDir = "$baseDir/packages_imported"
if (Test-Path $importedDir) {
    Get-ChildItem $importedDir | Where-Object { $_.PSIsContainer } | ForEach-Object {
        $pkgName = $_.Name
        # Find version dir (first child dir)
        $verDir = Get-ChildItem $_.FullName | Where-Object { $_.PSIsContainer } | Select-Object -First 1
        if ($verDir) {
            $target = $verDir.FullName
            $link = "$nodeModules/$pkgName"
            if (-not (Test-Path $link)) {
                cmd /c mklink /J "$link" "$target"
                Write-Host "Linked $pkgName -> $($verDir.Name)"
            }
        }
    }
}
