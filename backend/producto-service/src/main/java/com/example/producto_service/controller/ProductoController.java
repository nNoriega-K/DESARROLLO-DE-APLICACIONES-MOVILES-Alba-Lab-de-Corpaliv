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

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// Entrada por el gateway: http://localhost:9090/productos (requiere JWT).
// GET para cualquier usuario con sesion; POST, PUT y DELETE solo para ADMIN (ver SecurityConfig).
@RestController
@RequestMapping("/productos")
@Tag(name = "Productos", description = "Ver: cualquier usuario con sesion. Crear, editar y borrar: solo ADMIN")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	// Catalogo completo (lo que la app muestra en Productos)
	@Operation(summary = "Listar productos", description = "Catalogo completo, tal como lo muestra la app.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Lista de productos"),
		@ApiResponse(responseCode = "401", description = "Sin token o token vencido")
	})
	@GetMapping
	public ResponseEntity<List<ProductoDTO>> listarProductos() {
		List<ProductoDTO> dtos = productoService.listar().stream()
				.map(ProductoDTO::fromModel)
				.collect(Collectors.toList());
		return ResponseEntity.ok(dtos);
	}

	// Un producto (la ficha). 404 si no existe.
	@Operation(summary = "Ver un producto")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "El producto"),
		@ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
	})
	@GetMapping("/{id}")
	public ResponseEntity<ProductoDTO> obtenerProducto(@Parameter(description = "Id del producto", example = "1") @PathVariable Long id) {
		Producto producto = productoService.buscarPorId(id)
				.orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
		return ResponseEntity.ok(ProductoDTO.fromModel(producto));
	}

	// Crear -> 201 con el producto guardado (400 si los datos no son validos)
	@Operation(summary = "Crear producto (solo ADMIN)", description = "El id lo pone el servidor: si se envia, se ignora.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Producto creado"),
		@ApiResponse(responseCode = "400", description = "Datos invalidos (el mensaje dice que campo)"),
		@ApiResponse(responseCode = "403", description = "El token no es de un administrador")
	})
	@PostMapping
	public ResponseEntity<ProductoDTO> crearProducto(@Valid @RequestBody ProductoDTO productoDto) {
		Producto nuevo = productoService.crear(productoDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(ProductoDTO.fromModel(nuevo));
	}

	// Actualizar -> 200 con el producto cambiado (400 datos invalidos, 404 si no existe)
	@Operation(summary = "Actualizar producto (solo ADMIN)", description = "Reemplaza todos los datos del producto {id}.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Producto actualizado"),
		@ApiResponse(responseCode = "400", description = "Datos invalidos (el mensaje dice que campo)"),
		@ApiResponse(responseCode = "403", description = "El token no es de un administrador"),
		@ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
	})
	@PutMapping("/{id}")
	public ResponseEntity<ProductoDTO> actualizarProducto(@Parameter(description = "Id del producto", example = "1") @PathVariable Long id,
	                                                      @Valid @RequestBody ProductoDTO productoDto) {
		Producto cambiado = productoService.actualizar(id, productoDto);
		return ResponseEntity.ok(ProductoDTO.fromModel(cambiado));
	}

	// Eliminar -> 204 (404 si no existe)
	@Operation(summary = "Eliminar producto (solo ADMIN)")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Producto eliminado"),
		@ApiResponse(responseCode = "403", description = "El token no es de un administrador"),
		@ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
	})
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarProducto(@Parameter(description = "Id del producto", example = "1") @PathVariable Long id) {
		productoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	@Hidden // uso interno entre servicios; no se muestra en Swagger
	@GetMapping("/{id}/exists")
	public ResponseEntity<Boolean> existeProducto(@PathVariable Long id) {
		return ResponseEntity.ok(productoService.existePorId(id));
	}

}
