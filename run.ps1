$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

Write-Host "Checking for Maven..."
if (!(Test-Path ".\apache-maven-3.9.9")) {
    Write-Host "Downloading Maven (Required for JavaFX and SQLite dependencies)..."
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" -OutFile "maven.zip"
    Write-Host "Extracting Maven..."
    Expand-Archive maven.zip -DestinationPath . -Force
    Remove-Item "maven.zip"
}

$env:Path += ";$PWD\apache-maven-3.9.9\bin"

Write-Host "Compiling project..."
mvn clean compile

Write-Host "Starting Server in a new window..."
Start-Process -FilePath "mvn" -ArgumentList "exec:java", "-Dexec.mainClass=com.chatapp.server.ChatServer"

Write-Host "Waiting a moment for server to initialize..."
Start-Sleep -Seconds 3

Write-Host "Starting Chat Client..."
mvn javafx:run
