package com.example.recuperacion_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.recuperacion_service.dto.MensajeResponse;
import com.example.recuperacion_service.dto.RestablecerClaveRequest;
import com.example.recuperacion_service.dto.SolicitarCodigoRequest;
import com.example.recuperacion_service.service.RecuperacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// "Olvide mi contrasena". Estas rutas NO piden token: el usuario todavia no puede iniciar sesion.
@RestController
@RequestMapping("/recuperacion")
@Tag(name = "Recuperacion de contrasena", description = "Codigo por correo y nueva contrasena (no piden token)")
public class RecuperacionController {

    private final RecuperacionService servicio;

    public RecuperacionController(RecuperacionService servicio) {
        this.servicio = servicio;
    }

    @Operation(
        summary = "Pedir codigo",
        description = "Si el correo esta registrado, envia un codigo de 6 digitos (vence en 10 minutos). "
                    + "Responde lo mismo aunque el correo no exista. En Docker el correo llega a Mailpit: http://localhost:8025",
        responses = {
            @ApiResponse(responseCode = "200", description = "Solicitud recibida", content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = "{\"message\": \"" + RecuperacionService.MENSAJE_SOLICITUD + "\"}"))),
            @ApiResponse(responseCode = "400", description = "Correo invalido"),
            @ApiResponse(responseCode = "503", description = "auth-service no responde")
        })
    @PostMapping("/solicitar")
    public MensajeResponse solicitar(@Valid @RequestBody SolicitarCodigoRequest datos) {
        return new MensajeResponse(servicio.solicitar(datos.email()));
    }

    @Operation(
        summary = "Restablecer contrasena",
        description = "Con el codigo recibido se pone una contrasena nueva (minimo 4 caracteres). "
                    + "El codigo sirve una sola vez y se bloquea despues de 5 intentos fallidos.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Contrasena cambiada", content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = "{\"message\": \"" + RecuperacionService.MENSAJE_LISTO + "\"}"))),
            @ApiResponse(responseCode = "400", description = "Codigo incorrecto, vencido, usado o bloqueado; o datos invalidos", content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = "{\"status\": 400, \"message\": \"El código no es correcto. Te quedan 4 intentos.\"}"))),
            @ApiResponse(responseCode = "503", description = "auth-service no responde")
        })
    @PostMapping("/restablecer")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerClaveRequest datos) {
        return new MensajeResponse(servicio.restablecer(datos.email(), datos.codigo(), datos.claveNueva()));
    }
}
