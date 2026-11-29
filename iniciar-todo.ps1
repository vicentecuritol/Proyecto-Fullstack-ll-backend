# Levanta los 3 microservicios de RestauraSiempre en ventanas separadas
$ErrorActionPreference = 'Stop'

$raiz = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not $env:JAVA_HOME -and (Test-Path 'C:\Users\Vicente\.jdks\jbr-21.0.11')) {
    $env:JAVA_HOME = 'C:\Users\Vicente\.jdks\jbr-21.0.11'
}

$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($mvnCmd) {
    $mvn = $mvnCmd.Source
} elseif (Test-Path 'C:\Users\Vicente\.maven\maven-3.9.15\bin\mvn.cmd') {
    $mvn = 'C:\Users\Vicente\.maven\maven-3.9.15\bin\mvn.cmd'
} else {
    Write-Error 'No se encontró Maven (mvn). Agrega Maven al PATH o ajusta la ruta en iniciar-todo.ps1.'
    exit 1
}

$servicios = @(
    @{ Nombre = 'ms-usuarios (8081)'; Carpeta = 'ms-usuarios' },
    @{ Nombre = 'ms-servicios (8082)'; Carpeta = 'ms-servicios' },
    @{ Nombre = 'ms-pedidos (8083)'; Carpeta = 'ms-pedidos' }
)

foreach ($s in $servicios) {
    $rutaServicio = Join-Path $raiz $s.Carpeta
    $javaExport = if ($env:JAVA_HOME) { "`$env:JAVA_HOME='$env:JAVA_HOME'; " } else { "" }
    $cmd = "`$Host.UI.RawUI.WindowTitle = 'RestauraSiempre - $($s.Nombre)'; $javaExport Set-Location '$rutaServicio'; & '$mvn' spring-boot:run"
    Start-Process powershell -ArgumentList '-NoExit', '-Command', $cmd
}

Write-Host ''
Write-Host 'Se iniciaron los 3 microservicios de RestauraSiempre:' -ForegroundColor Green
Write-Host '  - ms-usuarios  (8081): http://localhost:8081/swagger-ui/index.html'
Write-Host '  - ms-servicios (8082): http://localhost:8082/swagger-ui/index.html'
Write-Host '  - ms-pedidos   (8083): http://localhost:8083/swagger-ui/index.html'
Write-Host ''
Write-Host 'Asegurate de tener MySQL corriendo en el puerto 3307 (docker compose up -d).' -ForegroundColor Yellow
