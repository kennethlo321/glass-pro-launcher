# Builds the koi pond (screensaver/nagomi) and packs it into ready/, where Glass Pro Launcher downloads it from
# (pack.mjs). Run after changing anything under nagomi/, with a higher "version" in koi.json. The output is committed.
# Native tools write warnings to stderr, which Windows PowerShell would turn into errors; exit codes are checked instead
$ErrorActionPreference = 'Continue'
$nagomi = Join-Path $PSScriptRoot 'nagomi'
$out = Join-Path $nagomi 'dist'

Push-Location $nagomi
try {
    if (-not (Test-Path node_modules)) { npm ci --no-audit --no-fund }
    npx tsc
    if ($LASTEXITCODE) { throw 'type check failed' }
    npx vite build --base ./ --target es2019 --outDir $out --emptyOutDir
    if ($LASTEXITCODE) { throw 'vite build failed' }
} finally {
    Pop-Location
}

# PolyForm Noncommercial: every copy of the pond must carry its licence: pack.mjs puts it into the file
Copy-Item (Join-Path $nagomi 'LICENSE') (Join-Path $out 'LICENSE')
node (Join-Path $PSScriptRoot 'pack.mjs') $out koi (Join-Path $PSScriptRoot 'koi.json')
if ($LASTEXITCODE) { throw 'packing failed' }
