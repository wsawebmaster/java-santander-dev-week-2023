@echo off
rem Sobe a API no computador, com o perfil dev. Funciona em qualquer terminal do Windows.
setlocal
cd /d "%~dp0"
set "SPRING_PROFILES_ACTIVE=dev"

netstat -ano | findstr /r /c:":8080 .*LISTENING" >nul
if not errorlevel 1 (
    echo A porta 8080 ja esta em uso. Talvez a API ja esteja rodando: abra http://localhost:8080/swagger-ui.html
    echo Se nao for ela, encerre o outro programa e tente de novo.
    exit /b 1
)

rem Procura o mise, que sabe qual Java usar. O segundo caminho e o da instalacao pelo winget.
set "MISE="
for /f "delims=" %%M in ('where mise.exe 2^>nul') do if not defined MISE set "MISE=%%M"
if not defined MISE for /d %%D in ("%LOCALAPPDATA%\Microsoft\WinGet\Packages\jdx.mise_*") do if exist "%%D\mise\bin\mise.exe" set "MISE=%%D\mise\bin\mise.exe"

if not defined MISE goto sem_mise
"%MISE%" install
if errorlevel 1 exit /b 1
"%MISE%" exec -- cmd /c ".\gradlew.bat bootRun"
exit /b %errorlevel%

:sem_mise
if defined JAVA_HOME goto com_java
where java >nul 2>nul
if not errorlevel 1 goto com_java
echo Nao encontrei o Java. Instale o mise com: winget install jdx.mise
echo Depois, feche este terminal, abra outro e tente de novo.
exit /b 1

:com_java
call .\gradlew.bat bootRun
exit /b %errorlevel%
