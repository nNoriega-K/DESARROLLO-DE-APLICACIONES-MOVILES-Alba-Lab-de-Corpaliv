package com.example.auth.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.model.User;
import com.example.auth.service.JwtService;
import com.example.auth.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

// Pantalla "Mi perfil" de la app. Estas rutas SI piden token.
// El gateway deja pasar /auth/** sin revisar el token (login y registro no lo tienen),
// por eso aqui se valida el JWT a mano con JwtService: sin token valido responde 401.
@RestController
@RequestMapping("/auth/perfil")
@Tag(name = "Perfil", description = "Ver y modificar el perfil del usuario del token (piden token)")
@SecurityRequirement(name = "bearerAuth")
public class PerfilController {

    private final JwtService jwtService;
    private final PerfilService perfilService;

    public PerfilController(JwtService jwtService, PerfilService perfilService) {
        this.jwtService = jwtService;
        this.perfilService = perfilService;
    }

    @Operation(
        summary = "Ver mi perfil",
        description = "Correo, nombre, telefono y rol del usuario del token. Nunca entrega la contrasena.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Perfil", content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = "{\"email\": \"demo@correo.cl\", \"nombre\": \"Ana Pérez\", \"telefono\": \"912345678\", \"role\": \"USER\"}"))),
            @ApiResponse(responseCode = "401", description = "Sin token o token invalido/vencido")
        })
    @GetMapping
    public ResponseEntity<Map<String, String>> ver(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = usuarioDelToken(authorization);
        if (user == null) return noAutorizado();
        return ResponseEntity.ok(perfilService.aRespuesta(user));
    }

    @Operation(
        summary = "Modificar mi perfil",
        description = "Cambia nombre (3 a 60 letras) y telefono (opcional: 9 digitos que empiezan con 9). "
                    + "El correo no se puede cambiar.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = "{\"nombre\": \"Ana Pérez\", \"telefono\": \"912345678\"}"))),
        responses = {
            @ApiResponse(responseCode = "200", description = "Perfil actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos", content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = "{\"message\": \"El nombre debe tener al menos 3 letras\"}"))),
            @ApiResponse(responseCode = "401", description = "Sin token o token invalido/vencido")
        })
    @PutMapping
    public ResponseEntity<Map<String, String>> actualizar(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody Map<String, String> datos) {
        User user = usuarioDelToken(authorization);
        if (user == null) return noAutorizado();

        String error = perfilService.actualizarDatos(user, datos.get("nombre"), datos.get("telefono"));
        if (error != null) return ResponseEntity.badRequest().body(Map.of("message", error));
        return ResponseEntity.ok(perfilService.aRespuesta(user));
    }

    @Operation(
        summary = "Cambiar mi contrasena",
        description = "Pide la contrasena actual y la nueva (minimo 4 caracteres, distinta de la actual). "
                    + "El token sigue sirviendo: no hay que iniciar sesion de nuevo.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = "{\"claveActual\": \"123456\", \"claveNueva\": \"nueva123\"}"))),
        responses = {
            @ApiResponse(responseCode = "200", description = "Contrasena cambiada", content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = "{\"message\": \"Contraseña actualizada\"}"))),
            @ApiResponse(responseCode = "400", description = "Contrasena actual incorrecta o nueva invalida"),
            @ApiResponse(responseCode = "401", description = "Sin token o token invalido/vencido")
        })
    @PutMapping("/clave")
    public ResponseEntity<Map<String, String>> cambiarClave(
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody Map<String, String> datos) {
        User user = usuarioDelToken(authorization);
        if (user == null) return noAutorizado();

        // La clave actual incorrecta es 400 (no 401): si fuera 401 la app cerraria la sesion
        String error = perfilService.cambiarClave(user, datos.get("claveActual"), datos.get("claveNueva"));
        if (error != null) return ResponseEntity.badRequest().body(Map.of("message", error));
        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada"));
    }

    // Correo del token -> usuario de la base. null si no hay token, es invalido, vencio o el usuario no existe.
    private User usuarioDelToken(String authorization) {
        String email = jwtService.getEmailFromToken(authorization);
        return email == null ? null : perfilService.buscar(email);
    }

    private ResponseEntity<Map<String, String>> noAutorizado() {
        return ResponseEntity.status(401).body(Map.of("message", "Tu sesión expiró. Inicia sesión de nuevo."));
    }
}
