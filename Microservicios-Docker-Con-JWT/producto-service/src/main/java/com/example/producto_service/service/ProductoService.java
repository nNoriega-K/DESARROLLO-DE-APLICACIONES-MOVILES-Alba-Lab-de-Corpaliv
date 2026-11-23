package com.example.producto_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.producto_service.model.Producto;
import com.example.producto_service.repository.ProductoRepository;

@Service
public class ProductoService {

	private final ProductoRepository productoRepository;

	public ProductoService(ProductoRepository productoRepository) {
		this.productoRepository = productoRepository;
	}

	public Producto guardar(Producto producto) {
		return productoRepository.save(producto);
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

}
