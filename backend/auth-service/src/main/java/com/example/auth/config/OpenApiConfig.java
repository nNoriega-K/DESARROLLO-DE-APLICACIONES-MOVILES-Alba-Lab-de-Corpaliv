package com.example.auth.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

// Documentacion Swagger / OpenAPI de auth-service.
// - Swagger UI de este servicio: http://localhost:9094/swagger-ui.html
// - Todos los servicios juntos (recomendado): http://localhost:9090/swagger-ui.html
// El servidor de "Try it out" es el api-gateway, asi las pruebas pasan por la misma puerta que la app.
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi(@Value("${GATEWAY_URL:http://localhost:9090}") String gatewayUrl) {
        return new OpenAPI()
            .info(new Info()
                .title("CORPALIV - Usuarios y perfil (auth-service)")
                .version("2.0")
                .description("Registro, inicio de sesion y perfil del usuario. El login entrega el JWT (1 hora) y el rol (USER o ADMIN). Registro y login no piden token; /auth/perfil si (boton Authorize). Administrador: admin@albalab.cl / admin123."))
            .servers(List.of(new Server().url(gatewayUrl).description("API Gateway")))
            // Solo las rutas de /auth/perfil usan el token (ver @SecurityRequirement en PerfilController)
            .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Token de POST /auth/login (sin la palabra Bearer).")));
    }
}
