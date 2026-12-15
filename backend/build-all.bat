@echo off
setlocal EnableDelayedExpansion
rem Compila los 5 microservicios usando el mirror de Maven (configuracion-maven\settings.xml)
rem y deja el .jar de cada uno en su carpeta target\ (el Dockerfile lo copia a la imagen).
rem Despues: docker compose up -d --build
rem
rem Revisa cada servicio: si Maven falla o el .jar queda vacio (como paso con el api-gateway,
rem que quedo de 22 bytes y el contenedor se caia con "Invalid or corrupt jarfile"),
rem se reintenta una vez y, si sigue mal, el script se DETIENE y dice que hacer.

rem Siempre trabaja en la carpeta donde esta este archivo, aunque la terminal este en otra
cd /d "%~dp0"

rem Borra solo los contenedores e imagenes de ESTE proyecto
docker compose down --rmi local

for %%S in (api-gateway auth-service producto-service donacion-service recuperacion-service) do (
    call :compilar %%S
    if errorlevel 1 goto :fallo
)

echo.
echo ============================================================
echo  Los 5 .jar estan listos. Ahora ejecuta:
echo      docker compose up -d --build
echo ============================================================
exit /b 0

:fallo
echo.
echo ============================================================
echo  La compilacion se DETUVO. Revisa el mensaje de arriba.
echo ============================================================
exit /b 1


rem ---------- Compila un servicio y revisa su .jar ----------
:compilar
echo.
echo ===================== %~1 =====================
pushd "%~1"
call mvnw.cmd clean package -DskipTests -s ..\configuracion-maven\settings.xml
if errorlevel 1 goto :reintentar
call :revisar_jar "%~1"
if errorlevel 1 goto :reintentar
popd
exit /b 0

:reintentar
echo.
echo  %~1 no quedo bien. Se intenta una vez mas...
call mvnw.cmd clean package -DskipTests -U -s ..\configuracion-maven\settings.xml
if errorlevel 1 goto :sin_arreglo
call :revisar_jar "%~1"
if errorlevel 1 goto :sin_arreglo
popd
exit /b 0

:sin_arreglo
echo.
echo  *** %~1 sigue fallando. ***
echo  Lo mas probable es una dependencia mal descargada. Solucion:
echo    1. Cierra esta terminal y borra la carpeta  %USERPROFILE%\.m2\repository
echo    2. Vuelve a ejecutar build-all.bat (descargara todo de nuevo)
echo  Si aun falla, mueve el proyecto a una ruta SIN espacios, por ejemplo C:\proyectos\
popd
exit /b 1


rem ---------- Un .jar de Spring Boot sano pesa varios MB ----------
:revisar_jar
set "jar_ok="
for %%F in (target\*.jar) do (
    echo  %%~nxF : %%~zF bytes
    if %%~zF GTR 1000000 set "jar_ok=1"
)
if not defined jar_ok (
    echo  *** %~1: el .jar no existe o quedo vacio ^(menos de 1 MB^). ***
    exit /b 1
)
exit /b 0
