package com.example.producto_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Mismos datos que el Producto de la app CORPALIV (Kotlin): precio en pesos chilenos (entero),
// "disponibles" vacio = sin control de stock, y una opcion a elegir (ej. el aroma) si corresponde.
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String sku;
	private String nombre;
	private Integer precio;

	@Column(length = 1000)
	private String descripcion;

	private String categoria;

	// Nombre de la imagen dentro de la app (res/drawable), ej. "bolsa_alba_lab"
	private String imagen;

	// Unidades en stock. null = el producto no controla stock
	private Integer disponibles;

	// Lo que hay que elegir antes de comprar (ej. "Aroma") y sus valores separados por ";"
	private String tipoOpcion;

	@Column(length = 500)
	private String opciones;
}
