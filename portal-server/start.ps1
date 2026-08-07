# Spring Boot 3 需 JDK 17，避免默认 Java 8 导致编译失败
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17.0.1"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
Set-Location $PSScriptRoot
Write-Host "JAVA_HOME=$env:JAVA_HOME"
java -version
if (Test-Path ".\mvnw.cmd") {
  .\mvnw.cmd spring-boot:run
} else {
  $mvn = @(
    "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.12-bin\5nmfsn99br87k5d4ajlekdq10k\apache-maven-3.9.12\bin\mvn.cmd",
    "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.10-bin\53h08a94dg6djh6umvruv7q564\apache-maven-3.9.10\bin\mvn.cmd"
  ) | Where-Object { Test-Path $_ } | Select-Object -First 1
  if (-not $mvn) { throw "未找到 mvn，请先配置 Maven 或安装 Maven Wrapper" }
  & $mvn spring-boot:run
}
