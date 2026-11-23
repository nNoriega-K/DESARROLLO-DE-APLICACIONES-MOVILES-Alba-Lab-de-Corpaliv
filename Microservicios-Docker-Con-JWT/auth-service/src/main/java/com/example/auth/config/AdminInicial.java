package com.example.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.service.HashService;

// Crea el usuario administrador la primera vez que arranca auth-service (si no existe).
// Solo el ADMIN puede crear, editar y borrar productos. Las cuentas que se registran
// desde la app quedan siempre como "USER".
// Correo y clave se pueden cambiar con las variables ADMIN_EMAIL y ADMIN_PASSWORD (docker-compose.yml).
@Component
public class AdminInicial implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HashService hashService;
    private final String email;
    private final String password;

    public AdminInicial(UserRepository userRepository, HashService hashService,
                        @Value("${ADMIN_EMAIL:admin@albalab.cl}") String email,
                        @Value("${ADMIN_PASSWORD:admin123}") String password) {
        this.userRepository = userRepository;
        this.hashService = hashService;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        User existente = userRepository.findByEmail(email);
        if (existente == null) {
            User admin = new User();
            admin.setEmail(email);
            admin.setPassword(hashService.sha1(password));
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("Usuario administrador creado: " + email);
        } else if (!"ADMIN".equals(existente.getRole())) {
            existente.setRole("ADMIN");
            userRepository.save(existente);
            System.out.println("Usuario " + email + " ahora es administrador");
        }
    }
}
