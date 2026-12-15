package com.example.recuperacion_service.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.recuperacion_service.exception.AuthNoDisponibleException;

// Comunicacion entre microservicios: recuperacion-service -> auth-service.
// Usa las rutas internas /interno/usuarios/** de auth-service, que el api-gateway NO publica
// (el gateway solo enruta /auth/**), y que ademas piden el encabezado X-Clave-Interna.
@Component
public class AuthClient {

    static final String ENCABEZADO = "X-Clave-Interna";

    private final RestClient cliente;

    public AuthClient(@Value("${recuperacion.auth-url}") String authUrl,
                      @Value("${recuperacion.clave-interna}") String claveInterna) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(5_000);
        fabrica.setReadTimeout(5_000);
        this.cliente = RestClient.builder()
                .baseUrl(authUrl)
                .requestFactory(fabrica)
                .defaultHeader(ENCABEZADO, claveInterna)
                .build();
    }

    // GET /interno/usuarios/existe?email=... -> {"existe": true|false}
    public boolean existe(String email) {
        try {
            Map<?, ?> respuesta = cliente.get()
                    .uri(uri -> uri.path("/interno/usuarios/existe").queryParam("email", email).build())
                    .retrieve()
                    .body(Map.class);
            return respuesta != null && Boolean.TRUE.equals(respuesta.get("existe"));
        } catch (RestClientException e) {
            throw new AuthNoDisponibleException("El servicio de usuarios no está disponible. Inténtalo más tarde.", e);
        }
    }

    // PUT /interno/usuarios/clave {"email", "claveNueva"} -> 200 (404 si el usuario ya no existe)
    public boolean cambiarClave(String email, String claveNueva) {
        try {
            cliente.put()
                    .uri("/interno/usuarios/clave")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("email", email, "claveNueva", claveNueva))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (RestClientException e) {
            throw new AuthNoDisponibleException("El servicio de usuarios no está disponible. Inténtalo más tarde.", e);
        }
    }
}
