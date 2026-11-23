package com.example.producto_service.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.producto_service.dto.ProductoDTO;
import com.example.producto_service.model.Producto;
import com.example.producto_service.service.ProductoService;

// Entrada por el gateway: http://localhost:9090/productos (requiere JWT)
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

	// Un producto (la ficha)
	@GetMapping("/{id}")
	public ResponseEntity<ProductoDTO> obtenerProducto(@PathVariable Long id) {
		return productoService.buscarPorId(id)
				.map(p -> ResponseEntity.ok(ProductoDTO.fromModel(p)))
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<ProductoDTO> crearProducto(@RequestBody ProductoDTO productoDto) {
		Producto nuevo = productoService.guardar(productoDto.toModel());
		return ResponseEntity.ok(ProductoDTO.fromModel(nuevo));
	}

	@GetMapping("/{id}/exists")
	public ResponseEntity<Boolean> existeProducto(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.existePorId(id));
	}

}
