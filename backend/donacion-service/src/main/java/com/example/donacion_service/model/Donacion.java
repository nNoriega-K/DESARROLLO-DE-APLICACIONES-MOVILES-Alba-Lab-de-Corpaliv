package com.example.donacion_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Misma donacion que antes guardaba la app CORPALIV en Room (nombre, correo, monto, ubicacion, fechas),
// mas el usuario dueño (correo del JWT) y el estado de la solicitud.
// A proposito NO tiene numero de tarjeta ni CVV: esos datos nunca se guardan.
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Correo del usuario que hizo login (sale del token JWT)
	private String usuario;

	private String nombre;
	private String correo;
	private Integer monto;

	// Ciudad o comuna de Chile desde donde se dona
	private String ubicacion;

	// Milisegundos UTC, igual que en la app
	private Long fechaCargo;
	private Long creadaEn;

	// RECIBIDA, EN_REVISION...
	private String estado;
}
