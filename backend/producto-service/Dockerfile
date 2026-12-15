FROM eclipse-temurin:21
WORKDIR /app
COPY target/*.jar app.jar
# Si el .jar llego vacio o incompleto (compilacion fallida), la imagen NO se construye
# y se ve el motivo, en vez de un contenedor que se cae con "Invalid or corrupt jarfile".
RUN if [ "$(stat -c %s app.jar)" -lt 1000000 ]; then \
      echo "ERROR: target/*.jar esta vacio o incompleto. Ejecuta build-all.bat de nuevo."; exit 1; \
    fi
ENTRYPOINT ["java", "-jar", "app.jar"]
