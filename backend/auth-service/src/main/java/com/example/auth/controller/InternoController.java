package com.example.auth.controller;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.service.HashService;

import io.swagger.v3.oas.annotations.Hidden;

// Rutas INTERNAS: solo las usa recuperacion-service (comunicacion entre microservicios).
// - No estan en el api-gateway (el gateway solo enruta /auth/**), asi que la app no puede llamarlas.
// - Ademas piden el encabezado X-Clave-Interna con la clave compartida CLAVE_INTERNA (docker-compose.yml).
// - @Hidden: no aparecen en Swagger.
@Hidden
@RestController
@RequestMapping("/interno/usuarios")
public class InternoController {

    private final UserRepository userRepository;
    private final HashService hashService;
    private final String claveInterna;

    public InternoController(UserRepository userRepository, HashService hashService,
                             @Value("${CLAVE_INTERNA:clave_interna_alba_lab}") String claveInterna) {
        this.userRepository = userRepository;
        this.hashService = hashService;
        this.claveInterna = claveInterna;
    }

    // ¿Existe una cuenta con este correo? -> {"existe": true|false}
    @GetMapping("/existe")
    public ResponseEntity<Map<String, Object>> existe(
            @RequestHeader(value = "X-Clave-Interna", required = false) String clave,
            @RequestParam String email) {
        if (!claveCorrecta(clave)) return prohibido();
        return ResponseEntity.ok(Map.of("existe", userRepository.findByEmail(email.trim()) != null));
    }

    // Pone la contrasena nueva (recuperacion-service ya reviso el codigo). 404 si el usuario no existe.
    @PutMapping("/clave")
    public ResponseEntity<Map<String, Object>> cambiarClave(
            @RequestHeader(value = "X-Clave-Interna", required = false) String clave,
            @RequestBody Map<String, String> datos) {
        if (!claveCorrecta(clave)) return prohibido();

        String email = datos.get("email");
        String claveNueva = datos.get("claveNueva");
        if (email == null || claveNueva == null || claveNueva.length() < 4 || claveNueva.length() > 64) {
            return ResponseEntity.badRequest().body(Map.of("message", "Datos inválidos"));
        }
        User user = userRepository.findByEmail(email.trim());
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("message", "Usuario no encontrado"));
        }
        user.setPassword(hashService.sha1(claveNueva));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada"));
    }

    private boolean claveCorrecta(String recibida) {
        return recibida != null && MessageDigest.isEqual(
                recibida.getBytes(StandardCharsets.UTF_8), claveInterna.getBytes(StandardCharsets.UTF_8));
    }

    private ResponseEntity<Map<String, Object>> prohibido() {
        return ResponseEntity.status(403).body(Map.of("message", "Ruta interna"));
    }
}
