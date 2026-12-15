package com.example.producto_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.producto_service.dto.ProductoDTO;
import com.example.producto_service.exception.DatosInvalidosException;
import com.example.producto_service.exception.ResourceNotFoundException;
import com.example.producto_service.model.Producto;
import com.example.producto_service.repository.ProductoRepository;

@Service
public class ProductoService {

	private final ProductoRepository productoRepository;

	public ProductoService(ProductoRepository productoRepository) {
		this.productoRepository = productoRepository;
	}

	// POST: el id lo genera la base de datos
	public Producto crear(ProductoDTO datos) {
		Producto nuevo = limpiar(datos).toModel();
		nuevo.setId(null);
		return productoRepository.save(nuevo);
	}

	// PUT: reemplaza todos los datos del producto {id}. 404 si no existe.
	public Producto actualizar(Long id, ProductoDTO datos) {
		if (!productoRepository.existsById(id)) {
			throw new ResourceNotFoundException("Producto no encontrado: " + id);
		}
		Producto cambiado = limpiar(datos).toModel();
		cambiado.setId(id);
		return productoRepository.save(cambiado);
	}

	// DELETE: 404 si no existe
	public void eliminar(Long id) {
		if (!productoRepository.existsById(id)) {
			throw new ResourceNotFoundException("Producto no encontrado: " + id);
		}
		productoRepository.deleteById(id);
	}

	public List<Producto> listar() {
		return productoRepository.findAll();
	}

	public Optional<Producto> buscarPorId(Long id) {
		return productoRepository.findById(id);
	}

	public boolean existePorId(Long id) {
		return productoRepository.existsById(id);
	}

	// Quita espacios de mas, deja vacios como null y revisa que las opciones sean coherentes
	static ProductoDTO limpiar(ProductoDTO d) {
		String tipo = vacioANull(d.getTipoOpcion());
		List<String> opciones = d.getOpciones() == null ? List.of() : d.getOpciones().stream()
				.map(String::trim)
				.filter(o -> !o.isEmpty())
				.toList();

		if (tipo != null && opciones.isEmpty()) {
			throw new DatosInvalidosException("opciones: indica al menos una opcion para \"" + tipo + "\"");
		}
		if (tipo == null && !opciones.isEmpty()) {
			throw new DatosInvalidosException("tipoOpcion: indica que se elige (por ejemplo Aroma)");
		}
		if (opciones.stream().anyMatch(o -> o.contains(";"))) {
			throw new DatosInvalidosException("opciones: una opcion no puede contener \";\"");
		}
		if (String.join(";", opciones).length() > 500) {
			throw new DatosInvalidosException("opciones: son demasiadas (maximo 500 caracteres en total)");
		}

		return ProductoDTO.builder()
				.sku(vacioANull(d.getSku()) == null ? "N/D" : d.getSku().trim())
				.nombre(d.getNombre().trim())
				.precio(d.getPrecio())
				.descripcion(vacioANull(d.getDescripcion()))
				.categoria(d.getCategoria().trim())
				.imagen(vacioANull(d.getImagen()))
				.disponibles(d.getDisponibles())
				.tipoOpcion(tipo)
				.opciones(opciones)
				.build();
	}

	private static String vacioANull(String texto) {
		return texto == null || texto.isBlank() ? null : texto.trim();
	}
}
