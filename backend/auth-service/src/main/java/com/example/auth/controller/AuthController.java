package com.example.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Usuarios", description = "Registro e inicio de sesion (no piden token). La recuperacion de contrasena esta en recuperacion-service")
public class AuthController {

    @Autowired
    private UserService userService;

    @Operation(
        summary = "Iniciar sesion",
        description = "Entrega el JWT (dura 1 hora) y el rol. Si los datos no calzan responde 200 con status \"error\". "
                    + "Administrador: admin@albalab.cl / admin123.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = {
                @ExampleObject(name = "Usuario", value = "{\"email\": \"demo@correo.cl\", \"password\": \"123456\"}"),
                @ExampleObject(name = "Administrador", value = "{\"email\": \"admin@albalab.cl\", \"password\": \"admin123\"}")
            })),
        responses = @ApiResponse(responseCode = "200", description = "Login correcto o rechazado", content = @Content(
            mediaType = "application/json",
            examples = {
                @ExampleObject(name = "Correcto", value = "{\"status\": \"ok\", \"token\": \"eyJhbGciOiJIUzI1NiJ9...\", \"role\": \"USER\"}"),
                @ExampleObject(name = "Rechazado", value = "{\"status\": \"error\", \"token\": \"\"}")
            })))
    @PostMapping("/login")
    public java.util.Map<String, String> login(@RequestBody java.util.Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String token = userService.login(email, password);

        java.util.Map<String, String> resp = new java.util.HashMap<>();
        if (token == null) {
            resp.put("status", "error");
            resp.put("token", "");
        } else {
            resp.put("status", "ok");
            resp.put("token", token);
            // La app usa el rol para mostrar (o no) la pantalla de administracion
            resp.put("role", userService.getRole(email));
        }
        return resp;
    }

    @Operation(
        summary = "Registrar usuario",
        description = "Crea una cuenta con rol USER. Si el correo ya existe responde 200 con \"Usuario ya existe!\".",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(name = "Usuario", value = "{\"email\": \"demo@correo.cl\", \"password\": \"123456\"}"))),
        responses = @ApiResponse(responseCode = "200", description = "Resultado del registro", content = @Content(
            mediaType = "application/json",
            examples = {
                @ExampleObject(name = "Creado", value = "{\"message\": \"Usuario creado exitosamente!\"}"),
                @ExampleObject(name = "Ya existe", value = "{\"message\": \"Usuario ya existe!\"}")
            })))
    @PostMapping("/register")
    public java.util.Map<String, String> register(@RequestBody java.util.Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String resultado = userService.register(email, password);

        java.util.Map<String, String> resp = new java.util.HashMap<>();
        resp.put("message", resultado);
        return resp;
    }
    
}
