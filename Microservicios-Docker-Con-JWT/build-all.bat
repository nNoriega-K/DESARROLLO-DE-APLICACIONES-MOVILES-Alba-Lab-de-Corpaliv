@echo off
rem Compila los 4 microservicios usando el mirror de Maven (configuracion-maven\settings.xml).
rem Deja el .jar de cada uno en su carpeta target\ (el Dockerfile lo copia a la imagen).
rem Despues: docker compose up -d --build

rem Borra solo los contenedores e imagenes de ESTE proyecto (antes se borraba todo Docker).
docker compose down --rmi local

cd api-gateway
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ../auth-service
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ../producto-service
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ../donacion-service
call .\mvnw clean package -DskipTests -s ..\configuracion-maven\settings.xml

cd ..
