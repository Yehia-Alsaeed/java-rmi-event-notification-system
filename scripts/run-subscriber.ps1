param(
    [ValidateRange(1, 3)]
    [int]$Subscriber = 1,

    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
Push-Location $projectRoot

try {
    if (-not $SkipBuild) {
        New-Item -ItemType Directory -Force out | Out-Null
        $root = (Get-Location).Path + [IO.Path]::DirectorySeparatorChar
        Get-ChildItem src -Recurse -Filter *.java |
            ForEach-Object { $_.FullName.Substring($root.Length) } |
            Set-Content -Encoding ASCII sources.txt

        & javac -encoding UTF-8 -d out '@sources.txt'
        if ($LASTEXITCODE -ne 0) {
            exit $LASTEXITCODE
        }
    }

    & java -cp out "subscriber.Subscriber$Subscriber"
}
finally {
    Pop-Location
}
