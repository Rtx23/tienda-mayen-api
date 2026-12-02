param(
    [ValidateSet('postgres','h2')][string]$Database = 'postgres',
    [ValidateRange(1024,65535)][int]$Port = 8080,
    [switch]$RebuildFrontend
)
$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
Push-Location $project
try {
    if (Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue) {
        throw "El puerto $Port está ocupado. Detén la ejecución anterior o elige -Port."
    }
    $jar = Join-Path $project 'target\gestion-0.0.1-SNAPSHOT.jar'
    if (Test-Path -LiteralPath $jar) {
        try {
            $probe = [IO.File]::Open($jar, [IO.FileMode]::Open, [IO.FileAccess]::ReadWrite, [IO.FileShare]::None)
            $probe.Dispose()
        } catch {
            throw 'El JAR está en uso. Detén las ejecuciones anteriores de este proyecto antes de empaquetar, aunque usen otro puerto.'
        }
    }
    if ($RebuildFrontend) {
        Push-Location frontend
        try {
            & npm.cmd ci
            if ($LASTEXITCODE -ne 0) { throw 'No se pudieron instalar las dependencias Angular.' }
            & npm.cmd test
            if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas Angular.' }
            & npm.cmd run publish
            if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación Angular.' }
        } finally { Pop-Location }
    }
    & .\mvnw.cmd package
    if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas o el empaquetado Java.' }
    $javaArgs = @('-jar','target/gestion-0.0.1-SNAPSHOT.jar',"--server.port=$Port",'--server.address=127.0.0.1')
    if ($Database -eq 'postgres') {
        $javaArgs += '--spring.profiles.active=demo,postgres'
    } else {
        # Base local de demostración independiente de la base H2 habitual.
        $javaArgs += @('--spring.profiles.active=demo','--spring.datasource.url=jdbc:h2:file:./data/demo-final/tienda', '--spring.datasource.driver-class-name=org.h2.Driver','--spring.datasource.username=sa','--spring.datasource.password=')
    }
    Write-Host "Demo local: http://localhost:$Port/ | Base: $Database | Ctrl+C para detener."
    & java @javaArgs
    if ($LASTEXITCODE -ne 0) { throw 'La aplicación terminó con un error; revisar la salida anterior.' }
} finally { Pop-Location }
