package com.example.recuperacion_service.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

// Documentacion Swagger / OpenAPI de recuperacion-service.
// - Swagger UI de este servicio: http://localhost:9096/swagger-ui.html
// - Todos los servicios juntos (recomendado): http://localhost:9090/swagger-ui.html
// El servidor de "Try it out" es el api-gateway, asi las pruebas pasan por la misma puerta que la app.
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi(@Value("${GATEWAY_URL:http://localhost:9090}") String gatewayUrl) {
        return new OpenAPI()
            .info(new Info()
                .title("CORPALIV - Recuperacion de contrasena (recuperacion-service)")
                .version("2.0")
                .description("Olvide mi contrasena: codigo de 6 digitos por correo y nueva contrasena. "
                           + "No piden token. Los correos llegan a Mailpit: http://localhost:8025"))
            .servers(List.of(new Server().url(gatewayUrl).description("API Gateway")));
    }
}
