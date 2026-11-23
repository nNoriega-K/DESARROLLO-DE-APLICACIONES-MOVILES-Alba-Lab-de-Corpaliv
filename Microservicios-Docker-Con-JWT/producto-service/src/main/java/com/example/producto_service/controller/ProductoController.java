package com.example.producto_service.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.producto_service.dto.ProductoDTO;
import com.example.producto_service.exception.ResourceNotFoundException;
import com.example.producto_service.model.Producto;
import com.example.producto_service.service.ProductoService;

import jakarta.validation.Valid;

// Entrada por el gateway: http://localhost:9090/productos (requiere JWT).
// GET para cualquier usuario con sesion; POST, PUT y DELETE solo para ADMIN (ver SecurityConfig).
@RestController
@RequestMapping("/productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	// Catalogo completo (lo que la app muestra en Productos)
	@GetMapping
	public ResponseEntity<List<ProductoDTO>> listarProductos() {
		List<ProductoDTO> dtos = productoService.listar().stream()
				.map(ProductoDTO::fromModel)
				.collect(Collectors.toList());
		return ResponseEntity.ok(dtos);
	}

	// Un producto (la ficha). 404 si no existe.
	@GetMapping("/{id}")
	public ResponseEntity<ProductoDTO> obtenerProducto(@PathVariable Long id) {
		Producto producto = productoService.buscarPorId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
		return ResponseEntity.ok(ProductoDTO.fromModel(producto));
	}

	// Crear -> 201 con el producto guardado (400 si los datos no son validos)
	@PostMapping
	public ResponseEntity<ProductoDTO> crearProducto(@Valid @RequestBody ProductoDTO productoDto) {
		Producto nuevo = productoService.crear(productoDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(ProductoDTO.fromModel(nuevo));
	}

	// Actualizar -> 200 con el producto cambiado (400 datos invalidos, 404 si no existe)
	@PutMapping("/{id}")
	public ResponseEntity<ProductoDTO> actualizarProducto(@PathVariable Long id,
	                                                      @Valid @RequestBody ProductoDTO productoDto) {
		Producto cambiado = productoService.actualizar(id, productoDto);
		return ResponseEntity.ok(ProductoDTO.fromModel(cambiado));
	}

	// Eliminar -> 204 (404 si no existe)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
		productoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}/exists")
	public ResponseEntity<Boolean> existeProducto(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.existePorId(id));
	}

}
