package com.example.producto_service.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

// Documentacion Swagger / OpenAPI de producto-service.
// - Swagger UI de este servicio: http://localhost:9093/swagger-ui.html
// - Todos los servicios juntos (recomendado): http://localhost:9090/swagger-ui.html
// El servidor de "Try it out" es el api-gateway, asi las pruebas pasan por la misma puerta que la app.
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi(@Value("${GATEWAY_URL:http://localhost:9090}") String gatewayUrl) {
        return new OpenAPI()
            .info(new Info()
                .title("CORPALIV - Productos (producto-service)")
                .version("2.0")
                .description("Catalogo de productos de Alba Lab. Ver: cualquier usuario con sesion. Crear, editar y borrar: solo ADMIN (403 para USER)."))
            .servers(List.of(new Server().url(gatewayUrl).description("API Gateway")))
            // Boton "Authorize": pegar el token que entrega POST /auth/login (sin la palabra Bearer)
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Token de POST /auth/login. Crear, editar y borrar productos pide el token del administrador.")));
    }
}
