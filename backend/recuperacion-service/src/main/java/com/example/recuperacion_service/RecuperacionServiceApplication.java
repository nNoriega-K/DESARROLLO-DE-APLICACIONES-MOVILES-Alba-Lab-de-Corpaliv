package com.example.recuperacion_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Recuperacion de contrasena de la app CORPALIV (Alba Lab):
// 1) POST /recuperacion/solicitar   -> envia un codigo de 6 digitos al correo
// 2) POST /recuperacion/restablecer -> con ese codigo se pone una contrasena nueva
@SpringBootApplication
public class RecuperacionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecuperacionServiceApplication.class, args);
	}

}
