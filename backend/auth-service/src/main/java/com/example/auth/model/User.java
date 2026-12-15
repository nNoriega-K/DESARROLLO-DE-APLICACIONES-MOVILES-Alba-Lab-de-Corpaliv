package com.example.auth.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;

    // Datos del perfil que el usuario puede editar desde la app (pantalla "Mi perfil").
    // Son opcionales: las cuentas creadas antes quedan con null y se completan despues.
    // ddl-auto=update agrega estas columnas solas a la tabla users.
    @Column(length = 60)
    private String nombre;

    @Column(length = 9)
    private String telefono;
}
