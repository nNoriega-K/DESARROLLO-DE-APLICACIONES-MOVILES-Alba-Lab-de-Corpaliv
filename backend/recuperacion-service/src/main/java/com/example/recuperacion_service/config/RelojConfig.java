package com.example.recuperacion_service.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Reloj del servicio. Es un bean para que las pruebas puedan "adelantar el tiempo"
// y comprobar que un codigo vence.
@Configuration
public class RelojConfig {

    @Bean
    public Clock reloj() {
        return Clock.systemUTC();
    }
}
