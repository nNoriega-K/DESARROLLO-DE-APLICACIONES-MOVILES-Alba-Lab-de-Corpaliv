@echo off
rem Limpia (mvnw clean) los 5 microservicios usando el mirror de Maven.

cd api-gateway
call .\mvnw clean -s ..\configuracion-maven\settings.xml

cd ../auth-service
call .\mvnw clean -s ..\configuracion-maven\settings.xml

cd ../producto-service
call .\mvnw clean -s ..\configuracion-maven\settings.xml

cd ../donacion-service
call .\mvnw clean -s ..\configuracion-maven\settings.xml

cd ../recuperacion-service
call .\mvnw clean -s ..\configuracion-maven\settings.xml

cd ..
