@echo off
echo Cleaning...
call gradlew.bat clean
echo Generating package.json...
call gradlew.bat :composeApp:wasmJsPackageJson :composeApp:wasmJsTestPackageJson :kotlinWasmPackageJsonUmbrella :wasmRootPackageJson

echo Fix Build (Manual Linking)...
powershell -ExecutionPolicy Bypass -File fix_build.ps1

echo Manual NPM Install (Deps only)...
cd build\wasm
echo Manual NPM Install (Deps)...
call npm install --no-bin-links
call npm install @js-joda/core --no-bin-links --save-dev
if %errorlevel% neq 0 (
    echo NPM Install failed.
    exit /b %errorlevel%
)
cd ..\..
echo Starting server...
call gradlew.bat :composeApp:wasmJsBrowserDevelopmentRun -x kotlinWasmNpmInstall -x kotlinWasmStoreYarnLock
