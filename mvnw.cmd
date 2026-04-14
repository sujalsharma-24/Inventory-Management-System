@REM Maven Wrapper startup script
@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"

if exist %WRAPPER_JAR% (
    "%JAVA_EXE%" -jar %WRAPPER_JAR% %*
) else (
    echo Downloading Maven...
    powershell -Command "Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%MAVEN_PROJECTBASEDIR%maven.zip'"
    powershell -Command "Expand-Archive -Path '%MAVEN_PROJECTBASEDIR%maven.zip' -DestinationPath '%MAVEN_PROJECTBASEDIR%.mvn'"
    powershell -Command "Remove-Item '%MAVEN_PROJECTBASEDIR%maven.zip'"
    "%JAVA_EXE%" -cp "%MAVEN_PROJECTBASEDIR%.mvn\apache-maven-3.9.6\boot\org.apache.maven.bootstrap.jar" org.apache.maven.cli.MavenCli %*
)
